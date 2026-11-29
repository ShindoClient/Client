package com.shindoclient.utils.network

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.logger.ShindoLogger
import org.apache.commons.io.IOUtils
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStreamReader
import java.io.UnsupportedEncodingException
import java.lang.Exception
import java.lang.StringBuilder
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object HttpUtils {
    private const val PUNYCODE_TMIN = 1
    private const val PUNYCODE_TMAX = 26
    private const val PUNYCODE_SKEW = 38
    private const val PUNYCODE_DAMP = 700
    private const val PUNYCODE_INITIAL_BIAS = 72
    private const val PUNYCODE_INITIAL_N = 128

    private const val ACCEPTED_RESPONSE = "application/json"
    private val gson = Gson()

    fun readJson(connection: HttpURLConnection): JsonObject? {
        return gson.fromJson<JsonObject?>(readResponse(connection), JsonObject::class.java)
    }

    fun postJson(url: String, request: Any?): JsonObject? {
        val connection = setupConnection(url, UserAgents.MOZILLA, 5000, false)
        connection!!.setDoOutput(true)
        connection.addRequestProperty("Content-Type", ACCEPTED_RESPONSE)
        connection.addRequestProperty("Accept", ACCEPTED_RESPONSE)

        try {
            connection.setRequestMethod("POST")
            connection.getOutputStream().write(gson.toJson(request).toByteArray(StandardCharsets.UTF_8))
        } catch (e: IOException) {
            ShindoLogger.error("Failed to post json", e)
        }

        return readJson(connection)
    }

    fun readResponse(connection: HttpURLConnection?): String {
        val redirection = connection!!.getHeaderField("Location")

        if (redirection != null) {
            return readResponse(setupConnection(redirection, UserAgents.MOZILLA, 5000, false))
        }

        val response = StringBuilder()

        try {
            BufferedReader(InputStreamReader(if (connection.getResponseCode() >= 400) connection.errorStream else connection.getInputStream())).use { br ->
                var line: String?
                while ((br.readLine().also { line = it }) != null) {
                    response.append(line).append('\n')
                }
            }
        } catch (e: IOException) {
            ShindoLogger.error("Failed to read response", e)
        }

        return response.toString()
    }

    @JvmOverloads fun readJson(url: String, headers: MutableMap<String?, String?>?, userAgents: String? = UserAgents.MOZILLA): JsonObject? {
        try {
            val connection = setupConnection(url, userAgents, 5000, false)

            if (headers != null) {
                for (header in headers.keys) {
                    connection!!.addRequestProperty(header, headers.get(header))
                }
            }

            val `is` = if (connection!!.getResponseCode() != 200) connection.errorStream else connection.getInputStream()
            val rd = BufferedReader(InputStreamReader(`is`, StandardCharsets.UTF_8))
            return gson.fromJson<JsonObject?>(readResponse(rd), JsonObject::class.java)
        } catch (e: IOException) {
            ShindoLogger.error("Failed to read json", e)
        }

        return null
    }

    private fun readResponse(br: BufferedReader): String? {
        try {
            val sb = StringBuilder()
            var line: String?

            while ((br.readLine().also { line = it }) != null) {
                sb.append(line)
            }

            return sb.toString()
        } catch (e: IOException) {
            ShindoLogger.error("Failed to read response", e)
        }

        return null
    }

    @JvmOverloads fun downloadFile(
        url: String,
        outputFile: File,
        userAgent: String? = UserAgents.MOZILLA,
        timeout: Int = 5000,
        useCaches: Boolean = false
    ): Boolean {
        var url = url
        url = url.replace(" ", "%20")

        try {
            FileOutputStream(outputFile).use { fileOut ->
                BufferedInputStream(setupConnection(url, userAgent, timeout, useCaches)!!.getInputStream()).use { `in` ->
                    IOUtils.copy(`in`, fileOut)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }

        return true
    }

    fun downloadFile(url: String, outputFile: File, userAgents: String?): Boolean {
        return downloadFile(url, outputFile, userAgents, 5000, false)
    }

    fun setupConnection(url: String, userAgent: String?, timeout: Int, useCaches: Boolean): HttpURLConnection? {
        try {
            val connection = (URL(url).openConnection() as HttpURLConnection)

            connection.setRequestMethod("GET")
            connection.setUseCaches(useCaches)
            connection.addRequestProperty("User-Agent", userAgent)
            connection.setRequestProperty("Accept-Language", "en-US")
            connection.setRequestProperty("Accept-Charset", "UTF-8")
            connection.setReadTimeout(timeout)
            connection.setConnectTimeout(timeout)
            connection.setDoOutput(true)

            return connection
        } catch (e: Exception) {
            ShindoLogger.error("Failed to setup connection", e)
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
