package com.shindoclient.utils.network

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.logger.ShindoLogger.error
import java.io.*
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.*

object HttpUtils {
	private const val PUNYCODE_TMIN = 1
	private const val PUNYCODE_TMAX = 26
	private const val PUNYCODE_SKEW = 38
	private const val PUNYCODE_DAMP = 700
	private const val PUNYCODE_INITIAL_BIAS = 72
	private const val PUNYCODE_INITIAL_N = 128

	private const val MAX_REDIRECTS = 3
	private const val MAX_TEXT_RESPONSE_CHARS = 1024 * 1024 // 1 MB
	private const val MAX_DOWNLOAD_BYTES = 64L * 1024L * 1024L // 64 MB

	private const val ACCEPTED_RESPONSE = "application/json"
	private val gson = Gson()

	fun readJson(connection: HttpURLConnection?): JsonObject? {
		if (connection == null) {
			return null
		}
		val response = readResponse(connection)
		return if (!response.isNullOrEmpty()) gson.fromJson<JsonObject?>(response, JsonObject::class.java) else null
	}

	fun postJson(url: String, request: Any?): JsonObject? {
		val connection = setupConnection(url, UserAgents.MOZILLA, 5000, false) ?: return null
		connection.setDoOutput(true)
		connection.addRequestProperty("Content-Type", ACCEPTED_RESPONSE)
		connection.addRequestProperty("Accept", ACCEPTED_RESPONSE)

		try {
			connection.setRequestMethod("POST")
			connection.getOutputStream().use { os ->
				os.write(gson.toJson(request).toByteArray(StandardCharsets.UTF_8))
			}
		} catch (e: IOException) {
			ShindoLogger.error("Failed to post json", e)
			connection.disconnect()
			return null
		}

		return readJson(connection)
	}

	private fun isRedirectStatus(status: Int): Boolean {
		return status == HttpURLConnection.HTTP_MOVED_PERM || status == HttpURLConnection.HTTP_MOVED_TEMP || status == HttpURLConnection.HTTP_SEE_OTHER || status == 307 || status == 308
	}

	private fun isAllowedRedirect(from: URL?, to: URL?, allowCrossHostHttps: Boolean): Boolean {
		if (from == null || to == null) {
			return false
		}
		val fromProto = from.protocol
		val toProto = to.protocol
		if (!"http".equals(toProto, ignoreCase = true) && !"https".equals(toProto, ignoreCase = true)) {
			return false
		} // Never allow HTTPS to HTTP downgrade
		if ("https".equals(fromProto, ignoreCase = true) && !"https".equals(toProto, ignoreCase = true)) {
			return false
		}
		val fromHost = if (from.host != null) from.host.lowercase(Locale.getDefault()) else ""
		val toHost = if (to.host != null) to.host.lowercase(Locale.getDefault()) else ""
		if (toHost.isEmpty()) {
			return false
		}
		if (fromHost == toHost) {
			return true
		}
		val fromGlidePages = fromHost == "glideclient.github.io"
		val toGlideDomain = toHost == "glideclient.com" || toHost.endsWith(".glideclient.com")
		val fromGlideDomain = fromHost == "glideclient.com" || fromHost.endsWith(".glideclient.com")
		val toGlidePages = toHost == "glideclient.github.io"
		if ((fromGlidePages && toGlideDomain) || (fromGlideDomain && toGlidePages)) {
			return true
		}
		return allowCrossHostHttps && "https".equals(toProto, ignoreCase = true)
	}

	private fun openWithSafeRedirects(url: String, headers: MutableMap<String?, String?>?, userAgent: String?, timeout: Int, useCaches: Boolean, allowCrossHostHttps: Boolean): HttpURLConnection? {
		var currentUrl = url
		for (hop in 0..MAX_REDIRECTS) {
			val connection = setupConnection(currentUrl, userAgent, timeout, useCaches) ?: return null
			if (headers != null) {
				for ((key, value) in headers) {
					connection.addRequestProperty(key, value)
				}
			}
			try {
				val status = connection.getResponseCode()
				if (isRedirectStatus(status)) {
					val location = connection.getHeaderField("Location")
					val base = connection.getURL()
					connection.disconnect()
					if (location == null || location.trim { it <= ' ' }.isEmpty() || hop == MAX_REDIRECTS) {
						error("Blocked or exceeded HTTP redirect limit for: $currentUrl")
						return null
					}
					val nextUrl = URL(base, location.trim { it <= ' ' })
					if (!isAllowedRedirect(base, nextUrl, allowCrossHostHttps)) {
						error("Blocked unsafe redirect from $base to $nextUrl")
						return null
					}
					currentUrl = nextUrl.toString()
					continue
				}
				return connection
			} catch (e: IOException) {
				connection.disconnect()
				ShindoLogger.error("Failed to open HTTP connection", e)
				return null
			}
		}
		return null
	}

	fun readResponse(connection: HttpURLConnection?): String? {
		return readResponse(connection, 0)
	}

