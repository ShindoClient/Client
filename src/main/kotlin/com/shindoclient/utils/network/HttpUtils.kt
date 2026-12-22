package com.shindoclient.utils.network

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.logger.ShindoLogger.error
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.*
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.TimeUnit

object HttpUtils {
	private const val PUNYCODE_TMIN = 1
	private const val PUNYCODE_TMAX = 26
	private const val PUNYCODE_SKEW = 38
	private const val PUNYCODE_DAMP = 700
	private const val PUNYCODE_INITIAL_BIAS = 72
	private const val PUNYCODE_INITIAL_N = 128

	private const val MAX_TEXT_RESPONSE_BYTES = 1024L * 1024L // 1 MB
	private const val MAX_DOWNLOAD_BYTES = 64L * 1024L * 1024L // 64 MB
	private const val DEFAULT_TIMEOUT = 5000

	private const val ACCEPTED_RESPONSE = "application/json"

	private val gson = Gson()

	// Native redirects, but never switching between HTTP and HTTPS
	private val baseClient = OkHttpClient.Builder()
		.followSslRedirects(false)
		.build()

	fun readJson(response: Response?): JsonObject? {
		val body = readResponse(response)
		if (body.isNullOrEmpty()) {
			return null
		}
		return try {
			gson.fromJson(body, JsonObject::class.java)
		} catch (e: Exception) {
			ShindoLogger.error("Failed to parse json", e)
			null
		}
	}

	fun postJson(url: String, request: Any?): JsonObject? {
		val builder = newRequest(url, UserAgents.MOZILLA) ?: return null
		val body = gson.toJson(request)
			.toByteArray(StandardCharsets.UTF_8)
			.toRequestBody(ACCEPTED_RESPONSE.toMediaType())
		val post = builder.header("Accept", ACCEPTED_RESPONSE).post(body).build()

		return readJson(execute(post))
	}

	/** Executes the request. The caller must close the returned response. */
	fun execute(request: Request, timeout: Int = DEFAULT_TIMEOUT): Response? {
		val client = baseClient.newBuilder()
			.connectTimeout(timeout.toLong(), TimeUnit.MILLISECONDS)
			.readTimeout(timeout.toLong(), TimeUnit.MILLISECONDS)
			.writeTimeout(timeout.toLong(), TimeUnit.MILLISECONDS)
			.build()

		return try {
			client.newCall(request).execute()
		} catch (e: IOException) {
			ShindoLogger.error("Failed to execute HTTP request: ${request.url}", e)
			null
		}
	}

	/** Reads the body as UTF-8 text and closes the response. */
	fun readResponse(response: Response?): String? {
		if (response == null) {
			return ""
		}

		try {
			response.use {
				val source = it.body.source()
				if (source.request(MAX_TEXT_RESPONSE_BYTES + 1)) {
					error("HTTP response exceeded size limit ($MAX_TEXT_RESPONSE_BYTES bytes)")
					return null
				}
				return source.readUtf8()
			}
		} catch (e: IOException) {
			ShindoLogger.error("Failed to read response", e)
		}

		return ""
	}

	fun readJson(url: String, headers: MutableMap<String?, String?>?, userAgents: String?): JsonObject? {
		val builder = newRequest(url, userAgents) ?: return null
		try {
			headers?.forEach { (key, value) ->
				if (key != null && value != null) {
					builder.addHeader(key, value)
				}
			}
		} catch (e: IllegalArgumentException) {
			ShindoLogger.error("Invalid HTTP header for: $url", e)
			return null
		}

		return readJson(execute(builder.build()))
	}

	fun readJson(url: String, headers: MutableMap<String?, String?>?): JsonObject? {
		return readJson(url, headers, UserAgents.MOZILLA)
	}

	// useCaches is kept for source compatibility: the client has no cache configured
	@Suppress("UNUSED_PARAMETER")
	fun downloadFile(url: String?, outputFile: File?, userAgent: String?, timeout: Int, useCaches: Boolean): Boolean {
		if (url == null || outputFile == null) {
			return false
		}
		val request = newRequest(url, userAgent)?.build() ?: return false
		val response = execute(request, timeout) ?: return false

		var tempFile: File? = null
		try {
			response.use {
				if (it.code != 200) {
					error("Download failed with HTTP status ${it.code} for: $url")
					return false
				}
				if (it.body.contentLength() > MAX_DOWNLOAD_BYTES) {
					error("Download exceeds max allowed size ($MAX_DOWNLOAD_BYTES bytes): $url")
					return false
				}
				// Same directory as the target, so the final move stays on one file system
				val temp = File.createTempFile("download-", ".tmp", outputFile.absoluteFile.parentFile)
				tempFile = temp
				it.body.byteStream().use { input ->
					FileOutputStream(temp).use { output ->
						val buffer = ByteArray(8192)
						var total = 0L
						while (true) {
							val bytesRead = input.read(buffer)
							if (bytesRead == -1) {
								break
							}
							total += bytesRead
							if (total > MAX_DOWNLOAD_BYTES) {
								error("Download aborted: exceeded max size ($MAX_DOWNLOAD_BYTES bytes): $url")
								return false
							}
							output.write(buffer, 0, bytesRead)
						}
					}
				}
				replaceFile(temp, outputFile)
			}
			return true
		} catch (e: Exception) {
			ShindoLogger.error("Failed to download file: $url", e)
			return false
		} finally {
			// No-op after a successful move
			tempFile?.delete()
		}
	}

