package com.shindoclient.utils.translate

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.shindoclient.utils.TimerUtils
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object Translator {
	private var authCache: String? = null
	private var timer: TimerUtils? = null

	const val AUTO_DETECT: String = ""
	const val ENGLISH: String = "en"
	const val JAPANESE: String = "ja"
	const val CHINESE_SIMPLIFIED: String = "zh-Hans"
	const val CHINESE_TRADITIONAL: String = "zh-Hant"
	const val POLISH: String = "pl"

	@Throws(Exception::class)
	private fun auth(): String? {
		if (timer == null) {
			timer = TimerUtils()
		}

		if (timer!!.delay((300 * 1000).toLong()) || authCache == null) {
			val url = URL("https://edge.microsoft.com/translate/auth")
			val con = url.openConnection() as HttpURLConnection
			con.setRequestMethod("GET")
			con.setConnectTimeout(5000)
			con.setReadTimeout(5000)

			val content = StringBuilder()
			BufferedReader(InputStreamReader(con.getInputStream(), "utf-8")).use { `in` ->
				var inputLine: String?
				while ((`in`.readLine().also { inputLine = it }) != null) {
					content.append(inputLine)
				}
			}
			authCache = content.toString()
			timer!!.reset()

			return authCache
		}

		return authCache
	}

	@Throws(Exception::class)
	fun translate(text: String?, from: String?, to: String?): String {
		val encodedFrom = URLEncoder.encode(from ?: "", StandardCharsets.UTF_8.name())
		val encodedTo = URLEncoder.encode(to ?: "", StandardCharsets.UTF_8.name())
		val url = URL("https://api.cognitive.microsofttranslator.com/translate?from=$encodedFrom&to=$encodedTo&api-version=3.0&includeSentenceLength=true")
		val con = url.openConnection() as HttpURLConnection
		con.setRequestMethod("POST")
		con.setConnectTimeout(5000)
		con.setReadTimeout(5000)
		con.setRequestProperty("Content-Type", "application/json")
		con.setRequestProperty("authorization", "Bearer " + auth())

		val bodyArray = JsonArray()
		val textObj = JsonObject()
		textObj.addProperty("Text", text ?: "")
		bodyArray.add(textObj)

		val jsonInputString = bodyArray.toString()

		con.setDoOutput(true)
		con.getOutputStream().use { os ->
			val input = jsonInputString.toByteArray(charset("utf-8"))
			os.write(input, 0, input.size)
		}
		val responseContent = StringBuilder()
		BufferedReader(InputStreamReader(con.getInputStream(), "utf-8")).use { br ->
			var responseLine: String?
			while ((br.readLine().also { responseLine = it }) != null) {
				responseContent.append(responseLine!!.trim { it <= ' ' })
			}
		}
		val parser = JsonParser()
		val jsonArray = parser.parse(responseContent.toString()).getAsJsonArray()

		val sb = StringBuilder()
		for (json in jsonArray) {
			val jsonObject = json.getAsJsonObject()
			val translations = jsonObject.getAsJsonArray("translations")
			for (trans in translations) {
				val translation = trans.getAsJsonObject()
				sb.append(translation.get("text").asString)
				sb.append(",")
			}
		}

		return sb.toString().replace(",$".toRegex(), "")
	}
}
