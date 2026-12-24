package com.example.sticker

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.PlacedSticker
import com.example.model.StickerTemplate
import com.example.model.StickerVisualKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class CinemaTypefaces(
    val display: Typeface,
    val mono: Typeface,
    val body: Typeface
) {
    companion object {
        @Volatile
        private var cached: CinemaTypefaces? = null

        fun from(context: Context): CinemaTypefaces {
            cached?.let { return it }
            val created = CinemaTypefaces(
                display = runCatching { ResourcesCompat.getFont(context, R.font.oswald) }.getOrNull()
                    ?: Typeface.DEFAULT_BOLD,
                mono = runCatching { ResourcesCompat.getFont(context, R.font.jetbrains_mono) }.getOrNull()
                    ?: Typeface.MONOSPACE,
                body = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) }.getOrNull()
                    ?: Typeface.SANS_SERIF
            )
            cached = created
            return created
        }
    }
}

object CinemaStickerRenderer {

    fun drawPlacedSticker(
        canvas: Canvas,
        sticker: PlacedSticker,
        canvasWidth: Float,
        canvasHeight: Float,
        typefaces: CinemaTypefaces
    ) {
        val baseDim = min(canvasWidth, canvasHeight) * sticker.scale
        val aspect = sticker.template.aspectRatio.coerceIn(0.6f, 2.8f)
        val drawWidth = if (aspect >= 1f) baseDim * aspect.coerceAtMost(1.85f) else baseDim
        val drawHeight = if (aspect >= 1f) drawWidth / aspect else baseDim / aspect

        val cx = sticker.normX * canvasWidth
        val cy = sticker.normY * canvasHeight

        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(sticker.rotationDeg)
        if (sticker.flippedHorizontal) {
            canvas.scale(-1f, 1f)
        }
        canvas.translate(-drawWidth / 2f, -drawHeight / 2f)

        drawStickerTemplate(
            canvas = canvas,
            template = sticker.template,
            width = drawWidth,
            height = drawHeight,
            typefaces = typefaces,
            alpha = sticker.opacity,
            glow = sticker.glowIntensity
        )
        canvas.restore()
    }