	@Throws(IOException::class)
	private fun replaceFile(source: File, target: File) {
		try {
			Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
		} catch (e: AtomicMoveNotSupportedException) {
			Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
		}
	}

	fun downloadFile(url: String?, outputFile: File?, userAgents: String?): Boolean {
		return downloadFile(url, outputFile, userAgents, DEFAULT_TIMEOUT, false)
	}

	fun downloadFile(url: String?, outputFile: File?): Boolean {
		return downloadFile(url, outputFile, UserAgents.MOZILLA, DEFAULT_TIMEOUT, false)
	}

	/** Returns a request builder with the default headers, or null if the URL is not valid HTTP(S). */
	fun newRequest(url: String, userAgent: String?): Request.Builder? {
		val parsed = url.toHttpUrlOrNull()
		if (parsed == null) {
			error("Blocked invalid or non-HTTP(S) URL: $url")
			return null
		}

		val builder = Request.Builder()
			.url(parsed)
			.header("Accept-Language", "en-US")
			.header("Accept-Charset", "UTF-8")
		if (userAgent != null) {
			builder.header("User-Agent", userAgent)
		}
		return builder
	}

	fun encode(url: String): String? {
		return try {
			URLEncoder.encode(url, "UTF-8")
		} catch (e: UnsupportedEncodingException) {
			""
		}
	}

	fun decode(url: String): String? {
		return try {
			URLDecoder.decode(url, "UTF-8")
		} catch (e: UnsupportedEncodingException) {
			""
		}
	}

	fun punycode(url: String): String {
		var protoEnd = url.indexOf("://")

		if (protoEnd < 0) {
			protoEnd = 0
		} else {
			protoEnd += 3
		}

		var hostEnd = url.indexOf('/', protoEnd)

		if (hostEnd < 0) {
			hostEnd = url.length
		}

		val hostname = url.substring(protoEnd, hostEnd)
		var doTransform = false

		for (i in hostname.indices) {
			if (hostname[i].code >= 128) {
				doTransform = true
				break
			}
		}

		if (!doTransform) {
			return url
		}

		val parts = hostname.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
		val sb = StringBuilder()
		var first = true

		sb.append(url, 0, protoEnd)

		for (p in parts) {
			doTransform = false

			for (i in p.indices) {
				if (p[i].code >= 128) {
					doTransform = true
					break
				}
			}

			if (first) first = false
			else sb.append('.')

			if (doTransform) sb.append(punycodeEncodeString(p.codePoints().toArray()))
			else sb.append(p)
		}

		sb.append(url, hostEnd, url.length)
		return sb.toString()
	}

	private fun punycodeBiasAdapt(delta: Int, numPoints: Int, firstTime: Boolean): Int {
		var delta = delta
		delta /= if (firstTime) {
			PUNYCODE_DAMP
		} else {
			2
		}

		var k = 0

		delta += delta / numPoints

		while (delta > ((36 - PUNYCODE_TMIN) * PUNYCODE_TMAX) / 2) {
			delta /= 36 - PUNYCODE_TMIN
			k += 36
		}

		return k + ((36 - PUNYCODE_TMIN + 1) * delta) / (delta + PUNYCODE_SKEW)
	}

	private fun punycodeEncodeNumber(dst: StringBuilder, q: Int, bias: Int) {
		var q = q
		var keepGoing = true

		var k = 36
		while (keepGoing) {
			var t = k - bias

			if (t < PUNYCODE_TMIN) {
				t = PUNYCODE_TMIN
			} else if (t > PUNYCODE_TMAX) {
				t = PUNYCODE_TMAX
			}

			val digit: Int

			if (q < t) {
				digit = q
				keepGoing = false
			} else {
				digit = t + (q - t) % (36 - t)
				q = (q - t) / (36 - t)
			}

			if (digit < 26) {
				dst.append(('a'.code + digit).toChar())
			} else {
				dst.append(('0'.code + digit - 26).toChar())
			}
			k += 36
		}
	}

	private fun punycodeEncodeString(input: IntArray): String {
		val output = StringBuilder()

		for (i in input.indices) {
			if (input[i] < 128) {
				output.append(input[i].toChar())
			}
		}

		var n = PUNYCODE_INITIAL_N
		var delta = 0
		var bias = PUNYCODE_INITIAL_BIAS
		var h = output.length
		val b = h

		if (b > 0) output.append('-')

		while (h < input.size) {
			var m = Int.MAX_VALUE

			for (i in input.indices) {
				if (input[i] in n..<m) m = input[i]
			}

			delta += (m - n) * (h + 1)
			n = m

			for (i in input.indices) {
				val c = input[i]

				if (c < n) delta++

				if (c == n) {
					punycodeEncodeNumber(output, delta, bias)
					bias = punycodeBiasAdapt(delta, h + 1, h == b)
					delta = 0
					h++
				}
			}

			delta++
			n++
		}

		return "xn--$output"
	}
}