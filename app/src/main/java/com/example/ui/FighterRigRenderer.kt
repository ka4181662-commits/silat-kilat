package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.game.ActionType
import com.example.game.BodyBuild
import com.example.game.FighterId
import com.example.game.FighterSpec
import com.example.game.FighterVisualProfile
import com.example.game.HeadgearType
import com.example.ui.theme.EmasKerisBright
import com.example.ui.theme.MerahDarahBright
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Full-body articulated pose with smooth cubic easing & critically-damped blending.
 */
data class FighterPose(
    val hipOffsetX: Float = 0f,
    val hipOffsetY: Float = 0f,
    val torsoDeg: Float = 5f,
    val headDeg: Float = -4f,
    val backShoulderDeg: Float = 45f,
    val backElbowDeg: Float = 86f,
    val frontShoulderDeg: Float = 70f,
    val frontElbowDeg: Float = 76f,
    val backHipDeg: Float = -24f,
    val backKneeDeg: Float = -18f,
    val frontHipDeg: Float = 26f,
    val frontKneeDeg: Float = -22f,
    val clothLagX: Float = 0f,
    val openPalm: Boolean = false,
    val activeAuraHand: Boolean = false,
    val activeAuraBothHands: Boolean = false,
    val activeAuraFoot: Boolean = false
)

/**
 * True critically-damped second-order spring smoother (SmoothDamp).
 * Produces C1-continuous, silky-smooth acceleration & deceleration across every joint
 * with ZERO overshoot, ZERO jitter, and ZERO landing bounce.
 */
class SmoothPoseState(initial: FighterPose = FighterPose()) {
    var current: FighterPose = initial
        private set
    private var vel = FighterPose(
        hipOffsetX = 0f,
        hipOffsetY = 0f,
        torsoDeg = 0f,
        headDeg = 0f,
        backShoulderDeg = 0f,
        backElbowDeg = 0f,
        frontShoulderDeg = 0f,
        frontElbowDeg = 0f,
        backHipDeg = 0f,
        backKneeDeg = 0f,
        frontHipDeg = 0f,
        frontKneeDeg = 0f,
        clothLagX = 0f
    )

    private fun smoothDamp(
        cur: Float,
        target: Float,
        curVel: Float,
        smoothTime: Float,
        dt: Float
    ): Pair<Float, Float> {
        val omega = 2f / smoothTime.coerceAtLeast(0.0001f)
        val x = omega * dt
        val expTerm = 1f / (1f + x + 0.48f * x * x + 0.235f * x * x * x)
        val change = cur - target
        val temp = (curVel + omega * change) * dt
        val newVel = (curVel - omega * temp) * expTerm
        val newPos = target + (change + temp) * expTerm
        return newPos to newVel
    }

    fun update(target: FighterPose, dtRaw: Float, action: ActionType): FighterPose {
        val dt = dtRaw.coerceIn(0.001f, 0.04f)
        val smoothTime = when (action) {
            ActionType.PUNCH_1, ActionType.PUNCH_2, ActionType.PUNCH_3,
            ActionType.KICK, ActionType.LOW_SWEEP, ActionType.AIR_KICK -> 0.052f
            ActionType.SPECIAL_1, ActionType.SPECIAL_2, ActionType.ULTIMATE -> 0.062f
            ActionType.HIT_STUN -> 0.060f
            ActionType.BLOCK -> 0.068f
            ActionType.KNOCKDOWN, ActionType.KO -> 0.135f
            ActionType.JUMP -> 0.088f
            else -> 0.095f
        }

        val c = current
        val v = vel

        val (hx, vhx) = smoothDamp(c.hipOffsetX, target.hipOffsetX, v.hipOffsetX, smoothTime, dt)
        val (hy, vhy) = smoothDamp(c.hipOffsetY, target.hipOffsetY, v.hipOffsetY, smoothTime * 1.1f, dt)
        val (td, vtd) = smoothDamp(c.torsoDeg, target.torsoDeg, v.torsoDeg, smoothTime, dt)
        val (hd, vhd) = smoothDamp(c.headDeg, target.headDeg, v.headDeg, smoothTime, dt)
        val (bs, vbs) = smoothDamp(c.backShoulderDeg, target.backShoulderDeg, v.backShoulderDeg, smoothTime, dt)
        val (be, vbe) = smoothDamp(c.backElbowDeg, target.backElbowDeg, v.backElbowDeg, smoothTime, dt)
        val (fs, vfs) = smoothDamp(c.frontShoulderDeg, target.frontShoulderDeg, v.frontShoulderDeg, smoothTime, dt)
        val (fe, vfe) = smoothDamp(c.frontElbowDeg, target.frontElbowDeg, v.frontElbowDeg, smoothTime, dt)
        val (bh, vbh) = smoothDamp(c.backHipDeg, target.backHipDeg, v.backHipDeg, smoothTime, dt)
        val (bk, vbk) = smoothDamp(c.backKneeDeg, target.backKneeDeg, v.backKneeDeg, smoothTime, dt)
        val (fh, vfh) = smoothDamp(c.frontHipDeg, target.frontHipDeg, v.frontHipDeg, smoothTime, dt)
        val (fk, vfk) = smoothDamp(c.frontKneeDeg, target.frontKneeDeg, v.frontKneeDeg, smoothTime, dt)
        val (cl, vcl) = smoothDamp(c.clothLagX, target.clothLagX, v.clothLagX, 0.14f, dt)

        vel = FighterPose(
            hipOffsetX = vhx,
            hipOffsetY = vhy,
            torsoDeg = vtd,
            headDeg = vhd,
            backShoulderDeg = vbs,
            backElbowDeg = vbe,
            frontShoulderDeg = vfs,
            frontElbowDeg = vfe,
            backHipDeg = vbh,
            backKneeDeg = vbk,
            frontHipDeg = vfh,
            frontKneeDeg = vfk,
            clothLagX = vcl
        )
        current = FighterPose(
            hipOffsetX = hx,
            hipOffsetY = hy,
            torsoDeg = td,
            headDeg = hd,
            backShoulderDeg = bs,
            backElbowDeg = be,
            frontShoulderDeg = fs,
            frontElbowDeg = fe,
            backHipDeg = bh,
            backKneeDeg = bk,
            frontHipDeg = fh,
            frontKneeDeg = fk,
            clothLagX = cl,
            openPalm = target.openPalm,
            activeAuraHand = target.activeAuraHand,
            activeAuraBothHands = target.activeAuraBothHands,
            activeAuraFoot = target.activeAuraFoot
        )
        return current
    }
}

