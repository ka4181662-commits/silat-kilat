package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.ArenaId
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders animated, richly layered stylized Indonesian arenas (Sawah Senja, Halaman Kopdes,
 * Kota Malam, Alun-Alun Gerhana) directly onto Compose Canvas with live motion!
 */
fun DrawScope.drawStylizedArenaBackdrop(arenaId: ArenaId, clock: Float) {
    when (arenaId) {
        ArenaId.SAWAH_SENJA -> drawSawahSenja(clock)
        ArenaId.HALAMAN_KOPDES -> drawHalamanKopdes(clock)
        ArenaId.KOTA_MALAM -> drawKotaMalam(clock)
        ArenaId.ALUN_GERHANA -> drawAlunGerhana(clock)
        else -> Unit
    }
}

private fun DrawScope.drawSawahSenja(clock: Float) {
    val w = size.width
    val h = size.height
    val groundY = h * 0.80f

    // Warm Golden-Hour Sunset Sky
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF1F2A56),
            0.35f to Color(0xFF8B4358),
            0.65f to Color(0xFFE58238),
            1f to Color(0xFFFAD06E)
        )
    )

    // Giant Glowing Setting Sun
    val sunCenter = Offset(w * 0.68f, h * 0.36f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF7D6), Color(0xFFFFAE42).copy(alpha = 0.6f), Color.Transparent),
            center = sunCenter,
            radius = h * 0.36f
        ),
        radius = h * 0.36f,
        center = sunCenter
    )
    drawCircle(color = Color(0xFFFFE599), radius = h * 0.11f, center = sunCenter)

    // Distant Mount Slamet Volcano Silhouette
    val mountain = Path().apply {
        moveTo(w * 0.05f, h * 0.68f)
        lineTo(w * 0.28f, h * 0.24f)
        lineTo(w * 0.34f, h * 0.24f)
        lineTo(w * 0.56f, h * 0.68f)
        close()
    }
    drawPath(mountain, color = Color(0xFF3E3042))

    // Terraced Rice Field Hills (Sawah Terasering)
    val hill1 = Path().apply {
        moveTo(0f, h * 0.54f)
        quadraticTo(w * 0.28f, h * 0.44f, w * 0.55f, h * 0.56f)
        quadraticTo(w * 0.82f, h * 0.46f, w, h * 0.54f)
        lineTo(w, groundY)
        lineTo(0f, groundY)
        close()
    }
    drawPath(hill1, color = Color(0xFF385723))

    val hill2 = Path().apply {
        moveTo(0f, h * 0.65f)
        quadraticTo(w * 0.35f, h * 0.56f, w * 0.68f, h * 0.66f)
        quadraticTo(w * 0.9f, h * 0.60f, w, h * 0.64f)
        lineTo(w, groundY)
        lineTo(0f, groundY)
        close()
    }
    drawPath(hill2, color = Color(0xFF4D7728))

    // Bamboo Saung (Farmer Hut) on left hillside
    val sx = w * 0.16f
    val sy = h * 0.56f
    drawLine(Color(0xFF4A2E1B), Offset(sx - 28f, sy + 20f), Offset(sx - 28f, sy + 88f), strokeWidth = 6f)
    drawLine(Color(0xFF4A2E1B), Offset(sx + 28f, sy + 20f), Offset(sx + 28f, sy + 88f), strokeWidth = 6f)
    drawRect(Color(0xFF6B4226), topLeft = Offset(sx - 34f, sy + 52f), size = Size(68f, 10f))
    val roof = Path().apply {
        moveTo(sx - 52f, sy + 26f)
        lineTo(sx, sy - 22f)
        lineTo(sx + 52f, sy + 26f)
        close()
    }
    drawPath(roof, color = Color(0xFF3B2414))

    // Swaying Golden Rice Stalks along midground edge
    for (i in 0..38) {
        val bx = (i / 38f) * w
        val sway = sin(clock * 2.2f + i * 0.45f) * 10f
        drawLine(
            color = if (i % 2 == 0) Color(0xFFD4A024) else Color(0xFF6F9A2F),
            start = Offset(bx, groundY + 4f),
            end = Offset(bx + sway, groundY - 38f - (i % 3) * 12f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
    }

    // Flat Fighting Floor (Pematang Sawah)
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF5D462C),
            0.35f to Color(0xFF41301D),
            1f to Color(0xFF241A0F)
        ),
        topLeft = Offset(0f, groundY),
        size = Size(w, h - groundY)
    )
    drawLine(Color(0xFF9C7B48), Offset(0f, groundY), Offset(w, groundY), strokeWidth = 4f)

    // Drifting Birds in the sunset
    for (b in 0..3) {
        val bx = ((clock * 28f + b * 240f) % (w + 80f)) - 40f
        val by = h * 0.22f + sin(clock * 2f + b) * 12f + b * 18f
        val wing = sin(clock * 7f + b) * 6f
        drawLine(Color(0xFF2A1D24), Offset(bx - 12f, by - wing), Offset(bx, by), strokeWidth = 2.6f)
        drawLine(Color(0xFF2A1D24), Offset(bx, by), Offset(bx + 12f, by - wing), strokeWidth = 2.6f)
    }
}

