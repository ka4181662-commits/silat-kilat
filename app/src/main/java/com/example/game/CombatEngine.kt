package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BaraMerapiBright
import com.example.ui.theme.EmasKerisBright
import com.example.ui.theme.GiokSegaraBright
import com.example.ui.theme.MerahDarahBright
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

class CombatEngine(
    private val onSound: (CombatSoundEvent) -> Unit,
    private val onHaptic: (heavy: Boolean) -> Unit
) {
    private val minWorldX = 72f
    private val maxWorldX = 928f
    private val gravity = 1980f
    private val jumpVelocity = 795f
    private val maxRoundTime = 99f

    private var mode: GameMode = GameMode.VS_AI
    private var difficulty: Difficulty = Difficulty.NORMAL
    private var arenaId: ArenaId = ArenaId.CANDI_MERAPI
    private var arcadeStage: ArcadeStage? = null
    private var nextProjectileId = 1L

    // Edge-triggered jump latches & landing cooldowns prevent bouncing when holding joystick up
    private var playerWasUp = false
    private var opponentWasUp = false
    private var playerLandCooldown = 0f
    private var opponentLandCooldown = 0f

    private var aiDecisionTimer = 0.25f
    private var aiCurrentIntent = AiIntent.APPROACH
    private var ambientTimer = 0f

    // Delayed motion buffers so Pak Orang 2's shadow clone faithfully mirrors every movement & attack
    private val playerCloneHistory = ArrayDeque<ShadowCloneState>()
    private val opponentCloneHistory = ArrayDeque<ShadowCloneState>()
    private var playerRainTimer = 0f
    private var opponentRainTimer = 0f

    private enum class AiIntent {
        APPROACH,
        RETREAT,
        BLOCK,
        STRIKE_COMBO,
        KICK,
        SPECIAL_1,
        SPECIAL_2,
        JUMP_ATTACK,
        ULTIMATE
    }

    var snapshot: CombatSnapshot = createDefaultSnapshot()
        private set

    private val baseFighterHp = 180f

    private fun createDefaultSnapshot(): CombatSnapshot {
        return CombatSnapshot(
            player = createFighter(FighterId.JAKA_GENI, true, false, 240f, true, baseFighterHp),
            opponent = createFighter(FighterId.RAKA_BAYU, false, false, 760f, false, baseFighterHp)
        )
    }

    private fun createFighter(
        specId: FighterId,
        isPlayer: Boolean,
        isBoss: Boolean,
        startX: Float,
        facingRight: Boolean,
        maxHp: Float
    ): FighterState {
        val spec = RosterCatalog.specFor(specId)
        val displayName = if (isBoss) "${spec.name} (Murka)" else spec.name
        return FighterState(
            specId = specId,
            name = displayName,
            isPlayer = isPlayer,
            isBoss = isBoss,
            x = startX,
            y = 0f,
            facingRight = facingRight,
            hp = maxHp,
            maxHp = maxHp,
            delayedHp = maxHp,
            energy = if (isBoss) 45f else 35f
        )
    }

    fun startMatch(
        mode: GameMode,
        playerFighter: FighterId,
        opponentFighter: FighterId,
        arenaId: ArenaId,
        difficulty: Difficulty,
        arcadeStage: ArcadeStage? = null
    ) {
        this.mode = mode
        this.difficulty = arcadeStage?.difficulty ?: difficulty
        this.arenaId = arcadeStage?.arenaId ?: arenaId
        this.arcadeStage = arcadeStage
        this.aiDecisionTimer = 0.35f
        this.playerWasUp = false
        this.opponentWasUp = false
        this.playerLandCooldown = 0f
        this.opponentLandCooldown = 0f
        this.playerCloneHistory.clear()
        this.opponentCloneHistory.clear()
        this.playerRainTimer = 0f
        this.opponentRainTimer = 0f

        val opponentMaxHp = baseFighterHp + (arcadeStage?.bossHpBonus ?: 0f) * 1.6f
        val stageLabel = when {
            arcadeStage != null -> "${arcadeStage.title} • ${arcadeStage.subtitle}"
            else -> "${mode.label} • ${this.difficulty.label}"
        }

        snapshot = CombatSnapshot(
            player = createFighter(playerFighter, true, false, 240f, true, baseFighterHp),
            opponent = createFighter(opponentFighter, false, arcadeStage?.isBoss == true, 760f, false, opponentMaxHp),
            arenaId = this.arenaId,
            eclipseOverlay = arcadeStage?.eclipseOverlay == true,
            roundNumber = 1,
            roundTimer = maxRoundTime,
            phase = RoundPhase.INTRO_ROUND,
            bannerText = "RONDE 1",
            bannerSubtext = if (arcadeStage?.isBoss == true) "BOS • ${arcadeStage.subtitle.uppercase()}" else this.arenaId.displayName.uppercase(),
            phaseTimer = 1.2f,
            stageTitle = stageLabel,
            matchElapsedSeconds = 0f,
            isPaused = false,
            pendingResult = null
        )
        onSound(CombatSoundEvent.ROUND_GONG)
    }

    fun setPaused(paused: Boolean) {
        snapshot = snapshot.copy(isPaused = paused)
    }

    private fun startNextRound() {
        val prevP = snapshot.player
        val prevO = snapshot.opponent
        val nextRound = snapshot.roundNumber + 1
        snapshot = snapshot.copy(
            player = createFighter(prevP.specId, true, false, 240f, true, prevP.maxHp).copy(
                roundsWon = prevP.roundsWon,
                maxComboAchieved = prevP.maxComboAchieved,
                energy = (prevP.energy * 0.55f).coerceAtLeast(30f)
            ),
            opponent = createFighter(prevO.specId, false, prevO.isBoss, 760f, false, prevO.maxHp).copy(
                roundsWon = prevO.roundsWon,
                maxComboAchieved = prevO.maxComboAchieved,
                energy = (prevO.energy * 0.55f).coerceAtLeast(if (prevO.isBoss) 45f else 30f)
            ),
            projectiles = emptyList(),
            afterImages = emptyList(),
            slashes = emptyList(),
            callouts = emptyList(),
            roundNumber = nextRound,
            roundTimer = maxRoundTime,
            phase = RoundPhase.INTRO_ROUND,
            bannerText = "RONDE $nextRound",
            bannerSubtext = if (nextRound == 3) "RONDE PENENTU!" else arenaId.displayName.uppercase(),
            phaseTimer = 1.15f,
            hitstopTimer = 0f,
            ultimateDimAlpha = 0f,
            ultimateBannerText = "",
            cameraZoom = 1f
        )
        playerWasUp = false
        opponentWasUp = false
        playerLandCooldown = 0f
        opponentLandCooldown = 0f
        playerCloneHistory.clear()
        opponentCloneHistory.clear()
        playerRainTimer = 0f
        opponentRainTimer = 0f
        onSound(CombatSoundEvent.ROUND_GONG)
    }

    fun step(rawDt: Float, playerInput: InputState): CombatSnapshot {
        val s = snapshot
        if (s.isPaused || s.phase == RoundPhase.MATCH_OVER) return s
        val dt = rawDt.coerceIn(0.001f, 0.045f)

        val shake = max(0f, s.screenShake - dt * 42f)
        val flash = max(0f, s.flashAlpha - dt * 3.8f)
        val ultDimTarget = if (s.player.action == ActionType.ULTIMATE || s.opponent.action == ActionType.ULTIMATE) 0.72f else 0f
        val ultDim = s.ultimateDimAlpha + (ultDimTarget - s.ultimateDimAlpha) * min(1f, dt * 9f)
        val pEdge = s.player.action == ActionType.ULTIMATE || s.player.action == ActionType.SPECIAL_2 || s.player.specialBuffTimer > 0f || s.player.cloneTimer > 0f
        val oEdge = s.opponent.action == ActionType.ULTIMATE || s.opponent.action == ActionType.SPECIAL_2 || s.opponent.specialBuffTimer > 0f || s.opponent.cloneTimer > 0f
        val edgeTarget = when {
            s.player.action == ActionType.ULTIMATE || s.opponent.action == ActionType.ULTIMATE -> 0.88f
            s.player.action == ActionType.SPECIAL_2 || s.opponent.action == ActionType.SPECIAL_2 -> 0.72f
            s.player.specialBuffTimer > 0f || s.opponent.specialBuffTimer > 0f -> 0.36f
            s.player.cloneTimer > 0f || s.opponent.cloneTimer > 0f -> 0.28f
            else -> 0f
        }
        val edgeGlowAlpha = s.screenEdgeGlowAlpha + (edgeTarget - s.screenEdgeGlowAlpha) * min(1f, dt * 8f)
        val edgeGlowColor = when {
            s.player.action == ActionType.ULTIMATE && s.player.specId == FighterId.JAKA_GENI -> Color(0xFF38BDF8)
            s.opponent.action == ActionType.ULTIMATE && s.opponent.specId == FighterId.JAKA_GENI -> Color(0xFF38BDF8)
            s.player.action == ActionType.ULTIMATE && s.player.specId == FighterId.PAK_ORANG_2 -> Color(0xFF60A5FA)
            s.opponent.action == ActionType.ULTIMATE && s.opponent.specId == FighterId.PAK_ORANG_2 -> Color(0xFF60A5FA)
            (s.player.cloneTimer > 0f && s.player.specId == FighterId.PAK_ORANG_2) ||
                (s.opponent.cloneTimer > 0f && s.opponent.specId == FighterId.PAK_ORANG_2) -> Color(0xFF60A5FA)
            pEdge || oEdge -> BaraMerapiBright
            else -> s.screenEdgeGlowColor
        }
        val zoomTarget = if (s.player.action == ActionType.ULTIMATE || s.opponent.action == ActionType.ULTIMATE) 1.09f
        else if (s.phase == RoundPhase.KO_FREEZE) 1.12f else 1f
        val zoom = s.cameraZoom + (zoomTarget - s.cameraZoom) * min(1f, dt * 6f)

        var particles = updateParticles(s.particles, dt)
        val afterImages = s.afterImages.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else it.copy(life = nl)
        }
        val slashes = s.slashes.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else it.copy(life = nl)
        }
        val callouts = s.callouts.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else it.copy(life = nl, y = it.y + dt * 52f)
        }

        // Theme-matched ambient particles
        ambientTimer -= dt
        if (ambientTimer <= 0f && particles.size < 85) {
            ambientTimer = 0.09f
            val color = when {
                s.eclipseOverlay || s.arenaId == ArenaId.ALUN_GERHANA -> if (Random.nextBoolean()) Color(0xFFC084FC) else EmasKerisBright
                s.arenaId == ArenaId.CANDI_MERAPI -> if (Random.nextBoolean()) BaraMerapiBright else EmasKerisBright
                s.arenaId == ArenaId.PANTAI_SEGARA -> Color(0xFF8EF0E4)
                s.arenaId == ArenaId.SAWAH_SENJA -> Color(0xFFFDE68A)
                s.arenaId == ArenaId.HALAMAN_KOPDES -> Color(0xFFFFD8A8)
                s.arenaId == ArenaId.CANDI_BOROBUDUR -> if (Random.nextBoolean()) Color(0xFFFDE68A) else Color(0xFFFDBA74)
                else -> if (Random.nextBoolean()) Color(0xFF38BDF8) else Color(0xFFF472B6)
            }
            particles = particles + Particle(
                x = Random.nextFloat() * 1000f,
                y = if (s.arenaId == ArenaId.CANDI_MERAPI) 15f + Random.nextFloat() * 110f else 80f + Random.nextFloat() * 280f,
                vx = if (s.arenaId == ArenaId.SAWAH_SENJA) -40f - Random.nextFloat() * 25f else (Random.nextFloat() - 0.5f) * 35f,
                vy = if (s.arenaId == ArenaId.CANDI_MERAPI) 45f + Random.nextFloat() * 50f else 10f + Random.nextFloat() * 22f,
                size = 2.4f + Random.nextFloat() * 3.8f,
                life = 1.6f + Random.nextFloat() * 1.4f,
                maxLife = 3.0f,
                color = color
            )
        }

        if (s.hitstopTimer > 0f) {
            snapshot = s.copy(
                hitstopTimer = max(0f, s.hitstopTimer - dt),
                screenShake = shake,
                flashAlpha = flash,
                particles = particles,
                afterImages = afterImages,
                slashes = slashes,
                callouts = callouts,
                cameraZoom = zoom,
                ultimateDimAlpha = ultDim,
                screenEdgeGlowAlpha = edgeGlowAlpha,
                screenEdgeGlowColor = edgeGlowColor
            )
            return snapshot
        }

        var phase = s.phase
        var phaseTimer = s.phaseTimer - dt
        var bannerText = s.bannerText
        var bannerSubtext = s.bannerSubtext
        var roundTimer = s.roundTimer
        var matchElapsed = s.matchElapsedSeconds
        var player = s.player
        var opponent = s.opponent
        val projectiles = s.projectiles
        val mutableParticles = particles.toMutableList()
        val mutableAfter = afterImages.toMutableList()
        val mutableSlashes = slashes.toMutableList()
        val mutableCallouts = callouts.toMutableList()
        var newHitstop = 0f
        var newShake = shake
        var newFlash = flash
        var newFlashColor = s.flashColor
        var ultBanner = s.ultimateBannerText

        if (phase != RoundPhase.FIGHTING) {
            player = tickDelayedHp(player, dt)
            opponent = tickDelayedHp(opponent, dt)
            if (phase == RoundPhase.INTRO_ROUND && phaseTimer <= 0f) {
                phase = RoundPhase.INTRO_FIGHT
                bannerText = "TARUNG!"
                bannerSubtext = ""
                phaseTimer = 0.7f
            } else if (phase == RoundPhase.INTRO_FIGHT && phaseTimer <= 0f) {
                phase = RoundPhase.FIGHTING
                bannerText = ""
                bannerSubtext = ""
            } else if (phase == RoundPhase.KO_FREEZE && phaseTimer <= 0f) {
                phase = RoundPhase.ROUND_OVER
                phaseTimer = 1.85f
                val playerWonRound = opponent.hp <= player.hp
                if (playerWonRound) {
                    player = player.copy(roundsWon = player.roundsWon + 1, action = ActionType.VICTORY)
                    opponent = opponent.copy(action = ActionType.KO)
                    bannerText = if (player.roundsWon >= 2) "KEMENANGAN!" else "MENANG RONDE"
                    bannerSubtext = player.name.uppercase()
                } else {
                    opponent = opponent.copy(roundsWon = opponent.roundsWon + 1, action = ActionType.VICTORY)
                    player = player.copy(action = ActionType.KO)
                    bannerText = if (opponent.roundsWon >= 2) "TERKALAHKAN" else "KALAH RONDE"
                    bannerSubtext = opponent.name.uppercase()
                }
            } else if (phase == RoundPhase.ROUND_OVER && phaseTimer <= 0f) {
                if (player.roundsWon >= 2 || opponent.roundsWon >= 2) {
                    val pWon = player.roundsWon >= 2
                    val remainingPct = ((player.hp / player.maxHp) * 100f).toInt().coerceIn(0, 100)
                    val score = computeScore(
                        pWon,
                        player.maxComboAchieved,
                        remainingPct,
                        matchElapsed,
                        difficulty,
                        arcadeStage?.isBoss == true
                    )
                    val result = MatchResult(
                        playerWon = pWon,
                        mode = mode,
                        playerFighter = player.specId,
                        opponentFighter = opponent.specId,
                        opponentLabel = opponent.name,
                        difficulty = difficulty,
                        arenaId = arenaId,
                        arcadeStage = arcadeStage?.stageNumber ?: 0,
                        score = score,
                        maxCombo = player.maxComboAchieved,
                        remainingHpPct = remainingPct,
                        elapsedSeconds = matchElapsed.toInt().coerceAtLeast(1),
                        arcadeCompleted = pWon && mode == GameMode.ARCADE && arcadeStage?.stageNumber == RosterCatalog.arcadeLadder.size
                    )
                    phase = RoundPhase.MATCH_OVER
                    snapshot = s.copy(
                        player = player,
                        opponent = opponent,
                        phase = phase,
                        bannerText = bannerText,
                        bannerSubtext = bannerSubtext,
                        particles = mutableParticles,
                        afterImages = mutableAfter,
                        slashes = mutableSlashes,
                        callouts = mutableCallouts,
                        screenShake = newShake,
                        flashAlpha = newFlash,
                        cameraZoom = zoom,
                        ultimateDimAlpha = ultDim,
                        pendingResult = result
                    )
                    return snapshot
                } else {
                    startNextRound()
                    return snapshot
                }
            }

            snapshot = s.copy(
                player = player,
                opponent = opponent,
                phase = phase,
                phaseTimer = phaseTimer,
                bannerText = bannerText,
                bannerSubtext = bannerSubtext,
                particles = mutableParticles,
                afterImages = mutableAfter,
                slashes = mutableSlashes,
                callouts = mutableCallouts,
                screenShake = newShake,
                flashAlpha = newFlash,
                cameraZoom = zoom,
                ultimateDimAlpha = ultDim,
                screenEdgeGlowAlpha = edgeGlowAlpha,
                screenEdgeGlowColor = edgeGlowColor
            )
            return snapshot
        }

        // ACTIVE FIGHTING TICK
        matchElapsed += dt
        roundTimer = max(0f, roundTimer - dt)

        val aiInput = computeAiInput(opponent, player, projectiles, dt)

        if (canTurn(player.action)) {
            player = player.copy(facingRight = player.x <= opponent.x)
        }
        if (canTurn(opponent.action)) {
            opponent = opponent.copy(facingRight = opponent.x <= player.x)
        }

        val pResult = updateFighter(player, opponent, playerInput, dt, mutableParticles, mutableAfter, mutableSlashes)
        player = pResult.fighter
        val newProjList = projectiles.toMutableList()
        newProjList.addAll(pResult.spawnedProjectiles)
        pResult.bannerOverride?.let { ultBanner = it }
        newShake = max(newShake, pResult.shakeBoost)
        if (pResult.flashAlpha > newFlash) {
            newFlash = pResult.flashAlpha
            newFlashColor = pResult.flashColor
        }

        val oResult = updateFighter(opponent, player, aiInput, dt, mutableParticles, mutableAfter, mutableSlashes)
        opponent = oResult.fighter
        newProjList.addAll(oResult.spawnedProjectiles)
        oResult.bannerOverride?.let { ultBanner = it }
        newShake = max(newShake, oResult.shakeBoost)
        if (oResult.flashAlpha > newFlash) {
            newFlash = oResult.flashAlpha
            newFlashColor = oResult.flashColor
        }

        if (player.action != ActionType.ULTIMATE && opponent.action != ActionType.ULTIMATE) {
            ultBanner = ""
        }

        val minSep = 84f
        val dx = opponent.x - player.x
        if (abs(dx) < minSep && abs(player.y - opponent.y) < 92f) {
            val push = (minSep - abs(dx)) * 0.5f
            val dir = if (dx >= 0f) 1f else -1f
            player = player.copy(x = (player.x - dir * push).coerceIn(minWorldX, maxWorldX))
            opponent = opponent.copy(x = (opponent.x + dir * push).coerceIn(minWorldX, maxWorldX))
        }

        val pAttack = resolveMeleeHit(player, opponent, mutableParticles, mutableSlashes, mutableCallouts)
        player = pAttack.attacker
        opponent = pAttack.defender
        newHitstop = max(newHitstop, pAttack.hitstop)
        newShake = max(newShake, pAttack.shake)
        if (pAttack.flashAlpha > newFlash) {
            newFlash = pAttack.flashAlpha
            newFlashColor = pAttack.flashColor
        }

        val oAttack = resolveMeleeHit(opponent, player, mutableParticles, mutableSlashes, mutableCallouts)
        opponent = oAttack.attacker
        player = oAttack.defender
        newHitstop = max(newHitstop, oAttack.hitstop)
        newShake = max(newShake, oAttack.shake)
        if (oAttack.flashAlpha > newFlash) {
            newFlash = oAttack.flashAlpha
            newFlashColor = oAttack.flashColor
        }

        val survivingProjectiles = mutableListOf<Projectile>()
        for (proj in newProjList) {
            val nx = proj.x + proj.vx * dt
            val nvy = proj.vy - proj.gravity * dt
            val ny = proj.y + proj.vy * dt
            val nAge = proj.age + dt
            if (nx < -80f || nx > 1080f || nAge > 2.8f) continue

            // Falling nasi bungkus packet hits the floor and bursts into rice/paper confetti
            if (proj.isRainDrop && ny <= 10f) {
                spawnImpactParticles(mutableParticles, nx, 12f, Color(0xFFF8FAFC), 6, 175f)
                spawnImpactParticles(mutableParticles, nx, 12f, Color(0xFFFACC15), 3, 130f)
                continue
            }

            if (Random.nextFloat() < (if (proj.isRainDrop) 0.42f else 0.7f)) {
                val pSpec = RosterCatalog.specFor(proj.specId)
                mutableParticles.add(
                    Particle(
                        x = nx + (Random.nextFloat() - 0.5f) * 16f,
                        y = ny + (Random.nextFloat() - 0.5f) * 20f,
                        vx = -proj.vx * 0.14f,
                        vy = if (proj.isRainDrop) 65f else (Random.nextFloat() - 0.5f) * 65f,
                        size = if (proj.isRainDrop) 3.4f + Random.nextFloat() * 3.2f else 4f + Random.nextFloat() * 5f,
                        life = 0.22f,
                        maxLife = 0.22f,
                        color = if (proj.isBoss) MerahDarahBright else if (proj.isRainDrop) Color(0xFFE0F2FE) else pSpec.brightColor
                    )
                )
            }

            val target = if (proj.ownerIsPlayer) opponent else player
            val targetHitY = target.y + 92f
            val hitX = abs(nx - target.x) < (proj.radius + (if (proj.isRainDrop) 46f else 42f))
            val hitY = abs(ny - targetHitY) < (if (proj.isRainDrop) 98f else 96f) && (proj.isRainDrop || target.action != ActionType.KNOCKDOWN)

            if (hitX && hitY) {
                val owner = if (proj.ownerIsPlayer) player else opponent
                val label = when (proj.specId) {
                    FighterId.JAKA_GENI -> "MEME!"
                    FighterId.RAKA_BAYU -> "ANGIN!"
                    FighterId.SARI_WULAN -> "PETIR!"
                    FighterId.BIMA_KALA -> "BATU!"
                    FighterId.PAK_ORANG_2 -> if (proj.isRainDrop) "HUJAN!" else "BUNGKUS!"
                }
                val projRes = applyHitToTarget(
                    attacker = owner,
                    defender = target,
                    damage = proj.damage,
                    isLow = proj.specId == FighterId.BIMA_KALA,
                    isHeavy = !proj.isRainDrop,
                    knockback = if (proj.isRainDrop) (if (target.x >= owner.x) 75f else -75f) else if (proj.vx > 0f) 250f else -250f,
                    particles = mutableParticles,
                    slashes = mutableSlashes,
                    callouts = mutableCallouts,
                    label = label
                )
                if (proj.isRainDrop) {
                    spawnImpactParticles(mutableParticles, nx, ny, Color(0xFFF8FAFC), 9, 220f)
                }
                if (proj.ownerIsPlayer) {
                    player = projRes.attacker
                    opponent = projRes.defender
                } else {
                    opponent = projRes.attacker
                    player = projRes.defender
                }
                newHitstop = max(newHitstop, if (proj.isRainDrop) 0.018f else projRes.hitstop)
                newShake = max(newShake, if (proj.isRainDrop) 7.5f else projRes.shake)
                if (projRes.flashAlpha > newFlash) {
                    newFlash = projRes.flashAlpha
                    newFlashColor = projRes.flashColor
                }
            } else {
                survivingProjectiles.add(proj.copy(x = nx, y = ny, vy = nvy, age = nAge))
            }
        }

        if (player.hp <= 0f || opponent.hp <= 0f || roundTimer <= 0f) {
            phase = RoundPhase.KO_FREEZE
            phaseTimer = 1.15f
            newHitstop = 0.14f
            newShake = 20f
            newFlash = 0.45f
            newFlashColor = EmasKerisBright
            bannerText = if (roundTimer <= 0f) "WAKTU HABIS" else "K.O.!"
            bannerSubtext = ""
            onSound(CombatSoundEvent.KO_CHIME)
            onHaptic(true)
        }

        snapshot = s.copy(
            player = player,
            opponent = opponent,
            projectiles = survivingProjectiles,
            particles = mutableParticles,
            afterImages = mutableAfter,
            slashes = mutableSlashes,
            callouts = mutableCallouts,
            roundTimer = roundTimer,
            phase = phase,
            phaseTimer = phaseTimer,
            bannerText = bannerText,
            bannerSubtext = bannerSubtext,
            hitstopTimer = newHitstop,
            screenShake = newShake,
            flashAlpha = newFlash,
            flashColor = newFlashColor,
            ultimateBannerText = ultBanner,
            ultimateDimAlpha = ultDim,
            screenEdgeGlowAlpha = edgeGlowAlpha,
            screenEdgeGlowColor = edgeGlowColor,
            cameraZoom = zoom,
            matchElapsedSeconds = matchElapsed
        )
        return snapshot
    }

    private fun canTurn(action: ActionType): Boolean =
        action == ActionType.IDLE || action == ActionType.WALK_FWD || action == ActionType.WALK_BACK || action == ActionType.CROUCH || action == ActionType.BLOCK

    private data class FighterUpdateResult(
        val fighter: FighterState,
        val spawnedProjectiles: List<Projectile> = emptyList(),
        val bannerOverride: String? = null,
        val shakeBoost: Float = 0f,
        val flashAlpha: Float = 0f,
        val flashColor: Color = Color.White
    )

    private fun specialSoundFor(id: FighterId): CombatSoundEvent = when (id) {
        FighterId.JAKA_GENI -> CombatSoundEvent.SPECIAL_FIRE
        FighterId.RAKA_BAYU -> CombatSoundEvent.SPECIAL_WIND
        FighterId.SARI_WULAN -> CombatSoundEvent.SPECIAL_LIGHTNING
        FighterId.BIMA_KALA -> CombatSoundEvent.SPECIAL_EARTH
        FighterId.PAK_ORANG_2 -> CombatSoundEvent.SPECIAL_WIND
    }

    private fun updateFighter(
        fRaw: FighterState,
        other: FighterState,
        input: InputState,
        dt: Float,
        particles: MutableList<Particle>,
        afterImages: MutableList<AfterImage>,
        slashes: MutableList<SlashEffect>
    ): FighterUpdateResult {
        var f = tickDelayedHp(fRaw, dt)
        val spec = RosterCatalog.specFor(f.specId)
        val dirSign = if (f.facingRight) 1f else -1f

        val newBuffTimer = max(0f, f.specialBuffTimer - dt)
        val prevCloneTimer = f.cloneTimer
        val newCloneTimer = max(0f, f.cloneTimer - dt)
        val newBannerTimer = max(0f, f.skillBannerTimer - dt)
        f = f.copy(
            stunFlash = max(0f, f.stunFlash - dt * 5f),
            guardFlash = max(0f, f.guardFlash - dt * 5f),
            specialBuffTimer = newBuffTimer,
            cloneTimer = newCloneTimer,
            skillBannerTimer = newBannerTimer,
            comboWindowTimer = max(0f, f.comboWindowTimer - dt),
            comboTimer = max(0f, f.comboTimer - dt),
            energy = min(100f, f.energy + dt * (if (f.isBoss) 6.5f else 4.2f))
        )
        if (prevCloneTimer > 0f && newCloneTimer <= 0f) {
            f.cloneState?.let { cs ->
                spawnImpactParticles(particles, cs.x, cs.y + 88f, Color(0xFF60A5FA), 12, 210f)
            }
            f = f.copy(cloneState = null)
        }
        if (newBannerTimer <= 0f && newBuffTimer <= 0f && newCloneTimer <= 0f && f.action != ActionType.SPECIAL_1 && f.action != ActionType.SPECIAL_2 && f.action != ActionType.ULTIMATE && f.activeSkillBanner.isNotEmpty()) {
            f = f.copy(activeSkillBanner = "")
        }
        if (f.comboTimer <= 0f && f.comboCount > 0) {
            f = f.copy(comboCount = 0)
        }
        if (f.comboWindowTimer <= 0f && f.action == ActionType.IDLE) {
            f = f.copy(comboStep = 0)
        }

        if (f.isPlayer) {
            playerLandCooldown = max(0f, playerLandCooldown - dt)
        } else {
            opponentLandCooldown = max(0f, opponentLandCooldown - dt)
        }

        if (f.y > 0f || f.vy > 0f) {
            var ny = f.y + f.vy * dt
            var nvy = f.vy - gravity * dt
            if (ny <= 0f) {
                ny = 0f
                nvy = 0f
                // Clean grounded landing: zero bounce, short landing lock, subtle foot dust puff
                if (f.isPlayer) {
                    playerLandCooldown = 0.22f
                } else {
                    opponentLandCooldown = 0.24f
                }
                if (f.action == ActionType.JUMP || f.action == ActionType.AIR_KICK) {
                    f = f.copy(
                        action = ActionType.IDLE,
                        actionTimer = 0f,
                        hitConnected = false,
                        vx = f.vx * 0.22f
                    )
                    repeat(5) { idx ->
                        val spread = (idx - 2) * 34f + (Random.nextFloat() - 0.5f) * 18f
                        particles.add(
                            Particle(
                                x = f.x + spread * 0.25f,
                                y = 6f,
                                vx = spread,
                                vy = 26f + Random.nextFloat() * 34f,
                                size = 4f + Random.nextFloat() * 3f,
                                life = 0.28f,
                                maxLife = 0.28f,
                                color = Color(0xFFD6C2A8).copy(alpha = 0.7f),
                                gravity = 80f
                            )
                        )
                    }
                }
            }
            f = f.copy(y = ny, vy = nvy)
        }

        val spawnedProjs = mutableListOf<Projectile>()
        var ultBanner: String? = null
        var shakeBoost = 0f
        var flashAlpha = 0f
        var flashColor = Color.White

        if (isBusyAction(f.action)) {
            val nt = f.actionTimer + dt
            f = f.copy(actionTimer = nt)

            when (f.action) {
                ActionType.SPECIAL_1 -> {
                    if (!f.hitConnected && nt >= 0.19f) {
                        f = f.copy(hitConnected = true)
                        val speed = when (f.specId) {
                            FighterId.SARI_WULAN -> 840f
                            FighterId.RAKA_BAYU -> 720f
                            FighterId.JAKA_GENI -> 640f
                            FighterId.BIMA_KALA -> 540f
                            FighterId.PAK_ORANG_2 -> 690f
                        }
                        val projY = if (f.specId == FighterId.BIMA_KALA) 48f + f.y else 112f + f.y
                        val projR = when (f.specId) {
                            FighterId.BIMA_KALA -> 38f
                            FighterId.JAKA_GENI -> 34f
                            FighterId.PAK_ORANG_2 -> 32f
                            else -> 28f
                        }
                        spawnedProjs.add(
                            Projectile(
                                id = nextProjectileId++,
                                ownerIsPlayer = f.isPlayer,
                                specId = f.specId,
                                x = f.x + dirSign * 68f,
                                y = projY,
                                vx = dirSign * speed,
                                radius = projR,
                                damage = (if (f.specId == FighterId.BIMA_KALA) 16f else 14f) * (if (f.isBoss) 1.15f else 1f),
                                isBoss = f.isBoss
                            )
                        )
                        // If Pak Orang 2's shadow clone is active, the clone throws a mirrored second nasi bungkus!
                        if (f.specId == FighterId.PAK_ORANG_2 && f.cloneTimer > 0f && f.cloneState != null) {
                            val cs = f.cloneState
                            spawnedProjs.add(
                                Projectile(
                                    id = nextProjectileId++,
                                    ownerIsPlayer = f.isPlayer,
                                    specId = f.specId,
                                    x = cs.x + dirSign * 56f,
                                    y = cs.y + 132f,
                                    vx = dirSign * (speed * 0.92f),
                                    radius = projR * 0.88f,
                                    damage = 8.5f,
                                    isBoss = f.isBoss
                                )
                            )
                        }
                        onSound(specialSoundFor(f.specId))
                        shakeBoost = 7f
                    }
                }
                ActionType.SPECIAL_2 -> {
                    if (f.specId == FighterId.PAK_ORANG_2) {
                        // Smooth split-step hop as Pak Orang 2 splits into 2 with a shadow clone
                        if (nt < 0.28f) {
                            f = f.copy(vx = -dirSign * 145f)
                        } else {
                            f = f.copy(vx = f.vx * 0.72f)
                        }
                        if (Random.nextFloat() < 0.55f) {
                            particles.add(
                                Particle(
                                    x = f.x + (Random.nextFloat() - 0.5f) * 68f,
                                    y = f.y + 40f + Random.nextFloat() * 110f,
                                    vx = -dirSign * (40f + Random.nextFloat() * 80f),
                                    vy = 20f + Random.nextFloat() * 80f,
                                    size = 5f + Random.nextFloat() * 6f,
                                    life = 0.34f,
                                    maxLife = 0.34f,
                                    color = if (Random.nextBoolean()) Color(0xFF60A5FA) else Color(0xFFE0F2FE)
                                )
                            )
                        }
                    } else if (nt < 0.38f) {
                        val dashSpeed = when (f.specId) {
                            FighterId.SARI_WULAN -> 690f
                            FighterId.JAKA_GENI -> 585f
                            FighterId.RAKA_BAYU -> 530f
                            FighterId.BIMA_KALA -> 490f
                            FighterId.PAK_ORANG_2 -> 570f
                        }
                        f = f.copy(vx = dirSign * dashSpeed)
                        // Mas Amba unleashes a rapid 2-hit boxing rush combo during Mata Menyala!
                        if (f.specId == FighterId.JAKA_GENI && nt >= 0.24f && f.ultimateCutinHits == 0) {
                            f = f.copy(hitConnected = false, ultimateCutinHits = 1)
                            addSlashForAction(f, spec, slashes)
                        }
                        if (f.specId == FighterId.RAKA_BAYU && nt < 0.12f) {
                            f = f.copy(vy = 340f)
                        }
                        if (Random.nextFloat() < 0.68f) {
                            afterImages.add(
                                AfterImage(
                                    x = f.x,
                                    y = f.y,
                                    facingRight = f.facingRight,
                                    specId = f.specId,
                                    action = f.action,
                                    actionTimer = f.actionTimer,
                                    actionDuration = f.actionDuration,
                                    color = if (f.isBoss) MerahDarahBright else spec.brightColor,
                                    life = 0.24f,
                                    maxLife = 0.24f
                                )
                            )
                        }
                    } else {
                        f = f.copy(vx = f.vx * 0.8f)
                    }
                }
                ActionType.ULTIMATE -> {
                    val dist = abs(other.x - f.x)
                    if (f.specId == FighterId.PAK_ORANG_2) {
                        // HUJAN NASI BUNGKUS: Pak Orang 2 commands a sky storm of spinning white paper nasi bungkus!
                        f = f.copy(vx = f.vx * 0.68f)
                        val timer = (if (f.isPlayer) playerRainTimer else opponentRainTimer) - dt
                        var nextTimer = timer
                        if (nt in 0.10f..1.16f && timer <= 0f) {
                            nextTimer = 0.072f
                            val dropsThisTick = if (f.cloneTimer > 0f) 2 else 1
                            repeat(dropsThisTick) {
                                val targetSpread = if (Random.nextFloat() < 0.72f) {
                                    other.x + (Random.nextFloat() - 0.5f) * 280f
                                } else {
                                    110f + Random.nextFloat() * 780f
                                }
                                val spawnX = targetSpread.coerceIn(70f, 930f)
                                spawnedProjs.add(
                                    Projectile(
                                        id = nextProjectileId++,
                                        ownerIsPlayer = f.isPlayer,
                                        specId = FighterId.PAK_ORANG_2,
                                        x = spawnX,
                                        y = 465f + Random.nextFloat() * 95f,
                                        vx = (if (other.x >= f.x) 1f else -1f) * (35f + Random.nextFloat() * 75f),
                                        vy = -(430f + Random.nextFloat() * 145f),
                                        gravity = 380f,
                                        isRainDrop = true,
                                        radius = 28f + Random.nextFloat() * 8f,
                                        damage = if (f.cloneTimer > 0f) 4.6f else 5.8f,
                                        isBoss = f.isBoss
                                    )
                                )
                            }
                            shakeBoost = max(shakeBoost, 5.5f)
                        }
                        if (f.isPlayer) playerRainTimer = nextTimer else opponentRainTimer = nextTimer
                    } else if (f.specId == FighterId.JAKA_GENI) {
                        // Mas Amba plants his feet and fires a massive Godzilla fire-lightning beam across the arena!
                        f = f.copy(vx = f.vx * 0.65f)
                        if (nt >= 0.14f) {
                            shakeBoost = max(shakeBoost, 10f)
                        }
                    } else if (nt < 0.72f && dist > 115f) {
                        f = f.copy(vx = dirSign * 620f)
                        if (Random.nextFloat() < 0.78f) {
                            afterImages.add(
                                AfterImage(
                                    x = f.x,
                                    y = f.y,
                                    facingRight = f.facingRight,
                                    specId = f.specId,
                                    action = f.action,
                                    actionTimer = f.actionTimer,
                                    actionDuration = f.actionDuration,
                                    color = if (f.isBoss) MerahDarahBright else EmasKerisBright,
                                    life = 0.28f,
                                    maxLife = 0.28f
                                )
                            )
                        }
                    } else {
                        f = f.copy(vx = f.vx * 0.75f)
                    }

                    if (f.specId != FighterId.PAK_ORANG_2) {
                        val hitBeat = ((nt - 0.18f) / 0.18f).toInt()
                        if (hitBeat in 0..3 && hitBeat >= f.ultimateCutinHits && nt >= 0.18f) {
                            f = f.copy(hitConnected = false, ultimateCutinHits = hitBeat + 1)
                            slashes.add(
                                SlashEffect(
                                    x = f.x + dirSign * 80f,
                                    y = f.y + 100f + (hitBeat % 2) * 26f,
                                    facingRight = f.facingRight,
                                    color = spec.primaryColor,
                                    brightColor = if (hitBeat == 3) EmasKerisBright else spec.brightColor,
                                    radius = if (hitBeat == 3) 148f else 112f,
                                    startAngle = -75f + hitBeat * 30f,
                                    sweepAngle = 165f,
                                    life = 0.24f,
                                    maxLife = 0.24f,
                                    strokeWidth = if (hitBeat == 3) 16f else 10f
                                )
                            )
                        }
                    }
                }
                else -> {
                    f = f.copy(vx = f.vx * (1f - min(1f, dt * 10f)))
                }
            }

            val canCancelCombo = (f.action == ActionType.PUNCH_1 || f.action == ActionType.PUNCH_2) &&
                f.hitConnected && nt >= 0.14f
            val canCancelSpecial = (f.action == ActionType.PUNCH_1 || f.action == ActionType.PUNCH_2 || f.action == ActionType.PUNCH_3 || f.action == ActionType.KICK) &&
                f.hitConnected && nt >= 0.16f

            if (canCancelSpecial && (input.ultimateQueued || input.special1Queued || input.special2Queued)) {
                val triggered = tryStartSpecial(f, input, spec, slashes)
                if (triggered != null) {
                    f = triggered.fighter
                    ultBanner = triggered.bannerOverride
                    shakeBoost = max(shakeBoost, triggered.shakeBoost)
                    flashAlpha = max(flashAlpha, triggered.flashAlpha)
                    flashColor = triggered.flashColor
                }
            } else if (canCancelCombo && input.punchQueued) {
                val nextPunch = if (f.action == ActionType.PUNCH_1) ActionType.PUNCH_2 else ActionType.PUNCH_3
                val dur = if (nextPunch == ActionType.PUNCH_3) 0.42f else 0.28f
                f = f.copy(
                    action = nextPunch,
                    actionTimer = 0f,
                    actionDuration = dur,
                    hitConnected = false,
                    comboStep = if (nextPunch == ActionType.PUNCH_2) 2 else 0,
                    comboWindowTimer = 0.48f,
                    vx = dirSign * 150f
                )
                onSound(CombatSoundEvent.WHOOSH)
                addSlashForAction(f, spec, slashes)
            } else if (nt >= f.actionDuration) {
                f = f.copy(
                    action = if (f.y > 0f) ActionType.JUMP else ActionType.IDLE,
                    actionTimer = 0f,
                    hitConnected = false,
                    vx = 0f,
                    ultimateCutinHits = 0
                )
            }
        } else {
            val grounded = f.y <= 0.5f
            val specialStart = if (grounded) tryStartSpecial(f, input, spec, slashes) else null
            if (specialStart != null) {
                f = specialStart.fighter
                ultBanner = specialStart.bannerOverride
                shakeBoost = max(shakeBoost, specialStart.shakeBoost)
                flashAlpha = max(flashAlpha, specialStart.flashAlpha)
                flashColor = specialStart.flashColor
            } else if (input.kickQueued) {
                if (!grounded) {
                    f = f.copy(action = ActionType.AIR_KICK, actionTimer = 0f, actionDuration = 0.38f, hitConnected = false, vx = dirSign * 260f)
                } else if (input.moveY > 0.5f) {
                    f = f.copy(action = ActionType.LOW_SWEEP, actionTimer = 0f, actionDuration = 0.40f, hitConnected = false, vx = dirSign * 175f)
                } else {
                    f = f.copy(action = ActionType.KICK, actionTimer = 0f, actionDuration = 0.38f, hitConnected = false, vx = dirSign * 130f)
                }
                onSound(CombatSoundEvent.WHOOSH)
                addSlashForAction(f, spec, slashes)
            } else if (input.punchQueued) {
                val stepAction = when {
                    f.comboWindowTimer > 0f && f.comboStep == 1 -> ActionType.PUNCH_2
                    f.comboWindowTimer > 0f && f.comboStep == 2 -> ActionType.PUNCH_3
                    else -> ActionType.PUNCH_1
                }
                val dur = when (stepAction) {
                    ActionType.PUNCH_3 -> 0.42f
                    ActionType.PUNCH_2 -> 0.29f
                    else -> 0.26f
                }
                f = f.copy(
                    action = stepAction,
                    actionTimer = 0f,
                    actionDuration = dur,
                    hitConnected = false,
                    comboStep = when (stepAction) {
                        ActionType.PUNCH_1 -> 1
                        ActionType.PUNCH_2 -> 2
                        else -> 0
                    },
                    comboWindowTimer = 0.5f,
                    vx = dirSign * (if (stepAction == ActionType.PUNCH_3) 185f else 95f)
                )
                onSound(CombatSoundEvent.WHOOSH)
                addSlashForAction(f, spec, slashes)
            } else {
                val holdingUp = input.moveY < -0.52f
                val wasUp = if (f.isPlayer) playerWasUp else opponentWasUp
                val landCd = if (f.isPlayer) playerLandCooldown else opponentLandCooldown
                val canTriggerJump = holdingUp && !wasUp && landCd <= 0f

                if (f.isPlayer) {
                    playerWasUp = holdingUp
                } else {
                    opponentWasUp = holdingUp
                }

            if (input.blockHeld && grounded) {
                f = f.copy(action = ActionType.BLOCK, vx = f.vx * (1f - min(1f, dt * 18f)))
            } else if (grounded && canTriggerJump) {
                f = f.copy(
                    action = ActionType.JUMP,
                    vy = jumpVelocity,
                    vx = input.moveX * spec.walkSpeed * 1.02f
                )
                onSound(CombatSoundEvent.WHOOSH)
            } else if (grounded && input.moveY > 0.55f) {
                f = f.copy(action = ActionType.CROUCH, vx = f.vx * (1f - min(1f, dt * 18f)))
            } else if (grounded) {
                val speed = spec.walkSpeed * (if (f.isBoss) 1.08f else 1f)
                if (abs(input.moveX) > 0.16f) {
                    val movingForward = sign(input.moveX) == dirSign
                    val walkAction = if (movingForward) ActionType.WALK_FWD else ActionType.WALK_BACK
                    val targetVx = input.moveX * speed * (if (movingForward) 1f else 0.78f)
                    val blend = min(1f, dt * 16f)
                    f = f.copy(
                        action = walkAction,
                        vx = f.vx + (targetVx - f.vx) * blend
                    )
                } else {
                    val dampedVx = f.vx * (1f - min(1f, dt * 16f))
                    f = f.copy(action = ActionType.IDLE, vx = if (abs(dampedVx) < 4f) 0f else dampedVx)
                }
            }
            }
        }

        if (f.isBoss && Random.nextFloat() < 0.25f) {
            particles.add(
                Particle(
                    x = f.x + (Random.nextFloat() - 0.5f) * 88f,
                    y = f.y + Random.nextFloat() * 145f,
                    vx = (Random.nextFloat() - 0.5f) * 28f,
                    vy = 60f + Random.nextFloat() * 70f,
                    size = 4f + Random.nextFloat() * 4f,
                    life = 0.45f,
                    maxLife = 0.45f,
                    color = if (Random.nextBoolean()) MerahDarahBright else EmasKerisBright
                )
            )
        }

        val nx = (f.x + f.vx * dt).coerceIn(minWorldX, maxWorldX)
        var updatedFighter = f.copy(x = nx)

        // Update delayed shadow clone mirror state for Pak Orang 2
        val history = if (updatedFighter.isPlayer) playerCloneHistory else opponentCloneHistory
        if (updatedFighter.cloneTimer > 0f) {
            history.addLast(
                ShadowCloneState(
                    x = updatedFighter.x,
                    y = updatedFighter.y,
                    facingRight = updatedFighter.facingRight,
                    action = updatedFighter.action,
                    actionTimer = updatedFighter.actionTimer,
                    actionDuration = updatedFighter.actionDuration
                )
            )
            // Keep ~10 frames (~0.16s) of trail so clone mirrors gestures with a crisp echo delay
            while (history.size > 10) {
                history.removeFirst()
            }
            val delayed = history.first()
            val cloneOffsetX = (if (delayed.facingRight) -64f else 64f)
            updatedFighter = updatedFighter.copy(
                cloneState = delayed.copy(
                    x = (delayed.x + cloneOffsetX).coerceIn(minWorldX, maxWorldX)
                )
            )
        } else if (history.isNotEmpty()) {
            history.clear()
        }

        return FighterUpdateResult(
            fighter = updatedFighter,
            spawnedProjectiles = spawnedProjs,
            bannerOverride = ultBanner,
            shakeBoost = shakeBoost,
            flashAlpha = flashAlpha,
            flashColor = flashColor
        )
    }

    private fun tryStartSpecial(
        f: FighterState,
        input: InputState,
        spec: FighterSpec,
        slashes: MutableList<SlashEffect>
    ): FighterUpdateResult? {
        if (input.ultimateQueued && f.energy >= 100f) {
            val isAmba = f.specId == FighterId.JAKA_GENI
            val isPak2 = f.specId == FighterId.PAK_ORANG_2
            val nf = f.copy(
                action = ActionType.ULTIMATE,
                actionTimer = 0f,
                actionDuration = if (isPak2) 1.32f else 1.18f,
                energy = 0f,
                hitConnected = false,
                ultimateCutinHits = 0,
                specialBuffTimer = if (isAmba) 1.4f else f.specialBuffTimer,
                activeSkillBanner = when {
                    isAmba -> "SEMBURAN API LISTRIK!"
                    isPak2 -> "HUJAN NASI BUNGKUS!"
                    else -> spec.ultimateName.uppercase()
                },
                skillBannerTimer = 2.0f
            )
            if (isPak2) {
                if (f.isPlayer) playerRainTimer = 0f else opponentRainTimer = 0f
            }
            onSound(CombatSoundEvent.ULTIMATE_ROAR)
            onHaptic(true)
            return FighterUpdateResult(
                fighter = nf,
                bannerOverride = spec.ultimateName.uppercase(),
                shakeBoost = 18f,
                flashAlpha = 0.58f,
                flashColor = if (isAmba) Color(0xFF38BDF8) else if (isPak2) Color(0xFF60A5FA) else if (f.isBoss) MerahDarahBright else spec.brightColor
            )
        }
        if (input.special2Queued && f.energy >= 45f) {
            val isAmba = f.specId == FighterId.JAKA_GENI
            val isPak2 = f.specId == FighterId.PAK_ORANG_2
            val nf = f.copy(
                action = ActionType.SPECIAL_2,
                actionTimer = 0f,
                actionDuration = if (isPak2) 0.44f else 0.54f,
                energy = f.energy - 45f,
                hitConnected = false,
                ultimateCutinHits = 0,
                specialBuffTimer = if (isAmba) 2.8f else f.specialBuffTimer,
                cloneTimer = if (isPak2) 8.0f else f.cloneTimer,
                activeSkillBanner = when {
                    isAmba -> "JURUS AMBA: MATA MENYALA!"
                    isPak2 -> "BAYANGAN KEMBAR AKTIF!"
                    else -> spec.special2Name.uppercase()
                },
                skillBannerTimer = 1.65f
            )
            if (isPak2) {
                val history = if (f.isPlayer) playerCloneHistory else opponentCloneHistory
                history.clear()
            }
            onSound(specialSoundFor(f.specId))
            addSlashForAction(nf, spec, slashes)
            return FighterUpdateResult(
                fighter = nf,
                shakeBoost = if (isAmba || isPak2) 10f else 7f,
                flashAlpha = if (isAmba || isPak2) 0.25f else 0f,
                flashColor = if (isPak2) Color(0xFF60A5FA) else BaraMerapiBright
            )
        }
        if (input.special1Queued && f.energy >= 30f) {
            val isAmba = f.specId == FighterId.JAKA_GENI
            val isPak2 = f.specId == FighterId.PAK_ORANG_2
            val nf = f.copy(
                action = ActionType.SPECIAL_1,
                actionTimer = 0f,
                actionDuration = 0.46f,
                energy = f.energy - 30f,
                hitConnected = false,
                vx = 0f,
                activeSkillBanner = when {
                    isAmba -> "LEMPAR BROSUR MEME!"
                    isPak2 -> if (f.cloneTimer > 0f) "DOBEL NASI BUNGKUS!" else "LEMPAR NASI BUNGKUS!"
                    else -> spec.special1Name.uppercase()
                },
                skillBannerTimer = 1.35f
            )
            return FighterUpdateResult(fighter = nf)
        }
        return null
    }

    private fun addSlashForAction(f: FighterState, spec: FighterSpec, slashes: MutableList<SlashEffect>) {
        val dirSign = if (f.facingRight) 1f else -1f
        val isPak2 = f.specId == FighterId.PAK_ORANG_2
        val (radius, width, sweep) = when (f.action) {
            ActionType.PUNCH_3 -> Triple(118f, 12f, 145f)
            ActionType.KICK, ActionType.AIR_KICK -> Triple(132f, 10f, 130f)
            ActionType.LOW_SWEEP -> Triple(126f, 9f, 98f)
            ActionType.SPECIAL_2 -> Triple(142f, 14f, 185f)
            else -> Triple(88f, 6f, 95f)
        }
        val yOffset = when {
            f.action == ActionType.LOW_SWEEP -> 34f
            isPak2 && f.action == ActionType.PUNCH_1 -> 56f
            isPak2 && (f.action == ActionType.PUNCH_2 || f.action == ActionType.PUNCH_3) -> 140f
            f.action == ActionType.KICK -> 88f
            else -> 116f
        }
        val startAngle = if (isPak2 && (f.action == ActionType.PUNCH_2 || f.action == ActionType.PUNCH_3)) -95f else -58f
        slashes.add(
            SlashEffect(
                x = f.x + dirSign * 66f,
                y = f.y + yOffset,
                facingRight = f.facingRight,
                color = if (f.isBoss) MerahDarahBright else spec.primaryColor,
                brightColor = if (f.isBoss) EmasKerisBright else spec.brightColor,
                radius = radius,
                startAngle = startAngle,
                sweepAngle = sweep,
                life = 0.19f,
                maxLife = 0.19f,
                strokeWidth = width
            )
        )
    }

    private data class HitResolution(
        val attacker: FighterState,
        val defender: FighterState,
        val hitstop: Float = 0f,
        val shake: Float = 0f,
        val flashAlpha: Float = 0f,
        val flashColor: Color = Color.White
    )

    private fun resolveMeleeHit(
        attacker: FighterState,
        defender: FighterState,
        particles: MutableList<Particle>,
        slashes: MutableList<SlashEffect>,
        callouts: MutableList<FloatingCallout>
    ): HitResolution {
        if (attacker.hitConnected) return HitResolution(attacker, defender)
        if (defender.action == ActionType.KNOCKDOWN || defender.action == ActionType.KO) {
            return HitResolution(attacker, defender)
        }

        val activeWindow = when (attacker.action) {
            ActionType.PUNCH_1, ActionType.PUNCH_2 -> attacker.actionTimer in 0.06f..0.21f
            ActionType.PUNCH_3 -> attacker.actionTimer in 0.10f..0.32f
            ActionType.KICK, ActionType.LOW_SWEEP, ActionType.AIR_KICK -> attacker.actionTimer in 0.09f..0.30f
            ActionType.SPECIAL_2 -> attacker.actionTimer in 0.08f..0.40f
            ActionType.ULTIMATE -> attacker.actionTimer >= 0.18f && attacker.actionTimer <= 0.94f
            else -> false
        }
        if (!activeWindow) return HitResolution(attacker, defender)

        val spec = RosterCatalog.specFor(attacker.specId)
        val isPak2 = attacker.specId == FighterId.PAK_ORANG_2
        // Pak Orang 2's SPECIAL_2 summons a shadow clone and ULTIMATE rains nasi bungkus projectiles instead of melee hits
        if (isPak2 && (attacker.action == ActionType.SPECIAL_2 || attacker.action == ActionType.ULTIMATE)) {
            return HitResolution(attacker, defender)
        }

        val ultReach = if (attacker.specId == FighterId.JAKA_GENI) 720f else 268f
        val (reach, baseDamage, isLow, isHeavy, label) = when (attacker.action) {
            ActionType.PUNCH_1 -> if (isPak2) HitProps(160f, 6.5f, true, false, "BAWAH!") else HitProps(156f, 6.2f, false, false, "")
            ActionType.PUNCH_2 -> if (isPak2) HitProps(168f, 7.8f, false, false, "ATAS!") else HitProps(162f, 7.2f, false, false, "")
            ActionType.PUNCH_3 -> if (isPak2) HitProps(180f, 11.2f, false, true, "BAWAH-ATAS!") else HitProps(176f, 10.5f, false, true, "UPPERCUT!")
            ActionType.KICK -> HitProps(182f, 10.5f, false, true, "TELAK!")
            ActionType.LOW_SWEEP -> HitProps(186f, 9.5f, true, true, "SAPUAN!")
            ActionType.AIR_KICK -> HitProps(170f, 10.5f, false, true, "UDARA!")
            ActionType.SPECIAL_2 -> HitProps(204f, 12.5f, false, true, if (attacker.specId == FighterId.JAKA_GENI) "MATA MENYALA!" else spec.special2Name.uppercase())
            ActionType.ULTIMATE -> HitProps(ultReach, 9.2f, false, true, if (attacker.ultimateCutinHits == 4) "PAMUNGKAS!" else if (attacker.specId == FighterId.JAKA_GENI) "BRRRZZT!" else "KOMBO!")
            else -> return HitResolution(attacker, defender)
        }

        val dx = defender.x - attacker.x
        val facingToward = if (attacker.facingRight) dx >= -25f else dx <= 25f
        val distOk = abs(dx) <= reach && abs(defender.y - attacker.y) <= (if (isLow) 86f else 150f)
        if (!facingToward || !distOk) return HitResolution(attacker, defender)

        val buffScale = if (attacker.specialBuffTimer > 0f) 1.22f else 1f
        val cloneScale = if (attacker.cloneTimer > 0f) 1.38f else 1f
        val damage = baseDamage * spec.powerScale * buffScale * cloneScale * (if (attacker.isBoss) 1.16f else 1f)
        val kbSign = if (attacker.facingRight) 1f else -1f
        val knockback = when (attacker.action) {
            ActionType.ULTIMATE -> kbSign * (if (attacker.ultimateCutinHits == 4) 440f else 135f)
            ActionType.SPECIAL_2, ActionType.PUNCH_3 -> kbSign * 320f
            ActionType.LOW_SWEEP, ActionType.KICK, ActionType.AIR_KICK -> kbSign * 245f
            else -> kbSign * 120f
        }

        val res = applyHitToTarget(
            attacker = attacker.copy(hitConnected = true),
            defender = defender,
            damage = damage,
            isLow = isLow,
            isHeavy = isHeavy,
            knockback = knockback,
            particles = particles,
            slashes = slashes,
            callouts = callouts,
            label = if (attacker.cloneTimer > 0f && label.isEmpty()) "BAYANGAN!" else label
        )
        // Shadow clone echo hit adds a quick cyan spark + bonus combo tick!
        return if (attacker.cloneTimer > 0f && res.defender.hp < defender.hp) {
            spawnImpactParticles(particles, defender.x, defender.y + 98f, Color(0xFF60A5FA), 7, 260f)
            res.copy(
                attacker = res.attacker.copy(
                    comboCount = res.attacker.comboCount + 1,
                    maxComboAchieved = max(res.attacker.maxComboAchieved, res.attacker.comboCount + 1)
                )
            )
        } else {
            res
        }
    }

    private data class HitProps(
        val reach: Float,
        val damage: Float,
        val isLow: Boolean,
        val isHeavy: Boolean,
        val label: String
    )

    private fun applyHitToTarget(
        attacker: FighterState,
        defender: FighterState,
        damage: Float,
        isLow: Boolean,
        isHeavy: Boolean,
        knockback: Float,
        particles: MutableList<Particle>,
        slashes: MutableList<SlashEffect>,
        callouts: MutableList<FloatingCallout>,
        label: String
    ): HitResolution {
        val atkSpec = RosterCatalog.specFor(attacker.specId)
        val impactX = (attacker.x + defender.x) * 0.5f
        val impactY = defender.y + if (isLow) 36f else 108f

        val isBlocking = (defender.action == ActionType.BLOCK || defender.action == ActionType.WALK_BACK) &&
            attacker.action != ActionType.ULTIMATE &&
            !(isLow && defender.action != ActionType.CROUCH && defender.action != ActionType.BLOCK)

        if (isBlocking) {
            val chipDamage = damage * 0.2f
            val defHp = max(0f, defender.hp - chipDamage)
            val nDef = defender.copy(
                hp = defHp,
                vx = knockback * 0.44f,
                guardFlash = 1f,
                energy = min(100f, defender.energy + 6.5f)
            )
            val nAtk = attacker.copy(energy = min(100f, attacker.energy + 5f))
            onSound(CombatSoundEvent.BLOCK)
            spawnImpactParticles(particles, impactX, impactY, Color(0xFFFFF3C4), 10, 240f)
            callouts.add(
                FloatingCallout(
                    text = "TANGKIS",
                    x = impactX,
                    y = impactY + 35f,
                    color = EmasKerisBright,
                    scale = 0.85f,
                    life = 0.55f,
                    maxLife = 0.55f
                )
            )
            return HitResolution(nAtk, nDef, hitstop = 0.04f, shake = 4.5f)
        }

        val defHp = max(0f, defender.hp - damage)
        val newCombo = attacker.comboCount + 1
        val newMaxCombo = max(attacker.maxComboAchieved, newCombo)
        val defAction = when {
            defHp <= 0f -> ActionType.KO
            attacker.action == ActionType.LOW_SWEEP || (attacker.action == ActionType.ULTIMATE && attacker.ultimateCutinHits == 4) -> ActionType.KNOCKDOWN
            else -> ActionType.HIT_STUN
        }
        val stunDur = when (defAction) {
            ActionType.KNOCKDOWN -> 0.68f
            ActionType.KO -> 2.0f
            else -> if (isHeavy) 0.36f else 0.26f
        }

        val nAtk = attacker.copy(
            comboCount = newCombo,
            comboTimer = 2.1f,
            maxComboAchieved = newMaxCombo,
            energy = if (attacker.action == ActionType.ULTIMATE) attacker.energy else min(100f, attacker.energy + (if (isHeavy) 11f else 7.5f))
        )
        val nDef = defender.copy(
            hp = defHp,
            vx = knockback,
            action = defAction,
            actionTimer = 0f,
            actionDuration = stunDur,
            stunFlash = 1f,
            energy = min(100f, defender.energy + 6f)
        )

        val sparkColor = if (attacker.isBoss) MerahDarahBright else atkSpec.brightColor
        spawnImpactParticles(particles, impactX, impactY, sparkColor, if (isHeavy) 18 else 11, if (isHeavy) 420f else 290f)
        spawnImpactParticles(particles, impactX, impactY, Color.White, if (isHeavy) 8 else 4, 240f)

        slashes.add(
            SlashEffect(
                x = impactX,
                y = impactY,
                facingRight = attacker.facingRight,
                color = atkSpec.primaryColor,
                brightColor = EmasKerisBright,
                radius = if (isHeavy) 66f else 44f,
                startAngle = 0f,
                sweepAngle = 360f,
                life = 0.15f,
                maxLife = 0.15f,
                strokeWidth = if (isHeavy) 8f else 5f
            )
        )

        if (label.isNotEmpty() || newCombo >= 3) {
            callouts.add(
                FloatingCallout(
                    text = if (newCombo >= 3 && attacker.action != ActionType.ULTIMATE) "${newCombo}x KOMBO!" else label,
                    x = impactX,
                    y = impactY + 42f,
                    color = if (isHeavy) EmasKerisBright else sparkColor,
                    scale = if (isHeavy) 1.15f else 0.95f,
                    life = 0.65f,
                    maxLife = 0.65f
                )
            )
        }

        onSound(if (isHeavy) CombatSoundEvent.HEAVY_HIT else CombatSoundEvent.LIGHT_HIT)
        onHaptic(isHeavy)

        return HitResolution(
            attacker = nAtk,
            defender = nDef,
            hitstop = if (isHeavy) 0.072f else 0.044f,
            shake = if (isHeavy) 13.5f else 6.5f,
            flashAlpha = if (attacker.action == ActionType.ULTIMATE) 0.34f else if (isHeavy) 0.18f else 0.06f,
            flashColor = sparkColor
        )
    }

    private fun computeAiInput(
        ai: FighterState,
        player: FighterState,
        projectiles: List<Projectile>,
        dt: Float
    ): InputState {
        val dist = abs(player.x - ai.x)
        val dirToPlayer = if (player.x >= ai.x) 1f else -1f

        val incomingProj = projectiles.firstOrNull { it.ownerIsPlayer && abs(it.x - ai.x) < 220f && (it.vx * (ai.x - it.x) > 0f) }
        if (incomingProj != null && Random.nextFloat() < difficulty.aiBlockChance * 1.4f) {
            return if (Random.nextFloat() < 0.45f) InputState(moveY = -1f) else InputState(blockHeld = true)
        }

        aiDecisionTimer -= dt
        if (aiDecisionTimer <= 0f) {
            aiDecisionTimer = difficulty.aiReactionDelay * (0.75f + Random.nextFloat() * 0.5f)
            val roll = Random.nextFloat()
            val aggro = difficulty.aiAggression + (if (ai.isBoss) 0.1f else 0f)

            val canUseClone = !(ai.specId == FighterId.PAK_ORANG_2 && ai.cloneTimer > 1.0f)
            aiCurrentIntent = when {
                ai.energy >= 100f && (dist < 340f || ai.specId == FighterId.PAK_ORANG_2) && roll < aggro * 0.85f -> AiIntent.ULTIMATE
                player.action in listOf(ActionType.PUNCH_1, ActionType.PUNCH_2, ActionType.PUNCH_3, ActionType.KICK, ActionType.SPECIAL_2) &&
                    dist < 220f && roll < difficulty.aiBlockChance -> AiIntent.BLOCK
                dist < 180f && roll < aggro -> {
                    when {
                        ai.energy >= 45f && canUseClone && Random.nextFloat() < 0.25f -> AiIntent.SPECIAL_2
                        Random.nextFloat() < 0.62f -> AiIntent.STRIKE_COMBO
                        else -> AiIntent.KICK
                    }
                }
                dist in 210f..480f && ai.energy >= 45f && canUseClone && roll < aggro * 0.55f -> AiIntent.SPECIAL_2
                dist > 300f && ai.energy >= 30f && roll < aggro * 0.68f -> AiIntent.SPECIAL_1
                dist > 260f && roll < 0.22f -> AiIntent.JUMP_ATTACK
                dist > 170f -> AiIntent.APPROACH
                else -> AiIntent.RETREAT
            }
        }

        return when (aiCurrentIntent) {
            AiIntent.APPROACH -> InputState(moveX = dirToPlayer)
            AiIntent.RETREAT -> InputState(moveX = -dirToPlayer * 0.8f)
            AiIntent.BLOCK -> InputState(blockHeld = true)
            AiIntent.STRIKE_COMBO -> InputState(moveX = dirToPlayer * 0.2f, punchQueued = true)
            AiIntent.KICK -> InputState(kickQueued = true)
            AiIntent.SPECIAL_1 -> InputState(special1Queued = true)
            AiIntent.SPECIAL_2 -> InputState(special2Queued = true)
            AiIntent.ULTIMATE -> InputState(ultimateQueued = true)
            AiIntent.JUMP_ATTACK -> InputState(
                moveX = dirToPlayer,
                moveY = if (ai.y <= 1f) -1f else 0f,
                kickQueued = ai.y > 90f
            )
        }
    }

    private fun spawnImpactParticles(
        particles: MutableList<Particle>,
        x: Float,
        y: Float,
        color: Color,
        count: Int,
        speed: Float
    ) {
        repeat(count) {
            val ang = Random.nextFloat() * 6.28318f
            val spd = speed * (0.35f + Random.nextFloat() * 0.85f)
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd,
                    size = 4f + Random.nextFloat() * 6.5f,
                    life = 0.25f + Random.nextFloat() * 0.22f,
                    maxLife = 0.47f,
                    color = color,
                    gravity = 480f
                )
            )
        }
    }

    private fun updateParticles(list: List<Particle>, dt: Float): List<Particle> =
        list.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) null
            else p.copy(
                x = p.x + p.vx * dt,
                y = p.y + p.vy * dt,
                vy = p.vy - p.gravity * dt,
                life = nl
            )
        }

    private fun tickDelayedHp(f: FighterState, dt: Float): FighterState {
        return if (f.delayedHp > f.hp) {
            val next = max(f.hp, f.delayedHp - dt * 54f)
            f.copy(delayedHp = next)
        } else {
            f.copy(delayedHp = f.hp)
        }
    }

    private fun isBusyAction(action: ActionType): Boolean = when (action) {
        ActionType.PUNCH_1, ActionType.PUNCH_2, ActionType.PUNCH_3,
        ActionType.KICK, ActionType.LOW_SWEEP, ActionType.AIR_KICK,
        ActionType.SPECIAL_1, ActionType.SPECIAL_2, ActionType.ULTIMATE,
        ActionType.HIT_STUN, ActionType.KNOCKDOWN -> true
        else -> false
    }

    private fun computeScore(
        playerWon: Boolean,
        maxCombo: Int,
        remainingHpPct: Int,
        elapsedSeconds: Float,
        diff: Difficulty,
        isBoss: Boolean
    ): Int {
        val base = if (playerWon) 1200 else 250
        val comboPts = maxCombo * 140
        val hpBonus = if (playerWon) remainingHpPct * 12 else 0
        val timeBonus = if (playerWon) max(0, (120 - elapsedSeconds.toInt()) * 6) else 0
        val bossBonus = if (playerWon && isBoss) 800 else 0
        return ((base + comboPts + hpBonus + timeBonus + bossBonus) * diff.scoreMultiplier).toInt()
    }
}
