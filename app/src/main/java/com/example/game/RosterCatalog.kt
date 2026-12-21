package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BaraMerapi
import com.example.ui.theme.BaraMerapiBright
import com.example.ui.theme.BaraMerapiDark
import com.example.ui.theme.GiokSegara
import com.example.ui.theme.GiokSegaraBright
import com.example.ui.theme.GiokSegaraDark

object RosterCatalog {

    val jakaGeni = FighterSpec(
        id = FighterId.JAKA_GENI,
        name = "Mas Amba",
        title = "Petinju Meme Nusantara",
        element = "Api & Listrik",
        primaryColor = BaraMerapi,
        brightColor = BaraMerapiBright,
        darkColor = BaraMerapiDark,
        statPower = 92,
        statSpeed = 84,
        statReach = 86,
        statSpecial = 96,
        drawableRes = R.drawable.img_fighter_jaka,
        visual = FighterVisualProfile(
            bodyBuild = BodyBuild.ATHLETIC,
            headgear = HeadgearType.RED_HEADBAND,
            skinBase = Color(0xFF7D4E34),
            skinShadow = Color(0xFF472919),
            hairColor = Color(0xFF141214),
            outfitPrimary = Color(0xFF7D4E34),
            outfitSecondary = Color(0xFF472919),
            trimGold = Color(0xFFE5B54D),
            beltColor = Color(0xFF1A191E),
            pantColor = Color(0xFF17161B),
            bootColor = Color(0xFF1A1A20),
            bracerColor = Color(0xFF7D4E34),
            ribbonColor = Color(0xFF121114),
            auraCore = Color(0xFFE0F2FE),
            auraGlow = Color(0xFFFF6A1A),
            hasBeard = true
        ),
        special1Name = "Lempar Brosur Meme",
        special2Name = "Mata Menyala",
        ultimateName = "Semburan Api Listrik",
        walkSpeed = 305f,
        powerScale = 1.08f,
        moves = listOf(
            MoveSpec("jaka_combo", "Kombo Tinju Amba", "Pukul → Pukul → Pukul", "Kombo Tinju", "Rangkaian jab, straight, dan uppercut ala petinju yang cepat.", 0f, 23f, 158f),
            MoveSpec("jaka_kick", "Tendangan Dasar", "Tendang", "Serangan Kaki", "Tendangan dasar lurus cepat untuk mendorong lawan.", 0f, 11f, 178f),
            MoveSpec("jaka_sweep", "Sapuan Bawah", "Bawah + Tendang", "Serangan Bawah", "Sapuan rendah cepat untuk menjatuhkan lawan.", 0f, 10f, 180f),
            MoveSpec("jaka_air", "Tendangan Lompat", "Lompat + Tendang", "Udara", "Tendangan udara mantap untuk membuka pertahanan.", 0f, 11f, 165f),
            MoveSpec("jaka_sp1", "Lempar Brosur Meme", "Jurus 1", "Proyektil", "Melempar brosur stiker meme berputar ke lawan hingga terkena damage.", 30f, 14f, 900f),
            MoveSpec("jaka_sp2", "Mata Menyala", "Jurus 2", "Serbuan & Buff", "Mata menyala ganas, kekuatan meningkat, lalu melancarkan kombo tinju beruntun.", 45f, 20f, 275f),
            MoveSpec("jaka_ult", "Semburan Api Listrik", "Pamungkas (100%)", "Jurus Pamungkas", "Layar meredup lalu menyemburkan api & listrik dahsyat ala Godzilla ke lawan.", 100f, 36f, 680f)
        )
    )

