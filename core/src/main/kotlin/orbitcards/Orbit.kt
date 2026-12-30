package orbitcards

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.sin

/**
 * Metres from the learner. x is right, y is up, and -z is straight ahead.
 * [yaw] is the turn in degrees that makes the card face the learner.
 */
data class Position(val x: Double, val y: Double, val z: Double, val yaw: Double)

/**
 * Places cards around the learner. Due cards sit within reach, and the longer
 * a card can wait, the further away it floats.
 */
object Orbit {
    const val NEAR = 0.8
    const val FAR = 3.0
    private const val FULL_ARC = 2 * PI / 3
    private const val HORIZON_DAYS = 60.0

    fun radius(card: Card, today: Long): Double {
        val wait = (card.dueDay - today).coerceAtLeast(0).toDouble()
        val fraction = min(1.0, ln(1 + wait) / ln(1 + HORIZON_DAYS))
        return NEAR + (FAR - NEAR) * fraction
    }

    /** Spreads cards evenly over a 120 degree arc, centred straight ahead. */
    fun layout(cards: List<Card>, today: Long, height: Double = 0.0): List<Position> =
        cards.mapIndexed { i, card ->
            val angle = if (cards.size == 1) 0.0 else (i.toDouble() / (cards.size - 1) - 0.5) * FULL_ARC
            val r = radius(card, today)
            Position(r * sin(angle), height, -r * cos(angle), -Math.toDegrees(angle))
        }
}
