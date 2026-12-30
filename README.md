# Orbit Cards

Spaced repetition flashcards for PICO OS 6. Cards due today float within reach; the longer a card can wait, the further away it orbits.

**Status:** early. The `core` module (scheduling, 3D layout, deck import) works and has tests. The headset app isn't built yet.

- `Scheduler`: the SM-2 spaced repetition algorithm
- `Orbit`: turns each card's due date into a position around you
- `Deck`: imports tab-separated decks, such as Anki's text export

Run the tests with `./gradlew test` (Java 17 or later).

Built for the PICO Space Program "Build with AI" competition, with Claude as the coding agent.
