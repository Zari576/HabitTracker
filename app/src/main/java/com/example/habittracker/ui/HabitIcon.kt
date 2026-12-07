package com.example.habittracker.ui

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.habittracker.R

/**
 * Иконки привычек: у каждой своя векторная картинка, цвет, название
 * и ключевые слова, по которым иконка подбирается по названию привычки.
 *
 * Порядок значений не менять: номер значения (ordinal) сохраняется в базе данных.
 */
enum class HabitIcon(
    @param:DrawableRes val drawableRes: Int,
    @param:ColorRes val colorRes: Int,
    @param:StringRes val titleRes: Int,
    val keywords: List<String>,
) {
    WATER(R.drawable.ic_habit_water, R.color.icon_water, R.string.icon_water, listOf("вод", "пить")),
    BOOK(R.drawable.ic_habit_book, R.color.icon_book, R.string.icon_book, listOf("чит", "книг")),
    LANGUAGE(R.drawable.ic_habit_language, R.color.icon_language, R.string.icon_language, listOf("язык", "английск", "немецк", "слов")),
    RUN(R.drawable.ic_habit_run, R.color.icon_run, R.string.icon_run, listOf("бег", "пробеж")),
    SPORT(R.drawable.ic_habit_sport, R.color.icon_sport, R.string.icon_sport, listOf("спорт", "зал", "тренаж", "фитнес", "заряд", "отжиман", "пресс", "гантел")),
    STUDY(R.drawable.ic_habit_study, R.color.icon_study, R.string.icon_study, listOf("учёб", "учеб", "экзамен", "лекц", "задани", "домашк", "урок", "колледж", "диплом")),
    SLEEP(R.drawable.ic_habit_sleep, R.color.icon_sleep, R.string.icon_sleep, listOf("сон", "спать", "встав")),
    MEDITATION(R.drawable.ic_habit_meditation, R.color.icon_meditation, R.string.icon_meditation, listOf("медитац", "дыхан", "йог", "спокойств")),
    MONEY(R.drawable.ic_habit_money, R.color.icon_money, R.string.icon_money, listOf("деньг", "сберег", "копить", "бюджет", "трат")),
    FOOD(R.drawable.ic_habit_food, R.color.icon_food, R.string.icon_food, listOf("еда", "питан", "завтрак", "обед", "ужин", "овощ", "фрукт")),
    MUSIC(R.drawable.ic_habit_music, R.color.icon_music, R.string.icon_music, listOf("музык", "гитар", "песн", "инструмент")),
    CREATIVITY(R.drawable.ic_habit_creativity, R.color.icon_creativity, R.string.icon_creativity, listOf("рис", "творч", "дизайн", "черчен", "вышива")),
    CLEAN(R.drawable.ic_habit_clean, R.color.icon_clean, R.string.icon_clean, listOf("убор", "порядок", "чист", "мыть")),
    WALK(R.drawable.ic_habit_walk, R.color.icon_walk, R.string.icon_walk, listOf("прогул", "гулять", "ходьб", "шаг", "велосипед")),
    PET(R.drawable.ic_habit_pet, R.color.icon_pet, R.string.icon_pet, listOf("питом", "собак", "кошк", "кот ")),
    PHONE(R.drawable.ic_habit_phone, R.color.icon_phone, R.string.icon_phone, listOf("телефон", "соцсет", "социальн", "телеграм", "outube")),
    TIME(R.drawable.ic_habit_time, R.color.icon_time, R.string.icon_time, listOf("режим", "врем", "план", "пунктуальн", "расписание")),
    STAR(R.drawable.ic_habit_star, R.color.icon_star, R.string.icon_star, emptyList());

    companion object {
        /** Возвращает иконку по номеру; если номер неизвестен — «Другое» */
        fun fromIndex(index: Int): HabitIcon = entries.getOrElse(index) { STAR }

        /** Подбирает иконку по названию привычки */
        fun guessByName(name: String): HabitIcon {
            val lowerName = name.lowercase()
            return entries.firstOrNull { icon -> icon.keywords.any { lowerName.contains(it) } } ?: STAR
        }
    }
}