private fun DrawScope.drawHalamanKopdes(clock: Float) {
    val w = size.width
    val h = size.height
    val groundY = h * 0.80f

    // Warm Dusk Sky over Village Courtyard
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF1A2540),
            0.55f to Color(0xFF4B4257),
            1f to Color(0xFF9E6450)
        )
    )

    // Distant Trees / Coconut Palms Silhouettes
    drawCircle(Color(0xFF1D3324), radius = h * 0.22f, center = Offset(w * 0.08f, h * 0.62f))
    drawCircle(Color(0xFF1D3324), radius = h * 0.25f, center = Offset(w * 0.94f, h * 0.60f))

    // Main Koperasi Desa (Kopdes) Pavilion Building in center-back
    val bx = w * 0.24f
    val bw = w * 0.52f
    val bTop = h * 0.36f
    // Cream-painted walls
    drawRect(color = Color(0xFFD6C7B2), topLeft = Offset(bx, bTop), size = Size(bw, groundY - bTop))
    // Subtle dark awning lower trim
    drawRect(color = Color(0xFFB91C1C), topLeft = Offset(bx, groundY - h * 0.14f), size = Size(bw, h * 0.14f))
    // Pillars
    for (p in 0..3) {
        val px = bx + (p / 3f) * bw
        drawRect(color = Color(0xFFF5ECE0), topLeft = Offset(px - 10f, bTop + 18f), size = Size(20f, groundY - bTop - 18f))
    }
    // Warm lit doorway & counter window
    drawRect(color = Color(0xFF3E2918), topLeft = Offset(w * 0.44f, groundY - h * 0.26f), size = Size(w * 0.12f, h * 0.26f))
    drawRect(color = Color(0xFFFFD166).copy(alpha = 0.72f), topLeft = Offset(w * 0.28f, groundY - h * 0.25f), size = Size(w * 0.11f, h * 0.11f))
    drawRect(color = Color(0xFFFFD166).copy(alpha = 0.72f), topLeft = Offset(w * 0.61f, groundY - h * 0.25f), size = Size(w * 0.11f, h * 0.11f))

    // Iconic Terracotta Roof (Genteng)
    val roof = Path().apply {
        moveTo(bx - 32f, bTop + 12f)
        lineTo(bx + bw * 0.12f, h * 0.20f)
        lineTo(bx + bw * 0.88f, h * 0.20f)
        lineTo(bx + bw + 32f, bTop + 12f)
        close()
    }
    drawPath(roof, color = Color(0xFF9A3412))
    drawPath(roof, color = Color(0xFF451A03), style = Stroke(width = 3f))

    // Painted "KOPERASI DESA" Signboard
    val signW = bw * 0.64f
    val signH = h * 0.095f
    val signX = (w - signW) / 2f
    val signY = bTop - signH * 0.45f
    drawRoundRect(
        color = Color(0xFF7F1D1D),
        topLeft = Offset(signX, signY),
        size = Size(signW, signH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFFFDE047),
        topLeft = Offset(signX, signY),
        size = Size(signW, signH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 3f)
    )
    val textPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = signH * 0.56f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        color = android.graphics.Color.rgb(255, 245, 200)
    }
    drawContext.canvas.nativeCanvas.drawText("KOPERASI DESA", w / 2f, signY + signH * 0.68f, textPaint)

    // Rice Sacks & Crates stacked along the sides
    drawRoundRect(Color(0xFFD6B98C), topLeft = Offset(w * 0.10f, groundY - 42f), size = Size(48f, 42f), cornerRadius = CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFC4A476), topLeft = Offset(w * 0.14f, groundY - 76f), size = Size(42f, 38f), cornerRadius = CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF1D4ED8), topLeft = Offset(w * 0.84f, groundY - 38f), size = Size(54f, 38f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFFEF4444), topLeft = Offset(w * 0.85f, groundY - 72f), size = Size(46f, 34f), cornerRadius = CornerRadius(6f, 6f))

    // Festive Overhead Merah Putih String Flags & Warm Bulbs
    val wireY = h * 0.18f
    val wire = Path().apply {
        moveTo(0f, wireY - 12f)
        quadraticTo(w * 0.5f, wireY + 34f, w, wireY - 12f)
    }
    drawPath(wire, color = Color(0xFF1E1B18), style = Stroke(width = 2.5f))
    for (i in 1..15) {
        val u = i / 16f
        val fx = u * w
        val fy = (wireY - 12f) + 4f * (1f - u) * u * 46f
        val sway = sin(clock * 3.4f + i * 0.7f) * 5f
        val flag = Path().apply {
            moveTo(fx - 10f, fy)
            lineTo(fx + 10f, fy)
            lineTo(fx + sway, fy + 24f)
            close()
        }
        drawPath(flag, color = if (i % 2 == 0) Color(0xFFDC2626) else Color(0xFFF8FAFC))
        if (i % 3 == 0) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFF59D), Color(0xFFFBBF24).copy(alpha = 0f)),
                    center = Offset(fx, fy + 4f),
                    radius = 24f
                ),
                radius = 24f,
                center = Offset(fx, fy + 4f)
            )
            drawCircle(color = Color(0xFFFFF9C4), radius = 4.5f, center = Offset(fx, fy + 4f))
        }
    }

    // Paving Block Courtyard Floor
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF524B47),
            0.4f to Color(0xFF3A3431),
            1f to Color(0xFF211C1A)
        ),
        topLeft = Offset(0f, groundY),
        size = Size(w, h - groundY)
    )
    drawLine(Color(0xFF8A7E78), Offset(0f, groundY), Offset(w, groundY), strokeWidth = 4f)
}

