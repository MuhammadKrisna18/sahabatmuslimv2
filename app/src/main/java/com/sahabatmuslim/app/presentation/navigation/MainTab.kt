package com.sahabatmuslim.app.presentation.navigation

import androidx.annotation.DrawableRes
import com.sahabatmuslim.app.R

enum class MainTab(
    val label: String,
    @DrawableRes val iconRes: Int
) {
    ADZAN("Adzan", R.drawable.ic_adzan),
    KIBLAT("Kiblat", R.drawable.ic_qibla),
    QURAN("Al-Qur'an", R.drawable.ic_quran)
}
