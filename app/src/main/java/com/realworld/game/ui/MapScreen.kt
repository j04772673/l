package com.realworld.game.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.realworld.game.location.LiveStats
import com.realworld.game.location.Phase
import com.realworld.game.location.TrackingController
import com.realworld.game.location.TrackingState
import com.realworld.game.model.Fmt
import org.maplibre.android.MapLibre
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

private const val STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
private const val ROUTE_SRC = "route-src"
private const val ROUTE_LAYER = "route-layer"

@Composable
fun MapScreen(vm: MainViewModel, locationGranted: Boolean, startTracking: () -> Unit) {
    val live by TrackingState.stats.collectAsStateWithLifecycle()
    val vehicle by vm.vehicle.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showFinish by remember { mutableStateOf(false) }
    var recenter by remember { mutableStateOf(0) }

    Box(Modifier.fillMaxSize()) {
        LiveMap(locationGranted, live.route, recenter, Modifier.fillMaxSize())

        FloatingActionButton(
            onClick = { recenter++ },
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) { Icon(Icons.Filled.MyLocation, contentDescription = "Center on me") }

        Card(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (live.phase == Phase.IDLE) {
                    if (!locationGranted) {
                        Text("Location is off for REALWORLD. Start an activity and you'll be asked to allow it.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Vehicle: ${vehicle.label}", fontWeight = FontWeight.SemiBold)
                    Button(onClick = startTracking, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Icon(Icons.Filled.PlayArrow, null)
                        Text("Start activity", fontSize = 18.sp)
                    }
                } else {
                    Dashboard(live)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (live.phase == Phase.RECORDING) TrackingController.pause(context)
                                else TrackingController.resume(context)
                            },
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            val paused = live.phase == Phase.PAUSED
                            Icon(if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause, null)
                            Text(if (paused) "Resume" else "Pause")
                        }
                        Button(
                            onClick = { showFinish = true },
                            modifier = Modifier.weight(1f).height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Filled.Stop, null)
                            Text("Finish")
                        }
                    }
                }
            }
        }
    }

    if (showFinish) {
        AlertDialog(
            onDismissRequest = { showFinish = false },
            title = { Text("Finish activity?") },
            text = { Text("${Fmt.miles(live.distanceM)} mi in ${Fmt.duration(live.elapsedSec)}") },
            confirmButton = {
                TextButton(onClick = { showFinish = false; TrackingController.finish(context, true) }) { Text("Save trip") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showFinish = false; TrackingController.finish(context, false) }) { Text("Discard") }
                    TextButton(onClick = { showFinish = false }) { Text("Keep going") }
                }
            }
        )
    }
}

@Composable
private fun Dashboard(s: LiveStats) {
    val quality = when {
        s.accuracyM == null -> "Searching…"
        s.accuracyM <= 10f -> "GPS good"
        s.accuracyM <= 25f -> "GPS fair"
        else -> "GPS poor"
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()) {
        Text("${Fmt.mph(s.currentMph)} mph", fontSize = 40.sp, fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary)
        Column(horizontalAlignment = Alignment.End) {
            Text(s.vehicle.label, fontWeight = FontWeight.SemiBold)
            Text(if (s.phase == Phase.PAUSED) "Paused" else quality,
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile("Distance", "${Fmt.miles(s.distanceM)} mi", Modifier.weight(1f))
        StatTile("Time", Fmt.duration(s.elapsedSec), Modifier.weight(1f))
        StatTile("Moving", Fmt.duration(s.movingSec), Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile("Avg", "${Fmt.mph(s.avgMph)} mph", Modifier.weight(1f))
        StatTile("Max", "${Fmt.mph(s.maxMph)} mph", Modifier.weight(1f))
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun LiveMap(locationGranted: Boolean, route: List<Pair<Double, Double>>, recenter: Int, modifier: Modifier) {
    val context = LocalContext.current
    val mapView = remember { MapLibre.getInstance(context); MapView(context) }
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleReady by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    DisposableEffect(lifecycle, mapView) {
        var destroyed = false
        val obs = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(null)
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> if (!destroyed) { destroyed = true; mapView.onDestroy() }
                else -> {}
            }
        }
        lifecycle.addObserver(obs)
        onDispose {
            lifecycle.removeObserver(obs)
            if (!destroyed) {
                destroyed = true
                mapView.onPause(); mapView.onStop(); mapView.onDestroy()
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = {
            mapView.also { mv ->
                mv.getMapAsync { m ->
                    m.setStyle(STYLE_URL) { style ->
                        style.addSource(GeoJsonSource(ROUTE_SRC))
                        style.addLayer(
                            LineLayer(ROUTE_LAYER, ROUTE_SRC).withProperties(
                                PropertyFactory.lineColor("#2DD4BF"),
                                PropertyFactory.lineWidth(5f),
                                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                            )
                        )
                        map = m
                        styleReady = true
                    }
                }
            }
        }
    )

    LaunchedEffect(styleReady, locationGranted) {
        val m = map ?: return@LaunchedEffect
        val style = m.style ?: return@LaunchedEffect
        if (!locationGranted) return@LaunchedEffect
        val lc = m.locationComponent
        lc.activateLocationComponent(
            LocationComponentActivationOptions.builder(context, style)
                .useDefaultLocationEngine(true)
                .build()
        )
        lc.isLocationComponentEnabled = true
        lc.cameraMode = CameraMode.TRACKING
        lc.renderMode = RenderMode.COMPASS
        lc.zoomWhileTracking(16.0)
    }

    LaunchedEffect(recenter) {
        val lc = map?.locationComponent ?: return@LaunchedEffect
        if (locationGranted && lc.isLocationComponentActivated) {
            lc.cameraMode = CameraMode.TRACKING
            lc.zoomWhileTracking(16.0)
        }
    }

    LaunchedEffect(route, styleReady) {
        val style = map?.style ?: return@LaunchedEffect
        val src = style.getSourceAs<GeoJsonSource>(ROUTE_SRC) ?: return@LaunchedEffect
        if (route.size >= 2) {
            val pts = route.map { Point.fromLngLat(it.second, it.first) }
            src.setGeoJson(Feature.fromGeometry(LineString.fromLngLats(pts)))
        } else {
            src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
        }
    }
}
