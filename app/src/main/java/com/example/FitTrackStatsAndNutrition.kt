package com.example

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// --- MAIN NUTRITION CONTENT VIEW ---

@Composable
fun NutritionTabScreen(
    profile: UserProfile,
    isOnline: Boolean,
    loggedMeals: List<MealItem>,
    onAddMeal: (MealItem) -> Unit,
    onDeleteMeal: (String) -> Unit,
    preferences: FitTrackPreferences
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var workoutDayToggle by remember { mutableStateOf(true) }
    var aiQueryText by remember { mutableStateOf("") }
    var isAnalyzingFoodState by remember { mutableStateOf(false) }

    // Manual Log form states
    var showManualForm by remember { mutableStateOf(false) }
    var manualName by remember { mutableStateOf("") }
    var manualCal by remember { mutableStateOf("250") }
    var manualProt by remember { mutableStateOf("20") }
    var manualCarbs by remember { mutableStateOf("30") }
    var manualFat by remember { mutableStateOf("5") }

    // AI Recos values
    var aiRecosList by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoadingRecos by remember { mutableStateOf(false) }

    // Mifflin macros
    val needs = profile.calculateMacros(isWorkoutDay = workoutDayToggle)

    // Current totals logged
    val totalCalLogged = loggedMeals.sumOf { it.calories }
    val totalProtLogged = loggedMeals.sumOf { it.protein }
    val totalCarbLogged = loggedMeals.sumOf { it.carbs }
    val totalFatLogged = loggedMeals.sumOf { it.fat }

    val calLeft = (needs.calories - totalCalLogged).coerceAtLeast(0)
    val protLeft = (needs.protein - totalProtLogged).coerceAtLeast(0)

    // Fetch recommendations on initial load or target change
    LaunchedEffect(calLeft, protLeft, workoutDayToggle) {
        isLoadingRecos = true
        coroutineScope.launch {
            aiRecosList = FitTrackFoodAnalyzer.getFoodRecommendations(
                calLeft = calLeft,
                protLeft = protLeft,
                workoutDay = workoutDayToggle,
                userWeight = profile.weightKg
            )
            isLoadingRecos = false
        }
    }

    // List of 10 common fast add foods
    val fastChips = listOf(
        Pair("Pechuga de Pollo", "f2"),
        Pair("Huevos enteros (2)", "f1"),
        Pair("Proteína Scoop", "f6"),
        Pair("Yogur Griego", "f7"),
        Pair("Arroz Blanco", "f10"),
        Pair("Papa Sancochada", "f15"),
        Pair("Avena Hojuelas", "f14"),
        Pair("Aguacate Hass", "f24"),
        Pair("Plátano Maduro", "f18"),
        Pair("Manzana Roja", "f20")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Heading with Network indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "RECARGA DE NUTRIENTES ELITE",
                    color = NeonGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "SISTEMA DE MACRONUTRIENTES",
                    color = TextLight,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isOnline) Color(0x2010B981) else Color(0x25EF4444))
                    .border(1.dp, if (isOnline) Color(0xFF10B981) else Color(0xFFEF4444), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (isOnline) "CONEXIÓN ESTABLE (IA DISP)" else "MODO OFFLINE (SIST RECT)",
                    color = if (isOnline) Color(0xFF10B981) else Color(0xFFEF4444),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Incursion day factor
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, tint = NeonGreen)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Día de Incursión Activa", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("+80 Kcal añadidas al gasto del Monarca", color = TextMuted, fontSize = 11.sp)
                    }
                }
                Switch(
                    checked = workoutDayToggle,
                    onCheckedChange = { 
                        workoutDayToggle = it 
                        FitTrackSynth.playLowTick()
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonGreen,
                        checkedTrackColor = NeonGreen.copy(alpha = 0.3f),
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = BorderDark
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // PROGRESS CIRCULAR METERS IN GRID
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("REQUERIMIENTOS DIARIOS VS LOGUEADO", color = TextMuted, fontSize = 10.sp, letterSpacing = 1.sp)
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    // Calories ring
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                            CircularProgressIndicator(
                                progress = { (totalCalLogged.toFloat() / needs.calories.toFloat()).coerceIn(0f, 1f) },
                                color = NeonGreen,
                                trackColor = BorderDark,
                                strokeWidth = 5.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${totalCalLogged}", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("kcal", color = TextMuted, fontSize = 9.sp)
                            }
                        }
                        Text("Meta ${needs.calories}", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                    }

                    // Proteins Ring
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                            CircularProgressIndicator(
                                progress = { (totalProtLogged.toFloat() / needs.protein.toFloat()).coerceIn(0f, 1f) },
                                color = Color(0xFF3B82F6),
                                trackColor = BorderDark,
                                strokeWidth = 5.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${totalProtLogged}g", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("PProt", color = TextMuted, fontSize = 9.sp)
                            }
                        }
                        Text("Meta ${needs.protein}g", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                    }

                    // Carbs Ring
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                            CircularProgressIndicator(
                                progress = { (totalCarbLogged.toFloat() / needs.carbs.toFloat()).coerceIn(0f, 1f) },
                                color = Color(0xFFF59E0B),
                                trackColor = BorderDark,
                                strokeWidth = 5.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${totalCarbLogged}g", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Carb", color = TextMuted, fontSize = 9.sp)
                            }
                        }
                        Text("Meta ${needs.carbs}g", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // INPUT PROMPT AUTO CLAUDE/GEMINI AI
        Text(
            text = "REGISTRO INSTANTÁNEO POR INTELIGENCIA ARTIFICIAL",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
        )

        OutlinedTextField(
            value = aiQueryText,
            onValueChange = { aiQueryText = it },
            placeholder = { Text("Ej: 'Pechuga asada 200g y pasta cocida 150g' o '3 huevos revueltos'", color = TextMuted, fontSize = 12.sp) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = PanelDark,
                unfocusedContainerColor = PanelDark,
                focusedTextColor = TextLight,
                unfocusedTextColor = TextLight,
                focusedIndicatorColor = NeonGreen,
                unfocusedIndicatorColor = BorderDark
            ),
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                if (isAnalyzingFoodState) {
                    CircularProgressIndicator(color = NeonGreen, modifier = Modifier.size(20.dp))
                } else {
                    IconButton(
                        onClick = {
                            if (aiQueryText.trim().isNotEmpty()) {
                                isAnalyzingFoodState = true
                                coroutineScope.launch {
                                    val logItem = FitTrackFoodAnalyzer.analyzeFood(aiQueryText)
                                    onAddMeal(logItem)
                                    
                                    // Feedback
                                    Toast.makeText(context, "SISTEMA: ${logItem.name} logueado con éxito (+${logItem.calories} Kcal)", Toast.LENGTH_SHORT).show()
                                    FitTrackSynth.playSetChirp()
                                    
                                    aiQueryText = ""
                                    isAnalyzingFoodState = false
                                }
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = NeonGreen)
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // FAST ADD FOOD CHIPS CAROUSEL
        Text(
            text = "INCURSIÓN CORTA (REGISTRO RÁPIDO)",
            color = TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            fastChips.forEach { (label, dbId) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(PanelDark)
                        .border(1.dp, BorderDark, RoundedCornerShape(6.dp))
                        .clickable {
                            val preset = FitTrackOfflineFoodDB.FOODS.firstOrNull { it.id == dbId }
                            if (preset != null) {
                                val log = preset.copy(id = "fast_${System.currentTimeMillis()}")
                                onAddMeal(log)
                                FitTrackSynth.playLowTick()
                                Toast.makeText(context, "Registrado: ${log.name}", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(text = label, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // MANUAL LOG TOGGLE BUTTON & DIALOG FORM
        Button(
            onClick = { showManualForm = !showManualForm },
            colors = ButtonDefaults.buttonColors(containerColor = PanelSecondary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = if (showManualForm) Icons.Default.Close else Icons.Default.EditNote, contentDescription = null, tint = NeonGreen)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showManualForm) "CERRAR REGISTRO MANUAL" else "INGRESAR MACROS MANUALMENTE",
                    color = TextLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (showManualForm) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = PanelDark)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = manualName,
                        onValueChange = { manualName = it },
                        label = { Text("Nombre del Alimento", color = TextLight, fontSize = 12.sp) },
                        colors = TextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight, focusedIndicatorColor = NeonGreen, unfocusedIndicatorColor = BorderDark, focusedContainerColor = BgDark, unfocusedContainerColor = BgDark),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = manualCal,
                            onValueChange = { manualCal = it },
                            label = { Text("Kcal", color = TextLight, fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight, focusedIndicatorColor = NeonGreen, unfocusedIndicatorColor = BorderDark, focusedContainerColor = BgDark, unfocusedContainerColor = BgDark),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = manualProt,
                            onValueChange = { manualProt = it },
                            label = { Text("Prot (g)", color = TextLight, fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight, focusedIndicatorColor = NeonGreen, unfocusedIndicatorColor = BorderDark, focusedContainerColor = BgDark, unfocusedContainerColor = BgDark),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = manualCarbs,
                            onValueChange = { manualCarbs = it },
                            label = { Text("Carb (g)", color = TextLight, fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight, focusedIndicatorColor = NeonGreen, unfocusedIndicatorColor = BorderDark, focusedContainerColor = BgDark, unfocusedContainerColor = BgDark),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = manualFat,
                            onValueChange = { manualFat = it },
                            label = { Text("Grasa (g)", color = TextLight, fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight, focusedIndicatorColor = NeonGreen, unfocusedIndicatorColor = BorderDark, focusedContainerColor = BgDark, unfocusedContainerColor = BgDark),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (manualName.trim().isNotEmpty()) {
                                val item = MealItem(
                                    id = "man_${System.currentTimeMillis()}",
                                    name = manualName,
                                    calories = manualCal.toIntOrNull() ?: 0,
                                    protein = manualProt.toIntOrNull() ?: 0,
                                    carbs = manualCarbs.toIntOrNull() ?: 0,
                                    fat = manualFat.toIntOrNull() ?: 0,
                                    category = "otro",
                                    portion = "1 porción manual"
                                )
                                onAddMeal(item)
                                FitTrackSynth.playSetChirp()
                                Toast.makeText(context, "Logueado con éxito", Toast.LENGTH_SHORT).show()
                                manualName = ""
                                showManualForm = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("AÑADIR LOG MANUAL", color = BgDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // RECIPIENTS / WEAKNESSES REC RECOMENDACIONES IA
        Text(
            text = "RECOMENDACIONES DE ENERGÍA DE LAS SOMBRAS",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NeonGreen.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (isLoadingRecos) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = NeonGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Solicitando tácticas de alimentos al Sistema...", color = TextMuted, fontSize = 12.sp)
                    }
                } else {
                    aiRecosList.forEach { reco ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("⚡", color = NeonGreen, fontSize = 13.sp, modifier = Modifier.padding(top = 1.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = reco, color = TextLight, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PERSO HYDRATION LOGGER PROTOCOL
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val todayStr = sdf.format(java.util.Date())
        HydrationPanel(
            weightKg = profile.weightKg,
            preferences = preferences,
            todayDateString = todayStr
        )

        Spacer(modifier = Modifier.height(14.dp))

        // LIST OF LOGGED FOODS FOR CURRENT DAY
        Text(
            text = "REGISTRO TOTAL DE ALIMENTOS HOY (${loggedMeals.size})",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
        )

        if (loggedMeals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PanelDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("No has registrado alimentos el día de hoy.", color = TextMuted, fontSize = 13.sp)
            }
        } else {
            loggedMeals.forEach { meal ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = PanelDark)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meal.name,
                                color = TextLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${meal.calories} kcal", fontSize = 11.sp, color = NeonGreen, fontWeight = FontWeight.SemiBold)
                                Text("P: ${meal.protein}g", fontSize = 11.sp, color = Color(0xFF3B82F6))
                                Text("C: ${meal.carbs}g", fontSize = 11.sp, color = Color(0xFFF59E0B))
                                Text("G: ${meal.fat}g", fontSize = 11.sp, color = Color(0xFFEF4444))
                            }
                        }

                        IconButton(onClick = { onDeleteMeal(meal.id) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.62f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// --- PROGRESO / STATS DASHBOARD VIEW ---

@Composable
fun ProgressTabScreen(
    xpState: RPGUpgradeState,
    workoutLogs: List<WorkoutSession>,
    weightHistory: List<WeightRecord>,
    onAddWeightLog: (Double) -> Unit,
    profile: UserProfile
) {
    val context = LocalContext.current
    var weightInput by remember { mutableStateOf("70.0") }
    var showWeightDialog by remember { mutableStateOf(false) }

    // Core RPG Stats calculations
    // STR = volume total levantado / sesiones
    val totalWorkoutsCount = workoutLogs.size.coerceAtLeast(1)
    val totalVolumeSum = workoutLogs.sumOf { it.totalVolumeKg }
    val calculatedStr = totalVolumeSum / totalWorkoutsCount

    // END = sesiones x racha consecutiva [racha hardcoded based on sessions up to 12 max streak]
    val rachaStreakVal = (totalWorkoutsCount * 2).coerceIn(1, 15)
    val calculatedEnd = totalWorkoutsCount * rachaStreakVal

    // VIT = registros de peso + peso corporal
    val calculatedVit = (weightHistory.size * 5) + (profile.weightKg.toInt())

    // NUT = comidas registradas estimated roughly from weights log size and stats
    val calculatedNut = (totalWorkoutsCount * 4) + 12

    val activeRank = getRankByXp(xpState.totalXp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Screen Header
        Text(
            text = "PANEL DE PROGRESIÓN",
            color = NeonGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "ESTADO SUPREMO (STATS RPG)",
            color = TextLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 1. HERO RANK COMPOSABLE BADGE
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, activeRank.color, RoundedCornerShape(14.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Rank giant badge
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(activeRank.color.copy(alpha = 0.25f), Color.Transparent)))
                        .border(3.dp, activeRank.color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = activeRank.rank,
                        color = activeRank.color,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = activeRank.labelSpanish.uppercase(),
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Límite del rango actual: ${xpState.totalXp} / ${activeRank.max} XP",
                    color = TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))
                // Linear XP progress
                val completed = xpState.totalXp - activeRank.min
                val totalRange = activeRank.max - activeRank.min
                val pct = if (totalRange > 0) completed.toFloat() / totalRange.toFloat() else 1f

                LinearProgressIndicator(
                    progress = { pct },
                    color = activeRank.color,
                    trackColor = BorderDark,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. STATS GRID 2x2: STR / END / VIT / NUT
        Text(
            text = "ESTADÍSTICAS DEL SOBERANO",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBarCard(
                title = "STR (Fuerza Física)",
                score = calculatedStr.toInt(),
                max = 1500,
                color = Color(0xFFEF4444),
                modifier = Modifier.weight(1f)
            )

            StatBarCard(
                title = "END (Consistencia)",
                score = calculatedEnd,
                max = 200,
                color = Color(0xFFA855F7),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBarCard(
                title = "VIT (Resistencia)",
                score = calculatedVit,
                max = 300,
                color = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )

            StatBarCard(
                title = "NUT (Nutrición)",
                score = calculatedNut,
                max = 120,
                color = Color(0xFF3B82F6),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. DIAS RACHA FLAME INDICATOR
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔥", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "RACHA CONSECUTIVA DEL SOBERANO: $rachaStreakVal DÍAS",
                        color = TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Tu concentración sigue activa. ¡Sigue rompiendo límites!",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. ACTIVE WORKOUT CYCLE STATS & ROADMAP C1-C5
        Text(
            text = "HOJA DE RUTA: CICLOS DE ENTRADA SUPREMA",
            color = TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "CICLO EN CURSO: C1 - INICIACIÓN DE CAZADOR (30 DÍAS)",
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "Entrenando la respuesta del sistema nervioso inicial al peso corporal regular.",
                    color = TextLight,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Lineal tracker points represents C1 -> C5
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("C1" to true, "C2" to false, "C3" to false, "C4" to false, "C5" to false).forEach { (name, active) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (active) NeonGreen else PanelSecondary)
                                    .border(1.dp, if (active) NeonGreen else BorderDark, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(name, fontSize = 9.sp, color = if (active) BgDark else TextMuted, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. WEIGHT EVOLUTION CHART SVG
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EVOLUCIÓN DE PESO CORPORAL (KG)",
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(onClick = { showWeightDialog = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = NeonGreen)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("REGISTRAR PESO", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        WeightEvolutionChartCard(weightHistory = weightHistory)

        Spacer(modifier = Modifier.height(14.dp))

        // 6. HISTORIAL DE INCURSIONES (MISSION COMPLETE LOGS)
        Text(
            text = "MISIÓN CREADA - HISTORIAL DE ENTRENAMIENTOS",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
        )

        if (workoutLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PanelDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay registros de entrenamiento en tu historial.", color = TextMuted)
            }
        } else {
            workoutLogs.reversed().forEach { log ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = PanelDark)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(NeonGreen.copy(alpha = 0.1f))
                                    .border(1.dp, NeonGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🎯", fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = log.name, color = TextLight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = "Series: ${log.totalSeries} | Volumen: ${String.format("%.1f", log.totalVolumeKg)} kg", color = TextMuted, fontSize = 11.sp)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonGreen)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+${log.xpGained} XP",
                                color = BgDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Weight Dialog log setup
        if (showWeightDialog) {
            AlertDialog(
                onDismissRequest = { showWeightDialog = false },
                title = { Text("Registrar Peso de Hoy", color = NeonGreen) },
                text = {
                    Column {
                        Text("Introduce tu peso actual para registrar en tu histórico de cazador del Monarca.", color = TextLight, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = TextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight, focusedIndicatorColor = NeonGreen, unfocusedIndicatorColor = BorderDark, focusedContainerColor = PanelDark, unfocusedContainerColor = PanelDark),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val w = weightInput.toDoubleOrNull()
                            if (w != null && w > 0.0) {
                                onAddWeightLog(w)
                                FitTrackSynth.playSetChirp()
                                showWeightDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                    ) {
                        Text("REGISTRAR", color = BgDark)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWeightDialog = false }) {
                        Text("CANCELAR", color = TextMuted)
                    }
                },
                containerColor = PanelDark,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

// Modular visual stats progress card
@Composable
fun StatBarCard(
    title: String,
    score: Int,
    max: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = PanelDark)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$score",
                    color = color,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Meta: $max",
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
            // Linear score meter Bar
            val fill = (score.toFloat() / max.toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { fill },
                color = color,
                trackColor = BorderDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
        }
    }
}

// Visual polyline vector weight graph inside compose container
@Composable
fun WeightEvolutionChartCard(weightHistory: List<WeightRecord>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(vertical = 4.dp)
            .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = PanelDark)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            if (weightHistory.size < 2) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Se requieren al menos 2 registros de peso.\n(Usa el botón de arriba de 'REGISTRAR' para iniciar)",
                        color = TextMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val maxW = (weightHistory.maxOfOrNull { it.weightKg } ?: 80.0) + 2.0
                    val minW = (weightHistory.minOfOrNull { it.weightKg } ?: 60.0) - 2.0
                    val deltaW = (maxW - minW).coerceAtLeast(1.0)

                    val steps = weightHistory.size
                    val stepX = w / (steps - 1).toFloat()

                    val points = weightHistory.mapIndexed { idx, item ->
                        val yNormalized = (item.weightKg - minW) / deltaW
                        val x = stepX * idx
                        // Invert Y because canvas coordinates starts top-left
                        val y = h - (yNormalized.toFloat() * h)
                        Offset(x, y)
                    }

                    // Draw grid reference bounds
                    drawLine(BorderDark, Offset(0f, 0f), Offset(w, 0f), 1f)
                    drawLine(BorderDark, Offset(0f, h), Offset(w, h), 1f)

                    // Draw glowing curve polyline path
                    val path = Path().apply {
                        moveTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }

                    drawPath(
                        path = path,
                        color = NeonGreen,
                        style = Stroke(width = 4f)
                    )

                    // Draw points circles on coordinates
                    points.forEach { pt ->
                        drawCircle(
                            color = NeonGreen,
                            center = pt,
                            radius = 4f
                        )
                        drawCircle(
                            color = BgDark,
                            center = pt,
                            radius = 2f
                        )
                    }
                }
            }
        }
    }
}
