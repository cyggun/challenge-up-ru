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
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

const val MAX_FREEZES_PER_CHALLENGE = 3
const val XP_PER_DAY = 10
const val XP_PER_FINISHED_CHALLENGE = 50
const val XP_PER_LEVEL = 100

object TimeGuard {
    private const val PREFS_NAME = "impulse_time_guard"
    private const val KEY_MAX_EPOCH_DAY = "max_epoch_day"

    @Volatile
    var effectiveTodayEpochDay: Long = LocalDate.now().toEpochDay()
        private set

    fun refresh(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getLong(KEY_MAX_EPOCH_DAY, 0L)
        val realToday = LocalDate.now().toEpochDay()
        val effective = if (stored > realToday) stored else realToday
        if (effective != stored) {
            prefs.edit().putLong(KEY_MAX_EPOCH_DAY, effective).apply()
        }
        effectiveTodayEpochDay = effective
    }
}

object ReminderFrequency {
    const val DAILY = "DAILY"
    const val WEEKDAYS = "WEEKDAYS"
    const val EVERY_2_DAYS = "EVERY_2_DAYS"
    const val EVERY_3_DAYS = "EVERY_3_DAYS"
    const val WEEKLY = "WEEKLY"

    val options = listOf(
        DAILY to "Ежедневно",
        WEEKDAYS to "По будням",
        EVERY_2_DAYS to "Через день",
        EVERY_3_DAYS to "Каждые 3 дня",
        WEEKLY to "Раз в неделю"
    )

    fun label(code: String): String =
        options.firstOrNull { it.first == code }?.second ?: "Ежедневно"

    fun shouldNotifyToday(code: String, startDateMillis: Long, todayEpochDay: Long): Boolean {
        val startDay = DateHelper.millisToEpochDay(startDateMillis)
        val diff = (todayEpochDay - startDay).coerceAtLeast(0L).toInt()
        return when (code) {
            WEEKDAYS -> {
                val dow = LocalDate.ofEpochDay(todayEpochDay).dayOfWeek.value
                dow in 1..5
            }
            EVERY_2_DAYS -> diff % 2 == 0
            EVERY_3_DAYS -> diff % 3 == 0
            WEEKLY -> diff % 7 == 0
            else -> true
        }
    }
}

@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val durationDays: Int,
    val category: String = "Привычка",
    val emoji: String = "🎯",
    val iconColorHex: String = "", // <-- НОВОЕ: цвет фона иконки (пустой = цвет категории)
    val startDateMillis: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val reminderFrequency: String = ReminderFrequency.DAILY
)

