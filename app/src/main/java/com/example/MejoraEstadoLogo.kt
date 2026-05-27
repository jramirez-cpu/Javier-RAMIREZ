package com.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonGreen

@Composable
fun MejoraEstadoLogo(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.size(48.dp)
    ) {
        val w = size.width
        val h = size.height
        val neon = Color(0xFF39FF14) // Neon green highlighter

        // 1. HUD FRAMING
        // Corner bracket Top-Left
        drawLine(neon, Offset(0f, 0f), Offset(w * 0.25f, 0f), strokeWidth = 2.5f)
        drawLine(neon, Offset(0f, 0f), Offset(0f, h * 0.25f), strokeWidth = 2.5f)

        // Corner bracket Top-Right
        drawLine(neon, Offset(w, 0f), Offset(w * 0.75f, 0f), strokeWidth = 2.5f)
        drawLine(neon, Offset(w, 0f), Offset(w, h * 0.25f), strokeWidth = 2.5f)

        // Corner bracket Bottom-Left
        drawLine(neon, Offset(0f, h), Offset(w * 0.25f, h), strokeWidth = 2.5f)
        drawLine(neon, Offset(0f, h), Offset(0f, h * 0.75f), strokeWidth = 2.5f)

        // Corner bracket Bottom-Right
        drawLine(neon, Offset(w, h), Offset(w * 0.75f, h), strokeWidth = 2.5f)
        drawLine(neon, Offset(w, h), Offset(w, h * 0.75f), strokeWidth = 2.5f)

        // Subtle tech dots inside HUD frame corners
        drawCircle(neon.copy(alpha = 0.5f), radius = 2.5f, center = Offset(w * 0.15f, h * 0.15f))
        drawCircle(neon.copy(alpha = 0.5f), radius = 2.5f, center = Offset(w * 0.85f, h * 0.15f))
        drawCircle(neon.copy(alpha = 0.5f), radius = 2.5f, center = Offset(w * 0.15f, h * 0.85f))
        drawCircle(neon.copy(alpha = 0.5f), radius = 2.5f, center = Offset(w * 0.85f, h * 0.85f))

        // 2. DUMBBELL (PESA)
        // Central Connecting Grip Bar (angled slightly or horizontal)
        val cy = h * 0.5f
        drawRoundRect(
            color = Color(0xFF94A3B8), // slate-400
            topLeft = Offset(w * 0.22f, cy - h * 0.05f),
            size = Size(w * 0.56f, h * 0.10f),
            cornerRadius = CornerRadius(2f, 2f)
        )

        // Left Plates (three rounded blocks)
        drawRoundRect(
            color = Color(0xFF475569), // slate-600
            topLeft = Offset(w * 0.14f, cy - h * 0.22f),
            size = Size(w * 0.08f, h * 0.44f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = Color(0xFF334155), // slate-700
            topLeft = Offset(w * 0.08f, cy - h * 0.28f),
            size = Size(w * 0.06f, h * 0.56f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Right Plates (mirror)
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(w * 0.78f, cy - h * 0.22f),
            size = Size(w * 0.08f, h * 0.44f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = Color(0xFF334155),
            topLeft = Offset(w * 0.86f, cy - h * 0.28f),
            size = Size(w * 0.06f, h * 0.56f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // 3. LIGHTNING BOLT (RAYO) (drawn on top using a custom Path, filled with semi-translucent neon glow)
        val boltPath = Path().apply {
            moveTo(w * 0.62f, h * 0.08f)   // Top tip
            lineTo(w * 0.40f, h * 0.52f)   // Inner corner left
            lineTo(w * 0.56f, h * 0.52f)   // Right connector
            lineTo(w * 0.38f, h * 0.92f)   // Bottom tip
            lineTo(w * 0.58f, h * 0.48f)   // Inner corner right
            lineTo(w * 0.44f, h * 0.48f)   // Left connector
            close()
        }

        // Draw shadow/glow of bolt
        drawPath(
            path = boltPath,
            color = neon.copy(alpha = 0.35f)
        )
        // Draw crisp online bolt border
        drawPath(
            path = boltPath,
            color = neon,
            style = Stroke(width = 2.5f)
        )
    }
}
