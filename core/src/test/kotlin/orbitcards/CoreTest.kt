package orbitcards

import kotlin.math.hypot
import kotlin.test.*

class CoreTest {
    private val card = Card("Big O of binary search", "O(log n)")

    @Test fun `good answers space out as 1, 6 then 15 days`() {
        val a = Scheduler.review(card, Grade.GOOD, 100)
        val b = Scheduler.review(a, Grade.GOOD, a.dueDay)
        val c = Scheduler.review(b, Grade.GOOD, b.dueDay)
        assertEquals(listOf(1, 6, 15), listOf(a, b, c).map { it.intervalDays })
        assertEquals(122, c.dueDay)
    }

    @Test fun `forgetting resets the interval and lowers ease`() {
        val known = card.copy(streak = 5, intervalDays = 40)
        val r = Scheduler.review(known, Grade.AGAIN, 10)
        assertEquals(0, r.streak)
        assertEquals(11, r.dueDay)
        assertTrue(r.ease < known.ease)
    }

    @Test fun `ease never drops below the floor`() {
        var c = card
        repeat(20) { c = Scheduler.review(c, Grade.AGAIN, 0) }
        assertEquals(1.3, c.ease)
    }

    @Test fun `due lists most overdue first and skips future cards`() {
        val cards = listOf(card.copy(dueDay = 9), card.copy(dueDay = 3), card.copy(dueDay = 11))
        assertEquals(listOf(3L, 9L), Scheduler.due(cards, 10).map { it.dueDay })
    }

    @Test fun `due cards are near and distant ones cap at the edge`() {
        assertEquals(Orbit.NEAR, Orbit.radius(card.copy(dueDay = 1), 10))
        assertEquals(Orbit.FAR, Orbit.radius(card.copy(dueDay = 500), 10), 1e-9)
        assertTrue(Orbit.radius(card.copy(dueDay = 12), 10) < Orbit.radius(card.copy(dueDay = 20), 10))
    }

    @Test fun `layout is symmetric, in front, and at each card's radius`() {
        val p = Orbit.layout(List(3) { card }, 0)
        assertEquals(-p[0].x, p[2].x, 1e-9)
        assertEquals(0.0, p[1].x, 1e-9)
        assertTrue(p.all { it.z < 0 })
        p.forEach { assertEquals(Orbit.NEAR, hypot(it.x, it.z), 1e-9) }
        assertEquals(0.0, Orbit.layout(listOf(card), 0).single().x, 1e-9)
    }

    @Test fun `parses tab separated decks`() {
        val d = Deck.parse("#separator:tab\nTCP\tReliable stream\n\nUDP\tDatagrams\ttag\n")
        assertEquals(listOf("TCP", "UDP"), d.map { it.front })
        assertEquals("Datagrams", d[1].back)
    }

    @Test fun `reports the line of a broken card`() {
        val e = assertFailsWith<IllegalArgumentException> { Deck.parse("a\tb\nbroken") }
        assertContains(e.message!!, "Line 2")
    }

    @Test fun `every card faces the learner`() {
        // A card's front points along +z, so turning it by yaw should aim it at the origin.
        Orbit.layout(List(5) { card }, 0).forEach {
            val yaw = Math.toRadians(it.yaw)
            assertEquals(-it.x / Orbit.NEAR, kotlin.math.sin(yaw), 1e-9)
            assertEquals(-it.z / Orbit.NEAR, kotlin.math.cos(yaw), 1e-9)
        }
    }

    @Test fun `progress survives saving and loading`() {
        val reviewed = Scheduler.review(card, Grade.HARD, 100)
        assertEquals(reviewed, Progress.restore(card, Progress.save(reviewed)))
    }

    @Test fun `unreadable progress starts the card again`() {
        assertEquals(card, Progress.restore(card, "nonsense"))
        assertEquals(card, Progress.restore(card, "2.5,x,1,4"))
        assertEquals(card, Progress.restore(card, null))
    }

    @Test fun `a full deck stacks in rows so cards don't overlap`() {
        val p = Orbit.layout(List(12) { card }, 0, 1.3)
        assertEquals(3, p.map { it.y }.distinct().size)
        assertEquals(1.3, p.map { it.y }.average(), 1e-9)
        for (i in p.indices) for (j in i + 1 until p.size) {
            val gap = kotlin.math.sqrt(
                (p[i].x - p[j].x).let { it * it } +
                    (p[i].y - p[j].y).let { it * it } +
                    (p[i].z - p[j].z).let { it * it }
            )
            assertTrue(gap >= Orbit.ROW_GAP - 1e-9)
        }
    }
}
