package com.example

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object FitTrackFoodAnalyzer {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val mealAdapter = moshi.adapter(MealItem::class.java)

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Key function to analyze food text
    suspend fun analyzeFood(text: String): MealItem = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Fallback immediately to offline database if key is missing or is templated
            return@withContext getOfflineFallback(text)
        }

        val prompt = """
            Analiza este alimento y devuelve SOLO un objeto JSON válido, sin delimitadores ```json ni texto adicional:
            "$text"
            Esquema:
            {"name":"Nombre descriptivo largo del plato","calories":250,"protein":15,"carbs":30,"fat":8,"category":"proteina|carbohidrato|grasa|fruta|verdura|lacteo|otro","portion":"1 porción estándar"}
        """.trimIndent()

        // Setup the Gemini request body manually using JSON as specified in the gemini-api REST guidelines
        val jsonRequest = JSONObject().apply {
            put("contents", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
            // Force strict JSON mode using generationConfig
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.1)
            })
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toString().toRequestBody(mediaType)
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (!bodyString.isNullOrEmpty()) {
                        val rootJson = JSONObject(bodyString)
                        val candidates = rootJson.optJSONArray("candidates")
                        val firstCandidate = candidates?.optJSONObject(0)
                        val contentObj = firstCandidate?.optJSONObject("content")
                        val partsArr = contentObj?.optJSONArray("parts")
                        val textPart = partsArr?.optJSONObject(0)?.optString("text")

                        if (!textPart.isNullOrEmpty()) {
                            val cleanJson = textPart.trim()
                            val parsedObj = JSONObject(cleanJson)
                            
                            val name = parsedObj.optString("name", text)
                            val calories = parsedObj.optInt("calories", 0)
                            val protein = parsedObj.optInt("protein", 0)
                            val carbs = parsedObj.optInt("carbs", 0)
                            val fat = parsedObj.optInt("fat", 0)
                            val category = parsedObj.optString("category", "otro")
                            val portion = parsedObj.optString("portion", "1 unidad")

                            return@withContext MealItem(
                                id = "ai_${System.currentTimeMillis()}",
                                name = name,
                                calories = calories,
                                protein = protein,
                                carbs = carbs,
                                fat = fat,
                                category = category,
                                portion = portion,
                                aiAnalyzed = true
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Return offline database match if API fails
        return@withContext getOfflineFallback(text)
    }

    // Recommendation logic fallback or generator based on missing macros
    suspend fun getFoodRecommendations(
        calLeft: Int,
        protLeft: Int,
        workoutDay: Boolean,
        userWeight: Double
    ): List<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getLocalStructuredRecommendations(calLeft, protLeft)
        }

        val prompt = """
            Genera 3 recomendaciones de suplementación o alimentos hiperproteicos de estilo RPG Solo Leveling basadas en este estado de nutrición actual del cazador:
            - Calorías restantes para completar la meta del día: $calLeft Kcal
            - Proteínas restantes para la meta: $protLeft g
            - Día de entrenamiento activo: ${if (workoutDay) "SÍ" else "NO"}
            - Peso corporal del cazador: $userWeight kg

            Devuelve EXACTAMENTE un arreglo JSON con 3 strings descriptivos en español, sin delimitadores ```json ni markdown. Ejemplo:
            ["Elixir de Pechuga a la Plancha: Consigue +30g de Proteína para sanar tus músculos.", "Poción de Hidratación Griega: Yogur con nueces para +10g Grasa óptima.", "Frenesí de Carbohidratos: 100g de avena para recargar la barra de Maná/Energía musculación."]
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            put("contents", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.8)
            })
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toString().toRequestBody(mediaType)
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (!bodyString.isNullOrEmpty()) {
                        val rootJson = JSONObject(bodyString)
                        val candidates = rootJson.optJSONArray("candidates")
                        val firstCandidate = candidates?.optJSONObject(0)
                        val contentObj = firstCandidate?.optJSONObject("content")
                        val partsArr = contentObj?.optJSONArray("parts")
                        val textPart = partsArr?.optJSONObject(0)?.optString("text")

                        if (!textPart.isNullOrEmpty()) {
                            val jsonArray = org.json.JSONArray(textPart.trim())
                            val list = mutableListOf<String>()
                            for (i in 0 until jsonArray.length()) {
                                list.add(jsonArray.getString(i))
                            }
                            if (list.size == 3) {
                                return@withContext list
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext getLocalStructuredRecommendations(calLeft, protLeft)
    }

    private fun getOfflineFallback(text: String): MealItem {
        val matched = FitTrackOfflineFoodDB.searchFoodOffline(text)
        if (matched != null) {
            return matched.copy(id = "offline_${System.currentTimeMillis()}")
        }
        // Creative estimate based on the words if no match found
        val isDoubleProtValues = text.contains("carne", true) || text.contains("pollo", true) || text.contains("pescado", true) || text.contains("huevos", true) || text.contains("atun", true) || text.contains("proteina", true)
        val isCarbValues = text.contains("pan", true) || text.contains("arroz", true) || text.contains("pasta", true) || text.contains("papa", true) || text.contains("yuca", true) || text.contains("platano", true)
        
        return MealItem(
            id = "est_${System.currentTimeMillis()}",
            name = text,
            calories = if (isDoubleProtValues) 220 else if (isCarbValues) 160 else 110,
            protein = if (isDoubleProtValues) 24 else if (isCarbValues) 3 else 2,
            carbs = if (isCarbValues) 32 else if (isDoubleProtValues) 1 else 10,
            fat = if (isDoubleProtValues) 9 else if (isCarbValues) 1 else 4,
            category = if (isDoubleProtValues) "proteina" else if (isCarbValues) "carbohidrato" else "otro",
            portion = "1 porción (Estimado Local)",
            aiAnalyzed = false
        )
    }

    private fun getLocalStructuredRecommendations(calLeft: Int, protLeft: Int): List<String> {
        val list = mutableListOf<String>()
        if (protLeft > 30) {
            list.add("🥩 Elixir del Monarca: Bebe un batido de Whey Protein o prepara Pechuga de Pollo para suplir +30g de proteínas inmediatamente.")
        } else if (protLeft > 10) {
            list.add("🍳 Ración de Sanación Rápida: Consume 3 Huevos Cocidos u 150g de Yogur Griego para curar tus micro-roturas (+15g Proteínas).")
        } else {
            list.add("🥗 Poción de Regeneración Verde: Añade ensalada fresca mixta con aceite de oliva para micronutrientes equilibrados.")
        }

        if (calLeft > 400) {
            list.add("🍚 Carga de Mana Pesado: Prepara 120g de Arroz Integral o un buen tazón de Avena con mantequilla de maní para restaurar 450 Kcal de energía.")
        } else if (calLeft > 100) {
            list.add("🍌 Fruta Despertada: Come un Plátano ó una Manzana con Nueces para aumentar tus Kcal vitales sin exceder tu meta.")
        } else {
            list.add("💧 Hidratación Máxima: Enfoque absoluto en agua y descanso térmico para el ciclo de mañana.")
        }

        list.add("🏋️ Misión Secundaría: Completa tus series de gemelos e isquiotibiales para un balance óptimo de stats STR/VIT.")
        return list.take(3)
    }
}