    val rakaBayu = FighterSpec(
        id = FighterId.RAKA_BAYU,
        name = "Raka Bayu",
        title = "Kesatria Kabut Segara",
        element = "Angin Giok",
        primaryColor = GiokSegara,
        brightColor = GiokSegaraBright,
        darkColor = GiokSegaraDark,
        statPower = 80,
        statSpeed = 92,
        statReach = 90,
        statSpecial = 88,
        drawableRes = R.drawable.img_fighter_raka,
        visual = FighterVisualProfile(
            bodyBuild = BodyBuild.AGILE,
            headgear = HeadgearType.TEAL_UDENG,
            skinBase = Color(0xFFD19A72),
            skinShadow = Color(0xFF94623F),
            hairColor = Color(0xFF1F2429),
            outfitPrimary = Color(0xFF173D42),
            outfitSecondary = Color(0xFF2B5F66),
            trimGold = Color(0xFFCBD5E1),
            beltColor = Color(0xFF2D4349),
            pantColor = Color(0xFF161F26),
            bootColor = Color(0xFF11181F),
            bracerColor = Color(0xFFB5C4CF),
            ribbonColor = Color(0xFF1E7078),
            auraCore = Color(0xFFD9FFF9),
            auraGlow = Color(0xFF2CE3CD)
        ),
        special1Name = "Sabit Angin Segara",
        special2Name = "Badai Pusaran",
        ultimateName = "Tebasan Gerhana Segara",
        walkSpeed = 338f,
        powerScale = 0.96f,
        moves = listOf(
            MoveSpec("raka_combo", "Tiga Sabetan Kabut", "Pukul → Pukul → Pukul", "Kombo Dasar", "Telapak angin cepat diakhiri dorongan gelombang giok.", 0f, 20f, 156f),
            MoveSpec("raka_kick", "Tendangan Ombak", "Tendang", "Serangan Berat", "Tendangan melingkar dengan jangkauan luas.", 0f, 10f, 184f),
            MoveSpec("raka_sweep", "Sapuan Arus", "Bawah + Tendang", "Serangan Bawah", "Gerakan rendah menyapu kaki lawan secara kilat.", 0f, 9f, 186f),
            MoveSpec("raka_air", "Rajawali Malam", "Lompat + Tendang", "Udara", "Tendangan melayang dengan dorongan angin tajam.", 0f, 10f, 170f),
            MoveSpec("raka_sp1", "Sabit Angin Segara", "Jurus 1", "Proyektil", "Gelombang sabit angin berkecepatan tinggi.", 30f, 13f, 900f),
            MoveSpec("raka_sp2", "Badai Pusaran", "Jurus 2", "Serbuan", "Melompat berputar menembus udara sambil melepaskan pusaran giok.", 45f, 18f, 275f),
            MoveSpec("raka_ult", "Tebasan Gerhana Segara", "Pamungkas (100%)", "Jurus Pamungkas", "Rentetan 4 sabetan bayangan angin secepat kilat.", 100f, 32f, 325f)
        )
    )

    val sariWulan = FighterSpec(
        id = FighterId.SARI_WULAN,
        name = "Sari Wulan",
        title = "Srikandi Petir Kuningan",
        element = "Halilintar Ungu",
        primaryColor = Color(0xFF9333EA),
        brightColor = Color(0xFFD8B4FE),
        darkColor = Color(0xFF3B0764),
        statPower = 82,
        statSpeed = 98,
        statReach = 86,
        statSpecial = 95,
        drawableRes = null,
        visual = FighterVisualProfile(
            bodyBuild = BodyBuild.FEMALE_SLIM,
            headgear = HeadgearType.HIGH_PONYTAIL,
            skinBase = Color(0xFFDCAA86),
            skinShadow = Color(0xFFA06E4D),
            hairColor = Color(0xFF1B1424),
            outfitPrimary = Color(0xFF311B52),
            outfitSecondary = Color(0xFF7E22CE),
            trimGold = Color(0xFFFDE047),
            beltColor = Color(0xFFEAB308),
            pantColor = Color(0xFF1F162E),
            bootColor = Color(0xFF3B2154),
            bracerColor = Color(0xFFFACC15),
            ribbonColor = Color(0xFFC084FC),
            auraCore = Color(0xFFFEF9C3),
            auraGlow = Color(0xFFA855F7)
        ),
        special1Name = "Panah Kilat",
        special2Name = "Langkah Halilintar",
        ultimateName = "Murka Petir Srikandi",
        walkSpeed = 358f,
        powerScale = 0.94f,
        moves = listOf(
            MoveSpec("sari_combo", "Tiga Tusuk Kilat", "Pukul → Pukul → Pukul", "Kombo Dasar", "Kombo tangan tercepat di arena dengan kilatan listrik ungu.", 0f, 19f, 152f),
            MoveSpec("sari_kick", "Tendangan Busur", "Tendang", "Serangan Berat", "Tendangan tinggi lentur bertenaga kejutan petir.", 0f, 10f, 182f),
            MoveSpec("sari_sweep", "Sapuan Selendang", "Bawah + Tendang", "Serangan Bawah", "Sapuan memutar dengan ujung selendang bermuatan listrik.", 0f, 9f, 184f),
            MoveSpec("sari_air", "Lompatan Bidadari", "Lompat + Tendang", "Udara", "Tendangan tukik super cepat dari udara.", 0f, 10f, 170f),
            MoveSpec("sari_sp1", "Panah Kilat", "Jurus 1", "Proyektil", "Melontarkan tombak petir kuning-ungu berkecepatan kilat.", 30f, 13f, 900f),
            MoveSpec("sari_sp2", "Langkah Halilintar", "Jurus 2", "Serbuan", "Berteleportasi singkat menerjang lawan dengan percikan listrik.", 45f, 18f, 285f),
            MoveSpec("sari_ult", "Murka Petir Srikandi", "Pamungkas (100%)", "Jurus Pamungkas", "4 sambaran petir beruntun dari langit malam menghujam lawan.", 100f, 33f, 335f)
        )
    )

