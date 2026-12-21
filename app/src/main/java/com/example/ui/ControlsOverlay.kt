package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FighterSpec
import com.example.ui.theme.EmasKeris
import com.example.ui.theme.EmasKerisBright
import com.example.ui.theme.GadingText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.TempleBorder
import com.example.ui.theme.TempleStone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun ControlsOverlay(
    playerSpec: FighterSpec,
    playerEnergy: Float,
    largeButtons: Boolean,
    onJoystickChange: (Float, Float) -> Unit,
    onBlockChange: (Boolean) -> Unit,
    onPunch: () -> Unit,
    onKick: () -> Unit,
    onSpecial1: () -> Unit,
    onSpecial2: () -> Unit,
    onUltimate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = if (largeButtons) 1.14f else 1f
    val stickSize = (118f * scale).dp
    val mainBtnSize = (58f * scale).dp
    val skillBtnSize = (52f * scale).dp

    val pulseTransition = rememberInfiniteTransition(label = "ult_pulse")
    val ultPulse by pulseTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ult_alpha"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // LEFT: Analog Virtual Joystick
        VirtualJoystick(
            size = stickSize,
            accent = playerSpec.brightColor,
            onMove = onJoystickChange,
            modifier = Modifier.testTag("virtual_joystick")
        )

        // RIGHT: Tactical Combo & Special Cluster
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Special 1, Special 2, Ultimate
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionHoldButton(
                    label = "J1",
                    sublabel = "30",
                    icon = Icons.Default.LocalFireDepartment,
                    size = skillBtnSize,
                    color = playerSpec.primaryColor,
                    borderColor = if (playerEnergy >= 30f) playerSpec.brightColor else TempleBorder,
                    enabled = playerEnergy >= 30f,
                    contentDesc = "Tombol jurus satu ${playerSpec.special1Name}",
                    testTag = "btn_special_1",
                    onPress = onSpecial1
                )

                ActionHoldButton(
                    label = "J2",
                    sublabel = "45",
                    icon = Icons.Default.Bolt,
                    size = skillBtnSize,
                    color = playerSpec.primaryColor,
                    borderColor = if (playerEnergy >= 45f) EmasKerisBright else TempleBorder,
                    enabled = playerEnergy >= 45f,
                    contentDesc = "Tombol jurus dua ${playerSpec.special2Name}",
                    testTag = "btn_special_2",
                    onPress = onSpecial2
                )

                val ultReady = playerEnergy >= 100f
                ActionHoldButton(
                    label = "ULTI",
                    sublabel = if (ultReady) "SIAP" else "100",
                    icon = Icons.Default.Whatshot,
                    size = mainBtnSize,
                    color = if (ultReady) EmasKeris else TempleStone,
                    borderColor = if (ultReady) EmasKerisBright else TempleBorder,
                    enabled = ultReady,
                    glowAlpha = if (ultReady) ultPulse else 1f,
                    contentDesc = "Tombol jurus pamungkas ${playerSpec.ultimateName}",
                    testTag = "btn_ultimate",
                    textColor = if (ultReady) ObsidianNight else GadingText,
                    onPress = onUltimate
                )
            }

            // Bottom Row: Block, Punch, Kick
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BlockHoldButton(
                    size = mainBtnSize,
                    accent = EmasKeris,
                    onBlockChange = onBlockChange,
                    modifier = Modifier.testTag("btn_block")
                )

                ActionHoldButton(
                    label = "PUKUL",
                    sublabel = "×3",
                    icon = Icons.Default.FlashOn,
                    size = mainBtnSize + 4.dp,
                    color = playerSpec.primaryColor.copy(alpha = 0.85f),
                    borderColor = playerSpec.brightColor,
                    enabled = true,
                    contentDesc = "Tombol pukul kombo",
                    testTag = "btn_punch",
                    onPress = onPunch
                )

                ActionHoldButton(
                    label = "TENDANG",
                    sublabel = "",
                    icon = Icons.Default.SportsMartialArts,
                    size = mainBtnSize + 4.dp,
                    color = Color(0xFF8C3B14).copy(alpha = 0.88f),
                    borderColor = EmasKeris,
                    enabled = true,
                    contentDesc = "Tombol tendang",
                    testTag = "btn_kick",
                    onPress = onKick
                )
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    size: Dp,
    accent: Color,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Joystick virtual pengarah petarung" }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    active = true
                    val maxRadius = this.size.width * 0.36f
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)

                    fun update(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadius) {
                            val angle = atan2(delta.y, delta.x)
                            Offset(cos(angle) * maxRadius, sin(angle) * maxRadius)
                        } else {
                            delta
                        }
                        knobOffset = clamped
                        onMove(clamped.x / maxRadius, clamped.y / maxRadius)
                    }

                    update(down.position)
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null) {
                            if (change.pressed) {
                                update(change.position)
                                change.consume()
                            } else {
                                break
                            }
                        } else {
                            break
                        }
                    } while (true)

                    active = false
                    knobOffset = Offset.Zero
                    onMove(0f, 0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val center = Offset(r, r)

            // Outer translucent obsidian ring
            drawCircle(
                color = ObsidianNight.copy(alpha = 0.54f),
                radius = r - 4f,
                center = center
            )
            drawCircle(
                color = if (active) accent.copy(alpha = 0.85f) else EmasKeris.copy(alpha = 0.42f),
                radius = r - 4f,
                center = center,
                style = Stroke(width = 3f)
            )

            // Subtle directional notches (N, S, E, W)
            val tickR = r * 0.78f
            listOf(
                Offset(center.x, center.y - tickR),
                Offset(center.x, center.y + tickR),
                Offset(center.x - tickR, center.y),
                Offset(center.x + tickR, center.y)
            ).forEach { pt ->
                drawCircle(color = GadingText.copy(alpha = 0.35f), radius = 4f, center = pt)
            }

            // Inner thumb knob
            val knobCenter = center + knobOffset
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (active) accent else Color(0xFF473730),
                        ObsidianNight.copy(alpha = 0.92f)
                    ),
                    center = knobCenter,
                    radius = r * 0.4f
                ),
                radius = r * 0.36f,
                center = knobCenter
            )
            drawCircle(
                color = if (active) EmasKerisBright else GadingText.copy(alpha = 0.5f),
                radius = r * 0.36f,
                center = knobCenter,
                style = Stroke(width = 2.5f)
            )
        }
    }
}

