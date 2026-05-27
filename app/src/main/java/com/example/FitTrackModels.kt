package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

// --- DOMAIN MODELS ---

data class UserProfile(
    val name: String = "",
    val age: Int = 22,
    val gender: String = "M", // M / F
    val heightCm: Double = 170.0,
    val weightKg: Double = 70.0,
    val objective: String = "músculo", // músculo/grasa/fuerza/condición
    val daysPerWeek: Int = 4, // 2-6
    val bodyShape: String = "thin", // thin/athletic/round/mixed
    val weightGain: String = "moderate", // hard/moderate/easy/veryEasy
    val metabolism: String = "normal", // fast/normal/slow
    val sleepHours: Int = 7, // 5-9
    val stressLevel: String = "bajo", // bajo/medio/alto
    val dietType: String = "equilibrada", // estricta/equilibrada/flexible/libre
    val injuriesDetail: String = "ninguna",
    val isSetupComplete: Boolean = false,
    val somatotypeType: String = "mesomorfo" // calculated
) {
    // Calculadora de Somatotipo
    fun calculateSomatotype(): String {
        var ecto = 0
        var meso = 0
        var endo = 0
        val bmi = weightKg / ((heightCm / 100.0) * (heightCm / 100.0))
        
        if (bmi < 18.5) {
            ecto += 3
        } else if (bmi < 22) {
            ecto += 1
            meso += 2
        } else if (bmi < 25) {
            meso += 3
        } else if (bmi < 28) {
            meso += 1
            endo += 2
        } else {
            endo += 3
        }

        if (bodyShape == "thin") ecto += 2
        else if (bodyShape == "athletic") meso += 2
        else if (bodyShape == "round") endo += 2

        if (weightGain == "hard") ecto += 2
        else if (weightGain == "easy") meso += 2
        else if (weightGain == "veryEasy") endo += 3

        if (metabolism == "fast") ecto += 2
        else if (metabolism == "slow") endo += 2

        val mx = maxOf(ecto, meso, endo)
        if (ecto == mx && meso >= mx - 2 && meso > endo) return "ecto-meso"
        if (meso == mx && endo >= mx - 2) return "meso-endo"
        if (ecto == mx && endo >= mx - 2) return "skinny-fat"
        if (ecto == mx) return "ectomorfo"
        if (meso == mx) return "mesomorfo"
        return "endomorfo"
    }

    // Mifflin-St Jeor core calculations:
    fun calculateMacros(isWorkoutDay: Boolean): NutritionNeeds {
        val bmr = 10 * weightKg + 6.25 * heightCm - 5 * age + (if (gender == "M") 5.0 else -161.0)
        val tdee = bmr * 1.55
        val targetKcal = Math.round(tdee + 350.0 + (if (isWorkoutDay) 80.0 else 0.0)).toInt()
        val protein = Math.round(weightKg * 2.2).toInt() // 2.2g/kg
        val carbs = Math.round((targetKcal * 0.45) / 4.0).toInt()
        val fat = Math.round((targetKcal * 0.25) / 9.0).toInt()
        return NutritionNeeds(targetKcal, protein, carbs, fat)
    }
}