    val bimaKala = FighterSpec(
        id = FighterId.BIMA_KALA,
        name = "Bima Kala",
        title = "Jawara Besi Mataram",
        element = "Bumi & Baja",
        primaryColor = Color(0xFFB45309),
        brightColor = Color(0xFFFBBF24),
        darkColor = Color(0xFF451A03),
        statPower = 99,
        statSpeed = 66,
        statReach = 92,
        statSpecial = 85,
        drawableRes = null,
        visual = FighterVisualProfile(
            bodyBuild = BodyBuild.HEAVY_BRUTE,
            headgear = HeadgearType.IKET_KEPALA,
            skinBase = Color(0xFFB17852),
            skinShadow = Color(0xFF734629),
            hairColor = Color(0xFF211711),
            outfitPrimary = Color(0xFF2A2622),
            outfitSecondary = Color(0xFF6B3E1E),
            trimGold = Color(0xFFD97706),
            beltColor = Color(0xFF92400E),
            pantColor = Color(0xFF261D17),
            bootColor = Color(0xFF291A12),
            bracerColor = Color(0xFF94A3B8),
            ribbonColor = Color(0xFFB45309),
            auraCore = Color(0xFFFFEDD5),
            auraGlow = Color(0xFFF59E0B),
            hasBeard = true
        ),
        special1Name = "Hantam Batu",
        special2Name = "Tubrukan Badak",
        ultimateName = "Gempa Raksasa Mataram",
        walkSpeed = 262f,
        powerScale = 1.18f,
        moves = listOf(
            MoveSpec("bima_combo", "Tinju Godam", "Pukul → Pukul → Pukul", "Kombo Dasar", "Pukulan berat berbobot baja yang mengoyak pertahanan.", 0f, 25f, 160f),
            MoveSpec("bima_kick", "Tendangan Benteng", "Tendang", "Serangan Berat", "Tendangan dorong berat yang melempar lawan jauh ke belakang.", 0f, 13f, 186f),
            MoveSpec("bima_sweep", "Sapuan Akar", "Bawah + Tendang", "Serangan Bawah", "Hantaman kaki besar ke permukaan lantai.", 0f, 12f, 190f),
            MoveSpec("bima_air", "Jatuhan Gunung", "Lompat + Tendang", "Udara", "Tendangan menukik dengan momentum raksasa.", 0f, 13f, 174f),
            MoveSpec("bima_sp1", "Hantam Batu", "Jurus 1", "Proyektil", "Gelombang batu & energi bumi melaju menghantam tanah.", 30f, 16f, 900f),
            MoveSpec("bima_sp2", "Tubrukan Badak", "Jurus 2", "Serbuan", "Serbuan bahu baja penuh tenaga yang sulit dihentikan.", 45f, 22f, 270f),
            MoveSpec("bima_ult", "Gempa Raksasa Mataram", "Pamungkas (100%)", "Jurus Pamungkas", "4 hentakan bumi dahsyat meremukkan pijakan dan lawan.", 100f, 38f, 320f)
        )
    )

