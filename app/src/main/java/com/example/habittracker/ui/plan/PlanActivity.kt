package com.example.habittracker.ui.plan

import android.os.Bundle
import androidx.core.view.isVisible
import com.example.habittracker.R
import com.example.habittracker.data.Habit
import com.example.habittracker.data.HabitRepository
import com.example.habittracker.data.SessionManager
import com.example.habittracker.databinding.ActivityPlanBinding
import com.example.habittracker.databinding.ItemPlanBinding
import com.example.habittracker.logic.Dates
import com.example.habittracker.logic.StatsCalculator
import com.example.habittracker.ui.BaseActivity
import com.example.habittracker.ui.bindIcon

/** Рис. 5 «План»: для каждой привычки задаётся число дней в неделю (от 1 до 7) */
class PlanActivity : BaseActivity() {

    // ViewBinding с backing-полем
    private var _binding: ActivityPlanBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Доступ к binding после onDestroy")

    private lateinit var repository: HabitRepository
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = HabitRepository(this)
        session = SessionManager(this)

        _binding = ActivityPlanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarsInsets(binding.root, topTarget = binding.header, bottomTarget = binding.footer)

        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonClose.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadPlan()
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    /** Строит список привычек с кнопками «−» и «+» и считает итоги плана */
    private fun loadPlan() {
        val today = Dates.today()
        val habits = repository.getHabits(session.userId)
        val marks = repository.getMarks(habits.map { it.id })
        val doneCounts = habits.map { StatsCalculator.doneInWeek(marks[it.id].orEmpty(), today) }

        binding.layoutPlanRows.removeAllViews()
        habits.forEachIndexed { index, habit ->
            val row = ItemPlanBinding.inflate(layoutInflater, binding.layoutPlanRows, false)
            habit.bindIcon(row.imageIcon, row.iconContainer)
            row.textName.text = habit.name
            showDays(row, habit.daysPerWeek, doneCounts[index])
            row.buttonMinus.setOnClickListener { changePlan(habit, -1) }
            row.buttonPlus.setOnClickListener { changePlan(habit, +1) }
            binding.layoutPlanRows.addView(row.root)
        }

        binding.textPlanSummary.text = getString(R.string.plan_summary, habits.sumOf { it.daysPerWeek })
        binding.textPlanDone.text = getString(R.string.plan_done, doneCounts.sum())
        binding.textEmpty.isVisible = habits.isEmpty()
    }

    /** Показывает число дней в неделе; на границах диапазона кнопки становятся неактивными */
    private fun showDays(row: ItemPlanBinding, days: Int, done: Int) {
        val canDecrease = days > MIN_DAYS
        val canIncrease = days < MAX_DAYS

        row.textDays.text = resources.getQuantityString(R.plurals.days_count, days, days)
        row.textStatus.text = getString(R.string.plan_status_done, done, days)
        row.buttonMinus.isEnabled = canDecrease
        row.buttonPlus.isEnabled = canIncrease
        row.buttonMinus.alpha = if (canDecrease) 1f else DISABLED_ALPHA
        row.buttonPlus.alpha = if (canIncrease) 1f else DISABLED_ALPHA
    }

    /** Меняет план на один день и сразу сохраняет его в базе */
    private fun changePlan(habit: Habit, change: Int) {
        repository.updateDaysPerWeek(habit.id, habit.daysPerWeek + change)
        loadPlan()
    }

    companion object {
        private const val MIN_DAYS = 1
        private const val MAX_DAYS = 7
        private const val DISABLED_ALPHA = 0.35f
    }
}
