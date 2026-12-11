# Contributing to Karel

Developer notes for the engine, the worlds, the exercise ZIPs and the solutions. Users (students) read `README.md`; internal plans are in the local `PLAN.md` (not in the repository);
every release is in `CHANGELOG.md`. Rules for agent sessions: `AGENTS.md`.

## Files

| Path                         | Content                                                                                                                                                                                                                           | handed out                                  |
| ---------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------- |
| `src/karel/Karel.java`       | the engine, one file: worlds (text maps and generators), task texts (in `WorldMaps`), commands, conditions, sonar, window, goal check, headless mode, snapshots; version in the header                                            | yes (in the ZIP)                            |
| `src/karel/Robot.java`       | robots as objects (since 1.5.0): position, direction, colour, commands and conditions as instance methods; uses the world, window and history of `Karel.java`                                                                     | yes (in the ZIP)                            |
| `src/karel/RobotGoal.java`   | the goal position of a robot (since 1.6.0), created by `robotAt(x, y, direction)` and given to `openWorld(start, goal, robots...)`                                                                                                | yes (in the ZIP)                            |
| `src/karel/KarelGoal.java`   | the goal position of Karel (since 1.7.0), created by `karelAt(x, y, direction)` and given to `openWorld(start, goal, karel)`                                                                                                      | yes (in the ZIP)                            |
| `src/FirstRobots.java`       | the starter for robots: an own world without Karel, two robots                                                                                                                                                                    | yes (in the ZIP)                            |
| `src/FirstKarelProgram.java` | the starter file: three commands in `DEFUSE_ONE_BOMB`, the lists of commands, conditions and sonar as comments; students copy it per task                                                                                         | yes (in the ZIP)                            |
| `Karel-v1.3.1.zip`           | the complete IntelliJ project students open (`.idea/`, `Karel.iml`, `src/`), no top-level folder; the extracted folder has the ZIP's name                                                                                         | yes                                         |
| `intellij/`                  | template for the ZIP: `.idea/misc.xml` (JDK 25, language level 25), `modules.xml`, run configuration, `.iml` with source folder `src`; the name `KarelExercise01` in the template files is a placeholder replaced by the ZIP name | –                                           |
| `make_zip.ps1`               | builds `Karel-v<version>.zip` from `intellij/` + `src/`; run after every change of `src/`                                                                                                                                         | –                                           |
| `solutions/`                 | the private repository `karel-on-plain-java-solutions`, cloned into this folder (git-ignored here): one self-contained sample solution per world, same shape as a student file                                                    | never public; handed out after the exercise |
| `test/`                      | test programs of the engine, run headless by `test/run.sh`, which checks their output                                                                                                                                             | –                                           |
| `docs/requirements.md`       | requirements in OpenFastTrace format, see Tracing                                                                                                                                                                                 | –                                           |

## Build, test, release

- Compile: `javac -Xlint:all -d <classes> src/karel/*.java`
- Output: `IO.println` / `IO.print` (Java 25), not `System.out`, in the engine, the starters, the solutions and the docs. (JDK 25 or newer; compact source files need 25).
- Test a solution without window and delay: `java -Dkarel.headless=true [-Dkarel.seed=<n>] -cp <classes> solutions/<World>.java`
  prints the task text, the result and the final map. Run all solutions, random worlds with at least three seeds, before every release.
- Test the engine: `./test/run.sh [<classes>]` (default `out`) runs the programs in `test/` headless and checks that the output contains the expected result or error message;
  CI runs it, also under a Turkish locale (`JAVA_OPTS="-Duser.language=tr -Duser.country=TR"`). A new engine feature gets a test program and an `expect` line there.
- Version: `Karel.VERSION` and `Karel.RELEASE_DATE` plus the header comment, shown in the window title. Semantic versioning: major = commands
  change incompatibly, minor = new worlds or features, patch = fixes. A version that students have never changes; the next change bumps it.
- Release: bump version, `CHANGELOG.md` (Keep a Changelog), `make_zip.ps1` (ZIP name = `Karel-v<version>.zip`, the extracted folder has that name), publish the ZIP as a GitHub release asset (and on the course platform); the release notes are the CHANGELOG excerpt for that version in Keep-a-Changelog format (`### Added` / `### Changed` / `### Fixed`), not a one-line summary; students get the solutions only after the exercise.

## Worlds

- Text map: `.` or `0` empty, `*` or `1` one beeper, `2`–`9` that many beepers, `#` wall block, `> ^ < v` Karel facing east/north/west/south,
  `E N W S` Karel on a beeper; optional last line `karel on n` = n beepers under Karel. The run history and the goal check use the same text
  format, so every state must be expressible in it: at most 9 beepers on a cell other than Karel's.
- Data: `record WorldMaps(String text, String start, String goal)` (task text, start, goal); `WORLDS` maps a camelCase name to a `Supplier<WorldMaps>` (supplier, because a random world generates itself anew on every run). Students' own worlds go through `openWorld(start, goal)` and never touch the registry.
- A world taken from Fred Overflow's set gets a permalink to its definition in his `Problem.kt` (link to a commit, not to `master`) as a comment above `world(...)` or in the generator's doc comment; the project's own worlds carry no link. The class comment quotes his reuse conditions (issue 4 of his repository).
- Fixed world: `world(name, start, goal)` in the static block. Random world: a generator method like `lampions()` registered with
  `WORLDS.put`; use `RANDOM` (seeded by `-Dkarel.seed`). Add the enum constant in `World`, the task text as first argument of `world(...)` or of the generator's `WorldMaps`, a solution in
  `solutions/`, a `req` if the engine gains behaviour, and the task to `README.md` with its number.
