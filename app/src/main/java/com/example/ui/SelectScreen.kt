package com.example.ui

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ActionType
import com.example.game.ArenaId
import com.example.game.Difficulty
import com.example.game.FighterId
import com.example.game.FighterSpec
import com.example.game.GameMode
import com.example.game.RosterCatalog
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmasKeris
import com.example.ui.theme.EmasKerisBright
import com.example.ui.theme.GadingMuted
import com.example.ui.theme.GadingText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.TempleBorder
import com.example.ui.theme.TempleStone
import com.example.ui.theme.TempleStoneElevated

@Composable
fun SelectScreen(
    mode: GameMode,
    selectedFighter: FighterId,
    selectedArena: ArenaId,
    selectedDifficulty: Difficulty,
    onSelectFighter: (FighterId) -> Unit,
    onSelectArena: (ArenaId) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onBack: () -> Unit,
    onStartFight: () -> Unit
) {
    val activeSpec = RosterCatalog.specFor(selectedFighter)
    val previewArena = if (mode == GameMode.ARCADE) ArenaId.SAWAH_SENJA else selectedArena
    val arenaRes = RosterCatalog.arenaDrawable(previewArena)

    val inf = rememberInfiniteTransition(label = "select_preview")
    val previewClock by inf.animateFloat(
        initialValue = 0f,
        targetValue = 62.8318f,
        animationSpec = infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Restart),
        label = "clock"
    )

    Box(modifier = Modifier.fillMaxSize().background(ObsidianNight)) {
        if (arenaRes != null) {
            Image(
                painter = painterResource(id = arenaRes),
                contentDescription = stringResource(R.string.cd_arena_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawStylizedArenaBackdrop(previewArena, previewClock)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to ObsidianNight.copy(alpha = 0.84f),
                        0.5f to ObsidianNight.copy(alpha = 0.50f),
                        1f to ObsidianNight.copy(alpha = 0.90f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_select_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.btn_back), tint = GadingText)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = if (mode == GameMode.ARCADE) "TURNAMEN ARCADE" else "DUEL LAWAN AI",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 2.sp,
                            color = EmasKerisBright
                        )
                        Text(
                            text = if (mode == GameMode.ARCADE) "4 Babak • Sawah → Kopdes → Kota → Gerhana" else "4 Pendekar • 6 Arena Nusantara",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GadingMuted
                        )
                    }
                }

                Surface(
                    color = TempleStone.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, activeSpec.primaryColor.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (mode == GameMode.ARCADE) Icons.Default.WorkspacePremium else Icons.Default.SportsKabaddi,
                            contentDescription = null,
                            tint = EmasKeris,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (mode == GameMode.ARCADE) "Babak 1 → 4" else previewArena.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = GadingText
                        )
                    }
                }
            }

            // Main Split Showcase: 2x2 Fighter Grid + Animated Preview + Config Panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: 2x2 Roster Grid (All 4 fighters!)
                Column(
                    modifier = Modifier.weight(1.1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactFighterCard(
                            spec = RosterCatalog.jakaGeni,
                            selected = selectedFighter == FighterId.JAKA_GENI,
                            clock = previewClock,
                            onClick = { onSelectFighter(FighterId.JAKA_GENI) },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("card_fighter_jaka_geni")
                        )
                        CompactFighterCard(
                            spec = RosterCatalog.rakaBayu,
                            selected = selectedFighter == FighterId.RAKA_BAYU,
                            clock = previewClock,
                            onClick = { onSelectFighter(FighterId.RAKA_BAYU) },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("card_fighter_raka_bayu")
                        )
                    }
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactFighterCard(
                            spec = RosterCatalog.sariWulan,
                            selected = selectedFighter == FighterId.SARI_WULAN,
                            clock = previewClock,
                            onClick = { onSelectFighter(FighterId.SARI_WULAN) },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("card_fighter_sari_wulan")
                        )
                        CompactFighterCard(
                            spec = RosterCatalog.bimaKala,
                            selected = selectedFighter == FighterId.BIMA_KALA,
                            clock = previewClock,
                            onClick = { onSelectFighter(FighterId.BIMA_KALA) },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("card_fighter_bima_kala")
                        )
                    }
                    Row(modifier = Modifier.weight(0.86f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactFighterCard(
                            spec = RosterCatalog.pakOrang2,
                            selected = selectedFighter == FighterId.PAK_ORANG_2,
                            clock = previewClock,
                            onClick = { onSelectFighter(FighterId.PAK_ORANG_2) },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("card_fighter_pak_orang_2")
                        )
                    }
                }

                // RIGHT: Live Animated Fighter Showcase + Arena/Difficulty + FIGHT Button
                Surface(
                    color = TempleStone.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, TempleBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.25f).fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Live animated fighter rig preview
                            Canvas(
                                modifier = Modifier
                                    .weight(0.45f)
                                    .fillMaxHeight()
                            ) {
                                drawArticulatedFighter(
                                    spec = activeSpec,
                                    action = ActionType.IDLE,
                                    actionTimer = 0f,
                                    actionDuration = 1f,
                                    facingRight = true,
                                    centerX = size.width * 0.5f,
                                    bottomY = size.height * 0.92f,
                                    scale = size.height / 185f,
                                    clock = previewClock
                                )
                            }

                            Column(
                                modifier = Modifier.weight(0.55f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = activeSpec.name.uppercase(),
                                    fontFamily = CinzelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = activeSpec.brightColor
                                )
                                Text(
                                    text = "${activeSpec.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GadingMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatMeter("Daya", activeSpec.statPower, activeSpec.primaryColor)
                                StatMeter("Cepat", activeSpec.statSpeed, activeSpec.brightColor)
                                StatMeter("Jangkau", activeSpec.statReach, EmasKeris)
                                StatMeter("Jurus", activeSpec.statSpecial, activeSpec.primaryColor)
                            }
                        }

                        if (mode == GameMode.VS_AI) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Difficulty.entries.forEach { diff ->
                                    val isActive = diff == selectedDifficulty
                                    FilterChip(
                                        selected = isActive,
                                        onClick = { onSelectDifficulty(diff) },
                                        label = { Text(diff.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = activeSpec.primaryColor.copy(alpha = 0.28f),
                                            selectedLabelColor = GadingText,
                                            containerColor = TempleStoneElevated,
                                            labelColor = GadingMuted
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isActive,
                                            borderColor = TempleBorder,
                                            selectedBorderColor = activeSpec.brightColor
                                        ),
                                        modifier = Modifier.height(48.dp).testTag("chip_diff_${diff.name.lowercase()}")
                                    )
                                }
                            }

                            // Scrollable 6 Arena Selector!
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(end = 6.dp)
                            ) {
                                items(RosterCatalog.allArenas) { arena ->
                                    val isActive = arena == selectedArena
                                    FilterChip(
                                        selected = isActive,
                                        onClick = { onSelectArena(arena) },
                                        label = {
                                            Text(
                                                arena.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(arena.accentHex).copy(alpha = 0.28f),
                                            selectedLabelColor = GadingText,
                                            containerColor = TempleStoneElevated,
                                            labelColor = GadingMuted
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isActive,
                                            borderColor = TempleBorder,
                                            selectedBorderColor = Color(arena.accentHex)
                                        ),
                                        modifier = Modifier.height(48.dp).testTag("chip_arena_${arena.name.lowercase()}")
                                    )
                                }
                            }
                        } else {
                            // 4-Stage Arcade Ladder Preview
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(RosterCatalog.arcadeLadder) { stage ->
                                    Surface(
                                        color = if (stage.isBoss) Color(0xFF3A1212) else TempleStoneElevated,
                                        border = BorderStroke(
                                            1.dp,
                                            if (stage.isBoss) EmasKeris.copy(alpha = 0.8f) else TempleBorder
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                            Text(
                                                text = stage.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (stage.isBoss) EmasKerisBright else GadingText,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = stage.arenaId.displayName,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                color = GadingMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onStartFight,
                            colors = ButtonDefaults.buttonColors(containerColor = activeSpec.primaryColor, contentColor = GadingText),
                            border = BorderStroke(1.5.dp, EmasKerisBright.copy(alpha = 0.9f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_start_fight")
                        ) {
                            Icon(Icons.Default.SportsKabaddi, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_fight),
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 1.6.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactFighterCard(
    spec: FighterSpec,
    selected: Boolean,
    clock: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) spec.darkColor.copy(alpha = 0.82f) else TempleStone.copy(alpha = 0.82f),
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) spec.brightColor else TempleBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArticulatedFighter(
                    spec = spec,
                    action = if (selected) ActionType.VICTORY else ActionType.IDLE,
                    actionTimer = 0f,
                    actionDuration = 1f,
                    facingRight = true,
                    centerX = size.width * 0.5f,
                    bottomY = size.height * 0.94f,
                    scale = size.height / 190f,
                    clock = clock,
                    phaseOffset = spec.id.ordinal * 1.4f
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1f to ObsidianNight.copy(alpha = 0.92f)
                        )
                    )
            )
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = when (spec.id) {
                            FighterId.JAKA_GENI -> Icons.Default.LocalFireDepartment
                            FighterId.RAKA_BAYU -> Icons.Default.Waves
                            FighterId.SARI_WULAN -> Icons.Default.Bolt
                            FighterId.BIMA_KALA -> Icons.Default.Landscape
                            FighterId.PAK_ORANG_2 -> Icons.Default.Waves
                        },
                        contentDescription = null,
                        tint = spec.brightColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                        color = GadingText,
                        maxLines = 1
                    )
                }
                Text(
                    text = spec.element,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = spec.brightColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StatMeter(label: String, value: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GadingMuted)
            Text(text = "$value", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GadingText, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = color,
            trackColor = ObsidianNight.copy(alpha = 0.8f),
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
        )
    }
}
