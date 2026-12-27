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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val durationDays: Int,
    val category: String = "Привычка",
    val emoji: String = "🎯",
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

data class PresetChallenge(
    val title: String,
    val description: String,
    val days: Int,
    val category: String,
    val emoji: String
)

object PresetCatalog {
    val categories = listOf("Здоровье", "Фокус", "Дисциплина", "Мышление")

    val list = listOf(
        PresetChallenge("Без сахара", "Никаких сладостей и сладких напитков. Почувствуй лёгкость и контроль.", 14, "Здоровье", "🍏"),
        PresetChallenge("Вода утром", "Выпивать стакан воды сразу после пробуждения каждый день.", 21, "Здоровье", "💧"),
        PresetChallenge("10 000 шагов", "Проходить не менее 10 000 шагов в день на свежем воздухе.", 30, "Здоровье", "👟"),
        PresetChallenge("Сон до полуночи", "Ложиться спать не позже 23:59 и давать организму полноценный отдых.", 30, "Здоровье", "🌙"),
        PresetChallenge("Растяжка вечером", "10 минут спокойной растяжки перед сном для гибкости и расслабления.", 21, "Здоровье", "🤸"),
        PresetChallenge("Холодный душ", "Завершать каждый душ 30 секундами холодной воды. Заряд бодрости!", 14, "Дисциплина", "🚿"),
        PresetChallenge("Ранний подъём", "Вставать в одно и то же раннее время без кнопки «ещё 5 минут».", 21, "Дисциплина", "🌅"),
        PresetChallenge("Без соцсетей утром", "Не открывать соцсети и мессенджеры до 10:00.", 14, "Фокус", "📵"),
        PresetChallenge("Глубокая работа", "25 минут сфокусированной работы без отвлечений каждый день.", 21, "Фокус", "🧠"),
        PresetChallenge("Чтение 10 страниц", "Минимум 10 страниц книги в день — 300 страниц за месяц.", 30, "Мышление", "📚"),
        PresetChallenge("Дневник благодарности", "Записывать 3 вещи, за которые ты благодарен сегодня.", 21, "Мышление", "✍️"),
        PresetChallenge("Медитация 5 минут", "5 минут тишины и наблюдения за дыханием каждый день.", 14, "Мышление", "🧘")
    )
}

object Motivation {
    val quotes = listOf(
        "Маленькие шаги каждый день ведут к большим переменам.",
        "Дисциплина — это выбор между тем, что хочется сейчас, и тем, что важно потом.",
        "Ты не обязан быть великим, чтобы начать. Начни, чтобы стать великим.",
        "Прогресс важнее совершенства.",
        "Сегодняшний день — ещё один шанс укрепить свою привычку.",
        "Не разрывай цепь: одна отметка сегодня сохраняет серию.",
        "Твоё будущее создаётся тем, что ты делаешь сегодня.",
        "Сложнее всего — начать. Дальше работает инерция.",
        "Каждый отмеченный день — голос за того, кем ты хочешь стать.",
        "Не сравнивай себя с другими. Сравнивай с собой вчерашним."
    )
}

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges WHERE isActive = 1 ORDER BY startDateMillis DESC")
    fun observeActive(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE isActive = 0 ORDER BY startDateMillis DESC")
    fun observeArchived(): Flow<List<Challenge>>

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

    @Query("SELECT COUNT(*) FROM checkins WHERE completed = 1")
    fun observeTotalCompleted(): Flow<Int>

    @Query("UPDATE challenges SET isActive = :active WHERE id = :id")
    suspend fun setActive(id: Int, active: Boolean)

    @Query("DELETE FROM challenges WHERE id = :id")
    suspend fun deleteChallenge(id: Int)

    @Query("DELETE FROM checkins WHERE challengeId = :id")
    suspend fun deleteCheckIns(id: Int)
}

@Database(entities = [Challenge::class, CheckIn::class], version = 2, exportSchema = false)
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
                    "impulse.db"
                ).fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}
