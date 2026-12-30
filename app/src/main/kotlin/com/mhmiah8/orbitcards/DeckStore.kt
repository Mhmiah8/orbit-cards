package com.mhmiah8.orbitcards

import android.content.Context
import orbitcards.Card
import orbitcards.Deck
import orbitcards.Progress

/** The bundled deck, with each card's review history kept on the device. */
class DeckStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)

    fun load(): List<Card> {
        val text = context.assets.open("deck.txt").bufferedReader().use { it.readText() }
        return Deck.parse(text).map { Progress.restore(it, prefs.getString(it.front, null)) }
    }

    fun save(card: Card) {
        prefs.edit().putString(card.front, Progress.save(card)).apply()
    }
}
