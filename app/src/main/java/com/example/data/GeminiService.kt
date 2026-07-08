package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GeneratedDevotional(
    val title: String,
    val scripture: String,
    val content: String,
    val prayer: String,
    val question: String
)

data class SleepReflectionResult(
    val reflection: String,
    val prayer: String
)

data class PrayerCompanionResponse(
    val response: String,
    val scripture: String,
    val customPrayer: String
)

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    /**
     * Generates a devotional based on user parameters.
     * Respects the user's intent to display devotional encouragement,
     * and strictly provides a disclaimer in the UI.
     */
    suspend fun generateDevotional(
        mood: String,
        topic: String,
        length: String, // e.g., "Short", "Medium", "Deep"
        tone: String
    ): GeneratedDevotional = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is placeholder or missing. Falling back to offline devotional engine.")
            return@withContext getLocalFallbackDevotional(mood, topic, length, tone)
        }

        val prompt = """
            You are a wise and encouraging Christian devotional writer. Generate a devotional in JSON format.
            The user is feeling $mood and wants to read about "$topic" in a $tone and $length tone/length.
            
            Return ONLY a valid JSON object matching this schema exactly:
            {
              "title": "A short poetic title",
              "scripture": "The Bible verse reference and the text written out (e.g., Psalm 23:1 - 'The Lord is my shepherd...')",
              "content": "A beautiful, deeply reflective devotional text (about 3 paragraphs) matching the $length length and $tone tone. Use warm, reverent language focusing on spiritual encouragement, God's love, grace, and finding peace.",
              "prayer": "A gentle, personal, heartfelt prayer of surrender and rest based on the scripture and devotional content.",
              "question": "A meaningful, deep journaling prompt for self-reflection."
            }
            
            CRITICAL: Return ONLY raw JSON without any markdown formatting or backticks (no ```json ... ``` wrapper). Do not include any text before or after the JSON. Provide gentle Christian spiritual encouragement, not professional therapy, medical advice, or prophecy.
        """.trimIndent()

        try {
            val partsArray = JSONArray().put(JSONObject().put("text", prompt))
            val contentObject = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObject)
            
            // Set JSON response format if supported, or rely on prompt instruction
            val generationConfig = JSONObject().put("responseMimeType", "application/json")
            
            val requestBodyJson = JSONObject()
                .put("contents", contentsArray)
                .put("generationConfig", generationConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("API call failed with code: ${response.code}")
                }
                val bodyString = response.body?.string() ?: throw Exception("Response body is empty")
                
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val responseContent = firstCandidate.getJSONObject("content")
                val responseParts = responseContent.getJSONArray("parts")
                var rawText = responseParts.getJSONObject(0).getString("text").trim()

                // Clean up any markdown code block wrapper if the model ignored our instructions
                if (rawText.startsWith("```json")) {
                    rawText = rawText.substringAfter("```json").substringBeforeLast("```").trim()
                } else if (rawText.startsWith("```")) {
                    rawText = rawText.substringAfter("```").substringBeforeLast("```").trim()
                }

                val devJson = JSONObject(rawText)
                return@withContext GeneratedDevotional(
                    title = devJson.optString("title", "Still Waters of the Spirit"),
                    scripture = devJson.optString("scripture", "Psalm 46:10 - 'Be still, and know that I am God.'"),
                    content = devJson.optString("content", "In the rush of our daily lives, we often forget to pause and rest in His divine presence..."),
                    prayer = devJson.optString("prayer", "Lord, help me to lay down my burdens and rest by the quiet streams of Your love today."),
                    question = devJson.optString("question", "What burdens are you holding onto today that you can surrender to Him?")
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating AI devotional: ${e.message}", e)
            return@withContext getLocalFallbackDevotional(mood, topic, length, tone)
        }
    }

    /**
     * Provides beautiful, scripture-based local fallbacks so the app is always fully functional offline.
     */
    fun getLocalFallbackDevotional(
        mood: String,
        topic: String,
        length: String,
        tone: String
    ): GeneratedDevotional {
        val title: String
        val scripture: String
        val content: String
        val prayer: String
        val question: String

        when (mood.lowercase()) {
            "anxious", "restless" -> {
                title = "Peace in the Midst of the Tempest"
                scripture = "Philippians 4:6-7 — 'Do not be anxious about anything, but in every situation, by prayer and petition, with thanksgiving, present your requests to God. And the peace of God, which transcends all understanding, will guard your hearts and your minds in Christ Jesus.'"
                content = """
                    Anxiety has a way of magnifying our fears and minimizing our awareness of God's presence. When the waves of life crash around us, we often feel like the disciples on the stormy Sea of Galilee, crying out in panic. Yet, Christ is always in our boat. He does not sleep on His promises; He is simply at peace because He rules over every wind and wave.
                    
                    Surrendering our worries is not a one-time achievement, but a continuous practice of placing our fragile hearts into His sovereign hands. When we take a deep, quiet breath and present our cares to Him, we make room for His supernatural peace to stand guard over our thoughts. 
                    
                    Today, let the truth of His constant presence quiet the noise of your mind. You do not have to figure everything out. You only need to trust the One who already has.
                """.trimIndent()
                prayer = "Father, my mind feels crowded with worries, and my chest feels heavy with anxiety. I lay my fears at Your feet. Guard my heart with Your perfect peace that passes all human understanding. Help me to rest in Your embrace. Amen."
                question = "What is the single biggest worry keeping you from resting today? Write it down and visualize handing it to Christ."
            }
            "weary", "seeking strength" -> {
                title = "Renewed Under His Wings"
                scripture = "Isaiah 40:29-31 — 'He gives strength to the weary and increases the power of the weak. Even youths grow tired and weary, and young men stumble and fall; but those who hope in the Lord will renew their strength. They will soar on wings like eagles; they will run and not grow weary, they will walk and not be faint.'"
                content = """
                    To be weary is a human condition, but to be renewed is a divine promise. We live in a world that praises constant output, exhaustion, and self-sufficiency. Yet, God's kingdom invites us into a different rhythm—a rhythm of grace, where rest is not a reward for hard work, but the starting point for faithful endurance.
                    
                    When our strength is completely spent, God is not disappointed in our limitations. Instead, He meets us in our weakness. Our depletion is the perfect canvas for His infinite, sustaining power.
                    
                    By placing our hope in Him, we exchange our shallow, striving energy for His deep, unending strength. Rest by His quiet streams today, knowing that He has gone before you and carries you through.
                """.trimIndent()
                prayer = "Lord Jesus, I am tired. My mind is tired, my body is weary, and my spirit feels dry. Thank You that You do not require me to be strong. Be my strength today. Teach me to rest in You and wait upon Your perfect timing. Amen."
                question = "In what area of your life have you been striving in your own strength? How can you surrender that to Him today?"
            }
            else -> {
                // Default: Peaceful, Grateful, Joyful
                title = "Resting in the Great Shepherd"
                scripture = "Psalm 23:1-3 — 'The Lord is my shepherd, I lack nothing. He makes me lie down in green pastures, He leads me beside quiet waters, He refreshes my soul.'"
                content = """
                    The image of quiet waters is one of absolute stillness. Sheep will not drink from fast-moving streams because their wool makes them vulnerable to drowning; they require still, quiet waters to quench their thirst. In the same way, our souls require spiritual stillness to receive the refreshment that only God can provide.
                    
                    When our Shepherd leads us, He does not just provide for our active needs; He actively "makes us" lie down. He knows that we need moments of sacred pauses, times to step away from the noise of the world and simply be in His presence.
                    
                    Today, acknowledge that you lack nothing because the Lord of the Universe is your personal Shepherd. Let Him lead you to the green pastures of His love, and let His gentle hand restore your soul.
                """.trimIndent()
                prayer = "Gentle Shepherd, thank You for leading me beside quiet waters today. Refreshes my weary soul and let me drink deeply of Your love and grace. May Your goodness and mercy follow me all the days of my life. Amen."
                question = "Think of a recent blessing that filled your heart with joy. Write a short prayer of thanksgiving for His constant care."
            }
        }

        return GeneratedDevotional(
            title = "$title ($tone)",
            scripture = scripture,
            content = content,
            prayer = prayer,
            question = question
        )
    }

    /**
     * Generates a fresh daily Bible verse and devotional reflection.
     */
    suspend fun generateDailyDevotional(): GeneratedDevotional = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is placeholder or missing. Falling back to offline daily devotional.")
            return@withContext GeneratedDevotional(
                title = "The Light of His Presence",
                scripture = "Psalm 27:1 — 'The Lord is my light and my salvation; whom shall I fear?'",
                content = "Every morning brings a new beginning under the watchful eye of our Father. When shadows of doubt or fear linger in our hearts, we must remember that God's light is brighter than any darkness we face. He is not just a distant observer; He is our immediate salvation and defense. When we let His presence fill our thoughts, our perspective shifts from our problems to His infinite power. Walking with Him today means stepping out in confidence, knowing that the Light of the world goes before you, paving your path with grace and mercy.",
                prayer = "Heavenly Father, thank You for being my light and my salvation. Dispel any darkness of worry in my mind today. Help me walk courageously, resting in the absolute assurance of Your protective love. Amen.",
                question = "Where do you need the light of God's guidance to shine most clearly today?"
            )
        }

        val prompt = """
            You are a wise and encouraging Christian devotional writer. Generate a beautiful, daily Christian devotional in JSON format.
            Select an inspiring Bible verse from Psalms, Proverbs, the Gospels, or the Epistles. Write a short, highly reflective, beautiful devotional message (about 2 paragraphs) and a gentle personal prayer based on that verse.
            
            Return ONLY a valid JSON object matching this schema exactly:
            {
              "title": "A short beautiful title",
              "scripture": "The Bible verse reference and the text written out (e.g., Psalm 27:1 — 'The Lord is my light...')",
              "content": "A beautiful, deeply reflective devotional text (about 2 paragraphs). Focus on hope, grace, faith, and daily trust in God.",
              "prayer": "A gentle, personal, heartfelt prayer based on the scripture and devotional content.",
              "question": "A meaningful self-reflection question."
            }
            
            CRITICAL: Return ONLY raw JSON without any markdown formatting or backticks (no ```json ... ``` wrapper). Do not include any text before or after the JSON. Provide gentle Christian spiritual encouragement, not professional therapy, medical advice, or prophecy.
        """.trimIndent()

        try {
            val partsArray = JSONArray().put(JSONObject().put("text", prompt))
            val contentObject = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObject)
            val generationConfig = JSONObject().put("responseMimeType", "application/json")
            val requestBodyJson = JSONObject().put("contents", contentsArray).put("generationConfig", generationConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)
            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder().url(url).post(requestBody).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw Exception("API call failed with code: ${response.code}")
                val bodyString = response.body?.string() ?: throw Exception("Response body is empty")
                
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.getJSONArray("candidates")
                val responseParts = candidates.getJSONObject(0).getJSONObject("content").getJSONArray("parts")
                var rawText = responseParts.getJSONObject(0).getString("text").trim()

                if (rawText.startsWith("```json")) {
                    rawText = rawText.substringAfter("```json").substringBeforeLast("```").trim()
                } else if (rawText.startsWith("```")) {
                    rawText = rawText.substringAfter("```").substringBeforeLast("```").trim()
                }

                val devJson = JSONObject(rawText)
                return@withContext GeneratedDevotional(
                    title = devJson.optString("title", "Walking in His Grace"),
                    scripture = devJson.optString("scripture", "Ephesians 2:8 — 'For by grace you have been saved through faith...'"),
                    content = devJson.optString("content", "Grace is the unearned, beautiful favor of God..."),
                    prayer = devJson.optString("prayer", "Thank You, Father, for Your free gift of grace..."),
                    question = devJson.optString("question", "In what ways can you extend grace to yourself today?")
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating AI daily devotional: ${e.message}", e)
            return@withContext GeneratedDevotional(
                title = "The Light of His Presence",
                scripture = "Psalm 27:1 — 'The Lord is my light and my salvation; whom shall I fear?'",
                content = "Every morning brings a new beginning under the watchful eye of our Father. When shadows of doubt or fear linger in our hearts, we must remember that God's light is brighter than any darkness we face.",
                prayer = "Heavenly Father, thank You for being my light and my salvation. Dispel any darkness of worry in my mind today. Amen.",
                question = "Where do you need the light of God's guidance to shine most clearly today?"
            )
        }
    }

    /**
     * Generates a calming nightly reflection based on the user's gratitude input.
     */
    suspend fun generateSleepReflection(gratitudeInput: String): SleepReflectionResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val userInput = gratitudeInput.ifBlank { "the simple quietness of this evening" }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is placeholder or missing. Falling back to offline sleep reflection.")
            return@withContext SleepReflectionResult(
                reflection = "As you prepare for sleep tonight, let your mind dwell on the blessing of $userInput. In recognizing this moment of goodness, you are acknowledging God's steady, unyielding hand in your life. No matter how turbulent the day was, His grace remained constant. Let this gratitude anchor your spirit, smoothing away the jagged edges of today's concerns. He who watches over you does not slumber; you can safely release your hold on the world and rest under the shadow of His wings.",
                prayer = "Father, thank You for $userInput. I lay down every unresolved task and quiet my busy mind. I trust You to watch over me and those I love as I sleep in Christ. Amen."
            )
        }

        val prompt = """
            You are a gentle, loving Christian evening guide. The user has submitted what they are grateful for today: "$userInput".
            Write a calming, restful nightly reflection (1-2 paragraphs) acknowledging their gratitude, highlighting how it connects to God's faithful goodness, and provide a short bedtime prayer of peace to help them release all anxiety and drift to sleep safely in Christ.
            
            Return ONLY a valid JSON object matching this schema exactly:
            {
              "reflection": "A gentle evening reflection of 1-2 paragraphs reflecting on their gratitude and God's peace.",
              "prayer": "A sweet, calming bedtime prayer of peace."
            }
            
            CRITICAL: Return ONLY raw JSON without any markdown formatting or backticks (no ```json ... ``` wrapper). Do not include any text before or after the JSON. Provide gentle Christian spiritual encouragement, not professional therapy, medical advice, or prophecy.
        """.trimIndent()

        try {
            val partsArray = JSONArray().put(JSONObject().put("text", prompt))
            val contentObject = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObject)
            val generationConfig = JSONObject().put("responseMimeType", "application/json")
            val requestBodyJson = JSONObject().put("contents", contentsArray).put("generationConfig", generationConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)
            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder().url(url).post(requestBody).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw Exception("API call failed")
                val bodyString = response.body?.string() ?: throw Exception("Response body is empty")
                
                val jsonResponse = JSONObject(bodyString)
                val rawText = jsonResponse.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").trim()

                var cleaned = rawText
                if (cleaned.startsWith("```json")) {
                    cleaned = cleaned.substringAfter("```json").substringBeforeLast("```").trim()
                } else if (cleaned.startsWith("```")) {
                    cleaned = cleaned.substringAfter("```").substringBeforeLast("```").trim()
                }

                val devJson = JSONObject(cleaned)
                return@withContext SleepReflectionResult(
                    reflection = devJson.optString("reflection", "As you prepare for sleep tonight, let your mind dwell on the blessing of $userInput. In recognizing this moment of goodness, you are acknowledging God's steady, unyielding hand in your life."),
                    prayer = devJson.optString("prayer", "Father, thank You for $userInput. I lay down every unresolved task and quiet my busy mind. Amen.")
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating AI sleep reflection: ${e.message}", e)
            return@withContext SleepReflectionResult(
                reflection = "As you prepare for sleep tonight, let your mind dwell on the blessing of $userInput. In recognizing this moment of goodness, you are acknowledging God's steady, unyielding hand in your life.",
                prayer = "Father, thank You for $userInput. I lay down every unresolved task and quiet my busy mind. Amen."
            )
        }
    }

    /**
     * Generates a supportive, biblically-grounded prayer response for a given request.
     */
    suspend fun generatePrayerResponse(prayerRequest: String): PrayerCompanionResponse = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val request = prayerRequest.ifBlank { "strength and peace for today" }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is placeholder or missing. Falling back to offline prayer response.")
            return@withContext PrayerCompanionResponse(
                response = "Thank you for sharing your heart and opening up about this request. In moments of need, it is a profound privilege to approach the throne of grace with confidence. Please know that God hears the quietest whisper of your heart, and He is deeply moved by your needs. You are never walking this path alone.",
                scripture = "Philippians 4:6 — 'Do not be anxious about anything, but in every situation, by prayer and petition, with thanksgiving, present your requests to God.'",
                customPrayer = "Heavenly Father, I bring this precious soul before You today. You know the exact weight of their request: '$request'. I pray that You would wrap them in Your perfect, comforting presence right now. Grant them supernatural peace, wisdom, and the absolute assurance of Your loving care. Strengthen their faith and make Your presence clear to them today. In Jesus' name, Amen."
            )
        }

        val prompt = """
            You are a supportive, deeply compassionate, and biblically-grounded Christian prayer partner.
            The user has submitted this prayer request: "$request".
            Generate a deeply encouraging, loving response, a relevant comforting Bible verse (with text written out), and a specific, heartfelt, custom-written prayer specifically addressing their request.
            
            Return ONLY a valid JSON object matching this schema exactly:
            {
              "response": "A highly supportive, empathetic, loving response (about 1-2 paragraphs) acknowledging their request.",
              "scripture": "A beautiful, relevant comforting Bible verse written out fully with reference (e.g., Psalm 55:22 — 'Cast your cares on the Lord...')",
              "customPrayer": "A beautiful, heartfelt, personalized custom prayer specifically addressing their request: '$request'."
            }
            
            CRITICAL: Return ONLY raw JSON without any markdown formatting or backticks (no ```json ... ``` wrapper). Do not include any text before or after the JSON. Provide gentle Christian spiritual encouragement, not professional therapy, medical advice, or prophecy.
        """.trimIndent()

        try {
            val partsArray = JSONArray().put(JSONObject().put("text", prompt))
            val contentObject = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObject)
            val generationConfig = JSONObject().put("responseMimeType", "application/json")
            val requestBodyJson = JSONObject().put("contents", contentsArray).put("generationConfig", generationConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)
            val url = "$BASE_URL?key=$apiKey"
            val requestBuilder = Request.Builder().url(url).post(requestBody).build()

            client.newCall(requestBuilder).execute().use { response ->
                if (!response.isSuccessful) throw Exception("API call failed")
                val bodyString = response.body?.string() ?: throw Exception("Response body is empty")
                
                val jsonResponse = JSONObject(bodyString)
                val rawText = jsonResponse.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").trim()

                var cleaned = rawText
                if (cleaned.startsWith("```json")) {
                    cleaned = cleaned.substringAfter("```json").substringBeforeLast("```").trim()
                } else if (cleaned.startsWith("```")) {
                    cleaned = cleaned.substringAfter("```").substringBeforeLast("```").trim()
                }

                val devJson = JSONObject(cleaned)
                return@withContext PrayerCompanionResponse(
                    response = devJson.optString("response", "Thank you for sharing your heart. Please know that God hears the quietest whisper of your heart, and He is deeply moved by your needs."),
                    scripture = devJson.optString("scripture", "Philippians 4:6 — 'Do not be anxious about anything, but in every situation, by prayer and petition, with thanksgiving, present your requests to God.'"),
                    customPrayer = devJson.optString("customPrayer", "Heavenly Father, I pray that You would wrap this precious soul in Your perfect, comforting presence right now. Amen.")
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating AI prayer companion: ${e.message}", e)
            return@withContext PrayerCompanionResponse(
                response = "Thank you for sharing your heart. Please know that God hears the quietest whisper of your heart, and He is deeply moved by your needs.",
                scripture = "Philippians 4:6 — 'Do not be anxious about anything, but in every situation, by prayer and petition, with thanksgiving, present your requests to God.'",
                customPrayer = "Heavenly Father, I bring this precious soul before You today. I pray that You would wrap them in Your perfect, comforting presence right now. Amen."
            )
        }
    }
}
