package com.example.hw1

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hw1.utilities.Constants
import com.example.hw1.utilities.SignalManager
import com.example.hw1.utilities.hasLocationPermission
import com.google.android.material.button.MaterialButton

class MenuActivity : AppCompatActivity() {

    private lateinit var menu_BTN_slow: MaterialButton

    private lateinit var menu_BTN_fast: MaterialButton

    private lateinit var menu_BTN_sensor: MaterialButton

    private lateinit var menu_BTN_scores: MaterialButton

    private var fast: Boolean = false

    private var sensor: Boolean = false

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()) {
            if (!hasLocationPermission())
                SignalManager
                    .getInstance()
                    .toast(
                        getString(R.string.location_denied),
                        SignalManager.ToastLength.LONG
                    )
            // the game does not depend on the location:
            startGame()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        initViews()
    }

    private fun findViews() {
        menu_BTN_slow = findViewById(R.id.menu_BTN_slow)
        menu_BTN_fast = findViewById(R.id.menu_BTN_fast)
        menu_BTN_sensor = findViewById(R.id.menu_BTN_sensor)
        menu_BTN_scores = findViewById(R.id.menu_BTN_scores)
    }

    private fun initViews() {
        menu_BTN_slow.setOnClickListener { onStartClicked(fast = false, sensor = false) }
        menu_BTN_fast.setOnClickListener { onStartClicked(fast = true, sensor = false) }
        menu_BTN_sensor.setOnClickListener { onStartClicked(fast = false, sensor = true) }
        menu_BTN_scores.setOnClickListener {
            startActivity(Intent(this, LeaderBoardActivity::class.java))
        }
    }

    private fun onStartClicked(fast: Boolean, sensor: Boolean) {
        this.fast = fast
        this.sensor = sensor
        if (hasLocationPermission())
            startGame()
        else
            locationPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
    }

    private fun startGame() {
        val intent = Intent(this, MainActivity::class.java)
        val bundle = Bundle()
        bundle.putBoolean(Constants.BundleKeys.FAST_KEY, fast)
        bundle.putBoolean(Constants.BundleKeys.SENSOR_KEY, sensor)
        intent.putExtras(bundle)
        startActivity(intent)
    }
}
