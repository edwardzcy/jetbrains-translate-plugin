package com.github.intellitranslate.service

import com.github.intellitranslate.settings.TranslateSettings
import com.google.gson.Gson
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

data class TranslationResult(
    val errorCode: String = "",
    val query: String = "",
    val translation: List<String> = emptyList(),
    val l: String = "",
    val tSpeakUrl: String = "",
    val speakUrl: String = "",
    val isSuccess: Boolean = false,
    val errorMessage: String = ""
)

class YoudaoTranslateService {

    fun translate(text: String, from: String = "auto", to: String = "auto"): TranslationResult {
        val settings = TranslateSettings.instance
        val appKey = settings.appKey
        val appSecret = settings.appSecret

        if (appKey.isBlank() || appSecret.isBlank()) {
            return TranslationResult(
                errorMessage = "Please configure Youdao API keys in Settings > Tools > Intelligent Translation"
            )
        }

        val salt = System.currentTimeMillis().toString()
        val curtime = (System.currentTimeMillis() / 1000).toString()
        val input = getInput(text)
        val sign = sha256(appKey + input + salt + curtime + appSecret)

        val params = mapOf(
            "q" to text,
            "from" to from,
            "to" to to,
            "appKey" to appKey,
            "salt" to salt,
            "sign" to sign,
            "signType" to "v3",
            "curtime" to curtime
        )

        return try {
            val response = httpPost("https://openapi.youdao.com/api", params)
            val parsed = Gson().fromJson(response, YoudaoResponse::class.java)
            TranslationResult(
                errorCode = parsed.errorCode ?: "",
                query = parsed.query ?: text,
                translation = parsed.translation ?: emptyList(),
                l = parsed.l ?: "",
                tSpeakUrl = parsed.tSpeakUrl ?: "",
                speakUrl = parsed.speakUrl ?: "",
                isSuccess = parsed.errorCode == "0"
            )
        } catch (e: Exception) {
            TranslationResult(errorMessage = "Network error: ${e.message}")
        }
    }

    private fun getInput(q: String): String {
        return if (q.length > 20) {
            q.substring(0, 10) + q.length + q.substring(q.length - 10)
        } else {
            q
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray(StandardCharsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun httpPost(url: String, params: Map<String, String>): String {
        val body = params.entries.joinToString("&") { (k, v) ->
            "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
        }
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        connection.outputStream.use { it.write(body.toByteArray(StandardCharsets.UTF_8)) }
        return connection.inputStream.bufferedReader().readText()
    }
}

private data class YoudaoResponse(
    val errorCode: String?,
    val query: String?,
    val translation: List<String>?,
    val l: String?,
    val tSpeakUrl: String?,
    val speakUrl: String?
)
