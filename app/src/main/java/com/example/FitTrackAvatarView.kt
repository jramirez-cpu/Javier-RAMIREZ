package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.sqrt
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.verticalScroll
import android.widget.Toast

// Representation node for interactive Tap
data class MuscleNode(
    val key: String,
    val nameSpanish: String,
    val xPct: Float,
    val yPct: Float,
    val isFront: Boolean
)

val MUSCLE_NODES = listOf(
    MuscleNode("pecho", "Pecho / Pectorales", 0.25f, 0.24f, true),
    MuscleNode("hombros", "Hombros / Deltoides", 0.13f, 0.22f, true), // simple shoulder node
    MuscleNode("biceps", "Bíceps", 0.10f, 0.32f, true),
    MuscleNode("abdominales", "Abdomen / Core", 0.25f, 0.34f, true),
    MuscleNode("cuadriceps", "Cuádriceps", 0.25f, 0.54f, true),
    
    // Back Muscles
    MuscleNode("espalda", "Espalda / Dorsales", 0.75f, 0.26f, false),
    MuscleNode("triceps", "Tríceps", 0.88f, 0.32f, false),
    MuscleNode("gluteos", "Glúteos / Cadera", 0.75f, 0.45f, false),
    MuscleNode("isquiotibiales", "Isquiotibiales", 0.75f, 0.57f, false),
    MuscleNode("gemelos", "Gemelos / Pantorrillas", 0.75f, 0.74f, false)
)

