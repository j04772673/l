package com.realworld.game.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.realworld.game.location.Phase
import com.realworld.game.location.TrackingState
import com.realworld.game.model.Fmt
import java.util.Calendar

@Composable
fun HomeScreen(vm: MainViewModel, onQuickStart: () -> Unit, onOpenMap: () -> Unit) {
    val live by TrackingState.stats.collectAsStateWithLifecycle()
    val trips by vm.trips.collectAsStateWithLifecycle()
    val vehicle by vm.vehicle.collectAsStateWithLifecycle()

    val startOfDay = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val todayM = trips.filter { it.startTime >= startOfDay }.sumOf { it.distanceM }
    val lifetimeM = trips.sumOf { it.distanceM }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("REALWORLD", fontSize = 28.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
        Text("The real world is the game world.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (live.phase == Phase.IDLE) {
                    Text("Current vehicle: ${vehicle.label}", fontWeight = FontWeight.SemiBold)
                    Button(onClick = onQuickStart, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Quick Start", fontSize = 18.sp)
                    }
                } else {
                    Text(
                        if (live.phase == Phase.PAUSED) "Activity paused" else "Activity in progress",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("${Fmt.miles(live.distanceM)} mi · ${Fmt.duration(live.elapsedSec)}")
                    Button(onClick = onOpenMap, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Open live map", fontSize = 18.sp)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("Today", "${Fmt.miles(todayM)} mi", Modifier.weight(1f))
            StatTile("Lifetime", "${Fmt.miles(lifetimeM)} mi", Modifier.weight(1f))
            StatTile("Trips", "${trips.size}", Modifier.weight(1f))
        }

        SectionTitle("Recent activity")
        if (trips.isEmpty()) {
            Text("No trips yet. Tap Quick Start to record your first one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            trips.take(3).forEach { t ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(t.title(), fontWeight = FontWeight.SemiBold)
                        Text(t.summary(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