data class NutritionNeeds(
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class MealItem(
    val id: String,
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val category: String, // proteina|carbohidrato|grasa|fruta|verdura|lacteo|otro
    val portion: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val aiAnalyzed: Boolean = false
)

data class WorkoutSession(
    val id: String,
    val name: String,
    val dateString: String,
    val xpGained: Int,
    val totalVolumeKg: Double,
    val totalSeries: Int,
    val musclesWorked: List<String> // list of muscle keys
)

data class WeightRecord(
    val dateString: String,
    val weightKg: Double
)

data class RPGUpgradeState(
    val totalXp: Int = 0,
    val currentLevel: Int = 1,
    val activeOutfitId: String = "ov_basic_shirt"
) {
    fun getRank(): RpgRank {
        return getRankByXp(totalXp)
    }

    fun getXpProgress(): Float {
        val rank = getRank()
        val range = rank.max - rank.min
        if (range <= 0) return 1f
        val completed = totalXp - rank.min
        return (completed.toFloat() / range.toFloat()).coerceIn(0f, 1f)
    }
}

// --- RPG RANKS SYSTEM ---

data class RpgRank(
    val rank: String,
    val min: Int,
    val max: Int,
    val color: Color,
    val labelSpanish: String
)

val RANKS = listOf(
    RpgRank("E", 0, 500, Color(0xFF9CA3AF), "Cazador de Rango E (Novato)"),
    RpgRank("D", 500, 1500, Color(0xFF10B981), "Cazador de Rango D (Iniciado)"),
    RpgRank("C", 1500, 3500, Color(0xFF3B82F6), "Cazador de Rango C (Experimentado)"),
    RpgRank("B", 3500, 7000, Color(0xFF8B5CF6), "Cazador de Rango B (Vanguardia)"),
    RpgRank("A", 7000, 14000, Color(0xFFF59E0B), "Cazador de Rango A (Frenesí)"),
    RpgRank("S", 14000, 28000, Color(0xFFEF4444), "Cazador de Rango S (Despertado)"),
    RpgRank("SS", 28000, 50000, Color(0xFF39FF14), "Cazador de Rango SS (Supremo)"),
    RpgRank("SSS", 50000, 99999, Color(0xFFFFFFFF), "Monarca de las Sombras (Rango SSS)")
)

fun getRankByXp(xp: Int): RpgRank {
    return RANKS.reversed().find { xp >= it.min } ?: RANKS[0]
}

// --- OUTFITS COSMETICS ---

data class CosmeticOutfit(
    val id: String,
    val name: String,
    val reqRank: String,
    val description: String,
    val badgeIconHtml: String, // description label or asset
    val levelRequired: Int
)

val OUTFITS = listOf(
    CosmeticOutfit("ov_basic_shirt", "Camiseta Básica + Shorts", "E", "Camiseta de entrenamiento inicial en colores oscuros lisos.", "👕", 1),
    CosmeticOutfit("ov_striped_sport", "Conjunto de Rayas + Sudadera", "D", "Sudaderas ligeras que demuestran regularidad deportiva.", "🧥", 2),
    CosmeticOutfit("ov_compression_pro", "Ropa de Compresión de Élite", "C", "Armas ajustadas de marca profesional. Estilo Pro.", "💪", 3),
    CosmeticOutfit("ov_elegant_suit", "Traje Formal de Monarca", "A", "Gala y formalidad absoluta. Chaqueta de solapa y corbata icónica de las sombras.", "👔", 4)
)

// --- ACTIONS & EXERCISE LIST ---

data class PredefinedExercise(
    val name: String,
    val musclesWorked: List<String>, // Chest/Pecho, Shoulders/Hombros, Biceps, Triceps, Abs, Back/Espalda, Glutes/Gluteos, Quads, Hamstrings/Isquios, Calves/Gemelos
    val categoryColor: Color,
    val estKcalPerSet: Int = 12,
    val youtubeUrl: String
)

// Core pre-configured exercises (17)
val EXERCISES_DATABASE = listOf(
    PredefinedExercise("Press Banca Plano", listOf("pecho", "triceps"), MusclePechoColor, 12, "https://www.youtube.com/watch?v=gRVjAtPip0Y"),
    PredefinedExercise("Sentadilla con Barra", listOf("cuadriceps", "gluteos"), MusclePiernasColor, 12, "https://www.youtube.com/watch?v=F3_gL7N6LdE"),
    PredefinedExercise("Peso Muerto Rumano", listOf("isquiotibiales", "espalda", "gluteos"), MusclePiernasColor, 12, "https://www.youtube.com/watch?v=Pn9vT-XFidk"),
    PredefinedExercise("Dominadas Pronas / Supinas", listOf("espalda", "biceps"), MuscleEspaldaColor, 12, "https://www.youtube.com/watch?v=3YvfRx31xMc"),
    PredefinedExercise("Press Militar con Barra", listOf("hombros", "triceps"), MuscleHombrosColor, 12, "https://www.youtube.com/watch?v=2yjwHevYGHM"),
    PredefinedExercise("Curl de Bíceps con Barra", listOf("biceps"), MuscleBicepsColor, 12, "https://www.youtube.com/watch?v=i1YgFZB6alI"),
    PredefinedExercise("Extensión de Tríceps Polea", listOf("triceps"), MuscleTricepsColor, 12, "https://www.youtube.com/watch?v=2-LAMcpzODU"),
    PredefinedExercise("Elevaciones Laterales", listOf("hombros"), MuscleHombrosColor, 12, "https://www.youtube.com/watch?v=3VcKaX81Cys"),
    PredefinedExercise("Crunches Abdominales", listOf("abdominales"), MuscleAbdomenColor, 12, "https://www.youtube.com/watch?v=Xyd_fa5zoEU"),
    PredefinedExercise("Elevación de Piernas Colgado", listOf("abdominales"), MuscleAbdomenColor, 12, "https://www.youtube.com/watch?v=uK8f9re8Uoc"),
    PredefinedExercise("Zancadas Dinámicas (Lunges)", listOf("cuadriceps", "gluteos"), MusclePiernasColor, 12, "https://www.youtube.com/watch?v=COKYgQd8j78"),
    PredefinedExercise("Elevación de Talones (Gemelos)", listOf("gemelos"), MuscleGemelosColor, 12, "https://www.youtube.com/watch?v=t5SgPhR4iLg"),
    PredefinedExercise("Press Inclinado con Mancuernas", listOf("pecho", "hombros"), MusclePechoColor, 12, "https://www.youtube.com/watch?v=8iP0KgnX_W4"),
    PredefinedExercise("Remo con Barra", listOf("espalda", "biceps"), MuscleEspaldaColor, 12, "https://www.youtube.com/watch?v=S37_9_G82bM"),
    PredefinedExercise("Face Pulls con Cable", listOf("hombros", "espalda"), MuscleHombrosColor, 12, "https://www.youtube.com/watch?v=0Po47vvj9g4"),
    PredefinedExercise("Prensa de Piernas inclinada", listOf("cuadriceps", "gluteos"), MusclePiernasColor, 12, "https://www.youtube.com/watch?v=yY7Lbe9gHqg"),
    PredefinedExercise("Zancadas para Isquios y Glúteos", listOf("isquiotibiales", "gluteos"), MusclePiernasColor, 12, "https://www.youtube.com/watch?v=Ff6U1IoxPvw")
)

// Cycles metadata:
// C1: INICIACIÓN (30 días) → C2: ASCENSO (40 días) → C3: UMBRAL → C4: DESPERTAR → C5: DOMINACIÓN (45 días c/u)
data class RoutineCycle(
    val id: String,
    val name: String,
    val durationDays: Int,
    val description: String
)

val ROUTINE_CYCLES = listOf(
    RoutineCycle("C1", "INICIACIÓN", 30, "Condicionamiento general de tu despertar físico."),
    RoutineCycle("C2", "ASCENSO", 40, "Aumento progresivo del volumen de carga, rompiendo límites de novato."),
    RoutineCycle("C3", "UMBRAL", 45, "Cruza al reino de los cazadores de alto rango. Resistencia absoluta."),
    RoutineCycle("C4", "DESPERTAR", 45, "Reconfiguración total de fuerza. Acceso a técnicas especializadas."),
    RoutineCycle("C5", "DOMINACIÓN", 45, "Control supremo de tu físico. Rango S asegurado.")
)
