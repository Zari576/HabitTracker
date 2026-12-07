package com.example.habittracker.data

/** Привычка пользователя. */
data class Habit(
    val id: Long,
    val name: String,
    /** Номер иконки — индекс в перечислении HabitIcon */
    val icon: Int,
    /** План: сколько дней в неделю нужно выполнять привычку (от 1 до 7) */
    val daysPerWeek: Int,
    /** День создания привычки — номер дня от 01.01.1970 */
    val createdDay: Long,
)
