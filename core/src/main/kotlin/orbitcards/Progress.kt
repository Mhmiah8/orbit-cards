package orbitcards

/** Turns a card's review history into a short string and back. */
object Progress {
    fun save(card: Card): String = with(card) { "$ease,$streak,$intervalDays,$dueDay" }

    /** Returns [card] with its saved history, or unchanged if there is none to read. */
    fun restore(card: Card, saved: String?): Card {
        val parts = saved?.split(',')?.takeIf { it.size == 4 } ?: return card
        return card.copy(
            ease = parts[0].toDoubleOrNull() ?: return card,
            streak = parts[1].toIntOrNull() ?: return card,
            intervalDays = parts[2].toIntOrNull() ?: return card,
            dueDay = parts[3].toLongOrNull() ?: return card,
        )
    }
}
