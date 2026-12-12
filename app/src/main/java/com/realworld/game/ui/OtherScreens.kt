package com.realworld.game.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.realworld.game.data.TripEntity
import com.realworld.game.location.Phase
import com.realworld.game.location.TrackingState
import com.realworld.game.model.Fmt
import com.realworld.game.model.Vehicle

@Composable
fun MissionsScreen() {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Missions", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                "Deliveries, errands and exploration missions arrive in Phase 2. " +
                    "For now, record trips from the Map tab.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun GarageScreen(vm: MainViewModel) {
    val selected by vm.vehicle.collectAsStateWithLifecycle()
    val live by TrackingState.stats.collectAsStateWithLifecycle()
    val locked = live.phase != Phase.IDLE

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Garage", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            if (locked) "Finish your current activity to change vehicle."
            else "Pick what you're using. GPS can't tell, so you choose.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Vehicle.values().toList()) { v ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().clickable(enabled = !locked) { vm.selectVehicle(v) }
                ) {
                    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected == v, onClick = { if (!locked) vm.selectVehicle(v) }, enabled = !locked)
                        Text(v.label, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(vm: MainViewModel) {
    val trips by vm.trips.collectAsStateWithLifecycle()
    var toDelete by remember { mutableStateOf<TripEntity?>(null) }

    val totalM = trips.sumOf { it.distanceM }
    val totalSec = trips.sumOf { it.elapsedSec }
    val topSpeed = trips.maxOfOrNull { it.maxMph } ?: 0.0

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("Distance", "${Fmt.miles(totalM)} mi", Modifier.weight(1f))
            StatTile("Time", Fmt.duration(totalSec), Modifier.weight(1f))
            StatTile("Top speed", "${Fmt.mph(topSpeed)} mph", Modifier.weight(1f))
        }
        SectionTitle("Trip history")
        if (trips.isEmpty()) {
            Text("Saved trips will show up here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(trips, key = { it.id }) { t ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                            Text(t.title(), fontWeight = FontWeight.SemiBold)
                            Text(t.summary(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        }
                        IconButton(onClick = { toDelete = t }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete trip")
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { t ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete this trip?") },
            text = { Text("The route and stats will be removed from this phone.") },
            confirmButton = { TextButton(onClick = { vm.deleteTrip(t.id); toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}