private fun smoothStep(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

private fun smoothSnap(t: Float, peakStart: Float, peakEnd: Float): Float = when {
    t <= 0f -> 0f
    t < peakStart -> smoothStep(t / peakStart)
    t <= peakEnd -> 1f
    t < 1f -> smoothStep(1f - (t - peakEnd) / (1f - peakEnd))
    else -> 0f
}

fun computeFighterPose(
    action: ActionType,
    actionTimer: Float,
    actionDuration: Float,
    clock: Float,
    phaseOffset: Float = 0f,
    velocityX: Float = 0f,
    specId: FighterId? = null
): FighterPose {
    val t = if (actionDuration > 0.01f) (actionTimer / actionDuration).coerceIn(0f, 1f) else 0f
    val breath = sin(clock * 3.6f + phaseOffset)
    val clothLag = (-velocityX * 0.055f).coerceIn(-22f, 22f)
    val isPak2 = specId == FighterId.PAK_ORANG_2

    return when (action) {
        ActionType.IDLE -> FighterPose(
            hipOffsetY = 4f + breath * 2.2f,
            torsoDeg = 5f + breath * 1.6f,
            headDeg = -4f - breath * 1.2f,
            backShoulderDeg = 54f + breath * 4f,
            backElbowDeg = 88f - breath * 3f,
            frontShoulderDeg = 72f + breath * 4.5f,
            frontElbowDeg = 76f + breath * 3f,
            backHipDeg = -28f,
            backKneeDeg = -18f,
            frontHipDeg = 28f,
            frontKneeDeg = -26f,
            clothLagX = clothLag
        )

        ActionType.WALK_FWD -> {
            val phase = clock * 10.5f + phaseOffset
            val s = sin(phase)
            val c = cos(phase)
            val liftF = maxOf(0f, c) * 24f
            val liftB = maxOf(0f, -c) * 24f
            FighterPose(
                hipOffsetY = 5f - abs(s) * 4.2f,
                torsoDeg = 11f + c * 2f,
                headDeg = -8f,
                backShoulderDeg = 48f - s * 16f,
                backElbowDeg = 86f,
                frontShoulderDeg = 74f + s * 14f,
                frontElbowDeg = 74f,
                backHipDeg = -34f * s - 4f,
                backKneeDeg = -16f - liftB,
                frontHipDeg = 34f * s + 4f,
                frontKneeDeg = -16f - liftF,
                clothLagX = clothLag - 8f
            )
        }

        ActionType.WALK_BACK -> {
            val phase = clock * 9.5f + phaseOffset
            val s = sin(phase)
            FighterPose(
                hipOffsetY = 5f - abs(s) * 3.5f,
                torsoDeg = -4f,
                headDeg = 5f,
                backShoulderDeg = 64f + s * 9f,
                backElbowDeg = 94f,
                frontShoulderDeg = 82f - s * 9f,
                frontElbowDeg = 84f,
                backHipDeg = 25f * s - 14f,
                backKneeDeg = -24f,
                frontHipDeg = -25f * s + 16f,
                frontKneeDeg = -24f,
                clothLagX = clothLag + 6f
            )
        }

        ActionType.CROUCH -> FighterPose(
            hipOffsetY = 26f + breath * 1.4f,
            torsoDeg = 20f,
            headDeg = -16f,
            backShoulderDeg = 62f,
            backElbowDeg = 92f,
            frontShoulderDeg = 84f,
            frontElbowDeg = 78f,
            backHipDeg = -50f,
            backKneeDeg = -70f,
            frontHipDeg = 58f,
            frontKneeDeg = -80f,
            clothLagX = clothLag
        )

        ActionType.JUMP -> FighterPose(
            hipOffsetY = -6f,
            torsoDeg = 12f,
            headDeg = -9f,
            backShoulderDeg = 114f,
            backElbowDeg = 52f,
            frontShoulderDeg = 126f,
            frontElbowDeg = 46f,
            backHipDeg = -34f,
            backKneeDeg = -64f,
            frontHipDeg = 64f,
            frontKneeDeg = -86f,
            clothLagX = clothLag - 10f
        )

        ActionType.BLOCK -> FighterPose(
            hipOffsetY = 8f,
            torsoDeg = -6f,
            headDeg = 6f,
            backShoulderDeg = 92f,
            backElbowDeg = 80f,
            frontShoulderDeg = 102f,
            frontElbowDeg = 72f,
            backHipDeg = -30f,
            backKneeDeg = -22f,
            frontHipDeg = 28f,
            frontKneeDeg = -32f,
            clothLagX = clothLag,
            activeAuraBothHands = true
        )

        ActionType.PUNCH_1 -> {
            val ext = smoothSnap(t, 0.20f, 0.58f)
            if (isPak2) {
                // Pukul Bawah: quick crouching low body blow toward opponent's midsection!
                FighterPose(
                    hipOffsetX = ext * 16f,
                    hipOffsetY = 22f * ext + 4f,
                    torsoDeg = 10f + ext * 18f,
                    headDeg = -14f,
                    backShoulderDeg = 72f - ext * 18f,
                    backElbowDeg = 102f,
                    frontShoulderDeg = 52f + ext * 14f,
                    frontElbowDeg = 72f * (1f - ext * 0.92f),
                    backHipDeg = -40f,
                    backKneeDeg = -42f,
                    frontHipDeg = 46f,
                    frontKneeDeg = -52f,
                    clothLagX = clothLag - ext * 10f,
                    activeAuraHand = ext > 0.28f
                )
            } else {
                // Snappy straight boxing Jab with tucked rear guard hand protecting chin
                FighterPose(
                    hipOffsetX = ext * 12f,
                    hipOffsetY = 5f,
                    torsoDeg = 7f + ext * 14f,
                    headDeg = -10f,
                    backShoulderDeg = 68f - ext * 12f,
                    backElbowDeg = 104f,
                    frontShoulderDeg = 82f + ext * 12f,
                    frontElbowDeg = 76f * (1f - ext * 0.96f),
                    backHipDeg = -34f - ext * 6f,
                    backKneeDeg = -16f,
                    frontHipDeg = 32f + ext * 6f,
                    frontKneeDeg = -28f,
                    clothLagX = clothLag - ext * 9f,
                    activeAuraHand = ext > 0.3f
                )
            }
        }

        ActionType.PUNCH_2 -> {
            val ext = smoothSnap(t, 0.22f, 0.62f)
            if (isPak2) {
                // Pukul Atas: snapping rising uppercut sweeping up toward the chin!
                FighterPose(
                    hipOffsetX = ext * 15f,
                    hipOffsetY = 14f - ext * 20f,
                    torsoDeg = 18f - ext * 28f,
                    headDeg = -8f + ext * 8f,
                    backShoulderDeg = 64f - ext * 18f,
                    backElbowDeg = 102f,
                    frontShoulderDeg = 22f + ext * 140f,
                    frontElbowDeg = 86f - ext * 44f,
                    backHipDeg = -32f,
                    backKneeDeg = -24f + ext * 12f,
                    frontHipDeg = 42f,
                    frontKneeDeg = -40f + ext * 28f,
                    clothLagX = clothLag - ext * 11f,
                    activeAuraHand = ext > 0.24f
                )
            } else {
                // Pivoting straight boxing Cross with hip rotation & drive
                FighterPose(
                    hipOffsetX = ext * 18f,
                    hipOffsetY = 6f,
                    torsoDeg = 10f + ext * 24f,
                    headDeg = -16f,
                    backShoulderDeg = 52f + ext * 44f,
                    backElbowDeg = 96f * (1f - ext * 0.96f),
                    frontShoulderDeg = 78f - ext * 38f,
                    frontElbowDeg = 102f,
                    backHipDeg = -38f - ext * 14f,
                    backKneeDeg = -14f,
                    frontHipDeg = 36f + ext * 14f,
                    frontKneeDeg = -34f,
                    clothLagX = clothLag - ext * 13f,
                    activeAuraHand = ext > 0.28f
                )
            }
        }

        ActionType.PUNCH_3 -> {
            // Explosive rising boxing Uppercut (Pak Orang 2 launches a double-power Bawah-Atas finisher!)
            val ext = smoothSnap(t, 0.24f, 0.66f)
            if (isPak2) {
                FighterPose(
                    hipOffsetX = ext * 18f,
                    hipOffsetY = 20f - ext * 28f,
                    torsoDeg = 24f - ext * 36f,
                    headDeg = -10f + ext * 10f,
                    backShoulderDeg = 16f + ext * 150f,
                    backElbowDeg = 84f - ext * 48f,
                    frontShoulderDeg = 56f - ext * 22f,
                    frontElbowDeg = 98f,
                    backHipDeg = -36f,
                    backKneeDeg = -28f + ext * 18f,
                    frontHipDeg = 46f,
                    frontKneeDeg = -48f + ext * 36f,
                    clothLagX = clothLag - ext * 14f,
                    activeAuraBothHands = ext > 0.20f
                )
            } else {
                FighterPose(
                    hipOffsetX = ext * 14f,
                    hipOffsetY = 14f - ext * 22f,
                    torsoDeg = 20f - ext * 30f,
                    headDeg = -10f + ext * 6f,
                    backShoulderDeg = 64f - ext * 24f,
                    backElbowDeg = 100f,
                    frontShoulderDeg = 18f + ext * 148f,
                    frontElbowDeg = 88f - ext * 50f,
                    backHipDeg = -32f,
                    backKneeDeg = -24f + ext * 16f,
                    frontHipDeg = 44f,
                    frontKneeDeg = -46f + ext * 32f,
                    clothLagX = clothLag - ext * 10f,
                    activeAuraHand = ext > 0.22f
                )
            }
        }

        ActionType.KICK -> {
            val ext = smoothSnap(t, 0.26f, 0.65f)
            FighterPose(
                hipOffsetX = ext * 9f,
                hipOffsetY = 4f,
                torsoDeg = -6f - ext * 24f,
                headDeg = 16f,
                backShoulderDeg = 18f - ext * 34f,
                backElbowDeg = 68f,
                frontShoulderDeg = 76f + ext * 24f,
                frontElbowDeg = 72f,
                backHipDeg = -16f,
                backKneeDeg = -10f,
                frontHipDeg = 48f + ext * 62f,
                frontKneeDeg = -88f * (1f - ext * 0.94f),
                clothLagX = clothLag - ext * 6f,
                activeAuraFoot = ext > 0.32f
            )
        }

        ActionType.LOW_SWEEP -> {
            val ext = smoothSnap(t, 0.24f, 0.66f)
            FighterPose(
                hipOffsetX = ext * 12f,
                hipOffsetY = 34f,
                torsoDeg = -18f - ext * 16f,
                headDeg = 22f,
                backShoulderDeg = -32f,
                backElbowDeg = 36f,
                frontShoulderDeg = 42f,
                frontElbowDeg = 62f,
                backHipDeg = -44f,
                backKneeDeg = -92f,
                frontHipDeg = 38f + ext * 56f,
                frontKneeDeg = -30f * (1f - ext * 0.95f),
                clothLagX = clothLag - ext * 8f,
                activeAuraFoot = ext > 0.25f
            )
        }

        ActionType.AIR_KICK -> {
            val ext = smoothSnap(t, 0.2f, 0.72f)
            FighterPose(
                hipOffsetX = ext * 10f,
                hipOffsetY = -10f,
                torsoDeg = -16f - ext * 18f,
                headDeg = 20f,
                backShoulderDeg = -28f,
                backElbowDeg = 40f,
                frontShoulderDeg = 62f,
                frontElbowDeg = 68f,
                backHipDeg = -40f,
                backKneeDeg = -94f,
                frontHipDeg = 52f + ext * 44f,
                frontKneeDeg = -60f * (1f - ext * 0.95f),
                clothLagX = clothLag - 14f,
                activeAuraFoot = ext > 0.2f
            )
        }

        ActionType.SPECIAL_1 -> {
            val ext = if (t < 0.35f) -smoothStep(t / 0.35f) * 0.55f else smoothSnap((t - 0.35f) / 0.65f, 0.22f, 0.72f)
            FighterPose(
                hipOffsetX = ext * 14f,
                hipOffsetY = 10f,
                torsoDeg = 9f + ext * 17f,
                headDeg = -11f,
                backShoulderDeg = 46f + ext * 46f,
                backElbowDeg = if (ext > 0f) 60f * (1f - ext * 0.9f) else 108f,
                frontShoulderDeg = 58f + ext * 38f,
                frontElbowDeg = if (ext > 0f) 60f * (1f - ext * 0.9f) else 108f,
                backHipDeg = -36f,
                backKneeDeg = -24f,
                frontHipDeg = 40f,
                frontKneeDeg = -34f,
                clothLagX = clothLag - ext * 12f,
                openPalm = true,
                activeAuraBothHands = true
            )
        }

        ActionType.SPECIAL_2 -> {
            val ext = smoothSnap(t, 0.16f, 0.74f)
            if (isPak2) {
                // Iconic shadow-clone hand-seal stance splitting into two fighters!
                FighterPose(
                    hipOffsetX = -ext * 10f,
                    hipOffsetY = 12f,
                    torsoDeg = 4f,
                    headDeg = -5f,
                    backShoulderDeg = 88f,
                    backElbowDeg = 92f,
                    frontShoulderDeg = 104f,
                    frontElbowDeg = 82f,
                    backHipDeg = -38f,
                    backKneeDeg = -30f,
                    frontHipDeg = 38f,
                    frontKneeDeg = -34f,
                    clothLagX = clothLag + 12f,
                    openPalm = true,
                    activeAuraBothHands = true
                )
            } else {
                FighterPose(
                    hipOffsetX = ext * 20f,
                    hipOffsetY = 5f,
                    torsoDeg = 26f,
                    headDeg = -18f,
                    backShoulderDeg = -38f,
                    backElbowDeg = 42f,
                    frontShoulderDeg = 98f,
                    frontElbowDeg = 12f,
                    backHipDeg = -56f,
                    backKneeDeg = -26f,
                    frontHipDeg = 74f,
                    frontKneeDeg = -68f,
                    clothLagX = clothLag - 18f,
                    activeAuraHand = true,
                    activeAuraFoot = true
                )
            }
        }

        ActionType.ULTIMATE -> {
            if (isPak2) {
                // Dramatic sky-command pose summoning the rain of Nasi Bungkus!
                val pulse = sin(t * 22f)
                FighterPose(
                    hipOffsetX = 0f,
                    hipOffsetY = 6f - abs(pulse) * 4f,
                    torsoDeg = -10f,
                    headDeg = -12f,
                    backShoulderDeg = 148f + pulse * 6f,
                    backElbowDeg = 18f,
                    frontShoulderDeg = 152f - pulse * 6f,
                    frontElbowDeg = 16f,
                    backHipDeg = -30f,
                    backKneeDeg = -20f,
                    frontHipDeg = 32f,
                    frontKneeDeg = -24f,
                    clothLagX = clothLag + 6f,
                    openPalm = true,
                    activeAuraBothHands = true
                )
            } else {
                val beat = (t * 8f).toInt() % 4
                val wave = sin(t * 28f)
                FighterPose(
                    hipOffsetX = 16f + wave * 8f,
                    hipOffsetY = 4f - abs(wave) * 10f,
                    torsoDeg = if (beat == 2) -18f else 22f,
                    headDeg = if (beat == 2) 14f else -14f,
                    backShoulderDeg = if (beat == 1) 104f else -24f,
                    backElbowDeg = if (beat == 1) 8f else 78f,
                    frontShoulderDeg = if (beat == 0 || beat == 3) 108f else 56f,
                    frontElbowDeg = if (beat == 0 || beat == 3) 6f else 82f,
                    backHipDeg = -36f,
                    backKneeDeg = -22f,
                    frontHipDeg = if (beat == 2) 104f else 42f,
                    frontKneeDeg = if (beat == 2) -8f else -42f,
                    clothLagX = clothLag - 18f,
                    activeAuraBothHands = true,
                    activeAuraFoot = beat == 2
                )
            }
        }

        ActionType.HIT_STUN -> {
            val hit = sin(t * PI).toFloat()
            FighterPose(
                hipOffsetX = -15f * hit,
                hipOffsetY = 7f,
                torsoDeg = -26f * (0.45f + hit * 0.55f),
                headDeg = -24f * hit,
                backShoulderDeg = -38f,
                backElbowDeg = 28f,
                frontShoulderDeg = 134f,
                frontElbowDeg = 26f,
                backHipDeg = -18f,
                backKneeDeg = -32f,
                frontHipDeg = 28f,
                frontKneeDeg = -12f,
                clothLagX = clothLag + 14f
            )
        }

        ActionType.KNOCKDOWN, ActionType.KO -> {
            val fall = if (action == ActionType.KO) minOf(1f, smoothStep(actionTimer * 2.8f))
            else if (t < 0.72f) smoothStep(t / 0.25f) else smoothStep((1f - t) / 0.28f)
            FighterPose(
                hipOffsetX = -22f * fall,
                hipOffsetY = 54f * fall,
                torsoDeg = -84f * fall,
                headDeg = 16f * fall,
                backShoulderDeg = -64f * fall + 20f,
                backElbowDeg = 32f,
                frontShoulderDeg = 132f * fall + 40f,
                frontElbowDeg = 42f,
                backHipDeg = 24f * fall,
                backKneeDeg = -48f * fall,
                frontHipDeg = 58f * fall,
                frontKneeDeg = -28f * fall,
                clothLagX = 12f * fall
            )
        }

        ActionType.VICTORY -> FighterPose(
            hipOffsetY = 3f + breath * 1.5f,
            torsoDeg = -4f,
            headDeg = 3f,
            backShoulderDeg = 22f,
            backElbowDeg = 94f,
            frontShoulderDeg = 148f + sin(clock * 6f) * 3f,
            frontElbowDeg = 24f,
            backHipDeg = -24f,
            backKneeDeg = -10f,
            frontHipDeg = 24f,
            frontKneeDeg = -10f,
            clothLagX = clothLag,
            activeAuraHand = true
        )
    }
}

private val ARCADE_INK = Color(0xFF0E0B12)

/**
 * Classic 2D Arcade / Semi-Pixel Outlined Human Fighter Renderer.
 * Features heroic ~1:5.5 fighting game proportions, bold crisp black ink outlines,
 * hard-edge 2-tone cel shading, expressive 3/4-view face with both eyes & eyebrows,
 * layered full-sleeve fighter jackets/baju silat with collars & emblems, tailored trousers
 * with fabric folds, chunky flat-soled sneakers/boots, and retro crackling energy orbs.
 */
fun DrawScope.drawArticulatedFighter(
    spec: FighterSpec,
    action: ActionType,
    actionTimer: Float,
    actionDuration: Float,
    facingRight: Boolean,
    centerX: Float,
    bottomY: Float,
    scale: Float,
    clock: Float,
    isBoss: Boolean = false,
    stunFlash: Float = 0f,
    guardFlash: Float = 0f,
    alpha: Float = 1f,
    silhouetteTint: Color? = null,
    phaseOffset: Float = 0f,
    overridePose: FighterPose? = null,
    eyesGlow: Boolean = false
) {
    val vis = spec.visual
    val dir = if (facingRight) 1f else -1f
    val bossScale = if (isBoss) 1.09f else 1f
    val s = scale * bossScale

    // Heroic classic 2D arcade human proportions (~5 heads tall: broad chest, expressive 3/4 head, solid stance)
    val dims = when (vis.bodyBuild) {
        BodyBuild.ATHLETIC -> RigDims(39f, 52f, 40f, 39f, 31f, 28f, 1.15f, 17.8f)
        BodyBuild.AGILE -> RigDims(35f, 50f, 41f, 40f, 30f, 28f, 1.04f, 17.4f)
        BodyBuild.FEMALE_SLIM -> RigDims(31f, 48f, 40f, 39f, 28f, 26f, 0.94f, 16.8f)
        BodyBuild.HEAVY_BRUTE -> RigDims(46f, 56f, 41f, 39f, 34f, 30f, 1.34f, 18.8f)
    }

    val pose = overridePose ?: computeFighterPose(action, actionTimer, actionDuration, clock, phaseOffset)

    // Vibrant sprite-readable jacket/hair overrides derived per fighter so every character pops on daylight backdrops
    val palette = arcadePaletteFor(vis)

    // Boss or Ultimate Energy Aura behind body
    if (silhouetteTint == null && (isBoss || action == ActionType.ULTIMATE || action == ActionType.SPECIAL_2)) {
        val auraColor = if (isBoss) MerahDarahBright else vis.auraGlow
        val auraRadius = 96f * s * (1f + 0.08f * sin(clock * 14f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.52f), auraColor.copy(alpha = 0f)),
                center = Offset(centerX, bottomY - 92f * s),
                radius = auraRadius
            ),
            radius = auraRadius,
            center = Offset(centerX, bottomY - 92f * s)
        )
    }

    val tintColor = silhouetteTint ?: when {
        stunFlash > 0.35f -> Color.White
        guardFlash > 0.35f -> EmasKerisBright
        else -> null
    }

    fun col(base: Color): Color = when {
        silhouetteTint != null -> silhouetteTint.copy(alpha = alpha)
        tintColor != null -> Color(
            red = (base.red * 0.42f + tintColor.red * 0.58f).coerceIn(0f, 1f),
            green = (base.green * 0.42f + tintColor.green * 0.58f).coerceIn(0f, 1f),
            blue = (base.blue * 0.42f + tintColor.blue * 0.58f).coerceIn(0f, 1f),
            alpha = alpha
        )
        else -> base.copy(alpha = alpha)
    }

    fun shade(base: Color, factor: Float): Color = col(
        Color(
            red = (base.red * factor).coerceIn(0f, 1f),
            green = (base.green * factor).coerceIn(0f, 1f),
            blue = (base.blue * factor).coerceIn(0f, 1f),
            alpha = base.alpha
        )
    )

    withTransform({
        translate(left = centerX, top = bottomY)
        scale(scaleX = dir * s, scaleY = s, pivot = Offset.Zero)
    }) {
        val inkColor = col(ARCADE_INK)
        val hip = Offset(pose.hipOffsetX, -(dims.thighLen + dims.shinLen - 4f) + pose.hipOffsetY)
        val torsoRad = (pose.torsoDeg * PI / 180.0).toFloat()
        val shoulder = Offset(hip.x + sin(torsoRad) * dims.torsoH, hip.y - cos(torsoRad) * dims.torsoH)
        val neckRad = ((pose.torsoDeg + pose.headDeg) * PI / 180.0).toFloat()
        val headCenter = Offset(
            shoulder.x + sin(neckRad) * (dims.headR * 1.18f),
            shoulder.y - cos(neckRad) * (dims.headR * 1.18f)
        )

        fun limbEnd(origin: Offset, deg: Float, len: Float): Offset {
            val r = (deg * PI / 180.0).toFloat()
            return Offset(origin.x + sin(r) * len, origin.y + cos(r) * len)
        }

        val backHip = hip + Offset(-8f, 2f)
        val frontHip = hip + Offset(8f, 2f)
        val backKnee = limbEnd(backHip, pose.backHipDeg, dims.thighLen)
        val backFoot = limbEnd(backKnee, pose.backHipDeg + pose.backKneeDeg, dims.shinLen)
        val frontKnee = limbEnd(frontHip, pose.frontHipDeg, dims.thighLen)
        val frontFoot = limbEnd(frontKnee, pose.frontHipDeg + pose.frontKneeDeg, dims.shinLen)

        val backShoulder = shoulder + Offset(-11f, 5f)
        val backElbow = limbEnd(backShoulder, pose.backShoulderDeg + pose.torsoDeg * 0.4f, dims.upperArmLen)
        val backHand = limbEnd(backElbow, pose.backShoulderDeg + pose.backElbowDeg + pose.torsoDeg * 0.3f, dims.foreArmLen)

        val frontShoulder = shoulder + Offset(12f, 5f)
        val frontElbow = limbEnd(frontShoulder, pose.frontShoulderDeg + pose.torsoDeg * 0.4f, dims.upperArmLen)
        val frontHand = limbEnd(frontElbow, pose.frontShoulderDeg + pose.frontElbowDeg + pose.torsoDeg * 0.3f, dims.foreArmLen)

        // 1. Flowing ribbons / ponytail / selendang behind body (bold inked)
        drawArcadeCloth(headCenter, shoulder, hip, vis, palette, clock, phaseOffset, pose.clothLagX, ::col, ::shade, inkColor)

        // 2. Back Leg (full-length tailored martial trouser + chunky sneaker/boot)
        drawArcadeLeg(
            hip = backHip,
            knee = backKnee,
            foot = backFoot,
            thick = dims.limbThick * 0.96f,
            pantBase = shade(palette.pantBase, 0.84f),
            pantHighlight = shade(palette.pantHighlight, 0.82f),
            pantShadow = shade(palette.pantShadow, 0.82f),
            shoeBase = shade(palette.shoeBase, 0.86f),
            shoeSole = shade(palette.shoeSole, 0.88f),
            auraCore = vis.auraCore,
            auraGlow = vis.auraGlow,
            auraActive = false,
            clock = clock,
            ink = inkColor
        )

        val isBareTorso = vis.headgear == HeadgearType.RED_HEADBAND
        val isShortSleeve = vis.headgear == HeadgearType.TRUCKER_CAP

        // 3. Back Arm (bare muscular arm for Mas Amba, short-sleeve jersey for Pak Orang 2, jacket sleeve for others)
        drawArcadeArm(
            shoulder = backShoulder,
            elbow = backElbow,
            hand = backHand,
            thick = dims.limbThick * 0.94f,
            sleeveBase = shade(palette.jacketBase, 0.86f),
            sleeveHighlight = shade(palette.jacketHighlight, 0.84f),
            sleeveShadow = shade(palette.jacketShadow, 0.82f),
            sleeveStripe = shade(palette.jacketStripe, 0.82f),
            cuffColor = shade(palette.cuffColor, 0.85f),
            skinBase = shade(vis.skinBase, 0.88f),
            skinShadow = shade(vis.skinShadow, 0.85f),
            bareArm = isBareTorso,
            shortSleeve = isShortSleeve,
            openPalm = pose.openPalm,
            auraCore = vis.auraCore,
            auraGlow = vis.auraGlow,
            auraActive = pose.activeAuraBothHands && silhouetteTint == null,
            clock = clock,
            ink = inkColor
        )

        // 4. Torso (shirtless sculpted muscular chest/abs for slot 1, layered jacket for others)
        drawArcadeTorso(hip, shoulder, dims.shoulderW, vis, palette, ::col, ::shade, inkColor)

        // 5. Front Leg (foreground full-length trouser + sneaker/boot)
        drawArcadeLeg(
            hip = frontHip,
            knee = frontKnee,
            foot = frontFoot,
            thick = dims.limbThick * 1.03f,
            pantBase = col(palette.pantBase),
            pantHighlight = col(palette.pantHighlight),
            pantShadow = col(palette.pantShadow),
            shoeBase = col(palette.shoeBase),
            shoeSole = col(palette.shoeSole),
            auraCore = vis.auraCore,
            auraGlow = vis.auraGlow,
            auraActive = pose.activeAuraFoot && silhouetteTint == null,
            clock = clock,
            ink = inkColor
        )

        // 6. Crisp Belt & Lower Jacket Hem sitting naturally over hips
        drawArcadeBeltAndHem(hip, torsoRad, dims.shoulderW, pose.clothLagX, vis, palette, ::col, ::shade, inkColor)

        // 7. Expressive 3/4-View Arcade Head, Both Eyes, Sculpted Hair & Headgear
        drawArcadeHead(headCenter, dims.headR, neckRad, vis, palette, clock, isBoss, eyesGlow || action == ActionType.SPECIAL_2 || action == ActionType.ULTIMATE, ::col, ::shade, inkColor)

        // 8. Front Arm (foreground bare muscular arm or jacket sleeve + crackling pixel aura)
        drawArcadeArm(
            shoulder = frontShoulder,
            elbow = frontElbow,
            hand = frontHand,
            thick = dims.limbThick * 1.04f,
            sleeveBase = col(palette.jacketBase),
            sleeveHighlight = col(palette.jacketHighlight),
            sleeveShadow = col(palette.jacketShadow),
            sleeveStripe = col(palette.jacketStripe),
            cuffColor = col(palette.cuffColor),
            skinBase = col(vis.skinBase),
            skinShadow = col(vis.skinShadow),
            bareArm = isBareTorso,
            shortSleeve = isShortSleeve,
            openPalm = pose.openPalm,
            auraCore = vis.auraCore,
            auraGlow = vis.auraGlow,
            auraActive = (pose.activeAuraHand || pose.activeAuraBothHands) && silhouetteTint == null,
            clock = clock,
            ink = inkColor
        )

        // 9. Retro Crisp Shield Arc when blocking
        if (silhouetteTint == null && (action == ActionType.BLOCK || guardFlash > 0.2f)) {
            drawArc(
                color = inkColor.copy(alpha = 0.7f),
                startAngle = -68f,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(frontHand.x - 16f, shoulder.y - 26f),
                size = Size(56f, 114f),
                style = Stroke(width = 8.5f, cap = StrokeCap.Round)
            )
            drawArc(
                color = EmasKerisBright.copy(alpha = 0.92f),
                startAngle = -68f,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(frontHand.x - 16f, shoulder.y - 26f),
                size = Size(56f, 114f),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
        }
    }
}

