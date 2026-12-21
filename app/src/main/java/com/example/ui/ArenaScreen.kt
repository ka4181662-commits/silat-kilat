package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.sin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ActionType
import com.example.game.AppSettings
import com.example.game.CombatSnapshot
import com.example.game.FighterId
import com.example.game.GameMode
import com.example.game.MatchResult
import com.example.game.RosterCatalog
import com.example.game.RoundPhase
import com.example.ui.theme.BaraMerapi
import com.example.ui.theme.BaraMerapiBright
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmasKeris
import com.example.ui.theme.EmasKerisBright
import com.example.ui.theme.GadingMuted
import com.example.ui.theme.GadingText
import com.example.ui.theme.GiokSegara
import com.example.ui.theme.GiokSegaraBright
import com.example.ui.theme.HpGreen
import com.example.ui.theme.HpRed
import com.example.ui.theme.HpYellow
import com.example.ui.theme.MerahDarah
import com.example.ui.theme.MerahDarahBright
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.TempleBorder
import com.example.ui.theme.TempleStone
import kotlin.math.ceil
import kotlin.random.Random

@Composable
fun ArenaScreen(
    snapshot: CombatSnapshot,
    settings: AppSettings,
    onTickFrame: (Float) -> Unit,
    onJoystickChange: (Float, Float) -> Unit,
    onBlockChange: (Boolean) -> Unit,
    onPunch: () -> Unit,
    onKick: () -> Unit,
    onSpecial1: () -> Unit,
    onSpecial2: () -> Unit,
    onUltimate: () -> Unit,
    onTogglePause: () -> Unit,
    onRematch: () -> Unit,
    onNextStage: () -> Unit,
    onExitMenu: () -> Unit
) {
    val playerPoseState = remember { SmoothPoseState() }
    val opponentPoseState = remember { SmoothPoseState() }
    val playerClonePoseState = remember { SmoothPoseState() }
    val opponentClonePoseState = remember { SmoothPoseState() }
    var animClock by remember { mutableFloatStateOf(0f) }
    var lastFrameDt by remember { mutableFloatStateOf(0.016f) }
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = nanos
                lastFrameDt = dt
                animClock += dt
                onTickFrame(dt)
            }
        }
    }

    val playerSpec = RosterCatalog.specFor(snapshot.player.specId)
    val oppSpec = RosterCatalog.specFor(snapshot.opponent.specId)
    val imageRes = RosterCatalog.arenaDrawable(snapshot.arenaId)

    Box(modifier = Modifier.fillMaxSize().background(ObsidianNight)) {
        // 1. Arena Backdrop (image for Candi Merapi / Pantai Segara / Halaman Kopdes, live animated Canvas for Sawah / Kota / Gerhana)
        if (imageRes != null) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = stringResource(R.string.cd_arena_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawStylizedArenaBackdrop(snapshot.arenaId, animClock)
            }
        }

        if (snapshot.eclipseOverlay && imageRes != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x994A0404),
                            0.5f to Color(0x337F1D1D),
                            1f to Color(0xAA160404)
                        )
                    )
            )
        }

        if (snapshot.ultimateDimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianNight.copy(alpha = snapshot.ultimateDimAlpha))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to ObsidianNight.copy(alpha = 0.36f),
                        0.22f to Color.Transparent,
                        0.76f to Color.Transparent,
                        1f to ObsidianNight.copy(alpha = 0.56f)
                    )
                )
        )

        // 2. Main Real-time 2D Articulated Combat Canvas
        val shakeX = if (snapshot.screenShake > 0.5f) (Random.nextFloat() - 0.5f) * snapshot.screenShake * 1.9f else 0f
        val shakeY = if (snapshot.screenShake > 0.5f) (Random.nextFloat() - 0.5f) * snapshot.screenShake * 1.3f else 0f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val groundY = h * 0.84f
            val worldToX: (Float) -> Float = { wx -> (wx / 1000f) * w }
            val worldScale = h / 420f
            val rigScale = h / 320f

            // Update silky-smooth interpolated poses every frame
            val pTarget = computeFighterPose(
                action = snapshot.player.action,
                actionTimer = snapshot.player.actionTimer,
                actionDuration = snapshot.player.actionDuration,
                clock = animClock,
                phaseOffset = 0f,
                velocityX = if (snapshot.player.facingRight) snapshot.player.vx else -snapshot.player.vx,
                specId = snapshot.player.specId
            )
            val oTarget = computeFighterPose(
                action = snapshot.opponent.action,
                actionTimer = snapshot.opponent.actionTimer,
                actionDuration = snapshot.opponent.actionDuration,
                clock = animClock,
                phaseOffset = 1.8f,
                velocityX = if (snapshot.opponent.facingRight) snapshot.opponent.vx else -snapshot.opponent.vx,
                specId = snapshot.opponent.specId
            )
            val pPose = if (snapshot.isPaused) playerPoseState.current else playerPoseState.update(pTarget, lastFrameDt, snapshot.player.action)
            val oPose = if (snapshot.isPaused) opponentPoseState.current else opponentPoseState.update(oTarget, lastFrameDt, snapshot.opponent.action)

            withTransform({
                translate(left = shakeX, top = shakeY)
                scale(scaleX = snapshot.cameraZoom, scaleY = snapshot.cameraZoom, pivot = Offset(w / 2f, h * 0.62f))
            }) {
                // Pose-matched AfterImages during dashes & ultimates!
                snapshot.afterImages.forEach { ghost ->
                    val alpha = (ghost.life / ghost.maxLife).coerceIn(0f, 1f) * 0.42f
                    drawArticulatedFighter(
                        spec = RosterCatalog.specFor(ghost.specId),
                        action = ghost.action,
                        actionTimer = ghost.actionTimer,
                        actionDuration = ghost.actionDuration,
                        facingRight = ghost.facingRight,
                        centerX = worldToX(ghost.x),
                        bottomY = groundY - ghost.y * worldScale * 0.68f,
                        scale = rigScale,
                        clock = animClock,
                        alpha = alpha,
                        silhouetteTint = ghost.color
                    )
                }

                // Grounded Contact Shadows
                listOf(snapshot.player, snapshot.opponent).forEach { f ->
                    val cx = worldToX(f.x)
                    val airRatio = (1f - (f.y / 320f)).coerceIn(0.32f, 1f)
                    val shadowW = (if (f.isBoss) 122f else 102f) * worldScale * airRatio
                    val shadowH = 14f * worldScale * airRatio
                    drawOval(
                        color = ObsidianNight.copy(alpha = 0.62f * airRatio),
                        topLeft = Offset(cx - shadowW / 2f, groundY - shadowH / 2f),
                        size = Size(shadowW, shadowH)
                    )
                }

                // Draw Articulated Fighters (attacker in front) + Pak Orang 2 mirrored shadow clone!
                val attackerFirst = snapshot.player.action in listOf(ActionType.HIT_STUN, ActionType.KNOCKDOWN, ActionType.KO)
                val renderOrder = if (attackerFirst) {
                    listOf(snapshot.player to pPose, snapshot.opponent to oPose)
                } else {
                    listOf(snapshot.opponent to oPose, snapshot.player to pPose)
                }

                renderOrder.forEach { (fighter, pose) ->
                    val clone = fighter.cloneState
                    if (fighter.cloneTimer > 0f && clone != null) {
                        val cTarget = computeFighterPose(
                            action = clone.action,
                            actionTimer = clone.actionTimer,
                            actionDuration = clone.actionDuration,
                            clock = animClock,
                            phaseOffset = if (fighter.isPlayer) 0.5f else 2.2f,
                            velocityX = if (clone.facingRight) fighter.vx else -fighter.vx,
                            specId = fighter.specId
                        )
                        val cState = if (fighter.isPlayer) playerClonePoseState else opponentClonePoseState
                        val cPose = if (snapshot.isPaused) cState.current else cState.update(cTarget, lastFrameDt, clone.action)
                        val fadeInOut = minOf(1f, fighter.cloneTimer * 2.0f)
                        val cx = worldToX(clone.x)
                        val cBottom = groundY - clone.y * worldScale * 0.68f
                        val airRatio = (1f - (clone.y / 320f)).coerceIn(0.32f, 1f)
                        // Subtle shadow under the clone
                        drawOval(
                            color = Color(0xFF0F172A).copy(alpha = 0.42f * airRatio * fadeInOut),
                            topLeft = Offset(cx - 46f * worldScale * airRatio, groundY - 6f * worldScale * airRatio),
                            size = Size(92f * worldScale * airRatio, 12f * worldScale * airRatio)
                        )
                        // Dark core shadow silhouette behind cyan rim so the clone pops on bright & dark arenas
                        drawArticulatedFighter(
                            spec = RosterCatalog.specFor(fighter.specId),
                            action = clone.action,
                            actionTimer = clone.actionTimer,
                            actionDuration = clone.actionDuration,
                            facingRight = clone.facingRight,
                            centerX = cx + (if (clone.facingRight) -3f else 3f),
                            bottomY = cBottom + 2f,
                            scale = rigScale,
                            clock = animClock,
                            alpha = 0.42f * fadeInOut,
                            silhouetteTint = Color(0xFF0F172A),
                            overridePose = cPose
                        )
                        drawArticulatedFighter(
                            spec = RosterCatalog.specFor(fighter.specId),
                            action = clone.action,
                            actionTimer = clone.actionTimer,
                            actionDuration = clone.actionDuration,
                            facingRight = clone.facingRight,
                            centerX = cx,
                            bottomY = cBottom,
                            scale = rigScale,
                            clock = animClock,
                            alpha = 0.62f * fadeInOut,
                            silhouetteTint = Color(0xFF60A5FA),
                            overridePose = cPose
                        )
                    }

                    drawArticulatedFighter(
                        spec = RosterCatalog.specFor(fighter.specId),
                        action = fighter.action,
                        actionTimer = fighter.actionTimer,
                        actionDuration = fighter.actionDuration,
                        facingRight = fighter.facingRight,
                        centerX = worldToX(fighter.x),
                        bottomY = groundY - fighter.y * worldScale * 0.68f,
                        scale = rigScale,
                        clock = animClock,
                        isBoss = fighter.isBoss,
                        stunFlash = fighter.stunFlash,
                        guardFlash = fighter.guardFlash,
                        phaseOffset = if (fighter.isPlayer) 0f else 1.8f,
                        overridePose = pose,
                        eyesGlow = fighter.specialBuffTimer > 0f
                    )
                }

                // Godzilla-style Atomic Fire & Lightning Breath Beam for Mas Amba's Ultimate!
                listOf(snapshot.player, snapshot.opponent).forEach { f ->
                    if (f.specId == FighterId.JAKA_GENI && f.action == ActionType.ULTIMATE && f.actionTimer >= 0.14f) {
                        val target = if (f.isPlayer) snapshot.opponent else snapshot.player
                        val dir = if (f.facingRight) 1f else -1f
                        val startX = worldToX(f.x) + dir * 24f * rigScale
                        val startY = groundY - (f.y + 132f) * worldScale * 0.68f
                        val endX = worldToX(target.x).let { tx ->
                            if (f.facingRight) maxOf(tx + 42f * worldScale, startX + 260f * worldScale)
                            else minOf(tx - 42f * worldScale, startX - 260f * worldScale)
                        }
                        val beamProg = ((f.actionTimer - 0.14f) / 0.12f).coerceIn(0f, 1f)
                        val beamFade = if (f.actionTimer > 0.96f) (1f - (f.actionTimer - 0.96f) / 0.22f).coerceIn(0f, 1f) else 1f
                        val curEndX = startX + (endX - startX) * beamProg
                        val pulse = 1f + 0.18f * sin(animClock * 42f)
                        val beamH = 44f * worldScale * pulse * beamFade

                        // 1. Massive cyan-orange outer atomic glow wash
                        drawLine(
                            color = Color(0xFF0EA5E9).copy(alpha = 0.42f * beamFade),
                            start = Offset(startX, startY),
                            end = Offset(curEndX, startY),
                            strokeWidth = beamH * 2.5f,
                            cap = StrokeCap.Round
                        )
                        // 2. Fiery orange plasma outer edge ribbon
                        drawLine(
                            color = Color(0xFFFF6A1A).copy(alpha = 0.72f * beamFade),
                            start = Offset(startX, startY),
                            end = Offset(curEndX, startY),
                            strokeWidth = beamH * 1.45f,
                            cap = StrokeCap.Round
                        )
                        // 3. Intense electric cyan mid body
                        drawLine(
                            color = Color(0xFF38BDF8).copy(alpha = 0.94f * beamFade),
                            start = Offset(startX, startY),
                            end = Offset(curEndX, startY),
                            strokeWidth = beamH * 0.95f,
                            cap = StrokeCap.Round
                        )
                        // 4. Blinding pure white-yellow hot inner core
                        drawLine(
                            color = Color(0xFFFEFCE8).copy(alpha = beamFade),
                            start = Offset(startX, startY),
                            end = Offset(curEndX, startY),
                            strokeWidth = beamH * 0.44f,
                            cap = StrokeCap.Round
                        )
                        // 5. Crackling jagged electric lightning arcs weaving along the beam!
                        val segs = 10
                        val boltPath = Path().apply {
                            moveTo(startX, startY)
                            for (i in 1..segs) {
                                val t = i.toFloat() / segs
                                val bx = startX + (curEndX - startX) * t
                                val jitter = if (i == segs) 0f else sin(animClock * 55f + i * 2.7f) * beamH * 0.92f
                                lineTo(bx, startY + jitter)
                            }
                        }
                        drawPath(boltPath, color = Color(0xFFFEF08A).copy(alpha = 0.92f * beamFade), style = Stroke(width = 4.2f, join = StrokeJoin.Round))
                        val boltPath2 = Path().apply {
                            moveTo(startX, startY)
                            for (i in 1..segs) {
                                val t = i.toFloat() / segs
                                val bx = startX + (curEndX - startX) * t
                                val jitter = if (i == segs) 0f else -sin(animClock * 48f + i * 3.1f) * beamH * 0.78f
                                lineTo(bx, startY + jitter)
                            }
                        }
                        drawPath(boltPath2, color = Color(0xFFE0F2FE).copy(alpha = 0.95f * beamFade), style = Stroke(width = 2.6f, join = StrokeJoin.Round))

                        // 6. Mouth muzzle flare & explosive plasma burst on the target!
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color.White, Color(0xFF38BDF8), Color(0xFFFF6A1A).copy(alpha = 0f)),
                                center = Offset(startX, startY),
                                radius = beamH * 1.6f
                            ),
                            radius = beamH * 1.6f,
                            center = Offset(startX, startY)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color.White, Color(0xFFFEF08A), Color(0xFFFF6A1A), Color.Transparent),
                                center = Offset(curEndX, startY),
                                radius = beamH * 2.2f
                            ),
                            radius = beamH * 2.2f,
                            center = Offset(curEndX, startY)
                        )
                    }
                }

                // Draw Elemental Projectiles for all 4 fighters
                snapshot.projectiles.forEach { proj ->
                    val px = worldToX(proj.x)
                    val py = groundY - proj.y * worldScale * 0.68f
                    val pr = proj.radius * worldScale * 0.78f
                    val dir = if (proj.vx > 0f) 1f else -1f

                    when (proj.specId) {
                        FighterId.JAKA_GENI -> {
                            // Spinning Meme Brochure Sticker Flyer ("Lempar Brosur Meme")
                            val spin = proj.age * (if (proj.vx > 0f) 780f else -780f)
                            val wFlyer = pr * 2.25f
                            val hFlyer = pr * 1.55f
                            // Subtle glowing speed trail behind brochure
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFEF08A).copy(alpha = 0.65f), Color(0xFFFF6A1A).copy(alpha = 0f)),
                                    center = Offset(px, py),
                                    radius = pr * 1.85f
                                ),
                                radius = pr * 1.85f,
                                center = Offset(px, py)
                            )
                            withTransform({
                                translate(left = px, top = py)
                                rotate(degrees = spin, pivot = Offset.Zero)
                            }) {
                                // White printed brochure sheet with bold arcade ink border
                                drawRoundRect(
                                    color = Color(0xFFFFFBEB),
                                    topLeft = Offset(-wFlyer / 2f, -hFlyer / 2f),
                                    size = Size(wFlyer, hFlyer),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                                // Bright red-yellow promotional header band
                                drawRect(
                                    color = Color(0xFFEF4444),
                                    topLeft = Offset(-wFlyer / 2f, -hFlyer / 2f),
                                    size = Size(wFlyer, hFlyer * 0.30f)
                                )
                                // Funny yellow meme sticker face circle in center
                                val faceR = hFlyer * 0.24f
                                drawCircle(color = Color(0xFFFACC15), radius = faceR, center = Offset(-wFlyer * 0.16f, hFlyer * 0.10f))
                                drawCircle(color = Color(0xFF111827), radius = faceR, center = Offset(-wFlyer * 0.16f, hFlyer * 0.10f), style = Stroke(width = 2.2f))
                                // Eyes & grin on meme sticker
                                drawCircle(color = Color(0xFF111827), radius = 2.2f, center = Offset(-wFlyer * 0.22f, hFlyer * 0.05f))
                                drawCircle(color = Color(0xFF111827), radius = 2.2f, center = Offset(-wFlyer * 0.10f, hFlyer * 0.05f))
                                drawArc(
                                    color = Color(0xFF111827),
                                    startAngle = 15f,
                                    sweepAngle = 150f,
                                    useCenter = false,
                                    topLeft = Offset(-wFlyer * 0.24f, hFlyer * 0.06f),
                                    size = Size(faceR * 1.1f, faceR * 0.8f),
                                    style = Stroke(width = 2.0f, cap = StrokeCap.Round)
                                )
                                // Printed brochure text bars on right
                                drawLine(Color(0xFF1F2937), Offset(wFlyer * 0.08f, hFlyer * 0.0f), Offset(wFlyer * 0.40f, hFlyer * 0.0f), strokeWidth = 3.2f, cap = StrokeCap.Round)
                                drawLine(Color(0xFF374151), Offset(wFlyer * 0.08f, hFlyer * 0.15f), Offset(wFlyer * 0.36f, hFlyer * 0.15f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                                drawLine(Color(0xFF6B7280), Offset(wFlyer * 0.08f, hFlyer * 0.28f), Offset(wFlyer * 0.30f, hFlyer * 0.28f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                                // Outer bold comic ink border
                                drawRoundRect(
                                    color = Color(0xFF0E0B12),
                                    topLeft = Offset(-wFlyer / 2f, -hFlyer / 2f),
                                    size = Size(wFlyer, hFlyer),
                                    cornerRadius = CornerRadius(6f, 6f),
                                    style = Stroke(width = 3.2f)
                                )
                                // Tiny "MEME" label inside red header
                                val mPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    textSize = hFlyer * 0.25f
                                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                                    color = android.graphics.Color.YELLOW
                                }
                                drawContext.canvas.nativeCanvas.drawText("MEME", 0f, -hFlyer * 0.26f, mPaint)
                            }
                        }
                        FighterId.RAKA_BAYU -> {
                            withTransform({
                                translate(left = px, top = py)
                                scale(scaleX = dir, scaleY = 1f, pivot = Offset.Zero)
                            }) {
                                drawArc(
                                    color = (if (proj.isBoss) MerahDarahBright else GiokSegara).copy(alpha = 0.65f),
                                    startAngle = -75f,
                                    sweepAngle = 150f,
                                    useCenter = false,
                                    topLeft = Offset(-pr * 1.15f, -pr * 1.65f),
                                    size = Size(pr * 2.1f, pr * 3.3f),
                                    style = Stroke(width = pr * 0.65f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = Color(0xFFC2FFF7),
                                    startAngle = -68f,
                                    sweepAngle = 136f,
                                    useCenter = false,
                                    topLeft = Offset(-pr * 0.9f, -pr * 1.45f),
                                    size = Size(pr * 1.8f, pr * 2.9f),
                                    style = Stroke(width = pr * 0.3f, cap = StrokeCap.Round)
                                )
                            }
                        }
                        FighterId.SARI_WULAN -> {
                            // Electric Lightning Spear (Panah Kilat)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFFFEF08A), Color(0xFFA855F7).copy(alpha = 0.5f), Color.Transparent),
                                    center = Offset(px, py),
                                    radius = pr * 1.7f
                                ),
                                radius = pr * 1.7f,
                                center = Offset(px, py)
                            )
                            drawLine(
                                color = Color(0xFFFEF08A),
                                start = Offset(px - dir * pr * 1.8f, py),
                                end = Offset(px + dir * pr * 1.5f, py),
                                strokeWidth = pr * 0.32f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFFD8B4FE),
                                start = Offset(px - dir * pr * 1.2f, py - pr * 0.5f),
                                end = Offset(px + dir * pr * 0.8f, py + pr * 0.4f),
                                strokeWidth = pr * 0.2f,
                                cap = StrokeCap.Round
                            )
                        }
                        FighterId.BIMA_KALA -> {
                            // Shattering Boulder Wave (Hantam Batu)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFFFBBF24).copy(alpha = 0.65f), Color(0xFF78350F).copy(alpha = 0.3f), Color.Transparent),
                                    center = Offset(px, py),
                                    radius = pr * 1.8f
                                ),
                                radius = pr * 1.8f,
                                center = Offset(px, py)
                            )
                            drawCircle(color = Color(0xFF57534E), radius = pr * 0.88f, center = Offset(px, py))
                            drawCircle(color = Color(0xFFF59E0B), radius = pr * 0.88f, center = Offset(px, py), style = Stroke(width = 4f))
                        }
                        FighterId.PAK_ORANG_2 -> {
                            // Spinning Folded White Paper Nasi Bungkus ("Lempar Nasi Bungkus" & "Hujan Nasi Bungkus")
                            val spin = proj.age * (if (proj.isRainDrop) 540f else if (proj.vx > 0f) 720f else -720f)
                            if (proj.isRainDrop) {
                                // Sky rain streak trailing behind falling nasi bungkus packet!
                                drawLine(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xFF93C5FD).copy(alpha = 0.68f), Color(0xFFF8FAFC).copy(alpha = 0.85f)),
                                        startY = py - pr * 4.2f,
                                        endY = py
                                    ),
                                    start = Offset(px - proj.vx * 0.04f, py - pr * 4.2f),
                                    end = Offset(px, py),
                                    strokeWidth = pr * 0.34f,
                                    cap = StrokeCap.Round
                                )
                            }
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFFFEF9C3).copy(alpha = 0.62f), Color(0xFF60A5FA).copy(alpha = 0f)),
                                    center = Offset(px, py),
                                    radius = pr * 1.75f
                                ),
                                radius = pr * 1.75f,
                                center = Offset(px, py)
                            )
                            withTransform({
                                translate(left = px, top = py)
                                rotate(degrees = spin, pivot = Offset.Zero)
                            }) {
                                val cone = Path().apply {
                                    moveTo(0f, -pr * 1.05f)
                                    lineTo(pr * 0.96f, pr * 0.65f)
                                    quadraticTo(0f, pr * 1.02f, -pr * 0.96f, pr * 0.65f)
                                    close()
                                }
                                drawPath(cone, color = Color(0xFFF8FAFC))
                                // Shaded paper fold
                                val fold = Path().apply {
                                    moveTo(0f, -pr * 1.05f)
                                    lineTo(pr * 0.96f, pr * 0.65f)
                                    lineTo(pr * 0.14f, pr * 0.82f)
                                    close()
                                }
                                drawPath(fold, color = Color(0xFFE2E8F0))
                                // Classic red rubber band around packet
                                drawLine(
                                    color = Color(0xFFEF4444),
                                    start = Offset(-pr * 0.56f, pr * 0.08f),
                                    end = Offset(pr * 0.56f, pr * 0.08f),
                                    strokeWidth = 3.2f,
                                    cap = StrokeCap.Round
                                )
                                drawPath(cone, color = Color(0xFF0E0B12), style = Stroke(width = 3.0f, join = StrokeJoin.Round))
                            }
                        }
                    }
                }

                // Draw Slash Arcs
                snapshot.slashes.forEach { sl ->
                    val ratio = (sl.life / sl.maxLife).coerceIn(0f, 1f)
                    val sx = worldToX(sl.x)
                    val sy = groundY - sl.y * worldScale * 0.68f
                    val sr = sl.radius * worldScale * 0.65f
                    withTransform({
                        translate(left = sx, top = sy)
                        scale(scaleX = if (sl.facingRight) 1f else -1f, scaleY = 1f, pivot = Offset.Zero)
                    }) {
                        drawArc(
                            color = sl.color.copy(alpha = ratio * 0.72f),
                            startAngle = sl.startAngle,
                            sweepAngle = sl.sweepAngle,
                            useCenter = false,
                            topLeft = Offset(-sr, -sr),
                            size = Size(sr * 2f, sr * 2f),
                            style = Stroke(width = sl.strokeWidth * worldScale * 0.6f * ratio, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = sl.brightColor.copy(alpha = ratio * 0.95f),
                            startAngle = sl.startAngle + 8f,
                            sweepAngle = sl.sweepAngle - 16f,
                            useCenter = false,
                            topLeft = Offset(-sr * 0.92f, -sr * 0.92f),
                            size = Size(sr * 1.84f, sr * 1.84f),
                            style = Stroke(width = sl.strokeWidth * worldScale * 0.28f * ratio, cap = StrokeCap.Round)
                        )
                    }
                }

                // Draw Particles
                snapshot.particles.forEach { p ->
                    val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                    val px = worldToX(p.x)
                    val py = groundY - p.y * worldScale * 0.68f
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.size * worldScale * 0.48f * alpha.coerceAtLeast(0.35f),
                        center = Offset(px, py)
                    )
                }

                // Draw Floating Hit Callouts
                snapshot.callouts.forEach { c ->
                    val alpha = (c.life / c.maxLife).coerceIn(0f, 1f)
                    val cx = worldToX(c.x)
                    val cy = groundY - c.y * worldScale * 0.68f
                    val paint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 18f * density * c.scale
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        color = android.graphics.Color.argb(
                            (alpha * 255).toInt(),
                            (c.color.red * 255).toInt(),
                            (c.color.green * 255).toInt(),
                            (c.color.blue * 255).toInt()
                        )
                        setShadowLayer(8f, 0f, 3f, android.graphics.Color.BLACK)
                    }
                    drawContext.canvas.nativeCanvas.drawText(c.text, cx, cy, paint)
                }
            }

            if (snapshot.flashAlpha > 0.01f) {
                drawRect(color = snapshot.flashColor.copy(alpha = snapshot.flashAlpha))
            }

            // Dramatic Screen-Edge Aura Glow during Mata Menyala & Godzilla Ultimate!
            if (snapshot.screenEdgeGlowAlpha > 0.01f) {
                val eg = snapshot.screenEdgeGlowColor
                val ga = snapshot.screenEdgeGlowAlpha * (0.82f + 0.18f * sin(animClock * 18f))
                val edgeThick = minOf(size.width, size.height) * 0.12f
                // Top & Bottom glowing bars
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(eg.copy(alpha = ga * 0.72f), Color.Transparent),
                        startY = 0f,
                        endY = edgeThick
                    )
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, eg.copy(alpha = ga * 0.72f)),
                        startY = size.height - edgeThick,
                        endY = size.height
                    )
                )
                // Left & Right glowing bars
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(eg.copy(alpha = ga * 0.78f), Color.Transparent),
                        startX = 0f,
                        endX = edgeThick
                    )
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, eg.copy(alpha = ga * 0.78f)),
                        startX = size.width - edgeThick,
                        endX = size.width
                    )
                )
                // Crisp glowing inner border frame
                drawRect(
                    color = eg.copy(alpha = ga * 0.9f),
                    style = Stroke(width = 6f)
                )
            }
        }

        // 3. Top Arcade HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FighterHudBar(
                    name = snapshot.player.name,
                    hp = snapshot.player.hp,
                    delayedHp = snapshot.player.delayedHp,
                    maxHp = snapshot.player.maxHp,
                    energy = snapshot.player.energy,
                    roundsWon = snapshot.player.roundsWon,
                    accent = playerSpec.brightColor,
                    isLeft = true,
                    isBoss = false,
                    modifier = Modifier.weight(1f)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        color = TempleStone.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, EmasKeris),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${ceil(snapshot.roundTimer).toInt().coerceAtLeast(0)}",
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = if (snapshot.roundTimer <= 15f) MerahDarahBright else EmasKerisBright
                            )
                            Text(
                                text = "R${snapshot.roundNumber}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                color = GadingMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier.testTag("btn_pause_game")
                    ) {
                        Surface(
                            color = ObsidianNight.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, TempleBorder),
                            shape = CircleShape,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Pause,
                                    contentDescription = stringResource(R.string.btn_pause),
                                    tint = GadingText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                FighterHudBar(
                    name = snapshot.opponent.name,
                    hp = snapshot.opponent.hp,
                    delayedHp = snapshot.opponent.delayedHp,
                    maxHp = snapshot.opponent.maxHp,
                    energy = snapshot.opponent.energy,
                    roundsWon = snapshot.opponent.roundsWon,
                    accent = if (snapshot.opponent.isBoss) MerahDarahBright else oppSpec.brightColor,
                    isLeft = false,
                    isBoss = snapshot.opponent.isBoss,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedContent(
                        targetState = snapshot.player.activeSkillBanner,
                        transitionSpec = {
                            (slideInHorizontally(
                                animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium)
                            ) { -it / 2 } +
                                scaleIn(
                                    initialScale = 1.65f,
                                    animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow)
                                ) +
                                fadeIn(tween(120))) togetherWith
                                (slideOutHorizontally(tween(150)) { -it / 3 } + scaleOut(targetScale = 0.85f) + fadeOut(tween(120)))
                        },
                        label = "player_skill_banner"
                    ) { banner ->
                        if (banner.isNotEmpty()) {
                            DramaticSkillBanner(
                                text = banner,
                                isUltimate = snapshot.player.action == ActionType.ULTIMATE,
                                isBuffOrClone = snapshot.player.cloneTimer > 0f || snapshot.player.specialBuffTimer > 0f || snapshot.player.action == ActionType.SPECIAL_2,
                                isLeft = true,
                                accentColor = if (snapshot.player.specId == FighterId.PAK_ORANG_2 && (snapshot.player.cloneTimer > 0f || snapshot.player.action == ActionType.ULTIMATE)) {
                                    Color(0xFF38BDF8)
                                } else {
                                    playerSpec.brightColor
                                }
                            )
                        } else if (snapshot.player.comboCount < 2) {
                            Text(
                                text = snapshot.stageTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = GadingText.copy(alpha = 0.9f)
                            )
                        }
                    }
                    if (snapshot.player.comboCount >= 2) {
                        DramaticComboBadge(count = snapshot.player.comboCount, accent = playerSpec.primaryColor)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (snapshot.opponent.comboCount >= 2) {
                        DramaticComboBadge(count = snapshot.opponent.comboCount, accent = MerahDarah)
                    }
                    AnimatedContent(
                        targetState = snapshot.opponent.activeSkillBanner,
                        transitionSpec = {
                            (slideInHorizontally(
                                animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium)
                            ) { it / 2 } +
                                scaleIn(
                                    initialScale = 1.65f,
                                    animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow)
                                ) +
                                fadeIn(tween(120))) togetherWith
                                (slideOutHorizontally(tween(150)) { it / 3 } + scaleOut(targetScale = 0.85f) + fadeOut(tween(120)))
                        },
                        label = "opponent_skill_banner"
                    ) { banner ->
                        if (banner.isNotEmpty()) {
                            DramaticSkillBanner(
                                text = banner,
                                isUltimate = snapshot.opponent.action == ActionType.ULTIMATE,
                                isBuffOrClone = snapshot.opponent.cloneTimer > 0f || snapshot.opponent.specialBuffTimer > 0f || snapshot.opponent.action == ActionType.SPECIAL_2,
                                isLeft = false,
                                accentColor = if (snapshot.opponent.specId == FighterId.PAK_ORANG_2 && (snapshot.opponent.cloneTimer > 0f || snapshot.opponent.action == ActionType.ULTIMATE)) {
                                    Color(0xFF38BDF8)
                                } else {
                                    oppSpec.brightColor
                                }
                            )
                        }
                    }
                }
            }
        }

        // 4. Dramatic Edited Ultimate Cut-in Banner
        AnimatedVisibility(
            visible = snapshot.ultimateBannerText.isNotEmpty(),
            enter = fadeIn(tween(110)) + scaleIn(
                initialScale = 1.9f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f),
            modifier = Modifier.align(Alignment.Center).padding(bottom = 112.dp)
        ) {
            DramaticUltimateCutin(text = snapshot.ultimateBannerText)
        }

        // 5. Round / KO Center Banner
        AnimatedVisibility(
            visible = snapshot.bannerText.isNotEmpty() && snapshot.phase != RoundPhase.MATCH_OVER,
            enter = fadeIn() + scaleIn(initialScale = 1.3f),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = snapshot.bannerText,
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 46.sp,
                    letterSpacing = 4.sp,
                    color = if (snapshot.bannerText.contains("K.O")) EmasKerisBright else GadingText,
                    textAlign = TextAlign.Center
                )
                if (snapshot.bannerSubtext.isNotEmpty()) {
                    Text(
                        text = snapshot.bannerSubtext,
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp),
                        color = EmasKeris,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 6. Touch Controls Overlay
        if (!snapshot.isPaused && snapshot.phase != RoundPhase.MATCH_OVER) {
            ControlsOverlay(
                playerSpec = playerSpec,
                playerEnergy = snapshot.player.energy,
                largeButtons = settings.largeButtons,
                onJoystickChange = onJoystickChange,
                onBlockChange = onBlockChange,
                onPunch = onPunch,
                onKick = onKick,
                onSpecial1 = onSpecial1,
                onSpecial2 = onSpecial2,
                onUltimate = onUltimate,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // 7. Pause & Result Overlays
        if (snapshot.isPaused) {
            PauseOverlay(
                onResume = onTogglePause,
                onRematch = onRematch,
                onExitMenu = onExitMenu
            )
        }

        val pending = snapshot.pendingResult
        if (snapshot.phase == RoundPhase.MATCH_OVER && pending != null) {
            MatchResultOverlay(
                result = pending,
                onNextStage = onNextStage,
                onRematch = onRematch,
                onExitMenu = onExitMenu
            )
        }
    }
}

@Composable
private fun FighterHudBar(
    name: String,
    hp: Float,
    delayedHp: Float,
    maxHp: Float,
    energy: Float,
    roundsWon: Int,
    accent: Color,
    isLeft: Boolean,
    isBoss: Boolean,
    modifier: Modifier = Modifier
) {
    val hpFrac = (hp / maxHp).coerceIn(0f, 1f)
    val delayFrac = (delayedHp / maxHp).coerceIn(0f, 1f)
    val energyFrac = (energy / 100f).coerceIn(0f, 1f)
    val hpColor = when {
        hpFrac > 0.5f -> HpGreen
        hpFrac > 0.25f -> HpYellow
        else -> HpRed
    }

    Column(
        modifier = modifier,
        horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLeft) {
                Text(
                    text = name.uppercase(),
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = GadingText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                RoundOrbs(roundsWon = roundsWon, activeColor = EmasKerisBright)
            } else {
                RoundOrbs(roundsWon = roundsWon, activeColor = if (isBoss) MerahDarahBright else EmasKerisBright)
                Text(
                    text = name.uppercase(),
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (isBoss) EmasKerisBright else GadingText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(ObsidianNight.copy(alpha = 0.9f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(delayFrac)
                    .height(22.dp)
                    .align(if (isLeft) Alignment.CenterStart else Alignment.CenterEnd)
                    .background(Color(0xFFFFD1C1))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(hpFrac)
                    .height(22.dp)
                    .align(if (isLeft) Alignment.CenterStart else Alignment.CenterEnd)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                hpColor.copy(alpha = 1f),
                                hpColor.copy(alpha = 0.9f),
                                Color(0xFF0E0B12).copy(alpha = 0.35f)
                            )
                        )
                    )
            )
            // Subtle glossy top bar highlight so thicker HP bar feels polished & heavy
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .align(Alignment.TopCenter)
                    .background(Color.White.copy(alpha = 0.16f))
            )
            // Crisp dark border frame
            Surface(
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, EmasKeris.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(5.dp),
                modifier = Modifier.fillMaxSize()
            ) {}
            // Numeric HP readout inside bar so players clearly see the beefed-up health pool
            Text(
                text = "${ceil(hp).toInt().coerceAtLeast(0)}/${maxHp.toInt()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                ),
                color = Color.White,
                modifier = Modifier
                    .align(if (isLeft) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = 8.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(0.76f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianNight.copy(alpha = 0.85f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(energyFrac)
                        .height(7.dp)
                        .align(if (isLeft) Alignment.CenterStart else Alignment.CenterEnd)
                        .background(if (energy >= 100f) EmasKerisBright else accent)
                )
            }
            if (isLeft) {
                Text(
                    text = if (energy >= 100f) "PENUH" else "${energy.toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = if (energy >= 100f) EmasKerisBright else GadingMuted
                )
            }
        }
    }
}

@Composable
private fun DramaticSkillBanner(
    text: String,
    isUltimate: Boolean,
    isBuffOrClone: Boolean,
    isLeft: Boolean,
    accentColor: Color
) {
    val infinite = rememberInfiniteTransition(label = "skill_edit_fx")
    val sheen by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isUltimate) 680 else 950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen"
    )
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isUltimate) 1.07f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val microJitter by infinite.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 80, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jitter"
    )

    val skewShape = remember(isLeft) {
        GenericShape { size, _ ->
            val cut = size.height * 0.34f
            if (isLeft) {
                moveTo(cut, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width - cut, size.height)
                lineTo(0f, size.height)
            } else {
                moveTo(0f, 0f)
                lineTo(size.width - cut, 0f)
                lineTo(size.width, size.height)
                lineTo(cut, size.height)
            }
            close()
        }
    }

    val primaryBg = when {
        isUltimate -> listOf(Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF9A3412))
        isBuffOrClone -> listOf(Color(0xFF1E1B4B), accentColor.copy(alpha = 0.92f), Color(0xFF0F172A))
        else -> listOf(Color(0xFF450A0A), BaraMerapi.copy(alpha = 0.94f), Color(0xFF1C1917))
    }
    val borderGlow = if (isUltimate) EmasKerisBright else accentColor
    val kicker = when {
        isUltimate -> "✦ JURUS PAMUNGKAS ✦"
        isBuffOrClone -> "⚡ MODE AKTIF"
        else -> "▸ JURUS"
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
                translationX = if (isUltimate) microJitter * 1.4f else microJitter * 0.45f
                rotationZ = if (isLeft) -2.2f else 2.2f
            }
    ) {
        // Hard dramatic drop-shadow slash offset behind plate
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = if (isLeft) 3.dp else (-3).dp, y = 3.dp)
                .background(
                    color = borderGlow.copy(alpha = 0.55f),
                    shape = skewShape
                )
        )

        Box(
            modifier = Modifier
                .clip(skewShape)
                .background(Brush.horizontalGradient(primaryBg))
        ) {
            // Sweeping glossy edit light-streak + glowing outline drawn over background
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val sweepX = w * sheen
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.52f), Color.Transparent),
                        startX = sweepX - w * 0.18f,
                        endX = sweepX + w * 0.18f
                    ),
                    start = Offset(sweepX - 10f, h + 6f),
                    end = Offset(sweepX + 26f, -6f),
                    strokeWidth = w * 0.22f
                )
                // Speed lines accent at outer edge
                drawLine(
                    color = borderGlow.copy(alpha = 0.72f),
                    start = Offset(0f, h * 0.22f),
                    end = Offset(w * 0.28f, h * 0.22f),
                    strokeWidth = 2.4f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(w * 0.72f, h * 0.80f),
                    end = Offset(w, h * 0.80f),
                    strokeWidth = 2.2f
                )
                // Bold slanted frame stroke
                val cut = h * 0.34f
                val path = Path().apply {
                    if (isLeft) {
                        moveTo(cut, 1f)
                        lineTo(w - 1f, 1f)
                        lineTo(w - cut, h - 1f)
                        lineTo(1f, h - 1f)
                    } else {
                        moveTo(1f, 1f)
                        lineTo(w - cut, 1f)
                        lineTo(w - 1f, h - 1f)
                        lineTo(cut, h - 1f)
                    }
                    close()
                }
                drawPath(path, color = borderGlow, style = Stroke(width = if (isUltimate) 5f else 3.5f))
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End
            ) {
                Text(
                    text = kicker,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    ),
                    color = EmasKerisBright
                )
                Box {
                    // Chromatic cyan-orange split shadow behind main edited title
                    Text(
                        text = text,
                        fontFamily = if (isUltimate) CinzelFontFamily else null,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (isUltimate) 13.5.sp else 12.sp,
                        letterSpacing = 0.9.sp,
                        color = if (isUltimate) Color(0xFFEF4444).copy(alpha = 0.85f) else Color(0xFF38BDF8).copy(alpha = 0.85f),
                        modifier = Modifier.offset(x = 1.6.dp, y = 1.1.dp),
                        maxLines = 1
                    )
                    Text(
                        text = text,
                        fontFamily = if (isUltimate) CinzelFontFamily else null,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (isUltimate) 13.5.sp else 12.sp,
                        letterSpacing = 0.9.sp,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DramaticComboBadge(count: Int, accent: Color) {
    val infinite = rememberInfiniteTransition(label = "combo_pulse")
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(220), RepeatMode.Reverse),
        label = "combo_scale"
    )
    Surface(
        color = accent.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, EmasKerisBright),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationZ = -3f
        }
    ) {
        Text(
            text = "${count}× HIT!",
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun DramaticUltimateCutin(text: String) {
    val infinite = rememberInfiniteTransition(label = "ult_cutin_fx")
    val sheen by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(560, easing = LinearEasing), RepeatMode.Restart),
        label = "ult_sheen"
    )
    val jitter by infinite.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(65, easing = LinearEasing), RepeatMode.Reverse),
        label = "ult_jitter"
    )
    val cutShape = remember {
        GenericShape { size, _ ->
            val cut = size.height * 0.28f
            moveTo(cut, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - cut, size.height)
            lineTo(0f, size.height)
            close()
        }
    }
    Box(
        modifier = Modifier.graphicsLayer {
            translationX = jitter
            translationY = jitter * 0.45f
            rotationZ = -2.5f
        }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 5.dp, y = 5.dp)
                .background(Color(0xFF0284C7).copy(alpha = 0.72f), shape = cutShape)
        )
        Box(
            modifier = Modifier
                .clip(cutShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF090D16), Color(0xFF0369A1), Color(0xFF7C2D12), Color(0xFF090D16))
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val sx = w * sheen
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.58f), Color.Transparent),
                        startX = sx - w * 0.16f,
                        endX = sx + w * 0.16f
                    ),
                    start = Offset(sx - 16f, h + 10f),
                    end = Offset(sx + 32f, -10f),
                    strokeWidth = w * 0.24f
                )
                val cut = h * 0.28f
                val border = Path().apply {
                    moveTo(cut, 2f)
                    lineTo(w - 2f, 2f)
                    lineTo(w - cut, h - 2f)
                    lineTo(2f, h - 2f)
                    close()
                }
                drawPath(border, color = EmasKerisBright, style = Stroke(width = 6f))
            }
            Box(modifier = Modifier.padding(horizontal = 32.dp, vertical = 10.dp)) {
                Text(
                    text = "✦ $text ✦",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 23.sp,
                    letterSpacing = 2.8.sp,
                    color = Color(0xFF38BDF8).copy(alpha = 0.85f),
                    modifier = Modifier.offset(x = 2.dp, y = 2.dp)
                )
                Text(
                    text = "✦ $text ✦",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 23.sp,
                    letterSpacing = 2.8.sp,
                    color = EmasKerisBright
                )
            }
        }
    }
}

