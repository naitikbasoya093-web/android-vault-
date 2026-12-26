package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class StoredAttachment(
    val storedFileName: String,
    val mimeType: String,
    val sizeBytes: Long
)

/**
 * Encrypts imported photos/PDFs using AES-256-GCM before persisting them inside
 * app-private internal storage. Validates every file path to block traversal.
 */
class VaultFileManager(private val context: Context) {
    private val vaultDir: File by lazy {
        File(context.filesDir, "encrypted_vault").apply {
            if (!exists()) mkdirs()
        }
    }

    private val allowedExtensions = setOf("kvenc")
    private val maxFileBytes = 20L * 1024L * 1024L // 20 MB cap per attachment

    private fun resolveSafeFile(storedName: String): File {
        require(storedName.isNotBlank() && !storedName.contains("/") && !storedName.contains("\\")) {
            "Invalid attachment filename."
        }
        val baseCanonical = vaultDir.canonicalFile
        val target = File(baseCanonical, storedName).canonicalFile
        require(target.path.startsWith(baseCanonical.path + File.separator)) {
            "Attachment path escapes vault directory."
        }
        require(target.extension in allowedExtensions) {
            "Unsupported vault file extension."
        }
        return target
    }

    suspend fun importAndEncrypt(uri: Uri): Result<StoredAttachment> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val detectedMime = resolver.getType(uri) ?: inferMimeType(uri)
            val plainBytes = resolver.openInputStream(uri)?.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(16 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    total += read
                    if (total > maxFileBytes) {
                        throw IllegalArgumentException("File exceeds 20 MB offline vault limit.")
                    }
                    out.write(buffer, 0, read)
                }
                out.toByteArray()
            } ?: throw IllegalStateException("Could not read selected file.")

            val encryptedBytes = CryptoManager.encryptBytes(plainBytes)
            val storedName = "doc_${UUID.randomUUID().toString().replace("-", "")}.kvenc"
            val destination = resolveSafeFile(storedName)
            destination.writeBytes(encryptedBytes)

            StoredAttachment(
                storedFileName = storedName,
                mimeType = detectedMime,
                sizeBytes = encryptedBytes.size.toLong()
            )
        }
    }

    suspend fun decryptToMemory(storedName: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val file = resolveSafeFile(storedName)
            require(file.exists()) { "Encrypted file not found on device." }
            CryptoManager.decryptBytes(file.readBytes())
        }
    }

    suspend fun deleteAttachment(storedName: String?) = withContext(Dispatchers.IO) {
        if (storedName.isNullOrBlank()) return@withContext
        runCatching {
            val file = resolveSafeFile(storedName)
            if (file.exists()) file.delete()
        }
    }

    suspend fun wipeAllFiles() = withContext(Dispatchers.IO) {
        runCatching {
            vaultDir.listFiles()?.forEach { file ->
                if (file.isFile) file.delete()
            }
        }
    }

    private fun inferMimeType(uri: Uri): String {
        val name = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull().orEmpty().lowercase()
        return when {
            name.endsWith(".pdf") -> "application/pdf"
            name.endsWith(".png") -> "image/png"
            name.endsWith(".webp") -> "image/webp"
            else -> "image/jpeg"
        }
    }
}
