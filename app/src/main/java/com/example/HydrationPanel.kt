package com.example

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun HydrationPanel(
    weightKg: Double,
    preferences: FitTrackPreferences,
    todayDateString: String,
    modifier: Modifier = Modifier
) {
    // 1. Personalized calculations
    // Total daily target target is 35ml per kg of bodyweight
    val dailyTargetMl = Math.round(weightKg * 35.0).toInt().coerceAtLeast(1500)
    
    // Antes del entreno: 7 ml por kg
    val beforeWorkoutMl = Math.round(weightKg * 7.0).toInt()
    // Durante el entreno: 8 ml por kg (por hora)
    val duringWorkoutMl = Math.round(weightKg * 8.0).toInt()
    // Después del entreno: 10 ml por kg
    val afterWorkoutMl = Math.round(weightKg * 10.0).toInt()

    var currentIntake by remember { mutableStateOf(preferences.getWaterIntake(todayDateString)) }

    val progress = (currentIntake.toFloat() / dailyTargetMl.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = PanelDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = "Agua",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "HIDRATACIÓN SOBERANA",
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0x1538BDF8))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "PREP-ENTRENAMIENTO",
                        fontSize = 9.sp,
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Calculated guidelines details
            Text(
                text = "PROTOCOLO PERSONALIZADO (ml correspondientes a tu peso real de ${String.format("%.1f", weightKg)} kg):",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Antes
                Card(
                    colors = CardDefaults.cardColors(containerColor = BgDark),
                    modifier = Modifier.weight(1f).border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("ANTES (2h)", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${beforeWorkoutMl} ml", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
                    }
                }

                // Durante
                Card(
                    colors = CardDefaults.cardColors(containerColor = BgDark),
                    modifier = Modifier.weight(1f).border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("DURANTE (c/h)", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${duringWorkoutMl} ml", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
                    }
                }

                // Después
                Card(
                    colors = CardDefaults.cardColors(containerColor = BgDark),
                    modifier = Modifier.weight(1f).border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("DESPUÉS", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${afterWorkoutMl} ml", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dynamic progress container representation (Filling glass of water)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Circular/Linear representation
                Box(
                    modifier = Modifier
                        .height(60.dp)
                        .width(44.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
                        .border(
                            1.5.dp,
                            Color(0xFF38BDF8).copy(alpha = 0.6f),
                            RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 10.dp, bottomEnd = 10.dp)
                        )
                        .background(BgDark)
                ) {
                    // Filling block
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(progress)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF0EA5E9), Color(0xFF0284C7))
                                )
                            )
                    )
                    Text(
                        text = "${Math.round(progress * 100)}%",
                        color = TextLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TU HIDRATACIÓN DIARIA",
                        color = TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier.padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${currentIntake}",
                            color = Color(0xFF38BDF8),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " / ${dailyTargetMl} ml",
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        color = Color(0xFF0EA5E9),
                        trackColor = BorderDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Quick log Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Glass +250 ml
                Button(
                    onClick = {
                        val next = currentIntake + 250
                        currentIntake = next
                        preferences.saveWaterIntake(todayDateString, next)
                        FitTrackSynth.playLowTick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PanelSecondary),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocalDrink, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+250 ml", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Shaker +500 ml
                Button(
                    onClick = {
                        val next = currentIntake + 500
                        currentIntake = next
                        preferences.saveWaterIntake(todayDateString, next)
                        FitTrackSynth.playSetChirp()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PanelSecondary),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocalDrink, contentDescription = null, tint = Color(0xFF0EA5E9), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+500 ml", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Clear
                Button(
                    onClick = {
                        currentIntake = 0
                        preferences.saveWaterIntake(todayDateString, 0)
                        FitTrackSynth.playLowTick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x15EF4444)),
                    modifier = Modifier.width(70.dp),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f))
                ) {
                    Text("LIMPIAR", color = Color(0xFFEF4444), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
