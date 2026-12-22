// Added for FatiCam
package com.hinnka.mycamera.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Skin smoothing for faces in the saved photo. */
object BeautyFilter {
    private const val PREFS = "faticam_beauty"
    private const val KEY = "strength"

    fun strength(context: Context): Float =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getFloat(KEY, 0f)

    fun setStrength(context: Context, value: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat(KEY, value).apply()
    }

    /** Returns [source] unchanged when disabled, when no face is found, or on failure. */
    fun apply(context: Context, source: Bitmap): Bitmap {
        val amount = strength(context).coerceIn(0f, 1f)
        if (amount <= 0f) return source
        return try {
            val input = if (source.config == Bitmap.Config.ARGB_8888) source
                else source.copy(Bitmap.Config.ARGB_8888, false)
            val faces = BlazeFaceDetector(context, 0.6f).use { it.detect(input) }
            if (faces.isEmpty()) return source
            val out = input.copy(Bitmap.Config.ARGB_8888, true)
            for (face in faces) smooth(out, face, amount)
            out
        } catch (error: Throwable) {
            Log.w("BeautyFilter", "Skipped", error)
            source
        }
    }

    private fun smooth(bitmap: Bitmap, face: BlazeFaceDetector.Detection, amount: Float) {
        val bw = bitmap.width
        val bh = bitmap.height
        val boxW = face.box.width() * bw
        val boxH = face.box.height() * bh
        val left = (face.box.left * bw - boxW * 0.15f).toInt().coerceIn(0, bw - 1)
        val top = (face.box.top * bh - boxH * 0.35f).toInt().coerceIn(0, bh - 1)
        val right = (face.box.right * bw + boxW * 0.15f).toInt().coerceIn(left + 1, bw)
        val bottom = (face.box.bottom * bh + boxH * 0.15f).toInt().coerceIn(top + 1, bh)
        val w = right - left
        val h = bottom - top
        if (w < 32 || h < 32) return

        val scale = min(1f, 500f / max(w, h))
        val sw = max(1, (w * scale).toInt())
        val sh = max(1, (h * scale).toInt())
        val region = Bitmap.createBitmap(bitmap, left, top, w, h)
        val small = Bitmap.createScaledBitmap(region, sw, sh, true)
        val pixels = IntArray(sw * sh)
        small.getPixels(pixels, 0, sw, 0, 0, sw, sh)

        // Self-guided filter: flattens blemishes while keeping strong edges.
        val radius = max(2, sw / 40)
        val eps = 400f
        val delta = Array(3) { FloatArray(sw * sh) }
        for (c in 0 until 3) {
            val shift = 16 - c * 8
            val v = FloatArray(sw * sh) { ((pixels[it] shr shift) and 255).toFloat() }
            val mean = blur(v, sw, sh, radius)
            val corr = blur(FloatArray(v.size) { v[it] * v[it] }, sw, sh, radius)
            val a = FloatArray(v.size) {
                val variance = max(0f, corr[it] - mean[it] * mean[it])
                variance / (variance + eps)
            }
            val b = FloatArray(v.size) { mean[it] * (1f - a[it]) }
            val ma = blur(a, sw, sh, radius)
            val mb = blur(b, sw, sh, radius)
            for (i in v.indices) delta[c][i] = ma[i] * v[i] + mb[i] - v[i]
        }

        // Features to protect: both eyes and the mouth.
        val k = face.keypoints
        val protect = intArrayOf(0, 1, 3).map { (k[it * 2] * bw - left) to (k[it * 2 + 1] * bh - top) }
        val protectRadius = boxW * 0.13f

        val row = IntArray(w)
        for (y in 0 until h) {
            bitmap.getPixels(row, 0, w, left, top + y, w, 1)
            for (x in 0 until w) {
                val color = row[x]
                val r = Color.red(color)
                val g = Color.green(color)
                val bl = Color.blue(color)
                val cb = 128 - 0.169f * r - 0.331f * g + 0.5f * bl
                val cr = 128 + 0.5f * r - 0.419f * g - 0.081f * bl
                if (cb < 75f || cb > 130f || cr < 133f || cr > 178f) continue

                val dx = (x - w / 2f) / (w / 2f)
                val dy = (y - h / 2f) / (h / 2f)
                var mask = ((1f - sqrt(dx * dx + dy * dy)) * 3f).coerceIn(0f, 1f)
                for ((px, py) in protect) {
                    val distance = sqrt((x - px) * (x - px) + (y - py) * (y - py))
                    mask *= ((distance / protectRadius) - 0.6f).coerceIn(0f, 1f)
                }
                if (mask <= 0f) continue

                // Bilinear sample of the low resolution correction.
                val fx = x * (sw - 1f) / (w - 1)
                val fy = y * (sh - 1f) / (h - 1)
                val x0 = fx.toInt()
                val y0 = fy.toInt()
                val x1 = min(sw - 1, x0 + 1)
                val y1 = min(sh - 1, y0 + 1)
                val tx = fx - x0
                val ty = fy - y0
                fun sample(d: FloatArray): Float =
                    (d[y0 * sw + x0] * (1 - tx) + d[y0 * sw + x1] * tx) * (1 - ty) +
                        (d[y1 * sw + x0] * (1 - tx) + d[y1 * sw + x1] * tx) * ty

                val weight = mask * amount
                val lift = 8f * weight
                row[x] = Color.argb(
                    Color.alpha(color),
                    (r + sample(delta[0]) * weight + lift).toInt().coerceIn(0, 255),
                    (g + sample(delta[1]) * weight + lift).toInt().coerceIn(0, 255),
                    (bl + sample(delta[2]) * weight + lift).toInt().coerceIn(0, 255),
                )
            }
            bitmap.setPixels(row, 0, w, left, top + y, w, 1)
        }
    }

    private fun blur(src: FloatArray, w: Int, h: Int, r: Int): FloatArray {
        val tmp = FloatArray(src.size)
        val out = FloatArray(src.size)
        for (y in 0 until h) pass(src, tmp, y * w, 1, w, r)
        for (x in 0 until w) pass(tmp, out, x, w, h, r)
        return out
    }

    private fun pass(src: FloatArray, dst: FloatArray, start: Int, step: Int, n: Int, r: Int) {
        var sum = 0f
        for (i in -r..r) sum += src[start + i.coerceIn(0, n - 1) * step]
        for (i in 0 until n) {
            dst[start + i * step] = sum / (2 * r + 1)
            sum += src[start + min(n - 1, i + r + 1) * step] - src[start + max(0, i - r) * step]
        }
    }
}
