# Changelog

This file documents all notable changes to Karel.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.7.0] – 2026-12-10

### Added

- Karel's goal position as a value: `openWorld(start, goal, karelAt(0, 0, Direction.WEST))`; the goal map then shows only walls and beepers, and a digit on Karel's goal cell counts the beepers under Karel, without a line `karel on n`. The record `KarelGoal` holds such a goal. Robots get their goals after Karel's: `openWorld(start, goal, karelAt(...), robotAt(...))`.

### Changed

- **Copy map** copies a complete call `openWorld(start, goal, karelAt(...), robotAt(...))` for the shown world instead of one text map: the goal map shows only walls and beepers, Karel's and the robots' positions follow as `karelAt` and `robotAt`.
- `README.md` shows goals only as `karelAt` and `robotAt`; goal maps with a Karel character, `karel on n` or `robot n at ...` lines still work.

## [1.6.1] – 2026-12-09

### Changed

- `src/FirstRobots.java` and the robot examples in `README.md` and in `Robot` import `openWorld` explicitly instead of `karel.Karel.*`: in a robot program a bare `moveForward();` without a robot is then an error in the IDE.

## [1.6.0] – 2026-12-09

### Added

- Goal positions of robots as values instead of text lines: `openWorld(start, goal, robotAt(9, 0, Direction.EAST), robotAt(9, 2, Direction.EAST))`; the first `robotAt` is the goal of robot 1, the second of robot 2, in the order the program creates the robots. The record `RobotGoal` holds such a goal.
- Test programs in `test/`, run headless by `test/run.sh` in CI.
- Map digits `0` (empty, like `.`) and `1` (one beeper, like `*`), so a map can count beepers with digits only.

### Changed

- Lines `robot 1 at (4, 0) facing east` after the goal map still work; a goal map with such lines together with `robotAt` values is an error.

## [1.5.0] – 2026-12-02

### Added

- Robots as objects: `new Robot(x, y, colour)` or `new Robot(x, y, direction, colour)` creates a robot in the open world; a program can create more than one, each with its own position, direction and colour (`java.awt.Color`). A robot has Karel's commands, conditions and sonar as instance methods, for example `robot1.moveForward()`, plus `getX()`, `getY()`, `getDirection()`, `getColor()` and `toString()`.
- The enum `Direction` with `EAST`, `NORTH`, `WEST`, `SOUTH`.
- Goal check for robots: a goal map names robots in lines after the map, `robot 1 at (4, 0) facing east`; Show goal draws them, Copy map writes them.
- `src/FirstRobots.java`: a starter with two robots.
- A map without Karel is a world for robots.

### Changed

- The step slider and Replay show the robots; Run again and an edit remove them, and the program creates them again.
- The engine prints with `IO.println` instead of `System.out.println`.
- Programs written for 1.4 run unchanged.
- Open Java Format 21.1.2 replaces Netflix jfmt as the formatter of the engine; `./format.sh --check` runs in CI.

## [1.4.1] – 2026-11-06

### Added

- **Run again** in the window: runs the program once more from the start of the last run or from the edited world, without leaving the window.

### Changed

- Edit: a right click still turns Karel on its cell and still moves it to an empty cell, keeping its direction; on beepers it now adds one, up to 9, and on a wall it removes the wall. Shift+click puts Karel on any free cell, also on beepers.
- Task texts of worlds 17 and 18: the lowest bit is “at the east end”, and task 18 refers to “Add One” by its task name.

### Fixed

- After an edit, the step slider and Replay no longer go back to the old world: the edited world is the new start.

## [1.4.0] – 2026-11-04

### Added

- Worlds `ADD_ONE` (task 17, a binary counter) and `BINARY_TO_PILE` (task 18, the binary number as a pile), random like the other corridor worlds.
- Edit mode in the window: with Edit ticked, a click cycles a cell through empty, beeper and wall, a right click puts Karel on the cell or turns it; Copy map puts the shown world on the clipboard as a text map for `openWorld(start, goal)`.

### Changed

- Engine formatted with Netflix jfmt 0.9.0; `./jfmt.sh --check` runs in CI.
- The task table lists tasks 17 and 18; the own-worlds section no longer names the version that introduced them, that is this changelog's job.

## [1.3.1] – 2026-10-28

Initial public release.

### Added

- Karel the Robot in one plain Java 25 file (Swing, no dependencies), for compact source files: `import static karel.Karel.*;`, `void main()`.
- Commands `moveForward`, `turnLeft`, `turnRight`, `turnAround`, `pickBeeper`, `dropBeeper`; conditions `frontIsClear`, `leftIsClear`, `rightIsClear`, `onBeeper`, `beeperAhead`; sonar `distanceToWall`, `distanceToBeeper`.
- 18 built-in worlds with start, goal and task text; random worlds (`-Dkarel.seed=<n>` fixes them); a cell holds any number of beepers.
- Own worlds from two text blocks: `openWorld(start, goal)`, or `openWorld(start)` without goal check.
- Window with step slider, speed slider, Show goal, status line, Replay; goal check at the end of the program; errors with a message that names the command and the reason.
- Developer mode: `-Dkarel.headless=true`, `-Dkarel.snapshot=<file.png>` (`-Dkarel.snapshotGoal`, `-Dkarel.snapshotEnd`).
- Requirements in `docs/requirements.md` with OpenFastTrace tags in the code; CI compiles with `-Werror`, runs the starter headless (also under a Turkish locale) and traces the requirements.
- `make_zip.ps1` builds the project students open, `Karel-v<version>.zip`.

[Unreleased]: https://github.com/koppor/karel-on-plain-java/compare/v1.7.0...HEAD
[1.7.0]: https://github.com/koppor/karel-on-plain-java/compare/v1.6.1...v1.7.0
[1.6.1]: https://github.com/koppor/karel-on-plain-java/compare/v1.6.0...v1.6.1
[1.6.0]: https://github.com/koppor/karel-on-plain-java/compare/v1.5.0...v1.6.0
[1.5.0]: https://github.com/koppor/karel-on-plain-java/compare/v1.4.1...v1.5.0
[1.4.1]: https://github.com/koppor/karel-on-plain-java/compare/v1.4.0...v1.4.1
[1.4.0]: https://github.com/koppor/karel-on-plain-java/compare/v1.3.1...v1.4.0
[1.3.1]: https://github.com/koppor/karel-on-plain-java/releases/tag/v1.3.1
