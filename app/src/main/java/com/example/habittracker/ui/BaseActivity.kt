package com.example.habittracker.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * Общий код всех экранов.
 *
 * Приложение рисуется «от края до края»: строка состояния прозрачная, и цвет ей задаёт шапка экрана,
 * поэтому на любой версии Android строка состояния окрашена в основной цвет приложения.
 */
abstract class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Строка состояния: прозрачная, иконки белые.
        // Навигационная панель: прозрачная, иконки тёмные.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.argb(0xE6, 0xFF, 0xFF, 0xFF)),
        )
    }

    /**
     * Связывает системные отступы с экраном:
     * верхний отступ (строка состояния) получает шапка [topTarget],
     * нижний (навигационная панель и клавиатура) — нижняя часть экрана [bottomTarget].
     */
    protected fun applySystemBarsInsets(root: View, topTarget: View, bottomTarget: View) {
        val topPadding = topTarget.paddingTop
        val bottomPadding = bottomTarget.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            topTarget.updatePadding(top = topPadding + bars.top)
            bottomTarget.updatePadding(bottom = bottomPadding + maxOf(bars.bottom, keyboard.bottom))
            insets
        }
    }
}
