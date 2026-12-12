package com.faiz.bumiloka

import android.graphics.Color

object LevelVisualHelper {

    data class LevelTheme(
        val iconRes: Int,
        val ornamentRes: Int,
        val bgDrawableRes: Int,
        val progressColorHex: String,
        val accentColorHex: String
    )

    private val themes = listOf(
        // Level 1 - Green Leaf (Peduli Lingkungan)
        LevelTheme(
            iconRes = R.drawable.ic_leaf,
            ornamentRes = R.drawable.ic_eco,
            bgDrawableRes = R.drawable.bg_level1,
            progressColorHex = "#00E676",
            accentColorHex = "#2ECC71"
        ),
        // Level 2 - Blue Water (Tentang Sampah / Water)
        LevelTheme(
            iconRes = R.drawable.ic_recycle,
            ornamentRes = R.drawable.ic_water,
            bgDrawableRes = R.drawable.bg_level2,
            progressColorHex = "#448AFF",
            accentColorHex = "#3498DB"
        ),
        // Level 3 - Gold Water / Trophy (Hemat Air)
        LevelTheme(
            iconRes = R.drawable.ic_water,
            ornamentRes = R.drawable.ic_trophy,
            bgDrawableRes = R.drawable.bg_level3,
            progressColorHex = "#FFD600",
            accentColorHex = "#F39C12"
        ),
        // Level 4 - Purple Energy / Bolt (Hemat Energi)
        LevelTheme(
            iconRes = R.drawable.ic_bolt,
            ornamentRes = R.drawable.ic_eco,
            bgDrawableRes = R.drawable.bg_level4,
            progressColorHex = "#E040FB",
            accentColorHex = "#8E24AA"
        ),
        // Level 5 - Teal Tree / Plastic (Minim Plastik)
        LevelTheme(
            iconRes = R.drawable.pohon,
            ornamentRes = R.drawable.ic_leaf,
            bgDrawableRes = R.drawable.bg_level5,
            progressColorHex = "#00E5FF",
            accentColorHex = "#00897B"
        ),
        // Level 6 - Pink / Rose Eco (Aksi Penghijauan)
        LevelTheme(
            iconRes = R.drawable.ic_eco,
            ornamentRes = R.drawable.ic_medal,
            bgDrawableRes = R.drawable.bg_level6,
            progressColorHex = "#FF4081",
            accentColorHex = "#D81B60"
        ),
        // Level 7 - Indigo Target / Air (Udara Bersih)
        LevelTheme(
            iconRes = R.drawable.ic_target,
            ornamentRes = R.drawable.ic_trophy,
            bgDrawableRes = R.drawable.bg_level7,
            progressColorHex = "#536DFE",
            accentColorHex = "#3F51B5"
        ),
        // Level 8 - Lime Leaf / Ecosystem (Jaga Ekosistem)
        LevelTheme(
            iconRes = R.drawable.ic_trophy,
            ornamentRes = R.drawable.ic_leaf,
            bgDrawableRes = R.drawable.bg_level8,
            progressColorHex = "#B2FF59",
            accentColorHex = "#7CB342"
        ),
        // Level 9 - Deep Sunset Orange (Gaya Hidup Eco)
        LevelTheme(
            iconRes = R.drawable.ic_medal,
            ornamentRes = R.drawable.ic_trophy,
            bgDrawableRes = R.drawable.bg_level9,
            progressColorHex = "#FF9800",
            accentColorHex = "#F57C00"
        ),
        // Level 10 - Emerald Gold Legend (Pahlawan Bumi Loka)
        LevelTheme(
            iconRes = R.drawable.ic_trophy,
            ornamentRes = R.drawable.ic_medal,
            bgDrawableRes = R.drawable.bg_level10,
            progressColorHex = "#1DE9B6",
            accentColorHex = "#00897B"
        )
    )

    fun getTheme(levelNum: Int): LevelTheme {
        val index = (levelNum - 1).coerceAtLeast(0) % themes.size
        return themes[index]
    }

    fun getIconRes(levelNum: Int): Int = getTheme(levelNum).iconRes
    fun getBgDrawableRes(levelNum: Int): Int = getTheme(levelNum).bgDrawableRes
    fun getProgressColor(levelNum: Int): Int = Color.parseColor(getTheme(levelNum).progressColorHex)
    fun getAccentColor(levelNum: Int): Int = Color.parseColor(getTheme(levelNum).accentColorHex)
}
