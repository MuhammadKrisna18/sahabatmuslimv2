package com.sahabatmuslim.app.presentation.navigation

import androidx.annotation.DrawableRes
import com.sahabatmuslim.app.R

enum class MainTab(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
) {
    ADZAN(AppRoute.ADZAN, "Adzan", R.drawable.ic_adzan),
    KIBLAT(AppRoute.KIBLAT, "Kiblat", R.drawable.ic_qibla),
    QURAN(AppRoute.QURAN, "Al-Qur'an", R.drawable.ic_quran)
}
