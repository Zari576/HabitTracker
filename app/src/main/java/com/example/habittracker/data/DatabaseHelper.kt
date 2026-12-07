package com.example.habittracker.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Создаёт базу данных SQLite и обновляет её структуру.
 *
 * База состоит из трёх таблиц:
 * - users  — пользователи (логин, хеш пароля, соль);
 * - habits  — привычки пользователей;
 * - marks  — отметки о выполнении: пара «привычка + день».
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    /** Включаем внешние ключи: при удалении привычки её отметки удаляются автоматически */
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_LOGIN TEXT NOT NULL UNIQUE,
                $COL_PASSWORD_HASH TEXT NOT NULL,
                $COL_SALT TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_HABITS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER NOT NULL,
                $COL_NAME TEXT NOT NULL,
                $COL_ICON INTEGER NOT NULL DEFAULT 0,
                $COL_DAYS_PER_WEEK INTEGER NOT NULL DEFAULT 7,
                $COL_CREATED_DAY INTEGER NOT NULL,
                FOREIGN KEY ($COL_USER_ID) REFERENCES $TABLE_USERS ($COL_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_MARKS (
                $COL_HABIT_ID INTEGER NOT NULL,
                $COL_DAY INTEGER NOT NULL,
                PRIMARY KEY ($COL_HABIT_ID, $COL_DAY),
                FOREIGN KEY ($COL_HABIT_ID) REFERENCES $TABLE_HABITS ($COL_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MARKS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HABITS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    companion object {
        const val DATABASE_NAME = "habit_tracker.db"
        const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_HABITS = "habits"
        const val TABLE_MARKS = "marks"

        const val COL_ID = "_id"
        const val COL_LOGIN = "login"
        const val COL_PASSWORD_HASH = "password_hash"
        const val COL_SALT = "salt"
        const val COL_USER_ID = "user_id"
        const val COL_NAME = "name"
        const val COL_ICON = "icon"
        const val COL_DAYS_PER_WEEK = "days_per_week"
        const val COL_CREATED_DAY = "created_day"
        const val COL_HABIT_ID = "habit_id"
        const val COL_DAY = "day"
    }
}