@Composable
fun FitTrackAvatarView(
    volumes: Map<String, Int>,
    activeOutfitId: String,
    onUnlockOutfit: (String) -> Unit,
    onSelectOutfit: (String) -> Unit,
    unlockedOutfitIds: Set<String>,
    userXp: Int,
    userLevel: Int,
    onAddWorkoutSession: (WorkoutSession, Map<String, Int>) -> Unit,
    isTtsEnabled: Boolean
) {
    var selectedMuscleKey by remember { mutableStateOf<String?>(null) }
    var selectedMuscleName by remember { mutableStateOf("") }
    var selectedMuscleVol by remember { mutableStateOf(0) }
    var showTrainingModal by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Find volume details on tap
    val onMuscleTapped: (String, String) -> Unit = { key, title ->
        selectedMuscleKey = key
        selectedMuscleName = title
        selectedMuscleVol = volumes[key] ?: 0
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Screen header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CUERPO DE CAZADOR",
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "VISUALIZADOR HOLOGRÁFICO",
                        color = TextLight,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(PanelDark)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NeonGreen))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SISTEMA ONLINE", fontSize = 9.sp, color = TextLight, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // MUSIC PLATFORM HOTLINKS (Resonador de Batalla)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RESONADOR DE BATALLA:",
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                // Spotify
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1DB954).copy(alpha = 0.15f))
                        .border(1.dp, Color(0xFF1DB954), RoundedCornerShape(4.dp))
                        .clickable {
                            try {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("spotify:"))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://open.spotify.com/"))
                                context.startActivity(intent)
                            }
                        }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text("🟢 SPOTIFY", color = Color(0xFF1DB954), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }

                // Apple Music
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFC3C44).copy(alpha = 0.15f))
                        .border(1.dp, Color(0xFFFC3C44), RoundedCornerShape(4.dp))
                        .clickable {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://music.apple.com/"))
                            context.startActivity(intent)
                        }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text("🍎 APPLE", color = Color(0xFFFC3C44), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }

                // YouTube Music
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFF0000).copy(alpha = 0.15f))
                        .border(1.dp, Color(0xFFFF0000), RoundedCornerShape(4.dp))
                        .clickable {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://music.youtube.com/"))
                            context.startActivity(intent)
                        }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text("🔴 YT MUSIC", color = Color(0xFFFF0000), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body Canvas Panel
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                    .background(PanelDark)
                    .padding(8.dp)
            ) {
                // Background velocity guides
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw lines resembling a holograph or grid
                    val lines = 6
                    val stepY = size.height / lines
                    for (i in 1 until lines) {
                        drawLine(
                            color = BorderDark.copy(alpha = 0.5f),
                            start = Offset(0f, stepY * i),
                            end = Offset(size.width, stepY * i),
                            strokeWidth = 1f
                        )
                    }
                }

                // Interactive Avatar body
                AvatarInteractiveBody(
                    volumes = volumes,
                    activeOutfitId = activeOutfitId,
                    onMuscleTapped = onMuscleTapped
                )

                // Tooltip Card at the bottom of the canvas representing active tap
                if (selectedMuscleKey != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BgDark.copy(alpha = 0.95f))
                            .border(1.dp, NeonGreen, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    selectedMuscleName.uppercase(),
                                    color = NeonGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "VOLUMEN ACUMULADO: $selectedMuscleVol series completadas",
                                    color = TextLight,
                                    fontSize = 13.sp
                                )
                                
                                val rankStr = when {
                                    selectedMuscleVol == 0 -> "Inactivo (Gris)"
                                    selectedMuscleVol < 11 -> "Estímulo de Rango D (Azul)"
                                    selectedMuscleVol < 21 -> "Condición Optimizada (Verde)"
                                    selectedMuscleVol < 31 -> "Fuerza Despertada (Amarillo)"
                                    else -> "Poder Absoluto SSS (Rojo)"
                                }
                                Text(
                                    text = "Rango de Calor: $rankStr",
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                            IconButton(onClick = { selectedMuscleKey = null }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // OUTfITS CAROUSEL SELECTOR
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "DESBLOQUEO DE VESTIMENTA (COSMÉTICOS RPG)",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(OUTFITS) { outfit ->
                    val isUnlocked = unlockedOutfitIds.contains(outfit.id) || userLevel >= outfit.levelRequired
                    val isEquipped = activeOutfitId == outfit.id

                    Card(
                        modifier = Modifier
                            .width(135.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = 1.dp,
                                color = if (isEquipped) NeonGreen else if (isUnlocked) BorderDark else Color(0x30EF4444),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                if (isUnlocked) {
                                    onSelectOutfit(outfit.id)
                                    FitTrackSynth.playLowTick()
                                } else {
                                    // Test unlock if rank is met
                                    if (userLevel >= outfit.levelRequired) {
                                        onUnlockOutfit(outfit.id)
                                    }
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = PanelDark)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = outfit.badgeIconHtml,
                                    fontSize = 18.sp
                                )

                                if (!isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(12.dp)
                                    )
                                } else if (isEquipped) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(NeonGreen)
                                    )
                                }
                            }

                            Text(
                                text = outfit.name,
                                color = if (isUnlocked) TextLight else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp),
                                maxLines = 1
                            )

                            Text(
                                text = if (isUnlocked) "DESBLOQUEADO" else "Lvl ${outfit.levelRequired} req",
                                color = if (isEquipped) NeonGreen else if (isUnlocked) Color(0xFF10B981) else Color(0xFFEF4444),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // TRAINING FLOATING ACTION BUTTON
            Button(
                onClick = { 
                    showTrainingModal = true 
                    FitTrackSynth.playLowTick()
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = BgDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+ INICIAR ENTRENAMIENTO",
                        color = BgDark,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // FLOATING SHOW TRAINING MODAL/SHEET
        if (showTrainingModal) {
            WorkoutModalDialog(
                onDismiss = { showTrainingModal = false },
                onSave = { session, addedVolumes ->
                    onAddWorkoutSession(session, addedVolumes)
                    showTrainingModal = false
                },
                isTtsEnabled = isTtsEnabled
            )
        }
    }
}

// Draw interactive front/back body vector nodes using canvas
@Composable
fun AvatarInteractiveBody(
    volumes: Map<String, Int>,
    activeOutfitId: String,
    onMuscleTapped: (String, String) -> Unit
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val w = size.width
                    val h = size.height
                    val xPct = offset.x / w
                    val yPct = offset.y / h

                    // Match closest muscle nodes within 0.08 coordinate distance radius
                    var closest: MuscleNode? = null
                    var minDist = Float.MAX_VALUE
                    MUSCLE_NODES.forEach { node ->
                        val dx = xPct - node.xPct
                        val dy = yPct - node.yPct
                        val dist = sqrt(dx * dx + dy * dy)
                        if (dist < minDist && dist < 0.08f) {
                            closest = node
                            minDist = dist
                        }
                    }

                    if (closest != null) {
                        onMuscleTapped(closest!!.key, closest!!.nameSpanish)
                        FitTrackSynth.playLowTick()
                    }
                }
            }
    ) {
        val w = size.width.toFloat()
        val h = size.height.toFloat()

        // Center line separator Front / Back
        drawLine(
            color = BorderDark,
            start = Offset(w * 0.5f, h * 0.05f),
            end = Offset(w * 0.5f, h * 0.90f),
            strokeWidth = 2f
        )

        // Text titles for view angles
        // Note: For canvas texts we can paint simple circles or rely on standard compose labels on top. For simplicity inside canvas, let's keep it vectors only.

        // FRONT BODY SKELETON (ANCHOR RELATIVE TO xFr = 0.25f)
        val xFr = w * 0.25f
        drawHumanBodyOutline(xFr, h, isFront = true, volumes, activeOutfitId)

        // BACK BODY SKELETON (ANCHOR RELATIVE TO xBc = 0.75f)
        val xBc = w * 0.75f
        drawHumanBodyOutline(xBc, h, isFront = false, volumes, activeOutfitId)
    }
}

