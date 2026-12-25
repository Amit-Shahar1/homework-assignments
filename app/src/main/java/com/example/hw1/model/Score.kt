package com.example.hw1.model

data class Score(
    val score: Int,
    val distance: Int,
    val coins: Int,
    val timestamp: Long,
    val lat: Double? = null,
    val lon: Double? = null
)