    fun drawStickerTemplate(
        canvas: Canvas,
        template: StickerTemplate,
        width: Float,
        height: Float,
        typefaces: CinemaTypefaces,
        alpha: Float = 1f,
        glow: Float = 0.85f
    ) {
        if (width <= 2f || height <= 2f) return
        val primary = template.primaryColorArgb.toInt()
        val accent = template.accentColorArgb.toInt()
        val alphaInt = (alpha.coerceIn(0f, 1f) * 255).toInt()

        val saveLayerNeeded = alphaInt < 252
        if (saveLayerNeeded) {
            canvas.saveLayerAlpha(0f, 0f, width, height, alphaInt)
        }

        val s = min(width, height)
        val cx = width / 2f
        val cy = height / 2f

        when (template.kind) {
            // 1. Cyber Neo-Tokyo
            StickerVisualKind.CYBER_HUD_TARGET,
            StickerVisualKind.GALAXY_STARFIGHTER_HUD,
            StickerVisualKind.KAIJU_RADAR_LOCK,
            StickerVisualKind.SPY_CROSSHAIR,
            StickerVisualKind.DUNE_COMPASS_HUD -> drawTechReticleSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.CYBER_HOLO_TAG,
            StickerVisualKind.CYBER_GLITCH_BAR,
            StickerVisualKind.MATRIX_TERMINAL_TAG,
            StickerVisualKind.SPY_DOSSIER_TAG,
            StickerVisualKind.GOTHAM_DETECTIVE_TAG,
            StickerVisualKind.WASTELAND_SURVIVOR_TAG -> drawTechPlateSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.CYBER_VISOR -> drawCyberVisor(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.CYBER_NEON_STAMP,
            StickerVisualKind.SPY_TOP_SECRET,
            StickerVisualKind.GOTHAM_NOIR_STAMP,
            StickerVisualKind.DINO_ERA_STAMP,
            StickerVisualKind.PIRATE_LATITUDE_STAMP,
            StickerVisualKind.KDRAMA_SEOUL_STAMP -> drawCinemaStampSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            // 2. Galactic Wars
            StickerVisualKind.GALAXY_SABER -> drawPlasmaBlade(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.GALAXY_INSIGNIA,
            StickerVisualKind.HERO_STAR_CREST,
            StickerVisualKind.KAIJU_MONSTER_CREST,
            StickerVisualKind.MAGIC_LIGHTNING_CREST,
            StickerVisualKind.KUNGFU_DOJO_CREST,
            StickerVisualKind.WESTERN_DUEL_CREST -> drawHeroicCrestSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.GALAXY_HYPERDRIVE,
            StickerVisualKind.ANIME_SPARKLE_AURA,
            StickerVisualKind.MAGIC_WAND_SPARKS,
            StickerVisualKind.BOLLYWOOD_SPARKLER_BURST,
            StickerVisualKind.DUNE_SPICE_SHIMMER -> drawStarburstAuraSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.GALAXY_CRAWL_BADGE,
            StickerVisualKind.DUNE_EPIGRAPH_SEAL,
            StickerVisualKind.HOLLYWOOD_THE_END,
            StickerVisualKind.KUNGFU_TITLE_PLAQUE,
            StickerVisualKind.WESTERN_SALOON_PLAQUE,
            StickerVisualKind.MAGIC_RUNE_BANNER -> drawCinemaTitleCard(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            // 3. Titan Kaiju & Dino
            StickerVisualKind.KAIJU_CLAW_SLASH,
            StickerVisualKind.DINO_CLAW_RIP -> drawClawSlashSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.KAIJU_SEISMIC_ALERT,
            StickerVisualKind.DINO_CAUTION_STRIPE,
            StickerVisualKind.HORROR_STATIC_WARNING -> drawHazardBannerSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            StickerVisualKind.KAIJU_RADIATION_SEAL,
            StickerVisualKind.WASTELAND_BIOHAZARD -> drawRadiationBioSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            // 4. Hero Multiverse
            StickerVisualKind.HERO_COMIC_BURST,
            StickerVisualKind.ANIME_SFX_FLASH -> drawComicBurstSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            StickerVisualKind.HERO_ENERGY_SHIELD,
            StickerVisualKind.DUNE_WORM_RING,
            StickerVisualKind.SPY_GUN_BARREL -> drawConcentricRingSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.HERO_PORTAL_RING,
            StickerVisualKind.MAGIC_ARCANE_CIRCLE -> drawArcanePortalSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.HERO_SPOTLIGHT_TAG,
            StickerVisualKind.RACE_CREW_DECAL,
            StickerVisualKind.KDRAMA_EPISODE_TAG -> drawModernRibbonTag(
                canvas, width, height, primary, accent, template, typefaces
            )

            // 5. Magic, Dino, Matrix
            StickerVisualKind.MAGIC_WAX_SEAL,
            StickerVisualKind.DINO_AMBER_MEDALLION,
            StickerVisualKind.DINO_TREX_BADGE,
            StickerVisualKind.MATRIX_OVERRIDE_SEAL,
            StickerVisualKind.HORROR_MIDNIGHT_CREST -> drawMedallionSealSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.MATRIX_CODE_BLOCK -> drawMatrixCodeBlock(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.MATRIX_DUAL_PILL -> drawMatrixDualPill(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.MATRIX_WIRE_CUBE -> drawWireframeCube(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            // 8-9. Spy & Gotham
            StickerVisualKind.SPY_BOWTIE_CREST -> drawBowtieCrest(
                canvas, width, height, primary, accent, template, typefaces
            )

            StickerVisualKind.GOTHAM_BAT_SIGNAL,
            StickerVisualKind.DUNE_TWIN_SUNS,
            StickerVisualKind.HORROR_BLOOD_MOON,
            StickerVisualKind.WESTERN_CANYON_SUN,
            StickerVisualKind.WASTELAND_FLARE_SUN -> drawCelestialDiscSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.GOTHAM_WING_CREST -> drawShadowWingCrest(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.GOTHAM_GOTHIC_ARCH,
            StickerVisualKind.BOLLYWOOD_PAISLEY_ARCH,
            StickerVisualKind.HOLLYWOOD_DECO_CREST -> drawOrnateArchSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            // 10. Anime & K-Drama
            StickerVisualKind.ANIME_SAKURA_CLUSTER,
            StickerVisualKind.KDRAMA_GINKGO_LEAF,
            StickerVisualKind.KUNGFU_BAMBOO_BRANCH -> drawBotanicalCinemaSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            StickerVisualKind.ANIME_SUN_CLOUD -> drawAnimeCloudSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            StickerVisualKind.ANIME_FILM_SLATE,
            StickerVisualKind.HOLLYWOOD_CLAPPER -> drawClapperboardSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            // 11. Speed Furious & Wasteland
            StickerVisualKind.RACE_TACHOMETER,
            StickerVisualKind.RACE_TURBO_GAUGE,
            StickerVisualKind.WASTELAND_FUEL_GAUGE -> drawGaugeDialSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.RACE_NITRO_FLAME,
            StickerVisualKind.KUNGFU_DRAGON_SWOOSH -> drawDynamicFlameSwoosh(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.RACE_CHECKERED_FLAG -> drawCheckeredFlagSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            // 13. Horror
            StickerVisualKind.HORROR_VHS_REC,
            StickerVisualKind.HORROR_CURSED_TAPE -> drawVhsRecSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            // 14. Pirate
            StickerVisualKind.PIRATE_COMPASS_ROSE -> drawCompassRoseSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.PIRATE_CUTLASS_CREST,
            StickerVisualKind.PIRATE_BLACK_FLAG,
            StickerVisualKind.PIRATE_TREASURE_X -> drawPirateEmblemSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            // 15. Kung Fu
            StickerVisualKind.KUNGFU_RED_CHOP -> drawRedInkChopSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            // 16-17. Hollywood & Bollywood
            StickerVisualKind.HOLLYWOOD_AWARD_STAR,
            StickerVisualKind.BOLLYWOOD_PREMIERE_STAR,
            StickerVisualKind.WESTERN_SHERIFF_STAR -> drawCinemaStarBadge(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            StickerVisualKind.HOLLYWOOD_FILM_REEL,
            StickerVisualKind.WASTELAND_RUST_GEAR -> drawReelOrGearSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            StickerVisualKind.BOLLYWOOD_MARIGOLD_GARLAND -> drawGarlandSticker(
                canvas, width, height, primary, accent, template, typefaces
            )

            StickerVisualKind.BOLLYWOOD_ROYAL_CROWN -> drawRoyalCrownSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            // 18. K-Drama
            StickerVisualKind.KDRAMA_SUBTITLE_BAR -> drawKdramaSubtitleBar(
                canvas, width, height, primary, accent, template, typefaces
            )

            StickerVisualKind.KDRAMA_HEART_BOKEH -> drawHeartBokehSticker(
                canvas, width, height, primary, accent, template, typefaces, glow
            )

            // 19. Western
            StickerVisualKind.WESTERN_WANTED_BADGE -> drawWantedPosterSticker(
                canvas, width, height, primary, accent, template, typefaces
            )
        }

        if (saveLayerNeeded) {
            canvas.restore()
        }
    }

    private fun strokePaint(color: Int, width: Float, glowRadius: Float = 0f, glowColor: Int = color): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.color = color
            strokeWidth = width.coerceAtLeast(1.2f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            if (glowRadius > 0.5f) {
                setShadowLayer(glowRadius, 0f, 0f, glowColor)
            }
        }

    private fun fillPaint(color: Int, glowRadius: Float = 0f, glowColor: Int = color): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            this.color = color
            if (glowRadius > 0.5f) {
                setShadowLayer(glowRadius, 0f, 0f, glowColor)
            }
        }

    private fun textPaint(
        color: Int,
        size: Float,
        typeface: Typeface,
        align: Paint.Align = Paint.Align.CENTER,
        shadowColor: Int = Color.argb(180, 0, 0, 0)
    ): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size.coerceAtLeast(6f)
        this.typeface = typeface
        textAlign = align
        letterSpacing = 0.08f
        setShadowLayer(size * 0.16f, 0f, size * 0.06f, shadowColor)
    }

    private fun drawTechReticleSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.42f

        // Subtle radar backdrop disc
        canvas.drawCircle(cx, cy, r, fillPaint(Color.argb(85, 8, 12, 18)))

        // Outer segmented arc rings
        val outerRing = strokePaint(primary, s * 0.025f, s * 0.04f * glow)
        val oval = RectF(cx - r, cy - r, cx + r, cy + r)
        for (i in 0 until 4) {
            canvas.drawArc(oval, i * 90f + 12f, 66f, false, outerRing)
        }

        // Inner dashed ring
        val innerR = r * 0.72f
        val dashPaint = strokePaint(accent, s * 0.018f, s * 0.03f * glow).apply {
            pathEffect = DashPathEffect(floatArrayOf(s * 0.04f, s * 0.03f), 0f)
        }
        canvas.drawCircle(cx, cy, innerR, dashPaint)

        // Crosshair ticks
        val tickPaint = strokePaint(primary, s * 0.018f)
        val gap = r * 0.28f
        canvas.drawLine(cx - r * 1.08f, cy, cx - gap, cy, tickPaint)
        canvas.drawLine(cx + gap, cy, cx + r * 1.08f, cy, tickPaint)
        canvas.drawLine(cx, cy - r * 1.08f, cx, cy - gap, tickPaint)
        canvas.drawLine(cx, cy + gap, cx, cy + r * 1.08f, tickPaint)

        // Center target dot
        canvas.drawCircle(cx, cy, s * 0.035f, fillPaint(accent, s * 0.04f * glow))

        // Corner brackets
        val b = s * 0.12f
        val bp = strokePaint(Color.WHITE, s * 0.018f)
        canvas.drawLine(cx - r, cy - r, cx - r + b, cy - r, bp)
        canvas.drawLine(cx - r, cy - r, cx - r, cy - r + b, bp)
        canvas.drawLine(cx + r, cy + r, cx + r - b, cy + r, bp)
        canvas.drawLine(cx + r, cy + r, cx + r, cy + r - b, bp)

        // Telemetry labels
        canvas.drawText(
            template.badgeText,
            cx,
            cy - innerR * 0.34f,
            textPaint(primary, s * 0.125f, tf.mono)
        )
        canvas.drawText(
            template.subText,
            cx,
            cy + innerR * 0.56f,
            textPaint(Color.WHITE, s * 0.085f, tf.mono)
        )
    }

    private fun drawTechPlateSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val pad = min(w, h) * 0.08f
        val cut = min(w, h) * 0.18f
        val path = Path().apply {
            moveTo(pad + cut, pad)
            lineTo(w - pad, pad)
            lineTo(w - pad, h - pad - cut)
            lineTo(w - pad - cut, h - pad)
            lineTo(pad, h - pad)
            lineTo(pad, pad + cut)
            close()
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(
                pad, pad, w - pad, h - pad,
                Color.argb(215, 12, 16, 26),
                Color.argb(190, 22, 26, 40),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, bgPaint)
        canvas.drawPath(path, strokePaint(primary, min(w, h) * 0.028f, min(w, h) * 0.05f * glow))

        // Left accent stripe
        canvas.drawRect(
            pad + min(w, h) * 0.07f,
            pad + cut * 0.85f,
            pad + min(w, h) * 0.12f,
            h - pad - min(w, h) * 0.09f,
            fillPaint(accent)
        )

        // Mini barcode lines top-right
        val barPaint = fillPaint(Color.argb(190, 255, 255, 255))
        var bx = w - pad - w * 0.24f
        val widths = floatArrayOf(0.015f, 0.008f, 0.022f, 0.01f, 0.018f, 0.009f)
        for (wf in widths) {
            val bw = w * wf
            canvas.drawRect(bx, pad + h * 0.14f, bx + bw, pad + h * 0.28f, barPaint)
            bx += bw + w * 0.012f
        }

        canvas.drawText(
            template.badgeText,
            w * 0.53f,
            h * 0.56f,
            textPaint(Color.WHITE, h * 0.28f, tf.display)
        )
        canvas.drawText(
            template.subText,
            w * 0.53f,
            h * 0.78f,
            textPaint(primary, h * 0.14f, tf.mono)
        )
    }

    private fun drawCyberVisor(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val pad = min(w, h) * 0.08f
        val path = Path().apply {
            moveTo(pad, h * 0.24f)
            lineTo(w * 0.18f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.12f)
            lineTo(w - pad, h * 0.24f)
            lineTo(w * 0.90f, h * 0.82f)
            lineTo(w * 0.58f, h * 0.74f)
            lineTo(w * 0.50f, h * 0.56f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.10f, h * 0.82f)
            close()
        }
        val lensPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                Color.argb(190, Color.red(primary), Color.green(primary), Color.blue(primary)),
                Color.argb(180, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, lensPaint)
        canvas.drawPath(path, strokePaint(Color.WHITE, h * 0.032f, h * 0.06f * glow, primary))

        // Specular neon sheen lines
        val sheen = strokePaint(Color.argb(180, 255, 255, 255), h * 0.028f)
        canvas.drawLine(w * 0.18f, h * 0.26f, w * 0.34f, h * 0.62f, sheen)
        canvas.drawLine(w * 0.25f, h * 0.22f, w * 0.39f, h * 0.54f, sheen)

        canvas.drawText(template.badgeText, w * 0.5f, h * 0.46f, textPaint(Color.WHITE, h * 0.19f, tf.display))
    }

    private fun drawCinemaStampSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val pad = min(w, h) * 0.10f
        val rect = RectF(pad, pad, w - pad, h - pad)
        val r = min(w, h) * 0.10f

        canvas.save()
        canvas.rotate(-5f, w / 2f, h / 2f)
        canvas.drawRoundRect(rect, r, r, fillPaint(Color.argb(115, 10, 10, 14)))
        canvas.drawRoundRect(rect, r, r, strokePaint(primary, min(w, h) * 0.045f, min(w, h) * 0.04f * glow))

        val inset = min(w, h) * 0.075f
        val innerRect = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
        canvas.drawRoundRect(innerRect, r * 0.5f, r * 0.5f, strokePaint(accent, min(w, h) * 0.018f))

        canvas.drawText(
            template.badgeText,
            w / 2f,
            h * 0.54f,
            textPaint(primary, min(w, h) * 0.24f, tf.display)
        )
        canvas.drawText(
            template.subText,
            w / 2f,
            h * 0.74f,
            textPaint(Color.WHITE, min(w, h) * 0.12f, tf.mono)
        )
        canvas.restore()
    }

    private fun drawPlasmaBlade(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val cx = w * 0.5f
        // Outer plasma glow beam
        canvas.drawLine(
            cx, h * 0.10f, cx, h * 0.70f,
            strokePaint(Color.argb(130, Color.red(primary), Color.green(primary), Color.blue(primary)), w * 0.22f, w * 0.18f * glow, primary)
        )
        // Bright white core beam
        canvas.drawLine(
            cx, h * 0.10f, cx, h * 0.70f,
            strokePaint(Color.WHITE, w * 0.085f, w * 0.08f * glow, primary)
        )
        // Metallic hilt
        val hiltRect = RectF(cx - w * 0.095f, h * 0.69f, cx + w * 0.095f, h * 0.93f)
        canvas.drawRoundRect(hiltRect, w * 0.03f, w * 0.03f, fillPaint(Color.rgb(55, 62, 74)))
        canvas.drawRoundRect(hiltRect, w * 0.03f, w * 0.03f, strokePaint(Color.LTGRAY, w * 0.018f))
        // Grip rings & emitter accent
        canvas.drawRect(cx - w * 0.12f, h * 0.68f, cx + w * 0.12f, h * 0.72f, fillPaint(accent))
        for (i in 0..3) {
            val gy = h * (0.76f + i * 0.036f)
            canvas.drawLine(cx - w * 0.08f, gy, cx + w * 0.08f, gy, strokePaint(Color.BLACK, w * 0.022f))
        }
        canvas.drawText(template.badgeText, cx, h * 0.98f, textPaint(primary, w * 0.16f, tf.display))
    }

    private fun drawHeroicCrestSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.43f

        val shield = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.85f, cy - r * 0.58f)
            lineTo(cx + r * 0.72f, cy + r * 0.35f)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.72f, cy + r * 0.35f)
            lineTo(cx - r * 0.85f, cy - r * 0.58f)
            close()
        }

        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx, cy - r, cx, cy + r,
                Color.argb(230, 18, 22, 34),
                Color.argb(235, 36, 40, 56),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(shield, bg)
        canvas.drawPath(shield, strokePaint(primary, s * 0.042f, s * 0.05f * glow))

        // Inner lightning / star emblem
        val bolt = Path().apply {
            moveTo(cx + s * 0.04f, cy - r * 0.55f)
            lineTo(cx - s * 0.11f, cy - r * 0.05f)
            lineTo(cx + s * 0.02f, cy - r * 0.05f)
            lineTo(cx - s * 0.06f, cy + r * 0.35f)
            lineTo(cx + s * 0.12f, cy - r * 0.16f)
            lineTo(cx - s * 0.01f, cy - r * 0.16f)
            close()
        }
        canvas.drawPath(bolt, fillPaint(accent, s * 0.03f * glow))

        canvas.drawText(template.badgeText, cx, cy + r * 0.58f, textPaint(Color.WHITE, s * 0.145f, tf.display))
        canvas.drawText(template.subText, cx, cy + r * 0.78f, textPaint(primary, s * 0.082f, tf.mono))
    }

    private fun drawStarburstAuraSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val cx = w / 2f
        val cy = h / 2f
        val s = min(w, h)
        val rayPaint = strokePaint(primary, s * 0.025f, s * 0.04f * glow)
        for (i in 0 until 16) {
            val angle = (i * 22.5) * PI / 180.0
            val r1 = s * if (i % 2 == 0) 0.16f else 0.24f
            val r2 = s * if (i % 2 == 0) 0.46f else 0.36f
            canvas.drawLine(
                cx + (cos(angle) * r1).toFloat(),
                cy + (sin(angle) * r1).toFloat(),
                cx + (cos(angle) * r2).toFloat(),
                cy + (sin(angle) * r2).toFloat(),
                rayPaint
            )
        }
        // 4-point cinema sparkle star
        val star = Path().apply {
            moveTo(cx, cy - s * 0.36f)
            quadTo(cx, cy, cx + s * 0.36f, cy)
            quadTo(cx, cy, cx, cy + s * 0.36f)
            quadTo(cx, cy, cx - s * 0.36f, cy)
            quadTo(cx, cy, cx, cy - s * 0.36f)
            close()
        }
        canvas.drawPath(star, fillPaint(accent, s * 0.06f * glow, primary))
        canvas.drawText(template.badgeText, cx, cy + s * 0.06f, textPaint(Color.WHITE, s * 0.18f, tf.display))
        canvas.drawText(template.subText, cx, cy + s * 0.24f, textPaint(primary, s * 0.095f, tf.mono))
    }