private data class RigDims(
    val shoulderW: Float,
    val torsoH: Float,
    val thighLen: Float,
    val shinLen: Float,
    val upperArmLen: Float,
    val foreArmLen: Float,
    val limbThick: Float,
    val headR: Float
)

private data class ArcadeFighterPalette(
    val jacketBase: Color,
    val jacketHighlight: Color,
    val jacketShadow: Color,
    val jacketStripe: Color,
    val innerShirt: Color,
    val cuffColor: Color,
    val badgeColor: Color,
    val pantBase: Color,
    val pantHighlight: Color,
    val pantShadow: Color,
    val shoeBase: Color,
    val shoeSole: Color,
    val hairBase: Color,
    val hairHighlight: Color
)

private fun arcadePaletteFor(vis: FighterVisualProfile): ArcadeFighterPalette = when (vis.headgear) {
    // Slot #1 Fighter (based on user's attached shirtless durag fighter photo)
    HeadgearType.RED_HEADBAND -> ArcadeFighterPalette(
        jacketBase = Color(0xFF7D4E34),
        jacketHighlight = Color(0xFFAD7453),
        jacketShadow = Color(0xFF472919),
        jacketStripe = Color(0xFF7D4E34),
        innerShirt = Color(0xFF7D4E34),
        cuffColor = Color(0xFF7D4E34),
        badgeColor = Color(0xFF141317),
        pantBase = Color(0xFF17171C),
        pantHighlight = Color(0xFF2D2E38),
        pantShadow = Color(0xFF0C0C10),
        shoeBase = Color(0xFF1A1A22),
        shoeSole = Color(0xFFF1F5F9),
        hairBase = Color(0xFF141317),
        hairHighlight = Color(0xFF3E3D47)
    )
    // Raka Bayu: Bright sky-blue/teal & white panelled street-martial jacket (inspired by crisp blue arcade hero contrast!)
    HeadgearType.TEAL_UDENG -> ArcadeFighterPalette(
        jacketBase = Color(0xFF2980B9),
        jacketHighlight = Color(0xFF6DD5FA),
        jacketShadow = Color(0xFF1B4F72),
        jacketStripe = Color(0xFFF1F5F9),
        innerShirt = Color(0xFFFFFFFF),
        cuffColor = Color(0xFF0F2C3F),
        badgeColor = Color(0xFFEA580C),
        pantBase = Color(0xFF1B2230),
        pantHighlight = Color(0xFF334155),
        pantShadow = Color(0xFF0F141D),
        shoeBase = Color(0xFF1E293B),
        shoeSole = Color(0xFFF8FAFC),
        hairBase = Color(0xFF181920),
        hairHighlight = Color(0xFF3F4554)
    )
    // Sari Wulan: Royal violet & crisp white-gold silat jacket, dark plum pants, agile purple-white sneakers
    HeadgearType.HIGH_PONYTAIL -> ArcadeFighterPalette(
        jacketBase = Color(0xFF7C3AED),
        jacketHighlight = Color(0xFFA78BFA),
        jacketShadow = Color(0xFF4C1D95),
        jacketStripe = Color(0xFFFEF08A),
        innerShirt = Color(0xFFF8FAFC),
        cuffColor = Color(0xFFEAB308),
        badgeColor = Color(0xFFFACC15),
        pantBase = Color(0xFF241B35),
        pantHighlight = Color(0xFF3B2D56),
        pantShadow = Color(0xFF140F1E),
        shoeBase = Color(0xFF3B0764),
        shoeSole = Color(0xFFFDE047),
        hairBase = Color(0xFF1B1424),
        hairHighlight = Color(0xFF524066)
    )
    // Bima Kala: Seasoned martial arts grandmaster in sleek charcoal-black collared shirt, silver-streaked hair & dark boots!
    HeadgearType.IKET_KEPALA -> ArcadeFighterPalette(
        jacketBase = Color(0xFF27272A),
        jacketHighlight = Color(0xFF52525B),
        jacketShadow = Color(0xFF111113),
        jacketStripe = Color(0xFFD97706),
        innerShirt = Color(0xFF3F3F46),
        cuffColor = Color(0xFF18181B),
        badgeColor = Color(0xFFF59E0B),
        pantBase = Color(0xFF1C1917),
        pantHighlight = Color(0xFF3A3633),
        pantShadow = Color(0xFF0C0A09),
        shoeBase = Color(0xFF18181B),
        shoeSole = Color(0xFFA1A1AA),
        hairBase = Color(0xFFD4D4D8),
        hairHighlight = Color(0xFFFAFAFA)
    )
    // Pak Orang 2: Royal blue football jersey with crisp white sponsor stripe, black cap, tan skin & dark sporty pants
    HeadgearType.TRUCKER_CAP -> ArcadeFighterPalette(
        jacketBase = Color(0xFF2563EB),
        jacketHighlight = Color(0xFF60A5FA),
        jacketShadow = Color(0xFF1E3A8A),
        jacketStripe = Color(0xFFF8FAFC),
        innerShirt = Color(0xFFEFF6FF),
        cuffColor = Color(0xFFF8FAFC),
        badgeColor = Color(0xFFFFFFFF),
        pantBase = Color(0xFF1E293B),
        pantHighlight = Color(0xFF334155),
        pantShadow = Color(0xFF0F172A),
        shoeBase = Color(0xFF1F2937),
        shoeSole = Color(0xFFF8FAFC),
        hairBase = Color(0xFF18181B),
        hairHighlight = Color(0xFF52525B)
    )
}

