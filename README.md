# Orbit Cards

Spaced repetition flashcards for PICO OS 6. Cards due today float within reach; the longer a card can wait, the further away it orbits.

**Status:** early. The app builds and the logic is tested, but it hasn't been run on the PICO emulator or a headset yet.

## How it works

- `core` is plain Kotlin with no headset code. It holds the SM-2 scheduling, the 3D layout, the deck reader and saved progress.
- `app` uses the PICO Spatial SDK to show each card as a panel around you. Look at a card, show the answer, and grade yourself. The card then moves to its new distance.
- The deck is `app/src/main/assets/deck.txt`: one card per line, front and back separated by a tab. Anki's plain text export uses the same format.

## Build

You need Java 17 or later and the Android SDK (platform 35).

```
./gradlew :core:test :app:assembleDebug
```

The APK appears in `app/build/outputs/apk/debug/`.

Built for the PICO Space Program "Build with AI" competition, with Claude as the coding agent.
