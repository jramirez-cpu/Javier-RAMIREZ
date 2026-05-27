package com.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun AnatomicalDiagram(
    musclesWorked: List<String>,
    modifier: Modifier = Modifier
) {
    val cleanWorked = musclesWorked.map { it.lowercase().trim() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(BgDark)
            .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "HOLOGRAMA DE ESTIMULACIÓN MUSCULAR",
                color = NeonGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Front Side
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("VISTA FRONTAL", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawAnatomyOutline(centerX = size.width / 2f, h = size.height, isFront = true, worked = cleanWorked)
                    }
                }

                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(BorderDark)
                )

                // Back Side
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("VISTA TRASERA", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawAnatomyOutline(centerX = size.width / 2f, h = size.height, isFront = false, worked = cleanWorked)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawAnatomyOutline(
    centerX: Float,
    h: Float,
    isFront: Boolean,
    worked: List<String>
) {
    val accentGreen = Color(0xFF39FF14) // Glowing NeonGreen
    val neutralMuted = Color(0xFF1F2F24) // Dark steel wireframe

    fun getMuscleColor(names: List<String>): Color {
        val isActive = names.any { it in worked }
        return if (isActive) accentGreen else neutralMuted
    }

    // 1. HEAD (neutral)
    drawCircle(
        color = Color(0xFF334139),
        radius = h * 0.08f,
        center = Offset(centerX, h * 0.12f)
    )
    drawCircle(
        color = BorderDark,
        radius = h * 0.08f,
        center = Offset(centerX, h * 0.12f),
        style = Stroke(width = 1.5f)
    )

    // Neck
    drawRect(
        color = Color(0xFF334139),
        topLeft = Offset(centerX - h * 0.02f, h * 0.20f),
        size = Size(h * 0.04f, h * 0.04f)
    )

    if (isFront) {
        // --- FRONT MUSCLES ---
        // SHOULDERS (hombros)
        val shoulderColor = getMuscleColor(listOf("hombros", "hombro"))
        drawCircle(color = shoulderColor, radius = h * 0.05f, center = Offset(centerX - h * 0.11f, h * 0.28f))
        drawCircle(color = shoulderColor, radius = h * 0.05f, center = Offset(centerX + h * 0.11f, h * 0.28f))

        // CHEST (pecho)
        val chestColor = getMuscleColor(listOf("pecho", "pectorales"))
        drawRoundRect(
            color = chestColor,
            topLeft = Offset(centerX - h * 0.10f, h * 0.27f),
            size = Size(h * 0.09f, h * 0.11f),
            cornerRadius = CornerRadius(4f)
        )
        drawRoundRect(
            color = chestColor,
            topLeft = Offset(centerX + h * 0.01f, h * 0.27f),
            size = Size(h * 0.09f, h * 0.11f),
            cornerRadius = CornerRadius(4f)
        )

        // BICEPS (biceps)
        val bicepsColor = getMuscleColor(listOf("biceps", "bíceps"))
        drawRoundRect(
            color = bicepsColor,
            topLeft = Offset(centerX - h * 0.15f, h * 0.36f),
            size = Size(h * 0.04f, h * 0.15f),
            cornerRadius = CornerRadius(4f)
        )
        drawRoundRect(
            color = bicepsColor,
            topLeft = Offset(centerX + h * 0.11f, h * 0.36f),
            size = Size(h * 0.04f, h * 0.15f),
            cornerRadius = CornerRadius(4f)
        )

        // CORE ABS (abdominales)
        val absColor = getMuscleColor(listOf("abdominales", "abdomen", "core"))
        drawRoundRect(
            color = absColor,
            topLeft = Offset(centerX - h * 0.07f, h * 0.40f),
            size = Size(h * 0.14f, h * 0.18f),
            cornerRadius = CornerRadius(6f)
        )

        // QUADS (cuadriceps)
        val quadsColor = getMuscleColor(listOf("cuadriceps", "cuádriceps"))
        drawRoundRect(
            color = quadsColor,
            topLeft = Offset(centerX - h * 0.08f, h * 0.61f),
            size = Size(h * 0.07f, h * 0.26f),
            cornerRadius = CornerRadius(8f)
        )
        drawRoundRect(
            color = quadsColor,
            topLeft = Offset(centerX + h * 0.01f, h * 0.61f),
            size = Size(h * 0.07f, h * 0.26f),
            cornerRadius = CornerRadius(8f)
        )

    } else {
        // --- BACK MUSCLES ---
        // SHOULDERS (hombros - back view delts)
        val shoulderColor = getMuscleColor(listOf("hombros", "hombro"))
        drawCircle(color = shoulderColor, radius = h * 0.05f, center = Offset(centerX - h * 0.11f, h * 0.28f))
        drawCircle(color = shoulderColor, radius = h * 0.05f, center = Offset(centerX + h * 0.11f, h * 0.28f))

        // UPPER BACK / DORSALS (espalda)
        val backColor = getMuscleColor(listOf("espalda", "dorsales"))
        drawRoundRect(
            color = backColor,
            topLeft = Offset(centerX - h * 0.12f, h * 0.27f),
            size = Size(h * 0.24f, h * 0.18f),
            cornerRadius = CornerRadius(8f)
        )

        // TRICEPS (triceps)
        val tricepsColor = getMuscleColor(listOf("triceps", "tríceps"))
        drawRoundRect(
            color = tricepsColor,
            topLeft = Offset(centerX - h * 0.15f, h * 0.36f),
            size = Size(h * 0.04f, h * 0.15f),
            cornerRadius = CornerRadius(4f)
        )
        drawRoundRect(
            color = tricepsColor,
            topLeft = Offset(centerX + h * 0.11f, h * 0.36f),
            size = Size(h * 0.04f, h * 0.15f),
            cornerRadius = CornerRadius(4f)
        )

        // GLUTES (gluteos)
        val gluteColor = getMuscleColor(listOf("gluteos", "glúteos", "cadera"))
        drawRoundRect(
            color = gluteColor,
            topLeft = Offset(centerX - h * 0.09f, h * 0.48f),
            size = Size(h * 0.18f, h * 0.11f),
            cornerRadius = CornerRadius(8f)
        )

        // HAMSTRINGS (isquiotibiales)
        val hamsColor = getMuscleColor(listOf("isquiotibiales", "isquios"))
        drawRoundRect(
            color = hamsColor,
            topLeft = Offset(centerX - h * 0.08f, h * 0.61f),
            size = Size(h * 0.07f, h * 0.26f),
            cornerRadius = CornerRadius(8f)
        )
        drawRoundRect(
            color = hamsColor,
            topLeft = Offset(centerX + h * 0.01f, h * 0.61f),
            size = Size(h * 0.07f, h * 0.26f),
            cornerRadius = CornerRadius(8f)
        )

        // CALVES (gemelos)
        val calvesColor = getMuscleColor(listOf("gemelos", "pantorrillas"))
        drawRoundRect(
            color = calvesColor,
            topLeft = Offset(centerX - h * 0.06f, h * 0.89f),
            size = Size(h * 0.05f, h * 0.10f),
            cornerRadius = CornerRadius(4f)
        )
        drawRoundRect(
            color = calvesColor,
            topLeft = Offset(centerX + h * 0.01f, h * 0.89f),
            size = Size(h * 0.05f, h * 0.10f),
            cornerRadius = CornerRadius(4f)
        )
    }

    // Outer wireframe container bounds to look computerized
    drawRect(
        color = BorderDark.copy(alpha = 0.4f),
        topLeft = Offset(centerX - h * 0.22f, h * 0.01f),
        size = Size(h * 0.44f, h * 0.98f),
        style = Stroke(width = 1f)
    )
}