@Entity(tableName = "checkins", primaryKeys = ["challengeId", "dayIndex"])
data class CheckIn(
    val challengeId: Int,
    val dayIndex: Int,
    val completed: Boolean,
    val skipped: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class PresetChallenge(
    val title: String,
    val description: String,
    val days: Int,
    val category: String,
    val emoji: String
)

data class ChallengeWithStats(
    val challenge: Challenge,
    val completedDays: Int,
    val skippedDays: Int,
    val freezesLeft: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val todayIndex: Int,
    val todayDone: Boolean,
    val todaySkipped: Boolean,
    val yesterdayIndex: Int,
    val yesterdayDone: Boolean,
    val yesterdaySkipped: Boolean,
    val yesterdayMissed: Boolean,
    val isFinished: Boolean
)

data class UserLevel(
    val level: Int,
    val xp: Int,
    val xpInLevel: Int,
    val xpNeeded: Int,
    val progress: Float
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val unlocked: Boolean,
    val progressText: String,
    val progressFraction: Float
)

object DateHelper {
    fun todayEpochDay(): Long = TimeGuard.effectiveTodayEpochDay

    fun millisToEpochDay(millis: Long): Long =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .toEpochDay()

    fun startOfTodayMillis(): Long =
        LocalDate.ofEpochDay(todayEpochDay())
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    fun hourOfDay(millis: Long): Int =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .hour

    fun todayIndex(startDateMillis: Long, durationDays: Int): Int {
        val diff = (todayEpochDay() - millisToEpochDay(startDateMillis)).toInt()
        return diff.coerceIn(0, (durationDays - 1).coerceAtLeast(0))
    }

    fun calculateCurrentStreak(
        completedSet: Set<Int>,
        skippedSet: Set<Int>,
        todayIdx: Int
    ): Int {
        var cursor = todayIdx
        if (!completedSet.contains(todayIdx) && !skippedSet.contains(todayIdx)) {
            cursor = todayIdx - 1
        }
        var streak = 0
        while (cursor >= 0) {
            if (completedSet.contains(cursor)) {
                streak++
                cursor--
            } else if (skippedSet.contains(cursor)) {
                cursor--
            } else {
                break
            }
        }
        return streak
    }

    fun calculateBestStreak(
        completedSet: Set<Int>,
        skippedSet: Set<Int>,
        durationDays: Int
    ): Int {
        if (completedSet.isEmpty()) return 0
        var best = 0
        var current = 0
        for (i in 0 until durationDays) {
            when {
                completedSet.contains(i) -> current++
                skippedSet.contains(i) -> { }
                else -> {
                    if (current > best) best = current
                    current = 0
                }
            }
        }
        if (current > best) best = current
        return best
    }

    fun buildStats(challenge: Challenge, checkIns: List<CheckIn>): ChallengeWithStats {
        val completedSet = checkIns.filter { it.completed }.map { it.dayIndex }.toSet()
        val skippedSet = checkIns
            .filter { it.skipped && !it.completed }
            .map { it.dayIndex }
            .toSet()

        val todayIdx = todayIndex(challenge.startDateMillis, challenge.durationDays)
        val yesterdayIdx = todayIdx - 1

        val completed = completedSet.size.coerceAtMost(challenge.durationDays)
        val skippedCount = skippedSet.size
        val freezesLeft = (MAX_FREEZES_PER_CHALLENGE - skippedCount).coerceAtLeast(0)
        val current = calculateCurrentStreak(completedSet, skippedSet, todayIdx)
        val best = calculateBestStreak(completedSet, skippedSet, challenge.durationDays)
        val todayDone = completedSet.contains(todayIdx)
        val todaySkipped = skippedSet.contains(todayIdx)
        val yDone = yesterdayIdx >= 0 && completedSet.contains(yesterdayIdx)
        val ySkipped = yesterdayIdx >= 0 && skippedSet.contains(yesterdayIdx)
        val yMissed = yesterdayIdx >= 0 && !yDone && !ySkipped
        val finished = challenge.durationDays > 0 && completedSet.size >= challenge.durationDays

        return ChallengeWithStats(
            challenge = challenge,
            completedDays = completed,
            skippedDays = skippedCount,
            freezesLeft = freezesLeft,
            currentStreak = current,
            bestStreak = best,
            todayIndex = todayIdx,
            todayDone = todayDone,
            todaySkipped = todaySkipped,
            yesterdayIndex = yesterdayIdx,
            yesterdayDone = yDone,
            yesterdaySkipped = ySkipped,
            yesterdayMissed = yMissed,
            isFinished = finished
        )
    }

    fun calculateUserLevel(totalCompleted: Int, finishedChallenges: Int): UserLevel {
        val xp = totalCompleted * XP_PER_DAY + finishedChallenges * XP_PER_FINISHED_CHALLENGE
        val level = (xp / XP_PER_LEVEL) + 1
        val xpInLevel = xp % XP_PER_LEVEL
        val progress = xpInLevel.toFloat() / XP_PER_LEVEL
        return UserLevel(
            level = level,
            xp = xp,
            xpInLevel = xpInLevel,
            xpNeeded = XP_PER_LEVEL,
            progress = progress
        )
    }

    fun buildAchievements(
        allChallenges: List<Challenge>,
        allCheckIns: List<CheckIn>
    ): List<Achievement> {
        val completedCheckIns = allCheckIns.filter { it.completed }
        val totalDone = completedCheckIns.size
        val grouped = allCheckIns.groupBy { it.challengeId }

        var maxStreak = 0
        var finishedCount = 0
        allChallenges.forEach { ch ->
            val list = grouped[ch.id].orEmpty()
            val stats = buildStats(ch, list)
            if (stats.bestStreak > maxStreak) maxStreak = stats.bestStreak
            if (stats.isFinished) finishedCount++
        }

        val activeCount = allChallenges.count {
            it.isActive && !buildStats(it, grouped[it.id].orEmpty()).isFinished
        }
        val totalChallenges = allChallenges.size
        val usedFreeze = allCheckIns.any { it.skipped && !it.completed }
        val earlyBird = completedCheckIns.any { hourOfDay(it.timestamp) < 8 }
        val nightOwl = completedCheckIns.any { hourOfDay(it.timestamp) >= 22 }

        fun frac(current: Int, target: Int): Float =
            (current.toFloat() / target).coerceIn(0f, 1f)

        return listOf(
            Achievement("first_step", "Первый шаг", "Отметь первый выполненный день", "👣", totalDone >= 1, "${totalDone.coerceAtMost(1)}/1", frac(totalDone, 1)),
            Achievement("warmup", "Разогрев", "Сделай 3 отметки", "🔥", totalDone >= 3, "${totalDone.coerceAtMost(3)}/3", frac(totalDone, 3)),
            Achievement("week_streak", "Неделя силы", "Держи серию 7 дней подряд", "⚡", maxStreak >= 7, "${maxStreak.coerceAtMost(7)}/7", frac(maxStreak, 7)),
            Achievement("month_streak", "Месяц дисциплины", "Держи серию 30 дней подряд", "👑", maxStreak >= 30, "${maxStreak.coerceAtMost(30)}/30", frac(maxStreak, 30)),
            Achievement("multitask", "Многозадачность", "Веди 3 активных вызова одновременно", "🎯", activeCount >= 3, "${activeCount.coerceAtMost(3)}/3", frac(activeCount, 3)),
            Achievement("early_bird", "Ранняя пташка", "Отметь день до 08:00 утра", "🌅", earlyBird, if (earlyBird) "Готово" else "0/1", if (earlyBird) 1f else 0f),
            Achievement("night_owl", "Полуночник", "Отметь день после 22:00", "🌙", nightOwl, if (nightOwl) "Готово" else "0/1", if (nightOwl) 1f else 0f),
            Achievement("freeze_master", "Мастер паузы", "Используй заморозку дня, чтобы не сорвать серию", "❄️", usedFreeze, if (usedFreeze) "Готово" else "0/1", if (usedFreeze) 1f else 0f),
            Achievement("willpower_50", "Железная воля", "Сделай 50 отметок всего", "💪", totalDone >= 50, "${totalDone.coerceAtMost(50)}/50", frac(totalDone, 50)),
            Achievement("century", "Сотня", "Сделай 100 отметок всего", "💯", totalDone >= 100, "${totalDone.coerceAtMost(100)}/100", frac(totalDone, 100)),
            Achievement("finisher", "Финишёр", "Пройди хотя бы один вызов до конца", "🏆", finishedCount >= 1, "${finishedCount.coerceAtMost(1)}/1", frac(finishedCount, 1)),
            Achievement("collector", "Коллекционер", "Создай или начни 5 вызовов", "📦", totalChallenges >= 5, "${totalChallenges.coerceAtMost(5)}/5", frac(totalChallenges, 5))
        )
    }
}

object PresetCatalog {
    val categories = listOf("Здоровье", "Фокус", "Дисциплина", "Мышление")

    val list = listOf(
        PresetChallenge("Без сахара", "Никаких сладостей и сладких напитков. Почувствуй лёгкость.", 14, "Здоровье", "🍏"),
        PresetChallenge("Вода утром", "Стакан воды сразу после пробуждения каждый день.", 21, "Здоровье", "💧"),
        PresetChallenge("10 000 шагов", "Проходить не менее 10 000 шагов в день на свежем воздухе.", 30, "Здоровье", "👟"),
        PresetChallenge("Сон до полуночи", "Ложиться спать не позже 23:59 для полноценного отдыха.", 30, "Здоровье", "🌙"),
        PresetChallenge("Растяжка вечером", "10 минут спокойной растяжки перед сном.", 21, "Здоровье", "🤸"),
        PresetChallenge("Холодный душ", "Завершать каждый душ 30 секундами холодной воды.", 14, "Здоровье", "🚿"),
        PresetChallenge("Без фастфуда", "Готовим дома или выбираем здоровую альтернативу.", 21, "Здоровье", "🥗"),
        
        PresetChallenge("15 мин английского", "Duolingo, слова или подкаст. Каждый день без пропусков.", 30, "Фокус", "🇬🇧"),
        PresetChallenge("Глубокая работа", "25 минут сфокусированной работы без телефона и вкладок.", 21, "Фокус", "🧠"),
        PresetChallenge("Код 30 минут", "Решать задачки или изучать новый фреймворк ежедневно.", 30, "Фокус", "💻"),
        PresetChallenge("Без соцсетей утром", "Не открывать мессенджеры и ленты до 10:00.", 14, "Фокус", "📵"),
        
        PresetChallenge("Ранний подъём", "Вставать в одно и то же время без кнопки «ещё 5 минут».", 21, "Дисциплина", "🌅"),
        PresetChallenge("Уборка 15 минут", "Быстрый таймер на поддержание порядка в доме.", 14, "Дисциплина", "🧹"),
        PresetChallenge("Планирование дня", "Записывать 3 главные задачи с вечера на завтра.", 21, "Дисциплина", "📅"),
        PresetChallenge("Отказ от курения", "День за днём без сигарет. Ты сильнее привычки.", 30, "Дисциплина", "🚭"),
        
        PresetChallenge("Чтение 20 страниц", "Минимум 20 страниц книги в день — 600 страниц за месяц.", 30, "Мышление", "📚"),
        PresetChallenge("Дневник благодарности", "Записывать 3 вещи, за которые ты благодарен сегодня.", 21, "Мышление", "✍️"),
        PresetChallenge("Медитация 10 минут", "Тишина и наблюдение за дыханием для ясности ума.", 21, "Мышление", "🧘"),
        PresetChallenge("Новое слово", "Учить и использовать одно новое слово в день.", 30, "Мышление", "📖")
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

    @Query("SELECT * FROM challenges ORDER BY startDateMillis DESC")
    fun observeAll(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE id = :id")
    fun observeById(id: Int): Flow<Challenge?>

    @Query("SELECT * FROM challenges WHERE id = :id")
    suspend fun getByIdSync(id: Int): Challenge?

    @Insert
    suspend fun insert(challenge: Challenge): Long

    @Update
    suspend fun update(challenge: Challenge)

    @Query("SELECT * FROM checkins")
    fun observeAllCheckIns(): Flow<List<CheckIn>>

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

    @Query("DELETE FROM checkins WHERE challengeId = :id AND dayIndex >= :maxDay")
    suspend fun deleteCheckInsBeyond(id: Int, maxDay: Int)

    @Query("SELECT * FROM challenges ORDER BY id ASC")
    suspend fun getAllChallengesSync(): List<Challenge>

    @Query("SELECT * FROM checkins ORDER BY challengeId ASC, dayIndex ASC")
    suspend fun getAllCheckInsSync(): List<CheckIn>

    @Query("DELETE FROM checkins")
    suspend fun clearCheckIns()

    @Query("DELETE FROM challenges")
    suspend fun clearChallenges()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllChallenges(list: List<Challenge>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCheckIns(list: List<CheckIn>)
}

@Database(entities = [Challenge::class, CheckIn::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): ChallengeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE checkins ADD COLUMN skipped INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE challenges ADD COLUMN reminderEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE challenges ADD COLUMN reminderHour INTEGER NOT NULL DEFAULT 20")
                db.execSQL("ALTER TABLE challenges ADD COLUMN reminderMinute INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE challenges ADD COLUMN reminderFrequency TEXT NOT NULL DEFAULT 'DAILY'")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE challenges ADD COLUMN iconColorHex TEXT NOT NULL DEFAULT ''")
            }
        }

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "impulse.db"
                ).addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}