    private fun drawCinemaTitleCard(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val pad = min(w, h) * 0.08f
        val rect = RectF(pad, pad, w - pad, h - pad)
        canvas.drawRoundRect(rect, min(w, h) * 0.06f, min(w, h) * 0.06f, fillPaint(Color.argb(210, 12, 12, 16)))
        canvas.drawRoundRect(rect, min(w, h) * 0.06f, min(w, h) * 0.06f, strokePaint(primary, min(w, h) * 0.03f, min(w, h) * 0.04f * glow))

        // Top & bottom cinema rules
        val ruleY1 = pad + h * 0.16f
        val ruleY2 = h - pad - h * 0.16f
        val rp = strokePaint(primary, min(w, h) * 0.018f)
        canvas.drawLine(pad + w * 0.08f, ruleY1, w - pad - w * 0.08f, ruleY1, rp)
        canvas.drawLine(pad + w * 0.08f, ruleY2, w - pad - w * 0.08f, ruleY2, rp)

        canvas.drawText(template.badgeText, w / 2f, h * 0.56f, textPaint(primary, h * 0.32f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.77f, textPaint(Color.WHITE, h * 0.125f, tf.mono))
    }

    private fun drawClawSlashSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        for (i in -1..1) {
            val offset = i * s * 0.16f
            val path = Path().apply {
                moveTo(w * 0.16f + offset, h * 0.14f)
                quadTo(w * 0.50f + offset * 0.6f, h * 0.44f, w * 0.76f + offset, h * 0.84f)
                quadTo(w * 0.44f + offset * 0.5f, h * 0.52f, w * 0.16f + offset, h * 0.14f)
                close()
            }
            canvas.drawPath(path, fillPaint(primary, s * 0.05f * glow))
            canvas.drawPath(path, strokePaint(accent, s * 0.016f))
        }
        canvas.drawText(template.badgeText, w * 0.5f, h * 0.58f, textPaint(Color.WHITE, s * 0.22f, tf.display))
        canvas.drawText(template.subText, w * 0.5f, h * 0.74f, textPaint(accent, s * 0.11f, tf.mono))
    }

