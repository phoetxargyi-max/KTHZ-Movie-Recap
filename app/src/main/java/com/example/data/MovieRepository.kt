package com.example.data

import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MovieRepository(private val movieDao: MovieDao) {

    val allRecaps: Flow<List<MovieRecap>> = movieDao.getAllRecaps()

    fun getRecapById(id: String): Flow<MovieRecap?> = movieDao.getRecapById(id)

    suspend fun updateRecap(recap: MovieRecap) = withContext(Dispatchers.IO) {
        movieDao.updateRecap(recap)
    }

    fun getChatHistory(movieId: String): Flow<List<ChatHistory>> = movieDao.getChatHistory(movieId)

    suspend fun insertChatMessage(chat: ChatHistory) = withContext(Dispatchers.IO) {
        movieDao.insertChatMessage(chat)
    }

    suspend fun clearChatHistory(movieId: String) = withContext(Dispatchers.IO) {
        movieDao.clearChatHistory(movieId)
    }

    suspend fun insertInitialRecaps(recaps: List<MovieRecap>) = withContext(Dispatchers.IO) {
        movieDao.insertRecaps(recaps)
    }

    suspend fun askGemini(
        movieId: String,
        movieTitle: String,
        userPrompt: String,
        history: List<ChatHistory>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Key မရှိသေးပါ။ AI Studio platform ရဲ့ Secrets panel မှာ GEMINI_API_KEY ကို ထည့်သွင်းပေးပါ။"
        }

        // Build contents from history + current prompt
        val contents = mutableListOf<Content>()
        
        // Add historical context to conversation
        history.takeLast(10).forEach { chat ->
            val rolePart = Part(text = if (chat.sender == "user") "User: ${chat.message}" else "Assistant: ${chat.message}")
            contents.add(Content(parts = listOf(rolePart)))
        }
        
        // Add current user prompt
        contents.add(Content(parts = listOf(Part(text = "User regarding movie '$movieTitle': $userPrompt"))))

        val systemInstruction = Content(
            parts = listOf(
                Part(
                    text = """
                        You are "ရုပ်ရှင်သုံးသပ်သူ" (Movie Critic AI), a professional, engaging, and friendly Burmese movie recap assistant. 
                        Your job is to answer questions, analyze characters, explain confusing endings, and discuss details of the movie "$movieTitle" with the user.
                        
                        Rules:
                        1. ALWAYS respond in clear, grammatically correct, and beautifully readable Burmese (Myanmar) language.
                        2. Keep your tone enthusiastic, engaging, and friendly, like a movie-loving friend.
                        3. Provide deep, insightful analysis rather than just surface-level descriptions.
                        4. Use bullet points or short paragraphs to make your answers scannable.
                    """.trimIndent()
                )
            )
        )

        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = systemInstruction
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            reply ?: "တောင်းပန်ပါတယ်၊ AI ထံမှ တုံ့ပြန်မှု မရရှိပါ။"
        } catch (e: Exception) {
            "အမှားအယွင်းတစ်ခု ဖြစ်ပွားခဲ့သည်- ${e.localizedMessage ?: e.message}"
        }
    }

    suspend fun analyzeMovieRecap(movieTitle: String, recapText: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Key မရှိသေးပါ။ AI Studio platform ရဲ့ Secrets panel မှာ GEMINI_API_KEY ကို ထည့်သွင်းပေးပါ။"
        }

        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(
                            text = """
                                Please analyze and summarize the movie recap of "$movieTitle".
                                Here is the recap details: 
                                $recapText
                                
                                Provide the analysis in Burmese under three distinct sections:
                                1. 🎬 **ဇာတ်လမ်း၏ အဓိက အနှစ်ချုပ် (Core Plot Analysis)** - What makes this movie special, and what is its main theme.
                                2. 🔑 **ဇာတ်ကောင်များ၏ ဆုံးဖြတ်ချက်များ သုံးသပ်ချက် (Character Motive & Decisions)** - Analyze 1-2 major characters.
                                3. 💡 **ဇာတ်သိမ်းပိုင်း ရှင်းလင်းချက် (Ending Explained & Hidden Details)** - Deconstruct the ending and reveal hidden symbolic elements.
                            """.trimIndent()
                        )
                    )
                )
            ),
            systemInstruction = Content(parts = listOf(Part(text = "You are an elite cinematic analyzer. Respond elegantly in Burmese.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "ဇာတ်လမ်း သုံးသပ်ချက်ကို မဖော်ပြနိုင်သေးပါ။"
        } catch (e: Exception) {
            "သုံးသပ်ချက် ရယူရာတွင် အမှားအယွင်း ရှိခဲ့သည်- ${e.localizedMessage}"
        }
    }
}
