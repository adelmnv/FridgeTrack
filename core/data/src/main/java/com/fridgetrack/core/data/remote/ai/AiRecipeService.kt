package com.fridgetrack.core.data.remote.ai

import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.model.RecipeDifficulty
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Named

class AiRecipeService @Inject constructor(
    private val okHttpClient: OkHttpClient,
    @Named("groq_api_key") private val apiKey: String
) {
    private val gson = Gson()
    private val baseUrl = "https://api.groq.com/openai/v1/chat/completions"

    suspend fun generateRecipe(
        availableIngredients: List<String>,
        prioritizeExpiring: Boolean,
        difficulty: RecipeDifficulty?,
        maxCookingTimeMinutes: Int?,
        feedback: String?
    ): Result<Recipe> = runCatching {

        val prompt = buildPrompt(
            availableIngredients,
            prioritizeExpiring,
            difficulty,
            maxCookingTimeMinutes,
            feedback
        )

        val requestBody = gson.toJson(
            mapOf(
                "model" to "llama-3.3-70b-versatile",
                "messages" to listOf(
                    mapOf(
                        "role" to "system",
                        "content" to "You are a helpful cooking assistant. Always respond with valid JSON only, no markdown, no extra text."
                    ),
                    mapOf(
                        "role" to "user",
                        "content" to prompt
                    )
                ),
                "temperature" to 0.7,
                "max_tokens" to 1024
            )
        )

        val request = Request.Builder()
            .url(baseUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()

        val response = withContext(Dispatchers.IO) {
            okHttpClient.newCall(request).execute()
        }

        val responseBody = response.body?.string()
            ?: error("Empty response from Groq")

        if (!response.isSuccessful) {
            error("Groq API error ${response.code}: $responseBody")
        }

        val groqResponse = gson.fromJson(responseBody, GroqApiResponse::class.java)
        val text = groqResponse.choices
            ?.firstOrNull()
            ?.message
            ?.content
            ?: error("No text in Groq response")

        val jsonString = extractJson(text)
        val recipeResponse = gson.fromJson(jsonString, RecipeResponse::class.java)

        Recipe(
            title = recipeResponse.title,
            description = recipeResponse.description,
            ingredients = recipeResponse.ingredients,
            steps = recipeResponse.steps,
            cookingTimeMinutes = recipeResponse.cookingTimeMinutes,
            difficulty = runCatching {
                RecipeDifficulty.valueOf(recipeResponse.difficulty.uppercase())
            }.getOrDefault(RecipeDifficulty.EASY)
        )
    }

    private fun buildPrompt(
        ingredients: List<String>,
        prioritizeExpiring: Boolean,
        difficulty: RecipeDifficulty?,
        maxCookingTimeMinutes: Int?,
        feedback: String?
    ): String = buildString {
        appendLine("Generate a recipe based on these available ingredients:")
        appendLine(ingredients.joinToString(", "))
        appendLine()
        if (prioritizeExpiring) {
            appendLine("IMPORTANT: Prioritize using ingredients marked as 'expiring soon'.")
        }
        if (difficulty != null) {
            appendLine("Difficulty level: ${difficulty.displayName}")
        }
        if (maxCookingTimeMinutes != null) {
            appendLine("Maximum cooking time: $maxCookingTimeMinutes minutes")
        }
        if (feedback != null) {
            appendLine("User feedback to apply: $feedback")
        }
        appendLine()
        appendLine("Respond with ONLY this JSON structure, no other text:")
        appendLine("""{"title":"Recipe name","description":"Short description","ingredients":["ingredient with amount"],"steps":["Step instruction"],"cookingTimeMinutes":30,"difficulty":"EASY"}""")
        appendLine("difficulty must be one of: EASY, MEDIUM, HARD")
    }

    private fun extractJson(text: String): String {
        val jsonRegex = Regex("\\{[\\s\\S]*\\}")
        return jsonRegex.find(text)?.value ?: text
    }
}

// Groq response models (OpenAI-compatible format)
private data class GroqApiResponse(
    val choices: List<GroqChoice>?
)

private data class GroqChoice(
    val message: GroqMessage?
)

private data class GroqMessage(
    val content: String?
)

private data class RecipeResponse(
    val title: String,
    val description: String,
    val ingredients: List<String>,
    val steps: List<String>,
    @SerializedName("cookingTimeMinutes")
    val cookingTimeMinutes: Int,
    val difficulty: String
)