package com.example.habittracker.ui.about

import android.os.Bundle
import com.example.habittracker.databinding.ActivityAboutBinding
import com.example.habittracker.ui.BaseActivity

/** Экран «Об авторе»: открывается с главного экрана по кнопке «i» (явный Intent) */
class AboutActivity : BaseActivity() {

    // ViewBinding с backing-полем
    private var _binding: ActivityAboutBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Доступ к binding после onDestroy")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarsInsets(binding.root, topTarget = binding.header, bottomTarget = binding.footer)

        // Обе кнопки «Назад» закрывают экран и возвращают на главный
        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonClose.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }
}
