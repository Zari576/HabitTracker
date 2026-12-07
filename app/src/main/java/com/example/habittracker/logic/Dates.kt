package com.example.habittracker.logic

import java.time.LocalDate

/**
 * Работа с датами.
 * Каждый день обозначается числом — количеством дней от 01.01.1970 (как LocalDate.toEpochDay()).
 * Благодаря этому «вчера» — это «сегодня минус 1», а дни хранятся в базе как обычные числа.
 */
object Dates {

    /** Номер сегодняшнего дня */
    fun today(): Long = LocalDate.now().toEpochDay()

    /** Последние 7 дней (включая сегодня) — от самого старого к сегодняшнему */
    fun lastWeek(today: Long): List<Long> = (6 downTo 0).map { today - it }

    /** День недели: 1 — понедельник, …, 7 — воскресенье */
    fun dayOfWeek(day: Long): Int = LocalDate.ofEpochDay(day).dayOfWeek.value
}
