package com.example.habittracker.ui.stats

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import com.example.habittracker.R
import com.example.habittracker.data.Habit
import com.example.habittracker.data.HabitRepository
import com.example.habittracker.data.SessionManager
import com.example.habittracker.databinding.ActivityStatisticsBinding
import com.example.habittracker.databinding.ItemChartBarBinding
import com.example.habittracker.databinding.ItemChipBinding
import com.example.habittracker.databinding.ItemStatHabitBinding
import com.example.habittracker.logic.Dates
import com.example.habittracker.logic.StatsCalculator
import com.example.habittracker.ui.BaseActivity
import com.example.habittracker.ui.bindIcon
import com.example.habittracker.ui.dp
import com.example.habittracker.ui.plan.PlanActivity

/**
 * Рис. 4 «Статистика»: прогресс за неделю, лучшая серия и диаграмма «Выполнено за 7 дней».
 * Фильтры-«чипы» переключают статистику: по всем привычкам или по одной.
 */
class StatisticsActivity : BaseActivity() {

    // ViewBinding с backing-полем
    private var _binding: ActivityStatisticsBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Доступ к binding после onDestroy")

    private lateinit var repository: HabitRepository
    private lateinit var session: SessionManager

    /** Привычка, по которой показывается статистика; ALL_HABITS — по всем привычкам сразу */
    private var selectedHabitId = ALL_HABITS

    /** Привычки, для которых уже созданы фильтры-«чипы» */
    private var chipHabitIds: List<Long> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = HabitRepository(this)
        session = SessionManager(this)

