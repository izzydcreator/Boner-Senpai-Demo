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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val onboarded: Boolean = false,
    val ageConfirmed18Plus: Boolean = false,
    val age: Int? = null,
    val name: String = "",
    val city: String = "",
    val cityPopulation: Long = 250_000L,
    val hobbiesJson: String = "[]",
    val customHobbiesJson: String = "[]",
    val consentPersonalization: Boolean = false,
    val followUpAnswersJson: String = "{}",
    val baseLivesPerSession: Int = DefaultConfig.DEFAULT_BASE_LIVES,
    val extraPer10MinPercent: Int = DefaultConfig.DEFAULT_EXTRA_PER_10_MIN_PERCENT,
    val sessionLivesCap: Int = DefaultConfig.DEFAULT_SESSION_CAP,
    val lastExtensionSyncMs: Long? = null,
    val previewQuotesEnabled: Boolean = false,
)

@Entity(tableName = "tracked_sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val source: String,
    val label: String,
    val domain: String? = null,
    val startTimeMs: Long,
    val durationMinutes: Int,
    val estimatedLives: Int,
    val note: String = "",
    val cheekyComment: String = "",
    val isDemo: Boolean = false,
)

@Entity(tableName = "domain_rules")
data class DomainRuleEntity(
    @PrimaryKey val domain: String,
    val addedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quote_history")
data class QuoteHistoryEntity(
    @PrimaryKey val quoteId: String,
    val shownAtMs: Long = System.currentTimeMillis(),
)

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: ProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearAll()
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM tracked_sessions ORDER BY startTimeMs DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM tracked_sessions ORDER BY startTimeMs DESC")
    suspend fun getAllOnce(): List<SessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<SessionEntity>)

    @Query("DELETE FROM tracked_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM tracked_sessions WHERE isDemo = 1")
    suspend fun clearDemoSessions()

    @Query("DELETE FROM tracked_sessions")
    suspend fun clearAll()
}

@Dao
interface DomainRuleDao {
    @Query("SELECT * FROM domain_rules ORDER BY domain ASC")
    fun observeAll(): Flow<List<DomainRuleEntity>>

    @Query("SELECT * FROM domain_rules ORDER BY domain ASC")
    suspend fun getAllOnce(): List<DomainRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: DomainRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<DomainRuleEntity>)

    @Query("DELETE FROM domain_rules WHERE domain = :domain")
    suspend fun deleteByDomain(domain: String)

    @Query("DELETE FROM domain_rules")
    suspend fun clearAll()
}

@Dao
interface QuoteHistoryDao {
    @Query("SELECT * FROM quote_history ORDER BY shownAtMs DESC")
    fun observeAll(): Flow<List<QuoteHistoryEntity>>

    @Query("SELECT quoteId FROM quote_history")
    suspend fun getSeenIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markSeen(entry: QuoteHistoryEntity)

    @Query("DELETE FROM quote_history")
    suspend fun clearAll()
}

@Database(
    entities = [
        ProfileEntity::class,
        SessionEntity::class,
        DomainRuleEntity::class,
        QuoteHistoryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun sessionDao(): SessionDao
    abstract fun domainRuleDao(): DomainRuleDao
    abstract fun quoteHistoryDao(): QuoteHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "boner_senpai_local.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
