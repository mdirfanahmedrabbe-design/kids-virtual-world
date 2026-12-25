package com.irfan.kidsvirtualworld.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.irfan.kidsvirtualworld.story.Emotion
import com.irfan.kidsvirtualworld.story.Scene
import com.irfan.kidsvirtualworld.story.StoryStep
import com.irfan.kidsvirtualworld.world.Character
import com.irfan.kidsvirtualworld.world.Characters
import com.irfan.kidsvirtualworld.world.HairStyle
import com.irfan.kidsvirtualworld.world.HatStyle
import com.irfan.kidsvirtualworld.world.LookKind
import com.irfan.kidsvirtualworld.world.Places

/**
 * Flat-colour cartoon scene engine, drawn completely by code (no bitmaps, no downloaded art).
 * The same code paints the live player (Compose canvas), every movie frame (Bitmap), thumbnails
 * and the world banner. All coordinates are in a virtual 720 x 1280 portrait space.
 */
private fun sinf(x: Float): Float = Math.sin(x.toDouble()).toFloat()
private fun sinf(x: Double): Float = Math.sin(x).toFloat()
private fun cosf(x: Float): Float = Math.cos(x.toDouble()).toFloat()
private fun cosf(x: Double): Float = Math.cos(x).toFloat()
private fun absf(x: Float): Float = Math.abs(x)
private fun absf(x: Double): Float = Math.abs(x).toFloat()
private fun radf(degrees: Double): Float = Math.toRadians(degrees).toFloat()

object ScenePainter {

    const val VW = 720f
    const val VH = 1280f
    private const val INK = 0xFF2B1B12.toInt()

    private val artists = ThreadLocal.withInitial { Artist() }

    fun draw(canvas: Canvas, step: StoryStep, sceneIndex: Int, sceneTimeSec: Float, width: Int, height: Int) {
        if (step.scenes.isEmpty()) return
        val idx = sceneIndex.coerceIn(0, step.scenes.size - 1)
        val artist = artists.get()!!
        canvas.save()
        canvas.scale(width / VW, height / VH)
        artist.drawStepScene(canvas, step, idx, sceneTimeSec)
        canvas.restore()
        artist.clearShader()
    }

    /** Wide village panorama used on the "গ্রাম" screen. Virtual space 720 x 330. */
    fun drawVillageBanner(canvas: Canvas, timeSec: Float, width: Int, height: Int) {
        val artist = artists.get()!!
        canvas.save()
        canvas.scale(width / 720f, height / 330f)
        artist.drawBanner(canvas, timeSec)
        canvas.restore()
        artist.clearShader()
    }

    /** Small portrait of one character used on the character list. Virtual space 240 x 300. */
    fun drawPortrait(canvas: Canvas, character: Character, timeSec: Float, width: Int, height: Int) {
        val artist = artists.get()!!
        canvas.save()
        canvas.scale(width / 240f, height / 300f)
        artist.drawPortrait(canvas, character, timeSec)
        canvas.restore()
        artist.clearShader()
    }

    // ---------------------------------------------------------------------------------------

