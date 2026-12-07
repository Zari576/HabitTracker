package com.example.habittracker.ui.addhabit

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import com.example.habittracker.R
import com.example.habittracker.data.HabitRepository
import com.example.habittracker.data.SessionManager
import com.example.habittracker.databinding.ActivityAddHabitBinding
import com.example.habittracker.databinding.ItemIconOptionBinding
import com.example.habittracker.ui.BaseActivity
import com.example.habittracker.ui.HabitIcon
import com.example.habittracker.ui.setTint

/** Рис. 3 «Добавление привычки»: название, выбор иконки и сохранение в базе */
class AddHabitActivity : BaseActivity() {

    // ViewBinding с backing-полем
    private var _binding: ActivityAddHabitBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Доступ к binding после onDestroy")

    private lateinit var repository: HabitRepository
    private lateinit var session: SessionManager

    /** Выбранная иконка и кнопки всех иконок на экране */
    private var selectedIcon = HabitIcon.STAR
    private var isIconChosenManually = false
    private val optionBindings = mutableMapOf<HabitIcon, ItemIconOptionBinding>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = HabitRepository(this)
        session = SessionManager(this)

        _binding = ActivityAddHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarsInsets(binding.root, topTarget = binding.header, bottomTarget = binding.content)

        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonSave.setOnClickListener { saveHabit() }

        // Пока пользователь не выбрал иконку сам, она подбирается автоматически по названию
        binding.editName.doAfterTextChanged { text ->
            if (!isIconChosenManually) {
                selectIcon(HabitIcon.guessByName(text?.toString().orEmpty()))
            }
        }

        HabitIcon.entries.forEach(::addIconOption)
        selectIcon(HabitIcon.STAR)
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    /** Добавляет на экран одну кнопку-иконку */
    private fun addIconOption(icon: HabitIcon) {
        val option = ItemIconOptionBinding.inflate(layoutInflater, binding.layoutIcons, false)
        option.imageIcon.setImageResource(icon.drawableRes)
        option.imageIcon.setTint(icon.colorRes)
        option.iconOption.contentDescription = getString(icon.titleRes)
        option.iconOption.setOnClickListener {
            isIconChosenManually = true
            selectIcon(icon)
        }
        optionBindings[icon] = option
        binding.layoutIcons.addView(option.root)
    }

    /** Выделяет выбранную иконку: у неё появляется обводка (состояние selected в селекторе) */
    private fun selectIcon(icon: HabitIcon) {
        selectedIcon = icon
        optionBindings.forEach { (habitIcon, option) ->
            option.iconOption.isSelected = habitIcon == icon
        }
    }

    private fun saveHabit() {
        val name = binding.editName.text.toString().trim()
        if (name.isEmpty()) {
            binding.editName.error = getString(R.string.add_error_name)
            return
        }
        repository.addHabit(session.userId, name, selectedIcon.ordinal)
        Toast.makeText(this, R.string.add_saved, Toast.LENGTH_SHORT).show()
        finish()
    }
}
