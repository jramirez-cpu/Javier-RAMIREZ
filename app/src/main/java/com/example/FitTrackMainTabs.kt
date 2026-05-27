package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

// Predefined 30 disciplined Quotes
val MOTIVATIONAL_QUOTES = listOf(
    "El dolor es temporal. El despertar es para siempre.",
    "No entiendo la rendición. No está en mi sistema.",
    "Un paso más hoy significa un límite superado mañana.",
    "¿Te detendrás porque estás cansado o seguirás hasta vencer al sistema?",
    "La disciplina es el puente que te lleva del Rango E al Rango S.",
    "Tus músculos son las armas que forjas en la mazmorra del gimnasio.",
    "Cada repetición te acerca un paso más al despertar absoluto del Monarca.",
    "Los que se rinden quedan atrapados en las mazmorras de rango inferior.",
    "No busques atajos. El sistema registra cada gota de sudor.",
    "La racha de hoy es tu armadura para los desafíos de mañana.",
    "No son series pesadas; son misiones de incursión que debes conquistar.",
    "Levantarse de la cama es la primera batalla del día. Conquístala.",
    "Enfrenta al espejo. Ese es tu único rival real en el abismo.",
    "El único mal entrenamiento es el que no se convirtió en XP de combate.",
    "Tus glúteos y piernas son los pilares sobre los que se sostiene tu reino.",
    "El descanso inteligente esculpe campeones, la inactividad crónica debilita armas.",
    "Hoy decides si quieres ser víctima o cazador supremo de tu destino.",
    "Cruza la puerta del gimnasio, tu portal personal hacia el despertar.",
    "El cansancio mental se diluye con el esfuerzo físico constante.",
    "Cada disco extra es un nivel añadido de potencia física pura.",
    "Tus hombros cargarán el peso de la corona del Monarca de las Sombras.",
    "La regularidad silenciosa vence a la genialidad esporádica todos los días.",
    "Aprovecha el fallo muscular. Ahí es donde el sistema rompe tus barreras.",
    "Incluso el entrenamiento más corto supera al que nunca iniciaste.",
    "La nutrición correcta recarga tus puntos de energía e inmunidad muscular.",
    "Mantén los ojos abiertos. La falta de enfoque abre la ventana al fracaso.",
    "Suda en la oscuridad de la sala para presumir tus medallas de rango alto.",
    "El camino de las sombras es estrecho, solitario e indestructible.",
    "Superar tus antiguos números no es opcional, es una directiva obligatoria.",
    "La fatiga de hoy es el poder supremo que heredarás mañana."
)

// --- MUSIC TAB WORKFLOW ---

