package ru.challengeup.android

import org.json.JSONArray
import org.json.JSONObject

object BackupHelper {
    fun toJson(challenges: List<Challenge>, checkIns: List<CheckIn>): String {
        val root = JSONObject()
        root.put("app", "Againly")
        root.put("version", 3)
        root.put("exportedAt", System.currentTimeMillis())

        val chArr = JSONArray()
        challenges.forEach { c ->
            val o = JSONObject()
            o.put("id", c.id)
            o.put("title", c.title)
            o.put("description", c.description)
            o.put("durationDays", c.durationDays)
            o.put("category", c.category)
            o.put("emoji", c.emoji)
            o.put("startDateMillis", c.startDateMillis)
            o.put("isActive", c.isActive)
            o.put("reminderEnabled", c.reminderEnabled)
            o.put("reminderHour", c.reminderHour)
            o.put("reminderMinute", c.reminderMinute)
            o.put("reminderFrequency", c.reminderFrequency)
            o.put("iconColorHex", c.iconColorHex)
            chArr.put(o)
        }
        root.put("challenges", chArr)

        val ciArr = JSONArray()
        checkIns.forEach { ci ->
            val o = JSONObject()
            o.put("challengeId", ci.challengeId)
            o.put("dayIndex", ci.dayIndex)
            o.put("completed", ci.completed)
            o.put("skipped", ci.skipped)
            o.put("timestamp", ci.timestamp)
            ciArr.put(o)
        }
        root.put("checkins", ciArr)

        return root.toString(2)
    }

    fun parse(json: String): Pair<List<Challenge>, List<CheckIn>> {
        val root = JSONObject(json)
        val chArr = root.optJSONArray("challenges") ?: JSONArray()
        val ciArr = root.optJSONArray("checkins") ?: JSONArray()

        val challenges = mutableListOf<Challenge>()
        for (i in 0 until chArr.length()) {
            val o = chArr.getJSONObject(i)
            challenges.add(
                Challenge(
                    id = o.optInt("id", 0),
                    title = o.optString("title", "Без названия"),
                    description = o.optString("description", ""),
                    durationDays = o.optInt("durationDays", 21).coerceIn(1, 365),
                    category = o.optString("category", "Привычка"),
                    emoji = o.optString("emoji", "🎯"),
                    startDateMillis = o.optLong("startDateMillis", System.currentTimeMillis()),
                    isActive = o.optBoolean("isActive", true),
                    reminderEnabled = o.optBoolean("reminderEnabled", false),
                    reminderHour = o.optInt("reminderHour", 20).coerceIn(0, 23),
                    reminderMinute = o.optInt("reminderMinute", 0).coerceIn(0, 59),
                    reminderFrequency = o.optString("reminderFrequency", ReminderFrequency.DAILY),
                    iconColorHex = o.optString("iconColorHex", "")
                )
            )
        }

        val checkIns = mutableListOf<CheckIn>()
        for (i in 0 until ciArr.length()) {
            val o = ciArr.getJSONObject(i)
            checkIns.add(
                CheckIn(
                    challengeId = o.optInt("challengeId", 0),
                    dayIndex = o.optInt("dayIndex", 0),
                    completed = o.optBoolean("completed", false),
                    skipped = o.optBoolean("skipped", false),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis())
                )
            )
        }
        return challenges to checkIns
    }
}
