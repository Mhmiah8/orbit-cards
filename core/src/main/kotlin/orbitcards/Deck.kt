package orbitcards

/** Reads decks written as one "front<TAB>back" per line, the text format Anki exports. */
object Deck {
    fun parse(text: String): List<Card> = text.lineSequence()
        .withIndex()
        .filter { (_, line) -> line.isNotBlank() && !line.startsWith("#") }
        .map { (i, line) ->
            val parts = line.split('\t')
            require(parts.size >= 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                "Line ${i + 1} needs a front and a back separated by a tab"
            }
            Card(parts[0].trim(), parts[1].trim())
        }
        .toList()
}
