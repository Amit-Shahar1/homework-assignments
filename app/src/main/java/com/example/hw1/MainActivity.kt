package com.example.hw1

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hw1.interfaces.Callback_Tilt
import com.example.hw1.logic.GameManager
import com.example.hw1.model.Score
import com.example.hw1.utilities.Constants
import com.example.hw1.utilities.HighScoreManager
import com.example.hw1.utilities.LocationProvider
import com.example.hw1.utilities.SignalManager
import com.example.hw1.utilities.TiltDetector
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textview.MaterialTextView

class MainActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager

    private lateinit var main_FAB_left: ExtendedFloatingActionButton

    private lateinit var main_FAB_right: ExtendedFloatingActionButton

    private lateinit var main_LBL_distance: MaterialTextView

    private lateinit var main_LBL_coins: MaterialTextView

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>

    private lateinit var main_IMG_cells: Array<Array<AppCompatImageView>>

    private lateinit var main_IMG_students: Array<AppCompatImageView>

    // null in the buttons modes:
    private var tiltDetector: TiltDetector? = null

    private var delay: Long = Constants.Timer.DELAY_SLOW

    private val handler: Handler = Handler(Looper.getMainLooper())

    private var runnable = object : Runnable {
        override fun run() {
            Log.d("Timer Runnable:", "${SystemClock.elapsedRealtime()}")
            tick()
            // Reschedule (only while the game is on):
            if (!gameManager.isGameOver)
                handler.postDelayed(this, delay)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bundle: Bundle? = intent.extras
        val fast: Boolean = bundle?.getBoolean(Constants.BundleKeys.FAST_KEY, false) ?: false
        delay = if (fast) Constants.Timer.DELAY_FAST else Constants.Timer.DELAY_SLOW

        findViews()
        gameManager = GameManager(main_IMG_hearts.size)
        initViews()
        if (bundle?.getBoolean(Constants.BundleKeys.SENSOR_KEY, false) ?: false)
            initSensorMode()
    }

    override fun onStart() {
        super.onStart()
        // the game may already be over (waiting for the location):
        if (!gameManager.isGameOver) {
            startTicking()
            tiltDetector?.start()
        }
    }

    override fun onStop() {
        super.onStop()
        stopTicking()
        tiltDetector?.stop()
    }

    private fun startTicking() {
        // never schedule the same Runnable twice
        handler.removeCallbacks(runnable)
        handler.post(runnable)
    }

    private fun stopTicking() {
        handler.removeCallbacks(runnable)
    }

    private fun initViews() {
        main_FAB_left.setOnClickListener { moveStudent(left = true) }
        main_FAB_right.setOnClickListener { moveStudent(left = false) }
        refreshUI()
    }

    private fun initSensorMode() {
        main_FAB_left.visibility = View.INVISIBLE
        main_FAB_right.visibility = View.INVISIBLE
        tiltDetector = TiltDetector(this, object : Callback_Tilt {
            override fun tiltLeft() {
                moveStudent(left = true)
            }

            override fun tiltRight() {
                moveStudent(left = false)
            }
        })
    }

    private fun moveStudent(left: Boolean) {
        if (left)
            gameManager.moveLeft()
        else
            gameManager.moveRight()
        refreshUI()
    }

    private fun tick() {
        val crashed = gameManager.tick()
        if (crashed) {
            SignalManager
                .getInstance()
                .toast(
                    getString(R.string.crash),
                    SignalManager.ToastLength.SHORT
                )
            SignalManager
                .getInstance()
                .vibrate()
            SignalManager
                .getInstance()
                .crashSound()
        }
        refreshUI()
        if (gameManager.isGameOver)
            gameOver()
    }

    private fun gameOver() {
        stopTicking()
        tiltDetector?.stop()
        main_FAB_left.isEnabled = false
        main_FAB_right.isEnabled = false
        // the location arrives later, so the score is saved inside the callback:
        LocationProvider(this).getLocation { location ->
            HighScoreManager.add(
                Score(
                    score = gameManager.score,
                    distance = gameManager.distance,
                    coins = gameManager.collectedCoins,
                    timestamp = System.currentTimeMillis(),
                    lat = location?.latitude,
                    lon = location?.longitude
                )
            )
            startActivity(Intent(this, LeaderBoardActivity::class.java))
            finish()
        }
    }

    private fun refreshUI() {
        // obstacles and coins:
        main_IMG_cells.forEachIndexed { row, lanes ->
            lanes.forEachIndexed { lane, cell ->
                if (gameManager.hasObstacle(row, lane)) {
                    cell.setImageResource(R.drawable.exam)
                    cell.visibility = View.VISIBLE
                } else if (gameManager.hasCoin(row, lane)) {
                    cell.setImageResource(R.drawable.coin)
                    cell.visibility = View.VISIBLE
                } else {
                    cell.visibility = View.INVISIBLE
                }
            }
        }
        // student:
        main_IMG_students.forEachIndexed { index, student ->
            student.visibility = if (index == gameManager.studentLane)
                View.VISIBLE
            else
                View.INVISIBLE
        }
        // hearts:
        val heartsLeft = main_IMG_hearts.size - gameManager.crashes
        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < heartsLeft)
                View.VISIBLE
            else
                View.INVISIBLE
        }
        // odometer and coins:
        main_LBL_distance.text = "${getString(R.string.distance)} ${gameManager.distance}"
        main_LBL_coins.text = "${getString(R.string.coins)} ${gameManager.collectedCoins}"
    }

    private fun findViews() {
        main_FAB_left = findViewById(R.id.main_FAB_left)
        main_FAB_right = findViewById(R.id.main_FAB_right)
        main_LBL_distance = findViewById(R.id.main_LBL_distance)
        main_LBL_coins = findViewById(R.id.main_LBL_coins)
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_IMG_cells = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_cell_0_0),
                findViewById(R.id.main_IMG_cell_0_1),
                findViewById(R.id.main_IMG_cell_0_2),
                findViewById(R.id.main_IMG_cell_0_3),
                findViewById(R.id.main_IMG_cell_0_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell_1_0),
                findViewById(R.id.main_IMG_cell_1_1),
                findViewById(R.id.main_IMG_cell_1_2),
                findViewById(R.id.main_IMG_cell_1_3),
                findViewById(R.id.main_IMG_cell_1_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell_2_0),
                findViewById(R.id.main_IMG_cell_2_1),
                findViewById(R.id.main_IMG_cell_2_2),
                findViewById(R.id.main_IMG_cell_2_3),
                findViewById(R.id.main_IMG_cell_2_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell_3_0),
                findViewById(R.id.main_IMG_cell_3_1),
                findViewById(R.id.main_IMG_cell_3_2),
                findViewById(R.id.main_IMG_cell_3_3),
                findViewById(R.id.main_IMG_cell_3_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell_4_0),
                findViewById(R.id.main_IMG_cell_4_1),
                findViewById(R.id.main_IMG_cell_4_2),
                findViewById(R.id.main_IMG_cell_4_3),
                findViewById(R.id.main_IMG_cell_4_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell_5_0),
                findViewById(R.id.main_IMG_cell_5_1),
                findViewById(R.id.main_IMG_cell_5_2),
                findViewById(R.id.main_IMG_cell_5_3),
                findViewById(R.id.main_IMG_cell_5_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell_6_0),
                findViewById(R.id.main_IMG_cell_6_1),
                findViewById(R.id.main_IMG_cell_6_2),
                findViewById(R.id.main_IMG_cell_6_3),
                findViewById(R.id.main_IMG_cell_6_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell_7_0),
                findViewById(R.id.main_IMG_cell_7_1),
                findViewById(R.id.main_IMG_cell_7_2),
                findViewById(R.id.main_IMG_cell_7_3),
                findViewById(R.id.main_IMG_cell_7_4)
            )
        )
        main_IMG_students = arrayOf(
            findViewById(R.id.main_IMG_student0),
            findViewById(R.id.main_IMG_student1),
            findViewById(R.id.main_IMG_student2),
            findViewById(R.id.main_IMG_student3),
            findViewById(R.id.main_IMG_student4)
        )
    }

}
