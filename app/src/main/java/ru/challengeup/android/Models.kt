package ru.challengeup.android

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
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val durationDays: Int,
    val startDateMillis: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

@Entity(tableName = "checkins", primaryKeys = ["challengeId", "dayIndex"])
data class CheckIn(
    val challengeId: Int,
    val dayIndex: Int,
    val completed: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

object PresetChallenges {
    val list = listOf(
        Triple("Без сахара", "Никаких сладостей и сладких напитков 14 дней", 14),
        Triple("Спать до полуночи", "Ложиться спать не позже 23:59 каждый день", 30),
        Triple("Читать каждый день", "Минимум 10 страниц книги в день", 21),
        Triple("Стакан воды утром", "Выпивать стакан воды сразу после пробуждения", 30),
        Triple("10 000 шагов", "Проходить не менее 10 000 шагов в день", 30),
        Triple("Без соцсетей утром", "Не открывать соцсети до 10:00", 14),
        Triple("Растяжка 10 минут", "10 минут растяжки каждый вечер", 21),
        Triple("Дневник благодарности", "Записывать 3 вещи, за которые благодарен", 30),
        Triple("Без кофе после 15:00", "Кофе и энергетики только до 15:00", 14),
        Triple("Холодный душ", "Завершать душ 30 секундами холодной воды", 21)
    )
}

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges WHERE isActive = 1 ORDER BY startDateMillis DESC")
    fun observeActive(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE id = :id")
    fun observeById(id: Int): Flow<Challenge?>

    @Insert
    suspend fun insert(challenge: Challenge): Long

    @Query("SELECT * FROM checkins WHERE challengeId = :id")
    fun observeCheckIns(id: Int): Flow<List<CheckIn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheckIn(checkIn: CheckIn)

    @Query("SELECT * FROM challenges WHERE isActive = 1 ORDER BY startDateMillis DESC")
    suspend fun getActiveSync(): List<Challenge>

    @Query("SELECT * FROM checkins WHERE challengeId = :id")
    suspend fun getCheckInsSync(id: Int): List<CheckIn>

    @Query("UPDATE challenges SET isActive = 0 WHERE id = :id")
    suspend fun archiveChallenge(id: Int)
}

@Database(entities = [Challenge::class, CheckIn::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): ChallengeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "challengeup.db"
                ).addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        val now = System.currentTimeMillis()
                        PresetChallenges.list.forEach { (title, desc, days) ->
                            db.execSQL(
                                "INSERT INTO challenges (title, description, durationDays, startDateMillis, isActive) VALUES (?, ?, ?, ?, 1)",
                                arrayOf(title, desc, days, now)
                            )
                        }
                    }
                }).build().also { INSTANCE = it }
            }
    }
}
