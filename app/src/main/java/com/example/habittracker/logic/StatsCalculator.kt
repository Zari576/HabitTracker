package com.example.habittracker.logic

import kotlin.math.roundToInt

/**
 * Расчёт показателей: серии дней подряд и прогресса за неделю.
 * Класс не зависит от Android, поэтому его можно проверять unit-тестами.
 */
object StatsCalculator {

    /**
     * Серия: сколько дней подряд привычка отмечена.
     * Если сегодня ещё не отмечено, серия не считается потерянной до конца дня — отсчёт идёт со вчерашнего дня.
     */
    fun streak(marks: Set<Long>, today: Long): Int {
        var day = if (today in marks) today else today - 1
        var length = 0
        while (day in marks) {
            length++
            day--
        }
        return length
    }

    /** Последние 7 дней (включая сегодня): true — день отмечен. Первый элемент — самый старый день */
    fun weekFlags(marks: Set<Long>, today: Long): List<Boolean> =
        (6 downTo 0).map { offset -> today - offset in marks }

    /** Сколько раз привычка отмечена за последние 7 дней */
    fun doneInWeek(marks: Set<Long>, today: Long): Int = weekFlags(marks, today).count { it }

    /** Прогресс за неделю в процентах: выполнено / план, но не больше 100 */
    fun weekPercent(done: Int, planned: Int): Int =
        if (planned <= 0) 0 else minOf(100, (done * 100.0 / planned).roundToInt())
}
