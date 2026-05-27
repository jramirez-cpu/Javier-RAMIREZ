package com.example

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FitTrackMasterApp()
            }
        }
    }
}

@Composable
fun FitTrackMasterApp() {
    val context = LocalContext.current
    val preferences = remember { FitTrackPreferences(context) }

    // Reactive Profile state
    var profile by remember { mutableStateOf(preferences.getProfile()) }
    // Reactive RPG state
    var rpgState by remember { mutableStateOf(preferences.getRpgState()) }
    // Reactive logs
    var workoutLogs by remember { mutableStateOf(preferences.getWorkoutLogs()) }
    // Reactive muscle accumulator
    var muscleVols by remember { mutableStateOf(preferences.getMuscleVolumes()) }
    // Reactive weights history
    var weightHistory by remember { mutableStateOf(preferences.getWeightHistory()) }
    // Chosen rest day
    var restDayChoice by remember { mutableStateOf(preferences.getRestDayChoice()) }

    // System Date String for meals
    val todayDateString = remember {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.format(Date())
    }
    // Reactive logged meals
    var loggedMealsForDate by remember { mutableStateOf(preferences.getMealsForDate(todayDateString)) }

    // Online check state
    var isOnline by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        isOnline = inspectNetworkAvailable(context)
    }

    // Daily Splash Overlay state
    var showSplashState by remember { mutableStateOf(false) }
    LaunchedEffect(profile.isSetupComplete) {
        if (profile.isSetupComplete) {
            val lastSplash = preferences.getLastSplashDate()
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            if (lastSplash != todayStr) {
                showSplashState = true
                preferences.saveLastSplashDate(todayStr)
            }
        }
    }

    // Interactive active page tab: "cuerpo" | "nutrition" | "progreso" | "musica" | "frases" | "ajustes"
    var activeTab by remember { mutableStateOf("cuerpo") }

    // Quotes favorites set
    var quoteFavorites by remember { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(Unit) {
         quoteFavorites = context.getSharedPreferences("ft_quotes", Context.MODE_PRIVATE)
             .getStringSet("fav_set", emptySet()) ?: emptySet()
    }

    // Onboarding redirection check
    if (!profile.isSetupComplete) {
        OnboardingScreen(
            currentProfile = profile,
            onComplete = { completed ->
                profile = completed
                preferences.saveProfile(completed)
                
                // Set initial weights log
                val initialWeights = listOf(WeightRecord(todayDateString, completed.weightKg))
                weightHistory = initialWeights
                preferences.saveWeightHistory(initialWeights)

                // Level Up celebration vibe
                FitTrackSynth.playWorkoutSavedFanfare()
                Toast.makeText(context, "SISTEMA: Cazador despierto registrado con éxito.", Toast.LENGTH_LONG).show()
            }
        )
    } else if (showSplashState) {
        DisciplineSplashScreen(
            onDismiss = { showSplashState = false }
        )
    } else {
        // MAIN COHESIVE ROOT SCREEN
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark)
                .safeDrawingPadding(),
            bottomBar = {
                FitTrackBottomNavigationBar(
                    activeTab = activeTab,
                    onTabSelected = { 
                        activeTab = it 
                        FitTrackSynth.playLowTick()
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(BgDark)
            ) {
                // Check if today matches the selected rest day to present banner
                val isTodayRest = checkIsTodayRestDay(restDayChoice)
                if (isTodayRest) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E2E23))
                            .border(1.dp, NeonGreen, RoundedCornerShape(0.dp))
                            .padding(vertical = 10.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔋", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Hoy es tu día de descanso, ¡recupérate!",
                                color = NeonGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // SCREEN ROUTING SWITCH
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (activeTab) {
                        "cuerpo" -> {
                            FitTrackAvatarView(
                                volumes = muscleVols,
                                activeOutfitId = rpgState.activeOutfitId,
                                unlockedOutfitIds = setOf("ov_basic_shirt"), // core default
                                userXp = rpgState.totalXp,
                                userLevel = rpgState.currentLevel,
                                onUnlockOutfit = { outfitId ->
                                    val nextState = rpgState.copy(activeOutfitId = outfitId)
                                    rpgState = nextState
                                    preferences.saveRpgState(nextState)
                                },
                                onSelectOutfit = { outfitId ->
                                    val nextState = rpgState.copy(activeOutfitId = outfitId)
                                    rpgState = nextState
                                    preferences.saveRpgState(nextState)
                                },
                                onAddWorkoutSession = { session, addedVols ->
                                    // 1. Save training session log
                                    val newList = workoutLogs.toMutableList()
                                    newList.add(session)
                                    workoutLogs = newList
                                    preferences.saveWorkoutLogs(newList)

                                    // 2. Accumulate muscle series volumes
                                    val nextVolMap = muscleVols.toMutableMap()
                                    addedVols.forEach { (muscle, seriesCount) ->
                                        val existing = nextVolMap[muscle] ?: 0
                                        nextVolMap[muscle] = existing + seriesCount
                                    }
                                    muscleVols = nextVolMap
                                    preferences.saveMuscleVolumes(nextVolMap)

                                    // 3. Accumulate RPG XP points and Level Progress
                                    val prevLvl = rpgState.currentLevel
                                    val nextXp = rpgState.totalXp + session.xpGained
                                    val nextLvl = 1 + (nextXp / 500) // 500 XP per level threshold

                                    if (nextLvl > prevLvl) {
                                        // GIGANTIC LEVEL UP FEEDBACK!
                                        Toast.makeText(context, "SISTEMA: ¡HAS SUBIDO DE NIVEL! Rango superior alcanzado.", Toast.LENGTH_LONG).show()
                                    }

                                    val nextState = rpgState.copy(
                                        totalXp = nextXp,
                                        currentLevel = nextLvl
                                    )
                                    rpgState = nextState
                                    preferences.saveRpgState(nextState)
                                },
                                isTtsEnabled = preferences.getTtsEnabled()
                            )
                        }
                        "nutrition" -> {
                            NutritionTabScreen(
                                profile = profile,
                                isOnline = isOnline,
                                loggedMeals = loggedMealsForDate,
                                onAddMeal = { meal ->
                                    val updated = loggedMealsForDate.toMutableList()
                                    updated.add(meal)
                                    loggedMealsForDate = updated
                                    preferences.saveMealsForDate(todayDateString, updated)
                                },
                                onDeleteMeal = { mealId ->
                                    val updated = loggedMealsForDate.filterNot { it.id == mealId }
                                    loggedMealsForDate = updated
                                    preferences.saveMealsForDate(todayDateString, updated)
                                    FitTrackSynth.playLowTick()
                                },
                                preferences = preferences
                            )
                        }
                        "progreso" -> {
                            ProgressTabScreen(
                                xpState = rpgState,
                                workoutLogs = workoutLogs,
                                weightHistory = weightHistory,
                                onAddWeightLog = { addedWeight ->
                                    val hist = weightHistory.toMutableList()
                                    hist.add(WeightRecord(todayDateString, addedWeight))
                                    weightHistory = hist
                                    preferences.saveWeightHistory(hist)

                                    // Mirror update user profile height/weights parameters
                                    val prof = profile.copy(weightKg = addedWeight)
                                    profile = prof
                                    preferences.saveProfile(prof)
                                },
                                profile = profile
                            )
                        }
                        "musica" -> {
                            MusicTabScreen()
                        }
                        "frases" -> {
                            QuotesTabScreen(
                                favorites = quoteFavorites,
                                onToggleFavorite = { quoteText ->
                                    val updated = quoteFavorites.toMutableSet()
                                    if (updated.contains(quoteText)) {
                                        updated.remove(quoteText)
                                    } else {
                                        updated.add(quoteText)
                                    }
                                    quoteFavorites = updated
                                    
                                    // Save
                                    context.getSharedPreferences("ft_quotes", Context.MODE_PRIVATE)
                                        .edit().putStringSet("fav_set", updated).apply()
                                }
                            )
                        }
                        "ajustes" -> {
                            SettingsTabScreen(
                                profile = profile,
                                restDay = restDayChoice,
                                onRestDayChange = { chosenDay ->
                                    restDayChoice = chosenDay
                                    preferences.saveRestDayChoice(chosenDay)
                                },
                                userXp = rpgState.totalXp,
                                userLevel = rpgState.currentLevel,
                                onWipeData = {
                                    // Soft hard delete reset of everything!
                                    preferences.resetAll()
                                    profile = UserProfile()
                                    rpgState = RPGUpgradeState()
                                    workoutLogs = emptyList()
                                    muscleVols = emptyMap()
                                    weightHistory = emptyList()
                                    restDayChoice = "Domingo"
                                    loggedMealsForDate = emptyList()
                                    activeTab = "cuerpo"

                                    context.getSharedPreferences("ft_quotes", Context.MODE_PRIVATE)
                                        .edit().clear().apply()
                                    quoteFavorites = emptySet()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Custom Solo Leveling gamified style bottom navigation tabs bar
@Composable
fun FitTrackBottomNavigationBar(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = PanelDark,
        tonalElevation = 8.dp,
        modifier = Modifier.border(width = 1.dp, color = BorderDark, shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
    ) {
        // Tab Cuerpo
        val tabCuerpoSel = activeTab == "cuerpo"
        NavigationBarItem(
            selected = tabCuerpoSel,
            onClick = { onTabSelected("cuerpo") },
            icon = { Icon(imageVector = if (tabCuerpoSel) Icons.Default.AccessibilityNew else Icons.Default.Accessibility, contentDescription = "Cuerpo") },
            label = { Text("Avatar", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BgDark,
                selectedTextColor = NeonGreen,
                indicatorColor = NeonGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )

        // Tab Nutricion
        val tabNutSel = activeTab == "nutrition"
        NavigationBarItem(
            selected = tabNutSel,
            onClick = { onTabSelected("nutrition") },
            icon = { Icon(imageVector = if (tabNutSel) Icons.Default.Restaurant else Icons.Default.RestaurantMenu, contentDescription = "Nutrición") },
            label = { Text("Nutri", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BgDark,
                selectedTextColor = NeonGreen,
                indicatorColor = NeonGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )

        // Tab Progreso
        val tabProgSel = activeTab == "progreso"
        NavigationBarItem(
            selected = tabProgSel,
            onClick = { onTabSelected("progreso") },
            icon = { Icon(imageVector = if (tabProgSel) Icons.Default.TrendingUp else Icons.Default.BarChart, contentDescription = "Progreso") },
            label = { Text("Stats", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BgDark,
                selectedTextColor = NeonGreen,
                indicatorColor = NeonGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )

        // Tab Musica
        val tabMusSel = activeTab == "musica"
        NavigationBarItem(
            selected = tabMusSel,
            onClick = { onTabSelected("musica") },
            icon = { Icon(imageVector = Icons.Default.MusicNote, contentDescription = "Música") },
            label = { Text("Música", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BgDark,
                selectedTextColor = NeonGreen,
                indicatorColor = NeonGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )

        // Tab Frases
        val tabFrasesSel = activeTab == "frases"
        NavigationBarItem(
            selected = tabFrasesSel,
            onClick = { onTabSelected("frases") },
            icon = { Icon(imageVector = if (tabFrasesSel) Icons.Default.LibraryBooks else Icons.Default.BookmarkBorder, contentDescription = "Frases") },
            label = { Text("Frases", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BgDark,
                selectedTextColor = NeonGreen,
                indicatorColor = NeonGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )

        // Tab Ajustes
        val tabConfigSel = activeTab == "ajustes"
        NavigationBarItem(
            selected = tabConfigSel,
            onClick = { onTabSelected("ajustes") },
            icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Ajustes") },
            label = { Text("Ajustes", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BgDark,
                selectedTextColor = NeonGreen,
                indicatorColor = NeonGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )
    }
}

// Find if active day week matches rest day choice
fun checkIsTodayRestDay(chosenDay: String): Boolean {
    val cal = Calendar.getInstance()
    val day = cal.get(Calendar.DAY_OF_WEEK)
    return when (chosenDay) {
        "Lunes" -> day == Calendar.MONDAY
        "Martes" -> day == Calendar.TUESDAY
        "Miércoles" -> day == Calendar.WEDNESDAY
        "Jueves" -> day == Calendar.THURSDAY
        "Viernes" -> day == Calendar.FRIDAY
        "Sábado" -> day == Calendar.SATURDAY
        "Domingo" -> day == Calendar.SUNDAY
        "Fin de semana" -> day == Calendar.SATURDAY || day == Calendar.SUNDAY
        else -> false
    }
}

// Reliable connectivity check
fun inspectNetworkAvailable(context: Context): Boolean {
    return try {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    } catch (e: Exception) {
        false
    }
}