    private class Artist {
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = INK
        }
        private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.DEFAULT_BOLD }
        private val rect = RectF()
        private val path = Path()
        private val sky = Paint(Paint.ANTI_ALIAS_FLAG)
        private val skyRect = RectF()
        private var shader: Shader? = null

        fun clearShader() {
            shader = null
        }

        // ---------- small drawing helpers ----------

        private fun rr(c: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, col: Int, sw: Float = 7f) {
            fill.color = col
            rect.set(l, t, r, b)
            c.drawRoundRect(rect, rad, rad, fill)
            if (sw > 0f) {
                stroke.color = INK
                stroke.strokeWidth = sw
                c.drawRoundRect(rect, rad, rad, stroke)
            }
        }

        private fun oval(c: Canvas, l: Float, t: Float, r: Float, b: Float, col: Int, sw: Float = 7f) {
            fill.color = col
            rect.set(l, t, r, b)
            c.drawOval(rect, fill)
            if (sw > 0f) {
                stroke.color = INK
                stroke.strokeWidth = sw
                c.drawOval(rect, stroke)
            }
        }

        private fun circ(c: Canvas, cx: Float, cy: Float, r: Float, col: Int, sw: Float = 7f) {
            oval(c, cx - r, cy - r, cx + r, cy + r, col, sw)
        }

        private fun ln(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, col: Int, sw: Float, outline: Boolean = false) {
            if (outline) {
                stroke.color = INK
                stroke.strokeWidth = sw + 12f
                c.drawLine(x1, y1, x2, y2, stroke)
            }
            stroke.color = col
            stroke.strokeWidth = sw
            c.drawLine(x1, y1, x2, y2, stroke)
            stroke.color = INK
        }

        private fun tri(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, col: Int, sw: Float = 7f) {
            path.reset()
            path.moveTo(x1, y1)
            path.lineTo(x2, y2)
            path.lineTo(x3, y3)
            path.close()
            fill.color = col
            c.drawPath(path, fill)
            if (sw > 0f) {
                stroke.color = INK
                stroke.strokeWidth = sw
                c.drawPath(path, stroke)
            }
        }

        private fun txt(c: Canvas, s: String, x: Float, y: Float, size: Float, col: Int, align: Paint.Align = Paint.Align.LEFT) {
            text.textSize = size
            text.color = col
            text.textAlign = align
            c.drawText(s, x, y, text)
        }

        private fun wrap(s: String, maxWidth: Float, size: Float, maxLines: Int): List<String> {
            text.textSize = size
            val words = s.split(" ")
            val lines = ArrayList<String>(maxLines)
            var cur = StringBuilder()
            for (w in words) {
                val candidate = if (cur.isEmpty()) w else "$cur $w"
                if (text.measureText(candidate) <= maxWidth) {
                    cur = StringBuilder(candidate)
                } else {
                    if (cur.isNotEmpty()) lines.add(cur.toString())
                    cur = StringBuilder(w)
                    if (lines.size == maxLines - 1) break
                }
            }
            if (cur.isNotEmpty() && lines.size < maxLines) lines.add(cur.toString())
            return lines
        }

        // ---------- step scene ----------

        fun drawStepScene(c: Canvas, step: StoryStep, sceneIndex: Int, t: Float) {
            val scene = step.scenes[sceneIndex]
            val timeIndex = Math.floorMod(step.dayNumber + sceneIndex * 3, 4) // morning, noon, evening, night
            drawSky(c, timeIndex, t)
            drawHillsAndGround(c)
            drawPlace(c, scene.placeId, t)

            // Who stands on stage: the speaker in the middle, up to two listeners at the sides.
            val speaker = scene.speaker
            val prevSpeaker = step.scenes.getOrNull(sceneIndex - 1)?.takeIf { it.speakerId != Characters.NARRATOR }?.speaker
            val nextSpeaker = step.scenes.getOrNull(sceneIndex + 1)?.takeIf { it.speakerId != Characters.NARRATOR }?.speaker
            val left = when {
                prevSpeaker != null && prevSpeaker.id != speaker.id -> prevSpeaker
                nextSpeaker != null && nextSpeaker.id != speaker.id -> nextSpeaker
                else -> null
            }
            val right = nextSpeaker?.takeIf { it.id != speaker.id && it.id != left?.id }
            if (speaker.id != Characters.NARRATOR) {
                left?.let { drawCharacter(c, it, 128f, 1062f, 0.80f, Emotion.CALM, t, false) }
                right?.let { drawCharacter(c, it, 594f, 1062f, 0.80f, Emotion.CALM, t, false) }
            }
            drawCharacter(c, speaker, 360f, 1078f, 1.0f, scene.emotion, t, true)

            drawSpeechBubble(c, speaker, scene.line, t, step.dayNumber)
            drawTopRibbon(c, step, sceneIndex)
            drawLearningStrip(c, step.learningEn)
        }

        private fun drawSky(c: Canvas, timeIndex: Int, t: Float) {
            val (top, bottom) = when (timeIndex) {
                0 -> Color.rgb(126, 200, 245) to Color.rgb(255, 236, 190)   // morning
                1 -> Color.rgb(88, 180, 240) to Color.rgb(196, 234, 255)    // noon
                2 -> Color.rgb(255, 150, 105) to Color.rgb(255, 226, 130)   // evening
                else -> Color.rgb(35, 36, 94) to Color.rgb(98, 78, 160)     // night
            }
            skyRect.set(0f, 0f, VW, 920f)
            shader = LinearGradient(0f, 0f, 0f, 920f, top, bottom, Shader.TileMode.CLAMP)
            sky.shader = shader
            c.drawRect(skyRect, sky)

            if (timeIndex == 3) {
                // Stars twinkle at fixed spots.
                for (i in 0 until 22) {
                    val sx = 24f + (i * 97 % 672)
                    val sy = 40f + (i * 53 % 330)
                    val tw = 0.55f + 0.45f * absf(sinf(t * 1.7 + i)).toFloat()
                    fill.color = Color.WHITE
                    fill.alpha = (tw * 255).toInt()
                    c.drawCircle(sx, sy, 3.5f + (i % 3), fill)
                }
                fill.alpha = 255
                circ(c, 560f, 150f, 58f, Color.rgb(255, 243, 196), 7f)
                circ(c, 585f, 132f, 46f, Color.rgb(98, 78, 160), 0f)
            } else {
                val sunX = when (timeIndex) { 0 -> 140f; 1 -> 360f; else -> 580f }
                val sunY = when (timeIndex) { 0 -> 170f; 1 -> 120f; else -> 210f }
                val sunCol = when (timeIndex) { 0 -> Color.rgb(255, 213, 79); 1 -> Color.rgb(255, 224, 102); else -> Color.rgb(255, 138, 91) }
                // rays
                stroke.color = Color.rgb(255, 170, 60)
                stroke.strokeWidth = 9f
                for (i in 0 until 10) {
                    val a = i * 36.0 + t * 6.0
                    val rad = radf(a)
                    val r1 = 82f
                    val r2 = 104f + 6f * sinf(t * 2 + i)
                    c.drawLine(
                        sunX + (cosf(rad) * r1).toFloat(), sunY + (sinf(rad) * r1).toFloat(),
                        sunX + (cosf(rad) * r2).toFloat(), sunY + (sinf(rad) * r2).toFloat(), stroke
                    )
                }
                stroke.color = INK
                circ(c, sunX, sunY, 62f, sunCol, 7f)
            }
            // Drifting clouds.
            for (i in 0 until 3) {
                val cx = ((t * (10f + i * 4f) + i * 250f) % 900f) - 120f
                val cy = 250f + i * 78f
                val s = 0.85f + i * 0.15f
                oval(c, cx - 78f * s, cy - 26f * s, cx - 10f * s, cy + 26f * s, 0xFFFFFFFF.toInt(), 5f)
                oval(c, cx - 40f * s, cy - 50f * s, cx + 44f * s, cy + 22f * s, 0xFFFFFFFF.toInt(), 5f)
                oval(c, cx + 10f * s, cy - 28f * s, cx + 88f * s, cy + 26f * s, 0xFFFFFFFF.toInt(), 5f)
            }
        }

        private fun drawHillsAndGround(c: Canvas) {
            oval(c, -260f, 730f, 430f, 1160f, Color.rgb(107, 191, 110), 0f)
            oval(c, 290f, 745f, 990f, 1180f, Color.rgb(91, 176, 95), 0f)
            // Ground
            fill.color = Color.rgb(124, 203, 99)
            c.drawRect(0f, 880f, VW, VH, fill)
            fill.color = Color.rgb(104, 184, 82)
            c.drawRect(0f, 880f, VW, 908f, fill)
            stroke.color = INK
            stroke.strokeWidth = 6f
            c.drawLine(0f, 880f, VW, 880f, stroke)
            // Soft path
            oval(c, 210f, 1010f, 510f, 1100f, Color.rgb(214, 186, 128), 0f)
        }

        // ---------- places ----------

        private fun drawPlace(c: Canvas, placeId: String, t: Float) {
            when (placeId) {
                Places.BARI -> {
                    drawTree(c, 590f, 905f, 1.0f, t)
                    drawHouse(c)
                }
                Places.SCHOOL -> {
                    drawTree(c, 80f, 905f, 0.9f, t)
                    drawSchool(c)
                }
                Places.GARDEN -> {
                    drawTree(c, 70f, 905f, 0.95f, t)
                    drawTree(c, 650f, 905f, 1.0f, t)
                    drawGarden(c, t)
                }
                Places.POND -> {
                    drawTree(c, 70f, 905f, 0.9f, t)
                    drawTree(c, 650f, 905f, 0.85f, t)
                    drawPond(c, t)
                }
                Places.MARKET -> {
                    drawTree(c, 360f, 900f, 0.95f, t)
                    drawMarket(c, t)
                }
                else -> {
                    drawTree(c, 60f, 905f, 0.95f, t)
                    drawTree(c, 665f, 905f, 0.9f, t)
                    drawPlayground(c, t)
                }
            }
        }

        private fun drawHouse(c: Canvas) {
            // mud wall
            rr(c, 160f, 655f, 470f, 905f, 10f, Color.rgb(243, 217, 164))
            // roof
            tri(c, 118f, 662f, 315f, 528f, 512f, 662f, Color.rgb(229, 83, 61))
            // door
            rr(c, 278f, 762f, 352f, 905f, 16f, Color.rgb(139, 90, 43))
            circ(c, 334f, 840f, 6f, Color.rgb(255, 214, 64), 3f)
            // windows
            rr(c, 190f, 706f, 254f, 766f, 8f, Color.rgb(160, 217, 255))
            ln(c, 222f, 706f, 222f, 766f, INK, 5f)
            ln(c, 190f, 736f, 254f, 736f, INK, 5f)
            rr(c, 380f, 706f, 444f, 766f, 8f, Color.rgb(160, 217, 255))
            ln(c, 412f, 706f, 412f, 766f, INK, 5f)
            ln(c, 380f, 736f, 444f, 736f, INK, 5f)
            // clay pots on the roof edge
            circ(c, 240f, 648f, 16f, Color.rgb(200, 120, 70), 6f)
            circ(c, 390f, 648f, 16f, Color.rgb(200, 120, 70), 6f)
        }

        private fun drawSchool(c: Canvas) {
            rr(c, 130f, 615f, 600f, 905f, 10f, Color.rgb(255, 241, 208))
            tri(c, 104f, 624f, 365f, 512f, 626f, 624f, Color.rgb(74, 144, 217))
            // clock
            circ(c, 365f, 600f, 30f, Color.WHITE, 6f)
            ln(c, 365f, 600f, 365f, 582f, INK, 5f)
            ln(c, 365f, 600f, 378f, 606f, INK, 5f)
            // sign
            rr(c, 292f, 636f, 438f, 674f, 10f, Color.rgb(34, 120, 80), 5f)
            txt(c, "SCHOOL", 365f, 663f, 24f, Color.WHITE, Paint.Align.CENTER)
            // door
            rr(c, 326f, 770f, 404f, 905f, 12f, Color.rgb(109, 76, 65))
            circ(c, 388f, 846f, 6f, Color.rgb(255, 214, 64), 3f)
            // windows
            for (x in listOf(158f, 226f, 452f, 520f)) {
                rr(c, x, 700f, x + 52f, 760f, 8f, Color.rgb(160, 217, 255))
                ln(c, x + 26f, 700f, x + 26f, 760f, INK, 4f)
            }
            // flag pole
            ln(c, 648f, 905f, 648f, 560f, Color.rgb(120, 90, 60), 8f, true)
            tri(c, 650f, 562f, 706f, 584f, 650f, 606f, Color.rgb(245, 130, 50), 6f)
        }

        private fun drawGarden(c: Canvas, t: Float) {
            // picket fence
            for (i in 0 until 12) {
                val x = 96f + i * 46f
                rr(c, x, 846f, x + 22f, 902f, 8f, Color.rgb(250, 240, 220), 5f)
            }
            ln(c, 88f, 866f, 640f, 866f, Color.rgb(250, 240, 220), 10f, true)
            // flower rows
            val colors = intArrayOf(0xFFFF6F91.toInt(), 0xFFFFD23F.toInt(), 0xFFFF5E5B.toInt(), 0xFFB388EB.toInt(), 0xFFFF9F43.toInt(), 0xFFFFFFFF.toInt())
            for (i in 0 until 9) {
                val x = 130f + i * 58f
                val baseY = 980f + (i % 2) * 14f
                val sway = sinf(t * 2.2f + i) * 9f
                ln(c, x, baseY, x + sway, baseY - 62f, Color.rgb(46, 125, 50), 7f)
                val col = colors[i % colors.size]
                val fx = x + sway
                val fy = baseY - 70f
                for (p in 0 until 5) {
                    val a = radf(p * 72.0 + i * 20)
                    circ(c, fx + (cosf(a) * 15).toFloat(), fy + (sinf(a) * 15).toFloat(), 11f, col, 5f)
                }
                circ(c, fx, fy, 10f, Color.rgb(255, 200, 61), 5f)
            }
            // butterflies
            for (b in 0 until 2) {
                val bx = 360f + sinf(t * 0.9f + b * 2.1f) * 170f
                val by = 800f + cosf(t * 1.3f + b) * 40f
                val flap = 8f + absf(sinf(t * 12f + b)) * 14f
                oval(c, bx - flap - 14f, by - 12f, bx - 2f, by + 8f, Color.rgb(255, 150, 220), 4f)
                oval(c, bx + 2f, by - 12f, bx + flap + 14f, by + 8f, Color.rgb(255, 190, 90), 4f)
                ln(c, bx, by - 4f, bx, by + 8f, INK, 4f)
            }
        }

        private fun drawPond(c: Canvas, t: Float) {
            oval(c, 70f, 852f, 650f, 1010f, Color.rgb(79, 195, 247), 8f)
            // ripples
            stroke.color = Color.rgb(190, 235, 255)
            stroke.strokeWidth = 6f
            for (i in 0 until 3) {
                val rw = 70f + ((t * 26f + i * 90f) % 210f)
                rect.set(360f - rw, 910f - rw * 0.18f, 360f + rw, 910f + rw * 0.18f)
                c.drawOval(rect, stroke)
            }
            stroke.color = INK
            // lily pads
            oval(c, 150f, 900f, 230f, 926f, Color.rgb(76, 175, 80), 5f)
            oval(c, 520f, 940f, 610f, 968f, Color.rgb(76, 175, 80), 5f)
            // lotus
            for (p in 0 until 5) {
                val a = radf(p * 72.0 - 90.0)
                oval(c, 190f + (cosf(a) * 18).toFloat() - 12f, 888f + (sinf(a) * 18).toFloat() - 12f,
                    190f + (cosf(a) * 18).toFloat() + 12f, 888f + (sinf(a) * 18).toFloat() + 12f, Color.rgb(255, 120, 170), 4f)
            }
            circ(c, 190f, 888f, 9f, Color.rgb(255, 210, 61), 4f)
            // ducks
            for (d in 0 until 2) {
                val dx = 310f + d * 120f + sinf(t * 0.6f + d * 1.7f) * 46f
                val dy = 928f + d * 28f + sinf(t * 1.4f + d) * 4f
                oval(c, dx - 40f, dy - 22f, dx + 26f, dy + 12f, Color.WHITE, 5f)
                circ(c, dx + 28f, dy - 24f, 21f, Color.WHITE, 5f)
                tri(c, dx + 46f, dy - 24f, dx + 68f, dy - 18f, dx + 46f, dy - 12f, Color.rgb(255, 152, 0), 4f)
                circ(c, dx + 34f, dy - 30f, 4f, INK, 0f)
            }
            // reeds
            for (i in 0 until 5) {
                val rx = 86f + i * 16f
                ln(c, rx, 920f, rx - 8f + sinf(t + i) * 6f, 812f, Color.rgb(46, 125, 50), 7f)
            }
        }

        private fun drawMarket(c: Canvas, t: Float) {
            drawStall(c, 70f, Color.rgb(229, 83, 61), t, 0)
            drawStall(c, 390f, Color.rgb(74, 144, 217), t, 1)
            // hanging sign
            rr(c, 290f, 560f, 430f, 604f, 12f, Color.rgb(255, 214, 64), 6f)
            txt(c, "MARKET", 360f, 592f, 26f, INK, Paint.Align.CENTER)
            ln(c, 300f, 560f, 300f, 520f, Color.rgb(120, 90, 60), 6f)
            ln(c, 420f, 560f, 420f, 520f, Color.rgb(120, 90, 60), 6f)
        }

        private fun drawStall(c: Canvas, x: Float, awning: Int, t: Float, kind: Int) {
            // poles
            ln(c, x + 14f, 706f, x + 14f, 905f, Color.rgb(139, 90, 43), 10f, true)
            ln(c, x + 246f, 706f, x + 246f, 905f, Color.rgb(139, 90, 43), 10f, true)
            // counter
            rr(c, x, 800f, x + 262f, 905f, 10f, Color.rgb(200, 161, 101))
            rr(c, x - 6f, 786f, x + 268f, 816f, 10f, Color.rgb(160, 120, 70))
            // awning stripes
            for (i in 0 until 6) {
                val col = if (i % 2 == 0) awning else Color.WHITE
                val sx = x - 8f + i * 46f
                rr(c, sx, 690f, sx + 46f, 750f, 8f, col, 5f)
            }
            // goods
            if (kind == 0) {
                val veg = intArrayOf(0xFFFF7043.toInt(), 0xFF66BB6A.toInt(), 0xFFFFD54F.toInt())
                for (i in 0 until 3) {
                    val bx = x + 44f + i * 86f
                    oval(c, bx - 34f, 780f, bx + 34f, 812f, Color.rgb(220, 190, 140), 5f)
                    for (j in 0 until 4) {
                        val wob = sinf(t * 2f + i + j) * 2f
                        circ(c, bx - 18f + j * 12f, 778f + wob, 11f, veg[(i + j) % 3], 5f)
                    }
                }
            } else {
                // sweets and toys
                for (i in 0 until 3) {
                    val bx = x + 44f + i * 86f
                    oval(c, bx - 32f, 774f, bx + 32f, 806f, Color.rgb(255, 240, 220), 5f)
                    circ(c, bx - 14f, 770f, 13f, Color.rgb(255, 150, 190), 5f)
                    circ(c, bx + 14f, 770f, 13f, Color.rgb(255, 205, 90), 5f)
                }
            }
        }

        private fun drawPlayground(c: Canvas, t: Float) {
            // grass tufts
            for (i in 0 until 8) {
                val gx = 60f + i * 86f
                if (gx in 240f..480f) continue
                ln(c, gx, 950f, gx + 4f, 930f, Color.rgb(46, 125, 50), 6f)
                ln(c, gx + 10f, 950f, gx + 12f, 934f, Color.rgb(46, 125, 50), 6f)
            }
            // swing set
            ln(c, 150f, 900f, 196f, 650f, Color.rgb(139, 90, 43), 12f, true)
            ln(c, 330f, 900f, 284f, 650f, Color.rgb(139, 90, 43), 12f, true)
            ln(c, 196f, 650f, 284f, 650f, Color.rgb(180, 120, 60), 14f, true)
            val swing = sinf(t * 1.6f) * 13f
            c.save()
            c.rotate(swing, 240f, 652f)
            ln(c, 210f, 654f, 210f, 800f, Color.rgb(90, 70, 50), 5f)
            ln(c, 270f, 654f, 270f, 800f, Color.rgb(90, 70, 50), 5f)
            rr(c, 192f, 796f, 288f, 818f, 8f, Color.rgb(255, 138, 61), 6f)
            c.restore()
            // slide
            ln(c, 590f, 900f, 590f, 700f, Color.rgb(74, 144, 217), 12f, true)
            ln(c, 560f, 900f, 560f, 760f, Color.rgb(74, 144, 217), 10f, true)
            for (i in 0 until 4) ln(c, 560f, 880f - i * 34f, 590f, 880f - i * 34f, Color.rgb(74, 144, 217), 8f)
            path.reset()
            path.moveTo(590f, 700f)
            path.lineTo(590f, 720f)
            path.lineTo(700f, 890f)
            path.lineTo(668f, 900f)
            path.close()
            fill.color = Color.rgb(255, 214, 64)
            c.drawPath(path, fill)
            stroke.color = INK
            stroke.strokeWidth = 7f
            c.drawPath(path, stroke)
            // football
            val bx = 380f + sinf(t * 0.8f) * 40f
            circ(c, bx, 1006f, 28f, Color.WHITE, 7f)
            circ(c, bx, 1006f, 9f, INK, 0f)
            for (p in 0 until 5) {
                val a = radf(p * 72.0)
                circ(c, bx + (cosf(a) * 18).toFloat(), 1006f + (sinf(a) * 18).toFloat(), 5f, INK, 0f)
            }
        }

        private fun drawTree(c: Canvas, x: Float, baseY: Float, s: Float, t: Float) {
            val sway = sinf(t * 1.1f + x) * 5f * s
            rr(c, x - 20f * s, baseY - 150f * s, x + 20f * s, baseY, 12f * s, Color.rgb(139, 90, 43), 7f)
            oval(c, x - 92f * s + sway, baseY - 300f * s, x + 60f * s + sway, baseY - 130f * s, Color.rgb(76, 175, 80), 7f)
            oval(c, x - 40f * s + sway, baseY - 350f * s, x + 104f * s + sway, baseY - 180f * s, Color.rgb(102, 187, 106), 7f)
            oval(c, x - 70f * s + sway, baseY - 270f * s, x + 80f * s + sway, baseY - 170f * s, Color.rgb(92, 180, 96), 0f)
            // mangoes / fruits
            circ(c, x - 30f * s + sway, baseY - 220f * s, 14f * s, Color.rgb(255, 193, 7), 5f)
            circ(c, x + 44f * s + sway, baseY - 250f * s, 14f * s, Color.rgb(255, 152, 0), 5f)
            circ(c, x + 8f * s + sway, baseY - 300f * s, 13f * s, Color.rgb(255, 213, 79), 5f)
        }

        // ---------- characters ----------

        private fun drawCharacter(c: Canvas, ch: Character, cx: Float, feetY: Float, scale: Float, emotion: Emotion, t: Float, isSpeaker: Boolean) {
            val motion = if (isSpeaker) motionFor(emotion) else "idle"
            var dx = 0f
            var dy = 0f
            when (motion) {
                "jump" -> dy = -absf(sinf(t * 3.4)).toFloat() * 34f * scale
                "bounce" -> dy = -absf(sinf(t * 3.0)).toFloat() * 14f * scale
                "shake" -> dx = sinf(t * 24f).toFloat() * 5f * scale
                else -> dy = sinf(t * 1.7f + cx).toFloat() * 4f * scale
            }
            c.save()
            c.translate(cx + dx, feetY + dy)
            c.scale(scale * ch.look.bodyScale, scale * ch.look.bodyScale)
            when (ch.look.kind) {
                LookKind.DOG -> drawDog(c, ch, emotion, motion, t)
                LookKind.PARROT -> drawParrot(c, ch, emotion, motion, t)
                else -> drawHuman(c, ch, emotion, motion, t)
            }
            c.restore()
        }

        private fun motionFor(e: Emotion): String = when (e) {
            Emotion.CALM -> "idle"
            Emotion.HAPPY -> "bounce"
            Emotion.EXCITED, Emotion.SURPRISED -> "jump"
            Emotion.SAD -> "droop"
            Emotion.SCARED -> "shake"
            Emotion.KIND -> "wave"
        }

        private fun drawHuman(c: Canvas, ch: Character, e: Emotion, motion: String, t: Float) {
            val look = ch.look
            val headLower = if (e == Emotion.SAD) 10f else 0f
            // legs and shoes
            rr(c, -38f, -130f, -8f, -10f, 14f, look.pants)
            rr(c, 8f, -130f, 38f, -10f, 14f, look.pants)
            oval(c, -46f, -22f, -2f, 4f, Color.rgb(58, 42, 30), 7f)
            oval(c, 2f, -22f, 46f, 4f, Color.rgb(58, 42, 30), 7f)
            // torso
            if (look.robe) {
                path.reset()
                path.moveTo(-56f, -272f)
                path.lineTo(-88f, -100f)
                path.lineTo(88f, -100f)
                path.lineTo(56f, -272f)
                path.close()
                fill.color = look.shirt
                c.drawPath(path, fill)
                stroke.color = INK
                stroke.strokeWidth = 7f
                c.drawPath(path, stroke)
                // sash
                rr(c, -12f, -260f, 12f, -106f, 6f, look.accent, 5f)
            } else {
                rr(c, -64f, -266f, 64f, -108f, 34f, look.shirt)
                if (look.saree) {
                    // red border (pallu) across the shoulder
                    tri(c, -64f, -262f, -20f, -270f, -64f, -160f, look.pants, 6f)
                } else {
                    // collar
                    ln(c, -22f, -262f, 0f, -234f, look.accent, 8f)
                    ln(c, 22f, -262f, 0f, -234f, look.accent, 8f)
                }
            }
            // arms
            val wave = motion == "wave" || e == Emotion.EXCITED || e == Emotion.HAPPY
            val leftHandX: Float
            val leftHandY: Float
            when {
                motion == "wave" -> {
                    leftHandX = -100f
                    leftHandY = -330f + sinf(t * 8f).toFloat() * 16f
                }
                e == Emotion.SCARED -> { leftHandX = -60f; leftHandY = -240f }
                e == Emotion.SAD -> { leftHandX = -80f; leftHandY = -110f }
                else -> { leftHandX = -96f; leftHandY = -150f }
            }
            val rightHandX = when {
                motion == "wave" -> 100f
                e == Emotion.SCARED -> 60f
                e == Emotion.SAD -> 80f
                else -> 96f
            }
            val rightHandY = when {
                motion == "wave" -> -330f - sinf(t * 8f).toFloat() * 16f
                e == Emotion.SCARED -> -240f
                e == Emotion.SAD -> -110f
                else -> if (wave) -200f + sinf(t * 4f).toFloat() * 8f else -150f
            }
            arm(c, -54f, -244f, leftHandX, leftHandY, look.saree || look.robe)
            arm(c, 54f, -244f, rightHandX, rightHandY, look.saree || look.robe)

            // head
            val hy = -334f + headLower
            circ(c, -62f, hy + 4f, 13f, look.skin, 6f)
            circ(c, 62f, hy + 4f, 13f, look.skin, 6f)
            circ(c, 0f, hy, 62f, look.skin, 7f)

            // hair behind / around
            drawHair(c, look, hy, t)
            // beard
            if (look.beard) {
                oval(c, -56f, hy + 6f, 56f, hy + 118f, Color.rgb(249, 246, 238), 7f)
            }
            // face
            drawFace(c, e, hy - 8f, hy + 32f, headLower, look.skin)
            if (look.moustache) {
                rr(c, -34f, hy + 26f + headLower, -2f, hy + 40f + headLower, 7f, look.hair, 4f)
                rr(c, 2f, hy + 26f + headLower, 34f, hy + 40f + headLower, 7f, look.hair, 4f)
            }
            if (look.glasses) {
                stroke.color = INK
                stroke.strokeWidth = 5f
                rect.set(-40f, hy - 26f, -6f, hy + 6f)
                c.drawOval(rect, stroke)
                rect.set(6f, hy - 26f, 40f, hy + 6f)
                c.drawOval(rect, stroke)
                c.drawLine(-6f, hy - 12f, 6f, hy - 12f, stroke)
            }
            drawHat(c, look, hy)
        }

        private fun arm(c: Canvas, sx: Float, sy: Float, hx: Float, hy: Float, longSleeve: Boolean) {
            ln(c, sx, sy, hx, hy, Color.rgb(242, 194, 155), 22f, true)
            if (longSleeve) ln(c, sx, sy, sx + (hx - sx) * 0.35f, sy + (hy - sy) * 0.35f, INK, 34f, false)
            circ(c, hx, hy, 15f, Color.rgb(242, 194, 155), 6f)
        }

        private fun drawHair(c: Canvas, look: com.irfan.kidsvirtualworld.world.CharacterLook, hy: Float, t: Float) {
            val hair = look.hair
            when (look.hairStyle) {
                HairStyle.BUNS -> {
                    circ(c, -56f, hy - 62f, 24f, hair)
                    circ(c, 56f, hy - 62f, 24f, hair)
                    circ(c, -56f, hy - 62f, 14f, look.accent, 0f)
                    circ(c, 56f, hy - 62f, 14f, look.accent, 0f)
                    oval(c, -66f, hy - 78f, 66f, hy - 10f, hair, 7f)
                    oval(c, -50f, hy - 30f, 50f, hy - 8f, 0xFFF2C29B.toInt(), 0f)
                }
                HairStyle.LONG -> {
                    rr(c, -78f, hy - 30f, -50f, hy + 130f, 14f, hair, 7f)
                    rr(c, 50f, hy - 30f, 78f, hy + 130f, 14f, hair, 7f)
                    oval(c, -66f, hy - 78f, 66f, hy - 12f, hair, 7f)
                    oval(c, -48f, hy - 32f, 48f, hy - 8f, 0xFFEDBE96.toInt(), 0f)
                }
                HairStyle.BUN -> {
                    circ(c, 0f, hy - 76f, 26f, hair)
                    oval(c, -64f, hy - 76f, 64f, hy - 14f, hair, 7f)
                    oval(c, -48f, hy - 32f, 48f, hy - 8f, 0xFFE3B48C.toInt(), 0f)
                }
                HairStyle.CURLY -> {
                    for (i in 0 until 5) circ(c, -52f + i * 26f, hy - 66f - (i % 2) * 8f, 20f, hair)
                    oval(c, -62f, hy - 70f, 62f, hy - 16f, hair, 7f)
                }
                else -> {
                    // short hair: top cap
                    rect.set(-64f, hy - 76f, 64f, hy - 4f)
                    c.drawArc(rect, 180f, 180f, true, fillWith(hair))
                    stroke.color = INK
                    stroke.strokeWidth = 6f
                    c.drawArc(rect, 180f, 180f, false, stroke)
                }
            }
        }

        private fun fillWith(col: Int): Paint {
            fill.color = col
            return fill
        }

        private fun drawHat(c: Canvas, look: com.irfan.kidsvirtualworld.world.CharacterLook, hy: Float) {
            when (look.hat) {
                HatStyle.CAP -> {
                    rect.set(-68f, hy - 84f, 68f, hy - 6f)
                    fill.color = look.accent
                    c.drawArc(rect, 180f, 180f, true, fill)
                    stroke.color = INK
                    stroke.strokeWidth = 7f
                    c.drawArc(rect, 180f, 180f, false, stroke)
                    oval(c, 6f, hy - 56f, 104f, hy - 34f, look.accent, 7f)
                    circ(c, 0f, hy - 86f, 9f, Color.rgb(255, 214, 64), 4f)
                }
                HatStyle.TUPI -> {
                    rect.set(-62f, hy - 84f, 62f, hy - 8f)
                    fill.color = look.accent
                    c.drawArc(rect, 180f, 180f, true, fill)
                    stroke.color = INK
                    stroke.strokeWidth = 7f
                    c.drawArc(rect, 180f, 180f, false, stroke)
                }
                HatStyle.TURBAN -> {
                    oval(c, -74f, hy - 112f, 74f, hy - 34f, look.shirt, 7f)
                    circ(c, 0f, hy - 76f, 14f, look.accent, 5f)
                    // turban tail
                    rr(c, 52f, hy - 62f, 84f, hy - 22f, 10f, look.shirt, 6f)
                }
            }
        }

        /** Eyes, brows, mouth, cheeks. [eyeY] is the eye line, [mouthY] the mouth line in local space. */
        private fun drawFace(c: Canvas, e: Emotion, eyeY: Float, mouthY: Float, headLower: Float, skin: Int) {
            val ey = eyeY + headLower * 0.6f
            when (e) {
                Emotion.HAPPY, Emotion.EXCITED -> {
                    stroke.color = INK
                    stroke.strokeWidth = 6f
                    rect.set(-36f, ey - 10f, -8f, ey + 14f)
                    c.drawArc(rect, 200f, 140f, false, stroke)
                    rect.set(8f, ey - 10f, 36f, ey + 14f)
                    c.drawArc(rect, 200f, 140f, false, stroke)
                }
                Emotion.SURPRISED, Emotion.SCARED -> {
                    val r = if (e == Emotion.SCARED) 16f else 15f
                    circ(c, -22f, ey, r, Color.WHITE, 5f)
                    circ(c, 22f, ey, r, Color.WHITE, 5f)
                    fill.color = INK
                    val pr = if (e == Emotion.SCARED) 4.5f else 7f
                    c.drawCircle(-22f, ey + (if (e == Emotion.SCARED) 2f else 0f), pr, fill)
                    c.drawCircle(22f, ey + (if (e == Emotion.SCARED) 2f else 0f), pr, fill)
                }
                Emotion.KIND -> {
                    circ(c, -22f, ey, 12f, Color.WHITE, 5f)
                    circ(c, 22f, ey, 12f, Color.WHITE, 5f)
                    fill.color = INK
                    c.drawCircle(-22f, ey + 1f, 6f, fill)
                    c.drawCircle(22f, ey + 1f, 6f, fill)
                }
                else -> {
                    fill.color = INK
                    c.drawCircle(-22f, ey + 2f, 8f, fill)
                    c.drawCircle(22f, ey + 2f, 8f, fill)
                }
            }
            // eyebrows
            stroke.color = INK
            stroke.strokeWidth = 5f
            when (e) {
                Emotion.SAD -> {
                    c.drawLine(-38f, ey - 24f, -12f, ey - 16f, stroke)
                    c.drawLine(38f, ey - 24f, 12f, ey - 16f, stroke)
                }
                Emotion.SCARED, Emotion.SURPRISED -> {
                    c.drawLine(-36f, ey - 30f, -12f, ey - 34f, stroke)
                    c.drawLine(36f, ey - 30f, 12f, ey - 34f, stroke)
                }
                else -> {}
            }
            // mouth
            val my = mouthY + headLower
            when (e) {
                Emotion.HAPPY -> smile(c, my, 28f)
                Emotion.KIND -> smile(c, my, 16f)
                Emotion.CALM -> smile(c, my, 10f)
                Emotion.EXCITED -> {
                    path.reset()
                    path.moveTo(-28f, my - 4f)
                    path.quadTo(0f, my + 46f, 28f, my - 4f)
                    path.close()
                    fill.color = Color.rgb(176, 58, 46)
                    c.drawPath(path, fill)
                    stroke.color = INK
                    stroke.strokeWidth = 6f
                    c.drawPath(path, stroke)
                    oval(c, -12f, my + 14f, 12f, my + 28f, Color.rgb(255, 140, 150), 0f)
                }
                Emotion.SAD -> {
                    path.reset()
                    path.moveTo(-22f, my + 14f)
                    path.quadTo(0f, my - 10f, 22f, my + 14f)
                    stroke.color = INK
                    stroke.strokeWidth = 6f
                    c.drawPath(path, stroke)
                    // tear
                    oval(c, -40f, ey + 14f, -26f, ey + 38f, Color.rgb(120, 200, 255), 4f)
                }
                Emotion.SURPRISED -> oval(c, -14f, my - 10f, 14f, my + 20f, Color.rgb(176, 58, 46), 6f)
                Emotion.SCARED -> {
                    oval(c, -10f, my - 6f, 10f, my + 18f, Color.rgb(176, 58, 46), 5f)
                    oval(c, 44f, ey - 46f, 58f, ey - 20f, Color.rgb(140, 210, 255), 4f)
                }
            }
            // cheeks
            if (e == Emotion.HAPPY || e == Emotion.KIND || e == Emotion.EXCITED) {
                fill.color = Color.rgb(255, 150, 160)
                fill.alpha = 130
                c.drawCircle(-44f, ey + 30f, 11f, fill)
                c.drawCircle(44f, ey + 30f, 11f, fill)
                fill.alpha = 255
            }
        }

        private fun smile(c: Canvas, my: Float, depth: Float) {
            path.reset()
            path.moveTo(-24f, my - 2f)
            path.quadTo(0f, my + depth, 24f, my - 2f)
            stroke.color = INK
            stroke.strokeWidth = 6f
            c.drawPath(path, stroke)
        }

        private fun drawDog(c: Canvas, ch: Character, e: Emotion, motion: String, t: Float) {
            val fur = ch.look.skin
            val dark = ch.look.hair
            // tail wags faster when happy
            val wag = sinf(t * (if (e == Emotion.HAPPY || e == Emotion.EXCITED) 12f else 5f)).toFloat() * 22f
            ln(c, 74f, -196f, 128f, -252f - wag, dark, 20f, true)
            // legs
            rr(c, -66f, -110f, -30f, -4f, 14f, fur)
            rr(c, -22f, -110f, 14f, -4f, 14f, fur)
            rr(c, 26f, -110f, 62f, -4f, 14f, fur)
            rr(c, -6f, -100f, 22f, -4f, 12f, dark)
            // body
            oval(c, -92f, -246f, 88f, -96f, fur, 8f)
            oval(c, -50f, -160f, 60f, -104f, dark, 0f)
            // collar
            rr(c, -58f, -252f, 58f, -226f, 10f, ch.look.accent, 6f)
            circ(c, 0f, -218f, 12f, Color.rgb(255, 214, 64), 5f)
            // head
            val hy = -312f
            oval(c, -86f, hy - 10f, -42f, hy + 80f, dark, 7f)   // ear
            oval(c, 42f, hy - 10f, 86f, hy + 80f, dark, 7f)     // ear
            circ(c, 0f, hy, 68f, fur, 8f)
            oval(c, -44f, hy + 16f, 44f, hy + 78f, Color.rgb(255, 248, 238), 6f)
            circ(c, 0f, hy + 30f, 12f, INK, 0f)
            // face
            drawFace(c, e, hy - 12f, hy + 56f, 0f, fur)
            // tongue for happy
            if (e == Emotion.HAPPY || e == Emotion.EXCITED) {
                rr(c, -12f, hy + 62f, 12f, hy + 96f, 12f, Color.rgb(255, 120, 140), 5f)
            }
        }

        private fun drawParrot(c: Canvas, ch: Character, e: Emotion, motion: String, t: Float) {
            val green = ch.look.skin
            val darkGreen = Color.rgb(46, 158, 79)
            // feet
            ln(c, -20f, -40f, -20f, -2f, Color.rgb(255, 152, 0), 8f, true)
            ln(c, 20f, -40f, 20f, -2f, Color.rgb(255, 152, 0), 8f, true)
            ln(c, -34f, -2f, -4f, -2f, Color.rgb(255, 152, 0), 8f, true)
            ln(c, 6f, -2f, 36f, -2f, Color.rgb(255, 152, 0), 8f, true)
            // tail feathers
            ln(c, 40f, -150f, 110f, -40f, ch.look.pants, 26f, true)
            ln(c, 30f, -140f, 84f, -26f, ch.look.hair, 20f, true)
            // body
            oval(c, -66f, -270f, 66f, -40f, green, 8f)
            oval(c, -38f, -210f, 40f, -60f, ch.look.shirt, 0f)
            // wing (flaps when excited)
            val flap = if (motion == "jump" || motion == "bounce") sinf(t * 10f).toFloat() * 14f else sinf(t * 2f).toFloat() * 4f
            c.save()
            c.rotate(flap, -50f, -200f)
            oval(c, -86f, -250f, -6f, -130f, darkGreen, 7f)
            c.restore()
            // crest
            for (i in 0 until 3) {
                oval(c, -30f + i * 22f, -392f + i * 6f, -10f + i * 22f, -344f + i * 4f, ch.look.hair, 6f)
            }
            // head
            val hy = -306f
            circ(c, 0f, hy, 60f, green, 8f)
            // eye
            if (e == Emotion.HAPPY || e == Emotion.EXCITED) {
                stroke.color = INK
                stroke.strokeWidth = 6f
                rect.set(-34f, hy - 34f, -8f, hy - 10f)
                c.drawArc(rect, 200f, 140f, false, stroke)
            } else {
                circ(c, -22f, hy - 18f, 14f, Color.WHITE, 5f)
                fill.color = INK
                c.drawCircle(-22f, hy - 18f + (if (e == Emotion.SCARED) 2f else 0f), 6.5f, fill)
            }
            if (e == Emotion.SAD) {
                oval(c, -38f, hy - 2f, -24f, hy + 22f, Color.rgb(120, 200, 255), 4f)
            }
            // beak (opens a little when talking)
            val open = if (motion == "jump" || motion == "bounce" || motion == "wave") absf(sinf(t * 6f)).toFloat() * 10f else 0f
            tri(c, 14f, hy - 14f, 78f, hy + 6f, 14f, hy + 26f, ch.look.accent, 6f)
            tri(c, 18f, hy + 22f, 64f, hy + 22f + open, 18f, hy + 40f + open * 0.6f, ch.look.pants, 6f)
        }

        // ---------- overlays ----------

        private fun drawSpeechBubble(c: Canvas, speaker: Character, line: String, t: Float, dayNumber: Int) {
            val maxWidth = 588f
            val size = 30f
            val lines = wrap(line, maxWidth, size, 4)
            if (lines.isEmpty()) return
            val lineH = 38f
            val padX = 26f
            val nameH = 30f
            val bubbleH = padX * 2f + nameH + lines.size * lineH
            val bubbleW = 648f
            val left = (VW - bubbleW) / 2f
            val bob = sinf(t * 2.2f).toFloat() * 4f
            val bottom = 646f + bob
            val top = bottom - bubbleH

            // tail
            path.reset()
            path.moveTo(318f, bottom - 4f)
            path.lineTo(360f, bottom + 30f)
            path.lineTo(402f, bottom - 4f)
            path.close()
            fill.color = Color.rgb(255, 253, 243)
            c.drawPath(path, fill)
            stroke.color = INK
            stroke.strokeWidth = 6f
            c.drawPath(path, stroke)

            rr(c, left, top, left + bubbleW, bottom, 28f, Color.rgb(255, 253, 243), 6f)
            // speaker name
            val nameCol = when (speaker.id) {
                Characters.NARRATOR -> Color.rgb(108, 74, 182)
                Characters.TOMMY -> Color.rgb(214, 70, 50)
                Characters.LILY -> Color.rgb(214, 80, 140)
                Characters.MAYA -> Color.rgb(46, 140, 100)
                Characters.ROCKY -> Color.rgb(150, 96, 50)
                Characters.BENU -> Color.rgb(46, 140, 60)
                else -> Color.rgb(190, 110, 20)
            }
            val speakerName = if (speaker.id == Characters.NARRATOR) "Narrator" else speaker.name
            txt(c, speakerName, left + padX + 6f, top + padX + 20f, 24f, nameCol)
            txt(c, "Day $dayNumber", left + bubbleW - padX - 6f, top + padX + 20f, 20f, Color.rgb(120, 100, 80), Paint.Align.RIGHT)
            var ty = top + padX + nameH + 26f
            for (ln in lines) {
                txt(c, ln, left + padX + 6f, ty, size, INK)
                ty += lineH
            }
        }

        private fun drawTopRibbon(c: Canvas, step: StoryStep, sceneIndex: Int) {
            val label = "Step ${step.dayNumber} of 1000  •  Scene ${sceneIndex + 1}/${step.scenes.size}"
            text.textSize = 22f
            val w = text.measureText(label) + 44f
            rr(c, 24f, 24f, 24f + w, 72f, 24f, Color.argb(235, 255, 253, 243), 5f)
            txt(c, label, 46f, 57f, 22f, Color.rgb(60, 40, 25))
        }

        private fun drawLearningStrip(c: Canvas, learningEn: String) {
            val maxWidth = 610f
            val size = 23f
            val lines = wrap("Learn: $learningEn", maxWidth, size, 2)
            val h = 22f + lines.size * 30f + 6f
            val top = 1256f - h
            rr(c, 24f, top, 696f, 1256f, 22f, Color.rgb(255, 243, 196), 6f)
            circ(c, 54f, top + 28f, 12f, Color.rgb(255, 200, 61), 4f)
            var ty = top + 38f
            for (ln in lines) {
                txt(c, ln, 78f, ty, size, Color.rgb(60, 40, 25))
                ty += 30f
            }
        }

        // ---------- banner + portrait ----------

        fun drawBanner(c: Canvas, t: Float) {
            // 720 x 330
            skyRect.set(0f, 0f, 720f, 330f)
            shader = LinearGradient(0f, 0f, 0f, 330f, Color.rgb(126, 200, 245), Color.rgb(255, 240, 200), Shader.TileMode.CLAMP)
            sky.shader = shader
            c.drawRect(skyRect, sky)
            // sun
            circ(c, 84f, 68f, 36f, Color.rgb(255, 213, 79), 6f)
            // clouds
            oval(c, 300f, 36f, 400f, 76f, Color.WHITE, 5f)
            oval(c, 350f, 20f, 440f, 70f, Color.WHITE, 5f)
            oval(c, 560f, 54f, 650f, 90f, Color.WHITE, 5f)
            // hills
            oval(c, -120f, 150f, 330f, 420f, Color.rgb(107, 191, 110), 0f)
            oval(c, 380f, 160f, 860f, 430f, Color.rgb(91, 176, 95), 0f)
            // ground
            fill.color = Color.rgb(124, 203, 99)
            c.drawRect(0f, 232f, 720f, 330f, fill)
            stroke.color = INK
            stroke.strokeWidth = 5f
            c.drawLine(0f, 232f, 720f, 232f, stroke)
            // mini places across the village
            miniHouse(c, 86f, 268f)
            miniSchool(c, 206f, 268f)
            drawTree(c, 322f, 272f, 0.52f, t)
            oval(c, 386f, 252f, 486f, 292f, Color.rgb(79, 195, 247), 5f)
            miniDuck(c, 430f + sinf(t * 0.7f) * 14f, 262f)
            miniStall(c, 506f, 268f)
            miniSwing(c, 642f, 268f, t)
            drawTree(c, 706f, 272f, 0.5f, t)
            // title tag
            rr(c, 30f, 252f, 30f + 150f, 290f, 18f, Color.argb(235, 255, 253, 243), 4f)
            txt(c, Places.VILLAGE_EN, 46f, 279f, 17f, Color.rgb(60, 40, 25))
        }

        private fun miniHouse(c: Canvas, x: Float, y: Float) {
            rr(c, x - 40f, y - 62f, x + 40f, y, 6f, Color.rgb(243, 217, 164), 5f)
            tri(c, x - 52f, y - 60f, x, y - 100f, x + 52f, y - 60f, Color.rgb(229, 83, 61), 5f)
            rr(c, x - 12f, y - 34f, x + 12f, y, 6f, Color.rgb(139, 90, 43), 4f)
            rr(c, x - 32f, y - 48f, x - 16f, y - 32f, 3f, Color.rgb(160, 217, 255), 3f)
            rr(c, x + 16f, y - 48f, x + 32f, y - 32f, 3f, Color.rgb(160, 217, 255), 3f)
        }

        private fun miniSchool(c: Canvas, x: Float, y: Float) {
            rr(c, x - 44f, y - 66f, x + 44f, y, 6f, Color.rgb(255, 241, 208), 5f)
            tri(c, x - 54f, y - 64f, x, y - 102f, x + 54f, y - 64f, Color.rgb(74, 144, 217), 5f)
            rr(c, x - 10f, y - 30f, x + 10f, y, 4f, Color.rgb(109, 76, 65), 4f)
            for (i in 0 until 2) {
                rr(c, x - 34f + i * 40f, y - 50f, x - 20f + i * 40f, y - 36f, 3f, Color.rgb(160, 217, 255), 3f)
            }
            circ(c, x, y - 76f, 9f, Color.WHITE, 3f)
        }

        private fun miniDuck(c: Canvas, x: Float, y: Float) {
            oval(c, x - 14f, y - 8f, x + 10f, y + 4f, Color.WHITE, 4f)
            circ(c, x + 11f, y - 8f, 8f, Color.WHITE, 4f)
            tri(c, x + 18f, y - 8f, x + 28f, y - 5f, x + 18f, y - 2f, Color.rgb(255, 152, 0), 3f)
        }

        private fun miniStall(c: Canvas, x: Float, y: Float) {
            ln(c, x - 38f, y - 70f, x - 38f, y, Color.rgb(139, 90, 43), 5f, true)
            ln(c, x + 38f, y - 70f, x + 38f, y, Color.rgb(139, 90, 43), 5f, true)
            rr(c, x - 42f, y - 34f, x + 42f, y, 5f, Color.rgb(200, 161, 101), 5f)
            for (i in 0 until 4) {
                rr(c, x - 44f + i * 22f, y - 76f, x - 22f + i * 22f, y - 52f, 4f, if (i % 2 == 0) Color.rgb(229, 83, 61) else Color.WHITE, 4f)
            }
            circ(c, x - 20f, y - 40f, 7f, Color.rgb(255, 112, 67), 3f)
            circ(c, x, y - 40f, 7f, Color.rgb(102, 187, 106), 3f)
            circ(c, x + 20f, y - 40f, 7f, Color.rgb(255, 213, 79), 3f)
        }

        private fun miniSwing(c: Canvas, x: Float, y: Float, t: Float) {
            ln(c, x - 30f, y, x - 18f, y - 64f, Color.rgb(139, 90, 43), 6f, true)
            ln(c, x + 30f, y, x + 18f, y - 64f, Color.rgb(139, 90, 43), 6f, true)
            ln(c, x - 20f, y - 64f, x + 20f, y - 64f, Color.rgb(180, 120, 60), 7f, true)
            c.save()
            c.rotate(sinf(t * 1.6f).toFloat() * 12f, x, y - 64f)
            ln(c, x - 8f, y - 62f, x - 8f, y - 18f, Color.rgb(90, 70, 50), 3f)
            ln(c, x + 8f, y - 62f, x + 8f, y - 18f, Color.rgb(90, 70, 50), 3f)
            rr(c, x - 16f, y - 20f, x + 16f, y - 10f, 4f, Color.rgb(255, 138, 61), 4f)
            c.restore()
        }

        fun drawPortrait(c: Canvas, ch: Character, t: Float) {
            // 240 x 300, soft circle backdrop, character large in the middle
            fill.color = when (ch.id) {
                Characters.NARRATOR -> Color.rgb(232, 222, 250)
                Characters.TOMMY -> Color.rgb(255, 240, 196)
                Characters.LILY -> Color.rgb(255, 226, 240)
                Characters.MAYA -> Color.rgb(214, 242, 226)
                Characters.ROCKY -> Color.rgb(246, 228, 208)
                Characters.DADI -> Color.rgb(250, 236, 214)
                Characters.RAHIM -> Color.rgb(214, 242, 224)
                else -> Color.rgb(224, 246, 214)
            }
            c.drawRect(0f, 0f, 240f, 300f, fill)
            // ground strip
            oval(c, -40f, 252f, 280f, 360f, Color.rgb(124, 203, 99), 0f)
            drawCharacter(c, ch, 120f, 286f, 0.62f, Emotion.HAPPY, t, false)
        }
    }
}
