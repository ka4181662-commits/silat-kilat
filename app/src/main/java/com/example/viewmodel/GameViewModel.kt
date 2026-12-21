package com.example.viewmodel

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.data.MatchRecordEntity
import com.example.data.SilatDatabase
import com.example.game.AppSettings
import com.example.game.ArenaId
import com.example.game.CombatEngine
import com.example.game.CombatSnapshot
import com.example.game.CombatSoundEngine
import com.example.game.Difficulty
import com.example.game.FighterId
import com.example.game.GameMode
import com.example.game.GameScreen
import com.example.game.InputState
import com.example.game.MatchResult
import com.example.game.RosterCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(
        context = application,
        dao = SilatDatabase.getInstance(application).matchRecordDao()
    )
    private val soundEngine = CombatSoundEngine()
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        application.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        application.getSystemService(Vibrator::class.java)
    }

    private val engine = CombatEngine(
        onSound = { event -> soundEngine.play(event) },
        onHaptic = { heavy -> triggerHaptic(heavy) }
    )

    private val _currentScreen = MutableStateFlow(GameScreen.MENU)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    private val _selectedMode = MutableStateFlow(GameMode.ARCADE)
    val selectedMode: StateFlow<GameMode> = _selectedMode.asStateFlow()

    private val _selectedFighter = MutableStateFlow(FighterId.JAKA_GENI)
    val selectedFighter: StateFlow<FighterId> = _selectedFighter.asStateFlow()

    private val _selectedArena = MutableStateFlow(ArenaId.CANDI_MERAPI)
    val selectedArena: StateFlow<ArenaId> = _selectedArena.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.NORMAL)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    private val _arcadeStageIndex = MutableStateFlow(0)
    val arcadeStageIndex: StateFlow<Int> = _arcadeStageIndex.asStateFlow()

    private val _moveListFighter = MutableStateFlow(FighterId.JAKA_GENI)
    val moveListFighter: StateFlow<FighterId> = _moveListFighter.asStateFlow()

    private val _combatState = MutableStateFlow(engine.snapshot)
    val combatState: StateFlow<CombatSnapshot> = _combatState.asStateFlow()

    private val _savedResultHandled = MutableStateFlow(false)

    val settings: StateFlow<AppSettings> = repository.settings
    val records: StateFlow<List<MatchRecordEntity>> = repository.allRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val bestScore: StateFlow<Int?> = repository.bestScore
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val bestCombo: StateFlow<Int?> = repository.bestCombo
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val arcadeClears: StateFlow<Int> = repository.arcadeClears
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Lock-free touch input buffer consumed on every physics frame
    @Volatile
    private var liveMoveX = 0f
    @Volatile
    private var liveMoveY = 0f
    @Volatile
    private var liveBlockHeld = false
    @Volatile
    private var queuedPunch = false
    @Volatile
    private var queuedKick = false
    @Volatile
    private var queuedSpecial1 = false
    @Volatile
    private var queuedSpecial2 = false
    @Volatile
    private var queuedUltimate = false

    init {
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.enabled = s.sfxEnabled
            }
        }
    }

    fun navigateTo(screen: GameScreen) {
        if (screen != GameScreen.ARENA) {
            clearInputs()
        }
        _currentScreen.value = screen
    }

    fun openSelect(mode: GameMode) {
        _selectedMode.value = mode
        _arcadeStageIndex.value = 0
        _currentScreen.value = GameScreen.SELECT
    }

    fun selectFighter(id: FighterId) {
        _selectedFighter.value = id
        _moveListFighter.value = id
    }

    fun selectMoveListFighter(id: FighterId) {
        _moveListFighter.value = id
    }

    fun selectArena(id: ArenaId) {
        _selectedArena.value = id
    }

    fun selectDifficulty(difficulty: Difficulty) {
        _selectedDifficulty.value = difficulty
    }

    fun startFight() {
        clearInputs()
        _savedResultHandled.value = false
        val playerFighter = _selectedFighter.value
        val mode = _selectedMode.value
        val opponentFighter = RosterCatalog.rivalOf(playerFighter)

        if (mode == GameMode.ARCADE) {
            val stage = RosterCatalog.arcadeLadder[_arcadeStageIndex.value.coerceIn(0, RosterCatalog.arcadeLadder.lastIndex)]
            val stageOpponent = stage.opponentId?.takeIf { it != playerFighter } ?: opponentFighter
            engine.startMatch(
                mode = GameMode.ARCADE,
                playerFighter = playerFighter,
                opponentFighter = stageOpponent,
                arenaId = stage.arenaId,
                difficulty = stage.difficulty,
                arcadeStage = stage
            )
        } else {
            engine.startMatch(
                mode = GameMode.VS_AI,
                playerFighter = playerFighter,
                opponentFighter = opponentFighter,
                arenaId = _selectedArena.value,
                difficulty = _selectedDifficulty.value,
                arcadeStage = null
            )
        }
        _combatState.value = engine.snapshot
        _currentScreen.value = GameScreen.ARENA
    }

    fun nextArcadeStage() {
        val next = _arcadeStageIndex.value + 1
        if (next < RosterCatalog.arcadeLadder.size) {
            _arcadeStageIndex.value = next
            startFight()
        } else {
            _arcadeStageIndex.value = 0
            _currentScreen.value = GameScreen.MENU
        }
    }

    fun rematch() {
        startFight()
    }

    fun togglePause() {
        val current = engine.snapshot.isPaused
        engine.setPaused(!current)
        _combatState.value = engine.snapshot
    }

    fun setPaused(paused: Boolean) {
        engine.setPaused(paused)
        _combatState.value = engine.snapshot
    }

    fun updateJoystick(x: Float, y: Float) {
        liveMoveX = x.coerceIn(-1f, 1f)
        liveMoveY = y.coerceIn(-1f, 1f)
    }

    fun setBlockHeld(held: Boolean) {
        liveBlockHeld = held
    }

    fun queuePunch() {
        queuedPunch = true
    }

    fun queueKick() {
        queuedKick = true
    }

    fun queueSpecial1() {
        queuedSpecial1 = true
    }

    fun queueSpecial2() {
        queuedSpecial2 = true
    }

    fun queueUltimate() {
        queuedUltimate = true
    }

    fun tickCombat(dt: Float) {
        val input = InputState(
            moveX = liveMoveX,
            moveY = liveMoveY,
            blockHeld = liveBlockHeld,
            punchQueued = queuedPunch,
            kickQueued = queuedKick,
            special1Queued = queuedSpecial1,
            special2Queued = queuedSpecial2,
            ultimateQueued = queuedUltimate
        )
        queuedPunch = false
        queuedKick = false
        queuedSpecial1 = false
        queuedSpecial2 = false
        queuedUltimate = false

        val snap = engine.step(dt, input)
        _combatState.value = snap

        val result = snap.pendingResult
        if (result != null && !_savedResultHandled.value) {
            _savedResultHandled.value = true
            persistResult(result)
        }
    }

    private fun persistResult(result: MatchResult) {
        viewModelScope.launch {
            repository.insertRecord(
                MatchRecordEntity(
                    modeLabel = if (result.mode == GameMode.ARCADE) "Arcade (${if (result.arcadeStage == RosterCatalog.arcadeLadder.size) "Bos" else "Babak ${result.arcadeStage}"})" else "Lawan AI",
                    playerFighterName = RosterCatalog.specFor(result.playerFighter).name,
                    opponentLabel = result.opponentLabel,
                    difficultyLabel = result.difficulty.label,
                    arenaName = result.arenaId.displayName,
                    playerWon = result.playerWon,
                    arcadeCompleted = result.arcadeCompleted,
                    score = result.score,
                    maxCombo = result.maxCombo,
                    remainingHpPct = result.remainingHpPct,
                    elapsedSeconds = result.elapsedSeconds
                )
            )
        }
    }

    fun toggleSfx() {
        val cur = settings.value
        repository.updateSettings(cur.copy(sfxEnabled = !cur.sfxEnabled))
    }

    fun toggleHaptics() {
        val cur = settings.value
        repository.updateSettings(cur.copy(hapticsEnabled = !cur.hapticsEnabled))
    }

    fun toggleLargeButtons() {
        val cur = settings.value
        repository.updateSettings(cur.copy(largeButtons = !cur.largeButtons))
    }

    fun clearAllRecords() {
        viewModelScope.launch {
            repository.clearAllRecords()
        }
    }

    private fun clearInputs() {
        liveMoveX = 0f
        liveMoveY = 0f
        liveBlockHeld = false
        queuedPunch = false
        queuedKick = false
        queuedSpecial1 = false
        queuedSpecial2 = false
        queuedUltimate = false
    }

    private fun triggerHaptic(heavy: Boolean) {
        if (!settings.value.hapticsEnabled) return
        val v = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(
                    VibrationEffect.createOneShot(
                        if (heavy) 55L else 22L,
                        if (heavy) 210 else 110
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(if (heavy) 55L else 22L)
            }
        }
    }
}