/**
 * Draws a crisp cel-shaded capsule/tapered limb with:
 * 1) Bold dark outer ink border
 * 2) Solid midtone base fill
 * 3) Hard-edge front highlight band (retro arcade sprite shading!)
 * 4) Hard-edge back shadow band
 */
private fun DrawScope.drawCelSegment(
    a: Offset,
    b: Offset,
    startR: Float,
    endR: Float,
    baseColor: Color,
    highlightColor: Color,
    shadowColor: Color,
    inkColor: Color,
    inkWidth: Float = 2.6f,
    stripeAtRatio: Float? = null,
    stripeColor: Color? = null
) {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val ux = dx / len
    val uy = dy / len

    val outlinePath = Path().apply {
        moveTo(a.x + nx * startR, a.y + ny * startR)
        lineTo(b.x + nx * endR, b.y + ny * endR)
        lineTo(b.x + ux * (endR * 0.55f), b.y + uy * (endR * 0.55f))
        lineTo(b.x - nx * endR, b.y - ny * endR)
        lineTo(a.x - nx * startR, a.y - ny * startR)
        lineTo(a.x - ux * (startR * 0.45f), a.y - uy * (startR * 0.45f))
        close()
    }

    // 1. Base midtone fill
    drawPath(path = outlinePath, color = baseColor)

    // 2. Crisp hard-edge highlight strip on upper/front edge
    val hlPath = Path().apply {
        moveTo(a.x + nx * (startR * 0.28f), a.y + ny * (startR * 0.28f))
        lineTo(a.x + nx * (startR * 0.96f), a.y + ny * (startR * 0.96f))
        lineTo(b.x + nx * (endR * 0.96f), b.y + ny * (endR * 0.96f))
        lineTo(b.x + nx * (endR * 0.30f), b.y + ny * (endR * 0.30f))
        close()
    }
    drawPath(path = hlPath, color = highlightColor)

    // 3. Crisp hard-edge shadow strip on bottom/back edge
    val shPath = Path().apply {
        moveTo(a.x - nx * (startR * 0.42f), a.y - ny * (startR * 0.42f))
        lineTo(a.x - nx * (startR * 0.98f), a.y - ny * (startR * 0.98f))
        lineTo(b.x - nx * (endR * 0.98f), b.y - ny * (endR * 0.98f))
        lineTo(b.x - nx * (endR * 0.40f), b.y - ny * (endR * 0.40f))
        close()
    }
    drawPath(path = shPath, color = shadowColor)

    // Optional jacket sleeve stripe or cuff trim
    if (stripeAtRatio != null && stripeColor != null) {
        val sx = a.x + dx * stripeAtRatio
        val sy = a.y + dy * stripeAtRatio
        val sr = startR + (endR - startR) * stripeAtRatio
        drawLine(
            color = stripeColor,
            start = Offset(sx + nx * (sr * 0.9f), sy + ny * (sr * 0.9f)),
            end = Offset(sx - nx * (sr * 0.9f), sy - ny * (sr * 0.9f)),
            strokeWidth = 3.2f,
            cap = StrokeCap.Butt
        )
    }

    // 4. Bold crisp arcade ink outline
    drawPath(
        path = outlinePath,
        color = inkColor,
        style = Stroke(width = inkWidth, join = StrokeJoin.Round, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawArcadeArm(
    shoulder: Offset,
    elbow: Offset,
    hand: Offset,
    thick: Float,
    sleeveBase: Color,
    sleeveHighlight: Color,
    sleeveShadow: Color,
    sleeveStripe: Color,
    cuffColor: Color,
    skinBase: Color,
    skinShadow: Color,
    bareArm: Boolean = false,
    shortSleeve: Boolean = false,
    openPalm: Boolean,
    auraCore: Color,
    auraGlow: Color,
    auraActive: Boolean,
    clock: Float,
    ink: Color
) {
    // Rounded jacket shoulder pad with crisp ink outline
    drawCircle(color = sleeveBase, radius = 9.5f * thick, center = shoulder)
    drawArc(
        color = sleeveHighlight,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = true,
        topLeft = Offset(shoulder.x - 8.5f * thick, shoulder.y - 8.5f * thick),
        size = Size(17f * thick, 17f * thick)
    )
    drawCircle(color = ink, radius = 9.5f * thick, center = shoulder, style = Stroke(width = 2.6f))

    // Upper sleeve with crisp fabric highlight & shadow
    drawCelSegment(
        a = shoulder,
        b = elbow,
        startR = 8.4f * thick,
        endR = 7.4f * thick,
        baseColor = sleeveBase,
        highlightColor = sleeveHighlight,
        shadowColor = sleeveShadow,
        inkColor = ink,
        inkWidth = 2.5f
    )

    // Forearm sleeve (bare tanned skin for shirtless OR short-sleeve jersey fighters!)
    val bareForearm = bareArm || shortSleeve
    drawCelSegment(
        a = elbow,
        b = hand,
        startR = 7.6f * thick,
        endR = 5.8f * thick,
        baseColor = if (bareForearm) skinBase else sleeveBase,
        highlightColor = if (bareForearm) skinBase else sleeveHighlight,
        shadowColor = if (bareForearm) skinShadow else sleeveShadow,
        inkColor = ink,
        inkWidth = 2.5f,
        stripeAtRatio = if (bareForearm) null else 0.72f,
        stripeColor = if (bareForearm) null else sleeveStripe
    )

    // Elbow fold or bicep definition line
    drawLine(
        color = ink.copy(alpha = 0.58f),
        start = elbow + Offset(-3f, -2f),
        end = elbow + Offset(3.5f, 2f),
        strokeWidth = 1.6f,
        cap = StrokeCap.Round
    )

    val fx = hand.x - elbow.x
    val fy = hand.y - elbow.y
    val fLen = hypot(fx, fy).coerceAtLeast(1f)
    val ux = fx / fLen
    val uy = fy / fLen
    val nx = -uy
    val ny = ux

    // Fitted sleeve cuff at wrist (skipped on shirtless & short-sleeve bare forearms)
    if (!bareArm && !shortSleeve) {
        val cuffCenter = Offset(hand.x - ux * 3.5f * thick, hand.y - uy * 3.5f * thick)
        drawLine(
            color = cuffColor,
            start = cuffCenter + Offset(nx * 5.6f * thick, ny * 5.6f * thick),
            end = cuffCenter - Offset(nx * 5.6f * thick, ny * 5.6f * thick),
            strokeWidth = 4.2f,
            cap = StrokeCap.Butt
        )
        drawLine(
            color = ink,
            start = cuffCenter + Offset(nx * 5.9f * thick, ny * 5.9f * thick),
            end = cuffCenter - Offset(nx * 5.9f * thick, ny * 5.9f * thick),
            strokeWidth = 1.3f
        )
    }

    // Expressive Arcade Hand (Chunky clenched fist with knuckle creases or open martial palm)
    val fistCenter = hand + Offset(ux * 3.8f * thick, uy * 3.8f * thick)
    if (openPalm) {
        val palmR = 6.4f * thick
        drawRoundRect(
            color = skinBase,
            topLeft = Offset(fistCenter.x - palmR, fistCenter.y - palmR * 0.85f),
            size = Size(palmR * 2.1f, palmR * 1.7f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = ink,
            topLeft = Offset(fistCenter.x - palmR, fistCenter.y - palmR * 0.85f),
            size = Size(palmR * 2.1f, palmR * 1.7f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2.2f)
        )
        for (i in -1..1) {
            val fStart = fistCenter + Offset(ux * 4f + nx * i * 3.1f * thick, uy * 4f + ny * i * 3.1f * thick)
            val fEnd = fistCenter + Offset(ux * 11.5f * thick + nx * i * 3.6f * thick, uy * 11.5f * thick + ny * i * 3.6f * thick)
            drawLine(color = ink, start = fStart, end = fEnd, strokeWidth = 4.4f * thick, cap = StrokeCap.Round)
            drawLine(color = skinBase, start = fStart, end = fEnd, strokeWidth = 2.3f * thick, cap = StrokeCap.Round)
        }
    } else {
        // Chunky arcade fighting-game fist
        drawCircle(color = skinShadow, radius = 7.4f * thick, center = fistCenter)
        drawCircle(color = skinBase, radius = 6.2f * thick, center = fistCenter + Offset(ux * 0.8f, -1.0f))
        drawCircle(color = ink, radius = 7.4f * thick, center = fistCenter, style = Stroke(width = 2.4f))
        // Crisp knuckle finger separation lines
        for (k in -1..1) {
            val ks = fistCenter + Offset(nx * k * 2.6f * thick, ny * k * 2.6f * thick)
            drawLine(
                color = ink.copy(alpha = 0.72f),
                start = ks + Offset(-ux * 1.5f, -uy * 1.5f),
                end = ks + Offset(ux * 3.5f * thick, uy * 3.5f * thick),
                strokeWidth = 1.4f,
                cap = StrokeCap.Round
            )
        }
    }

    // Iconic crackling retro pixel-style energy orb on active hand (matches reference left fighter!)
    if (auraActive) {
        drawRetroEnergyOrb(fistCenter, 19f * thick, auraCore, auraGlow, clock)
    }
}

private fun DrawScope.drawRetroEnergyOrb(
    center: Offset,
    radius: Float,
    coreColor: Color,
    glowColor: Color,
    clock: Float
) {
    // Soft outer glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(coreColor.copy(alpha = 0.75f), glowColor.copy(alpha = 0.45f), glowColor.copy(alpha = 0f)),
            center = center,
            radius = radius * 1.45f
        ),
        radius = radius * 1.45f,
        center = center
    )
    // Swirling tilted arcade energy ring
    val angle = clock * 8f
    drawOval(
        color = coreColor.copy(alpha = 0.9f),
        topLeft = Offset(center.x - radius * 1.05f, center.y - radius * 0.38f),
        size = Size(radius * 2.1f, radius * 0.76f),
        style = Stroke(width = 2.6f)
    )
    // Crisp square pixel sparks orbiting the hand
    for (i in 0..5) {
        val a = angle + i * 1.047f
        val dist = radius * (0.72f + 0.32f * sin(clock * 14f + i))
        val px = center.x + cos(a) * dist
        val py = center.y + sin(a) * dist * 0.55f
        drawRect(
            color = if (i % 2 == 0) coreColor else glowColor,
            topLeft = Offset(px - 2.6f, py - 2.6f),
            size = Size(5.2f, 5.2f)
        )
    }
    drawCircle(color = coreColor, radius = radius * 0.32f, center = center)
}

private fun DrawScope.drawArcadeLeg(
    hip: Offset,
    knee: Offset,
    foot: Offset,
    thick: Float,
    pantBase: Color,
    pantHighlight: Color,
    pantShadow: Color,
    shoeBase: Color,
    shoeSole: Color,
    auraCore: Color,
    auraGlow: Color,
    auraActive: Boolean,
    clock: Float,
    ink: Color
) {
    // Upper tailored trouser thigh
    drawCelSegment(
        a = hip,
        b = knee,
        startR = 11.4f * thick,
        endR = 9.0f * thick,
        baseColor = pantBase,
        highlightColor = pantHighlight,
        shadowColor = pantShadow,
        inkColor = ink,
        inkWidth = 2.6f
    )

    // Lower trouser shin down to sneaker cuff
    drawCelSegment(
        a = knee,
        b = foot,
        startR = 9.0f * thick,
        endR = 6.8f * thick,
        baseColor = pantBase,
        highlightColor = pantHighlight,
        shadowColor = pantShadow,
        inkColor = ink,
        inkWidth = 2.6f
    )

    // Sharp cloth knee fold lines
    drawLine(
        color = ink.copy(alpha = 0.65f),
        start = knee + Offset(-4f, -1f),
        end = knee + Offset(5f, 2f),
        strokeWidth = 1.9f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = pantHighlight.copy(alpha = 0.7f),
        start = knee + Offset(-2f, -4f),
        end = knee + Offset(4f, -2f),
        strokeWidth = 1.5f,
        cap = StrokeCap.Round
    )

    // Chunky grounded arcade fighter sneaker / boot with crisp white sole stripe!
    val shoePath = Path().apply {
        moveTo(foot.x - 8.2f * thick, foot.y - 3.5f * thick)
        lineTo(foot.x + 8.5f * thick, foot.y - 3.2f * thick)
        quadraticTo(foot.x + 22f * thick, foot.y - 0.5f * thick, foot.x + 21f * thick, foot.y + 6.5f * thick)
        lineTo(foot.x - 9.2f * thick, foot.y + 6.5f * thick)
        close()
    }
    drawPath(shoePath, color = shoeBase)
    // Toe highlight
    drawLine(
        color = shoeSole.copy(alpha = 0.55f),
        start = Offset(foot.x + 6f * thick, foot.y - 1.5f * thick),
        end = Offset(foot.x + 15f * thick, foot.y + 1.2f * thick),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )
    // Crisp bright sole band
    drawRect(
        color = shoeSole,
        topLeft = Offset(foot.x - 8.8f * thick, foot.y + 3.2f * thick),
        size = Size(29.5f * thick, 3.6f * thick)
    )
    // Bold shoe outline
    drawPath(shoePath, color = ink, style = Stroke(width = 2.5f, join = StrokeJoin.Round))
    drawLine(
        color = ink,
        start = Offset(foot.x - 9.5f * thick, foot.y + 6.8f * thick),
        end = Offset(foot.x + 21.5f * thick, foot.y + 6.8f * thick),
        strokeWidth = 2.6f
    )

    if (auraActive) {
        drawRetroEnergyOrb(foot + Offset(12f, 0f), 20f * thick, auraCore, auraGlow, clock)
    }
}

private fun DrawScope.drawArcadeTorso(
    hip: Offset,
    shoulder: Offset,
    shoulderW: Float,
    vis: FighterVisualProfile,
    palette: ArcadeFighterPalette,
    col: (Color) -> Color,
    shade: (Color, Float) -> Color,
    ink: Color
) {
    val dx = shoulder.x - hip.x
    val dy = shoulder.y - hip.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val waistW = shoulderW * 0.64f
    val chestMid = Offset((hip.x + shoulder.x) * 0.52f, (hip.y + shoulder.y) * 0.52f)

    // Structured athletic jacket/shirt silhouette
    val jacketPath = Path().apply {
        moveTo(shoulder.x - nx * shoulderW * 0.68f, shoulder.y - ny * shoulderW * 0.68f)
        lineTo(shoulder.x + nx * shoulderW * 0.68f, shoulder.y + ny * shoulderW * 0.68f)
        lineTo(hip.x + nx * waistW * 0.72f, hip.y + ny * waistW * 0.72f)
        lineTo(hip.x - nx * waistW * 0.72f, hip.y - ny * waistW * 0.72f)
        close()
    }
    drawPath(jacketPath, color = col(palette.jacketBase))

    // Cel highlight panel on front chest / sunlit side
    val hlPath = Path().apply {
        moveTo(shoulder.x + nx * 2f, shoulder.y + ny * 2f)
        lineTo(shoulder.x + nx * shoulderW * 0.66f, shoulder.y + ny * shoulderW * 0.66f)
        lineTo(hip.x + nx * waistW * 0.70f, hip.y + ny * waistW * 0.70f)
        lineTo(hip.x + nx * 6f, hip.y + ny * 6f)
        close()
    }
    drawPath(hlPath, color = col(palette.jacketHighlight))

    // Cel shadow panel on back side
    val shPath = Path().apply {
        moveTo(shoulder.x - nx * shoulderW * 0.66f, shoulder.y - ny * shoulderW * 0.66f)
        lineTo(shoulder.x - nx * shoulderW * 0.28f, shoulder.y - ny * shoulderW * 0.28f)
        lineTo(hip.x - nx * waistW * 0.28f, hip.y - ny * waistW * 0.28f)
        lineTo(hip.x - nx * waistW * 0.70f, hip.y - ny * waistW * 0.70f)
        close()
    }
    drawPath(shPath, color = col(palette.jacketShadow))

    if (vis.headgear == HeadgearType.RED_HEADBAND) {
        // Shirtless muscular athletic anatomy (pectorals, clavicles, six-pack abs!)
        val collarL = shoulder - Offset(nx * shoulderW * 0.44f, ny * shoulderW * 0.44f - 6f)
        val collarR = shoulder + Offset(nx * shoulderW * 0.44f, ny * shoulderW * 0.44f - 6f)
        // Clavicle highlight ridges
        drawLine(col(palette.jacketHighlight), shoulder + Offset(nx * 4f, ny * 4f + 6f), collarR + Offset(-nx * 4f, 2f), strokeWidth = 2.8f, cap = StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.72f), collarL, shoulder + Offset(nx * 2f, ny * 2f + 9f), strokeWidth = 2.0f, cap = StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.72f), shoulder + Offset(nx * 2f, ny * 2f + 9f), collarR, strokeWidth = 2.0f, cap = StrokeCap.Round)

        // Defined pectoral curves
        val pecY = chestMid + Offset(nx * 4f, ny * 4f - 8f)
        drawLine(ink.copy(alpha = 0.85f), chestMid + Offset(-nx * shoulderW * 0.36f, -ny * shoulderW * 0.36f - 5f), pecY, strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.85f), pecY, chestMid + Offset(nx * shoulderW * 0.46f, ny * shoulderW * 0.46f - 6f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        // Specular pectoral chest highlight sheen
        drawLine(
            color = col(palette.jacketHighlight).copy(alpha = 0.9f),
            start = chestMid + Offset(nx * 6f, ny * 6f - 17f),
            end = chestMid + Offset(nx * shoulderW * 0.38f, ny * shoulderW * 0.38f - 15f),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )

        // Vertical sternum & sculpted 6-pack abs lines
        drawLine(ink.copy(alpha = 0.65f), pecY, hip + Offset(nx * 4f, ny * 4f - 4f), strokeWidth = 2.0f, cap = StrokeCap.Round)
        for (row in 0..2) {
            val abT = 0.24f + row * 0.22f
            val abC = Offset(pecY.x + (hip.x - pecY.x) * abT, pecY.y + (hip.y - pecY.y) * abT)
            drawLine(
                color = ink.copy(alpha = 0.62f),
                start = abC - Offset(nx * 10f, ny * 10f),
                end = abC + Offset(nx * 11f, ny * 11f),
                strokeWidth = 1.9f,
                cap = StrokeCap.Round
            )
            // Subtle crisp muscle highlight bump on front side of each ab block
            drawLine(
                color = col(palette.jacketHighlight).copy(alpha = 0.72f),
                start = abC + Offset(nx * 2f, -3.2f),
                end = abC + Offset(nx * 9.5f, -3.2f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
        }

        // Bold outer torso ink outline
        drawPath(jacketPath, color = ink, style = Stroke(width = 2.8f, join = StrokeJoin.Round))
    } else {
        // Crisp shoulder accent stripe (like classic sports/arcade jacket yoke)
        drawLine(
            color = col(palette.jacketStripe),
            start = shoulder - Offset(nx * shoulderW * 0.58f, ny * shoulderW * 0.58f - 8f),
            end = shoulder + Offset(nx * shoulderW * 0.58f, ny * shoulderW * 0.58f - 8f),
            strokeWidth = 4.6f,
            cap = StrokeCap.Butt
        )

        // Inner undershirt V-panel & crisp standing collar
        val shirtV = Path().apply {
            moveTo(shoulder.x - nx * 6f, shoulder.y - ny * 6f)
            lineTo(shoulder.x + nx * 11f, shoulder.y + ny * 11f)
            lineTo(chestMid.x + nx * 5f, chestMid.y + ny * 5f - 8f)
            close()
        }
        drawPath(shirtV, color = col(palette.innerShirt))
        drawPath(shirtV, color = ink, style = Stroke(width = 1.6f, join = StrokeJoin.Round))

        // Center jacket zipper / button placket seam
        drawLine(
            color = ink,
            start = chestMid + Offset(nx * 5f, ny * 5f - 8f),
            end = hip + Offset(nx * 5f, ny * 5f),
            strokeWidth = 2.0f
        )

        // Iconic circular chest patch / crest emblem (like arcade fighter uniforms!)
        val badgePos = chestMid + Offset(nx * -8f, ny * -8f - 6f)
        drawCircle(color = ink, radius = 6.2f, center = badgePos)
        drawCircle(color = col(palette.badgeColor), radius = 4.8f, center = badgePos)
        drawCircle(color = col(palette.innerShirt), radius = 1.8f, center = badgePos + Offset(0.5f, -0.5f))

        // Crisp jacket outer ink border
        drawPath(jacketPath, color = ink, style = Stroke(width = 2.8f, join = StrokeJoin.Round))

        // High Mandarin / Fighter Jacket Collar
        drawLine(
            color = ink,
            start = shoulder - Offset(nx * 11f, ny * 11f + 1f),
            end = shoulder + Offset(nx * 12f, ny * 12f + 1f),
            strokeWidth = 9.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = shade(palette.jacketBase, 1.15f),
            start = shoulder - Offset(nx * 10f, ny * 10f + 1f),
            end = shoulder + Offset(nx * 11f, ny * 11f + 1f),
            strokeWidth = 5.4f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawArcadeBeltAndHem(
    hip: Offset,
    torsoRad: Float,
    shoulderW: Float,
    clothLagX: Float,
    vis: FighterVisualProfile,
    palette: ArcadeFighterPalette,
    col: (Color) -> Color,
    shade: (Color, Float) -> Color,
    ink: Color
) {
    val sway = clothLagX * 0.4f
    val waistHalf = shoulderW * 0.50f
    val cosT = cos(torsoRad)
    val sinT = sin(torsoRad)

    if (vis.headgear == HeadgearType.RED_HEADBAND) {
        // Snug black athletic jogger waistband with subtle white drawstring knot!
        val pLeft = Offset(hip.x - cosT * waistHalf, hip.y - sinT * waistHalf)
        val pRight = Offset(hip.x + cosT * waistHalf, hip.y + sinT * waistHalf)
        drawLine(ink, pLeft, pRight, strokeWidth = 11f, cap = StrokeCap.Round)
        drawLine(col(palette.pantHighlight), pLeft, pRight, strokeWidth = 5.8f, cap = StrokeCap.Round)
        val tie = Offset(hip.x + 5f, hip.y + 1f)
        drawLine(col(Color(0xFFE2E8F0)), tie, tie + Offset(-4f, 8f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(col(Color(0xFFE2E8F0)), tie, tie + Offset(3f, 9f), strokeWidth = 1.8f, cap = StrokeCap.Round)
    } else {
        // Slight flared lower jacket hem resting naturally over trouser waist
        val hemPath = Path().apply {
            moveTo(hip.x - waistHalf * 0.96f, hip.y - 1f)
            lineTo(hip.x + waistHalf * 0.98f, hip.y - 1f)
            lineTo(hip.x + waistHalf * 1.06f + sway * 0.4f, hip.y + 11f)
            lineTo(hip.x - waistHalf * 1.04f + sway * 0.4f, hip.y + 11f)
            close()
        }
        drawPath(hemPath, color = col(palette.jacketShadow))
        drawPath(hemPath, color = ink, style = Stroke(width = 2.4f, join = StrokeJoin.Round))

        // Bold woven fighter belt with metallic buckle
        val pLeft = Offset(hip.x - cosT * waistHalf, hip.y - sinT * waistHalf)
        val pRight = Offset(hip.x + cosT * waistHalf, hip.y + sinT * waistHalf)
        drawLine(ink, pLeft, pRight, strokeWidth = 11.5f, cap = StrokeCap.Round)
        drawLine(shade(vis.beltColor, 1.15f), pLeft, pRight, strokeWidth = 7.2f, cap = StrokeCap.Round)

        // Center gold/steel belt buckle
        val buckle = Offset(hip.x + 4f, hip.y)
        drawRect(color = ink, topLeft = Offset(buckle.x - 5.5f, buckle.y - 4.5f), size = Size(11f, 9f))
        drawRect(color = col(vis.trimGold), topLeft = Offset(buckle.x - 3.8f, buckle.y - 2.8f), size = Size(7.6f, 5.6f))
    }
}

private fun DrawScope.drawArcadeHead(
    head: Offset,
    r: Float,
    neckRad: Float,
    vis: FighterVisualProfile,
    palette: ArcadeFighterPalette,
    clock: Float,
    isBoss: Boolean,
    eyesGlow: Boolean,
    col: (Color) -> Color,
    shade: (Color, Float) -> Color,
    ink: Color
) {
    // Sturdy shaded neck
    val neckBase = head + Offset(-sin(neckRad) * r * 1.02f, cos(neckRad) * r * 1.02f)
    drawCelSegment(
        a = neckBase,
        b = head + Offset(0f, r * 0.25f),
        startR = r * 0.48f,
        endR = r * 0.44f,
        baseColor = col(vis.skinBase),
        highlightColor = shade(vis.skinBase, 1.12f),
        shadowColor = col(vis.skinShadow),
        inkColor = ink,
        inkWidth = 2.4f
    )

    // Crisp 3/4-view ear on the rear side of the head
    val earCenter = head + Offset(-r * 0.66f, r * 0.08f)
    drawOval(color = col(vis.skinShadow), topLeft = Offset(earCenter.x - r * 0.22f, earCenter.y - r * 0.26f), size = Size(r * 0.44f, r * 0.54f))
    drawOval(color = ink, topLeft = Offset(earCenter.x - r * 0.22f, earCenter.y - r * 0.26f), size = Size(r * 0.44f, r * 0.54f), style = Stroke(width = 2.2f))

    // Heroic 3/4-view arcade face shape (broad forehead, strong cheekbones, sculpted chin!)
    val facePath = Path().apply {
        moveTo(head.x - r * 0.72f, head.y - r * 0.34f)
        quadraticTo(head.x - r * 0.66f, head.y - r * 0.96f, head.x + r * 0.14f, head.y - r * 0.94f)
        quadraticTo(head.x + r * 0.86f, head.y - r * 0.84f, head.x + r * 0.88f, head.y - r * 0.18f)
        // Subtle 3/4 brow/cheek curve -> sculpted jaw -> chin
        quadraticTo(head.x + r * 0.92f, head.y + r * 0.38f, head.x + r * 0.62f, head.y + r * 0.78f)
        quadraticTo(head.x + r * 0.22f, head.y + r * 1.04f, head.x - r * 0.24f, head.y + r * 0.86f)
        quadraticTo(head.x - r * 0.68f, head.y + r * 0.60f, head.x - r * 0.72f, head.y - r * 0.34f)
        close()
    }
    drawPath(facePath, color = col(vis.skinBase))

    // Hard-edge cel shadow on rear cheek / jaw line
    val cheekShadow = Path().apply {
        moveTo(head.x - r * 0.70f, head.y - r * 0.18f)
        quadraticTo(head.x - r * 0.48f, head.y + r * 0.56f, head.x + r * 0.22f, head.y + r * 0.92f)
        lineTo(head.x - r * 0.24f, head.y + r * 0.86f)
        quadraticTo(head.x - r * 0.68f, head.y + r * 0.60f, head.x - r * 0.70f, head.y - r * 0.18f)
        close()
    }
    drawPath(cheekShadow, color = col(vis.skinShadow))

    // Crisp face ink outline
    drawPath(facePath, color = ink, style = Stroke(width = 2.6f, join = StrokeJoin.Round))

    // Beard / jawline grooming
    if (vis.headgear == HeadgearType.RED_HEADBAND) {
        // Full sculpted black jawline beard & neat mustache matching the attached durag fighter photo!
        val beardPath = Path().apply {
            moveTo(head.x - r * 0.62f, head.y + r * 0.08f)
            lineTo(head.x - r * 0.42f, head.y + r * 0.14f)
            quadraticTo(head.x - r * 0.24f, head.y + r * 0.56f, head.x + r * 0.22f, head.y + r * 0.64f)
            lineTo(head.x + r * 0.64f, head.y + r * 0.56f)
            quadraticTo(head.x + r * 0.72f, head.y + r * 0.86f, head.x + r * 0.20f, head.y + r * 1.04f)
            quadraticTo(head.x - r * 0.46f, head.y + r * 0.94f, head.x - r * 0.62f, head.y + r * 0.08f)
            close()
        }
        drawPath(beardPath, color = col(palette.hairBase))
        // Mustache trim
        drawLine(col(palette.hairBase), Offset(head.x + r * 0.12f, head.y + r * 0.42f), Offset(head.x + r * 0.62f, head.y + r * 0.39f), strokeWidth = 3.2f, cap = StrokeCap.Round)
    } else if (vis.hasBeard) {
        val beardPath = Path().apply {
            moveTo(head.x - r * 0.52f, head.y + r * 0.36f)
            lineTo(head.x + r * 0.78f, head.y + r * 0.46f)
            quadraticTo(head.x + r * 0.62f, head.y + r * 0.98f, head.x + r * 0.10f, head.y + r * 0.98f)
            quadraticTo(head.x - r * 0.48f, head.y + r * 0.86f, head.x - r * 0.52f, head.y + r * 0.36f)
            close()
        }
        drawPath(beardPath, color = col(palette.hairBase).copy(alpha = 0.22f))
    }

    // Both eyes in expressive 3/4 view! (Near eye + slightly narrower far eye)
    val eyeY = head.y - r * 0.04f
    val nearEyeX = head.x + r * 0.10f
    val farEyeX = head.x + r * 0.60f

    // Determined eyebrows
    drawLine(ink, Offset(nearEyeX - r * 0.20f, eyeY - r * 0.20f), Offset(nearEyeX + r * 0.20f, eyeY - r * 0.13f), strokeWidth = 2.8f, cap = StrokeCap.Round)
    drawLine(ink, Offset(farEyeX - r * 0.15f, eyeY - r * 0.14f), Offset(farEyeX + r * 0.18f, eyeY - r * 0.21f), strokeWidth = 2.4f, cap = StrokeCap.Round)

    if (isBoss || eyesGlow) {
        val isUltBlue = eyesGlow && vis.headgear == HeadgearType.RED_HEADBAND && !isBoss
        val glowColor = if (isBoss) MerahDarahBright else if (isUltBlue) Color(0xFFFF6A1A) else EmasKerisBright
        val glowAlpha = 0.7f + 0.25f * sin(clock * 18f)
        // Outer blazing eye halo
        drawCircle(color = glowColor.copy(alpha = glowAlpha), radius = 10.5f, center = Offset(nearEyeX + 1f, eyeY))
        drawCircle(color = glowColor.copy(alpha = glowAlpha), radius = 8.4f, center = Offset(farEyeX, eyeY))
        // Anime / Godzilla blazing horizontal eye flare streaks!
        drawLine(
            color = glowColor.copy(alpha = glowAlpha * 0.9f),
            start = Offset(nearEyeX - 10f, eyeY),
            end = Offset(nearEyeX + 20f, eyeY - 2f),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White.copy(alpha = 0.95f),
            start = Offset(nearEyeX - 4f, eyeY),
            end = Offset(nearEyeX + 14f, eyeY - 1f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round
        )
        drawCircle(color = col(Color(0xFFFFFBEB)), radius = 3.0f, center = Offset(nearEyeX + 1f, eyeY))
        drawCircle(color = col(Color(0xFFFFFBEB)), radius = 2.4f, center = Offset(farEyeX, eyeY))
    } else {
        // Near eye
        drawOval(color = col(Color(0xFFFDFDFD)), topLeft = Offset(nearEyeX - r * 0.17f, eyeY - r * 0.10f), size = Size(r * 0.34f, r * 0.20f))
        drawCircle(color = ink, radius = r * 0.08f, center = Offset(nearEyeX + r * 0.06f, eyeY))
        // Far eye
        drawOval(color = col(Color(0xFFFDFDFD)), topLeft = Offset(farEyeX - r * 0.13f, eyeY - r * 0.09f), size = Size(r * 0.26f, r * 0.18f))
        drawCircle(color = ink, radius = r * 0.07f, center = Offset(farEyeX + r * 0.05f, eyeY))
    }

    // Crisp 3/4 nose bridge & under-nose shadow
    val noseTip = Offset(head.x + r * 0.50f, head.y + r * 0.24f)
    drawLine(ink.copy(alpha = 0.85f), Offset(head.x + r * 0.42f, head.y - r * 0.04f), noseTip, strokeWidth = 2.0f, cap = StrokeCap.Round)
    drawLine(ink.copy(alpha = 0.85f), noseTip, Offset(head.x + r * 0.34f, head.y + r * 0.28f), strokeWidth = 2.0f, cap = StrokeCap.Round)

    // Determined fighter mouth (slight grin/grit)
    val mouthColor = if (vis.hasBeard) col(Color(0xFFF1F5F9)) else col(Color(0xFF4B261C))
    drawLine(
        color = mouthColor,
        start = Offset(head.x + r * 0.12f, head.y + r * 0.56f),
        end = Offset(head.x + r * 0.56f, head.y + r * 0.50f),
        strokeWidth = 2.5f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = ink,
        start = Offset(head.x + r * 0.10f, head.y + r * 0.56f),
        end = Offset(head.x + r * 0.58f, head.y + r * 0.50f),
        strokeWidth = 1.4f
    )

    // Sculpted thick arcade hair / snug black durag & distinctive Nusantara headgear
    if (vis.headgear == HeadgearType.RED_HEADBAND) {
        val duragPath = Path().apply {
            moveTo(head.x - r * 0.86f, head.y - r * 0.12f)
            quadraticTo(head.x - r * 0.88f, head.y - r * 1.10f, head.x + r * 0.04f, head.y - r * 1.12f)
            quadraticTo(head.x + r * 0.78f, head.y - r * 1.06f, head.x + r * 0.88f, head.y - r * 0.44f)
            quadraticTo(head.x + r * 0.18f, head.y - r * 0.56f, head.x - r * 0.86f, head.y - r * 0.12f)
            close()
        }
        drawPath(duragPath, color = col(palette.hairBase))
        // Crisp silky sheen highlight along the top curve of the durag
        drawArc(
            color = col(palette.hairHighlight),
            startAngle = 210f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(head.x - r * 0.62f, head.y - r * 1.00f),
            size = Size(r * 1.24f, r * 0.52f),
            style = Stroke(width = 3.0f, cap = StrokeCap.Round)
        )
        drawPath(duragPath, color = ink, style = Stroke(width = 2.6f, join = StrokeJoin.Round))
    } else {
        val hairPath = Path().apply {
            moveTo(head.x - r * 0.88f, head.y + r * 0.05f)
            quadraticTo(head.x - r * 1.02f, head.y - r * 0.85f, head.x - r * 0.25f, head.y - r * 1.24f)
            quadraticTo(head.x + r * 0.55f, head.y - r * 1.32f, head.x + r * 0.94f, head.y - r * 0.65f)
            lineTo(head.x + r * 0.86f, head.y - r * 0.34f)
            quadraticTo(head.x + r * 0.24f, head.y - r * 0.66f, head.x - r * 0.48f, head.y - r * 0.32f)
            lineTo(head.x - r * 0.62f, head.y + r * 0.04f)
            close()
        }
        drawPath(hairPath, color = col(palette.hairBase))
        // Crisp specular hair sheen arc
        drawArc(
            color = col(palette.hairHighlight),
            startAngle = 205f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(head.x - r * 0.68f, head.y - r * 1.08f),
            size = Size(r * 1.32f, r * 0.58f),
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
        )
        drawPath(hairPath, color = ink, style = Stroke(width = 2.5f, join = StrokeJoin.Round))
    }

    when (vis.headgear) {
        HeadgearType.RED_HEADBAND -> Unit
        HeadgearType.TEAL_UDENG -> {
            val udeng = Path().apply {
                moveTo(head.x - r * 0.90f, head.y - r * 0.38f)
                quadraticTo(head.x - r * 0.35f, head.y - r * 1.48f, head.x + r * 0.35f, head.y - r * 1.18f)
                lineTo(head.x + r * 0.92f, head.y - r * 0.42f)
                close()
            }
            drawPath(udeng, color = col(palette.jacketBase))
            drawPath(udeng, color = ink, style = Stroke(width = 2.4f, join = StrokeJoin.Round))
            drawLine(col(palette.jacketStripe), head + Offset(-r * 0.85f, -r * 0.42f), head + Offset(r * 0.88f, -r * 0.44f), strokeWidth = 3.2f)
        }
        HeadgearType.HIGH_PONYTAIL -> {
            drawCircle(color = ink, radius = 6.2f, center = head + Offset(-r * 0.84f, -r * 0.62f))
            drawCircle(color = col(vis.trimGold), radius = 4.2f, center = head + Offset(-r * 0.84f, -r * 0.62f))
        }
        HeadgearType.IKET_KEPALA -> {
            // Subtle dark-gold forehead band leaving bold swept silver grandmaster hair clearly visible!
            drawLine(ink, head + Offset(-r * 0.88f, -r * 0.46f), head + Offset(r * 0.86f, -r * 0.46f), strokeWidth = 7.4f, cap = StrokeCap.Round)
            drawLine(col(vis.trimGold), head + Offset(-r * 0.85f, -r * 0.46f), head + Offset(r * 0.83f, -r * 0.46f), strokeWidth = 3.6f, cap = StrokeCap.Round)
        }
        HeadgearType.TRUCKER_CAP -> {
            // Iconic black curved baseball cap with white front patch logo & visor brim!
            val crown = Path().apply {
                moveTo(head.x - r * 0.90f, head.y - r * 0.34f)
                quadraticTo(head.x - r * 0.72f, head.y - r * 1.38f, head.x + r * 0.16f, head.y - r * 1.32f)
                quadraticTo(head.x + r * 0.88f, head.y - r * 1.24f, head.x + r * 0.96f, head.y - r * 0.40f)
                close()
            }
            drawPath(crown, color = col(Color(0xFF1F242D)))
            drawPath(crown, color = ink, style = Stroke(width = 2.6f, join = StrokeJoin.Round))
            // White front graphic emblem badge on cap crown
            drawRoundRect(
                color = col(Color(0xFFF8FAFC)),
                topLeft = Offset(head.x + r * 0.04f, head.y - r * 1.05f),
                size = Size(r * 0.56f, r * 0.30f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Forward curved baseball visor brim
            val brim = Path().apply {
                moveTo(head.x + r * 0.10f, head.y - r * 0.46f)
                quadraticTo(head.x + r * 0.96f, head.y - r * 0.50f, head.x + r * 1.48f, head.y - r * 0.24f)
                lineTo(head.x + r * 1.34f, head.y - r * 0.12f)
                quadraticTo(head.x + r * 0.78f, head.y - r * 0.30f, head.x - r * 0.05f, head.y - r * 0.34f)
                close()
            }
            drawPath(brim, color = col(Color(0xFF141820)))
            drawPath(brim, color = ink, style = Stroke(width = 2.4f, join = StrokeJoin.Round))
        }
    }
}

private fun DrawScope.drawArcadeCloth(
    head: Offset,
    shoulder: Offset,
    hip: Offset,
    vis: FighterVisualProfile,
    palette: ArcadeFighterPalette,
    clock: Float,
    phaseOffset: Float,
    clothLagX: Float,
    col: (Color) -> Color,
    shade: (Color, Float) -> Color,
    ink: Color
) {
    val w1 = sin(clock * 6.5f + phaseOffset) * 7f
    val w2 = cos(clock * 7.8f + phaseOffset) * 9f
    val anchor = head + Offset(-15f, -7f)
    val lag = clothLagX * 1.1f

    if (vis.headgear == HeadgearType.RED_HEADBAND) {
        // Wide silky black durag cape tail draping smoothly behind head & neck!
        val tailPath = Path().apply {
            moveTo(anchor.x + 2f, anchor.y - 2f)
            quadraticTo(anchor.x - 16f + lag * 0.35f, anchor.y + 12f + w1 * 0.5f, anchor.x - 24f + lag * 0.8f, anchor.y + 38f + w2 * 0.4f)
            lineTo(anchor.x - 8f + lag * 0.65f, anchor.y + 34f + w1 * 0.4f)
            quadraticTo(anchor.x - 2f + lag * 0.2f, anchor.y + 14f, anchor.x + 6f, anchor.y + 5f)
            close()
        }
        drawPath(tailPath, color = col(palette.hairBase))
        drawPath(tailPath, color = ink, style = Stroke(width = 2.4f, join = StrokeJoin.Round))
    }

    if (vis.headgear == HeadgearType.TEAL_UDENG) {
        val p1 = Path().apply {
            moveTo(anchor.x, anchor.y - 3.8f)
            quadraticTo(anchor.x - 22f + lag * 0.4f, anchor.y - 6f + w1, anchor.x - 46f + lag, anchor.y + 8f + w2)
            quadraticTo(anchor.x - 22f + lag * 0.4f, anchor.y + 4f + w1, anchor.x, anchor.y + 3.8f)
            close()
        }
        drawPath(p1, color = col(vis.ribbonColor))
        drawPath(p1, color = ink, style = Stroke(width = 2.0f, join = StrokeJoin.Round))
    }

    if (vis.headgear == HeadgearType.HIGH_PONYTAIL) {
        val pTail = Path().apply {
            moveTo(anchor.x, anchor.y - 5.5f)
            quadraticTo(anchor.x - 24f + lag * 0.4f, anchor.y - 8f + w1, anchor.x - 48f + lag, anchor.y + 18f + w2)
            quadraticTo(anchor.x - 20f + lag * 0.4f, anchor.y + 8f + w1, anchor.x, anchor.y + 5.5f)
            close()
        }
        drawPath(pTail, color = col(palette.hairBase))
        drawPath(pTail, color = ink, style = Stroke(width = 2.2f, join = StrokeJoin.Round))

        // Flowing golden selendang sash
        val sp = Path().apply {
            moveTo(hip.x - 6f, hip.y - 4f)
            quadraticTo(shoulder.x - 28f + lag * 0.6f, hip.y + 12f + w1, shoulder.x - 54f + lag * 1.15f, hip.y + 26f - w2)
            lineTo(shoulder.x - 48f + lag * 1.15f, hip.y + 34f - w2)
            quadraticTo(shoulder.x - 24f + lag * 0.6f, hip.y + 20f + w1, hip.x - 6f, hip.y + 6f)
            close()
        }
        drawPath(sp, color = shade(vis.trimGold, 1.0f))
        drawPath(sp, color = ink, style = Stroke(width = 2.0f, join = StrokeJoin.Round))
    }
}