private fun DrawScope.drawKotaMalam(clock: Float) {
    val w = size.width
    val h = size.height
    val groundY = h * 0.80f

    // Cyberpunk / Sudirman Night Sky
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF070B1E),
            0.55f to Color(0xFF151C3D),
            1f to Color(0xFF2B1C3D)
        )
    )

    // Distant Moon
    drawCircle(color = Color(0xFFE0F2FE).copy(alpha = 0.9f), radius = h * 0.08f, center = Offset(w * 0.82f, h * 0.18f))

    // Layered City Skyline Towers with Glowing Windows
    val buildings = listOf(
        0.02f to 0.42f, 0.11f to 0.28f, 0.21f to 0.48f, 0.31f to 0.20f,
        0.41f to 0.34f, 0.52f to 0.22f, 0.62f to 0.44f, 0.72f to 0.30f,
        0.82f to 0.40f, 0.91f to 0.26f
    )
    buildings.forEachIndexed { idx, (xf, topFrac) ->
        val bx = xf * w
        val bw = w * 0.105f
        val bt = topFrac * h
        drawRect(color = if (idx % 2 == 0) Color(0xFF0E1329) else Color(0xFF141B36), topLeft = Offset(bx, bt), size = Size(bw, groundY - bt))
        // Lit windows
        val cols = 3
        val rows = ((groundY - bt) / 28f).toInt().coerceAtMost(10)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val lit = ((idx * 7 + r * 3 + c) % 3) != 0
                if (lit) {
                    val wc = when ((idx + r) % 4) {
                        0 -> Color(0xFF38BDF8)
                        1 -> Color(0xFFFDE047)
                        2 -> Color(0xFFF472B6)
                        else -> Color(0xFFBAE6FD)
                    }
                    drawRect(
                        color = wc.copy(alpha = 0.65f),
                        topLeft = Offset(bx + 12f + c * (bw / 3.4f), bt + 14f + r * 26f),
                        size = Size(bw * 0.16f, 12f)
                    )
                }
            }
        }
    }

    // Highway Flyover Overpass Silhouette
    drawRect(color = Color(0xFF090C18), topLeft = Offset(0f, h * 0.64f), size = Size(w, 22f))
    // Drifting Car Light Streaks on Overpass
    for (car in 0..4) {
        val cx = ((clock * (180f + car * 32f) + car * 280f) % (w + 160f)) - 80f
        drawLine(
            color = if (car % 2 == 0) Color(0xFFFEF08A) else Color(0xFFEF4444),
            start = Offset(cx, h * 0.64f + 10f),
            end = Offset(cx + 42f, h * 0.64f + 10f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
    }

    // Streetlamps with Neon Glow
    listOf(0.14f, 0.86f).forEach { xf ->
        val lx = xf * w
        drawLine(Color(0xFF334155), Offset(lx, groundY), Offset(lx, h * 0.40f), strokeWidth = 6f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF38BDF8).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(lx, h * 0.40f),
                radius = 74f
            ),
            radius = 74f,
            center = Offset(lx, h * 0.40f)
        )
        drawCircle(Color(0xFFE0F2FE), radius = 6f, center = Offset(lx, h * 0.40f))
    }

    // Wet Reflective Asphalt Floor
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF1A2238),
            0.3f to Color(0xFF101524),
            1f to Color(0xFF070910)
        ),
        topLeft = Offset(0f, groundY),
        size = Size(w, h - groundY)
    )
    drawLine(Color(0xFF38BDF8).copy(alpha = 0.85f), Offset(0f, groundY), Offset(w, groundY), strokeWidth = 4f)
    // Neon puddle reflections
    drawRect(Color(0xFF38BDF8).copy(alpha = 0.14f), topLeft = Offset(w * 0.08f, groundY + 12f), size = Size(w * 0.24f, 8f))
    drawRect(Color(0xFFF472B6).copy(alpha = 0.14f), topLeft = Offset(w * 0.66f, groundY + 18f), size = Size(w * 0.22f, 8f))
}

