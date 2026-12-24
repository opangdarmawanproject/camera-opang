package com.example.sticker

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.FrameOverlayStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object CinemaFrameRenderer {

    fun drawFrameOverlay(
        canvas: Canvas,
        frameStyle: FrameOverlayStyle,
        width: Float,
        height: Float,
        primaryArgb: Long,
        accentArgb: Long,
        typefaces: CinemaTypefaces
    ) {
        if (frameStyle == FrameOverlayStyle.NONE || width <= 4f || height <= 4f) return

        val primary = primaryArgb.toInt()
        val accent = accentArgb.toInt()
        val s = min(width, height)

        when (frameStyle) {
            FrameOverlayStyle.NONE -> Unit

            FrameOverlayStyle.CYBER_HUD_FRAME -> {
                drawCornerBrackets(canvas, width, height, primary, s * 0.045f, s * 0.008f)
                drawTopBottomBars(canvas, width, height, primary, accent, "NEO-TOKYO // OPTIC-LINK 2099", "REC 24FPS • NATIVE SENSOR", typefaces)
            }

            FrameOverlayStyle.GALACTIC_COCKPIT -> {
                drawCornerBrackets(canvas, width, height, primary, s * 0.055f, s * 0.007f)
                // Side cockpit wing struts
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(135, Color.red(primary), Color.green(primary), Color.blue(primary))
                    style = Paint.Style.STROKE
                    strokeWidth = s * 0.006f
                }
                canvas.drawLine(0f, height * 0.25f, width * 0.09f, height * 0.35f, p)
                canvas.drawLine(width, height * 0.25f, width * 0.91f, height * 0.35f, p)
                canvas.drawLine(0f, height * 0.75f, width * 0.09f, height * 0.65f, p)
                canvas.drawLine(width, height * 0.75f, width * 0.91f, height * 0.65f, p)
                drawTopBottomBars(canvas, width, height, accent, primary, "STARFIGHTER HUD • HYPERDRIVE READY", "SECTOR 7G // ALLIANCE", typefaces)
            }

            FrameOverlayStyle.KAIJU_SEISMIC_MONITOR -> {
                drawCornerBrackets(canvas, width, height, accent, s * 0.04f, s * 0.009f)
                // Subtle seismic waveform at bottom
                val wave = Path()
                val baseY = height * 0.92f
                wave.moveTo(width * 0.12f, baseY)
                val steps = 28
                for (i in 1..steps) {
                    val x = width * (0.12f + 0.76f * i / steps)
                    val amp = if (i % 5 == 0) s * 0.025f else s * 0.008f
                    val y = baseY + if (i % 2 == 0) -amp else amp
                    wave.lineTo(x, y)
                }
                val wp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = accent
                    strokeWidth = s * 0.005f
                }
                canvas.drawPath(wave, wp)
                drawTopBottomBars(canvas, width, height, accent, primary, "SEISMIC ALERT • KAIJU CLASS V", "PACIFIC MONITOR", typefaces)
            }

            FrameOverlayStyle.HERO_COMIC_PANEL -> {
                val border = s * 0.028f
                val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.WHITE
                    strokeWidth = border
                }
                canvas.drawRect(border / 2f, border / 2f, width - border / 2f, height - border / 2f, bp)
                val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.BLACK
                    strokeWidth = s * 0.010f
                }
                canvas.drawRect(border, border, width - border, height - border, inner)
                // Yellow caption box top-left
                val capRect = RectF(border * 1.4f, border * 1.4f, border * 1.4f + s * 0.42f, border * 1.4f + s * 0.10f)
                canvas.drawRect(capRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })
                canvas.drawRect(capRect, inner)
                val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    textSize = s * 0.042f
                    typeface = typefaces.display
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("MULTIVERSE EDITION #01", capRect.centerX(), capRect.centerY() + s * 0.015f, tp)
            }

            FrameOverlayStyle.MAGIC_ARCANE_BORDER -> {
                val pad = s * 0.036f
                val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = primary
                    strokeWidth = s * 0.006f
                }
                canvas.drawRect(pad, pad, width - pad, height - pad, gp)
                canvas.drawRect(pad * 1.45f, pad * 1.45f, width - pad * 1.45f, height - pad * 1.45f, gp)
                // Corner arcane diamonds
                val r = s * 0.028f
                listOf(
                    Pair(pad * 1.45f, pad * 1.45f),
                    Pair(width - pad * 1.45f, pad * 1.45f),
                    Pair(pad * 1.45f, height - pad * 1.45f),
                    Pair(width - pad * 1.45f, height - pad * 1.45f)
                ).forEach { (cx, cy) ->
                    canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        color = accent
                        strokeWidth = s * 0.005f
                    })
                    canvas.drawCircle(cx, cy, r * 0.35f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
                }
            }

            FrameOverlayStyle.DINO_PARK_GATE -> {
                val stripeH = height * 0.042f
                val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 18, 18, 18) }
                canvas.drawRect(0f, 0f, width, stripeH, bg)
                canvas.drawRect(0f, height - stripeH, width, height, bg)
                val yPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
                val step = s * 0.075f
                var x = 0f
                while (x < width) {
                    canvas.drawRect(x, 0f, x + step * 0.45f, stripeH * 0.28f, yPaint)
                    canvas.drawRect(x, height - stripeH * 0.28f, x + step * 0.45f, height, yPaint)
                    x += step
                }
                drawTopBottomBars(canvas, width, height, primary, accent, "ISLA NUBLAR • PADDOCK CAM", "HIGH VOLTAGE 10,000V", typefaces)
            }

            FrameOverlayStyle.MATRIX_DIGITAL_RAIN -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(145, 0, 255, 102)
                    textSize = s * 0.028f
                    typeface = typefaces.mono
                }
                val colCount = 6
                val chars = "01アイウエオカキクケコ"
                for (c in 0 until colCount) {
                    val xLeft = s * (0.02f + c * 0.024f)
                    val xRight = width - s * (0.04f + c * 0.024f)
                    for (r in 0 until 8) {
                        val y = height * (0.08f + r * 0.036f)
                        val ch = chars[(c * 3 + r) % chars.length].toString()
                        canvas.drawText(ch, xLeft, y, p)
                        canvas.drawText(ch, xRight, height - y, p)
                    }
                }
                drawCornerBrackets(canvas, width, height, primary, s * 0.045f, s * 0.006f)
            }

            FrameOverlayStyle.SPY_IRIS_APERTURE -> {
                // Subtle cinematic dark aperture vignette ring around perimeter (keeps center 100% crisp)
                val cx = width / 2f
                val cy = height / 2f
                val outerR = maxOf(width, height) * 0.65f
                val vig = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cx, cy, outerR,
                        intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(190, 6, 8, 12)),
                        floatArrayOf(0f, 0.72f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, vig)
                canvas.drawCircle(cx, cy, s * 0.46f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.argb(135, 229, 193, 88)
                    strokeWidth = s * 0.005f
                })
                drawTopBottomBars(canvas, width, height, primary, accent, "AGENT 007 // CLASSIFIED OPTICS", "MI-SIX ARCHIVE", typefaces)
            }

            FrameOverlayStyle.GOTHAM_NOIR_RAIN -> {
                // Atmospheric diagonal rain streaks on edges + dark cinema letterbox
                val rain = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(95, 190, 210, 240)
                    strokeWidth = s * 0.003f
                }
                for (i in 0 until 26) {
                    val rx = width * ((i * 37 % 100) / 100f)
                    val ry = height * ((i * 53 % 100) / 100f)
                    if (rx < width * 0.22f || rx > width * 0.78f || ry < height * 0.16f || ry > height * 0.84f) {
                        canvas.drawLine(rx, ry, rx - s * 0.025f, ry + s * 0.065f, rain)
                    }
                }
                drawLetterbox(canvas, width, height, 0.055f, primary, "GOTHAM NIGHTS • NOIR EDITION", typefaces)
            }

            FrameOverlayStyle.ANIME_SPEED_LINES -> {
                val cx = width / 2f
                val cy = height / 2f
                val maxR = maxOf(width, height) * 0.85f
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(155, 255, 255, 255)
                    strokeWidth = s * 0.005f
                }
                for (i in 0 until 36) {
                    val angle = i * 10.0 * PI / 180.0
                    val rStart = s * (0.43f + (i % 3) * 0.04f)
                    canvas.drawLine(
                        cx + (cos(angle) * rStart).toFloat(),
                        cy + (sin(angle) * rStart).toFloat(),
                        cx + (cos(angle) * maxR).toFloat(),
                        cy + (sin(angle) * maxR).toFloat(),
                        linePaint
                    )
                }
            }

            FrameOverlayStyle.RACE_COCKPIT_HUD -> {
                drawCornerBrackets(canvas, width, height, primary, s * 0.05f, s * 0.008f)
                drawTopBottomBars(canvas, width, height, primary, accent, "GEAR 6 • 248 KM/H • NOS ARMED", "STREET STAGE // 2026", typefaces)
            }

            FrameOverlayStyle.DUNE_ANAMORPHIC_SAND -> {
                drawLetterbox(canvas, width, height, 0.075f, primary, "ARRAKIS • FILMED FOR IMAX 70MM", typefaces)
            }

            FrameOverlayStyle.HORROR_VHS_1984 -> {
                // Retro scanlines lightly across frame + VHS REC HUD
                val scanPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(36, 255, 255, 255)
                    strokeWidth = s * 0.002f
                }
                val step = (height / 64f).coerceAtLeast(4f)
                var y = 0f
                while (y < height) {
                    canvas.drawLine(0f, y, width, y, scanPaint)
                    y += step
                }
                // Top-left red REC indicator
                val recX = width * 0.08f
                val recY = height * 0.07f
                canvas.drawCircle(recX, recY, s * 0.018f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
                val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = s * 0.042f
                    typeface = typefaces.mono
                    setShadowLayer(s * 0.01f, 0f, 0f, Color.BLACK)
                }
                canvas.drawText("REC  SP", recX + s * 0.032f, recY + s * 0.014f, tp)
                canvas.drawText("OCT 31 1984  03:07 AM", width * 0.07f, height * 0.94f, tp)
            }

            FrameOverlayStyle.PIRATE_NAUTICAL_MAP -> {
                val pad = s * 0.036f
                val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = primary
                    strokeWidth = s * 0.008f
                }
                canvas.drawRect(pad, pad, width - pad, height - pad, gp)
                // Compass tick marks along top and bottom border
                val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = primary
                    strokeWidth = s * 0.004f
                }
                val count = 20
                for (i in 1 until count) {
                    val x = pad + (width - 2 * pad) * i / count
                    val len = if (i % 5 == 0) s * 0.024f else s * 0.012f
                    canvas.drawLine(x, pad, x, pad + len, tick)
                    canvas.drawLine(x, height - pad, x, height - pad - len, tick)
                }
            }

            FrameOverlayStyle.KUNGFU_INK_SCROLL -> {
                val bar = s * 0.040f
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 22, 16, 14) }
                canvas.drawRect(0f, 0f, width, bar, p)
                canvas.drawRect(0f, height - bar, width, height, p)
                val goldLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    strokeWidth = s * 0.006f
                }
                canvas.drawLine(0f, bar, width, bar, goldLine)
                canvas.drawLine(0f, height - bar, width, height - bar, goldLine)
                drawTopBottomBars(canvas, width, height, accent, primary, "WUXIA CINEMA • MARTIAL LEGEND", "SHAW CLASSIC SCOPE", typefaces)
            }

            FrameOverlayStyle.HOLLYWOOD_35MM_STRIP -> {
                val stripW = width * 0.068f
                val dark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(230, 12, 12, 14) }
                canvas.drawRect(0f, 0f, stripW, height, dark)
                canvas.drawRect(width - stripW, 0f, width, height, dark)

                // Sprocket holes
                val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(220, 235, 225, 200) }
                val holeW = stripW * 0.52f
                val holeH = holeW * 1.35f
                val step = holeH * 1.9f
                var y = step * 0.5f
                while (y < height - holeH) {
                    canvas.drawRoundRect(
                        RectF((stripW - holeW) / 2f, y, (stripW + holeW) / 2f, y + holeH),
                        holeW * 0.2f, holeW * 0.2f, holePaint
                    )
                    canvas.drawRoundRect(
                        RectF(width - stripW + (stripW - holeW) / 2f, y, width - (stripW - holeW) / 2f, y + holeH),
                        holeW * 0.2f, holeW * 0.2f, holePaint
                    )
                    y += step
                }
            }

            FrameOverlayStyle.BOLLYWOOD_GOLD_ARCH -> {
                val pad = s * 0.035f
                val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    shader = LinearGradient(0f, 0f, width, height, primary, accent, Shader.TileMode.CLAMP)
                    strokeWidth = s * 0.012f
                }
                canvas.drawRoundRect(
                    RectF(pad, pad, width - pad, height - pad),
                    s * 0.07f, s * 0.07f, gold
                )
                drawTopBottomBars(canvas, width, height, primary, accent, "GRAND PREMIERE • ROYALE CINEMA", "70MM TECHNICOLOR", typefaces)
            }

            FrameOverlayStyle.KDRAMA_CINEMA_SUBTITLE -> {
                drawLetterbox(canvas, width, height, 0.068f, primary, "\"Momen ini akan selalu kuingat.\"", typefaces)
            }

            FrameOverlayStyle.WESTERN_WANTED_POSTER -> {
                val pad = s * 0.036f
                val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = primary
                    strokeWidth = s * 0.014f
                }
                canvas.drawRect(pad, pad, width - pad, height - pad, border)
                val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = accent
                    strokeWidth = s * 0.005f
                }
                canvas.drawRect(pad * 1.5f, pad * 1.5f, width - pad * 1.5f, height - pad * 1.5f, inner)
                drawTopBottomBars(canvas, width, height, primary, accent, "★  WANTED • FRONTIER LEGEND  ★", "REWARD $10,000", typefaces)
            }

            FrameOverlayStyle.WASTELAND_RUST_STEEL -> {
                val pad = s * 0.032f
                val steel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = primary
                    strokeWidth = s * 0.012f
                }
                canvas.drawRect(pad, pad, width - pad, height - pad, steel)
                // Corner rivets
                val rivet = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                val r = s * 0.014f
                val off = pad * 1.8f
                canvas.drawCircle(off, off, r, rivet)
                canvas.drawCircle(width - off, off, r, rivet)
                canvas.drawCircle(off, height - off, r, rivet)
                canvas.drawCircle(width - off, height - off, r, rivet)
                drawTopBottomBars(canvas, width, height, primary, accent, "WASTELAND SECTOR ZERO", "V8 INTERCEPTOR CAM", typefaces)
            }
        }
    }

    private fun drawCornerBrackets(
        canvas: Canvas,
        width: Float,
        height: Float,
        color: Int,
        len: Float,
        stroke: Float
    ) {
        val pad = min(width, height) * 0.04f
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.SQUARE
        }
        // Top-left
        canvas.drawLine(pad, pad, pad + len, pad, p)
        canvas.drawLine(pad, pad, pad, pad + len, p)
        // Top-right
        canvas.drawLine(width - pad, pad, width - pad - len, pad, p)
        canvas.drawLine(width - pad, pad, width - pad, pad + len, p)
        // Bottom-left
        canvas.drawLine(pad, height - pad, pad + len, height - pad, p)
        canvas.drawLine(pad, height - pad, pad, height - pad - len, p)
        // Bottom-right
        canvas.drawLine(width - pad, height - pad, width - pad - len, height - pad, p)
        canvas.drawLine(width - pad, height - pad, width - pad, height - pad - len, p)
    }

    private fun drawTopBottomBars(
        canvas: Canvas,
        width: Float,
        height: Float,
        primary: Int,
        accent: Int,
        topText: String,
        bottomText: String,
        tf: CinemaTypefaces
    ) {
        val s = min(width, height)
        val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            textSize = s * 0.032f
            typeface = tf.mono
            textAlign = Paint.Align.CENTER
            setShadowLayer(s * 0.012f, 0f, s * 0.004f, Color.BLACK)
        }
        val bottomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = s * 0.028f
            typeface = tf.mono
            textAlign = Paint.Align.CENTER
            setShadowLayer(s * 0.012f, 0f, s * 0.004f, Color.BLACK)
        }
        canvas.drawText(topText, width / 2f, height * 0.065f, topPaint)
        canvas.drawText(bottomText, width / 2f, height * 0.955f, bottomPaint)
    }

    private fun drawLetterbox(
        canvas: Canvas,
        width: Float,
        height: Float,
        barFraction: Float,
        textColor: Int,
        caption: String,
        tf: CinemaTypefaces
    ) {
        val barH = height * barFraction
        val black = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(242, 6, 7, 10) }
        canvas.drawRect(0f, 0f, width, barH, black)
        canvas.drawRect(0f, height - barH, width, height, black)

        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = (barH * 0.42f).coerceAtLeast(10f)
            typeface = tf.body
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(caption, width / 2f, height - barH * 0.34f, tp)
    }
}
