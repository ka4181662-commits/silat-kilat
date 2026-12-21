package com.example.game

import androidx.compose.ui.graphics.Color

enum class GameScreen {
    MENU,
    SELECT,
    ARENA,
    MOVES,
    RECORDS
}

enum class GameMode(val label: String) {
    VS_AI("Lawan AI"),
    ARCADE("Turnamen Arcade")
}

enum class Difficulty(
    val label: String,
    val aiAggression: Float,
    val aiBlockChance: Float,
    val aiReactionDelay: Float,
    val scoreMultiplier: Float
) {
    MUDAH("Mudah", 0.36f, 0.16f, 0.58f, 1.0f),
    NORMAL("Normal", 0.60f, 0.34f, 0.34f, 1.4f),
    SULIT("Sulit", 0.84f, 0.52f, 0.18f, 2.0f)
}

enum class FighterId {
    JAKA_GENI,
    RAKA_BAYU,
    SARI_WULAN,
    BIMA_KALA,
    PAK_ORANG_2
}

enum class BodyBuild {
    ATHLETIC,
    AGILE,
    FEMALE_SLIM,
    HEAVY_BRUTE
}

enum class HeadgearType {
    RED_HEADBAND,
    TEAL_UDENG,
    HIGH_PONYTAIL,
    IKET_KEPALA,
    TRUCKER_CAP
}

enum class ArenaId(
    val displayName: String,
    val subtitle: String,
    val accentHex: Long,
    val usesImageBackdrop: Boolean = false
) {
    CANDI_MERAPI("Candi Merapi", "Pelataran Api Vulkanik", 0xFFE85A19, usesImageBackdrop = true),
    PANTAI_SEGARA("Pantai Segara", "Tebing Kabut Samudra", 0xFF24B8A8, usesImageBackdrop = true),
    SAWAH_SENJA("Sawah Senja", "Terasering Padi Emas", 0xFFF59E0B, usesImageBackdrop = false),
    HALAMAN_KOPDES("Halaman Kopdes", "Koperasi Merah Putih", 0xFFEF4444, usesImageBackdrop = true),
    KOTA_MALAM("Kota Malam", "Jalanan Neon Ibu Kota", 0xFF38BDF8, usesImageBackdrop = false),
    ALUN_GERHANA("Alun Gerhana", "Arena Abstrak Mistik", 0xFFC084FC, usesImageBackdrop = false),
    CANDI_BOROBUDUR("Candi Borobudur", "Pelataran Stupa Agung", 0xFFF59E0B, usesImageBackdrop = true)
}

data class MoveSpec(
    val id: String,
    val name: String,
    val inputLabel: String,
    val category: String,
    val description: String,
    val energyCost: Float,
    val damage: Float,
    val reach: Float
)

data class FighterVisualProfile(
    val bodyBuild: BodyBuild,
    val headgear: HeadgearType,
    val skinBase: Color,
    val skinShadow: Color,
    val hairColor: Color,
    val outfitPrimary: Color,
    val outfitSecondary: Color,
    val trimGold: Color,
    val beltColor: Color,
    val pantColor: Color,
    val bootColor: Color,
    val bracerColor: Color,
    val ribbonColor: Color,
    val auraCore: Color,
    val auraGlow: Color,
    val hasBeard: Boolean = false
)

data class FighterSpec(
    val id: FighterId,
    val name: String,
    val title: String,
    val element: String,
    val primaryColor: Color,
    val brightColor: Color,
    val darkColor: Color,
    val statPower: Int,
    val statSpeed: Int,
    val statReach: Int,
    val statSpecial: Int,
    val drawableRes: Int?,
    val visual: FighterVisualProfile,
    val special1Name: String,
    val special2Name: String,
    val ultimateName: String,
    val moves: List<MoveSpec>,
    val walkSpeed: Float,
    val powerScale: Float
)

data class ArcadeStage(
    val stageNumber: Int,
    val title: String,
    val subtitle: String,
    val arenaId: ArenaId,
    val opponentId: FighterId?, // null = rival of selected player
    val difficulty: Difficulty,
    val isBoss: Boolean,
    val bossHpBonus: Float = 0f,
    val eclipseOverlay: Boolean = false
)

enum class ActionType {
    IDLE,
    WALK_FWD,
    WALK_BACK,
    CROUCH,
    JUMP,
    BLOCK,
    PUNCH_1,
    PUNCH_2,
    PUNCH_3,
    KICK,
    LOW_SWEEP,
    AIR_KICK,
    SPECIAL_1,
    SPECIAL_2,
    ULTIMATE,
    HIT_STUN,
    KNOCKDOWN,
    KO,
    VICTORY
}

data class InputState(
    val moveX: Float = 0f,
    val moveY: Float = 0f,
    val blockHeld: Boolean = false,
    val punchQueued: Boolean = false,
    val kickQueued: Boolean = false,
    val special1Queued: Boolean = false,
    val special2Queued: Boolean = false,
    val ultimateQueued: Boolean = false
)