	private fun readResponse(connection: HttpURLConnection?, hop: Int): String? {
		if (connection == null) {
			return ""
		}

		try {
			val status = connection.getResponseCode()
			if (isRedirectStatus(status)) {
				val redirection = connection.getHeaderField("Location")
				val base = connection.getURL()
				connection.disconnect()
				if (redirection == null || redirection.trim { it <= ' ' }.isEmpty() || hop >= MAX_REDIRECTS) {
					error("Blocked or exceeded HTTP redirect limit")
					return ""
				}
				val nextUrl = URL(base, redirection.trim { it <= ' ' })
				if (!isAllowedRedirect(base, nextUrl, false)) {
					error("Blocked unsafe redirect from $base to $nextUrl")
					return ""
				}
				val redirected = setupConnection(nextUrl.toString(), UserAgents.MOZILLA, 5000, false)
				return if (redirected != null) readResponse(redirected, hop + 1) else ""
			}

			val stream = if (status >= 400) connection.errorStream else connection.getInputStream()
			if (stream == null) {
				return ""
			}
			BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { br ->
				return readBoundedText(br, true)
			}
		} catch (e: IOException) {
			ShindoLogger.error("Failed to read response", e)
		} finally {
			connection.disconnect()
		}

		return ""
	}

	fun readJson(url: String, headers: MutableMap<String?, String?>?, userAgents: String?): JsonObject? {
		val connection = openWithSafeRedirects(url, headers, userAgents, 5000, useCaches = false, allowCrossHostHttps = false) ?: return null
		try {
			val `is` = if (connection.getResponseCode() != 200) connection.errorStream else connection.getInputStream()
			if (`is` == null) {
				return null
			}
			BufferedReader(InputStreamReader(`is`, StandardCharsets.UTF_8)).use { rd ->
				val body = readBoundedText(rd, false)
				return if (body != null) gson.fromJson<JsonObject?>(body, JsonObject::class.java) else null
			}
		} catch (e: Exception) {
			ShindoLogger.error("Failed to read json", e)
		} finally {
			connection.disconnect()
		}

		return null
	}

	fun readJson(url: String, headers: MutableMap<String?, String?>?): JsonObject? {
		return readJson(url, headers, UserAgents.MOZILLA)
	}

	@Throws(IOException::class)
	private fun readBoundedText(br: BufferedReader, preserveNewlines: Boolean): String? {
		val sb = StringBuilder()
		var line: String?
		while ((br.readLine().also { line = it }) != null) {
			if (sb.length + line!!.length + 1 > MAX_TEXT_RESPONSE_CHARS) {
				error("HTTP response exceeded size limit ($MAX_TEXT_RESPONSE_CHARS chars)")
				return null
			}
			sb.append(line)
			if (preserveNewlines) {
				sb.append('\n')
			}
		}
		return sb.toString()
	}

	fun downloadFile(url: String?, outputFile: File?, userAgent: String?, timeout: Int, useCaches: Boolean): Boolean {
		var url = url
		if (url == null || outputFile == null) {
			return false
		}
		url = url.replace(" ", "%20")
		val connection = openWithSafeRedirects(url, null, userAgent, timeout, useCaches, true) ?: return false

		var success = false
		try {
			val status = connection.getResponseCode()
			if (status != HttpURLConnection.HTTP_OK) {
				error("Download failed with HTTP status $status for: $url")
				return false
			}
			val contentLength = connection.contentLengthLong
			if (contentLength > MAX_DOWNLOAD_BYTES) {
				error("Download exceeds max allowed size ($MAX_DOWNLOAD_BYTES bytes): $url")
				return false
			}
			BufferedInputStream(connection.getInputStream()).use { `in` ->
				FileOutputStream(outputFile).use { fileOut ->
					val buffer = ByteArray(8192)
					var total: Long = 0
					var bytesRead: Int
					while ((`in`.read(buffer).also { bytesRead = it }) != -1) {
						total += bytesRead.toLong()
						if (total > MAX_DOWNLOAD_BYTES) {
							error("Download aborted: exceeded max size ($MAX_DOWNLOAD_BYTES bytes): $url")
							return false
						}
						fileOut.write(buffer, 0, bytesRead)
					}
				}
			}
			success = true
			return true
		} catch (e: Exception) {
			ShindoLogger.error("Failed to download file: $url", e)
			return false
		} finally {
			connection.disconnect()
			if (!success && outputFile.exists()) {
				outputFile.delete()
			}
		}
	}

	fun downloadFile(url: String?, outputFile: File?, userAgents: String?): Boolean {
		return downloadFile(url, outputFile, userAgents, 5000, false)
	}

	fun downloadFile(url: String?, outputFile: File?): Boolean {
		return downloadFile(url, outputFile, UserAgents.MOZILLA, 5000, false)
	}

	fun setupConnection(url: String, userAgent: String?, timeout: Int, useCaches: Boolean): HttpURLConnection? {
		try {
			val parsed = URL(url)
			val proto = parsed.protocol
			if (!"http".equals(proto, ignoreCase = true) && !"https".equals(proto, ignoreCase = true)) {
				error("Blocked non-HTTP(S) URL: $url")
				return null
			}
			val connection = (parsed.openConnection() as HttpURLConnection)

			connection.setRequestMethod("GET")
			connection.setInstanceFollowRedirects(false)
			connection.setUseCaches(useCaches)
			connection.addRequestProperty("User-Agent", userAgent)
			connection.setRequestProperty("Accept-Language", "en-US")
			connection.setRequestProperty("Accept-Charset", "UTF-8")
			connection.setReadTimeout(timeout)
			connection.setConnectTimeout(timeout)

			return connection
		} catch (e: Exception) {
			error("Failed to setup connection")
		}

		return null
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