        _binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarsInsets(binding.root, topTarget = binding.header, bottomTarget = binding.content)

        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonPlan.setOnClickListener {
            startActivity(Intent(this, PlanActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // План мог измениться на экране плана — пересчитываем показатели
        loadData()
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    /** Читает данные из базы, считает показатели и заполняет экран */
    private fun loadData() {
        val today = Dates.today()
        val weekDays = Dates.lastWeek(today)
        val habits = repository.getHabits(session.userId)
        val marks = repository.getMarks(habits.map { it.id })

        // Если выбранная привычка удалена, показываем статистику по всем
        if (selectedHabitId != ALL_HABITS && habits.none { it.id == selectedHabitId }) {
            selectedHabitId = ALL_HABITS
        }
        val shownHabits = if (selectedHabitId == ALL_HABITS) habits else habits.filter { it.id == selectedHabitId }
        buildChips(habits)

        // Неделя: сколько отметок сделано за последние 7 дней по сравнению с планом
        val doneCount = shownHabits.sumOf { StatsCalculator.doneInWeek(marks[it.id].orEmpty(), today) }
        val plannedCount = shownHabits.sumOf { it.daysPerWeek }
        val percent = StatsCalculator.weekPercent(doneCount, plannedCount)
        binding.textWeekValue.text = getString(R.string.stats_week_value, percent)
        binding.progressWeek.progress = percent
        binding.textWeekDetail.text =
            getString(R.string.stats_week_of, doneCount, plannedCount) + " " +
                resources.getQuantityString(R.plurals.marks_count, plannedCount, plannedCount)

        // Серия: лучшая среди показанных привычек
        val bestStreak = shownHabits.maxOfOrNull { StatsCalculator.streak(marks[it.id].orEmpty(), today) } ?: 0
        binding.textStreakValue.text = bestStreak.toString()
        binding.textStreakDetail.text = if (bestStreak > 0) {
            resources.getQuantityString(R.plurals.streak_days, bestStreak, bestStreak)
        } else {
            getString(R.string.streak_none)
        }

        buildChart(weekDays, shownHabits, marks, today)
        buildProgress(shownHabits, marks, today)

        val isEmpty = habits.isEmpty()
        binding.textEmpty.isVisible = isEmpty
        binding.buttonPlan.isVisible = !isEmpty
    }

    // ------------------------- Фильтры -------------------------

    private fun buildChips(habits: List<Habit>) {
        val ids = habits.map { it.id }
        // Список привычек не менялся — достаточно обновить выделение
        if (ids == chipHabitIds) {
            updateChipSelection()
            return
        }
        chipHabitIds = ids
        binding.layoutChips.removeAllViews()
        binding.layoutChips.addView(createChip(getString(R.string.stats_chip_all), ALL_HABITS))
        habits.forEach { binding.layoutChips.addView(createChip(it.name, it.id)) }
        updateChipSelection()
    }

    private fun createChip(text: String, habitId: Long) =
        ItemChipBinding.inflate(layoutInflater, binding.layoutChips, false).apply {
            chip.text = text
            chip.setTag(R.id.tag_habit_id, habitId)
            chip.setOnClickListener {
                selectedHabitId = habitId
                loadData()
            }
        }.root

    /** Выбранный фильтр выделяется цветом (состояние selected в селекторе) */
    private fun updateChipSelection() {
        for (index in 0 until binding.layoutChips.childCount) {
            val chip = binding.layoutChips.getChildAt(index)
            chip.isSelected = chip.getTag(R.id.tag_habit_id) == selectedHabitId
        }
    }

    // ------------------------ Диаграмма ------------------------

    /** Столбики «Выполнено за 7 дней»: высота столбика — число отметок за день */
    private fun buildChart(weekDays: List<Long>, habits: List<Habit>, marks: Map<Long, Set<Long>>, today: Long) {
        val chartHeight = resources.getDimensionPixelSize(R.dimen.chart_height)
        val letters = resources.getStringArray(R.array.weekdays_short)
        val counts = weekDays.map { day -> habits.count { day in marks[it.id].orEmpty() } }
        val maxCount = maxOf(1, counts.max())

        binding.textAxisMax.text = maxCount.toString()
        binding.layoutChart.removeAllViews()
        weekDays.forEachIndexed { index, day ->
            val isToday = day == today
            val bar = ItemChartBarBinding.inflate(layoutInflater, binding.layoutChart, false)

            // Высота столбика пропорциональна значению; у самого низкого — минимум 6 dp
            var barHeight = chartHeight * counts[index] / maxCount
            if (counts[index] > 0) barHeight = maxOf(barHeight, dp(MIN_BAR_HEIGHT_DP))

            bar.viewBar.layoutParams = bar.viewBar.layoutParams.apply { height = barHeight }
            bar.viewBar.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, if (isToday) R.color.accent else R.color.primary)
            )
            // Число отметок над столбиком
            bar.textValue.text = counts[index].toString()
            bar.textValue.isVisible = counts[index] > 0
            bar.textValue.updateLayoutParams<FrameLayout.LayoutParams> { bottomMargin = barHeight + dp(4) }
            // Буква дня недели; сегодняшний день выделен
            bar.textDay.text = letters[Dates.dayOfWeek(day) - 1]
            bar.textDay.setTextColor(ContextCompat.getColor(this, if (isToday) R.color.primary else R.color.text_secondary))
            bar.textDay.setTypeface(bar.textDay.typeface, if (isToday) Typeface.BOLD else Typeface.NORMAL)

            binding.layoutChart.addView(bar.root)
        }
    }

    // --------------------- Прогресс за неделю ---------------------

    /** Список привычек с индикатором прогресса: выполнено за 7 дней из запланированного */
    private fun buildProgress(habits: List<Habit>, marks: Map<Long, Set<Long>>, today: Long) {
        binding.layoutProgress.removeAllViews()
        habits.forEach { habit ->
            val done = StatsCalculator.doneInWeek(marks[habit.id].orEmpty(), today)
            val percent = StatsCalculator.weekPercent(done, habit.daysPerWeek)

            val row = ItemStatHabitBinding.inflate(layoutInflater, binding.layoutProgress, false)
            habit.bindIcon(row.imageIcon, row.iconContainer)
            row.textName.text = habit.name
            row.progressWeek.progress = percent
            row.textDetail.text = getString(R.string.stats_progress_detail, done, habit.daysPerWeek, percent)
            binding.layoutProgress.addView(row.root)
        }
    }

    companion object {
        /** Значение фильтра «Все привычки» */
        private const val ALL_HABITS = -1L
        private const val MIN_BAR_HEIGHT_DP = 6
    }
}
