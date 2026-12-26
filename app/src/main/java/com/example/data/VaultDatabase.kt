package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "vault_documents")
data class VaultDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val cloudId: String = "",
    val typeName: String,
    val title: String,
    val holderName: String,
    val encryptedPrimaryNumber: String,
    val encryptedSecondaryInfo: String,
    val encryptedExtraInfo: String,
    val issueDate: String,
    val expiryDate: String,
    val encryptedNotes: String,
    val isFavorite: Boolean,
    val isExample: Boolean,
    val frontFileName: String?,
    val frontMimeType: String?,
    val frontFileSizeBytes: Long,
    val backFileName: String?,
    val backMimeType: String?,
    val backFileSizeBytes: Long,
    val updatedAtEpochMs: Long
)

@Dao
interface VaultDocumentDao {
    @Query("SELECT * FROM vault_documents ORDER BY isFavorite DESC, updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<VaultDocumentEntity>>

    @Query("SELECT * FROM vault_documents WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getByCloudId(cloudId: String): VaultDocumentEntity?

    @Query("SELECT * FROM vault_documents WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): VaultDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: VaultDocumentEntity): Long

    @Update
    suspend fun update(entity: VaultDocumentEntity)

    @Query("UPDATE vault_documents SET cloudId = :cloudId WHERE id = :id")
    suspend fun updateCloudId(id: Long, cloudId: String)

    @Query("UPDATE vault_documents SET isFavorite = :favorite, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean, updatedAt: Long)

    @Query("DELETE FROM vault_documents WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM vault_documents WHERE isExample = 1")
    suspend fun deleteAllExamples()

    @Query("DELETE FROM vault_documents")
    suspend fun deleteAll()
}

@Database(
    entities = [VaultDocumentEntity::class],
    version = 2,
    exportSchema = false
)
abstract class VaultDatabase : RoomDatabase() {
    abstract fun vaultDocumentDao(): VaultDocumentDao

    companion object {
        @Volatile
        private var INSTANCE: VaultDatabase? = null

        fun getInstance(context: Context): VaultDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VaultDatabase::class.java,
                    "android_vault_encrypted.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
