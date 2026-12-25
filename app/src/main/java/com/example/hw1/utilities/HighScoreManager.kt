package com.example.hw1.utilities

import com.example.hw1.model.Score
import com.example.hw1.model.ScoreBoard
import com.google.gson.Gson

object HighScoreManager {

    fun getAll(): List<Score> {
        val scoreBoardAsJson = SharedPreferencesManagerV3
            .getInstance()
            .getString(
                Constants.SP_KEYS.HIGH_SCORES_KEY,
                ""
            )
        if (scoreBoardAsJson.isEmpty())
            return listOf()

        val scoreBoard: ScoreBoard? = Gson().fromJson(
            scoreBoardAsJson,
            ScoreBoard::class.java
        )
        return scoreBoard?.allScores ?: listOf()
    }

    fun add(score: Score) {
        val topScores = (getAll() + score)
            .sortedByDescending { it.score }
            .take(Constants.HighScores.MAX_SCORES)

        val scoreBoardAsJson = Gson().toJson(ScoreBoard(topScores))
        SharedPreferencesManagerV3
            .getInstance()
            .putString(
                Constants.SP_KEYS.HIGH_SCORES_KEY,
                scoreBoardAsJson
            )
    }
}
