package com.example.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import java.util.UUID

enum class MovieGenre(val labelId: String) {
    ALL("Semua"),
    SCIFI("Sci-Fi"),
    ACTION("Aksi"),
    FANTASY("Fantasi"),
    ASIA("Asia"),
    CLASSIC("Klasik & Noir")
}

enum class StickerVisualKind {
    // Geometric & Emblem VFX shapes rendered at infinite vector sharpness
    CYBER_HUD_TARGET,
    CYBER_HOLO_TAG,
    CYBER_VISOR,
    CYBER_GLITCH_BAR,
    CYBER_NEON_STAMP,

    GALAXY_SABER,
    GALAXY_STARFIGHTER_HUD,
    GALAXY_INSIGNIA,
    GALAXY_HYPERDRIVE,
    GALAXY_CRAWL_BADGE,

    KAIJU_CLAW_SLASH,
    KAIJU_SEISMIC_ALERT,
    KAIJU_RADIATION_SEAL,
    KAIJU_MONSTER_CREST,
    KAIJU_RADAR_LOCK,

    HERO_COMIC_BURST,
    HERO_ENERGY_SHIELD,
    HERO_PORTAL_RING,
    HERO_STAR_CREST,
    HERO_SPOTLIGHT_TAG,

    MAGIC_ARCANE_CIRCLE,
    MAGIC_LIGHTNING_CREST,
    MAGIC_WAND_SPARKS,
    MAGIC_WAX_SEAL,
    MAGIC_RUNE_BANNER,

    DINO_AMBER_MEDALLION,
    DINO_TREX_BADGE,
    DINO_CAUTION_STRIPE,
    DINO_CLAW_RIP,
    DINO_ERA_STAMP,

    MATRIX_CODE_BLOCK,
    MATRIX_DUAL_PILL,
    MATRIX_WIRE_CUBE,
    MATRIX_TERMINAL_TAG,
    MATRIX_OVERRIDE_SEAL,

    SPY_GUN_BARREL,
    SPY_TOP_SECRET,
    SPY_CROSSHAIR,
    SPY_BOWTIE_CREST,
    SPY_DOSSIER_TAG,

    GOTHAM_BAT_SIGNAL,
    GOTHAM_WING_CREST,
    GOTHAM_DETECTIVE_TAG,
    GOTHAM_GOTHIC_ARCH,
    GOTHAM_NOIR_STAMP,

    ANIME_SAKURA_CLUSTER,
    ANIME_SFX_FLASH,
    ANIME_SUN_CLOUD,
    ANIME_FILM_SLATE,
    ANIME_SPARKLE_AURA,

    RACE_TACHOMETER,
    RACE_NITRO_FLAME,
    RACE_CHECKERED_FLAG,
    RACE_TURBO_GAUGE,
    RACE_CREW_DECAL,

    DUNE_TWIN_SUNS,
    DUNE_WORM_RING,
    DUNE_SPICE_SHIMMER,
    DUNE_COMPASS_HUD,
    DUNE_EPIGRAPH_SEAL,

    HORROR_VHS_REC,
    HORROR_BLOOD_MOON,
    HORROR_CURSED_TAPE,
    HORROR_STATIC_WARNING,
    HORROR_MIDNIGHT_CREST,

    PIRATE_COMPASS_ROSE,
    PIRATE_CUTLASS_CREST,
    PIRATE_BLACK_FLAG,
    PIRATE_LATITUDE_STAMP,
    PIRATE_TREASURE_X,

    KUNGFU_RED_CHOP,
    KUNGFU_DRAGON_SWOOSH,
    KUNGFU_BAMBOO_BRANCH,
    KUNGFU_DOJO_CREST,
    KUNGFU_TITLE_PLAQUE,

    HOLLYWOOD_CLAPPER,
    HOLLYWOOD_AWARD_STAR,
    HOLLYWOOD_FILM_REEL,
    HOLLYWOOD_THE_END,
    HOLLYWOOD_DECO_CREST,

    BOLLYWOOD_PAISLEY_ARCH,
    BOLLYWOOD_MARIGOLD_GARLAND,
    BOLLYWOOD_PREMIERE_STAR,
    BOLLYWOOD_ROYAL_CROWN,
    BOLLYWOOD_SPARKLER_BURST,

    KDRAMA_SUBTITLE_BAR,
    KDRAMA_EPISODE_TAG,
    KDRAMA_GINKGO_LEAF,
    KDRAMA_HEART_BOKEH,
    KDRAMA_SEOUL_STAMP,

    WESTERN_WANTED_BADGE,
    WESTERN_SHERIFF_STAR,
    WESTERN_CANYON_SUN,
    WESTERN_SALOON_PLAQUE,
    WESTERN_DUEL_CREST,

    WASTELAND_RUST_GEAR,
    WASTELAND_BIOHAZARD,
    WASTELAND_FUEL_GAUGE,
    WASTELAND_FLARE_SUN,
    WASTELAND_SURVIVOR_TAG
}

