package com.ikykalok.Drop.util

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import com.ikykalok.Drop.MainActivity
import kotlin.math.max

data class IconTransform(
    val scale: Float,
    val centerX: Float,
    val centerY: Float,
    val zoom: Float,
    val panX: Float,
    val panY: Float,
)

fun computeIconTransform(
    srcWidth: Int,
    srcHeight: Int,
    frameSize: Float,
    zoom: Float,
    panX: Float,
    panY: Float,
): IconTransform {
    val cover = max(frameSize / srcWidth.coerceAtLeast(1), frameSize / srcHeight.coerceAtLeast(1))
    val clampedZoom = zoom.coerceIn(MIN_ICON_ZOOM, MAX_ICON_ZOOM)
    val scale = cover * clampedZoom
    val maxPanX = max(0f, (srcWidth * scale - frameSize) / 2f / frameSize)
    val maxPanY = max(0f, (srcHeight * scale - frameSize) / 2f / frameSize)
    val clampedPanX = panX.coerceIn(-maxPanX, maxPanX)
    val clampedPanY = panY.coerceIn(-maxPanY, maxPanY)
    return IconTransform(
        scale = scale,
        centerX = frameSize / 2f + clampedPanX * frameSize,
        centerY = frameSize / 2f + clampedPanY * frameSize,
        zoom = clampedZoom,
        panX = clampedPanX,
        panY = clampedPanY,
    )
}

const val MIN_ICON_ZOOM = 1f
const val MAX_ICON_ZOOM = 5f

/** Turns a picture from the gallery into a home-screen shortcut icon for Drop. */
object CustomIconShortcut {
    const val SHORTCUT_ID = "drop_custom_app_icon"

    private const val ICON_SIZE_PX = 432
    private const val FRAME_SIZE_PX = 288
    private const val MAX_SOURCE_PX = 1536

    enum class PinResult {
        REQUESTED,
        UPDATED,
        FAILED,
    }

    fun isSupported(context: Context): Boolean =
        context.getSystemService(ShortcutManager::class.java)?.isRequestPinShortcutSupported == true

    fun decode(context: Context, uri: Uri): Bitmap? =
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val longest = max(info.size.width, info.size.height)
                    if (longest > MAX_SOURCE_PX) {
                        val ratio = MAX_SOURCE_PX.toFloat() / longest
                        decoder.setTargetSize(
                            (info.size.width * ratio).toInt().coerceAtLeast(1),
                            (info.size.height * ratio).toInt().coerceAtLeast(1),
                        )
                    }
                }
            } else {
                decodeLegacy(context, uri)
            }
        }.getOrNull()

    private fun decodeLegacy(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > MAX_SOURCE_PX * 2) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap =
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                ?: return null
        val orientation =
            runCatching {
                resolver.openInputStream(uri)?.use {
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }
            }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postScale(-1f, 1f)
                matrix.postRotate(270f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postScale(-1f, 1f)
                matrix.postRotate(90f)
            }
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun render(source: Bitmap, zoom: Float, panX: Float, panY: Float): Bitmap {
        val result = Bitmap.createBitmap(ICON_SIZE_PX, ICON_SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val scaled1x1 = Bitmap.createScaledBitmap(source, 1, 1, true)
        canvas.drawColor(scaled1x1.getPixel(0, 0))
        if (scaled1x1 !== source) scaled1x1.recycle()

        val frame = computeIconTransform(
            source.width,
            source.height,
            FRAME_SIZE_PX.toFloat(),
            zoom,
            panX,
            panY,
        )
        val offset = (ICON_SIZE_PX - FRAME_SIZE_PX) / 2f
        val matrix = Matrix().apply {
            postTranslate(-source.width / 2f, -source.height / 2f)
            postScale(frame.scale, frame.scale)
            postTranslate(frame.centerX + offset, frame.centerY + offset)
        }
        canvas.save()
        canvas.clipRect(offset, offset, offset + FRAME_SIZE_PX, offset + FRAME_SIZE_PX)
        canvas.drawBitmap(source, matrix, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
        canvas.restore()
        return result
    }

    fun pin(context: Context, icon: Bitmap, label: String): PinResult {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return PinResult.FAILED
        val launch = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val shortcut = ShortcutInfo.Builder(context, SHORTCUT_ID)
            .setShortLabel(label)
            .setLongLabel(label)
            .setIcon(Icon.createWithAdaptiveBitmap(icon))
            .setIntent(launch)
            .build()
        val alreadyPinned = manager.pinnedShortcuts.any { it.id == SHORTCUT_ID }
        if (alreadyPinned && manager.updateShortcuts(listOf(shortcut))) {
            return PinResult.UPDATED
        }
        return if (manager.requestPinShortcut(shortcut, null)) PinResult.REQUESTED else PinResult.FAILED
    }
}
