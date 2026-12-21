package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameScreen
import com.example.ui.ArenaScreen
import com.example.ui.MenuScreen
import com.example.ui.MoveListScreen
import com.example.ui.RecordsScreen
import com.example.ui.SelectScreen
import com.example.ui.theme.SilatKalaTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Immersive full-screen landscape bars for distraction-free fighting gameplay
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            SilatKalaTheme {
                SilatKalaApp()
            }
        }
    }
}

@Composable
fun SilatKalaApp(viewModel: GameViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val selectedFighter by viewModel.selectedFighter.collectAsStateWithLifecycle()
    val selectedArena by viewModel.selectedArena.collectAsStateWithLifecycle()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val moveListFighter by viewModel.moveListFighter.collectAsStateWithLifecycle()
    val combatState by viewModel.combatState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val bestScore by viewModel.bestScore.collectAsStateWithLifecycle()
    val bestCombo by viewModel.bestCombo.collectAsStateWithLifecycle()
    val arcadeClears by viewModel.arcadeClears.collectAsStateWithLifecycle()

    // Proper BackHandler for secondary screens
    BackHandler(enabled = currentScreen != GameScreen.MENU) {
        when (currentScreen) {
            GameScreen.ARENA -> {
                if (combatState.pendingResult != null) {
                    viewModel.navigateTo(GameScreen.MENU)
                } else {
                    viewModel.togglePause()
                }
            }
            GameScreen.SELECT, GameScreen.MOVES, GameScreen.RECORDS -> {
                viewModel.navigateTo(GameScreen.MENU)
            }
            GameScreen.MENU -> Unit
        }
    }

    Crossfade(targetState = currentScreen, label = "screen_crossfade") { screen ->
        when (screen) {
            GameScreen.MENU -> MenuScreen(
                bestScore = bestScore,
                arcadeClears = arcadeClears,
                onStartArcade = { viewModel.openSelect(com.example.game.GameMode.ARCADE) },
                onStartVsAi = { viewModel.openSelect(com.example.game.GameMode.VS_AI) },
                onOpenMoves = { viewModel.navigateTo(GameScreen.MOVES) },
                onOpenRecords = { viewModel.navigateTo(GameScreen.RECORDS) }
            )

            GameScreen.SELECT -> SelectScreen(
                mode = selectedMode,
                selectedFighter = selectedFighter,
                selectedArena = selectedArena,
                selectedDifficulty = selectedDifficulty,
                onSelectFighter = viewModel::selectFighter,
                onSelectArena = viewModel::selectArena,
                onSelectDifficulty = viewModel::selectDifficulty,
                onBack = { viewModel.navigateTo(GameScreen.MENU) },
                onStartFight = viewModel::startFight
            )

            GameScreen.ARENA -> ArenaScreen(
                snapshot = combatState,
                settings = settings,
                onTickFrame = viewModel::tickCombat,
                onJoystickChange = viewModel::updateJoystick,
                onBlockChange = viewModel::setBlockHeld,
                onPunch = viewModel::queuePunch,
                onKick = viewModel::queueKick,
                onSpecial1 = viewModel::queueSpecial1,
                onSpecial2 = viewModel::queueSpecial2,
                onUltimate = viewModel::queueUltimate,
                onTogglePause = viewModel::togglePause,
                onRematch = viewModel::rematch,
                onNextStage = viewModel::nextArcadeStage,
                onExitMenu = { viewModel.navigateTo(GameScreen.MENU) }
            )

            GameScreen.MOVES -> MoveListScreen(
                selectedFighter = moveListFighter,
                onSelectFighter = viewModel::selectMoveListFighter,
                onBack = { viewModel.navigateTo(GameScreen.MENU) }
            )

            GameScreen.RECORDS -> RecordsScreen(
                records = records,
                bestScore = bestScore,
                bestCombo = bestCombo,
                arcadeClears = arcadeClears,
                settings = settings,
                onToggleSfx = viewModel::toggleSfx,
                onToggleHaptics = viewModel::toggleHaptics,
                onToggleLargeButtons = viewModel::toggleLargeButtons,
                onClearRecords = viewModel::clearAllRecords,
                onBack = { viewModel.navigateTo(GameScreen.MENU) }
            )
        }
    }
}