// Modular scope drawing function for human outline
fun DrawScope.drawHumanBodyOutline(
    centerX: Float,
    h: Float,
    isFront: Boolean,
    volumes: Map<String, Int>,
    activeOutfitId: String
) {
    // Generate muscle color mapping based on accumulated training counts
    fun getHeatColor(key: String): Color {
        val count = volumes[key] ?: 0
        return when {
            count == 0 -> ColorNone
            count in 1..10 -> ColorFew
            count in 11..20 -> ColorMedium
            count in 21..30 -> ColorHigh
            else -> ColorExtreme
        }
    }

    // A. Head (Nonclickable, neutral gray color)
    drawCircle(
        color = TextLight.copy(alpha = 0.35f),
        center = Offset(centerX, h * 0.12f),
        radius = h * 0.04f
    )
    // Neck
    drawRect(
        color = BorderDark,
        topLeft = Offset(centerX - h * 0.01f, h * 0.16f),
        size = Size(h * 0.02f, h * 0.03f)
    )

    // B. Torso Center / Core
    if (isFront) {
        // Pecho Panels (left and right chest)
        val chestColor = getHeatColor("pecho")
        drawRect(
            color = chestColor,
            topLeft = Offset(centerX - h * 0.05f, h * 0.20f),
            size = Size(h * 0.045f, h * 0.06f)
        )
        drawRect(
            color = chestColor,
            topLeft = Offset(centerX + h * 0.005f, h * 0.20f),
            size = Size(h * 0.045f, h * 0.06f)
        )

        // Abdominal panel blocks (Abdominales)
        val absColor = getHeatColor("abdominales")
        drawRoundRect(
            color = absColor,
            topLeft = Offset(centerX - h * 0.04f, h * 0.27f),
            size = Size(h * 0.08f, h * 0.09f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Abs definition grid lines
        drawLine(Color.Black.copy(alpha = 0.5f), Offset(centerX, h * 0.27f), Offset(centerX, h * 0.36f), 2f)
        drawLine(Color.Black.copy(alpha = 0.5f), Offset(centerX - h * 0.04f, h * 0.30f), Offset(centerX + h * 0.04f, h * 0.30f), 2f)
        drawLine(Color.Black.copy(alpha = 0.5f), Offset(centerX - h * 0.04f, h * 0.33f), Offset(centerX + h * 0.04f, h * 0.33f), 2f)

    } else {
        // Espalda (Wings/Dorsales)
        val backColor = getHeatColor("espalda")
        drawRoundRect(
            color = backColor,
            topLeft = Offset(centerX - h * 0.06f, h * 0.20f),
            size = Size(h * 0.12f, h * 0.15f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Center spine indicator
        drawLine(Color.Black.copy(alpha = 0.4f), Offset(centerX, h * 0.20f), Offset(centerX, h * 0.35f), 3f)
    }

    // C. Arms
    val shoulderColor = getHeatColor("hombros")
    val bicepsColor = getHeatColor("biceps")
    val tricepsColor = getHeatColor("triceps")

    // Left and Right shoulders
    drawCircle(color = shoulderColor, center = Offset(centerX - h * 0.07f, h * 0.21f), radius = h * 0.022f)
    drawCircle(color = shoulderColor, center = Offset(centerX + h * 0.07f, h * 0.21f), radius = h * 0.022f)

    if (isFront) {
        // Front Arms - Biceps with highlighted circles
        drawRoundRect(
            color = bicepsColor,
            topLeft = Offset(centerX - h * 0.095f, h * 0.24f),
            size = Size(h * 0.025f, h * 0.10f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = bicepsColor,
            topLeft = Offset(centerX + h * 0.070f, h * 0.24f),
            size = Size(h * 0.025f, h * 0.10f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    } else {
        // Back Arms - Tríceps
        drawRoundRect(
            color = tricepsColor,
            topLeft = Offset(centerX - h * 0.095f, h * 0.24f),
            size = Size(h * 0.025f, h * 0.10f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = tricepsColor,
            topLeft = Offset(centerX + h * 0.070f, h * 0.24f),
            size = Size(h * 0.025f, h * 0.10f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    // Forearms / hands (Neutral gray to avoid clutter, nonclickable)
    drawRect(ColorNone, Offset(centerX - h * 0.092f, h * 0.34f), Size(h * 0.02f, h * 0.09f))
    drawRect(ColorNone, Offset(centerX + h * 0.072f, h * 0.34f), Size(h * 0.02f, h * 0.09f))

    // D. Legs / Hips
    if (isFront) {
        // Cuádriceps (thighs)
        val quadsColor = getHeatColor("cuadriceps")
        drawRoundRect(
            color = quadsColor,
            topLeft = Offset(centerX - h * 0.048f, h * 0.46f),
            size = Size(h * 0.045f, h * 0.18f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = quadsColor,
            topLeft = Offset(centerX + h * 0.003f, h * 0.46f),
            size = Size(h * 0.045f, h * 0.18f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Shins / Calf front outline (Neutral)
        drawRect(ColorNone, Offset(centerX - h * 0.04f, h * 0.64f), Size(h * 0.03f, h * 0.18f))
        drawRect(ColorNone, Offset(centerX + h * 0.01f, h * 0.64f), Size(h * 0.03f, h * 0.18f))
    } else {
        // Glutes (Glúteos)
        val gluteColor = getHeatColor("gluteos")
        drawRoundRect(
            color = gluteColor,
            topLeft = Offset(centerX - h * 0.05f, h * 0.38f),
            size = Size(h * 0.10f, h * 0.08f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Isquiotibiales (Hamstrings)
        val hamstringsColor = getHeatColor("isquiotibiales")
        drawRoundRect(
            color = hamstringsColor,
            topLeft = Offset(centerX - h * 0.048f, h * 0.46f),
            size = Size(h * 0.045f, h * 0.18f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = hamstringsColor,
            topLeft = Offset(centerX + h * 0.003f, h * 0.46f),
            size = Size(h * 0.045f, h * 0.18f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Gemelos (Calves)
        val calvesColor = getHeatColor("gemelos")
        drawRoundRect(
            color = calvesColor,
            topLeft = Offset(centerX - h * 0.04f, h * 0.64f),
            size = Size(h * 0.03f, h * 0.13f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = calvesColor,
            topLeft = Offset(centerX + h * 0.01f, h * 0.64f),
            size = Size(h * 0.03f, h * 0.13f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }

    // E. COSMETIC LAYERS ON TOP (Transparent overlay representing outfits)
    val clothTransAlpha = 0.55f
    when (activeOutfitId) {
        "ov_basic_shirt" -> {
            // Dark gray base shirt covering upper torso
            drawRect(
                color = Color(0xFF243328).copy(alpha = clothTransAlpha),
                topLeft = Offset(centerX - h * 0.055f, h * 0.19f),
                size = Size(h * 0.11f, h * 0.12f)
            )
            // Shorts
            drawRect(
                color = Color(0xFF1E2621).copy(alpha = clothTransAlpha),
                topLeft = Offset(centerX - h * 0.052f, h * 0.37f),
                size = Size(h * 0.104f, h * 0.12f)
            )
        }
        "ov_striped_sport" -> {
            // Neon accented sports pullover suit
            drawRect(
                color = Color(0xFF0F1712).copy(alpha = clothTransAlpha),
                topLeft = Offset(centerX - h * 0.06f, h * 0.18f),
                size = Size(h * 0.12f, h * 0.24f)
            )
            // Left and Right sleeves
            drawRect(Color(0xFF0F1712).copy(alpha = clothTransAlpha), Offset(centerX - h * 0.092f, h * 0.18f), Size(h * 0.022f, h * 0.22f))
            drawRect(Color(0xFF0F1712).copy(alpha = clothTransAlpha), Offset(centerX + h * 0.070f, h * 0.18f), Size(h * 0.022f, h * 0.22f))
            // Neon strip markings
            drawLine(NeonGreen, Offset(centerX - h * 0.06f, h * 0.22f), Offset(centerX - h * 0.06f, h * 0.38f), 3f)
            drawLine(NeonGreen, Offset(centerX + h * 0.06f, h * 0.22f), Offset(centerX + h * 0.06f, h * 0.38f), 3f)
            // Long pants
            drawRect(
                color = Color(0xFF17211B).copy(alpha = clothTransAlpha),
                topLeft = Offset(centerX - h * 0.05f, h * 0.37f),
                size = Size(h * 0.10f, h * 0.43f)
            )
            // Stripes on pants sides
            drawLine(NeonGreen, Offset(centerX - h * 0.051f, h * 0.38f), Offset(centerX - h * 0.051f, h * 0.78f), 2f)
            drawLine(NeonGreen, Offset(centerX + h * 0.051f, h * 0.38f), Offset(centerX + h * 0.051f, h * 0.78f), 2f)
        }
        "ov_compression_pro" -> {
            // carbon futuristic tight body armor
            val armorColor = Color(0xFF0A100C).copy(alpha = 0.65f)
            drawRect(armorColor, Offset(centerX - h * 0.06f, h * 0.19f), Size(h * 0.12f, h * 0.22f))
            drawRect(armorColor, Offset(centerX - h * 0.095f, h * 0.19f), Size(h * 0.025f, h * 0.28f))
            drawRect(armorColor, Offset(centerX + h * 0.070f, h * 0.19f), Size(h * 0.025f, h * 0.28f))
            drawRect(armorColor, Offset(centerX - h * 0.05f, h * 0.39f), Size(h * 0.10f, h * 0.41f))
            // Glowing geometric patterns
            drawLine(Color.Cyan, Offset(centerX - h * 0.03f, h * 0.22f), Offset(centerX, h * 0.30f), 2f)
            drawLine(Color.Cyan, Offset(centerX + h * 0.03f, h * 0.22f), Offset(centerX, h * 0.30f), 2f)
            drawCircle(Color.Cyan, center = Offset(centerX, h * 0.30f), radius = 3f)
        }
        "ov_elegant_suit" -> {
            // Imperial suit with elegant neon glowing tie of the monarca shadows
            val suitColor = Color(0xFF050706).copy(alpha = 0.85f)
            // Coat
            drawRoundRect(
                color = suitColor,
                topLeft = Offset(centerX - h * 0.06f, h * 0.18f),
                size = Size(h * 0.12f, h * 0.26f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Long elegant trousers
            drawRect(suitColor, Offset(centerX - h * 0.048f, h * 0.40f), Size(h * 0.096f, h * 0.41f))
            
            // White shirt collar triangle on chest
            if (isFront) {
                // Collar V-shape path represented in triangle coordinates
                drawRect(
                    color = Color.White,
                    topLeft = Offset(centerX - h * 0.015f, h * 0.18f),
                    size = Size(h * 0.03f, h * 0.04f)
                )
                // Glowing monarch shadow blue-violet neck tie
                drawLine(
                    color = Color(0xFF8B5CF6), // Purple glow
                    start = Offset(centerX, h * 0.19f),
                    end = Offset(centerX, h * 0.25f),
                    strokeWidth = 4f
                )
                drawCircle(Color(0xFF8B5CF6), center = Offset(centerX, h * 0.19f), radius = 4f)
            }
        }
    }
}

// Full screen popup modal for workout logged wizard
@Composable
fun WorkoutModalDialog(
    onDismiss: () -> Unit,
    onSave: (WorkoutSession, Map<String, Int>) -> Unit,
    isTtsEnabled: Boolean
) {
    val context = LocalContext.current
    var selectedExercise by remember { mutableStateOf(EXERCISES_DATABASE[0]) }
    var seriesCount by remember { mutableStateOf(4) }
    var weightString by remember { mutableStateOf("60.0") }

    // Custom TTS tracker
    val tts = remember { FitTrackTTS(context) }
    DisposableEffect(Unit) {
        onDispose {
            tts.shutdown()
        }
    }

    // Map of ticks for completing sets - array of size equal to chosen count
    var completedSets by remember { mutableStateOf(List(10) { false }) }
    
    // Watch count change to re-size lists
    LaunchedEffect(seriesCount) {
        completedSets = List(10) { it < seriesCount && completedSets.getOrElse(it) { false } }
    }

    var showExerciseMenu by remember { mutableStateOf(false) }

    // --- REST TIMER STATE ---
    var restDurationSeconds by remember { mutableStateOf(90) } // default 90s select
    var currentTimerRemaining by remember { mutableStateOf(0) }
    var timerRunningMax by remember { mutableStateOf(90) }

    // Countdown clock cycle ticker
    LaunchedEffect(currentTimerRemaining) {
        if (currentTimerRemaining > 0) {
            kotlinx.coroutines.delay(1000L)
            currentTimerRemaining -= 1
            if (currentTimerRemaining == 0) {
                // Announcements that rest ended
                tts.speak("Lista. Inicia la siguiente serie.", isTtsEnabled)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .clickable(enabled = false) {}, // prevent closing on click inside
            colors = CardDefaults.cardColors(containerColor = PanelDark),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, NeonGreen)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                // Modal top header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "NUEVA INCURSIÓN DIARIA",
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Aumentando estadísticas físicas",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = TextLight)
                    }
                }

                Divider(color = BorderDark, modifier = Modifier.padding(vertical = 8.dp))

                // Exercise Input Selection Dropdown Trigger
                Text(
                    text = "SELECCIONAR TÉCNICA / EJERCICIO",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(BgDark)
                        .border(1.dp, BorderDark, RoundedCornerShape(6.dp))
                        .clickable { showExerciseMenu = !showExerciseMenu }
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(selectedExercise.categoryColor)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = selectedExercise.name,
                                color = TextLight,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = if (showExerciseMenu) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = TextLight
                        )
                    }
                }

                // Inline Dropdown simulation to avoid native dialog overlay visual limits
                if (showExerciseMenu) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(top = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = PanelSecondary),
                        border = BorderStroke(1.dp, BorderDark)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            androidx.compose.foundation.lazy.LazyColumn {
                                items(EXERCISES_DATABASE) { ex ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedExercise = ex
                                                showExerciseMenu = false
                                                FitTrackSynth.playLowTick()
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(ex.categoryColor))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = ex.name,
                                                color = if (selectedExercise.name == ex.name) NeonGreen else TextLight,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // --- 1. DIRECT YOUTUBE LINK OVERLAY ---
                Button(
                    onClick = {
                        try {
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(selectedExercise.youtubeUrl)
                            )
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "No se pudo abrir YouTube", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x303B82F6)),
                    border = BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("📺 ", fontSize = 14.sp)
                        Text(
                            text = "VER VIDEO GUÍA DE TÉCNICA",
                            color = Color(0xFF93C5FD),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // --- 2. ANATOMICAL SVG-LIKE DIAGRAM ---
                AnatomicalDiagram(
                    musclesWorked = selectedExercise.musclesWorked,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Weight modifier: increment/decrement +/- 2.5 kg
                Text(
                    text = "ESTABLECER DISCOS / PESO DE ENTRADA (KG)",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val curr = weightString.toDoubleOrNull() ?: 50.0
                            val dec = (curr - 2.5).coerceAtLeast(0.0)
                            weightString = String.format("%.1f", dec)
                            FitTrackSynth.playLowTick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PanelSecondary),
                        modifier = Modifier.size(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("-2.5", color = TextLight, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedTextField(
                        value = weightString,
                        onValueChange = { weightString = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = BgDark,
                            unfocusedContainerColor = BgDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedIndicatorColor = NeonGreen,
                            unfocusedIndicatorColor = BorderDark
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    )

                    Button(
                        onClick = {
                            val curr = weightString.toDoubleOrNull() ?: 50.0
                            val inc = curr + 2.5
                            weightString = String.format("%.1f", inc)
                            FitTrackSynth.playLowTick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PanelSecondary),
                        modifier = Modifier.size(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("+2.5", color = TextLight, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sets counter selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NÚMERO DE SERIES: $seriesCount",
                        color = TextLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(3, 4, 5, 6).forEach { num ->
                            val isSel = seriesCount == num
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (isSel) NeonGreen else PanelSecondary)
                                    .border(1.dp, if (isSel) NeonGreen else BorderDark, CircleShape)
                                    .clickable {
                                        seriesCount = num
                                        FitTrackSynth.playLowTick()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = num.toString(),
                                    color = if (isSel) BgDark else TextLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // --- 3. COOLDOWN REST DECRETO TIMERS ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(BgDark)
                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TIEMPO DE DESCANSO",
                            color = TextLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Timer Options 60s, 90s, 120s, 180s
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(60, 90, 120, 180).forEach { secs ->
                                val isSel = restDurationSeconds == secs
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isSel) NeonGreen.copy(alpha = 0.2f) else Color.Transparent)
                                        .border(1.dp, if (isSel) NeonGreen else BorderDark, RoundedCornerShape(4.dp))
                                        .clickable {
                                            restDurationSeconds = secs
                                            FitTrackSynth.playLowTick()
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${secs}s",
                                        color = if (isSel) NeonGreen else TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Countdown visual meter bar
                    if (currentTimerRemaining > 0) {
                        val progressLeft = (currentTimerRemaining.toFloat() / timerRunningMax.toFloat()).coerceIn(0f, 1f)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "DESCANSO ACTIVO: ${currentTimerRemaining}s",
                                color = NeonGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = { currentTimerRemaining = 0 },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Text("OMITIR", color = Color.Red.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progressLeft },
                            color = NeonGreen,
                            trackColor = BorderDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // TRACKING TICK CIRCLES (Tap to complete series and summon synth beeps!)
                Text(
                    text = "MISIONES DE SERIE ELECTRE (TOCA PARA MARCAR):",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (i in 0 until seriesCount) {
                        val isDone = completedSets[i]
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (isDone) NeonGreen else BgDark)
                                .border(1.dp, if (isDone) NeonGreen else BorderDark, CircleShape)
                                .clickable {
                                    val newList = completedSets.toMutableList()
                                    val targetState = !isDone
                                    newList[i] = targetState
                                    completedSets = newList

                                    // Spawn Synth sound triggers according to requirements!
                                    if (targetState) {
                                        // Regular set completed feedback
                                        val totalDoneCount = newList.take(seriesCount).count { it }
                                        if (totalDoneCount == seriesCount) {
                                            // Awesome triumphant chord triggered!
                                            FitTrackSynth.playExerciseComplete()
                                            // TTS announce completed exercises
                                            tts.speak("Excelente. Todas las series complétadas para este módulo.", isTtsEnabled)
                                        } else {
                                            FitTrackSynth.playSetChirp()
                                            // Auto-start rest timer
                                            timerRunningMax = restDurationSeconds
                                            currentTimerRemaining = restDurationSeconds
                                            // Dynamic voice TTS
                                            tts.speak("Serie ${totalDoneCount} completada. Descansa ${restDurationSeconds} segundos.", isTtsEnabled)
                                        }
                                    } else {
                                        // Tick grave feedback (unmarked)
                                        FitTrackSynth.playLowTick()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                " S${i + 1}",
                                color = if (isDone) BgDark else TextLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons inside training modal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, BorderDark),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight)
                    ) {
                        Text("CANCELAR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val wVal = weightString.toDoubleOrNull() ?: 50.0
                            val actualDone = completedSets.take(seriesCount).count { it }
                            
                            val session = WorkoutSession(
                                id = "w_${System.currentTimeMillis()}",
                                name = selectedExercise.name,
                                dateString = "Hoy", // standard
                                xpGained = 10 + (actualDone * 8), // 10 XP per exercise noted + 8 XP per series complete
                                totalVolumeKg = wVal * actualDone * 10, // weight * completed reps estimation
                                totalSeries = actualDone,
                                musclesWorked = selectedExercise.musclesWorked
                            )

                            // Accumulate muscular volumes map
                            val nextVols = selectedExercise.musclesWorked.associateWith { actualDone }

                            // Trigger final success synth melody
                            FitTrackSynth.playWorkoutSavedFanfare()

                            onSave(session, nextVols)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        modifier = Modifier.weight(2f)
                    ) {
                        Text("GUARDAR INCURSIÓN", color = BgDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
