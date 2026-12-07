package com.example.habittracker

import com.example.habittracker.logic.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

/** Проверка расчёта серии дней подряд и прогресса за неделю */
class StatsCalculatorTest {

    // Дни заданы числами: сегодня = 100, вчера = 99 и т. д.

    @Test
    fun `серия равна нулю, если отметок нет`() {
        assertEquals(0, StatsCalculator.streak(emptySet(), today = 100))
    }

    @Test
    fun `серия считается от сегодняшнего дня назад`() {
        val marks = setOf(98L, 99L, 100L)
        assertEquals(3, StatsCalculator.streak(marks, today = 100))
    }

    @Test
    fun `серия не сбрасывается, если сегодня ещё не отмечено`() {
        val marks = setOf(97L, 98L, 99L)
        assertEquals(3, StatsCalculator.streak(marks, today = 100))
    }

    @Test
    fun `пропущенный день обрывает серию`() {
        val marks = setOf(96L, 97L, 99L, 100L)
        assertEquals(2, StatsCalculator.streak(marks, today = 100))
    }

    @Test
    fun `серия равна нулю, если последний раз привычка отмечалась позавчера`() {
        val marks = setOf(98L)
        assertEquals(0, StatsCalculator.streak(marks, today = 100))
    }

    @Test
    fun `отметки за будущие дни не влияют на серию`() {
        val marks = setOf(99L, 101L)
        assertEquals(1, StatsCalculator.streak(marks, today = 100))
    }

    @Test
    fun `последние семь дней — от самого старого к сегодняшнему`() {
        val marks = setOf(94L, 100L)
        assertEquals(
            listOf(true, false, false, false, false, false, true),
            StatsCalculator.weekFlags(marks, today = 100),
        )
    }

    @Test
    fun `за неделю считается число отмеченных дней из последних семи`() {
        val marks = setOf(93L, 94L, 96L, 99L, 100L)
        assertEquals(4, StatsCalculator.doneInWeek(marks, today = 100))
    }

    @Test
    fun `прогресс за неделю — выполнено от плана в процентах`() {
        assertEquals(0, StatsCalculator.weekPercent(done = 0, planned = 7))
        assertEquals(43, StatsCalculator.weekPercent(done = 3, planned = 7))
        assertEquals(67, StatsCalculator.weekPercent(done = 2, planned = 3))
    }

    @Test
    fun `прогресс не бывает больше 100 процентов`() {
        assertEquals(100, StatsCalculator.weekPercent(done = 9, planned = 7))
    }

    @Test
    fun `если план не задан, прогресс равен нулю`() {
        assertEquals(0, StatsCalculator.weekPercent(done = 3, planned = 0))
    }
}
