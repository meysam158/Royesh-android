package org.isoron.uhabits.activities.coach

import android.content.Context
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

/**
 * Optional, resumable download of the selected GGUF artifact into app-private storage.
 * The SHA-256 pin is checked before the model is promoted to its final filename.
 */
class LocalModelDownloadManager(context: Context) {
    private val appContext = context.applicationContext

    companion object {
        const val MODEL_NAME = "DeepSeek-R1-Distill-Qwen-1.5B.Q4_K_S.gguf"
        const val MODEL_SHA256 = "189d1814c13e9db91102708d8149fdebd2fd604c7d38b2cba48e35c155adf670"
        const val MODEL_URL = "https://huggingface.co/QuantFactory/DeepSeek-R1-Distill-Qwen-1.5B-GGUF/resolve/main/DeepSeek-R1-Distill-Qwen-1.5B.Q4_K_S.gguf"
        private const val SAFETY_MARGIN_BYTES = 96L * 1024L * 1024L
    }

    private val modelDirectory: File
        get() = File(appContext.filesDir, "local-models")

    val modelFile: File
        get() = File(modelDirectory, MODEL_NAME)

    val isInstalled: Boolean
        get() = modelFile.isFile && modelFile.length() > 0L

    suspend fun download(onProgress: (downloaded: Long, total: Long) -> Unit): File =
        withContext(Dispatchers.IO) {
            if (isInstalled && sha256(modelFile) == MODEL_SHA256) return@withContext modelFile
            if (isInstalled) modelFile.delete()

            if (!modelDirectory.exists() && !modelDirectory.mkdirs()) {
                throw IOException("امکان ساخت پوشه مدل وجود ندارد.")
            }

            val partial = File(modelDirectory, "$MODEL_NAME.part")
            val existingBytes = partial.length()
            val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 45_000
                instanceFollowRedirects = true
                setRequestProperty("Accept-Encoding", "identity")
                if (existingBytes > 0L) setRequestProperty("Range", "bytes=$existingBytes-")
            }

            try {
                connection.connect()
                val code = connection.responseCode
                if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) {
                    throw IOException("سرور دانلود پاسخ معتبر نداد: HTTP $code")
                }

                val append = existingBytes > 0L && code == HttpURLConnection.HTTP_PARTIAL
                if (!append && partial.exists() && !partial.delete()) {
                    throw IOException("امکان بازنشانی فایل نیمه‌کاره وجود ندارد.")
                }
                val startingBytes = if (append) existingBytes else 0L
                val responseLength = connection.contentLengthLong
                val totalBytes = parseTotalBytes(connection.getHeaderField("Content-Range"))
                    ?: if (responseLength >= 0L) startingBytes + responseLength else -1L
                val requiredBytes = if (responseLength > 0L) responseLength else SAFETY_MARGIN_BYTES
                val freeBytes = StatFs(modelDirectory.absolutePath).availableBytes
                if (freeBytes < requiredBytes + SAFETY_MARGIN_BYTES) {
                    throw IOException("فضای خالی کافی برای دانلود مدل وجود ندارد.")
                }

                var downloaded = startingBytes
                connection.inputStream.use { input ->
                    FileOutputStream(partial, append).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE * 4)
                        while (true) {
                            coroutineContext.ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            downloaded += count
                            onProgress(downloaded, totalBytes)
                        }
                        output.fd.sync()
                    }
                }

                coroutineContext.ensureActive()
                val actualHash = sha256(partial)
                if (!actualHash.equals(MODEL_SHA256, ignoreCase = true)) {
                    partial.delete()
                    throw IOException("اعتبارسنجی SHA-256 مدل ناموفق بود؛ فایل ناقص یا تغییرکرده حذف شد.")
                }
                if (modelFile.exists() && !modelFile.delete()) {
                    throw IOException("امکان جایگزینی نسخه قبلی مدل وجود ندارد.")
                }
                if (!partial.renameTo(modelFile)) {
                    throw IOException("امکان ثبت فایل مدل در حافظه خصوصی برنامه وجود ندارد.")
                }
                modelFile
            } finally {
                connection.disconnect()
            }
        }

    private fun parseTotalBytes(contentRange: String?): Long? =
        contentRange?.substringAfterLast('/')?.toLongOrNull()?.takeIf { it > 0L }

    private fun sha256(file: File): String = LocalModelIntegrity.sha256(file)
}

internal object LocalModelIntegrity {
    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE * 4)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
