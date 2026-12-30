package com.mhmiah8.orbitcards

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.platform.containers.closeStage
import java.time.LocalDate
import kotlinx.coroutines.launch
import orbitcards.Card
import orbitcards.Grade
import orbitcards.Orbit
import orbitcards.Position
import orbitcards.Scheduler

private const val STATUS = "status"
private const val CARD_HEIGHT = 1.3
private val STATUS_PLACE = Position(x = 0.0, y = 0.85, z = -0.8, yaw = 0.0)

/** The cards around the learner, and a panel that counts what is left today. */
@Composable
fun OrbitScene() {
    val context = LocalContext.current
    val store = remember { DeckStore(context) }
    val today = remember { LocalDate.now().toEpochDay() }
    val cards = remember { store.load().toMutableStateList() }
    var open by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val exit: () -> Unit = { scope.launch { closeStage() } }
    BackHandler(onBack = exit)

    val places = Orbit.layout(cards, today, CARD_HEIGHT)

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            AttachmentPanel(STATUS) {
                PicoTheme { StatusPanel(Scheduler.due(cards, today).size, exit) }
            }
            cards.forEachIndexed { i, card ->
                AttachmentPanel(card.front) {
                    PicoTheme {
                        CardPanel(
                            card = card,
                            daysLeft = card.dueDay - today,
                            open = open == card.front,
                            onOpen = { open = card.front },
                            onGrade = { grade ->
                                cards[i] = Scheduler.review(card, grade, today).also(store::save)
                                open = null
                            },
                        )
                    }
                }
            }
        },
        initial = { content, attachments ->
            attachments.entity(STATUS)?.let {
                it.moveTo(STATUS_PLACE)
                content.addEntity(it)
            }
            cards.forEachIndexed { i, card ->
                attachments.entity(card.front)?.let {
                    it.moveTo(places[i])
                    content.addEntity(it)
                }
            }
        },
        update = { _, attachments ->
            cards.forEachIndexed { i, card -> attachments.entity(card.front)?.moveTo(places[i]) }
        },
    )
}

private fun Entity.moveTo(place: Position) {
    components.get<TransformComponent>()?.apply {
        position = Vector3(place.x.toFloat(), place.y.toFloat(), place.z.toFloat())
        eulerAngles = EulerAngles(0f, place.yaw.toFloat(), 0f)
    }
}

@Composable
private fun StatusPanel(due: Int, onExit: () -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (due == 0) "All done for today" else "$due to review today")
        Button(onClick = onExit) { Text("Close") }
    }
}

@Composable
private fun CardPanel(
    card: Card,
    daysLeft: Long,
    open: Boolean,
    onOpen: () -> Unit,
    onGrade: (Grade) -> Unit,
) {
    Column(
        Modifier.width(320.dp).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(card.front, style = PicoTheme.typography.titleSmall)
        when {
            daysLeft > 0 ->
                Text(
                    if (daysLeft == 1L) "Back tomorrow" else "Back in $daysLeft days",
                    style = PicoTheme.typography.bodySmall,
                )
            !open -> Button(onClick = onOpen) { Text("Show answer") }
            else -> {
                Text(card.back)
                Grade.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { grade ->
                            Button(onClick = { onGrade(grade) }) {
                                Text(grade.name.lowercase().replaceFirstChar(Char::uppercase))
                            }
                        }
                    }
                }
            }
        }
    }
}
