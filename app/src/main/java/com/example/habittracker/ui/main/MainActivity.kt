package com.example.habittracker.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.habittracker.R
import com.example.habittracker.data.Habit
import com.example.habittracker.data.HabitRepository
import com.example.habittracker.data.SessionManager
import com.example.habittracker.databinding.ActivityMainBinding
import com.example.habittracker.logic.Dates
import com.example.habittracker.logic.StatsCalculator
import com.example.habittracker.ui.BaseActivity
import com.example.habittracker.ui.about.AboutActivity
import com.example.habittracker.ui.addhabit.AddHabitActivity
import com.example.habittracker.ui.auth.AuthActivity
import com.example.habittracker.ui.stats.StatisticsActivity

/** Рис. 1 «Главный экран»: список привычек с ежедневными отметками */
class MainActivity : BaseActivity() {

    // ViewBinding с backing-полем: binding создаётся в onCreate и обнуляется в onDestroy
    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Доступ к binding после onDestroy")

    private lateinit var repository: HabitRepository
    private lateinit var session: SessionManager

    private val adapter = HabitAdapter(onToggle = ::toggleMark, onLongClick = ::confirmDelete)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = HabitRepository(this)
        session = SessionManager(this)

        // При первом запуске пользователь ещё не вошёл — открываем экран входа
        if (!session.isLoggedIn()) {
            openAuth()
            return
        }

        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarsInsets(binding.root, topTarget = binding.header, bottomTarget = binding.footer)

        binding.listHabits.layoutManager = LinearLayoutManager(this)
        binding.listHabits.adapter = adapter

        binding.buttonAdd.setOnClickListener {
            startActivity(Intent(this, AddHabitActivity::class.java))
        }
        binding.buttonStats.setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }
        // Кнопка «i» в углу экрана: явный Intent открывает экран с информацией об авторе
        binding.buttonInfo.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
        binding.buttonLogout.setOnClickListener { confirmLogout() }
    }

    override fun onResume() {
        super.onResume()
        // Возвращаемся с экрана добавления или входа — читаем данные заново
        if (_binding != null && session.isLoggedIn()) {
            loadData()
        }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    /** Читает привычки и отметки из базы, считает показатели и обновляет список */
    private fun loadData() {
        val today = Dates.today()
        val weekDates = Dates.lastWeek(today)
        val letters = resources.getStringArray(R.array.weekdays_short)
        val weekLetters = weekDates.map { letters[Dates.dayOfWeek(it) - 1] }

        val habits = repository.getHabits(session.userId)
        val marks = repository.getMarks(habits.map { it.id })

        val items = habits.map { habit ->
            val habitMarks = marks[habit.id].orEmpty()
            HabitItem(
                habit = habit,
                streak = StatsCalculator.streak(habitMarks, today),
                isDoneToday = today in habitMarks,
                weekFlags = StatsCalculator.weekFlags(habitMarks, today),
                weekLetters = weekLetters,
            )
        }
        adapter.submitList(items)

        // Заглушка показывается, только когда привычек нет
        binding.layoutEmpty.isVisible = items.isEmpty()
        val doneToday = items.count { it.isDoneToday }
        binding.textSummary.text = getString(R.string.main_today_summary, doneToday, items.size)
    }

    /** Отмечает или снимает отметку за сегодня и обновляет список */
    private fun toggleMark(habit: Habit) {
        repository.toggleMark(habit.id, Dates.today())
        loadData()
    }

    /** Спрашивает подтверждение и удаляет привычку */
    private fun confirmDelete(habit: Habit) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_habit_title)
            .setMessage(getString(R.string.delete_habit_message, habit.name))
            .setPositiveButton(R.string.action_delete) { _, _ ->
                repository.deleteHabit(habit.id)
                loadData()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    /** Спрашивает подтверждение и завершает сеанс пользователя */
    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle(R.string.main_logout_title)
            .setMessage(getString(R.string.main_logout_message, session.login))
            .setPositiveButton(R.string.action_logout) { _, _ ->
                session.clear()
                openAuth()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    /** Открывает экран входа и убирает главный экран из стека */
    private fun openAuth() {
        val intent = Intent(this, AuthActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finish()
    }
}
