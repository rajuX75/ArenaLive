package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object GeminiChatSimulator {
    private const val TAG = "GeminiChatSimulator"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val fallbackResponses = listOf(
        "OMGGGG! Messi's movement is just sublime tonight! 🐐🔥",
        "No way that wasn't offside! VAR check please! 😡📺",
        "Incredible save! The keeper is keeping them in the game! 🧤⚽",
        "What a cross, perfect execution! FIFA World Cup is delivering early!",
        "Mbappé is unstoppable with that pace! Absolutely rapid!",
        "Tactical masterclass from the manager here. This game is intense!",
        "Defending has been top class. No space given at all.",
        "GOAAALLL! Beautiful football! Let's goooo! 🎉",
        "Yellow card! Ref has completely lost control of this game!"
    )

    suspend fun getAiFanBanter(
        match: SportMatch,
        userMessage: String,
        language: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (_: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.d(TAG, "Gemini API Key is not set or placeholder. Using local fallback.")
            return@withContext fallbackResponses.random()
        }

        val prompt = """
            You are an excited, passionate football fan chatting live about a match in ArenaLive.
            Match: ${match.teamA} (with score ${match.scoreA}) vs ${match.teamB} (with score ${match.scoreB}).
            Current time: ${match.timeRemaining}.
            We are watching this live.
            The user said in chat: "$userMessage".
            Write a brief, high-energy fan banner or reply in 1 short sentence. Keep it highly organic, sports-authentic, and use emojis. 
            Respond in this language code: $language (e.g. if 'es', respond in Spanish; if 'ar', respond in Arabic; 'en' in English; 'fr' in French).
            Only output the fan chat message itself. Do not add quotes or meta tags.
        """.trimIndent()

        try {
            // Build direct organic JSON payload
            val root = JSONObject()
            val contentsArr = JSONArray()
            val contentObj = JSONObject()
            val partsArr = JSONArray()
            val partObj = JSONObject()
            
            partObj.put("text", prompt)
            partsArr.put(partObj)
            contentObj.put("parts", partsArr)
            contentsArr.put(contentObj)
            root.put("contents", contentsArr)

            val requestBodyStr = root.toString()
            val mediaType = "application/json; charset=utf-8".toMediaType()

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBodyStr.toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Unsuccessful Gemini API response: ${response.code}")
                    return@withContext fallbackResponses.random()
                }
                val responseBodyStr = response.body?.string() ?: ""
                val geminiJson = JSONObject(responseBodyStr)
                
                val candidates = geminiJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val part = parts.getJSONObject(0)
                            val textReply = part.optString("text")
                            if (!textReply.isNullOrEmpty()) {
                                return@withContext textReply.trim()
                            }
                        }
                    }
                }
                fallbackResponses.random()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini API: ${e.message}", e)
            fallbackResponses.random()
        }
    }
}