@Composable
private fun ActionHoldButton(
    label: String,
    sublabel: String,
    icon: ImageVector,
    size: Dp,
    color: Color,
    borderColor: Color,
    enabled: Boolean,
    contentDesc: String,
    testTag: String,
    glowAlpha: Float = 1f,
    textColor: Color = GadingText,
    onPress: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val alpha = if (!enabled) 0.42f else if (pressed) 0.76f else glowAlpha

    Surface(
        shape = CircleShape,
        color = if (enabled) color.copy(alpha = 0.78f) else TempleStone.copy(alpha = 0.62f),
        border = BorderStroke(if (pressed) 3.dp else 2.dp, borderColor),
        modifier = Modifier
            .size(size)
            .alpha(alpha)
            .clip(CircleShape)
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
            .pointerInput(enabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    pressed = true
                    if (enabled) onPress()
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = textColor
            )
            if (sublabel.isNotEmpty()) {
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                    color = textColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun BlockHoldButton(
    size: Dp,
    accent: Color,
    onBlockChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var held by remember { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (held) accent.copy(alpha = 0.85f) else TempleStone.copy(alpha = 0.72f),
                CircleShape
            )
            .border(if (held) 3.dp else 2.dp, if (held) EmasKerisBright else accent.copy(alpha = 0.75f), CircleShape)
            .semantics { contentDescription = "Tahan untuk menangkis serangan" }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    held = true
                    onBlockChange(true)
                    waitForUpOrCancellation()
                    held = false
                    onBlockChange(false)
                }
            }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = if (held) ObsidianNight else EmasKerisBright,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "TANGKIS",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                color = if (held) ObsidianNight else GadingText
            )
        }
    }
}
