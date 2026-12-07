package com.example.habittracker.ui.main

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.R
import com.example.habittracker.data.Habit
import com.example.habittracker.databinding.ItemHabitBinding
import com.example.habittracker.databinding.ItemWeekDayBinding
import com.example.habittracker.ui.bindIcon
import com.example.habittracker.ui.setTint

/** Данные карточки привычки: сама привычка и рассчитанные для неё показатели */
data class HabitItem(
    val habit: Habit,
    /** Серия: дней подряд */
    val streak: Int,
    /** Отмечена ли привычка сегодня */
    val isDoneToday: Boolean,
    /** Последние 7 дней (включая сегодня): отмечен ли день; первый элемент — самый старый */
    val weekFlags: List<Boolean>,
    /** Буквы этих семи дней недели (Пн, Вт, …) в том же порядке */
    val weekLetters: List<String>,
)

/**
 * Адаптер списка привычек.
 * Нажатие на карточку отмечает привычку, долгое нажатие — удаляет её.
 */
class HabitAdapter(
    private val onToggle: (Habit) -> Unit,
    private val onLongClick: (Habit) -> Unit,
) : ListAdapter<HabitItem, HabitAdapter.HabitViewHolder>(DIFF_CALLBACK) {

    class HabitViewHolder(val binding: ItemHabitBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        val resources = context.resources

        with(holder.binding) {
            // Иконка привычки и её цвет
            item.habit.bindIcon(imageIcon, iconContainer)
            textName.text = item.habit.name

            // Серия: сколько дней подряд привычка выполняется
            val hasStreak = item.streak > 0
            textStreak.text = if (hasStreak) {
                resources.getQuantityString(R.plurals.streak_days, item.streak, item.streak)
            } else {
                resources.getString(R.string.streak_none)
            }
            imageStreak.setTint(if (hasStreak) R.color.fire else R.color.dot_empty)

            // Отметка за сегодня: крестик меняется на галочку.
            // Фон карточки и кружка выбирается селектором по состоянию activated.
            root.isActivated = item.isDoneToday
            imageCheck.setImageResource(if (item.isDoneToday) R.drawable.ic_check else R.drawable.ic_close)
            imageCheck.setTint(if (item.isDoneToday) R.color.white else R.color.check_empty)
            root.contentDescription = context.getString(
                if (item.isDoneToday) R.string.habit_done_description else R.string.habit_not_done_description
            )

            // Последние 7 дней: буква дня и точка (зелёная, если день отмечен)
            layoutDays.removeAllViews()
            val inflater = LayoutInflater.from(context)
            item.weekFlags.forEachIndexed { index, isMarked ->
                val isToday = index == item.weekFlags.lastIndex
                val day = ItemWeekDayBinding.inflate(inflater, layoutDays, false)
                day.textDay.text = item.weekLetters[index]
                day.textDay.setTextColor(
                    ContextCompat.getColor(context, if (isToday) R.color.primary else R.color.text_secondary)
                )
                day.textDay.setTypeface(day.textDay.typeface, if (isToday) Typeface.BOLD else Typeface.NORMAL)
                day.dot.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, if (isMarked) R.color.accent else R.color.dot_empty)
                )
                layoutDays.addView(day.root)
            }

            root.setOnClickListener { onToggle(item.habit) }
            root.setOnLongClickListener {
                onLongClick(item.habit)
                true
            }
        }
    }

    companion object {
        /** Сравнивает старый и новый списки, чтобы обновлялись только изменившиеся карточки */
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<HabitItem>() {
            override fun areItemsTheSame(oldItem: HabitItem, newItem: HabitItem): Boolean =
                oldItem.habit.id == newItem.habit.id

            override fun areContentsTheSame(oldItem: HabitItem, newItem: HabitItem): Boolean =
                oldItem == newItem
        }
    }
}