- Task numbers: one block of ten per part, numbers already handed out never change. Exercise 01 = 1 to 6 (extras unnumbered), methods 10 to 12,
  advanced 13 to 16, algorithms 17 and 18, switch 19, arrays 20 to 22; robots as objects (Karel 1.5.0) start at 30.
- Task text: one or two sentences, imperative, "changes on every run" for random worlds; the slides use the same wording.

## Images for slides

`-Dkarel.snapshot=<file.png>` saves the start world and exits; `-Dkarel.snapshotGoal=true` adds the goal outline, `-Dkarel.snapshotEnd=true`
renders the goal state. The deck build uses seed 7; images live in `Vorlesungen\00Template\PowerPoint\deckbuild\img\karel`, window
screenshots come from `deckbuild\karel-tools\WindowShot.java` (needs a display).

## Tracing (OpenFastTrace)

`docs/requirements.md` lists features (`feat~…~1`) and requirements (`req~…~1`); a `// [impl->req~…~1]` comment covers every `req` at the
code that implements it. Check with [OpenFastTrace](https://github.com/itsallcode/openfasttrace), run through
[gg.cmd](https://github.com/eirikb/gg) in the repository root (downloads the tool, works on Windows, macOS and Linux, nothing to install):

```sh
./gg.cmd gh/itsallcode/openfasttrace trace docs src      (Windows: gg.cmd gh/itsallcode/openfasttrace trace docs src)
```

`ok` and exit code 0 mean full coverage. CI (`.github/workflows/ci.yaml`) runs the same command on every push through the gg GitHub Action (`eirikb/gg/action@main`, which passes the workflow token so tool lookups do not hit the API limit), after compiling the engine
with `-Xlint:all -Werror` and running the starter program headless; the solutions are not in the repository, so CI cannot run them. New engine behaviour: write the `req` first, then the code with its tag. Same tool and style as in SOFEN.

## Prose checks

The `prose` job of CI runs four checks on every push, set up after
[koppor-skills/prose-checks-ci](https://github.com/koppor/koppor-skills/blob/main/skills/documents/prose-checks-ci/SKILL.md):

- [markdownlint](https://github.com/DavidAnson/markdownlint): Markdown structure (`.markdownlint.yaml`: one sentence per line, so MD013 is off; `img`, `br`, `kbd` allowed as inline HTML; tables aligned: pad the cells so the pipes line up; a Markdown table formatter in the editor does it).
- [typos](https://github.com/crate-ci/typos): misspellings in prose, comments and identifiers (`.typos.toml`: `gg.cmd` and the templates excluded).
- [Vale](https://vale.sh) with the Microsoft and write-good packages (`.vale.ini`; project words in `.vale/styles/config/vocabularies/Karel/accept.txt`) on the prose files, not on `docs/requirements.md`: its findings never fail the job, they appear as annotations, on pull requests as review comments.
- [textlint](https://textlint.org) with `terminology` and `write-good` (`.textlintrc.json`): consistent terms ("repository", "Visual Studio Code"), wordiness.
- [heylogs](https://github.com/nbbrd/heylogs) checks that `CHANGELOG.md` follows Keep a Changelog (run through JBang).

Locally:

```sh
npm ci && npm run lint          # markdownlint and textlint, versions pinned in package.json
./gg.cmd gh/crate-ci/typos --format brief .
./gg.cmd gh/errata-ai/vale sync && ./gg.cmd gh/errata-ai/vale README.md CONTRIBUTING.md CHANGELOG.md
./gg.cmd jbang com.github.nbbrd.heylogs:heylogs-cli:0.19.1:bin check CHANGELOG.md
```

`package.json` exists only for these checks; the engine has no npm dependency. Dependabot updates the npm packages and the GitHub Actions weekly. `dependabot-automerge.yaml` turns on automatic merging (squash) for its pull requests, so they merge once `build` and `prose` pass. Vale is skipped for Dependabot: its token cannot write review comments.

Visual Studio Code users get both as recommended extensions (`.vscode/extensions.json`).

## Style

- Java: [Open Java Format](https://openjavaformat.dev) (one fixed style, the one of palantir-java-format: 4 spaces, lines up to 120 characters, a lambda stays on the line where it starts), `{` on the same line, braces also around one-line bodies. Identifiers and comments in English. The tool formats the engine: `./format.sh` formats the engine (`src/karel/*.java`), `./format.sh --check` is what CI runs (runnable jar from the GitHub release, version and checksum pinned in the script, needs Java 21 or newer). IntelliJ users can install the Open Java Format plugin from the JetBrains Marketplace. The starters and the sample solutions follow the same conventions by hand: a formatter would expand `import static karel.Karel.*;` into single imports, and that line is part of what students learn. Robot programs (`FirstRobots.java`, robot tasks) are the exception: they import each static method of `Karel` they use (`openWorld`, `robotAt`), so that a bare `moveForward();` without a robot does not compile.
- Doc comments as `///` Markdown doc comments (JEP 467), not `/** ... */`: backticks for code, fenced ```java blocks for examples. IntelliJ renders them in the quick documentation popup.
- Solutions follow the course rules: store a result in a variable, then use it (no nested calls); one method per idea; names are verbs.
- Locale: never call `toLowerCase()`/`toUpperCase()`/`String.format` without a locale; use `Locale.ROOT` (a Turkish student machine turned `FILL_THE_HOLES` into `fıll_the_holes`, 1.3.1). CI runs the starter with `-Duser.language=tr -Duser.country=TR`.
- The engine stays one file without dependencies, so that the ZIP is the whole project.
