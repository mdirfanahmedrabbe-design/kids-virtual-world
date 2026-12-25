package com.irfan.kidsvirtualworld.media

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import java.io.File

/**
 * Copies a finished movie into the public Downloads/KidsVirtualWorld folder so the
 * owner can watch or share it from any file manager. The original in app storage stays.
 */
object DownloadsExporter {

    const val FOLDER = "KidsVirtualWorld"

    fun export(context: Context, movieFile: File, displayName: String): Boolean {
        if (!movieFile.exists() || movieFile.length() <= 0L) return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                exportScoped(context, movieFile, displayName)
            } else {
                exportLegacy(context, movieFile, displayName)
            }
        } catch (e: Exception) {
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun exportScoped(context: Context, movieFile: File, displayName: String): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
        return try {
            val out = resolver.openOutputStream(uri) ?: return false
            out.use { o ->
                movieFile.inputStream().use { i -> i.copyTo(o, 64 * 1024) }
            }
            val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            true
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            false
        }
    }

    @Suppress("DEPRECATION")
    private fun exportLegacy(context: Context, movieFile: File, displayName: String): Boolean {
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), FOLDER)
        if (!dir.exists() && !dir.mkdirs()) return false
        var dest = File(dir, displayName)
        var n = 1
        while (dest.exists()) {
            dest = File(dir, displayName.replace(".mp4", " (${n}).mp4"))
            n++
        }
        movieFile.inputStream().use { i -> dest.outputStream().use { o -> i.copyTo(o, 64 * 1024) } }
        MediaScannerConnection.scanFile(context, arrayOf(dest.absolutePath), arrayOf("video/mp4"), null)
        return dest.length() > 0L
    }
}
