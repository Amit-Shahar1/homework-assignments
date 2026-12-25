package com.example.hw1.logic

import com.example.hw1.model.Coin
import com.example.hw1.model.Obstacle
import com.example.hw1.utilities.Constants

class GameManager(private val lifeCount: Int = 3) {

    var studentLane: Int = Constants.GameLogic.LANES / 2
        private set

    var crashes: Int = 0
        private set

    var obstacles: List<Obstacle> = listOf()
        private set

    var coins: List<Coin> = listOf()
        private set

    var collectedCoins: Int = 0
        private set

    // Odometer - one step of the road every tick:
    var distance: Int = 0
        private set

    val score: Int
        get() = distance + collectedCoins * Constants.GameLogic.COIN_POINTS

    val isGameOver: Boolean
        get() = crashes == lifeCount

    private var ticks: Int = 0

    fun moveLeft() {
        studentLane = (studentLane - 1).coerceIn(0, Constants.GameLogic.LANES - 1)
    }

    fun moveRight() {
        studentLane = (studentLane + 1).coerceIn(0, Constants.GameLogic.LANES - 1)
    }

    fun hasObstacle(row: Int, lane: Int): Boolean =
        obstacles.find { it.row == row && it.lane == lane } != null

    fun hasCoin(row: Int, lane: Int): Boolean =
        coins.find { it.row == row && it.lane == lane } != null

    // One step of the game, returns true if the student was caught on this step:
    fun tick(): Boolean {
        val lastRow = Constants.GameLogic.ROWS - 1
        // an obstacle in the last row of the student's lane reaches the student:
        val crashed = hasObstacle(lastRow, studentLane)
        if (hasCoin(lastRow, studentLane))
            collectedCoins++

        //NEXT:
        obstacles = obstacles.mapNotNull {
            if (it.row < lastRow)
                Obstacle(row = it.row + 1, lane = it.lane)
            else
                null
        }
        coins = coins.mapNotNull {
            if (it.row < lastRow)
                Coin(row = it.row + 1, lane = it.lane)
            else
                null
        }

        if (ticks % Constants.GameLogic.SPAWN_EVERY_TICKS == 0) {
            val lane = (0..Constants.GameLogic.LANES - 1).shuffled()[0]
            obstacles = obstacles + Obstacle(row = 0, lane = lane)
        }
        if (ticks % Constants.GameLogic.COIN_EVERY_TICKS == 0) {
            val lane = (0..Constants.GameLogic.LANES - 1).shuffled()[0]
            // never put a coin on top of an obstacle:
            if (!hasObstacle(0, lane))
                coins = coins + Coin(row = 0, lane = lane)
        }
        ticks++
        distance++

        if (crashed)
            crashes++
        return crashed
    }

}