private fun DrawScope.drawAlunGerhana(clock: Float) {
    val w = size.width
    val h = size.height
    val groundY = h * 0.80f
    val center = Offset(w / 2f, h * 0.42f)

    // Mythic Abstract Eclipse Sky
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF12061F),
            0.5f to Color(0xFF3B0D2C),
            1f to Color(0xFF180814)
        )
    )

    // Giant Glowing Blood Eclipse Moon
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF59E0B).copy(alpha = 0.72f), Color(0xFFDC2626).copy(alpha = 0.35f), Color.Transparent),
            center = center,
            radius = h * 0.46f
        ),
        radius = h * 0.46f,
        center = center
    )
    drawCircle(color = Color(0xFF16040A), radius = h * 0.21f, center = center)
    drawCircle(color = Color(0xFFFDE047), radius = h * 0.215f, center = center, style = Stroke(width = 4f))

    // Slowly Rotating Geometric Gold Mandala Rings
    for (r in listOf(0.28f, 0.36f)) {
        val rad = h * r
        val start = clock * (if (r < 0.32f) 18f else -14f)
        for (i in 0..7) {
            drawArc(
                color = Color(0xFFC084FC).copy(alpha = 0.42f),
                startAngle = start + i * 45f,
                sweepAngle = 22f,
                useCenter = false,
                topLeft = Offset(center.x - rad, center.y - rad),
                size = Size(rad * 2f, rad * 2f),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
        }
    }

    // Minimalist Twin Candi Bentar Gate Silhouettes
    listOf(0.18f, 0.82f).forEach { xf ->
        val gx = xf * w
        drawRect(color = Color(0xFF0A040E), topLeft = Offset(gx - 28f, h * 0.28f), size = Size(56f, groundY - h * 0.28f))
        drawLine(Color(0xFFE5B54D).copy(alpha = 0.45f), Offset(gx, h * 0.28f), Offset(gx, groundY), strokeWidth = 2.5f)
    }

    // Polished Obsidian Mirror Floor
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF28102C),
            0.35f to Color(0xFF140718),
            1f to Color(0xFF07020A)
        ),
        topLeft = Offset(0f, groundY),
        size = Size(w, h - groundY)
    )
    drawLine(Color(0xFFE5B54D), Offset(0f, groundY), Offset(w, groundY), strokeWidth = 4f)
}
