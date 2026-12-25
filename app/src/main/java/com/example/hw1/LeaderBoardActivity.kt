package com.example.hw1

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hw1.interfaces.Callback_HighScoreClicked
import com.example.hw1.ui.HighScoreFragment
import com.example.hw1.ui.MapFragment
import com.example.hw1.utilities.Constants

class LeaderBoardActivity : AppCompatActivity() {

    private lateinit var highScoreFragment: HighScoreFragment
    private lateinit var mapFragment: MapFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_leader_board)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initFragments(savedInstanceState)
    }

    private fun initFragments(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .add(R.id.main_FRAME_list, HighScoreFragment(), Constants.FragmentTags.TAG_HIGH_SCORE)
                .add(R.id.main_FRAME_map, MapFragment(), Constants.FragmentTags.TAG_MAP)
                .commitNow()
        }

        highScoreFragment =
            supportFragmentManager.findFragmentByTag(Constants.FragmentTags.TAG_HIGH_SCORE) as HighScoreFragment
        mapFragment =
            supportFragmentManager.findFragmentByTag(Constants.FragmentTags.TAG_MAP) as MapFragment

        highScoreFragment.callbackHighscoreclicked = object : Callback_HighScoreClicked {
            override fun highScoreItemClicked(lat: Double, lon: Double) {
                mapFragment.zoom(lat, lon)
            }
        }
    }
}
