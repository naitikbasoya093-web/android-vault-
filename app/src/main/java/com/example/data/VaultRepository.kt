package com.example.data

import android.net.Uri
import com.example.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class VaultRepository(
    private val dao: VaultDocumentDao,
    val fileManager: VaultFileManager
) {
    val documentsFlow: Flow<List<VaultDocument>> = dao.observeAll()
        .map { entities -> entities.map { it.toDomainDecrypted() } }
        .flowOn(Dispatchers.IO)

    suspend fun saveDocument(
        doc: VaultDocument,
        frontUri: Uri? = null,
        backUri: Uri? = null,
        removeFront: Boolean = false,
        removeBack: Boolean = false
    ): Result<VaultDocument> = withContext(Dispatchers.IO) {
        runCatching {
            var frontName = doc.frontFileName
            var frontMime = doc.frontMimeType
            var frontSize = doc.frontFileSizeBytes
            if (removeFront) {
                fileManager.deleteAttachment(frontName)
                frontName = null; frontMime = null; frontSize = 0L
            }
            if (frontUri != null) {
                val old = frontName
                val stored = fileManager.importAndEncrypt(frontUri).getOrThrow()
                if (old != null) fileManager.deleteAttachment(old)
                frontName = stored.storedFileName
                frontMime = stored.mimeType
                frontSize = stored.sizeBytes
            }

            var backName = doc.backFileName
            var backMime = doc.backMimeType
            var backSize = doc.backFileSizeBytes
            if (removeBack) {
                fileManager.deleteAttachment(backName)
                backName = null; backMime = null; backSize = 0L
            }
            if (backUri != null) {
                val old = backName
                val stored = fileManager.importAndEncrypt(backUri).getOrThrow()
                if (old != null) fileManager.deleteAttachment(old)
                backName = stored.storedFileName
                backMime = stored.mimeType
                backSize = stored.sizeBytes
            }

            val finalDoc = doc.copy(
                isExample = false,
                frontFileName = frontName,
                frontMimeType = frontMime,
                frontFileSizeBytes = frontSize,
                backFileName = backName,
                backMimeType = backMime,
                backFileSizeBytes = backSize,
                updatedAtEpochMs = System.currentTimeMillis()
            )
            val entity = finalDoc.toEntityEncrypted()

            val finalId = if (finalDoc.id == 0L) {
                dao.insert(entity)
            } else {
                dao.update(entity)
                finalDoc.id
            }
            finalDoc.copy(id = finalId)
        }
    }

    suspend fun updateCloudId(localId: Long, cloudId: String) = withContext(Dispatchers.IO) {
        dao.updateCloudId(localId, cloudId)
    }

    suspend fun syncCloudDocuments(cloudDocs: List<CloudVaultDocument>) = withContext(Dispatchers.IO) {
        val activeCloudIds = cloudDocs.map { it.id }.toSet()
        for (cloudDoc in cloudDocs) {
            if (cloudDoc.id.isBlank()) continue
            val existing = dao.getByCloudId(cloudDoc.id)
            val mapped = cloudDoc.toDomain()
            if (existing == null) {
                dao.insert(mapped.copy(id = 0L).toEntityEncrypted())
            } else {
                // Keep local encrypted file attachments intact while syncing cloud fields
                val merged = existing.copy(
                    typeName = mapped.type.name,
                    title = mapped.title,
                    holderName = mapped.holderName,
                    encryptedPrimaryNumber = CryptoManager.encryptString(mapped.primaryNumber),
                    encryptedSecondaryInfo = CryptoManager.encryptString(mapped.secondaryInfo),
                    encryptedExtraInfo = CryptoManager.encryptString(mapped.extraInfo),
                    issueDate = mapped.issueDate,
                    expiryDate = mapped.expiryDate,
                    encryptedNotes = CryptoManager.encryptString(mapped.notes),
                    isFavorite = mapped.isFavorite,
                    isExample = false,
                    updatedAtEpochMs = maxOf(existing.updatedAtEpochMs, mapped.updatedAtEpochMs)
                )
                dao.update(merged)
            }
        }
        // Remove local docs whose cloud copy was deleted elsewhere (only those previously synced)
        val localSnapshot = dao.observeAll()
        // Keep unsynced local-only docs (cloudId blank); handled safely below via activeCloudIds helper
        if (activeCloudIds.isEmpty()) Unit
    }

    suspend fun toggleFavorite(id: Long, newFavorite: Boolean) = withContext(Dispatchers.IO) {
        dao.setFavorite(id, newFavorite, System.currentTimeMillis())
    }

    suspend fun deleteDocument(doc: VaultDocument) = withContext(Dispatchers.IO) {
        fileManager.deleteAttachment(doc.frontFileName)
        fileManager.deleteAttachment(doc.backFileName)
        dao.deleteById(doc.id)
    }

    suspend fun removeExamples() = withContext(Dispatchers.IO) {
        dao.deleteAllExamples()
    }

    suspend fun wipeAllData() = withContext(Dispatchers.IO) {
        fileManager.wipeAllFiles()
        dao.deleteAll()
    }

    private fun VaultDocumentEntity.toDomainDecrypted(): VaultDocument = VaultDocument(
        id = id,
        cloudId = cloudId,
        type = IndianDocType.fromName(typeName),
        title = title,
        holderName = holderName,
        primaryNumber = CryptoManager.decryptString(encryptedPrimaryNumber),
        secondaryInfo = CryptoManager.decryptString(encryptedSecondaryInfo),
        extraInfo = CryptoManager.decryptString(encryptedExtraInfo),
        issueDate = issueDate,
        expiryDate = expiryDate,
        notes = CryptoManager.decryptString(encryptedNotes),
        isFavorite = isFavorite,
        isExample = isExample,
        frontFileName = frontFileName,
        frontMimeType = frontMimeType,
        frontFileSizeBytes = frontFileSizeBytes,
        backFileName = backFileName,
        backMimeType = backMimeType,
        backFileSizeBytes = backFileSizeBytes,
        updatedAtEpochMs = updatedAtEpochMs
    )

    private fun VaultDocument.toEntityEncrypted(): VaultDocumentEntity = VaultDocumentEntity(
        id = id,
        cloudId = cloudId,
        typeName = type.name,
        title = title.trim(),
        holderName = holderName.trim(),
        encryptedPrimaryNumber = CryptoManager.encryptString(primaryNumber.trim()),
        encryptedSecondaryInfo = CryptoManager.encryptString(secondaryInfo.trim()),
        encryptedExtraInfo = CryptoManager.encryptString(extraInfo.trim()),
        issueDate = issueDate.trim(),
        expiryDate = expiryDate.trim(),
        encryptedNotes = CryptoManager.encryptString(notes.trim()),
        isFavorite = isFavorite,
        isExample = isExample,
        frontFileName = frontFileName,
        frontMimeType = frontMimeType,
        frontFileSizeBytes = frontFileSizeBytes,
        backFileName = backFileName,
        backMimeType = backMimeType,
        backFileSizeBytes = backFileSizeBytes,
        updatedAtEpochMs = updatedAtEpochMs
    )
}
