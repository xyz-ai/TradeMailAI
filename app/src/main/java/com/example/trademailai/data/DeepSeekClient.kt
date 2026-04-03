package com.example.trademailai.data

import com.example.trademailai.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class DeepSeekClient(
    private val apiKey: String = BuildConfig.DEEPSEEK_API_KEY,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .build(),
) {
    fun generateText(prompt: String): String {
        if (apiKey.isBlank()) {
            throw IllegalStateException(
                "DeepSeek API key missing. Add DEEPSEEK_API_KEY to local.properties.",
            )
        }

        val requestBody = JSONObject()
            .put("model", "deepseek-chat")
            .put("stream", false)
            .put(
                "messages",
                JSONArray()
                    .put(
                        JSONObject()
                            .put("role", "system")
                            .put("content", "You write concise, professional B2B trade emails."),
                    )
                    .put(
                        JSONObject()
                            .put("role", "user")
                            .put("content", prompt),
                    ),
            )
            .toString()
            .toRequestBody(JSON_MEDIA_TYPE)

        val request = Request.Builder()
            .url(API_URL)
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(requestBody)
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val errorMessage = extractErrorMessage(body)
                throw IOException(
                    errorMessage.ifBlank {
                        "DeepSeek request failed with HTTP ${response.code}."
                    },
                )
            }

            val generatedText = parseGeneratedText(body)
            if (generatedText.isBlank()) {
                throw IOException("DeepSeek returned an empty response.")
            }
            return generatedText
        }
    }

    private fun parseGeneratedText(responseBody: String): String {
        return JSONObject(responseBody)
            .optJSONArray("choices")
            ?.optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content")
            ?.trim()
            .orEmpty()
    }

    private fun extractErrorMessage(responseBody: String): String {
        return runCatching {
            JSONObject(responseBody)
                .optJSONObject("error")
                ?.optString("message")
                .orEmpty()
        }.getOrDefault("")
    }

    private companion object {
        private const val API_URL = "https://api.deepseek.com/v1/chat/completions"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
