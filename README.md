# Air Hockey Game

A two-player air hockey game for one keyboard, written in **Java** with **Swing**. Built as a summer term project at university.

## Features

- Local two-player matches, first to 6 points
- Momentum-based deflection, so the speed and angle of a mallet affect the puck
- Friction, wall bounces and goal detection
- After a goal, the puck restarts on the side of the player who conceded
- Sound effects for hits, bounces and goals, which can be switched off

## Controls

| Action | Player 1 (red) | Player 2 (blue) |
|--------|----------------|-----------------|
| Move | `W` `A` `S` `D` | Arrow keys |

| Key | Action |
|-----|--------|
| `Enter` | Start a game |
| `O` | Toggle sound |

## Running it

Requires a JDK (tested with Java 21). Run from the repository root so the sound files are found:

```bash
javac -d out src/airhockey/*.java src/airhockey/arena/*.java
java -cp out airhockey.Main
```

The window is 1600×800, so you need a screen at least that wide.

## Code overview

```
src/airhockey/
  Main.java        sets up the table and runs the game loop, collisions and scoring
  GameLoop.java    mallet movement and position resets
  arena/           drawing and input: GameArena, Ball, Line, Rectangle, Text
assets/sounds/     sound effects
docs/              generated API documentation
```

`GameArena` is a drawing library by Joe Finney, used here to render the game.

## Licence

MIT. See [LICENSE](LICENSE).