enum class FrameOverlayStyle {
    NONE,
    CYBER_HUD_FRAME,
    GALACTIC_COCKPIT,
    KAIJU_SEISMIC_MONITOR,
    HERO_COMIC_PANEL,
    MAGIC_ARCANE_BORDER,
    DINO_PARK_GATE,
    MATRIX_DIGITAL_RAIN,
    SPY_IRIS_APERTURE,
    GOTHAM_NOIR_RAIN,
    ANIME_SPEED_LINES,
    RACE_COCKPIT_HUD,
    DUNE_ANAMORPHIC_SAND,
    HORROR_VHS_1984,
    PIRATE_NAUTICAL_MAP,
    KUNGFU_INK_SCROLL,
    HOLLYWOOD_35MM_STRIP,
    BOLLYWOOD_GOLD_ARCH,
    KDRAMA_CINEMA_SUBTITLE,
    WESTERN_WANTED_POSTER,
    WASTELAND_RUST_STEEL
}

@Immutable
data class StickerTemplate(
    val id: String,
    val themeId: String,
    val name: String,
    val badgeText: String,
    val subText: String,
    val kind: StickerVisualKind,
    val primaryColorArgb: Long,
    val accentColorArgb: Long,
    val aspectRatio: Float = 1.0f // width / height
)

@Immutable
data class MovieTheme(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val inspirationTag: String,
    val genre: MovieGenre,
    val primaryColorArgb: Long,
    val accentColorArgb: Long,
    val frameStyle: FrameOverlayStyle,
    val frameLabel: String,
    val stickers: List<StickerTemplate>
)

@Immutable
data class PlacedSticker(
    val instanceId: String = UUID.randomUUID().toString(),
    val template: StickerTemplate,
    val normX: Float = 0.5f,          // 0f..1f relative to photo frame width
    val normY: Float = 0.5f,          // 0f..1f relative to photo frame height
    val scale: Float = 0.28f,         // fraction of min(width, height)
    val rotationDeg: Float = 0f,
    val opacity: Float = 1.0f,        // 0.2f..1.0f
    val flippedHorizontal: Boolean = false,
    val glowIntensity: Float = 0.85f  // 0f..1f
)

enum class FlashSetting(val label: String) {
    AUTO("Auto"),
    ON("Nyala"),
    OFF("Mati"),
    TORCH("Senter")
}

enum class TimerSetting(val seconds: Int, val label: String) {
    OFF(0, "Mati"),
    THREE(3, "3d"),
    TEN(10, "10d")
}

enum class GridOverlayMode(val label: String) {
    OFF("Mati"),
    RULE_OF_THIRDS("3×3"),
    GOLDEN_RATIO("Golden"),
    CINEMA_239("2.39:1")
}

enum class CameraAspectRatio(val label: String, val ratioValue: Float) {
    RATIO_4_3("4:3 Native", 3f / 4f), // Portrait height/width -> width/height = 3/4
    RATIO_16_9("16:9 Sinema", 9f / 16f)
}

enum class HardwareExtensionMode(val label: String, val shortLabel: String) {
    NONE("Native Murni", "NATIVE"),
    AUTO("OEM Auto", "AUTO"),
    HDR("OEM HDR", "HDR"),
    NIGHT("OEM Malam", "NIGHT"),
    BOKEH("OEM Bokeh", "BOKEH")
}

@Immutable
data class SensorTelemetry(
    val deviceModel: String = android.os.Build.MODEL ?: "Android Camera",
    val sensorMegapixels: String = "Native Max",
    val maxResolutionLabel: String = "Sensor Asli",
    val apertureLabel: String = "f/1.9",
    val focalLengthLabel: String = "24mm",
    val hardwareLevelLabel: String = "Camera2 Pro",
    val supportsUltraHdr: Boolean = false,
    val minZoom: Float = 1.0f,
    val maxZoom: Float = 6.0f,
    val currentZoom: Float = 1.0f,
    val zoomPresets: List<Float> = listOf(1.0f, 2.0f, 3.0f),
    val exposureIndex: Int = 0,
    val exposureMin: Int = -6,
    val exposureMax: Int = 6,
    val exposureStep: Float = 0.33f,
    val availableExtensions: List<HardwareExtensionMode> = listOf(HardwareExtensionMode.NONE)
)

@Immutable
data class PhotoExifInfo(
    val width: Int = 0,
    val height: Int = 0,
    val megapixels: String = "",
    val fileSizeMb: String = "",
    val cameraModel: String = "",
    val focalLength: String = "",
    val aperture: String = "",
    val iso: String = "",
    val shutterSpeed: String = "",
    val dateTaken: String = ""
)

@Immutable
data class GalleryPhotoItem(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val dateAddedSec: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)

enum class AppDestination {
    CAMERA,
    STUDIO,
    GALLERY
}
