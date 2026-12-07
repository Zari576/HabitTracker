package com.example.habittracker.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import com.example.habittracker.data.DatabaseHelper.Companion.COL_CREATED_DAY
import com.example.habittracker.data.DatabaseHelper.Companion.COL_DAYS_PER_WEEK
import com.example.habittracker.data.DatabaseHelper.Companion.COL_DAY
import com.example.habittracker.data.DatabaseHelper.Companion.COL_HABIT_ID
import com.example.habittracker.data.DatabaseHelper.Companion.COL_ICON
import com.example.habittracker.data.DatabaseHelper.Companion.COL_ID
import com.example.habittracker.data.DatabaseHelper.Companion.COL_LOGIN
import com.example.habittracker.data.DatabaseHelper.Companion.COL_NAME
import com.example.habittracker.data.DatabaseHelper.Companion.COL_PASSWORD_HASH
import com.example.habittracker.data.DatabaseHelper.Companion.COL_SALT
import com.example.habittracker.data.DatabaseHelper.Companion.COL_USER_ID
import com.example.habittracker.data.DatabaseHelper.Companion.TABLE_HABITS
import com.example.habittracker.data.DatabaseHelper.Companion.TABLE_MARKS
import com.example.habittracker.data.DatabaseHelper.Companion.TABLE_USERS
import com.example.habittracker.logic.Dates

/**
 * Доступ к данным приложения: пользователям, привычкам и отметкам.
 * Все методы работают с базой данных SQLite.
 */
class HabitRepository(context: Context) {

    private val databaseHelper = DatabaseHelper(context)

    // ------------------------- Пользователи -------------------------

    /** Регистрирует пользователя. Возвращает его id или -1, если логин уже занят */
    fun register(login: String, password: String): Long {
        val salt = PasswordHash.newSalt()
        val values = ContentValues().apply {
            put(COL_LOGIN, login)
            put(COL_PASSWORD_HASH, PasswordHash.hash(password, salt))
            put(COL_SALT, salt)
        }
        return try {
            databaseHelper.writableDatabase.insertOrThrow(TABLE_USERS, null, values)
        } catch (e: SQLiteConstraintException) {
            -1L
        }
    }

    /** Проверяет логин и пароль. Возвращает id пользователя или -1, если данные неверные */
    fun login(login: String, password: String): Long {
        val cursor = databaseHelper.readableDatabase.query(
            TABLE_USERS,
            arrayOf(COL_ID, COL_SALT, COL_PASSWORD_HASH),
            "$COL_LOGIN = ?",
            arrayOf(login),
            null,
            null,
            null,
        )
        cursor.use {
            if (!it.moveToFirst()) return -1L
            val id = it.getLong(0)
            val salt = it.getString(1)
            val storedHash = it.getString(2)
            return if (PasswordHash.verify(password, salt, storedHash)) id else -1L
        }
    }

    // --------------------------- Привычки ---------------------------

    /** Все привычки пользователя в порядке добавления */
    fun getHabits(userId: Long): List<Habit> {
        val cursor = databaseHelper.readableDatabase.query(
            TABLE_HABITS,
            null,
            "$COL_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COL_CREATED_DAY ASC, $COL_ID ASC",
        )
        val habits = mutableListOf<Habit>()
        cursor.use {
            while (it.moveToNext()) {
                habits.add(
                    Habit(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COL_NAME)),
                        icon = it.getInt(it.getColumnIndexOrThrow(COL_ICON)),
                        daysPerWeek = it.getInt(it.getColumnIndexOrThrow(COL_DAYS_PER_WEEK)),
                        createdDay = it.getLong(it.getColumnIndexOrThrow(COL_CREATED_DAY)),
                    )
                )
            }
        }
        return habits
    }

    /** Добавляет привычку с планом «каждый день». Возвращает id новой привычки */
    fun addHabit(userId: Long, name: String, icon: Int): Long {
        val values = ContentValues().apply {
            put(COL_USER_ID, userId)
            put(COL_NAME, name)
            put(COL_ICON, icon)
            put(COL_DAYS_PER_WEEK, DAYS_PER_WEEK_DEFAULT)
            put(COL_CREATED_DAY, Dates.today())
        }
        return databaseHelper.writableDatabase.insert(TABLE_HABITS, null, values)
    }

    /** Сохраняет план: сколько дней в неделю заниматься привычкой */
    fun updateDaysPerWeek(habitId: Long, daysPerWeek: Int) {
        val values = ContentValues().apply { put(COL_DAYS_PER_WEEK, daysPerWeek.coerceIn(1, 7)) }
        databaseHelper.writableDatabase.update(TABLE_HABITS, values, "$COL_ID = ?", arrayOf(habitId.toString()))
    }

    /** Удаляет привычку вместе с её отметками (внешний ключ с каскадным удалением) */
    fun deleteHabit(habitId: Long) {
        databaseHelper.writableDatabase.delete(TABLE_HABITS, "$COL_ID = ?", arrayOf(habitId.toString()))
    }

    // --------------------------- Отметки ---------------------------

    /** Отмечает или снимает отметку за день. Возвращает true, если после этого день отмечен */
    fun toggleMark(habitId: Long, day: Long): Boolean {
        val db = databaseHelper.writableDatabase
        val removed = db.delete(
            TABLE_MARKS,
            "$COL_HABIT_ID = ? AND $COL_DAY = ?",
            arrayOf(habitId.toString(), day.toString()),
        )
        if (removed > 0) return false

        val values = ContentValues().apply {
            put(COL_HABIT_ID, habitId)
            put(COL_DAY, day)
        }
        db.insert(TABLE_MARKS, null, values)
        return true
    }

    /** Отметки для списка привычек: id привычки → множество отмеченных дней */
    fun getMarks(habitIds: List<Long>): Map<Long, Set<Long>> {
        if (habitIds.isEmpty()) return emptyMap()

        val placeholders = habitIds.joinToString(",") { "?" }
        val cursor = databaseHelper.readableDatabase.query(
            TABLE_MARKS,
            arrayOf(COL_HABIT_ID, COL_DAY),
            "$COL_HABIT_ID IN ($placeholders)",
            habitIds.map(Long::toString).toTypedArray(),
            null,
            null,
            null,
        )
        val marks = mutableMapOf<Long, MutableSet<Long>>()
        cursor.use {
            while (it.moveToNext()) {
                marks.getOrPut(it.getLong(0)) { mutableSetOf() }.add(it.getLong(1))
            }
        }
        return marks
    }

    companion object {
        const val DAYS_PER_WEEK_DEFAULT = 7
    }
}