    val pakOrang2 = FighterSpec(
        id = FighterId.PAK_ORANG_2,
        name = "Pak Orang 2",
        title = "Juragan Bungkus Kebun Sawit",
        element = "Nasi Bungkus",
        primaryColor = Color(0xFF2563EB),
        brightColor = Color(0xFF60A5FA),
        darkColor = Color(0xFF1E3A8A),
        statPower = 86,
        statSpeed = 90,
        statReach = 84,
        statSpecial = 94,
        drawableRes = null,
        visual = FighterVisualProfile(
            bodyBuild = BodyBuild.AGILE,
            headgear = HeadgearType.TRUCKER_CAP,
            skinBase = Color(0xFFB87D55),
            skinShadow = Color(0xFF7C4F32),
            hairColor = Color(0xFF1B1B22),
            outfitPrimary = Color(0xFF2563EB),
            outfitSecondary = Color(0xFFF8FAFC),
            trimGold = Color(0xFFF8FAFC),
            beltColor = Color(0xFF1D4ED8),
            pantColor = Color(0xFF1E293B),
            bootColor = Color(0xFF1F2937),
            bracerColor = Color(0xFFB87D55),
            ribbonColor = Color(0xFF111827),
            auraCore = Color(0xFFFEF9C3),
            auraGlow = Color(0xFF60A5FA),
            hasBeard = true
        ),
        special1Name = "Lempar Nasi Bungkus",
        special2Name = "Bayangan Kembar",
        ultimateName = "Hujan Nasi Bungkus",
        walkSpeed = 328f,
        powerScale = 1.0f,
        moves = listOf(
            MoveSpec("pak2_combo", "Pukul Bawah-Atas", "Pukul → Pukul → Pukul", "Kombo Dasar", "Pukulan cepat mengarah ke bawah (perut) lalu naik ke atas (uppercut).", 0f, 25f, 165f),
            MoveSpec("pak2_kick", "Tendangan Sandal", "Tendang", "Serangan Kaki", "Tendangan lurus cepat bergaya kebun sawit.", 0f, 10.5f, 178f),
            MoveSpec("pak2_sweep", "Sapuan Rumput", "Bawah + Tendang", "Serangan Bawah", "Sapuan rendah gesit menjatuhkan lawan.", 0f, 9.5f, 180f),
            MoveSpec("pak2_air", "Tendangan Sawit", "Lompat + Tendang", "Udara", "Tendangan lompat ringan namun menyengat.", 0f, 10.5f, 168f),
            MoveSpec("pak2_sp1", "Lempar Nasi Bungkus", "Jurus 1", "Proyektil", "Melempar nasi bungkus kertas putih berputar langsung ke arah lawan.", 30f, 14f, 900f),
            MoveSpec("pak2_sp2", "Bayangan Kembar", "Jurus 2", "Kloning Bayangan", "Membelah diri menjadi 2: 1 bayangan muncul meniru setiap gerakan & menambah damage.", 45f, 0f, 180f),
            MoveSpec("pak2_ult", "Hujan Nasi Bungkus", "Pamungkas (100%)", "Jurus Pamungkas", "Layar meredup lalu hujan deras nasi bungkus jatuh dari langit menghantam lawan!", 100f, 40f, 900f)
        )
    )

    val allFighters: List<FighterSpec> = listOf(jakaGeni, rakaBayu, sariWulan, bimaKala, pakOrang2)
    val allArenas: List<ArenaId> = ArenaId.entries

    fun specFor(id: FighterId): FighterSpec = when (id) {
        FighterId.JAKA_GENI -> jakaGeni
        FighterId.RAKA_BAYU -> rakaBayu
        FighterId.SARI_WULAN -> sariWulan
        FighterId.BIMA_KALA -> bimaKala
        FighterId.PAK_ORANG_2 -> pakOrang2
    }

    fun rivalOf(id: FighterId): FighterId = when (id) {
        FighterId.JAKA_GENI -> FighterId.PAK_ORANG_2
        FighterId.RAKA_BAYU -> FighterId.JAKA_GENI
        FighterId.SARI_WULAN -> FighterId.BIMA_KALA
        FighterId.BIMA_KALA -> FighterId.SARI_WULAN
        FighterId.PAK_ORANG_2 -> FighterId.JAKA_GENI
    }

    fun arenaDrawable(arenaId: ArenaId): Int? = when (arenaId) {
        ArenaId.CANDI_MERAPI -> R.drawable.img_arena_merapi
        ArenaId.PANTAI_SEGARA -> R.drawable.img_arena_segara
        ArenaId.HALAMAN_KOPDES -> R.drawable.img_arena_kopdes
        ArenaId.CANDI_BOROBUDUR -> R.drawable.img_arena_borobudur
        else -> null
    }

    val arcadeLadder: List<ArcadeStage> = listOf(
        ArcadeStage(
            stageNumber = 1,
            title = "Babak 1",
            subtitle = "Duel di Sawah Senja",
            arenaId = ArenaId.SAWAH_SENJA,
            opponentId = FighterId.RAKA_BAYU,
            difficulty = Difficulty.MUDAH,
            isBoss = false
        ),
        ArcadeStage(
            stageNumber = 2,
            title = "Babak 2",
            subtitle = "Ribut di Kopdes",
            arenaId = ArenaId.HALAMAN_KOPDES,
            opponentId = FighterId.SARI_WULAN,
            difficulty = Difficulty.NORMAL,
            isBoss = false
        ),
        ArcadeStage(
            stageNumber = 3,
            title = "Babak 3",
            subtitle = "Bayangan Kota Malam",
            arenaId = ArenaId.KOTA_MALAM,
            opponentId = FighterId.JAKA_GENI,
            difficulty = Difficulty.NORMAL,
            isBoss = false
        ),
        ArcadeStage(
            stageNumber = 4,
            title = "Babak Bos",
            subtitle = "Murka Penguasa Gerhana",
            arenaId = ArenaId.ALUN_GERHANA,
            opponentId = FighterId.BIMA_KALA,
            difficulty = Difficulty.SULIT,
            isBoss = true,
            bossHpBonus = 26f,
            eclipseOverlay = true
        )
    )
}
