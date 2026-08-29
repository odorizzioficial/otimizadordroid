package com.otimizadordroid.shizuku

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Writes log content to a .txt file. By default that's the public Downloads folder
 * (Android 10+ via MediaStore, no permission needed; pre-10 via direct file write).
 * If the user picked a custom folder (see SettingsScreen's folder picker, backed by
 * Storage Access Framework), writes there instead via DocumentFile.
 */
object LogExporter {

    /** Returns the saved file's display name on success, or null on failure. */
    fun export(context: Context, lines: List<String>, folderUri: String? = null): String? {
        if (lines.isEmpty()) return null
        return exportContent(context, lines.joinToString("\n"), "otimizadordroid_log", folderUri)
    }

    /** Same as [export] but for a single block of text (e.g. a crash stack trace)
     *  instead of a list of log lines. */
    fun exportText(context: Context, content: String, filePrefix: String = "otimizadordroid_crash", folderUri: String? = null): String? {
        if (content.isBlank()) return null
        return exportContent(context, content, filePrefix, folderUri)
    }

    /**
     * Combines the regular debug log with the last crash log (if any) into one file -
     * so the user only has to grab and send a single .txt for a bug report instead of
     * two separate ones.
     */
    fun exportCombined(context: Context, debugLines: List<String>, crashContent: String?, folderUri: String? = null): String? {
        val sections = mutableListOf<String>()
        if (debugLines.isNotEmpty()) {
            sections += "===== LOG DE DEPURAÇÃO =====\n" + debugLines.joinToString("\n")
        }
        if (!crashContent.isNullOrBlank()) {
            sections += "===== ÚLTIMO ERRO/CRASH =====\n$crashContent"
        }
        if (sections.isEmpty()) return null
        return exportContent(context, sections.joinToString("\n\n"), "otimizadordroid_log_erro", folderUri)
    }

    private fun exportContent(context: Context, content: String, filePrefix: String, folderUri: String?): String? {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val filename = "${filePrefix}_$timestamp.txt"

        return try {
            if (folderUri != null) {
                writeToCustomFolder(context, Uri.parse(folderUri), filename, content)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                writeToDownloadsMediaStore(context, filename, content)
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                File(downloadsDir, filename).writeText(content)
                filename
            }
        } catch (t: Throwable) {
            null
        }
    }

    private fun writeToDownloadsMediaStore(context: Context, filename: String, content: String): String? {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        resolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) } ?: return null
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        return filename
    }

    private fun writeToCustomFolder(context: Context, treeUri: Uri, filename: String, content: String): String? {
        val treeDoc = DocumentFile.fromTreeUri(context, treeUri) ?: return null
        val file = treeDoc.createFile("text/plain", filename) ?: return null
        context.contentResolver.openOutputStream(file.uri)?.use { it.write(content.toByteArray()) } ?: return null
        return filename
    }

    /** Human-friendly label for a persisted tree URI, e.g. "Download" or "Documents/Logs" -
     *  used to show the user which folder is currently selected. */
    fun displayNameFor(uri: String): String {
        return runCatching {
            val docId = DocumentsContract.getTreeDocumentId(Uri.parse(uri))
            docId.substringAfterLast(':').ifBlank { docId }
        }.getOrDefault(uri)
    }
}
