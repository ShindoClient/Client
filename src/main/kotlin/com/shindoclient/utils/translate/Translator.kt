package com.shindoclient.utils.translate

import com.google.gson.JsonParser
import com.shindoclient.utils.TimerUtils
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.Exception
import java.lang.StringBuilder
import java.net.HttpURLConnection
import java.net.URL
import java.util.StringJoiner

object Translator {
    private var authCache: String? = null
    private var timer: TimerUtils? = null

    const val AUTO_DETECT: String = ""
    const val ENGLISH: String = "en"
    const val JAPANESE: String = "ja"
    const val CHINESE_SIMPLIFIED: String = "zh-Hans"
    const val CHINESE_TRADITIONAL: String = "zh-Hant"
    const val POLISH: String = "pl"

    @Throws(Exception::class) private fun auth(): String {
        if (timer == null) {
            timer = TimerUtils()
        }

        if (timer!!.delay((300 * 1000).toLong()) || authCache == null) {
            val url = URL("https://edge.microsoft.com/translate/auth")
            val con = url.openConnection() as HttpURLConnection
            con.setRequestMethod("GET")

            val `in` = BufferedReader(InputStreamReader(con.getInputStream()))
            var inputLine: String?
            val content = StringBuffer()

            while ((`in`.readLine().also { inputLine = it }) != null) {
                content.append(inputLine)
            }

            `in`.close()

            authCache = content.toString()

            return authCache!!
        }

        return authCache!!
    }

    @Throws(Exception::class) fun translate(text: String?, from: String?, to: String?): String {
        val url = URL("https://api.cognitive.microsofttranslator.com/translate?from=$from&to=$to&api-version=3.0&includeSentenceLength=true")
        val con = url.openConnection() as HttpURLConnection
        con.setRequestMethod("POST")
        con.setRequestProperty("Content-Type", "application/json")
        con.setRequestProperty("authorization", "Bearer " + auth())

        val sj = StringJoiner(",", "[", "]")
        sj.add("{\"Text\":\"$text\"}")

        val jsonInputString = sj.toString()

        con.setDoOutput(true)
        val os = con.getOutputStream()
        val input = jsonInputString.toByteArray(charset("utf-8"))
        os.write(input, 0, input.size)

        val br = BufferedReader(InputStreamReader(con.getInputStream(), "utf-8"))
        var responseLine: String?
        val responseContent = StringBuffer()
        while ((br.readLine().also { responseLine = it }) != null) {
            responseContent.append(responseLine!!.trim { it <= ' ' })
        }
        br.close()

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
