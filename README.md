# HW2 - Escape the Exams

An Android game written in Kotlin, the continuation of HW1.
A student runs on a five-lane road, avoids exams and collects coins.

## Screens

- **Menu** - choose a game mode or open the high scores:
  - Buttons - Slow
  - Buttons - Fast
  - Sensors - Tilt (tilt left to move left, tilt right to move right)
- **Game** - the road, 3 lives, the odometer and the coins counter.
- **High Scores** - two fragments: the ten highest scores, and a map of the places where they were set.
  Clicking a score moves the map to its location.

## What was done

- Five lanes and a longer road
- Coins on the road
- Odometer (distance counter)
- Crash notification: toast, vibration and sound
- The game ends after 3 crashes and the score is saved with the location
- Score = distance + 10 points for each coin
- The game also works without the location permission, and the score is then saved without a location
- App icon

The road is a grid of ImageViews that are shown and hidden (no Canvas).

## Technologies

- Handler and Runnable - the game loop
- Accelerometer (SensorManager) - tilt mode
- MediaPlayer - crash sound
- SharedPreferences and Gson - the high scores
- Fragments and a callback - the high scores screen
- Fused Location Provider and Google Maps SDK

## Running the project

The map needs a Google Maps API key, which is not in Git.
Create a file named `secrets.properties` in the root folder of the project:

```
MAPS_API_KEY=YOUR_API_KEY
```

Without a key everything works, but the map stays gray.
