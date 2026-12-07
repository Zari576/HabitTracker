package com.example.habittracker.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.core.view.isVisible
import com.example.habittracker.R
import com.example.habittracker.data.HabitRepository
import com.example.habittracker.data.SessionManager
import com.example.habittracker.databinding.ActivityAuthBinding
import com.example.habittracker.ui.BaseActivity
import com.example.habittracker.ui.main.MainActivity
import androidx.core.widget.doAfterTextChanged

/** Рис. 2 «Вход»: вход по логину и паролю или регистрация нового пользователя */
class AuthActivity : BaseActivity() {

    // ViewBinding с backing-полем: binding создаётся в onCreate и обнуляется в onDestroy
    private var _binding: ActivityAuthBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Доступ к binding после onDestroy")

    private lateinit var repository: HabitRepository
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = HabitRepository(this)
        session = SessionManager(this)

        // Пользователь уже входил — сразу открываем главный экран
        if (session.isLoggedIn()) {
            openMain()
            return
        }

        _binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarsInsets(binding.root, topTarget = binding.header, bottomTarget = binding.content)

        binding.buttonLogin.setOnClickListener { login() }
        binding.buttonRegister.setOnClickListener { register() }
        // Клавиша «Готово» на клавиатуре в поле пароля тоже выполняет вход
        binding.editPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                login()
                true
            } else {
                false
            }
        }
        // При вводе текста сообщение об ошибке скрывается
        binding.editLogin.doAfterTextChanged { binding.textError.isVisible = false }
        binding.editPassword.doAfterTextChanged { binding.textError.isVisible = false }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    // ------------------------- Вход -------------------------

    private fun login() {
        val login = binding.editLogin.text.toString().trim()
        val password = binding.editPassword.text.toString()
        if (login.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.auth_error_empty))
            return
        }

        val userId = repository.login(login, password)
        if (userId == SessionManager.NO_USER) {
            showError(getString(R.string.auth_error_wrong))
            return
        }
        session.save(userId, login)
        openMain()
    }

    // ---------------------- Регистрация ----------------------

    private fun register() {
        val login = binding.editLogin.text.toString().trim()
        val password = binding.editPassword.text.toString()
        if (login.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.auth_error_empty))
            return
        }
        if (login.length < MIN_LOGIN_LENGTH) {
            showError(getString(R.string.auth_error_short_login))
            return
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            showError(getString(R.string.auth_error_short_password))
            return
        }

        val userId = repository.register(login, password)
        if (userId == -1L) {
            showError(getString(R.string.auth_error_login_taken))
            return
        }
        session.save(userId, login)
        Toast.makeText(this, R.string.auth_registered, Toast.LENGTH_SHORT).show()
        openMain()
    }

    /** Показывает сообщение об ошибке: меняется текст, и элемент становится видимым */
    private fun showError(message: String) {
        binding.textError.text = message
        binding.textError.isVisible = true
    }

    /** Открывает главный экран и убирает экран входа из стека, чтобы кнопка «Назад» на него не возвращала */
    private fun openMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finish()
    }

    companion object {
        private const val MIN_LOGIN_LENGTH = 3
        private const val MIN_PASSWORD_LENGTH = 4
    }
}