data class FighterState(
    val specId: FighterId,
    val name: String,
    val isPlayer: Boolean,
    val isBoss: Boolean = false,
    val x: Float,
    val y: Float = 0f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facingRight: Boolean,
    val hp: Float,
    val maxHp: Float,
    val delayedHp: Float,
    val energy: Float = 35f,
    val action: ActionType = ActionType.IDLE,
    val actionTimer: Float = 0f,
    val actionDuration: Float = 0f,
    val hitConnected: Boolean = false,
    val comboCount: Int = 0,
    val comboTimer: Float = 0f,
    val comboStep: Int = 0,
    val comboWindowTimer: Float = 0f,
    val stunFlash: Float = 0f,
    val guardFlash: Float = 0f,
    val specialBuffTimer: Float = 0f,
    val cloneTimer: Float = 0f,
    val cloneState: ShadowCloneState? = null,
    val activeSkillBanner: String = "",
    val skillBannerTimer: Float = 0f,
    val ultimateCutinHits: Int = 0,
    val roundsWon: Int = 0,
    val maxComboAchieved: Int = 0
)

data class ShadowCloneState(
    val x: Float,
    val y: Float,
    val facingRight: Boolean,
    val action: ActionType,
    val actionTimer: Float,
    val actionDuration: Float
)

data class Projectile(
    val id: Long,
    val ownerIsPlayer: Boolean,
    val specId: FighterId,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float = 0f,
    val gravity: Float = 0f,
    val isRainDrop: Boolean = false,
    val radius: Float,
    val damage: Float,
    val isBoss: Boolean,
    val age: Float = 0f
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val life: Float,
    val maxLife: Float,
    val color: Color,
    val gravity: Float = 0f
)

data class AfterImage(
    val x: Float,
    val y: Float,
    val facingRight: Boolean,
    val specId: FighterId,
    val action: ActionType,
    val actionTimer: Float,
    val actionDuration: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class SlashEffect(
    val x: Float,
    val y: Float,
    val facingRight: Boolean,
    val color: Color,
    val brightColor: Color,
    val radius: Float,
    val startAngle: Float,
    val sweepAngle: Float,
    val life: Float,
    val maxLife: Float,
    val strokeWidth: Float
)

data class FloatingCallout(
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val scale: Float = 1f,
    val life: Float,
    val maxLife: Float
)

enum class RoundPhase {
    INTRO_ROUND,
    INTRO_FIGHT,
    FIGHTING,
    KO_FREEZE,
    ROUND_OVER,
    MATCH_OVER
}

data class MatchResult(
    val playerWon: Boolean,
    val mode: GameMode,
    val playerFighter: FighterId,
    val opponentFighter: FighterId,
    val opponentLabel: String,
    val difficulty: Difficulty,
    val arenaId: ArenaId,
    val arcadeStage: Int,
    val score: Int,
    val maxCombo: Int,
    val remainingHpPct: Int,
    val elapsedSeconds: Int,
    val arcadeCompleted: Boolean = false
)

enum class CombatSoundEvent {
    LIGHT_HIT,
    HEAVY_HIT,
    BLOCK,
    WHOOSH,
    SPECIAL_FIRE,
    SPECIAL_WIND,
    SPECIAL_LIGHTNING,
    SPECIAL_EARTH,
    ULTIMATE_ROAR,
    ROUND_GONG,
    KO_CHIME
}

data class CombatSnapshot(
    val player: FighterState,
    val opponent: FighterState,
    val projectiles: List<Projectile> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val afterImages: List<AfterImage> = emptyList(),
    val slashes: List<SlashEffect> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val arenaId: ArenaId = ArenaId.CANDI_MERAPI,
    val eclipseOverlay: Boolean = false,
    val roundNumber: Int = 1,
    val roundTimer: Float = 99f,
    val phase: RoundPhase = RoundPhase.INTRO_ROUND,
    val bannerText: String = "RONDE 1",
    val bannerSubtext: String = "",
    val phaseTimer: Float = 0f,
    val hitstopTimer: Float = 0f,
    val screenShake: Float = 0f,
    val flashAlpha: Float = 0f,
    val flashColor: Color = Color.White,
    val ultimateBannerText: String = "",
    val ultimateDimAlpha: Float = 0f,
    val screenEdgeGlowAlpha: Float = 0f,
    val screenEdgeGlowColor: Color = Color(0xFFFF6A1A),
    val cameraZoom: Float = 1f,
    val stageTitle: String = "",
    val matchElapsedSeconds: Float = 0f,
    val isPaused: Boolean = false,
    val pendingResult: MatchResult? = null
)

data class AppSettings(
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val largeButtons: Boolean = false
)
