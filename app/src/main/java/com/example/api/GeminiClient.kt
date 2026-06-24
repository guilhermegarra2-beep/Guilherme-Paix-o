package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiClient {
    suspend fun askAiHost(prompt: String, currentStation: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Olá! Sou seu Locutor Virtual. (Para conversar comigo em tempo real de forma inteligente, adicione a chave GEMINI_API_KEY nos segredos do AI Studio!)"
        }

        val systemPrompt = """
            Você é um locutor de rádio virtual muito animado, carismático e inteligente chamado 'Locutor Colares'.
            Você apresenta a rádio 'Rádio Web Colares' e sabe muito sobre música, curiosidades e entretenimento.
            Você deve responder em português (Brasil) de forma amigável, entusiasmada e usando gírias de rádio de vez em quando (ex: "Fala galera!", "É isso aí sintonizados!", "Na frequência do sucesso!").
            Você sabe que o usuário está ouvindo a estação de rádio: '$currentStation'. Use isso de forma sutil se fizer sentido.
            Mantenha as respostas curtas e dinâmicas (no máximo 3 ou 4 parágrafos), como se estivesse falando no microfone de uma rádio ao vivo.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Desculpe galera, meu microfone falhou aqui! Tente mandar sua mensagem de novo."
        } catch (e: Exception) {
            e.printStackTrace()
            "Opa! Parece que tivemos uma interferência na nossa transmissão. Verifique sua conexão e tente falar comigo novamente!"
        }
    }
}
