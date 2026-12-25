package com.example.hw1.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.textview.MaterialTextView
import com.example.hw1.R
import com.example.hw1.interfaces.Callback_HighScoreClicked
import com.example.hw1.model.Score
import com.example.hw1.utilities.HighScoreManager
import com.example.hw1.utilities.SignalManager

class HighScoreFragment : Fragment() {

    private lateinit var highScore_LBL_rows: Array<MaterialTextView>

    var callbackHighscoreclicked: Callback_HighScoreClicked? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        val v: View = inflater.inflate(R.layout.fragment_high_score, container, false)

        findViews(v)
        initViews()

        return v
    }

    private fun findViews(view: View) {
        highScore_LBL_rows = arrayOf(
            view.findViewById(R.id.highScore_LBL_row0),
            view.findViewById(R.id.highScore_LBL_row1),
            view.findViewById(R.id.highScore_LBL_row2),
            view.findViewById(R.id.highScore_LBL_row3),
            view.findViewById(R.id.highScore_LBL_row4),
            view.findViewById(R.id.highScore_LBL_row5),
            view.findViewById(R.id.highScore_LBL_row6),
            view.findViewById(R.id.highScore_LBL_row7),
            view.findViewById(R.id.highScore_LBL_row8),
            view.findViewById(R.id.highScore_LBL_row9)
        )
    }

    private fun initViews() {
        val scores: List<Score> = HighScoreManager.getAll()
        highScore_LBL_rows.forEachIndexed { index, row ->
            if (index < scores.size) {
                val score = scores[index]
                row.text = "${index + 1}. ${score.score}  (🏁 ${score.distance}  🪙 ${score.coins})"
                row.visibility = View.VISIBLE
                row.setOnClickListener { scoreClicked(score) }
            } else {
                row.visibility = View.INVISIBLE
            }
        }
    }

    private fun scoreClicked(score: Score) {
        val lat = score.lat
        val lon = score.lon
        if (lat != null && lon != null)
            callbackHighscoreclicked?.highScoreItemClicked(lat, lon)
        else
            SignalManager
                .getInstance()
                .toast(
                    getString(R.string.no_location),
                    SignalManager.ToastLength.SHORT
                )
    }

}