@Composable
private fun RoundOrbs(roundsWon: Int, activeColor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(2) { idx ->
            Surface(
                shape = CircleShape,
                color = if (idx < roundsWon) activeColor else ObsidianNight.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, activeColor.copy(alpha = 0.85f)),
                modifier = Modifier.size(10.dp)
            ) {}
        }
    }
}

@Composable
private fun PauseOverlay(
    onResume: () -> Unit,
    onRematch: () -> Unit,
    onExitMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.76f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = TempleStone,
            border = BorderStroke(1.5.dp, EmasKeris),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.width(300.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "JEDA",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = 3.sp,
                    color = EmasKerisBright
                )
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = BaraMerapi),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_resume")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_resume))
                }
                OutlinedButton(
                    onClick = onRematch,
                    border = BorderStroke(1.dp, TempleBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pause_rematch")
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, tint = GadingText)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_rematch), color = GadingText)
                }
                OutlinedButton(
                    onClick = onExitMenu,
                    border = BorderStroke(1.dp, TempleBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pause_menu")
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = GadingText)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_menu), color = GadingText)
                }
            }
        }
    }
}

@Composable
private fun MatchResultOverlay(
    result: MatchResult,
    onNextStage: () -> Unit,
    onRematch: () -> Unit,
    onExitMenu: () -> Unit
) {
    val hasNextArcade = result.playerWon && result.mode == GameMode.ARCADE && result.arcadeStage in 1 until RosterCatalog.arcadeLadder.size
    val headline = when {
        result.arcadeCompleted -> "JUARA NUSANTARA!"
        result.playerWon -> "KEMENANGAN!"
        else -> "TERKALAHKAN"
    }
    val accent = if (result.playerWon) EmasKerisBright else MerahDarahBright

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = TempleStone,
            border = BorderStroke(2.dp, accent),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.width(380.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = headline,
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = 2.sp,
                    color = accent,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${RosterCatalog.specFor(result.playerFighter).name} vs ${result.opponentLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GadingMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ResultStatPill("Skor", "${result.score}", EmasKerisBright)
                    ResultStatPill("Kombo Max", "${result.maxCombo}x", BaraMerapiBright)
                    ResultStatPill("Sisa Nyawa", "${result.remainingHpPct}%", GiokSegaraBright)
                    ResultStatPill("Waktu", "${result.elapsedSeconds}d", GadingText)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (hasNextArcade) {
                        Button(
                            onClick = onNextStage,
                            colors = ButtonDefaults.buttonColors(containerColor = BaraMerapi),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_next_stage")
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_next_stage))
                        }
                    } else {
                        Button(
                            onClick = onRematch,
                            colors = ButtonDefaults.buttonColors(containerColor = if (result.playerWon) GiokSegara else BaraMerapi),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_rematch")
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_rematch))
                        }
                    }

                    OutlinedButton(
                        onClick = onExitMenu,
                        border = BorderStroke(1.dp, TempleBorder),
                        modifier = Modifier.weight(0.9f).height(48.dp).testTag("btn_result_menu")
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = GadingText)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_menu), color = GadingText)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStatPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = GadingMuted)
    }
}