@Composable
fun MusicTabScreen() {
    val context = LocalContext.current

    // Launch deeplink launcher standard code
    fun launchMusicDeeplink(packageName: String, uriScheme: String, fallbackUrl: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriScheme))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback opening
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl))
                browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(browserIntent)
            } catch (we: Exception) {
                Toast.makeText(context, "No se pudo abrir el servicio de música", Toast.LENGTH_SHORT).show()
                we.printStackTrace()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "INCURSIÓN MUSICAL",
            color = NeonGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Text(
            text = "CANALES DE RECARGA DE ENERGÍA",
            color = TextLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Sincroniza tus latidos al ritmo de las pistas de batalla para aumentar la fuerza y resistencia corporal.",
            color = TextMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Tarjeta Spotify
        MusicServiceCard(
            name = "SPOTIFY CLIENT",
            themeColor = Color(0xFF1DB954),
            description = "Listas de reproducción electrónica pesada, metal melódico e himnos de batalla Boss Fight.",
            iconTag = "🟢",
            onClick = {
                launchMusicDeeplink("com.spotify.music", "spotify://", "https://open.spotify.com")
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Tarjeta Apple Music
        MusicServiceCard(
            name = "APPLE MUSIC",
            themeColor = Color(0xFFFC3C44),
            description = "Canciones épicas sin compresión para máxima amplificación de reflejos.",
            iconTag = "🍎",
            onClick = {
                launchMusicDeeplink("com.apple.android.music", "music://", "https://music.apple.com")
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Tarjeta YouTube Music
        MusicServiceCard(
            name = "YOUTUBE MUSIC",
            themeColor = Color(0xFFFF0000),
            description = "Mezclas de remixes en vivo, remixes hardcore de anime e instrumentales inspiradas en Solo Leveling.",
            iconTag = "▶️",
            onClick = {
                launchMusicDeeplink("com.google.android.apps.youtube.music", "youtubemusic://", "https://music.youtube.com")
            }
        )
    }
}

@Composable
fun MusicServiceCard(
    name: String,
    themeColor: Color,
    description: String,
    iconTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
            .clickable { 
                FitTrackSynth.playLowTick()
                onClick() 
            },
        colors = CardDefaults.cardColors(containerColor = PanelDark)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(themeColor.copy(alpha = 0.15f))
                    .border(1.dp, themeColor, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(iconTag, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = themeColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = description,
                    color = TextLight,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowOutward,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// --- QUOTES TAB WORKFLOW ---

@Composable
fun QuotesTabScreen(
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit
) {
    var activeQuoteIndex by remember { mutableStateOf(0) }
    var triggerAnimation by remember { mutableStateOf(true) }

    LaunchedEffect(triggerAnimation) {
        if (triggerAnimation) {
            triggerAnimation = false
        }
    }

    // Set initial quote index randomly
    LaunchedEffect(Unit) {
        activeQuoteIndex = MOTIVATIONAL_QUOTES.indices.random()
    }

    val activeQuoteText = MOTIVATIONAL_QUOTES.getOrElse(activeQuoteIndex) { MOTIVATIONAL_QUOTES[0] }
    val isFav = favorites.contains(activeQuoteText)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp)
    ) {
        Text(
            text = "DECRETOS DE DISCIPLINA",
            color = NeonGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = "DECRETOS DE SOBERANÍA",
            color = TextLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp)
        )

        // Main Animated Quote Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(160.dp)
                .border(1.dp, NeonGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.FormatQuote,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(36.dp)
                )

                AnimatedContent(
                    targetState = activeQuoteText,
                    transitionSpec = {
                        slideInVertically { height -> height } + fadeIn() togetherWith
                                slideOutVertically { height -> -height } + fadeOut()
                    },
                    label = "QuoteAnimation"
                ) { targetQuote ->
                    Text(
                        text = "\"$targetQuote\"",
                        color = TextLight,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            FitTrackSynth.playLowTick()
                            onToggleFavorite(activeQuoteText)
                        }
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFav) Color.Red else TextMuted
                        )
                    }

                    Button(
                        onClick = {
                            activeQuoteIndex = MOTIVATIONAL_QUOTES.indices.random()
                            FitTrackSynth.playSetChirp()
                            triggerAnimation = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Autorenew, contentDescription = null, tint = BgDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("OTRA INSPIRACIÓN", color = BgDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Display favorite list headers
        Text(
            text = "TUS DECRETOS FAVORITOS GUARDADOS",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(PanelDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.BookmarkBorder, contentDescription = null, tint = TextMuted, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ningún decreto guardado.\nSella tus decretos pulsando el corazón de arriba.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favorites.toList()) { favQuote ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
                        colors = CardDefaults.cardColors(containerColor = PanelDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = favQuote,
                                color = TextLight,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    FitTrackSynth.playLowTick()
                                    onToggleFavorite(favQuote)
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- AJUSTES TAB WORKFLOW ---

@Composable
fun SettingsTabScreen(
    profile: UserProfile,
    restDay: String,
    onRestDayChange: (String) -> Unit,
    userLevel: Int,
    userXp: Int,
    onWipeData: () -> Unit
) {
    val context = LocalContext.current
    var showWipeConfirm by remember { mutableStateOf(false) }
    var showRestDropdown by remember { mutableStateOf(false) }

    val daysOfWeek = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo", "Fin de semana")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp)
    ) {
        Text(
            text = "PANEL DE SISTEMA",
            color = NeonGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = "CONFIGURACIÓN DEL CAZADOR",
            color = TextLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp)
        )

        // Hunting character summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonGreen.copy(alpha = 0.1f))
                        .border(1.dp, NeonGreen, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🤺", fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(text = profile.name.uppercase(), color = TextLight, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = "Estatura: ${profile.heightCm} cm | Peso: ${profile.weightKg} kg", color = TextMuted, fontSize = 12.sp)
                    Text(text = "Clasificacíon: ${profile.somatotypeType.uppercase()}", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Rest Day Choose panel
        Text(
            text = "GESTIONAR DÍA DE DESCANSO CLAVE",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(PanelDark)
                .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                .clickable { showRestDropdown = !showRestDropdown }
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Weekend, contentDescription = null, tint = NeonGreen)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = restDay, color = TextLight, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
            }
        }

        if (showRestDropdown) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = BorderStroke(1.dp, BorderDark)
            ) {
                Column {
                    daysOfWeek.forEach { day ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onRestDayChange(day)
                                    showRestDropdown = false
                                    FitTrackSynth.playLowTick()
                                }
                                .padding(14.dp)
                        ) {
                            Text(
                                text = day,
                                color = if (restDay == day) NeonGreen else TextLight,
                                fontSize = 13.sp,
                                fontWeight = if (restDay == day) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Level Up progress indicator inside settings
        Text(
            text = "MEDIDAS DE PROGRESIÓN DE NIVEL",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = PanelDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "XP Total: $userXp Pts", color = TextLight, fontSize = 13.sp)
                    Text(text = "Nivel del Cazador Corriente: $userLevel", color = NeonGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Linear progress indicator towards next target
                val rank = getRankByXp(userXp)
                val completedInCurrentRange = userXp - rank.min
                val totalRange = rank.max - rank.min
                val progressVal = if (totalRange > 0) completedInCurrentRange.toFloat() / totalRange.toFloat() else 1f

                LinearProgressIndicator(
                    progress = { progressVal },
                    color = NeonGreen,
                    trackColor = BorderDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Próximo rango alcanzado a los ${rank.max} XP.",
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Reset All Database Button
        if (showWipeConfirm) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = PanelDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "¡ADVERTENCIA DE REINICIO!",
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "¿Deseas borrar por completo todos tus niveles, XP, conjuntos vistiendo a tu avatar y tus metas de series? Esto es irreversible.",
                        color = TextLight,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showWipeConfirm = false },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, BorderDark),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight)
                        ) {
                            Text("CONSERVAR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                FitsHistoryWipedToast(context)
                                onWipeData()
                                showWipeConfirm = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("BORRAR TODO", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = {
                    FitTrackSynth.playLowTick()
                    showWipeConfirm = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0x20EF4444)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "REINICIAR TODOS LOS DATOS",
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

fun FitsHistoryWipedToast(context: Context) {
    Toast.makeText(context, "SISTEMA: Base de datos borrada con éxito.", Toast.LENGTH_LONG).show()
}
