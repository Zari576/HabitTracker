package com.example.habittracker.ui

import android.content.Context
import android.content.res.ColorStateList
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.habittracker.data.Habit
import kotlin.math.roundToInt

/** Переводит dp в пиксели экрана */
fun Context.dp(value: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).roundToInt()

/** Возвращает тот же цвет, но с заданной прозрачностью: 0 — полностью прозрачный, 1 — непрозрачный */
fun Int.withAlphaFraction(alpha: Float): Int =
    (this and 0x00FFFFFF) or ((alpha * 255).roundToInt() shl 24)

/** Меняет цвет векторной иконки */
fun ImageView.setTint(@ColorRes colorRes: Int) {
    ImageViewCompat.setImageTintList(this, ColorStateList.valueOf(ContextCompat.getColor(context, colorRes)))
}

/** Ставит векторную иконку с заданным цветом */
fun ImageView.setIcon(@DrawableRes iconRes: Int, @ColorRes colorRes: Int) {
    setImageResource(iconRes)
    setTint(colorRes)
}

/** Красит иконку привычки в её цвет и подбирает бледный фон-подложку */
fun Habit.bindIcon(imageIcon: ImageView, iconContainer: View) {
    val icon = HabitIcon.fromIndex(icon)
    val color = ContextCompat.getColor(imageIcon.context, icon.colorRes)

    imageIcon.setImageResource(icon.drawableRes)
    ImageViewCompat.setImageTintList(imageIcon, ColorStateList.valueOf(color))
    iconContainer.backgroundTintList = ColorStateList.valueOf(color.withAlphaFraction(ICON_BACKGROUND_ALPHA))
}

private const val ICON_BACKGROUND_ALPHA = 0.16f