    private fun drawHazardBannerSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val pad = h * 0.08f
        val rect = RectF(pad, pad, w - pad, h - pad)
        canvas.drawRoundRect(rect, h * 0.08f, h * 0.08f, fillPaint(Color.rgb(20, 20, 24)))
        canvas.drawRoundRect(rect, h * 0.08f, h * 0.08f, strokePaint(primary, h * 0.045f))

        // Top & bottom hazard diagonal stripes
        val stripeH = h * 0.16f
        val stripePaint = fillPaint(primary)
        val step = h * 0.24f
        var x = pad
        while (x < w - pad) {
            val pTop = Path().apply {
                moveTo(x, pad)
                lineTo((x + step * 0.5f).coerceAtMost(w - pad), pad)
                lineTo((x + step * 0.3f).coerceAtMost(w - pad), pad + stripeH)
                lineTo((x - step * 0.2f).coerceAtLeast(pad), pad + stripeH)
                close()
            }
            canvas.drawPath(pTop, stripePaint)
            x += step
        }

        canvas.drawText(template.badgeText, w / 2f, h * 0.62f, textPaint(accent, h * 0.30f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.84f, textPaint(Color.WHITE, h * 0.14f, tf.mono))
    }

    private fun drawRadiationBioSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.42f

        canvas.drawCircle(cx, cy, r, fillPaint(Color.argb(200, 14, 16, 20)))
        canvas.drawCircle(cx, cy, r, strokePaint(primary, s * 0.04f, s * 0.05f * glow))

        val wedgeOval = RectF(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f)
        val wedgePaint = fillPaint(accent)
        for (i in 0 until 3) {
            canvas.drawArc(wedgeOval, i * 120f - 30f, 60f, true, wedgePaint)
        }
        canvas.drawCircle(cx, cy, r * 0.28f, fillPaint(Color.rgb(16, 18, 24)))
        canvas.drawCircle(cx, cy, r * 0.14f, fillPaint(primary))

