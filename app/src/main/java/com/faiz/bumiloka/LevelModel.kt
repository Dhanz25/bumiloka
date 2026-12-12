package com.faiz.bumiloka

data class LevelModel(
    var level: Int = 1,
    var title: String = "",
    var description: String = "",
    var isUnlocked: Boolean = false,
    var isActive: Boolean = false
)
