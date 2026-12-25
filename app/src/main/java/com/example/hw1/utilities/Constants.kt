package com.example.hw1.utilities

object Constants {

    object GameLogic {
        const val LANES: Int = 5
        const val ROWS: Int = 8
        const val SPAWN_EVERY_TICKS: Int = 2
        const val COIN_EVERY_TICKS: Int = 3
        const val COIN_POINTS: Int = 10
    }

    object Timer {
        const val DELAY_SLOW: Long = 800L
        const val DELAY_FAST: Long = 400L
    }

    object Vibration {
        const val DURATION: Long = 500L
    }

    object BundleKeys {
        const val FAST_KEY: String = "FAST_KEY"
        const val SENSOR_KEY: String = "SENSOR_KEY"
    }

    object SP_KEYS {
        const val DATA_FILE: String = "DATA_FILE"
        const val HIGH_SCORES_KEY: String = "HIGH_SCORES_KEY"
    }

    object HighScores {
        const val MAX_SCORES: Int = 10
    }

    object FragmentTags {
        const val TAG_HIGH_SCORE = "HIGH_SCORE_FRAGMENT"
        const val TAG_MAP = "MAP_FRAGMENT"
    }

    object Tilt {
        const val MIN_TILT: Float = 3.0f
        const val DELAY: Long = 500L
    }

    object Location {
        const val MAX_AGE: Long = 60_000L
    }

    object Map {
        const val ZOOM: Float = 15f
    }

}
