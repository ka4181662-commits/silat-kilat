package com.example.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ActionType
import com.example.game.ArenaId
import com.example.game.FighterId
import com.example.game.MoveSpec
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
fun MoveListScreen(
    selectedFighter: FighterId,
    onSelectFighter: (FighterId) -> Unit,
    onBack: () -> Unit
) {
    val spec = RosterCatalog.specFor(selectedFighter)
    val demoPoseState = remember(selectedFighter) { SmoothPoseState() }
    var demoAction by remember(selectedFighter) { mutableStateOf(ActionType.IDLE) }
    var demoTimer by remember(selectedFighter) { mutableFloatStateOf(0f) }
    var demoDuration by remember(selectedFighter) { mutableFloatStateOf(1f) }
    var clock by remember { mutableFloatStateOf(0f) }
    var lastDt by remember { mutableFloatStateOf(0.016f) }

    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (last == 0L) 0.016f else ((nanos - last) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                last = nanos
                lastDt = dt
                clock += dt
                if (demoAction != ActionType.IDLE) {
                    demoTimer += dt
                    if (demoTimer >= demoDuration) {
                        demoAction = ActionType.IDLE
                        demoTimer = 0f
                    }
                }
            }
        }
    }

    val previewArena = when (selectedFighter) {
        FighterId.JAKA_GENI -> ArenaId.ALUN_GERHANA
        FighterId.RAKA_BAYU -> ArenaId.SAWAH_SENJA
        FighterId.SARI_WULAN -> ArenaId.KOTA_MALAM
        FighterId.BIMA_KALA -> ArenaId.HALAMAN_KOPDES
        FighterId.PAK_ORANG_2 -> ArenaId.SAWAH_SENJA
    }

    val previewArenaRes = RosterCatalog.arenaDrawable(previewArena)

    Box(modifier = Modifier.fillMaxSize().background(ObsidianNight)) {
        if (previewArenaRes != null) {
            Image(
                painter = painterResource(id = previewArenaRes),
                contentDescription = stringResource(R.string.cd_arena_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawStylizedArenaBackdrop(previewArena, clock)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to ObsidianNight.copy(alpha = 0.72f),
                        0.45f to ObsidianNight.copy(alpha = 0.78f),
                        1f to ObsidianNight.copy(alpha = 0.94f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_moves_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.btn_back), tint = GadingText)
                    }
                    Text(
                        text = "DAFTAR JURUS",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp,
                        color = EmasKerisBright
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RosterCatalog.allFighters) { f ->
                        val active = f.id == selectedFighter
                        FilterChip(
                            selected = active,
                            onClick = { onSelectFighter(f.id) },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (f.id) {
                                        FighterId.JAKA_GENI -> Icons.Default.LocalFireDepartment
                                        FighterId.RAKA_BAYU -> Icons.Default.Waves
                                        FighterId.SARI_WULAN -> Icons.Default.Bolt
                                        FighterId.BIMA_KALA -> Icons.Default.Landscape
                                        FighterId.PAK_ORANG_2 -> Icons.Default.Waves
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            label = { Text(f.name, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = f.primaryColor.copy(alpha = 0.34f),
                                selectedLabelColor = GadingText,
                                selectedLeadingIconColor = f.brightColor,
                                containerColor = TempleStone,
                                labelColor = GadingMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = TempleBorder,
                                selectedBorderColor = f.brightColor
                            ),
                            modifier = Modifier.height(48.dp).testTag("chip_moves_${f.id.name.lowercase()}")
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // LEFT: Live Interactive Animated Move Demonstrator!
                Column(
                    modifier = Modifier.weight(0.42f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Canvas(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        val target = computeFighterPose(demoAction, demoTimer, demoDuration, clock)
                        val blended = demoPoseState.update(target, lastDt, demoAction)
                        drawArticulatedFighter(
                            spec = spec,
                            action = demoAction,
                            actionTimer = demoTimer,
                            actionDuration = demoDuration,
                            facingRight = true,
                            centerX = size.width * 0.5f,
                            bottomY = size.height * 0.88f,
                            scale = size.height / 205f,
                            clock = clock,
                            overridePose = blended
                        )
                    }
                    Surface(
                        color = TempleStone.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, spec.primaryColor.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = spec.name.uppercase(),
                                fontFamily = CinzelFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = spec.brightColor
                            )
                            Text(
                                text = "Ketuk kartu jurus untuk lihat animasinya!",
                                style = MaterialTheme.typography.labelSmall,
                                color = GadingMuted
                            )
                        }
                    }
                }

                // RIGHT: Tappable Move Cards
                LazyColumn(
                    modifier = Modifier.weight(0.58f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(spec.moves, key = { it.id }) { move ->
                        MoveDetailCard(
                            move = move,
                            accent = spec.brightColor,
                            primary = spec.primaryColor,
                            onTapDemo = {
                                val (act, dur) = actionForMoveId(move.id)
                                demoAction = act
                                demoTimer = 0f
                                demoDuration = dur
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun actionForMoveId(moveId: String): Pair<ActionType, Float> = when {
    moveId.endsWith("combo") -> ActionType.PUNCH_3 to 0.55f
    moveId.endsWith("kick") -> ActionType.KICK to 0.55f
    moveId.endsWith("sweep") -> ActionType.LOW_SWEEP to 0.58f
    moveId.endsWith("air") -> ActionType.AIR_KICK to 0.58f
    moveId.endsWith("sp1") -> ActionType.SPECIAL_1 to 0.68f
    moveId.endsWith("sp2") -> ActionType.SPECIAL_2 to 0.68f
    moveId.endsWith("ult") -> ActionType.ULTIMATE to 1.15f
    else -> ActionType.PUNCH_2 to 0.45f
}

@Composable
private fun MoveDetailCard(move: MoveSpec, accent: Color, primary: Color, onTapDemo: () -> Unit) {
    val isUlt = move.energyCost >= 100f
    Surface(
        color = if (isUlt) primary.copy(alpha = 0.24f) else TempleStoneElevated.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, if (isUlt) EmasKerisBright else TempleBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onTapDemo)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (move.energyCost > 0f) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = if (isUlt) EmasKerisBright else accent, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = move.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isUlt) EmasKerisBright else GadingText,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(color = ObsidianNight.copy(alpha = 0.8f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = move.inputLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(text = move.description, style = MaterialTheme.typography.bodyMedium, color = GadingMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Jenis: ${move.category}", style = MaterialTheme.typography.labelSmall, color = GadingText.copy(alpha = 0.85f))
                Text("Damage: ${move.damage.toInt()}", style = MaterialTheme.typography.labelSmall, color = EmasKeris)
                if (move.energyCost > 0f) {
                    Text("Tenaga: ${move.energyCost.toInt()}%", style = MaterialTheme.typography.labelSmall, color = accent)
                }
            }
        }
    }
}
