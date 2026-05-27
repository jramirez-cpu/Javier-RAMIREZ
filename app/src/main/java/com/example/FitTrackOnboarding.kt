package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    currentProfile: UserProfile,
    onComplete: (UserProfile) -> Unit
) {
    var step by remember { mutableStateOf(0) }
    
    // Onboarding form state fields
    var name by remember { mutableStateOf(currentProfile.name) }
    var ageString by remember { mutableStateOf(currentProfile.age.toString()) }
    var gender by remember { mutableStateOf(currentProfile.gender) }
    var heightString by remember { mutableStateOf(currentProfile.heightCm.toString()) }
    var weightString by remember { mutableStateOf(currentProfile.weightKg.toString()) }
    
    var objective by remember { mutableStateOf(currentProfile.objective) }
    var daysPerWeek by remember { mutableStateOf(currentProfile.daysPerWeek) }
    
    // Somatotype Quiz
    var bodyShape by remember { mutableStateOf(currentProfile.bodyShape) } // thin/athletic/round/mixed
    var weightGain by remember { mutableStateOf(currentProfile.weightGain) } // hard/moderate/easy/veryEasy
    var metabolism by remember { mutableStateOf(currentProfile.metabolism) } // fast/normal/slow
    
    // Habits
    var sleepHours by remember { mutableStateOf(currentProfile.sleepHours) }
    var stressLevel by remember { mutableStateOf(currentProfile.stressLevel) } // bajo/medio/alto
    var dietType by remember { mutableStateOf(currentProfile.dietType) } // estricta/equilibrada/flexible/libre
    var injuriesDetail by remember { mutableStateOf(currentProfile.injuriesDetail) }

    val scrollState = rememberScrollState()

    // Calculate live BMI
    val parsedHeight = heightString.toDoubleOrNull() ?: 170.0
    val parsedWeight = weightString.toDoubleOrNull() ?: 70.0
    val liveBmi = parsedWeight / ((parsedHeight / 100.0) * (parsedHeight / 100.0))
    val bmiCategory = when {
        liveBmi < 18.5 -> Pair("Bajo Peso", Color(0xFF3B82F6)) // Azul
        liveBmi < 25.0 -> Pair("Normal", Color(0xFF10B981)) // Verde
        liveBmi < 30.0 -> Pair("Sobrepeso", Color(0xFFF59E0B)) // Amarillo
        else -> Pair("Obesidad", Color(0xFFEF4444)) // Rojo
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // STEP CARD SWITCHER
            when (step) {
                0 -> {
                    // Step 0: Splash Bienvenido
                    SplashWelcomeStep(onNext = { step = 1 })
                }
                1 -> {
                    // Paso 1: Identificación básica
                    OnboardingTitleSec("PASO 1 DE 6", "REGISTRO DE IDENTIDAD")
                    Text(
                        text = "Determina las características iniciales de tu avatar de cazador.",
                        color = TextLight,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 20.dp),
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre del Cazador / Avatar", color = TextLight) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = PanelDark,
                            unfocusedContainerColor = PanelDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedIndicatorColor = NeonGreen,
                            unfocusedIndicatorColor = BorderDark
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = ageString,
                        onValueChange = { ageString = it },
                        label = { Text("Edad (Años)", color = TextLight) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = PanelDark,
                            unfocusedContainerColor = PanelDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedIndicatorColor = NeonGreen,
                            unfocusedIndicatorColor = BorderDark
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    )

                    Text("GÉNERO DEL CAZADOR", color = TextMuted, fontSize = 11.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("M" to "Masculino", "F" to "Femenino").forEach { (key, label) ->
                            val isSel = gender == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) NeonGreen else PanelDark)
                                    .border(1.dp, if (isSel) NeonGreen else BorderDark, RoundedCornerShape(8.dp))
                                    .clickable { gender = key }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) BgDark else TextLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                    NavigationButtons(onBack = null, onNext = {
                        if (name.trim().isNotEmpty()) {
                            step = 2
                        }
                    })
                }
                2 -> {
                    // Paso 2: Altura y Peso con IMC en tiempo real
                    OnboardingTitleSec("PASO 2 DE 6", "STATS FÍSICOS & IMC DETECTOR")
                    Text(
                        text = "El Sistema calcula tu índice de masa corporal y volumen de masa inicial en tiempo real.",
                        color = TextLight,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = heightString,
                        onValueChange = { heightString = it },
                        label = { Text("Estatura (cm)", color = TextLight) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = PanelDark,
                            unfocusedContainerColor = PanelDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedIndicatorColor = NeonGreen,
                            unfocusedIndicatorColor = BorderDark
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = weightString,
                        onValueChange = { weightString = it },
                        label = { Text("Peso Inicial (kg)", color = TextLight) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = PanelDark,
                            unfocusedContainerColor = PanelDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedIndicatorColor = NeonGreen,
                            unfocusedIndicatorColor = BorderDark
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    )

                    // IMC Display Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PanelDark)
                            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("ÍNDICE DE MASA CORPORAL (IMC)", color = TextMuted, fontSize = 10.sp, letterSpacing = 1.sp)
                            Text(
                                text = String.format("%.1f", liveBmi),
                                color = bmiCategory.second,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(bmiCategory.second.copy(alpha = 0.2f))
                                    .border(1.dp, bmiCategory.second, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = bmiCategory.first.uppercase(),
                                    color = bmiCategory.second,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                    NavigationButtons(onBack = { step = 1 }, onNext = {
                        if (heightString.toDoubleOrNull() != null && weightString.toDoubleOrNull() != null) {
                            step = 3
                        }
                    })
                }
                3 -> {
                    // Paso 3: Objetivo y días de entrenamiento
                    OnboardingTitleSec("PASO 3 DE 6", "OBJETIVO & VOLUMEN SEMANAL")
                    Text(
                        text = "Elige tu directiva de entrenamiento prioritaria y el número de incursiones al gimnasio por semana.",
                        color = TextLight,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )

                    Text("DIRECTIVA DE OBJETIVO", color = TextMuted, fontSize = 11.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp))
                    val objs = listOf("músculo" to "Ganar Músculo", "grasa" to "Pérdida Grasa", "fuerza" to "Fuerza Absoluta", "condición" to "Resistencia")
                    objs.forEach { (key, label) ->
                        val isSel = objective == key
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) NeonGreen.copy(alpha = 0.15f) else PanelDark)
                                .border(1.dp, if (isSel) NeonGreen else BorderDark, RoundedCornerShape(8.dp))
                                .clickable { objective = key }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isSel) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSel) NeonGreen else TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = label, color = TextLight, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("INCURSIONES SEMANALES (DÍAS: $daysPerWeek)", color = TextMuted, fontSize = 11.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp))
                    Slider(
                        value = daysPerWeek.toFloat(),
                        onValueChange = { daysPerWeek = it.toInt() },
                        valueRange = 2f..6f,
                        steps = 3,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonGreen,
                            activeTrackColor = NeonGreen,
                            inactiveTrackColor = BorderDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("2 Días", color = TextMuted, fontSize = 11.sp)
                        Text("4 Días (Recomendado)", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("6 Días", color = TextMuted, fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                    NavigationButtons(onBack = { step = 2 }, onNext = { step = 4 })
                }
                4 -> {
                    // Paso 4: Somatotipo Quiz
                    OnboardingTitleSec("PASO 4 DE 6", "QUIZ DE SOMATOTIPO")
                    Text(
                        text = "Responde honestamente al Sistema para calcular tu estructura ósea y metabólica natural (Ectomorfo, Mesomorfo o Endomorfo).",
                        color = TextLight,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )

                    // Q1 Body shape
                    Text("1. ¿CÓMO ES TU COMPLEXIÓN NATURAL?", color = TextMuted, fontSize = 10.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("thin" to "Delgado", "athletic" to "Atlético", "round" to "Robusto", "mixed" to "Mixto").forEach { (key, label) ->
                            val isSel = bodyShape == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) NeonGreen else PanelDark)
                                    .border(1.dp, if (isSel) NeonGreen else BorderDark, RoundedCornerShape(6.dp))
                                    .clickable { bodyShape = key }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSel) BgDark else TextLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Q2 Weight Gain
                    Text("2. ¿QUÉ TAN FÁCIL SUBES DE PESO O GRASA?", color = TextMuted, fontSize = 10.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("hard" to "Muy Difícil", "moderate" to "Moderado", "easy" to "Fácil", "veryEasy" to "Muy Fácil").forEach { (key, label) ->
                            val isSel = weightGain == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) NeonGreen else PanelDark)
                                    .border(1.dp, if (isSel) NeonGreen else BorderDark, RoundedCornerShape(6.dp))
                                    .clickable { weightGain = key }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSel) BgDark else TextLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Q3 Metabolism
                    Text("3. ¿CÓMO CONSIDERAS QUE ES TU METABOLISMO?", color = TextMuted, fontSize = 10.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("fast" to "Muy Rápido", "normal" to "Normal", "slow" to "Lento / Eficiente").forEach { (key, label) ->
                            val isSel = metabolism == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) NeonGreen else PanelDark)
                                    .border(1.dp, if (isSel) NeonGreen else BorderDark, RoundedCornerShape(6.dp))
                                    .clickable { metabolism = key }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSel) BgDark else TextLight, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                    NavigationButtons(onBack = { step = 3 }, onNext = { step = 5 })
                }
                5 -> {
                    // Paso 5: Hábitos generales
                    OnboardingTitleSec("PASO 5 DE 6", "ANÁLISIS DE HÁBITOS")
                    Text(
                        text = "Cuéntanos tus hábitos de descanso, estrés y alimentación para que el Sistema equilibre tus requerimientos de energía muscular.",
                        color = TextLight,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )

                    Text("HORAS DE SUEÑO DIARIAS ($sleepHours Horas)", color = TextMuted, fontSize = 10.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 4.dp))
                    Slider(
                        value = sleepHours.toFloat(),
                        onValueChange = { sleepHours = it.toInt() },
                        valueRange = 5f..9f,
                        steps = 3,
                        colors = SliderDefaults.colors(thumbColor = NeonGreen, activeTrackColor = NeonGreen)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("NIVEL DE ESTRÉS", color = TextMuted, fontSize = 10.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("bajo" to "Tranquilo", "medio" to "Moderado", "alto" to "Bajo Presión").forEach { (key, label) ->
                            val isSel = stressLevel == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) NeonGreen else PanelDark)
                                    .border(1.dp, if (isSel) NeonGreen else BorderDark, RoundedCornerShape(6.dp))
                                    .clickable { stressLevel = key }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSel) BgDark else TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text("ESTILO DE DIETA", color = TextMuted, fontSize = 10.sp, modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("estricta" to "Estricta", "equilibrada" to "Equilibrada", "flexible" to "Flexible", "libre" to "Libre / Sucia").forEach { (key, label) ->
                            val isSel = dietType == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) NeonGreen else PanelDark)
                                    .border(1.dp, if (isSel) NeonGreen else BorderDark, RoundedCornerShape(6.dp))
                                    .clickable { dietType = key }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSel) BgDark else TextLight, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = injuriesDetail,
                        onValueChange = { injuriesDetail = it },
                        label = { Text("Lesiones o Limitaciones Físicas (Si existen)", color = TextLight) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = PanelDark,
                            unfocusedContainerColor = PanelDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedIndicatorColor = NeonGreen,
                            unfocusedIndicatorColor = BorderDark
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    NavigationButtons(onBack = { step = 4 }, onNext = { step = 6 })
                }
                6 -> {
                    // Paso 6: Resultados con calificación de somatotipo + metas
                    val calculatedProfile = UserProfile(
                        name = name,
                        age = ageString.toIntOrNull() ?: 22,
                        gender = gender,
                        heightCm = parsedHeight,
                        weightKg = parsedWeight,
                        objective = objective,
                        daysPerWeek = daysPerWeek,
                        bodyShape = bodyShape,
                        weightGain = weightGain,
                        metabolism = metabolism,
                        sleepHours = sleepHours,
                        stressLevel = stressLevel,
                        dietType = dietType,
                        injuriesDetail = injuriesDetail,
                        isSetupComplete = true
                    )
                    val somatotype = calculatedProfile.calculateSomatotype()
                    val macros = calculatedProfile.calculateMacros(isWorkoutDay = true)

                    OnboardingTitleSec("SISTEMA COMPLETO", "INICIO DEL DESPERTAR")
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PanelDark)
                            .border(1.dp, NeonGreen, RoundedCornerShape(12.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier
                                    .size(48.dp)
                                    .padding(bottom = 10.dp)
                            )
                            
                            Text("CLASIFICACIÓN OBTENIDA", color = TextMuted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                            Text(
                                text = somatotype.uppercase(),
                                color = NeonGreen,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = "Días de incursión: $daysPerWeek veces por semana.",
                                color = TextLight,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )

                            Divider(color = BorderDark, modifier = Modifier.padding(vertical = 14.dp))

                            Text("META NUTRICIONAL DEL CAZADOR (META VOLUMEN)", color = TextLight, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Calorías", fontSize = 11.sp, color = TextMuted)
                                    Text("${macros.calories} Kcal", fontSize = 16.sp, color = NeonGreen, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Proteína", fontSize = 11.sp, color = TextMuted)
                                    Text("${macros.protein}g", fontSize = 16.sp, color = Color(0xFF3B82F6), fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Carbohidratos", fontSize = 11.sp, color = TextMuted)
                                    Text("${macros.carbs}g", fontSize = 16.sp, color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "El Sistema ha desbloqueado la Pestaña de Avatar de Rango E y ha habilitado tu primer Ciclo: C1 - INICIACIÓN. ¡Inicia tu incursión de entrenamiento para subir de nivel!",
                                color = TextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                    Button(
                        onClick = { onComplete(calculatedProfile.copy(somatotypeType = somatotype)) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "DESPERTAR TOTAL (EMPEZAR)",
                            color = BgDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 1.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = { step = 5 }) {
                        Text("Modificar hábitos", color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SplashWelcomeStep(onNext: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Shadow Monarch Leveling Style Graphic Icon
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.radialGradient(listOf(NeonGreen.copy(alpha = 0.2f), Color.Transparent)))
                    .border(2.dp, NeonGreen, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsRun,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "FITTRACK",
                color = NeonGreen,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                style = Typography.displayLarge
            )

            Text(
                text = "SYSTEM REGISTRATION v3.5",
                color = TextLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                style = Typography.labelLarge
            )

            Text(
                text = "SOLO LEVELING FITNESS RPG GAMER",
                color = TextMuted,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            Text(
                text = "No hay atajos en el camino del soberano. Diseña tu perfil, calcula tu somatotipo genético exacto, y desbloquea conjuntos para vestir a tu avatar mediante tus series reales de entrenamiento.",
                color = TextLight,
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(54.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "EMPEZAR INCURSIÓN (LOGIN)",
                        color = BgDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = BgDark)
                }
            }
        }
    }
}

@Composable
fun OnboardingTitleSec(sec: String, title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = sec,
            color = NeonGreen,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = title,
            color = TextLight,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
        )
    }
}

@Composable
fun NavigationButtons(
    onBack: (() -> Unit)?,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onBack != null) {
            OutlinedButton(
                onClick = onBack,
                border = BorderStroke(1.dp, BorderDark),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("ATRÁS", fontWeight = FontWeight.Bold, letterSpacing = 1.sp, fontSize = 13.sp)
            }
        }

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
            modifier = Modifier
                .weight(2f)
                .height(48.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "SIGUIENTE",
                    color = BgDark,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = BgDark, modifier = Modifier.size(16.dp))
            }
        }
    }
}
