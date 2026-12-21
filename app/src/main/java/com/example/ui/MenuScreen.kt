package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BaraMerapi
import com.example.ui.theme.BaraMerapiBright
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmasKeris
import com.example.ui.theme.EmasKerisBright
import com.example.ui.theme.GadingMuted
import com.example.ui.theme.GadingText
import com.example.ui.theme.GiokSegara
import com.example.ui.theme.GiokSegaraBright
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.TempleBorder
import com.example.ui.theme.TempleStone
import kotlin.random.Random

private data class MenuEmber(val x: Float, val yOffset: Float, val speed: Float, val size: Float, val isTeal: Boolean)

@Composable
fun MenuScreen(
    bestScore: Int?,
    arcadeClears: Int,
    onStartArcade: () -> Unit,
    onStartVsAi: () -> Unit,
    onOpenMoves: () -> Unit,
    onOpenRecords: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "menu_anim")
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val emberPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing), RepeatMode.Restart),
        label = "embers"
    )
    val embers = remember {
        List(28) {
            MenuEmber(
                x = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = 0.7f + Random.nextFloat() * 0.9f,
                size = 2f + Random.nextFloat() * 4.2f,
                isTeal = it % 3 == 0
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianNight)) {
        // Dramatic Arena Background
        Image(
            painter = painterResource(id = R.drawable.img_arena_merapi),
            contentDescription = stringResource(R.string.cd_arena_bg),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic vignette & center readability gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to ObsidianNight.copy(alpha = 0.72f),
                        0.45f to ObsidianNight.copy(alpha = 0.28f),
                        1f to ObsidianNight.copy(alpha = 0.88f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to BaraMerapi.copy(alpha = 0.22f),
                        0.5f to ObsidianNight.copy(alpha = 0.55f),
                        1f to GiokSegara.copy(alpha = 0.22f)
                    )
                )
        )

        // Drifting elemental embers
        Canvas(modifier = Modifier.fillMaxSize()) {
            embers.forEach { e ->
                val progress = (emberPhase * e.speed + e.yOffset) % 1f
                val px = e.x * size.width
                val py = size.height * (1f - progress)
                val alpha = (1f - progress).coerceIn(0f, 1f) * 0.85f
                drawCircle(
                    color = if (e.isTeal) GiokSegaraBright.copy(alpha = alpha) else BaraMerapiBright.copy(alpha = alpha),
                    radius = e.size * density * 0.55f,
                    center = Offset(px, py)
                )
            }
        }

        // Lobby left/right character photos intentionally removed for a clean main menu view

        // Safe-area center command column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top subtle status pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (bestScore != null && bestScore > 0) {
                    Surface(
                        color = TempleStone.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, EmasKeris.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = EmasKeris, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Skor Terbaik: $bestScore",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmasKerisBright
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                if (arcadeClears > 0) {
                    Surface(
                        color = TempleStone.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, GiokSegara.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = GiokSegaraBright, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Juara Arcade ×$arcadeClears",
                                style = MaterialTheme.typography.labelLarge,
                                color = GiokSegaraBright
                            )
                        }
                    }
                }
            }

            // Center Title & Action Stack
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.width(28.dp).height(1.5.dp).background(EmasKeris.copy(alpha = 0.8f)))
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = BaraMerapiBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.menu_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.8.sp),
                        color = EmasKerisBright
                    )
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = GiokSegaraBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(Modifier.width(28.dp).height(1.5.dp).background(EmasKeris.copy(alpha = 0.8f)))
                }

                Text(
                    text = stringResource(R.string.menu_title),
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    letterSpacing = 6.sp,
                    color = GadingText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        shadowElevation = 18f
                    }
                )

                Spacer(Modifier.height(6.dp))

                // Primary CTA Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onStartArcade,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BaraMerapi,
                            contentColor = GadingText
                        ),
                        border = BorderStroke(1.5.dp, EmasKeris.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .width(210.dp)
                            .testTag("btn_arcade_mode")
                    ) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_arcade),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = onStartVsAi,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GiokSegaraDark,
                            contentColor = GadingText
                        ),
                        border = BorderStroke(1.5.dp, GiokSegaraBright.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .width(180.dp)
                            .testTag("btn_vs_ai_mode")
                    ) {
                        Icon(Icons.Default.SportsKabaddi, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_vs_ai),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Secondary Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MenuSecondaryButton(
                        label = stringResource(R.string.btn_moves),
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        tag = "btn_moves",
                        onClick = onOpenMoves
                    )
                    MenuSecondaryButton(
                        label = stringResource(R.string.btn_records),
                        icon = Icons.Default.EmojiEvents,
                        tag = "btn_records",
                        onClick = onOpenRecords
                    )
                }
            }

            // Bottom subtle roster/arena tagline
            Row(
                modifier = Modifier.fillMaxWidth().alpha(0.9f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "4 PENDEKAR  •  ANIMASI KOMBO & JURUS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                    color = BaraMerapiBright
                )
                Text(
                    text = "6 ARENA: CANDI • SAWAH • KOPDES • KOTA",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                    color = GiokSegaraBright
                )
            }
        }
    }
}

@Composable
private fun MenuSecondaryButton(
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, TempleBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = TempleStone.copy(alpha = 0.84f),
            contentColor = GadingText
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Icon(icon, contentDescription = null, tint = EmasKeris, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = GadingText)
    }
}

private val GiokSegaraDark = Color(0xFF0E4F49)
