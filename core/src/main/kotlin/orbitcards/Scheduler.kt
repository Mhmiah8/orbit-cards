package orbitcards

import kotlin.math.max
import kotlin.math.roundToInt

/** How well the learner remembered a card. [quality] is the SM-2 score. */
enum class Grade(val quality: Int) { AGAIN(1), HARD(3), GOOD(4), EASY(5) }

/** One card and its review history. Days are whole days since the epoch. */
data class Card(
    val front: String,
    val back: String,
    val ease: Double = 2.5,
    val streak: Int = 0,
    val intervalDays: Int = 0,
    val dueDay: Long = 0,
)

/** The SM-2 spaced repetition algorithm. */
object Scheduler {
    private const val MIN_EASE = 1.3

    fun review(card: Card, grade: Grade, today: Long): Card {
        val miss = 5 - grade.quality
        val ease = max(MIN_EASE, card.ease + 0.1 - miss * (0.08 + miss * 0.02))
        val streak = if (grade == Grade.AGAIN) 0 else card.streak + 1
        val interval = when (streak) {
            0, 1 -> 1
            2 -> 6
            else -> (card.intervalDays * ease).roundToInt()
        }
        return card.copy(ease = ease, streak = streak, intervalDays = interval, dueDay = today + interval)
    }

    /** Cards to review today, most overdue first. */
    fun due(cards: List<Card>, today: Long): List<Card> =
        cards.filter { it.dueDay <= today }.sortedBy { it.dueDay }
}
