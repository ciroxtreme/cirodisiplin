package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.DecimalFormat

data class ExtractedApkResult(
    val file: File?,
    val fileSizeFormatted: String,
    val uri: Uri?,
    val savedLocationDesc: String
)

object ApkExtractorHelper {

    fun getApkFileSizeFormatted(context: Context): String {
        return try {
            val sourceDir = context.applicationInfo.sourceDir ?: return "30-50 MB"
            val srcFile = File(sourceDir)
            if (srcFile.exists()) formatFileSize(srcFile.length()) else "30-50 MB"
        } catch (_: Exception) {
            "30-50 MB"
        }
    }

    /**
     * User chooses their own folder via Android Storage Access Framework (SAF).
     * Writes APK directly to the selected destination Uri.
     */
    fun writeApkToUri(context: Context, destUri: Uri): ExtractedApkResult? {
        return try {
            val sourceDir = context.applicationInfo.sourceDir ?: return null
            val srcFile = File(sourceDir)
            if (!srcFile.exists()) return null

            context.contentResolver.openOutputStream(destUri)?.use { outStream ->
                FileInputStream(srcFile).use { inStream ->
                    inStream.copyTo(outStream)
                }
            } ?: return null

            val sizeBytes = srcFile.length()
            val formattedSize = formatFileSize(sizeBytes)

            ExtractedApkResult(
                file = null,
                fileSizeFormatted = formattedSize,
                uri = destUri,
                savedLocationDesc = "Folder Pilihan Pengguna (GameCheck.apk)"
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Save directly to public Downloads folder so it appears in the system file manager.
     */
    fun saveToPublicDownloads(context: Context): ExtractedApkResult? {
        return try {
            val sourceDir = context.applicationInfo.sourceDir ?: return null
            val srcFile = File(sourceDir)
            if (!srcFile.exists()) return null

            val sizeBytes = srcFile.length()
            val formattedSize = formatFileSize(sizeBytes)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "GameCheck.apk")
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.android.package-archive")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val destUri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return null

                context.contentResolver.openOutputStream(destUri)?.use { outStream ->
                    FileInputStream(srcFile).use { inStream ->
                        inStream.copyTo(outStream)
                    }
                }

                ExtractedApkResult(
                    file = null,
                    fileSizeFormatted = formattedSize,
                    uri = destUri,
                    savedLocationDesc = "Folder Download (/Download/GameCheck.apk)"
                )
            } else {
                val publicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!publicDir.exists()) publicDir.mkdirs()
                val destFile = File(publicDir, "GameCheck.apk")

                FileInputStream(srcFile).use { inStream ->
                    FileOutputStream(destFile).use { outStream ->
                        inStream.copyTo(outStream)
                    }
                }

                val uri = try {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        destFile
                    )
                } catch (_: Exception) {
                    Uri.fromFile(destFile)
                }

                ExtractedApkResult(
                    file = destFile,
                    fileSizeFormatted = formattedSize,
                    uri = uri,
                    savedLocationDesc = destFile.absolutePath
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Safely prepares a shareable APK in the app's cache directory so FileProvider can grant access.
     */
    fun getShareableUri(context: Context): Uri? {
        return try {
            val sourceDir = context.applicationInfo.sourceDir ?: return null
            val srcFile = File(sourceDir)
            if (!srcFile.exists()) return null

            val cacheApk = File(context.cacheDir, "GameCheck.apk")
            if (!cacheApk.exists() || cacheApk.length() != srcFile.length()) {
                FileInputStream(srcFile).use { inStream ->
                    FileOutputStream(cacheApk).use { outStream ->
                        inStream.copyTo(outStream)
                    }
                }
            }

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheApk
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareApk(context: Context, customUri: Uri? = null, fileSizeFormatted: String = "") {
        try {
            val targetUri = customUri ?: getShareableUri(context) ?: return

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, targetUri)
                putExtra(Intent.EXTRA_SUBJECT, "GameCheck.apk")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "File APK GameCheck${if (fileSizeFormatted.isNotEmpty()) " ($fileSizeFormatted)" else ""} siap diinstal atau diunggah ke file.wiki"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Bagikan / Simpan GameCheck.apk").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun copyTextToClipboard(context: Context, text: String, label: String = "Info") {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText(label, text)
            clipboard.setPrimaryClip(clip)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openFileWiki(context: Context) {
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://file.wiki")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(browserIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        val num = bytes / Math.pow(1024.0, digitGroups.toDouble())
        return DecimalFormat("#,##0.#").format(num) + " " + units[digitGroups]
    }
}
