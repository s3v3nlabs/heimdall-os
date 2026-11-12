// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity
data class AuditEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val atMs: Long,
    val kind: String,
    val message: String,
)

@Dao
interface AuditDao {
    @Insert
    suspend fun insert(entry: AuditEntry)

    @Query("SELECT * FROM AuditEntry ORDER BY atMs DESC LIMIT :limit")
    fun recent(limit: Int = 100): Flow<List<AuditEntry>>

    @Query("SELECT COUNT(*) FROM AuditEntry")
    suspend fun count(): Int
}

@Database(entities = [AuditEntry::class], version = 1, exportSchema = false)
abstract class AuditDatabase : RoomDatabase() {
    abstract fun auditDao(): AuditDao

    companion object {
        fun create(context: Context): AuditDatabase =
            Room.databaseBuilder(context, AuditDatabase::class.java, "heimdall-audit.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
