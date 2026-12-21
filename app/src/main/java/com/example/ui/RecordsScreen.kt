package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MatchRecordEntity
import com.example.game.AppSettings
import com.example.ui.theme.BaraMerapi
import com.example.ui.theme.BaraMerapiBright
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmasKeris
import com.example.ui.theme.EmasKerisBright
import com.example.ui.theme.GadingMuted
import com.example.ui.theme.GadingText
import com.example.ui.theme.GiokSegara
import com.example.ui.theme.GiokSegaraBright
import com.example.ui.theme.MerahDarahBright
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.TempleBorder
import com.example.ui.theme.TempleStone
import com.example.ui.theme.TempleStoneElevated

@Composable
fun RecordsScreen(
    records: List<MatchRecordEntity>,
    bestScore: Int?,
    bestCombo: Int?,
    arcadeClears: Int,
    settings: AppSettings,
    onToggleSfx: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleLargeButtons: () -> Unit,
    onClearRecords: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to TempleStone,
                    1f to ObsidianNight
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_records_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.btn_back), tint = GadingText)
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "REKOR & PENGATURAN",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = 2.sp,
                        color = EmasKerisBright
                    )
                }

                if (records.isNotEmpty()) {
                    TextButton(
                        onClick = onClearRecords,
                        modifier = Modifier.height(48.dp).testTag("btn_clear_records")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MerahDarahBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus Riwayat", color = MerahDarahBright, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left: Summary + Settings
                Column(
                    modifier = Modifier.weight(0.42f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryStatCard("Skor Terbaik", "${bestScore ?: 0}", EmasKerisBright, Modifier.weight(1f))
                        SummaryStatCard("Kombo Max", "${bestCombo ?: 0}x", BaraMerapiBright, Modifier.weight(1f))
                    }
                    SummaryStatCard("Juara Turnamen Arcade", "$arcadeClears Kali", GiokSegaraBright, Modifier.fillMaxWidth())

                    Surface(
                        color = TempleStoneElevated,
                        border = BorderStroke(1.dp, TempleBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Pengaturan Permainan",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmasKeris,
                                fontWeight = FontWeight.Bold
                            )
                            SettingSwitchRow(
                                label = "Efek Suara Tempur",
                                icon = Icons.AutoMirrored.Filled.VolumeUp,
                                checked = settings.sfxEnabled,
                                tag = "switch_sfx",
                                onToggle = onToggleSfx
                            )
                            SettingSwitchRow(
                                label = "Getar Haptik",
                                icon = Icons.Default.Vibration,
                                checked = settings.hapticsEnabled,
                                tag = "switch_haptics",
                                onToggle = onToggleHaptics
                            )
                            SettingSwitchRow(
                                label = "Tombol Kontrol Besar",
                                icon = Icons.Default.TouchApp,
                                checked = settings.largeButtons,
                                tag = "switch_large_buttons",
                                onToggle = onToggleLargeButtons
                            )
                        }
                    }
                }

                // Right: Local Room Match History
                Surface(
                    color = TempleStoneElevated.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, TempleBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.58f).fillMaxHeight()
                ) {
                    if (records.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.SportsKabaddi,
                                contentDescription = null,
                                tint = EmasKeris.copy(alpha = 0.55f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Belum Ada Riwayat Laga",
                                style = MaterialTheme.typography.titleMedium,
                                color = GadingText
                            )
                            Text(
                                text = "Selesaikan duel Lawan AI atau Turnamen Arcade untuk mencatat skor terbaikmu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GadingMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(records, key = { it.id }) { rec ->
                                MatchRecordRow(rec)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = TempleStoneElevated,
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = GadingMuted
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    icon: ImageVector,
    checked: Boolean,
    tag: String,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = EmasKeris, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = GadingText)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianNight,
                checkedTrackColor = GiokSegara,
                uncheckedThumbColor = GadingMuted,
                uncheckedTrackColor = ObsidianNight
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun MatchRecordRow(rec: MatchRecordEntity) {
    val statusColor = if (rec.playerWon) GiokSegaraBright else MerahDarahBright
    Surface(
        color = ObsidianNight.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, if (rec.arcadeCompleted) EmasKeris else TempleBorder),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (rec.arcadeCompleted) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = EmasKerisBright, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = "${rec.playerFighterName} vs ${rec.opponentLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = GadingText
                    )
                }
                Text(
                    text = "${rec.modeLabel} • ${rec.difficultyLabel} • ${rec.arenaName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GadingMuted
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (rec.playerWon) "MENANG" else "KALAH",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
                Text(
                    text = "${rec.score} poin • ${rec.maxCombo}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmasKeris
                )
            }
        }
    }
}
