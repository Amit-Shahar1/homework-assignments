package com.example.hw1.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.hw1.R
import com.example.hw1.model.Score
import com.example.hw1.utilities.Constants
import com.example.hw1.utilities.HighScoreManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private var pendingTarget: LatLng? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_map, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map_FRAGMENT) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true
        showScores(HighScoreManager.getAll())
        pendingTarget?.let { zoom(it.latitude, it.longitude) }
        pendingTarget = null
    }

    private fun showScores(scores: List<Score>) {
        val map = googleMap ?: return
        for (s in scores) {
            val lat = s.lat ?: continue           // no location: no Marker
            val lon = s.lon ?: continue
            map.addMarker(
                MarkerOptions()
                    .position(LatLng(lat, lon))
                    .title("${s.score}")
            )
        }
    }

    fun zoom(lat: Double, lon: Double) {
        val map = googleMap
        if (map == null) {                         // the map is not ready yet
            pendingTarget = LatLng(lat, lon)
            return
        }
        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(lat, lon), Constants.Map.ZOOM)
        )
    }
}