        canvas.drawText(template.badgeText, cx, cy + r * 0.66f, textPaint(Color.WHITE, s * 0.14f, tf.display))
    }

    private fun drawComicBurstSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val cx = w / 2f
        val cy = h / 2f
        val rx = w * 0.46f
        val ry = h * 0.45f
        val points = 16
        val path = Path()
        for (i in 0 until points * 2) {
            val angle = i * PI / points
            val scale = if (i % 2 == 0) 1.0f else 0.66f
            val px = cx + (cos(angle) * rx * scale).toFloat()
            val py = cy + (sin(angle) * ry * scale).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()

        // Comic drop shadow
        canvas.save()
        canvas.translate(w * 0.03f, h * 0.04f)
        canvas.drawPath(path, fillPaint(Color.BLACK))
        canvas.restore()

        canvas.drawPath(path, fillPaint(primary))
        canvas.drawPath(path, strokePaint(Color.BLACK, min(w, h) * 0.035f))

        canvas.save()
        canvas.rotate(-8f, cx, cy)
        canvas.drawText(template.badgeText, cx, cy + min(w, h) * 0.10f, textPaint(accent, min(w, h) * 0.30f, tf.display))
        canvas.drawText(template.subText, cx, cy + min(w, h) * 0.25f, textPaint(Color.BLACK, min(w, h) * 0.10f, tf.mono, shadowColor = Color.TRANSPARENT))
        canvas.restore()
    }

    private fun drawConcentricRingSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.43f

        canvas.drawCircle(cx, cy, r, fillPaint(Color.argb(170, 12, 14, 20)))
        canvas.drawCircle(cx, cy, r, strokePaint(primary, s * 0.055f, s * 0.05f * glow))
        canvas.drawCircle(cx, cy, r * 0.72f, strokePaint(accent, s * 0.038f))
        canvas.drawCircle(cx, cy, r * 0.44f, strokePaint(Color.WHITE, s * 0.022f))

        // Aperture iris spiral blades
        val bladePaint = strokePaint(Color.argb(140, 255, 255, 255), s * 0.015f)
        for (i in 0 until 8) {
            val a = i * 45.0 * PI / 180.0
            canvas.drawLine(
                cx + (cos(a) * r * 0.44f).toFloat(),
                cy + (sin(a) * r * 0.44f).toFloat(),
                cx + (cos(a + 0.45) * r * 0.94f).toFloat(),
                cy + (sin(a + 0.45) * r * 0.94f).toFloat(),
                bladePaint
            )
        }

        canvas.drawText(template.badgeText, cx, cy + s * 0.04f, textPaint(Color.WHITE, s * 0.15f, tf.display))
        canvas.drawText(template.subText, cx, cy + s * 0.18f, textPaint(primary, s * 0.085f, tf.mono))
    }

    private fun drawArcanePortalSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.42f

        // Fiery/arcane glowing ring
        canvas.drawCircle(cx, cy, r, strokePaint(primary, s * 0.04f, s * 0.09f * glow, accent))
        canvas.drawCircle(cx, cy, r * 0.82f, strokePaint(accent, s * 0.02f, s * 0.04f * glow))

        // Inscribed sacred star polygon (two rotated triangles)
        for (rot in floatArrayOf(0f, 60f)) {
            canvas.save()
            canvas.rotate(rot, cx, cy)
            val tri = Path()
            for (i in 0 until 3) {
                val a = (i * 120.0 - 90.0) * PI / 180.0
                val x = cx + (cos(a) * r * 0.80f).toFloat()
                val y = cy + (sin(a) * r * 0.80f).toFloat()
                if (i == 0) tri.moveTo(x, y) else tri.lineTo(x, y)
            }
            tri.close()
            canvas.drawPath(tri, strokePaint(primary, s * 0.022f))
            canvas.restore()
        }

        // Orbiting spark dots
        val dotPaint = fillPaint(Color.WHITE, s * 0.04f * glow, primary)
        for (i in 0 until 12) {
            val a = i * 30.0 * PI / 180.0
            canvas.drawCircle(
                cx + (cos(a) * r * 0.91f).toFloat(),
                cy + (sin(a) * r * 0.91f).toFloat(),
                s * 0.018f,
                dotPaint
            )
        }

        canvas.drawText(template.badgeText, cx, cy + s * 0.05f, textPaint(Color.WHITE, s * 0.16f, tf.display))
        canvas.drawText(template.subText, cx, cy + s * 0.19f, textPaint(primary, s * 0.085f, tf.mono))
    }

    private fun drawModernRibbonTag(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val pad = h * 0.10f
        val rect = RectF(pad, pad, w - pad, h - pad)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, primary, accent, Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(rect, h * 0.20f, h * 0.20f, bg)
        canvas.drawRoundRect(rect, h * 0.20f, h * 0.20f, strokePaint(Color.WHITE, h * 0.035f))

        canvas.drawText(template.badgeText, w / 2f, h * 0.56f, textPaint(Color.WHITE, h * 0.30f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.78f, textPaint(Color.argb(235, 255, 255, 255), h * 0.14f, tf.mono))
    }

    private fun drawMedallionSealSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.43f

        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy - r * 0.2f, r * 1.1f, primary, accent, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, r, bg)
        canvas.drawCircle(cx, cy, r, strokePaint(Color.argb(230, 255, 240, 200), s * 0.036f, s * 0.04f * glow))
        canvas.drawCircle(cx, cy, r * 0.80f, strokePaint(Color.argb(180, 255, 255, 255), s * 0.016f))

        canvas.drawText(template.badgeText, cx, cy + s * 0.04f, textPaint(Color.WHITE, s * 0.16f, tf.display))
        canvas.drawText(template.subText, cx, cy + s * 0.20f, textPaint(Color.argb(235, 255, 245, 220), s * 0.088f, tf.mono))
    }

    private fun drawMatrixCodeBlock(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val pad = h * 0.08f
        val rect = RectF(pad, pad, w - pad, h - pad)
        canvas.drawRoundRect(rect, h * 0.08f, h * 0.08f, fillPaint(Color.argb(215, 4, 16, 8)))
        canvas.drawRoundRect(rect, h * 0.08f, h * 0.08f, strokePaint(primary, h * 0.028f, h * 0.06f * glow))

        val codePaint = textPaint(Color.argb(140, 0, 255, 102), h * 0.13f, tf.mono, shadowColor = Color.TRANSPARENT)
        val rows = listOf("01 10 11 00 10 01", "10 01 01 11 00 10", "11 00 10 01 11 01")
        rows.forEachIndexed { idx, line ->
            canvas.drawText(line, w / 2f, h * (0.28f + idx * 0.22f), codePaint)
        }
        canvas.drawText(template.badgeText, w / 2f, h * 0.56f, textPaint(Color.WHITE, h * 0.26f, tf.mono))
        canvas.drawText(template.subText, w / 2f, h * 0.80f, textPaint(primary, h * 0.14f, tf.mono))
    }

    private fun drawMatrixDualPill(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val pillW = w * 0.36f
        val pillH = h * 0.26f

        canvas.save()
        canvas.rotate(-22f, w * 0.32f, h * 0.44f)
        val leftRect = RectF(w * 0.14f, h * 0.31f, w * 0.14f + pillW, h * 0.31f + pillH)
        canvas.drawRoundRect(leftRect, pillH / 2f, pillH / 2f, fillPaint(primary, h * 0.06f * glow))
        canvas.drawRoundRect(leftRect, pillH / 2f, pillH / 2f, strokePaint(Color.WHITE, h * 0.02f))
        canvas.restore()

        canvas.save()
        canvas.rotate(22f, w * 0.68f, h * 0.44f)
        val rightRect = RectF(w * 0.50f, h * 0.31f, w * 0.50f + pillW, h * 0.31f + pillH)
        canvas.drawRoundRect(rightRect, pillH / 2f, pillH / 2f, fillPaint(accent, h * 0.06f * glow))
        canvas.drawRoundRect(rightRect, pillH / 2f, pillH / 2f, strokePaint(Color.WHITE, h * 0.02f))
        canvas.restore()

        canvas.drawText(template.badgeText, w / 2f, h * 0.82f, textPaint(Color.WHITE, h * 0.20f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.95f, textPaint(Color.rgb(0, 255, 102), h * 0.11f, tf.mono))
    }

    private fun drawWireframeCube(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val d = s * 0.25f
        val off = s * 0.11f
        val p = strokePaint(primary, s * 0.028f, s * 0.05f * glow)

        val r1 = RectF(cx - d - off * 0.5f, cy - d - off * 0.5f, cx + d - off * 0.5f, cy + d - off * 0.5f)
        val r2 = RectF(cx - d + off * 0.5f, cy - d + off * 0.5f, cx + d + off * 0.5f, cy + d + off * 0.5f)
        canvas.drawRect(r1, p)
        canvas.drawRect(r2, strokePaint(accent, s * 0.022f))
        canvas.drawLine(r1.left, r1.top, r2.left, r2.top, p)
        canvas.drawLine(r1.right, r1.top, r2.right, r2.top, p)
        canvas.drawLine(r1.left, r1.bottom, r2.left, r2.bottom, p)
        canvas.drawLine(r1.right, r1.bottom, r2.right, r2.bottom, p)

        canvas.drawText(template.badgeText, cx, cy + s * 0.04f, textPaint(Color.WHITE, s * 0.14f, tf.mono))
    }

    private fun drawBowtieCrest(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val cx = w / 2f
        val cy = h * 0.42f
        val bw = w * 0.36f
        val bh = h * 0.22f
        val path = Path().apply {
            moveTo(cx - bw, cy - bh)
            lineTo(cx, cy - bh * 0.35f)
            lineTo(cx + bw, cy - bh)
            lineTo(cx + bw, cy + bh)
            lineTo(cx, cy + bh * 0.35f)
            lineTo(cx - bw, cy + bh)
            close()
        }
        canvas.drawPath(path, fillPaint(Color.rgb(18, 20, 28)))
        canvas.drawPath(path, strokePaint(accent, h * 0.032f))
        canvas.drawCircle(cx, cy, h * 0.08f, fillPaint(accent))

        canvas.drawText(template.badgeText, cx, h * 0.80f, textPaint(primary, h * 0.18f, tf.display))
        canvas.drawText(template.subText, cx, h * 0.94f, textPaint(accent, h * 0.11f, tf.mono))
    }

    private fun drawCelestialDiscSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.38f

        val grad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r * 1.15f, primary, Color.argb(30, Color.red(accent), Color.green(accent), Color.blue(accent)), Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, r * 1.1f, grad)
        canvas.drawCircle(cx, cy, r * 0.84f, fillPaint(primary, s * 0.06f * glow))

        // Dramatic eclipse / crescent cutout
        canvas.drawCircle(cx + r * 0.22f, cy - r * 0.12f, r * 0.52f, fillPaint(Color.argb(175, 14, 14, 20)))

        canvas.drawText(template.badgeText, cx, cy + s * 0.10f, textPaint(Color.WHITE, s * 0.18f, tf.display))
        canvas.drawText(template.subText, cx, cy + s * 0.25f, textPaint(Color.WHITE, s * 0.095f, tf.mono))
    }

    private fun drawShadowWingCrest(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val cx = w / 2f
        val cy = h * 0.46f
        val wing = Path().apply {
            moveTo(cx, cy - h * 0.22f)
            lineTo(cx + w * 0.07f, cy - h * 0.08f)
            lineTo(cx + w * 0.44f, cy - h * 0.28f)
            lineTo(cx + w * 0.30f, cy + h * 0.14f)
            lineTo(cx + w * 0.15f, cy + h * 0.02f)
            lineTo(cx, cy + h * 0.24f)
            lineTo(cx - w * 0.15f, cy + h * 0.02f)
            lineTo(cx - w * 0.30f, cy + h * 0.14f)
            lineTo(cx - w * 0.44f, cy - h * 0.28f)
            lineTo(cx - w * 0.07f, cy - h * 0.08f)
            close()
        }
        canvas.drawPath(wing, fillPaint(Color.rgb(16, 18, 24)))
        canvas.drawPath(wing, strokePaint(primary, h * 0.032f, h * 0.06f * glow))
        canvas.drawText(template.badgeText, cx, h * 0.82f, textPaint(primary, h * 0.20f, tf.display))
        canvas.drawText(template.subText, cx, h * 0.95f, textPaint(accent, h * 0.11f, tf.mono))
    }

    private fun drawOrnateArchSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val pad = min(w, h) * 0.10f
        val arch = Path().apply {
            moveTo(pad, h - pad)
            lineTo(pad, h * 0.42f)
            quadTo(pad, pad, w / 2f, pad * 0.7f)
            quadTo(w - pad, pad, w - pad, h * 0.42f)
            lineTo(w - pad, h - pad)
            close()
        }
        canvas.drawPath(arch, fillPaint(Color.argb(185, 18, 14, 24)))
        canvas.drawPath(arch, strokePaint(primary, min(w, h) * 0.036f, min(w, h) * 0.05f * glow))
        canvas.drawCircle(w / 2f, h * 0.25f, min(w, h) * 0.055f, fillPaint(accent))

        canvas.drawText(template.badgeText, w / 2f, h * 0.58f, textPaint(primary, min(w, h) * 0.17f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.76f, textPaint(Color.WHITE, min(w, h) * 0.095f, tf.mono))
    }

    private fun drawBotanicalCinemaSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val s = min(w, h)
        val centers = listOf(
            Pair(w * 0.34f, h * 0.36f),
            Pair(w * 0.64f, h * 0.32f),
            Pair(w * 0.50f, h * 0.56f)
        )
        centers.forEachIndexed { idx, (px, py) ->
            val pr = s * (0.16f - idx * 0.015f)
            for (k in 0 until 5) {
                canvas.save()
                canvas.rotate(k * 72f + idx * 20f, px, py)
                val oval = RectF(px - pr * 0.45f, py - pr * 1.15f, px + pr * 0.45f, py - pr * 0.12f)
                canvas.drawOval(oval, fillPaint(if (idx % 2 == 0) primary else accent))
                canvas.restore()
            }
            canvas.drawCircle(px, py, pr * 0.24f, fillPaint(Color.rgb(255, 242, 180)))
        }
        canvas.drawText(template.badgeText, w / 2f, h * 0.84f, textPaint(Color.WHITE, s * 0.16f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.96f, textPaint(primary, s * 0.09f, tf.mono))
    }

    private fun drawAnimeCloudSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        // Golden sun behind cloud
        canvas.drawCircle(w * 0.68f, h * 0.34f, h * 0.22f, fillPaint(accent))
        // Stylized cel-shaded clouds
        val cloudPaint = fillPaint(Color.WHITE)
        canvas.drawCircle(w * 0.32f, h * 0.55f, h * 0.20f, cloudPaint)
        canvas.drawCircle(w * 0.50f, h * 0.48f, h * 0.25f, cloudPaint)
        canvas.drawCircle(w * 0.68f, h * 0.56f, h * 0.19f, cloudPaint)
        canvas.drawRoundRect(
            RectF(w * 0.20f, h * 0.54f, w * 0.80f, h * 0.74f),
            h * 0.12f, h * 0.12f, cloudPaint
        )
        canvas.drawText(template.badgeText, w / 2f, h * 0.66f, textPaint(primary, h * 0.19f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.90f, textPaint(Color.WHITE, h * 0.12f, tf.mono))
    }

    private fun drawClapperboardSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val pad = min(w, h) * 0.08f
        val slateTop = h * 0.32f

        // Hinged clapper top bar
        canvas.save()
        canvas.rotate(-9f, pad, slateTop)
        val topBar = RectF(pad, pad + h * 0.06f, w - pad, slateTop)
        canvas.drawRoundRect(topBar, h * 0.03f, h * 0.03f, fillPaint(Color.rgb(24, 26, 34)))
        canvas.drawRoundRect(topBar, h * 0.03f, h * 0.03f, strokePaint(primary, h * 0.022f))
        val stripeW = (w - 2 * pad) / 6f
        for (i in 0 until 6 step 2) {
            val sx = pad + i * stripeW
            val p = Path().apply {
                moveTo(sx + stripeW * 0.15f, topBar.top)
                lineTo(sx + stripeW * 0.85f, topBar.top)
                lineTo(sx + stripeW * 0.55f, topBar.bottom)
                lineTo(sx - stripeW * 0.15f, topBar.bottom)
                close()
            }
            canvas.drawPath(p, fillPaint(primary))
        }
        canvas.restore()

        // Main slate board
        val body = RectF(pad, slateTop, w - pad, h - pad)
        canvas.drawRoundRect(body, h * 0.05f, h * 0.05f, fillPaint(Color.argb(235, 16, 18, 24)))
        canvas.drawRoundRect(body, h * 0.05f, h * 0.05f, strokePaint(accent, h * 0.026f))
        canvas.drawLine(pad, slateTop + h * 0.24f, w - pad, slateTop + h * 0.24f, strokePaint(Color.argb(120, 255, 255, 255), h * 0.015f))

        canvas.drawText(template.badgeText, w / 2f, slateTop + h * 0.19f, textPaint(accent, h * 0.17f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.78f, textPaint(primary, h * 0.12f, tf.mono))
    }

    private fun drawGaugeDialSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.42f

        canvas.drawCircle(cx, cy, r, fillPaint(Color.argb(225, 14, 16, 22)))
        canvas.drawCircle(cx, cy, r, strokePaint(Color.rgb(90, 98, 118), s * 0.032f))

        val arcRect = RectF(cx - r * 0.82f, cy - r * 0.82f, cx + r * 0.82f, cy + r * 0.82f)
        canvas.drawArc(arcRect, 135f, 195f, false, strokePaint(accent, s * 0.048f, s * 0.04f * glow))
        canvas.drawArc(arcRect, 330f, 75f, false, strokePaint(primary, s * 0.055f, s * 0.05f * glow))

        // Needle pointing near redline
        val angle = (-25.0) * PI / 180.0
        canvas.drawLine(
            cx, cy,
            cx + (cos(angle) * r * 0.72f).toFloat(),
            cy + (sin(angle) * r * 0.72f).toFloat(),
            strokePaint(primary, s * 0.038f, s * 0.04f * glow)
        )
        canvas.drawCircle(cx, cy, s * 0.065f, fillPaint(Color.WHITE))

        canvas.drawText(template.badgeText, cx, cy + r * 0.56f, textPaint(Color.WHITE, s * 0.145f, tf.mono))
        canvas.drawText(template.subText, cx, cy + r * 0.76f, textPaint(primary, s * 0.095f, tf.display))
    }

    private fun drawDynamicFlameSwoosh(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val p = Path().apply {
            moveTo(w * 0.08f, h * 0.65f)
            cubicTo(w * 0.30f, h * 0.12f, w * 0.66f, h * 0.14f, w * 0.92f, h * 0.45f)
            cubicTo(w * 0.68f, h * 0.50f, w * 0.46f, h * 0.68f, w * 0.18f, h * 0.82f)
            close()
        }
        val grad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, primary, accent, Shader.TileMode.CLAMP)
            setShadowLayer(min(w, h) * 0.08f * glow, 0f, 0f, primary)
        }
        canvas.drawPath(p, grad)
        canvas.drawPath(p, strokePaint(Color.WHITE, min(w, h) * 0.022f))
        canvas.drawText(template.badgeText, w * 0.52f, h * 0.54f, textPaint(Color.WHITE, min(w, h) * 0.24f, tf.display))
        canvas.drawText(template.subText, w * 0.52f, h * 0.74f, textPaint(Color.WHITE, min(w, h) * 0.12f, tf.mono))
    }

    private fun drawCheckeredFlagSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val pad = h * 0.12f
        val cols = 6
        val rows = 3
        val cw = (w - 2 * pad) / cols
        val ch = (h * 0.54f) / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val fill = if ((r + c) % 2 == 0) primary else Color.rgb(20, 22, 28)
                canvas.drawRect(
                    pad + c * cw, pad + r * ch,
                    pad + (c + 1) * cw, pad + (r + 1) * ch,
                    fillPaint(fill)
                )
            }
        }
        canvas.drawRect(pad, pad, w - pad, pad + rows * ch, strokePaint(accent, h * 0.028f))
        canvas.drawText(template.badgeText, w / 2f, h * 0.85f, textPaint(Color.WHITE, h * 0.21f, tf.display))
    }

    private fun drawVhsRecSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val pad = h * 0.10f
        canvas.drawRoundRect(
            RectF(pad, pad, w - pad, h - pad),
            h * 0.06f, h * 0.06f,
            fillPaint(Color.argb(190, 8, 8, 12))
        )
        canvas.drawRoundRect(
            RectF(pad, pad, w - pad, h - pad),
            h * 0.06f, h * 0.06f,
            strokePaint(Color.argb(160, 255, 255, 255), h * 0.024f)
        )
        // Blinking red REC dot
        canvas.drawCircle(pad + h * 0.22f, h * 0.40f, h * 0.11f, fillPaint(primary, h * 0.08f))
        canvas.drawText(template.badgeText, w * 0.56f, h * 0.49f, textPaint(accent, h * 0.28f, tf.mono))
        canvas.drawText(template.subText, w * 0.50f, h * 0.78f, textPaint(Color.argb(210, 230, 230, 230), h * 0.16f, tf.mono))
    }

    private fun drawCompassRoseSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.42f

        canvas.drawCircle(cx, cy, r, fillPaint(Color.argb(195, 22, 18, 14)))
        canvas.drawCircle(cx, cy, r, strokePaint(primary, s * 0.036f, s * 0.04f * glow))

        // 4 cardinal needles
        for (i in 0 until 4) {
            canvas.save()
            canvas.rotate(i * 90f, cx, cy)
            val needle = Path().apply {
                moveTo(cx, cy - r * 0.85f)
                lineTo(cx + r * 0.15f, cy)
                lineTo(cx - r * 0.15f, cy)
                close()
            }
            canvas.drawPath(needle, fillPaint(if (i == 0) accent else primary))
            canvas.restore()
        }
        canvas.drawCircle(cx, cy, r * 0.14f, fillPaint(Color.WHITE))
        canvas.drawText(template.badgeText, cx, cy - r * 0.88f, textPaint(primary, s * 0.12f, tf.display))
        canvas.drawText(template.subText, cx, cy + r * 0.78f, textPaint(Color.WHITE, s * 0.085f, tf.mono))
    }

    private fun drawPirateEmblemSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.36f
        val blade = strokePaint(primary, s * 0.065f)
        canvas.drawLine(cx - r, cy - r * 0.7f, cx + r, cy + r * 0.7f, blade)
        canvas.drawLine(cx + r, cy - r * 0.7f, cx - r, cy + r * 0.7f, blade)
        canvas.drawCircle(cx, cy, r * 0.45f, fillPaint(Color.argb(220, 18, 16, 14)))
        canvas.drawCircle(cx, cy, r * 0.45f, strokePaint(accent, s * 0.03f))
        canvas.drawText(template.badgeText, cx, cy + s * 0.06f, textPaint(accent, s * 0.16f, tf.display))
        canvas.drawText(template.subText, cx, h * 0.90f, textPaint(Color.WHITE, s * 0.10f, tf.mono))
    }

    private fun drawRedInkChopSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val pad = min(w, h) * 0.10f
        val rect = RectF(pad, pad, w - pad, h - pad)
        canvas.drawRoundRect(rect, min(w, h) * 0.08f, min(w, h) * 0.08f, fillPaint(primary))
        canvas.drawRoundRect(rect, min(w, h) * 0.08f, min(w, h) * 0.08f, strokePaint(accent, min(w, h) * 0.04f))
        val inset = min(w, h) * 0.08f
        canvas.drawRect(
            rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset,
            strokePaint(Color.argb(210, 255, 240, 220), min(w, h) * 0.022f)
        )
        canvas.drawText(template.badgeText, w / 2f, h * 0.58f, textPaint(Color.WHITE, min(w, h) * 0.44f, tf.display))
        canvas.drawText(template.subText, w / 2f, h * 0.84f, textPaint(accent, min(w, h) * 0.105f, tf.mono))
    }

    private fun drawCinemaStarBadge(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val outerR = s * 0.44f
        val innerR = s * 0.21f
        val star = Path()
        for (i in 0 until 10) {
            val angle = (i * 36.0 - 90.0) * PI / 180.0
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()

        canvas.drawPath(star, fillPaint(primary, s * 0.06f * glow))
        canvas.drawPath(star, strokePaint(Color.WHITE, s * 0.025f))
        canvas.drawCircle(cx, cy, innerR * 0.72f, fillPaint(accent))

        canvas.drawText(template.badgeText, cx, cy + s * 0.05f, textPaint(Color.WHITE, s * 0.14f, tf.display))
        canvas.drawText(template.subText, cx, cy + s * 0.44f, textPaint(primary, s * 0.095f, tf.mono))
    }

    private fun drawReelOrGearSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val r = s * 0.42f

        canvas.drawCircle(cx, cy, r, fillPaint(Color.argb(215, 22, 24, 30)))
        canvas.drawCircle(cx, cy, r, strokePaint(primary, s * 0.045f))

        // 5 reel cutouts
        for (i in 0 until 5) {
            val a = i * 72.0 * PI / 180.0
            canvas.drawCircle(
                cx + (cos(a) * r * 0.56f).toFloat(),
                cy + (sin(a) * r * 0.56f).toFloat(),
                r * 0.19f,
                fillPaint(Color.argb(200, 10, 11, 14))
            )
            canvas.drawCircle(
                cx + (cos(a) * r * 0.56f).toFloat(),
                cy + (sin(a) * r * 0.56f).toFloat(),
                r * 0.19f,
                strokePaint(accent, s * 0.018f)
            )
        }
        canvas.drawCircle(cx, cy, r * 0.22f, fillPaint(primary))
        canvas.drawText(template.badgeText, cx, cy + r * 0.78f, textPaint(Color.WHITE, s * 0.135f, tf.display))
    }

    private fun drawGarlandSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val count = 7
        for (i in 0 until count) {
            val t = i.toFloat() / (count - 1)
            val px = w * (0.12f + t * 0.76f)
            val sag = sin(t * PI).toFloat() * h * 0.34f
            val py = h * 0.22f + sag
            canvas.drawCircle(px, py, min(w, h) * 0.14f, fillPaint(if (i % 2 == 0) primary else accent))
            canvas.drawCircle(px, py, min(w, h) * 0.06f, fillPaint(Color.rgb(255, 245, 200)))
        }
        canvas.drawText(template.badgeText, w / 2f, h * 0.86f, textPaint(accent, h * 0.22f, tf.display))
    }

    private fun drawRoyalCrownSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val crown = Path().apply {
            moveTo(w * 0.14f, h * 0.68f)
            lineTo(w * 0.18f, h * 0.26f)
            lineTo(w * 0.36f, h * 0.46f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.64f, h * 0.46f)
            lineTo(w * 0.82f, h * 0.26f)
            lineTo(w * 0.86f, h * 0.68f)
            close()
        }
        canvas.drawPath(crown, fillPaint(primary, min(w, h) * 0.05f * glow))
        canvas.drawPath(crown, strokePaint(Color.WHITE, min(w, h) * 0.022f))
        canvas.drawCircle(w * 0.50f, h * 0.54f, min(w, h) * 0.065f, fillPaint(accent))
        canvas.drawText(template.badgeText, w / 2f, h * 0.88f, textPaint(Color.WHITE, h * 0.19f, tf.display))
    }

    private fun drawKdramaSubtitleBar(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val rect = RectF(w * 0.04f, h * 0.18f, w * 0.96f, h * 0.84f)
        canvas.drawRoundRect(rect, h * 0.16f, h * 0.16f, fillPaint(Color.argb(175, 10, 10, 14)))
        canvas.drawText(template.badgeText, w / 2f, h * 0.58f, textPaint(primary, h * 0.34f, tf.body))
        canvas.drawText(template.subText, w / 2f, h * 0.78f, textPaint(accent, h * 0.15f, tf.mono))
    }

    private fun drawHeartBokehSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces,
        glow: Float
    ) {
        val s = min(w, h)
        val cx = w / 2f
        val cy = h * 0.46f
        val r = s * 0.28f

        // Soft ambient bokeh orbs
        canvas.drawCircle(cx - r * 0.8f, cy - r * 0.5f, r * 0.45f, fillPaint(Color.argb(95, Color.red(accent), Color.green(accent), Color.blue(accent))))
        canvas.drawCircle(cx + r * 0.85f, cy + r * 0.2f, r * 0.38f, fillPaint(Color.argb(95, Color.red(primary), Color.green(primary), Color.blue(primary))))

        val heart = Path().apply {
            moveTo(cx, cy + r * 0.95f)
            cubicTo(cx - r * 1.35f, cy + r * 0.15f, cx - r * 1.15f, cy - r * 0.95f, cx, cy - r * 0.30f)
            cubicTo(cx + r * 1.15f, cy - r * 0.95f, cx + r * 1.35f, cy + r * 0.15f, cx, cy + r * 0.95f)
            close()
        }
        canvas.drawPath(heart, fillPaint(primary, s * 0.08f * glow))
        canvas.drawPath(heart, strokePaint(Color.WHITE, s * 0.025f))
        canvas.drawText(template.badgeText, cx, h * 0.88f, textPaint(Color.WHITE, s * 0.17f, tf.display))
    }

    private fun drawWantedPosterSticker(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        accent: Int,
        template: StickerTemplate,
        tf: CinemaTypefaces
    ) {
        val pad = min(w, h) * 0.07f
        val rect = RectF(pad, pad, w - pad, h - pad)
        canvas.drawRoundRect(rect, min(w, h) * 0.05f, min(w, h) * 0.05f, fillPaint(primary))
        canvas.drawRoundRect(rect, min(w, h) * 0.05f, min(w, h) * 0.05f, strokePaint(accent, min(w, h) * 0.042f))

        // Inner portrait window
        val win = RectF(pad + w * 0.12f, h * 0.30f, w - pad - w * 0.12f, h * 0.72f)
        canvas.drawRect(win, fillPaint(Color.argb(70, 58, 36, 18)))
        canvas.drawRect(win, strokePaint(accent, min(w, h) * 0.022f))

        canvas.drawText(template.badgeText, w / 2f, h * 0.24f, textPaint(accent, h * 0.16f, tf.display, shadowColor = Color.TRANSPARENT))
        canvas.drawText(template.subText, w / 2f, h * 0.87f, textPaint(Color.rgb(55, 28, 12), h * 0.10f, tf.mono, shadowColor = Color.TRANSPARENT))
    }
}
