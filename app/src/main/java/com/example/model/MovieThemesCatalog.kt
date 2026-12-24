package com.example.model

object MovieThemesCatalog {

    val themes: List<MovieTheme> = listOf(
        // 1. Cyber Neo-Tokyo
        MovieTheme(
            id = "cyber_neo_tokyo",
            number = 1,
            title = "Cyber Neo-Tokyo",
            subtitle = "Sci-Fi Cyberpunk 2099",
            inspirationTag = "Blade Runner • Akira • Cyberpunk",
            genre = MovieGenre.SCIFI,
            primaryColorArgb = 0xFF00F0FF,
            accentColorArgb = 0xFFFF2A85,
            frameStyle = FrameOverlayStyle.CYBER_HUD_FRAME,
            frameLabel = "HUD Cyber 2099",
            stickers = listOf(
                StickerTemplate("cy_1", "cyber_neo_tokyo", "Target Scanner", "LOCK // 2099", "OPTIC SCAN", StickerVisualKind.CYBER_HUD_TARGET, 0xFF00F0FF, 0xFFFF2A85, 1.0f),
                StickerTemplate("cy_2", "cyber_neo_tokyo", "Holo Neo-Tokyo", "NEO-TOKYO", "SECTOR 09", StickerVisualKind.CYBER_HOLO_TAG, 0xFFFF2A85, 0xFF00F0FF, 1.6f),
                StickerTemplate("cy_3", "cyber_neo_tokyo", "Visor Synth", "CYBER VISION", "HUD v9.4", StickerVisualKind.CYBER_VISOR, 0xFF00F0FF, 0xFFF5E642, 1.8f),
                StickerTemplate("cy_4", "cyber_neo_tokyo", "Glitch Barcode", "REPLICANT", "ID-88402", StickerVisualKind.CYBER_GLITCH_BAR, 0xFFF5E642, 0xFFFF2A85, 1.7f),
                StickerTemplate("cy_5", "cyber_neo_tokyo", "Neon Stamp", "NIGHT CITY", "LIVE FEED", StickerVisualKind.CYBER_NEON_STAMP, 0xFFFF2A85, 0xFF00F0FF, 1.15f)
            )
        ),

        // 2. Galactic Wars
        MovieTheme(
            id = "galactic_wars",
            number = 2,
            title = "Galactic Wars",
            subtitle = "Space Opera Epik",
            inspirationTag = "Star Wars • Guardians • Interstellar",
            genre = MovieGenre.SCIFI,
            primaryColorArgb = 0xFF3DA5FF,
            accentColorArgb = 0xFFFFD84D,
            frameStyle = FrameOverlayStyle.GALACTIC_COCKPIT,
            frameLabel = "Kokpit Starfighter",
            stickers = listOf(
                StickerTemplate("gw_1", "galactic_wars", "Plasma Blade", "FORCE", "LIGHT SIDE", StickerVisualKind.GALAXY_SABER, 0xFF3DA5FF, 0xFFFF385C, 0.7f),
                StickerTemplate("gw_2", "galactic_wars", "Targeting Grid", "LOCKED ON", "SECTOR 7G", StickerVisualKind.GALAXY_STARFIGHTER_HUD, 0xFFFFD84D, 0xFFFF4D4D, 1.2f),
                StickerTemplate("gw_3", "galactic_wars", "Star Insignia", "ALLIANCE", "FLEET COMMAND", StickerVisualKind.GALAXY_INSIGNIA, 0xFFFFD84D, 0xFF3DA5FF, 1.0f),
                StickerTemplate("gw_4", "galactic_wars", "Hyperdrive", "LIGHTSPEED", "PARSEC 12", StickerVisualKind.GALAXY_HYPERDRIVE, 0xFF7BE8FF, 0xFFFFFFFF, 1.5f),
                StickerTemplate("gw_5", "galactic_wars", "Episode Crawl", "EPISODE IX", "A GALAXY FAR AWAY", StickerVisualKind.GALAXY_CRAWL_BADGE, 0xFFFFD84D, 0xFF141824, 1.8f)
            )
        ),

        // 3. Titan Kaiju
        MovieTheme(
            id = "titan_kaiju",
            number = 3,
            title = "Titan Kaiju",
            subtitle = "Monster Sinema Raksasa",
            inspirationTag = "Godzilla • Kong • Pacific Rim",
            genre = MovieGenre.ACTION,
            primaryColorArgb = 0xFF38C9FF,
            accentColorArgb = 0xFFFF4B2B,
            frameStyle = FrameOverlayStyle.KAIJU_SEISMIC_MONITOR,
            frameLabel = "Monitor Seismik",
            stickers = listOf(
                StickerTemplate("kj_1", "titan_kaiju", "Cakaran Titan", "KAIJU", "CLASS V", StickerVisualKind.KAIJU_CLAW_SLASH, 0xFFFF4B2B, 0xFFFFB703, 1.0f),
                StickerTemplate("kj_2", "titan_kaiju", "Alert Seismik", "TITAN ALERT", "MAG 9.8", StickerVisualKind.KAIJU_SEISMIC_ALERT, 0xFFFF4B2B, 0xFFFFE600, 1.6f),
                StickerTemplate("kj_3", "titan_kaiju", "Segel Atom", "ATOMIC", "BREACH ZONE", StickerVisualKind.KAIJU_RADIATION_SEAL, 0xFF38C9FF, 0xFFFFE600, 1.0f),
                StickerTemplate("kj_4", "titan_kaiju", "Emblem Raja", "KING OF TITANS", "OMEGA", StickerVisualKind.KAIJU_MONSTER_CREST, 0xFF38C9FF, 0xFFFFFFFF, 1.15f),
                StickerTemplate("kj_5", "titan_kaiju", "Radar Kota", "PACIFIC", "TRACKING", StickerVisualKind.KAIJU_RADAR_LOCK, 0xFF2CE69B, 0xFFFF4B2B, 1.0f)
            )
        ),

        // 4. Hero Multiverse
        MovieTheme(
            id = "hero_multiverse",
            number = 4,
            title = "Hero Multiverse",
            subtitle = "Aksi Superhero Komik",
            inspirationTag = "Avengers • Spider-Verse • X-Men",
            genre = MovieGenre.ACTION,
            primaryColorArgb = 0xFFFF2E4C,
            accentColorArgb = 0xFFFFD426,
            frameStyle = FrameOverlayStyle.HERO_COMIC_PANEL,
            frameLabel = "Panel Komik Aksi",
            stickers = listOf(
                StickerTemplate("hm_1", "hero_multiverse", "Ledakan POW!", "POW!!", "CRITICAL HIT", StickerVisualKind.HERO_COMIC_BURST, 0xFFFFD426, 0xFFFF2E4C, 1.3f),
                StickerTemplate("hm_2", "hero_multiverse", "Perisai Energi", "ASSEMBLE", "EARTH-616", StickerVisualKind.HERO_ENERGY_SHIELD, 0xFF2D8CFF, 0xFFFF2E4C, 1.0f),
                StickerTemplate("hm_3", "hero_multiverse", "Portal Dimensi", "MULTIVERSE", "RIFT OPEN", StickerVisualKind.HERO_PORTAL_RING, 0xFFFF8800, 0xFFFFE14D, 1.0f),
                StickerTemplate("hm_4", "hero_multiverse", "Lencana Hero", "HERO MODE", "LEGEND", StickerVisualKind.HERO_STAR_CREST, 0xFFFF2E4C, 0xFFFFD426, 1.1f),
                StickerTemplate("hm_5", "hero_multiverse", "Tag Edisi #1", "ISSUE #01", "COLLECTOR", StickerVisualKind.HERO_SPOTLIGHT_TAG, 0xFFFFD426, 0xFF1D6BFF, 1.6f)
            )
        ),

        // 5. Wizarding Academy
        MovieTheme(
            id = "wizarding_academy",
            number = 5,
            title = "Wizarding Academy",
            subtitle = "Fantasi Sihir & Kastil",
            inspirationTag = "Harry Potter • Lord of the Rings",
            genre = MovieGenre.FANTASY,
            primaryColorArgb = 0xFFF4C553,
            accentColorArgb = 0xFFA66CFF,
            frameStyle = FrameOverlayStyle.MAGIC_ARCANE_BORDER,
            frameLabel = "Bingkai Rune Sihir",
            stickers = listOf(
                StickerTemplate("wz_1", "wizarding_academy", "Lingkaran Rune", "LUMOS", "ARCANE", StickerVisualKind.MAGIC_ARCANE_CIRCLE, 0xFFF4C553, 0xFFA66CFF, 1.0f),
                StickerTemplate("wz_2", "wizarding_academy", "Kilat Petir", "CHOSEN", "HOUSE CREST", StickerVisualKind.MAGIC_LIGHTNING_CREST, 0xFFF4C553, 0xFFCC2936, 1.0f),
                StickerTemplate("wz_3", "wizarding_academy", "Kilau Tongkat", "EXPECTO", "MAGIC SPARK", StickerVisualKind.MAGIC_WAND_SPARKS, 0xFF8BE9FD, 0xFFF4C553, 1.5f),
                StickerTemplate("wz_4", "wizarding_academy", "Segel Lilin", "ACADEMY", "SEALED", StickerVisualKind.MAGIC_WAX_SEAL, 0xFFB81D24, 0xFFF4C553, 1.0f),
                StickerTemplate("wz_5", "wizarding_academy", "Pita Mantra", "SPELLBOUND", "CHAPTER IV", StickerVisualKind.MAGIC_RUNE_BANNER, 0xFFF4C553, 0xFF3E2A6E, 1.7f)
            )
        ),

        // 6. Dino Park
        MovieTheme(
            id = "dino_park",
            number = 6,
            title = "Dino Park",
            subtitle = "Petualangan Prasejarah",
            inspirationTag = "Jurassic Park • Jurassic World",
            genre = MovieGenre.FANTASY,
            primaryColorArgb = 0xFFFFB703,
            accentColorArgb = 0xFFE63946,
            frameStyle = FrameOverlayStyle.DINO_PARK_GATE,
            frameLabel = "Gerbang Taman Dino",
            stickers = listOf(
                StickerTemplate("dn_1", "dino_park", "Fosil Amber", "65M YEARS", "DNA EXTRACT", StickerVisualKind.DINO_AMBER_MEDALLION, 0xFFFF9F1C, 0xFF7F2A00, 1.0f),
                StickerTemplate("dn_2", "dino_park", "Emblem T-Rex", "APEX PARK", "ISLA NUBLAR", StickerVisualKind.DINO_TREX_BADGE, 0xFFE63946, 0xFFFFB703, 1.1f),
                StickerTemplate("dn_3", "dino_park", "Pita Bahaya", "DANGER", "10,000 VOLTS", StickerVisualKind.DINO_CAUTION_STRIPE, 0xFFFFD100, 0xFF1A1A1A, 1.9f),
                StickerTemplate("dn_4", "dino_park", "Sobekan Cakar", "RAPTOR", "PADDOCK 09", StickerVisualKind.DINO_CLAW_RIP, 0xFFE63946, 0xFFFFFFFF, 1.0f),
                StickerTemplate("dn_5", "dino_park", "Stempel Era", "CRETACEOUS", "LIFE FINDS A WAY", StickerVisualKind.DINO_ERA_STAMP, 0xFF6BBF59, 0xFFFFB703, 1.5f)
            )
        ),

        // 7. Matrix Digital
        MovieTheme(
            id = "matrix_digital",
            number = 7,
            title = "Matrix Digital",
            subtitle = "Realitas Kode Hijau",
            inspirationTag = "The Matrix • Tron • Inception",
            genre = MovieGenre.SCIFI,
            primaryColorArgb = 0xFF00FF66,
            accentColorArgb = 0xFF00C853,
            frameStyle = FrameOverlayStyle.MATRIX_DIGITAL_RAIN,
            frameLabel = "Hujan Kode Digital",
            stickers = listOf(
                StickerTemplate("mx_1", "matrix_digital", "Blok Kode", "01101001", "THE ONE", StickerVisualKind.MATRIX_CODE_BLOCK, 0xFF00FF66, 0xFF003B18, 1.4f),
                StickerTemplate("mx_2", "matrix_digital", "Pil Merah Biru", "CHOOSE", "WAKE UP", StickerVisualKind.MATRIX_DUAL_PILL, 0xFFFF2E4C, 0xFF2979FF, 1.4f),
                StickerTemplate("mx_3", "matrix_digital", "Kubus Wireframe", "CONSTRUCT", "SIMULATION", StickerVisualKind.MATRIX_WIRE_CUBE, 0xFF00FF66, 0xFF80FFB2, 1.0f),
                StickerTemplate("mx_4", "matrix_digital", "Terminal Akses", "> SYSTEM", "ROOT ACCESS", StickerVisualKind.MATRIX_TERMINAL_TAG, 0xFF00FF66, 0xFFFFFFFF, 1.7f),
                StickerTemplate("mx_5", "matrix_digital", "Segel Override", "UNPLUGGED", "ZION MAINFRAME", StickerVisualKind.MATRIX_OVERRIDE_SEAL, 0xFF00FF66, 0xFF00C853, 1.1f)
            )
        ),

        // 8. Spy 007 Noir
        MovieTheme(
            id = "spy_007_noir",
            number = 8,
            title = "Spy 007 Noir",
            subtitle = "Spionase & Agen Rahasia",
            inspirationTag = "James Bond • Mission Impossible",
            genre = MovieGenre.ACTION,
            primaryColorArgb = 0xFFE5C158,
            accentColorArgb = 0xFFD92638,
            frameStyle = FrameOverlayStyle.SPY_IRIS_APERTURE,
            frameLabel = "Iris Laras Agen",
            stickers = listOf(
                StickerTemplate("sp_1", "spy_007_noir", "Laras Iris", "AGENT 007", "LICENSED", StickerVisualKind.SPY_GUN_BARREL, 0xFFE5E9F0, 0xFFD92638, 1.0f),
                StickerTemplate("sp_2", "spy_007_noir", "Stempel Rahasia", "TOP SECRET", "CLASSIFIED", StickerVisualKind.SPY_TOP_SECRET, 0xFFD92638, 0xFFE5C158, 1.7f),
                StickerTemplate("sp_3", "spy_007_noir", "Bidik Sniper", "TARGET", "RANGE 240M", StickerVisualKind.SPY_CROSSHAIR, 0xFFE5C158, 0xFFD92638, 1.0f),
                StickerTemplate("sp_4", "spy_007_noir", "Dasi Tuxedo", "ROYAL AGENT", "MI-SIX", StickerVisualKind.SPY_BOWTIE_CREST, 0xFFF6F7FB, 0xFFE5C158, 1.4f),
                StickerTemplate("sp_5", "spy_007_noir", "Label Berkas", "MISSION", "FILE #2026", StickerVisualKind.SPY_DOSSIER_TAG, 0xFFE5C158, 0xFF1C2029, 1.6f)
            )
        ),

        // 9. Gotham Dark
        MovieTheme(
            id = "gotham_dark",
            number = 9,
            title = "Gotham Dark",
            subtitle = "Vigilante Malam Noir",
            inspirationTag = "The Dark Knight • Sin City",
            genre = MovieGenre.CLASSIC,
            primaryColorArgb = 0xFFFFCC00,
            accentColorArgb = 0xFF6B7B9C,
            frameStyle = FrameOverlayStyle.GOTHAM_NOIR_RAIN,
            frameLabel = "Hujan Malam Noir",
            stickers = listOf(
                StickerTemplate("gt_1", "gotham_dark", "Sorot Sinyal", "NIGHT WATCH", "GOTHAM", StickerVisualKind.GOTHAM_BAT_SIGNAL, 0xFFFFCC00, 0xFF141820, 1.0f),
                StickerTemplate("gt_2", "gotham_dark", "Sayap Bayangan", "VIGILANTE", "DARK KNIGHT", StickerVisualKind.GOTHAM_WING_CREST, 0xFFFFCC00, 0xFFB0BACF, 1.6f),
                StickerTemplate("gt_3", "gotham_dark", "Tag Detektif", "CASE #42", "EVIDENCE", StickerVisualKind.GOTHAM_DETECTIVE_TAG, 0xFFFFB703, 0xFFE63946, 1.6f),
                StickerTemplate("gt_4", "gotham_dark", "Menara Gotik", "MIDNIGHT", "NOIR CITY", StickerVisualKind.GOTHAM_GOTHIC_ARCH, 0xFF9FB0D1, 0xFFFFCC00, 0.9f),
                StickerTemplate("gt_5", "gotham_dark", "Cap Malam", "JUSTICE", "SHADOWS", StickerVisualKind.GOTHAM_NOIR_STAMP, 0xFFE63946, 0xFFFFCC00, 1.2f)
            )
        ),

        // 10. Anime Studio
        MovieTheme(
            id = "anime_studio",
            number = 10,
            title = "Anime Studio",
            subtitle = "Animasi Sinema Jepang",
            inspirationTag = "Studio Ghibli • Makoto Shinkai • Demon Slayer",
            genre = MovieGenre.ASIA,
            primaryColorArgb = 0xFFFF8FAB,
            accentColorArgb = 0xFF56CFE1,
            frameStyle = FrameOverlayStyle.ANIME_SPEED_LINES,
            frameLabel = "Garis Aksi Anime",
            stickers = listOf(
                StickerTemplate("an_1", "anime_studio", "Kelopak Sakura", "SAKURA", "SPRING SCENE", StickerVisualKind.ANIME_SAKURA_CLUSTER, 0xFFFF8FAB, 0xFFFFD6E0, 1.2f),
                StickerTemplate("an_2", "anime_studio", "Efek ドン!", "ドン!!", "DRAMATIC", StickerVisualKind.ANIME_SFX_FLASH, 0xFFFF4D6D, 0xFFFFE600, 1.3f),
                StickerTemplate("an_3", "anime_studio", "Awan Langit", "SKY VIEW", "GOLDEN HOUR", StickerVisualKind.ANIME_SUN_CLOUD, 0xFF56CFE1, 0xFFFFE599, 1.5f),
                StickerTemplate("an_4", "anime_studio", "Slate Anime", "CUT 024", "24 FPS", StickerVisualKind.ANIME_FILM_SLATE, 0xFFFFFFFF, 0xFFFF8FAB, 1.4f),
                StickerTemplate("an_5", "anime_studio", "Kilau Bintang", "KIRAKIRA", "MAGIC FRAME", StickerVisualKind.ANIME_SPARKLE_AURA, 0xFFFFE66D, 0xFF56CFE1, 1.1f)
            )
        ),

        // 11. Speed Furious
        MovieTheme(
            id = "speed_furious",
            number = 11,
            title = "Speed Furious",
            subtitle = "Balap Jalanan & Nitro",
            inspirationTag = "Fast & Furious • Ford v Ferrari • Initial D",
            genre = MovieGenre.ACTION,
            primaryColorArgb = 0xFFFF5E1A,
            accentColorArgb = 0xFF00D4FF,
            frameStyle = FrameOverlayStyle.RACE_COCKPIT_HUD,
            frameLabel = "HUD Kokpit Balap",
            stickers = listOf(
                StickerTemplate("sf_1", "speed_furious", "Tachometer 9K", "9000 RPM", "REDLINE", StickerVisualKind.RACE_TACHOMETER, 0xFFFF5E1A, 0xFF00D4FF, 1.0f),
                StickerTemplate("sf_2", "speed_furious", "Semburan Nitro", "NOS BOOST", "+250 HP", StickerVisualKind.RACE_NITRO_FLAME, 0xFF00D4FF, 0xFFFF5E1A, 1.5f),
                StickerTemplate("sf_3", "speed_furious", "Bendera Finish", "DRIFT KING", "STAGE 01", StickerVisualKind.RACE_CHECKERED_FLAG, 0xFFFFFFFF, 0xFFFF5E1A, 1.4f),
                StickerTemplate("sf_4", "speed_furious", "Turbo Gauge", "2.4 BAR", "TWIN TURBO", StickerVisualKind.RACE_TURBO_GAUGE, 0xFFFFD100, 0xFFFF5E1A, 1.0f),
                StickerTemplate("sf_5", "speed_furious", "Decal Street", "MIDNIGHT", "STREET CREW", StickerVisualKind.RACE_CREW_DECAL, 0xFFFF5E1A, 0xFFFFFFFF, 1.8f)
            )
        ),

        // 12. Desert Dune
        MovieTheme(
            id = "desert_dune",
            number = 12,
            title = "Desert Dune",
            subtitle = "Epik Gurun Kosmik",
            inspirationTag = "Dune • Lawrence of Arabia",
            genre = MovieGenre.SCIFI,
            primaryColorArgb = 0xFFE8A455,
            accentColorArgb = 0xFF39A0ED,
            frameStyle = FrameOverlayStyle.DUNE_ANAMORPHIC_SAND,
            frameLabel = "Anamorphic Gurun",
            stickers = listOf(
                StickerTemplate("du_1", "desert_dune", "Gerhana Kembar", "ARRAKIS", "TWIN SUNS", StickerVisualKind.DUNE_TWIN_SUNS, 0xFFE8A455, 0xFFFF6B35, 1.0f),
                StickerTemplate("du_2", "desert_dune", "Cincin Gurun", "SHAI-HULUD", "DEEP DESERT", StickerVisualKind.DUNE_WORM_RING, 0xFFD9944A, 0xFF39A0ED, 1.0f),
                StickerTemplate("du_3", "desert_dune", "Kilau Rempah", "SPICE", "MELANGE", StickerVisualKind.DUNE_SPICE_SHIMMER, 0xFF39A0ED, 0xFFE8A455, 1.5f),
                StickerTemplate("du_4", "desert_dune", "Kompas Pasir", "SOUTH 180", "SANDSTORM", StickerVisualKind.DUNE_COMPASS_HUD, 0xFFE8A455, 0xFFFFFFFF, 1.0f),
                StickerTemplate("du_5", "desert_dune", "Epigraf Sinema", "PART TWO", "IMAX 70MM", StickerVisualKind.DUNE_EPIGRAPH_SEAL, 0xFFE8A455, 0xFF1A140E, 1.8f)
            )
        ),

        // 13. Horror Midnight
        MovieTheme(
            id = "horror_midnight",
            number = 13,
            title = "Horror Midnight",
            subtitle = "Horor Klasik & VHS 1984",
            inspirationTag = "The Conjuring • Stranger Things • Ring",
            genre = MovieGenre.CLASSIC,
            primaryColorArgb = 0xFFE6192E,
            accentColorArgb = 0xFF9BF6FF,
            frameStyle = FrameOverlayStyle.HORROR_VHS_1984,
            frameLabel = "Kamera VHS 1984",
            stickers = listOf(
                StickerTemplate("hr_1", "horror_midnight", "REC VHS 1984", "● REC", "OCT 31 1984", StickerVisualKind.HORROR_VHS_REC, 0xFFE6192E, 0xFFFFFFFF, 1.8f),
                StickerTemplate("hr_2", "horror_midnight", "Bulan Darah", "MIDNIGHT", "03:07 AM", StickerVisualKind.HORROR_BLOOD_MOON, 0xFFE6192E, 0xFFFF8A80, 1.0f),
                StickerTemplate("hr_3", "horror_midnight", "Kaset Terkutuk", "TAPE #13", "DO NOT PLAY", StickerVisualKind.HORROR_CURSED_TAPE, 0xFFCFD8DC, 0xFFE6192E, 1.6f),
                StickerTemplate("hr_4", "horror_midnight", "Peringatan", "PARANORMAL", "SIGNAL LOST", StickerVisualKind.HORROR_STATIC_WARNING, 0xFFE6192E, 0xFF9BF6FF, 1.5f),
                StickerTemplate("hr_5", "horror_midnight", "Segel Kelam", "HAUNTED", "ARCHIVE", StickerVisualKind.HORROR_MIDNIGHT_CREST, 0xFFE6192E, 0xFF212121, 1.0f)
            )
        ),

        // 14. Pirate Seas
        MovieTheme(
            id = "pirate_seas",
            number = 14,
            title = "Pirate Seas",
            subtitle = "Samudra & Harta Karun",
            inspirationTag = "Pirates of the Caribbean • One Piece",
            genre = MovieGenre.FANTASY,
            primaryColorArgb = 0xFFD9A441,
            accentColorArgb = 0xFF2EC4B6,
            frameStyle = FrameOverlayStyle.PIRATE_NAUTICAL_MAP,
            frameLabel = "Peta Kompas Samudra",
            stickers = listOf(
                StickerTemplate("pr_1", "pirate_seas", "Kompas Kuningan", "NORTH", "DEAD RECKONING", StickerVisualKind.PIRATE_COMPASS_ROSE, 0xFFD9A441, 0xFF2EC4B6, 1.0f),
                StickerTemplate("pr_2", "pirate_seas", "Pedang Silang", "CAPTAIN", "SEVEN SEAS", StickerVisualKind.PIRATE_CUTLASS_CREST, 0xFFE6C068, 0xFFFFFFFF, 1.2f),
                StickerTemplate("pr_3", "pirate_seas", "Panji Hitam", "BLACK PEARL", "AHOY", StickerVisualKind.PIRATE_BLACK_FLAG, 0xFFFFFFFF, 0xFFD9A441, 1.4f),
                StickerTemplate("pr_4", "pirate_seas", "Koordinat Laut", "18°N 66°W", "CARIBBEAN", StickerVisualKind.PIRATE_LATITUDE_STAMP, 0xFFD9A441, 0xFF8C5828, 1.7f),
                StickerTemplate("pr_5", "pirate_seas", "Tanda Harta X", "TREASURE", "X MARKS SPOT", StickerVisualKind.PIRATE_TREASURE_X, 0xFFE63946, 0xFFD9A441, 1.0f)
            )
        ),

        // 15. Kung Fu Legend
        MovieTheme(
            id = "kungfu_legend",
            number = 15,
            title = "Kung Fu Legend",
            subtitle = "Sinema Bela Diri Klasik",
            inspirationTag = "Ip Man • Crouching Tiger • Bruce Lee",
            genre = MovieGenre.ASIA,
            primaryColorArgb = 0xFFD92626,
            accentColorArgb = 0xFFF2C14E,
            frameStyle = FrameOverlayStyle.KUNGFU_INK_SCROLL,
            frameLabel = "Gulungan Tinta Naga",
            stickers = listOf(
                StickerTemplate("kf_1", "kungfu_legend", "Cap Tinta Merah", "武", "GRANDMASTER", StickerVisualKind.KUNGFU_RED_CHOP, 0xFFD92626, 0xFFFFE5B4, 0.85f),
                StickerTemplate("kf_2", "kungfu_legend", "Sapuan Naga", "DRAGON", "FURY", StickerVisualKind.KUNGFU_DRAGON_SWOOSH, 0xFFF2C14E, 0xFFD92626, 1.4f),
                StickerTemplate("kf_3", "kungfu_legend", "Ranting Bambu", "SERENITY", "WUXIA", StickerVisualKind.KUNGFU_BAMBOO_BRANCH, 0xFF6BBF59, 0xFFF2C14E, 0.9f),
                StickerTemplate("kf_4", "kungfu_legend", "Emblem Dojo", "LEGEND", "WING CHUN", StickerVisualKind.KUNGFU_DOJO_CREST, 0xFFF2C14E, 0xFFD92626, 1.0f),
                StickerTemplate("kf_5", "kungfu_legend", "Plakat Klasik", "GOLDEN FIST", "1973 EDITION", StickerVisualKind.KUNGFU_TITLE_PLAQUE, 0xFFD92626, 0xFFF2C14E, 1.7f)
            )
        ),

        // 16. Classic Hollywood
        MovieTheme(
            id = "classic_hollywood",
            number = 16,
            title = "Classic Hollywood",
            subtitle = "Era Emas Sinema 35mm",
            inspirationTag = "La La Land • Casablanca • Academy Awards",
            genre = MovieGenre.CLASSIC,
            primaryColorArgb = 0xFFF5B841,
            accentColorArgb = 0xFFF6F7FB,
            frameStyle = FrameOverlayStyle.HOLLYWOOD_35MM_STRIP,
            frameLabel = "Seluloid 35mm Kodak",
            stickers = listOf(
                StickerTemplate("hw_1", "classic_hollywood", "Clapperboard", "SCENE 01", "TAKE 01 • DIR", StickerVisualKind.HOLLYWOOD_CLAPPER, 0xFFF6F7FB, 0xFFF5B841, 1.25f),
                StickerTemplate("hw_2", "classic_hollywood", "Bintang Walk", "STAR PREMIERE", "HOLLYWOOD", StickerVisualKind.HOLLYWOOD_AWARD_STAR, 0xFFF5B841, 0xFFFF4D6D, 1.0f),
                StickerTemplate("hw_3", "classic_hollywood", "Rol Film 35mm", "35MM PRO", "KODAK STYLE", StickerVisualKind.HOLLYWOOD_FILM_REEL, 0xFFF5B841, 0xFFE0E4EE, 1.0f),
                StickerTemplate("hw_4", "classic_hollywood", "Kartu The End", "THE END", "FIN • CINEMA", StickerVisualKind.HOLLYWOOD_THE_END, 0xFFF5B841, 0xFF1A1D27, 1.65f),
                StickerTemplate("hw_5", "classic_hollywood", "Art Deco Crest", "GRAND CINEMA", "EST. 1929", StickerVisualKind.HOLLYWOOD_DECO_CREST, 0xFFF5B841, 0xFFFFFFFF, 1.3f)
            )
        ),

        // 17. Bollywood Royale
        MovieTheme(
            id = "bollywood_royale",
            number = 17,
            title = "Bollywood Royale",
            subtitle = "Kemegahan Musikal India",
            inspirationTag = "RRR • Bajirao • Devdas",
            genre = MovieGenre.ASIA,
            primaryColorArgb = 0xFFFFB703,
            accentColorArgb = 0xFFFF006E,
            frameStyle = FrameOverlayStyle.BOLLYWOOD_GOLD_ARCH,
            frameLabel = "Gapura Emas Kerajaan",
            stickers = listOf(
                StickerTemplate("bw_1", "bollywood_royale", "Ornamen Paisley", "ROYALE", "MUMBAI", StickerVisualKind.BOLLYWOOD_PAISLEY_ARCH, 0xFFFFB703, 0xFFFF006E, 1.2f),
                StickerTemplate("bw_2", "bollywood_royale", "Karangan Bunga", "FESTIVE", "MARIGOLD", StickerVisualKind.BOLLYWOOD_MARIGOLD_GARLAND, 0xFFFF8800, 0xFFFFD100, 1.6f),
                StickerTemplate("bw_3", "bollywood_royale", "Bintang Gala", "SUPERHIT", "BLOCKBUSTER", StickerVisualKind.BOLLYWOOD_PREMIERE_STAR, 0xFFFF006E, 0xFFFFB703, 1.15f),
                StickerTemplate("bw_4", "bollywood_royale", "Mahkota Raja", "MAHARAJA", "GRAND SHOW", StickerVisualKind.BOLLYWOOD_ROYAL_CROWN, 0xFFFFB703, 0xFF9B5DE5, 1.25f),
                StickerTemplate("bw_5", "bollywood_royale", "Kilau Pesta", "LIGHTS", "CAMERA DANCE", StickerVisualKind.BOLLYWOOD_SPARKLER_BURST, 0xFFFFD100, 0xFFFF006E, 1.1f)
            )
        ),

        // 18. K-Drama Seoul
        MovieTheme(
            id = "kdrama_seoul",
            number = 18,
            title = "K-Drama Seoul",
            subtitle = "Romansa Sinema Korea",
            inspirationTag = "Parasite • Goblin • Crash Landing",
            genre = MovieGenre.ASIA,
            primaryColorArgb = 0xFFFFD166,
            accentColorArgb = 0xFFFF758F,
            frameStyle = FrameOverlayStyle.KDRAMA_CINEMA_SUBTITLE,
            frameLabel = "Subtitle K-Drama",
            stickers = listOf(
                StickerTemplate("kd_1", "kdrama_seoul", "Subtitle Kuning", "\"Hari ini indah sekali.\"", "SEOUL OST", StickerVisualKind.KDRAMA_SUBTITLE_BAR, 0xFFFFD166, 0xFFFFFFFF, 2.6f),
                StickerTemplate("kd_2", "kdrama_seoul", "Tag Episode", "EP. 01", "FINAL SCENE", StickerVisualKind.KDRAMA_EPISODE_TAG, 0xFFFFFFFF, 0xFFFF758F, 1.5f),
                StickerTemplate("kd_3", "kdrama_seoul", "Daun Ginkgo", "AUTUMN", "NAMSAN", StickerVisualKind.KDRAMA_GINKGO_LEAF, 0xFFFFC857, 0xFFE9724C, 1.1f),
                StickerTemplate("kd_4", "kdrama_seoul", "Bokeh Hati", "SARANG", "SOFT GLOW", StickerVisualKind.KDRAMA_HEART_BOKEH, 0xFFFF758F, 0xFFFFCAD4, 1.2f),
                StickerTemplate("kd_5", "kdrama_seoul", "Cap Seoul", "SEOUL FILM", "ORIGINAL", StickerVisualKind.KDRAMA_SEOUL_STAMP, 0xFFA8DADC, 0xFFFFD166, 1.3f)
            )
        ),

        // 19. Western Frontier
        MovieTheme(
            id = "western_frontier",
            number = 19,
            title = "Western Frontier",
            subtitle = "Koboi & Gurun Barat",
            inspirationTag = "The Good The Bad & The Ugly • Django",
            genre = MovieGenre.CLASSIC,
            primaryColorArgb = 0xFFD49A5A,
            accentColorArgb = 0xFFA43820,
            frameStyle = FrameOverlayStyle.WESTERN_WANTED_POSTER,
            frameLabel = "Poster Wanted Koboi",
            stickers = listOf(
                StickerTemplate("ws_1", "western_frontier", "Poster Wanted", "WANTED", "REWARD $5,000", StickerVisualKind.WESTERN_WANTED_BADGE, 0xFFE6C28B, 0xFFA43820, 0.85f),
                StickerTemplate("ws_2", "western_frontier", "Bintang Sheriff", "SHERIFF", "FRONTIER", StickerVisualKind.WESTERN_SHERIFF_STAR, 0xFFE5B84B, 0xFF6B4423, 1.0f),
                StickerTemplate("ws_3", "western_frontier", "Senja Ngarai", "HIGH NOON", "WEST 1885", StickerVisualKind.WESTERN_CANYON_SUN, 0xFFE76F51, 0xFFE9C46A, 1.3f),
                StickerTemplate("ws_4", "western_frontier", "Papan Saloon", "SALOON", "OUTLAW", StickerVisualKind.WESTERN_SALOON_PLAQUE, 0xFFD49A5A, 0xFF3E2723, 1.7f),
                StickerTemplate("ws_5", "western_frontier", "Lencana Duel", "QUICK DRAW", "LEGEND", StickerVisualKind.WESTERN_DUEL_CREST, 0xFFE9C46A, 0xFFA43820, 1.3f)
            )
        ),

        // 20. Apocalypse Wasteland
        MovieTheme(
            id = "apocalypse_wasteland",
            number = 20,
            title = "Apocalypse Wasteland",
            subtitle = "Pasca-Apokalips & Baja",
            inspirationTag = "Mad Max • Fallout • The Last of Us",
            genre = MovieGenre.SCIFI,
            primaryColorArgb = 0xFFFF6D00,
            accentColorArgb = 0xFF9EF01A,
            frameStyle = FrameOverlayStyle.WASTELAND_RUST_STEEL,
            frameLabel = "Baja Karat Wasteland",
            stickers = listOf(
                StickerTemplate("wl_1", "apocalypse_wasteland", "Roda Gigi Baja", "FURY ROAD", "V8 INTERCEPTOR", StickerVisualKind.WASTELAND_RUST_GEAR, 0xFFFF6D00, 0xFFADB5BD, 1.0f),
                StickerTemplate("wl_2", "apocalypse_wasteland", "Stensil Bio", "OUTBREAK", "SECTOR ZERO", StickerVisualKind.WASTELAND_BIOHAZARD, 0xFF9EF01A, 0xFFFF6D00, 1.0f),
                StickerTemplate("wl_3", "apocalypse_wasteland", "Indikator Bahan", "GUZZOLINE", "LOW FUEL", StickerVisualKind.WASTELAND_FUEL_GAUGE, 0xFFFF6D00, 0xFFFFD100, 1.3f),
                StickerTemplate("wl_4", "apocalypse_wasteland", "Suar Matahari", "WITNESS", "DUST STORM", StickerVisualKind.WASTELAND_FLARE_SUN, 0xFFFF9E00, 0xFFFF3D00, 1.1f),
                StickerTemplate("wl_5", "apocalypse_wasteland", "Tag Survivor", "SURVIVOR", "DAY 2026", StickerVisualKind.WASTELAND_SURVIVOR_TAG, 0xFF9EF01A, 0xFF212529, 1.7f)
            )
        )
    )

    fun findTheme(themeId: String): MovieTheme =
        themes.firstOrNull { it.id == themeId } ?: themes.first()
}
