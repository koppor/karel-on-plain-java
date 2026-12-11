// SPDX-License-Identifier: MIT
package karel;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.StackWalker.Option;
import java.lang.StackWalker.StackFrame;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/// Karel the Robot for PROG1 (THU), plain Java 25 with Swing, no libraries.
///
/// Version 1.7.0 (2026-12-11). Semantic versioning: major = commands change
/// incompatibly, minor = new worlds or features, patch = fixes.
///
/// Usage in a compact source file next to the folder `karel`:
///
/// ```java
/// import static karel.Karel.*;
///
/// void main() {
///     openWorld(World.DEFUSE_ONE_BOMB);
///     moveForward();
/// }
/// ```
///
/// Commands and conditions follow Karel by Fred Overflow
/// (https://github.com/fredoverflow/karel); eleven worlds are modelled on his
/// problems, each with a permalink to its source in `Problem.kt` at the world.
/// Karel the Robot was invented by Richard Pattis (Stanford, 1981); Fred
/// Overflow has no affiliation with this project. His conditions for reuse
/// (https://github.com/fredoverflow/karel/issues/4#issuecomment-1110291077):
/// keep his software free, credit Pattis as the inventor, do not publish
/// solutions to the majority of the puzzles. Worlds are text maps: `.` or `0`
/// empty, `*` or `1` one beeper, `2`–`9` that many beepers (`0` and `1` since
/// 1.6.0), `#` wall block, `> ^ < v` Karel
/// facing east/north/west/south, `E N W S` Karel on a beeper. An optional last
/// line `karel on n` puts n beepers under Karel (n > 1).
///
/// Every world carries a short task text (`WorldMaps.text`), shown under the
/// world in the window and printed to the console when the world opens, so a
/// task is understandable without the slides (OK 2026-10-27).
///
/// Developer mode: `-Dkarel.headless=true` runs without window and delay and
/// prints the result and the final map. `-Dkarel.snapshot=world.png` (with
/// `-Dkarel.snapshotGoal=true`) saves the start world as an image and exits;
/// `-Dkarel.snapshotEnd=true` saves the goal state instead.
///
/// Since 1.5.0 a program can also create robots as objects, each with its own
/// position, direction and colour (class `Robot`, e.g.
/// `Robot robot1 = new Robot(0, 0, Color.RED);`); a world for robots only may
/// have no Karel in its map. The goal positions of the robots are given to
/// `openWorld` (since 1.6.0), robot 1 first:
///
/// ```java
/// openWorld(start, goal,
///         robotAt(9, 0, Direction.EAST),   // robot 1
///         robotAt(9, 2, Direction.EAST));  // robot 2
/// ```
///
/// A goal map can name them in extra lines after the map instead, e.g.
/// `robot 1 at (3, 0) facing east`.
public final class Karel {

    // [impl->req~dev.version~1]
    public static final String VERSION = "1.7.0";
    public static final String RELEASE_DATE = "2026-12-11";

    /// Thrown when Karel cannot carry out a command.
    // [impl->req~cmd.error-message~1]
    public static final class KarelException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        KarelException(String message) {
            super(message);
        }
    }

    static final String[] DIRECTIONS = {"east", "north", "west", "south"};
    static final int[] DX = {1, 0, -1, 0};
    static final int[] DY = {0, -1, 0, 1};

    // [impl->req~world.task-text~1]
    /// A world: its task text (one or two sentences, shown under the world and
    /// in the console), the start map and the goal map; `goal` may be null for
    /// an own world without goal check.
    public record WorldMaps(String text, String start, String goal) {}

    /// Built-in worlds by camelCase name; a supplier, because random worlds are
    /// generated anew on every run.
    private static final Map<String, Supplier<WorldMaps>> WORLDS = new LinkedHashMap<>();

    static {
        // name, start map, goal map
        // after Fred Overflow's obtainArtifact:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L106
        world(
                "obtainArtifact",
                "The artifact lies behind the pillar. Fetch it and bring it back to where Karel started.",
                """
                ..........
                ..........
                ..........
                ..........
                ..........
                ....*.....
                ....#.....
                ....#.....
                ....^.....
                ..........
                """,
                """
                ..........
                ..........
                ..........
                ..........
                ..........
                ..........
                ....#.....
                ....#.....
                ....E.....
                ..........
                """);
        // after Fred Overflow's defuseOneBomb:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L123
        world("defuseOneBomb", "A bomb lies at the other wall. Pick it up and carry it back to the start.", """
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            >........*
            """, """
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            >.........
            """);
        // after Fred Overflow's climbTheStairs:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L178
        world("climbTheStairs", "Climb the stairs to the top. Karel ends on the top step, facing east.", """
            ..........
            ..........
            ..........
            ..........
            .......#..
            ......##..
            .....###..
            ....####..
            ...#####..
            >.######..
            """, """
            ..........
            ..........
            ..........
            .......>..
            .......#..
            ......##..
            .....###..
            ....####..
            ...#####..
            ..######..
            """);
        // after Fred Overflow's fillTheHoles:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L194
        world("fillTheHoles", "Drop one beeper into each of the four holes, then walk on.", """
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            .>........
            ##.#.#.#.#
            """, """
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            .........>
            ##*#*#*#*#
            """);
        // after Fred Overflow's mowTheLawn:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L227
        world("mowTheLawn", "Pick up all 36 beepers, row by row, like mowing a lawn.", """
            ..........
            ..........
            ..******..
            ..******..
            ..******..
            ..******..
            ..******..
            .>******..
            ..........
            ..........
            """, """
            ..........
            ..........
            .<........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            """);
        // after Fred Overflow's defuseTwoBombs:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L140
        world("defuseTwoBombs", "Two bombs, one at each wall. Defuse both: call defuseOneBomb twice.", """
            *.........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            >........*
            """, """
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ^.........
            """);
        // after Fred Overflow's practiceHomeRun:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L158
        world("practiceHomeRun", "Pick up the beepers in all four corners and return home.", """
            *........*
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            E........*
            """, """
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            ..........
            >.........
            """);
        // after Fred Overflow's saveTheFlower:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L210
        world(
                "saveTheFlower",
                "Carry the flower to the top of the mountain and climb down on the other side.",
                """
                ..........
                ..........
                .....#....
                .....#....
                ....###...
                ....###...
                ...#####..
                ...#####..
                ..#######.
                >*#######.
                """,
                """
                ..........
                .....*....
                .....#....
                .....#....
                ....###...
                ....###...
                ...#####..
                ...#####..
                ..#######.
                ..#######>
                """);
        // after Fred Overflow's stealOlympicFire:
        // https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L324
        world("stealOlympicFire", "Climb the stairs, take the fire, and jump down on the far side.", """
            ..........
            ..........
            ..........
            .......*..
            .......#..
            ......##..
            .....###..
            ....####..
            ...#####..
            >.######..
            """, """
            ..........
            ..........
            ..........
            ..........
            .......#..
            ......##..
            .....###..
            ....####..
            ...#####..
            ..######.>
            """);
        // random worlds: new variant on every run, fixed with -Dkarel.seed=...
        WORLDS.put("hangTheLampions", Karel::lampions);
        WORLDS.put("walkTheLabyrinth", Karel::labyrinth);
        WORLDS.put("findTheCenter", Karel::center);
        WORLDS.put("carryTheHarvest", Karel::harvest);
        WORLDS.put("copyTheTower", Karel::tower);
        WORLDS.put("fetchTheBeeper", Karel::fetch);
        world(
                "buildTheStaircase",
                "Build stacks of 1, 2, 3, ... 9 beepers on the nine cells ahead and stop on the last one.",
                """
                ##########
                >.........
                ##########
                """,
                """
                ##########
                .12345678>
                ##########
                karel on 9
                """);
        WORLDS.put("collectTheStacks", Karel::stacks);
        WORLDS.put("fenceTheField", Karel::fence);
        WORLDS.put("addOne", Karel::addOne);
        WORLDS.put("binaryToPile", Karel::binaryToPile);
    }

    private static void world(String name, String text, String start, String goal) {
        WORLDS.put(name, () -> new WorldMaps(text, start, goal));
    }

    // [impl->req~world.random~1]
    private static final Random RANDOM =
            Long.getLong("karel.seed") == null ? new Random() : new Random(Long.getLong("karel.seed"));

    /// Ten lampions on the floor, ceiling hanging down to a random depth in each column.
    /// After Fred Overflow's hangTheLampions:
    /// https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L372
    private static WorldMaps lampions() {
        char[][] start = grid(10, 10, '.');
        char[][] goal = grid(10, 10, '.');
        for (int col = 0; col < 10; col++) {
            int ceiling = 1 + RANDOM.nextInt(6);
            for (int row = 0; row < ceiling; row++) {
                start[row][col] = '#';
                goal[row][col] = '#';
            }
            start[9][col] = '*';
            goal[ceiling][col] = '*';
        }
        start[9][0] = 'E';
        goal[9][9] = '>';
        return new WorldMaps(
                "Ten lampions lie on the floor. Hang each one directly under the ceiling; the heights differ on every"
                        + " run.",
                map(start),
                map(goal));
    }

    /// One winding corridor without crossings or dead ends, beeper at its end.
    /// After Fred Overflow's walkTheLabyrinth:
    /// https://github.com/fredoverflow/karel/blob/9cb021de0a4d778346b54cdfac68bd46ab4dadde/src/main/kotlin/logic/Problem.kt#L358
    private static WorldMaps labyrinth() {
        List<int[]> path = new ArrayList<>();
        while (path.size() < 30) {
            path.clear();
            boolean[][] used = new boolean[10][10];
            int[] first = {RANDOM.nextInt(10), RANDOM.nextInt(10)};
            path.add(first);
            used[first[0]][first[1]] = true;
            grow(path, used, 30, new int[] {20000});
        }
        char[][] start = grid(10, 10, '#');
        char[][] goal = grid(10, 10, '#');
        for (int[] cell : path) {
            start[cell[1]][cell[0]] = '.';
            goal[cell[1]][cell[0]] = '.';
        }
        int[] first = path.get(0);
        int[] last = path.get(path.size() - 1);
        start[last[1]][last[0]] = '*';
        start[first[1]][first[0]] = ">^<v".charAt(direction(first, path.get(1)));
        goal[last[1]][last[0]] = ">^<v".charAt(direction(path.get(path.size() - 2), last));
        return new WorldMaps(
                "Follow the corridor to its end and pick up the diamond. The corridor is new on every run.",
                map(start),
                map(goal));
    }

    /// A corridor of odd random length; Karel starts at its left end and should
    /// drop a beeper in the middle.
    private static WorldMaps center() {
        int length = 7 + 2 * RANDOM.nextInt(4);
        char[][] start = grid(length, 3, '#');
        char[][] goal = grid(length, 3, '#');
        Arrays.fill(start[1], '.');
        Arrays.fill(goal[1], '.');
        start[1][0] = '>';
        goal[1][(length - 1) / 2] = 'E';
        return new WorldMaps(
                "Find the middle of the corridor and drop a beeper there. The length is odd and changes on every run.",
                map(start),
                map(goal));
    }

    /// A random number of beepers along a row; all of them should end up on the
    /// cell at the east wall.
    private static WorldMaps harvest() {
        char[][] start = grid(10, 3, '#');
        char[][] goal = grid(10, 3, '#');
        Arrays.fill(start[1], '.');
        Arrays.fill(goal[1], '.');
        int count = 0;
        for (int col = 1; col < 9; col++) {
            if (RANDOM.nextInt(3) > 0) {
                start[1][col] = '*';
                count++;
            }
        }
        if (count == 0) {
            start[1][4] = '*';
            count = 1;
        }
        start[1][0] = '>';
        goal[1][9] = '>';
        return new WorldMaps(
                "Collect all beepers on the way to the east wall and drop them there as one stack. Their number"
                        + " changes on every run.",
                map(start),
                map(goal) + "karel on " + count + "\n");
    }

    /// A tower of 2 to 9 beepers under Karel; a tower of the same height should
    /// stand at the east wall.
    private static WorldMaps tower() {
        int height = 2 + RANDOM.nextInt(8);
        char[][] start = grid(10, 3, '#');
        char[][] goal = grid(10, 3, '#');
        Arrays.fill(start[1], '.');
        Arrays.fill(goal[1], '.');
        start[1][0] = '>';
        goal[1][0] = (char) ('0' + height);
        goal[1][9] = '>';
        String under = "karel on " + height + "\n";
        return new WorldMaps(
                "Karel stands on a tower of beepers. Build a tower of the same height at the east wall; the first"
                        + " tower stays.",
                map(start) + under,
                map(goal) + under);
    }

    /// One beeper at a random distance; Karel brings it back to the start (and
    /// faces west afterwards).
    private static WorldMaps fetch() {
        char[][] start = grid(10, 3, '#');
        char[][] goal = grid(10, 3, '#');
        Arrays.fill(start[1], '.');
        Arrays.fill(goal[1], '.');
        start[1][0] = '>';
        start[1][3 + RANDOM.nextInt(6)] = '*';
        goal[1][0] = 'W';
        return new WorldMaps(
                "One beeper lies ahead at an unknown distance. Bring it back to the start; Karel ends facing west.",
                map(start),
                map(goal));
    }

    /// Three stacks of 1 to 3 beepers at random places; all beepers end as one
    /// stack at the east wall.
    private static WorldMaps stacks() {
        char[][] start = grid(10, 3, '#');
        char[][] goal = grid(10, 3, '#');
        Arrays.fill(start[1], '.');
        Arrays.fill(goal[1], '.');
        int sum = 0;
        List<Integer> cols = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7, 8));
        Collections.shuffle(cols, RANDOM);
        for (int k = 0; k < 3; k++) {
            int n = 1 + RANDOM.nextInt(3);
            start[1][cols.get(k)] = (char) ('0' + n);
            sum += n;
        }
        start[1][0] = '>';
        goal[1][9] = '>';
        return new WorldMaps(
                "Three stacks of beepers lie in the corridor. Collect all of them and drop the total as one stack at"
                        + " the east wall.",
                map(start),
                map(goal) + "karel on " + sum + "\n");
    }

    /// A square field of random size; Karel puts a beeper on every border cell
    /// and returns to the corner.
    private static WorldMaps fence() {
        int size = 5 + RANDOM.nextInt(5);
        char[][] start = grid(size + 2, size + 2, '#');
        char[][] goal = grid(size + 2, size + 2, '#');
        for (int row = 1; row <= size; row++) {
            for (int col = 1; col <= size; col++) {
                start[row][col] = '.';
                boolean border = row == 1 || row == size || col == 1 || col == size;
                goal[row][col] = border ? '*' : '.';
            }
        }
        start[size][1] = '>';
        goal[size][1] = 'E';
        return new WorldMaps(
                "Put a beeper on every border cell of the square field and return to the corner, facing east. The size"
                        + " changes on every run.",
                map(start),
                map(goal));
    }

    /// Depth-first search for a path whose cells touch only their predecessor and successor.
    private static boolean grow(List<int[]> path, boolean[][] used, int length, int[] budget) {
        if (path.size() >= length) {
            return true;
        }
        if (--budget[0] < 0) {
            return false;
        }
        int[] cell = path.get(path.size() - 1);
        List<Integer> dirs = new ArrayList<>(List.of(0, 1, 2, 3));
        Collections.shuffle(dirs, RANDOM);
        for (int d : dirs) {
            int nx = cell[0] + DX[d];
            int ny = cell[1] + DY[d];
            if (nx < 0 || ny < 0 || nx >= 10 || ny >= 10 || used[nx][ny] || touchesPath(nx, ny, cell, used)) {
                continue;
            }
            used[nx][ny] = true;
            path.add(new int[] {nx, ny});
            if (grow(path, used, length, budget)) {
                return true;
            }
            path.remove(path.size() - 1);
            used[nx][ny] = false;
        }
        return false;
    }

    private static boolean touchesPath(int x, int y, int[] from, boolean[][] used) {
        for (int d = 0; d < 4; d++) {
            int nx = x + DX[d];
            int ny = y + DY[d];
            boolean isFrom = nx == from[0] && ny == from[1];
            if (nx >= 0 && ny >= 0 && nx < 10 && ny < 10 && used[nx][ny] && !isFrom) {
                return true;
            }
        }
        return false;
    }

    private static int direction(int[] from, int[] to) {
        for (int d = 0; d < 4; d++) {
            if (from[0] + DX[d] == to[0] && from[1] + DY[d] == to[1]) {
                return d;
            }
        }
        throw new IllegalArgumentException("cells are not neighbours");
    }

    /// A binary number of eight bits in a corridor: a beeper is a 1, the lowest
    /// bit at the east end; Karel east of it, facing west.
    private static char[][] binaryRow(int n) {
        char[][] cells = grid(10, 3, '#');
        Arrays.fill(cells[1], '.');
        for (int bit = 0; bit < 8; bit++) {
            if ((n >> bit & 1) == 1) {
                cells[1][8 - bit] = '*';
            }
        }
        cells[1][9] = '<';
        return cells;
    }

    /// Task 17: a random number; the goal is the number plus one, Karel on the
    /// bit it changed last (255 + 1 carries into the cell west of the highest bit).
    private static WorldMaps addOne() {
        int n = RANDOM.nextInt(256);
        char[][] goal = grid(10, 3, '#');
        Arrays.fill(goal[1], '.');
        for (int bit = 0; bit < 9; bit++) {
            if ((n + 1 >> bit & 1) == 1) {
                goal[1][8 - bit] = '*';
            }
        }
        int changed = Integer.numberOfTrailingZeros(~n); // the lowest 0 of n becomes the 1
        goal[1][8 - changed] = 'W';
        return new WorldMaps(
                "The row is a binary number: a beeper is a 1, an empty cell a 0, the lowest bit at the east end. Add 1"
                        + " to the number; Karel ends on the bit it changed last, facing west. The number changes on"
                        + " every run.",
                map(binaryRow(n)),
                map(goal));
    }

    /// Task 18: the same row; the goal is a pile of that many beepers on Karel's
    /// start cell, the bits untouched.
    private static WorldMaps binaryToPile() {
        int n = 1 + RANDOM.nextInt(255);
        char[][] goal = binaryRow(n);
        goal[1][9] = 'E';
        return new WorldMaps(
                "The row is a binary number as in “Add One”. Read it and build a pile with that many beepers on the"
                        + " cell where Karel starts; the bits stay as they are. Karel ends on the pile, facing east."
                        + " The number changes on every run.",
                map(binaryRow(n)),
                map(goal) + "karel on " + n + "\n");
    }

    private static char[][] grid(int width, int height, char fill) {
        char[][] cells = new char[height][width];
        for (char[] row : cells) {
            Arrays.fill(row, fill);
        }
        return cells;
    }

    private static String map(char[][] cells) {
        StringBuilder sb = new StringBuilder();
        for (char[] row : cells) {
            sb.append(row).append('\n');
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ state

    /// One world state: blocks, beepers, Karel.
    static final class State {
        final int width;
        final int height;
        final boolean[][] block;

        /// Number of beepers on each cell.
        final int[][] beepers;

        int x;
        int y;
        int dir;

        /// Goal positions of the robots (goal maps): robot number from 1 to its
        /// goal. Filled from the lines `robot n at (x, y) facing d` of the map or,
        /// since 1.6.0, from the `RobotGoal` values given to `openWorld`.
        // [impl->req~robot.goal~2]
        final Map<Integer, RobotGoal> robots = new TreeMap<>();

        // [impl->req~world.text-map~2]
        State(String map) {
            String[] rows = map.strip().split("\\R");
            int underKarel = 0;
            // trailing lines: "karel on n" and, since 1.5.0, "robot n at (x, y) facing d"
            while (rows.length > 1) {
                String last = rows[rows.length - 1].strip();
                Matcher m = ROBOT_LINE.matcher(last);
                if (last.startsWith("karel on ")) {
                    underKarel = Integer.parseInt(last.substring("karel on ".length()));
                } else if (m.matches()) {
                    robots.put(
                            Integer.parseInt(m.group(1)),
                            new RobotGoal(
                                    Integer.parseInt(m.group(2)),
                                    Integer.parseInt(m.group(3)),
                                    Direction.values()[Arrays.asList(DIRECTIONS).indexOf(m.group(4))]));
                } else {
                    break;
                }
                rows = Arrays.copyOf(rows, rows.length - 1);
            }
            height = rows.length;
            width = rows[0].strip().length();
            block = new boolean[width][height];
            beepers = new int[width][height];
            boolean found = false;
            for (int row = 0; row < height; row++) {
                String line = rows[row].strip();
                if (line.length() != width) {
                    throw new KarelException("map row "
                            + (row + 1)
                            + " has "
                            + line.length()
                            + " characters, the first row has "
                            + width);
                }
                for (int col = 0; col < width; col++) {
                    char c = line.charAt(col);
                    block[col][row] = c == '#';
                    if (c == '*' || "ENWS".indexOf(c) >= 0) {
                        beepers[col][row] = 1;
                    } else if (c >= '0' && c <= '9') { // `0` empty and `1` one beeper, like `.` and `*`
                        beepers[col][row] = c - '0';
                    }
                    int d = Math.max(">^<v".indexOf(c), "ENWS".indexOf(c));
                    if (d >= 0) {
                        x = col;
                        y = row;
                        dir = d;
                        found = true;
                    }
                }
            }
            if (underKarel > 0 && found) {
                beepers[x][y] = underKarel;
            }
            // [impl->req~robot.world-without-karel~1]
            if (!found) {
                if (underKarel > 0) {
                    throw new KarelException(
                            "\"karel on\" needs a Karel in the map: one of > ^ < v (or E N W S on a beeper)");
                }
                x = -1; // a world for robots only
                y = -1;
            }
        }

        /// False for a world with robots only.
        boolean hasKarel() {
            return x >= 0;
        }

        boolean isFree(int cx, int cy) {
            return cx >= 0 && cy >= 0 && cx < width && cy < height && !block[cx][cy];
        }

        String toMap() {
            StringBuilder sb = new StringBuilder();
            for (int row = 0; row < height; row++) {
                for (int col = 0; col < width; col++) {
                    int n = beepers[col][row];
                    char c = block[col][row] ? '#' : n == 0 ? '.' : n == 1 ? '*' : (char) ('0' + Math.min(n, 9));
                    if (col == x && row == y) {
                        c = (n > 0 ? "ENWS" : ">^<v").charAt(dir);
                    }
                    sb.append(c);
                }
                sb.append('\n');
            }
            if (hasKarel() && beepers[x][y] > 1) {
                sb.append("karel on ").append(beepers[x][y]).append('\n');
            }
            return sb.toString();
        }
    }

    /// A robot line of a map, as printed by `Robot.toString`: `robot 1 (red) at
    /// (3, 0) facing east`; the colour is optional.
    private static final Pattern ROBOT_LINE =
            Pattern.compile("robot (\\d+)(?: \\([^)]*\\))? at \\((\\d+), (\\d+)\\) facing (east|north|west|south)");

    static final Object LOCK = new Object();
    // [impl->req~dev.headless~1]
    private static final boolean HEADLESS = Boolean.getBoolean("karel.headless");
    private static State state;
    private static State goal;
    private static String worldName;
    private static String taskText = "";
    private static int steps;
    private static volatile int delay = 300;
    private static volatile Throwable error;
    private static JPanel panel;
    private static JLabel status;
    private static JCheckBox showGoal;
    private static JCheckBox edit;
    private static JButton replay;
    private static JButton runAgain;
    private static JSlider stepSlider;
    private static JLabel stepLabel;

    /// True while the program itself moves the step slider (not the user).
    private static boolean sliderUpdate;

    /// All states of the run, for Replay and the step slider.
    private static final List<Snapshot> HISTORY = new ArrayList<>();

    /// One recorded state: the text map (blocks, beepers, Karel) and the
    /// robots as `x, y, direction` triples in creation order.
    // [impl->req~robot.history~1]
    private record Snapshot(String map, int[] robots) {}

    /// The robots created by the program, in creation order (since 1.5.0).
    static final List<Robot> ROBOTS = new ArrayList<>();

    /// The robots as shown in the window: `x, y, direction` triples, as in `Snapshot`.
    private static int[] shownRobots = new int[0];

    private static String finalMessage;
    private static Color finalColor;

    /// Largest stack in Edit: a text map holds one digit per cell.
    private static final int MAX_EDIT_STACK = 9;

    /// The class of the running program, for Run again.
    private static Class<?> programClass;

    /// True from `openWorld` to the end of the program.
    private static volatile boolean running;

    /// Set by Run again: `openWorld` then starts from this map, not from the
    /// program's world.
    private static volatile String restartMap;

    private Karel() {}

    // ------------------------------------------------------------------ world

    /// All worlds; in IntelliJ, `World.` followed by Ctrl+Space lists them.
    public enum World {
        OBTAIN_ARTIFACT,
        DEFUSE_ONE_BOMB,
        CLIMB_THE_STAIRS,
        FILL_THE_HOLES,
        MOW_THE_LAWN,
        DEFUSE_TWO_BOMBS,
        PRACTICE_HOME_RUN,
        SAVE_THE_FLOWER,
        STEAL_OLYMPIC_FIRE,
        HANG_THE_LAMPIONS,
        WALK_THE_LABYRINTH,
        FIND_THE_CENTER,
        CARRY_THE_HARVEST,
        COPY_THE_TOWER,
        FETCH_THE_BEEPER,
        BUILD_THE_STAIRCASE,
        COLLECT_THE_STACKS,
        FENCE_THE_FIELD,
        ADD_ONE,
        BINARY_TO_PILE;

        /// Name in camelCase, e.g. `obtainArtifact`: key of the map and window title.
        String camelCase() {
            String[] words = name().toLowerCase(Locale.ROOT)
                    .split("_"); // Locale.ROOT: in Turkish, "I".toLowerCase() is a dotless ı
            StringBuilder sb = new StringBuilder(words[0]);
            for (int i = 1; i < words.length; i++) {
                sb.append(Character.toUpperCase(words[i].charAt(0))).append(words[i].substring(1));
            }
            return sb.toString();
        }
    }

    /// Opens a built-in world, e.g. `openWorld(World.DEFUSE_ONE_BOMB)`.
    public static void openWorld(World world) {
        WorldMaps maps = WORLDS.get(world.camelCase()).get();
        open("World." + world.name(), maps);
    }

    /// Opens an own world from two text maps (start and goal), e.g. written as
    /// text blocks in the program:
    ///
    /// ```java
    /// openWorld("""
    ///         .....
    ///         >..*.
    ///         """, """
    ///         .....
    ///         ...E.
    ///         """);
    /// ```
    ///
    /// Same characters as the built-in worlds: `.` or `0` empty, `*` or `1` one
    /// beeper, `2`-`9` that many, `#` wall, `> ^ < v` Karel, `E N W S` Karel on a
    /// beeper.
    // [impl->req~world.own~1]
    public static void openWorld(String start, String goal) {
        open("own world", new WorldMaps("Own world: reach the goal shown by Show goal", start, goal));
    }

    /// Opens an own world like `openWorld(start, goal)` and names the goal
    /// positions of the robots (since 1.6.0): the first value is the goal of
    /// robot 1, the second of robot 2, and so on, numbered in the order the
    /// program creates the robots. A robot without a goal may end anywhere.
    ///
    /// ```java
    /// openWorld(start, goal,
    ///         robotAt(9, 0, Direction.EAST),   // robot 1
    ///         robotAt(9, 2, Direction.EAST),   // robot 2
    ///         robotAt(9, 1, Direction.EAST));  // robot 3
    /// ```
    ///
    /// Same as the lines `robot 1 at (9, 0) facing east` and so on after the
    /// goal map; a goal map that already has such lines is an error.
    // [impl->req~robot.goal-typed~1]
    public static void openWorld(String start, String goal, RobotGoal... robots) {
        open("own world", new WorldMaps("Own world: reach the goal shown by Show goal", start, goal), robots);
    }

    /// The goal position of a robot for `openWorld(start, goal, robots...)`,
    /// e.g. `robotAt(9, 0, Direction.EAST)`: column 9, row 0, facing east.
    // [impl->req~robot.goal-typed~1]
    public static RobotGoal robotAt(int x, int y, Direction direction) {
        return new RobotGoal(x, y, direction);
    }

    /// Opens an own world like `openWorld(start, goal)` and names the goal
    /// position of Karel as a value (since 1.7.0) instead of a Karel character in
    /// the goal map. The goal map then shows only walls and beepers; a digit on
    /// Karel's goal cell is the number of beepers under Karel, so no line
    /// `karel on n` is needed:
    ///
    /// ```java
    /// openWorld("""
    ///         >....
    ///         """, """
    ///         54321
    ///         """, karelAt(0, 0, Direction.WEST));
    /// ```
    ///
    /// A goal map that already has a Karel (`> ^ < v`, `E N W S`) is an error.
    /// Robots created by the program get their goals after Karel's, as in
    /// `openWorld(start, goal, robots...)`.
    // [impl->req~karel.goal-typed~1]
    public static void openWorld(String start, String goal, KarelGoal karel, RobotGoal... robots) {
        if (karel == null) {
            throw new KarelException("Karel's goal is null; use karelAt(x, y, direction)");
        }
        open("own world", new WorldMaps("Own world: reach the goal shown by Show goal", start, goal), robots, karel);
    }

    /// The goal position of Karel for `openWorld(start, goal, karel)`, e.g.
    /// `karelAt(0, 0, Direction.WEST)`: column 0, row 0, facing west.
    // [impl->req~karel.goal-typed~1]
    public static KarelGoal karelAt(int x, int y, Direction direction) {
        return new KarelGoal(x, y, direction);
    }

    /// Puts Karel's goal given to `openWorld` into the goal state; the goal map
    /// itself must not have a Karel.
    // [impl->req~karel.goal-typed~1]
    private static void addKarelGoal(KarelGoal karel) {
        if (karel == null) {
            return;
        }
        if (goal.hasKarel()) {
            throw new KarelException("the goal map already has a Karel;"
                    + " give Karel's goal either in the map or as karelAt(...), not both");
        }
        if (!goal.isFree(karel.x(), karel.y())) {
            throw new KarelException(
                    "Karel's goal (" + karel.x() + ", " + karel.y() + ") is outside the map or on a wall");
        }
        goal.x = karel.x();
        goal.y = karel.y();
        goal.dir = karel.direction().ordinal();
    }

    /// Puts the robot goals given to `openWorld` into the goal state, robot 1
    /// first; the goal map itself must not name robots.
    // [impl->req~robot.goal-typed~1]
    private static void addRobotGoals(RobotGoal[] robots) {
        if (robots == null || robots.length == 0) {
            return;
        }
        if (goal == null) {
            throw new KarelException("robot goals need a goal map: openWorld(start, goal, robotAt(...))");
        }
        if (!goal.robots.isEmpty()) {
            throw new KarelException("the goal map already names robots in \"robot n at ...\" lines;"
                    + " give the robot goals either as lines or as robotAt(...), not both");
        }
        for (int i = 0; i < robots.length; i++) {
            if (robots[i] == null) {
                throw new KarelException("robot goal " + (i + 1) + " is null; use robotAt(x, y, direction)");
            }
            goal.robots.put(i + 1, robots[i]);
        }
    }

    /// Opens an own world without a goal: the program just runs, the end state is shown.
    public static void openWorld(String start) {
        open("own world", new WorldMaps("Own world without goal", start, null));
    }

    private static void open(String name, WorldMaps maps) {
        open(name, maps, new RobotGoal[0]);
    }

    private static void open(String name, WorldMaps maps, RobotGoal[] robots) {
        open(name, maps, robots, null);
    }

    // [impl->req~world.open-once~1]
    private static void open(String name, WorldMaps maps, RobotGoal[] robots, KarelGoal karel) {
        if (restartMap != null) {
            restart();
            return;
        }
        if (state != null) {
            throw new KarelException("openWorld can only be called once per run");
        }
        programClass = StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE)
                .walk(frames -> frames.map(StackFrame::getDeclaringClass)
                        .filter(c -> c != Karel.class)
                        .findFirst()
                        .orElse(null));
        worldName = name;
        taskText = maps.text();
        IO.println(worldName + ": " + taskText);
        state = new State(maps.start());
        goal = maps.goal() == null ? null : new State(maps.goal());
        if (goal != null && (goal.width != state.width || goal.height != state.height)) {
            throw new KarelException("start and goal maps must have the same size");
        }
        addRobotGoals(robots);
        addKarelGoal(karel);
        HISTORY.add(snapshot());
        String snapshot = System.getProperty("karel.snapshot");
        if (snapshot != null) {
            if (Boolean.getBoolean("karel.snapshotEnd") && goal != null) {
                state = goal;
            }
            saveSnapshot(snapshot, Boolean.getBoolean("karel.snapshotGoal"));
            System.exit(0);
        }
        if (!HEADLESS) {
            try {
                SwingUtilities.invokeAndWait(Karel::createWindow);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
            pause();
        }
        watchProgram();
    }

    /// Reports errors of the program and checks the goal when it ends.
    private static void watchProgram() {
        running = true;
        Thread program = Thread.currentThread();
        program.setUncaughtExceptionHandler((thread, e) -> {
            error = e;
            e.printStackTrace();
        });
        new Thread(() -> finish(program)).start();
    }

    /// `openWorld` during Run again: the world in the window stays, the program
    /// starts from `restartMap`.
    // [impl->req~window.run-again~1]
    private static void restart() {
        int last;
        synchronized (LOCK) {
            state = new State(restartMap);
            restartMap = null;
            ROBOTS.clear();
            shownRobots = new int[0];
            HISTORY.clear();
            HISTORY.add(snapshot());
            last = 0;
            steps = 0;
            error = null;
        }
        showStep(last, last);
        updateStatus("Step 0", Color.BLACK);
        pause();
        watchProgram();
    }

    /// Runs `main` of the program again, from the start of the current run or
    /// from the edited world.
    // [impl->req~window.run-again~1]
    private static void runAgain() {
        synchronized (LOCK) {
            restartMap = HISTORY.get(0).map();
        }
        replay.setEnabled(false);
        stepSlider.setEnabled(false);
        runAgain.setEnabled(false);
        new Thread(() -> {
                    try {
                        invokeMain();
                    } catch (InvocationTargetException e) {
                        if (e.getCause() instanceof RuntimeException cause) {
                            throw cause;
                        }
                        if (e.getCause() instanceof Error cause) {
                            throw cause;
                        }
                        throw new IllegalStateException(e.getCause());
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException(e);
                    }
                })
                .start();
    }

    private static void invokeMain() throws ReflectiveOperationException {
        Method main;
        try {
            main = programClass.getDeclaredMethod("main");
        } catch (NoSuchMethodException e) {
            main = programClass.getDeclaredMethod("main", String[].class);
        }
        main.setAccessible(true);
        Object target = null;
        if (!Modifier.isStatic(main.getModifiers())) {
            Constructor<?> constructor = programClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            target = constructor.newInstance();
        }
        if (main.getParameterCount() == 0) {
            main.invoke(target);
        } else {
            main.invoke(target, (Object) new String[0]);
        }
    }

    // ------------------------------------------------------------------ commands

    /// Karel moves one cell forward.
    // [impl->req~cmd.move-forward~1]
    public static void moveForward() {
        synchronized (LOCK) {
            State s = karel();
            int nx = s.x + DX[s.dir];
            int ny = s.y + DY[s.dir];
            if (!s.isFree(nx, ny)) {
                throw new KarelException("Karel cannot move forward: wall ahead");
            }
            s.x = nx;
            s.y = ny;
        }
        step();
    }

    /// Karel turns 90 degrees counterclockwise.
    // [impl->req~cmd.turn~1]
    public static void turnLeft() {
        turn(1);
    }

    /// Karel turns 90 degrees clockwise.
    public static void turnRight() {
        turn(3);
    }

    /// Karel turns 180 degrees.
    public static void turnAround() {
        turn(2);
    }

    /// Karel picks up the beeper on the current cell.
    // [impl->req~cmd.beepers~1]
    public static void pickBeeper() {
        synchronized (LOCK) {
            State s = karel();
            if (s.beepers[s.x][s.y] == 0) {
                throw new KarelException("Karel cannot pick a beeper: there is none here");
            }
            s.beepers[s.x][s.y]--;
        }
        step();
    }

    /// Karel drops a beeper on the current cell; a cell can hold any number of beepers.
    public static void dropBeeper() {
        synchronized (LOCK) {
            State s = karel();
            s.beepers[s.x][s.y]++;
        }
        step();
    }

    // ------------------------------------------------------------------ conditions

    /// Is there at least one beeper on Karel's cell?
    // [impl->req~cond.beepers~1]
    public static boolean onBeeper() {
        synchronized (LOCK) {
            State s = karel();
            return s.beepers[s.x][s.y] > 0;
        }
    }

    /// Is there a beeper on the cell in front of Karel?
    public static boolean beeperAhead() {
        synchronized (LOCK) {
            State s = karel();
            int nx = s.x + DX[s.dir];
            int ny = s.y + DY[s.dir];
            return s.isFree(nx, ny) && s.beepers[nx][ny] > 0;
        }
    }

    /// Is there no wall in front of Karel?
    // [impl->req~cond.walls~1]
    public static boolean frontIsClear() {
        return isClear(0);
    }

    /// Is there no wall to the left of Karel?
    public static boolean leftIsClear() {
        return isClear(1);
    }

    /// Is there no wall to the right of Karel?
    public static boolean rightIsClear() {
        return isClear(3);
    }

    // ------------------------------------------------------------------ sonar (since 1.2.0)

    /// How many times Karel can move forward before reaching the wall ahead: 0
    /// if the wall is directly in front of Karel.
    // [impl->req~cond.sonar~1]
    public static int distanceToWall() {
        synchronized (LOCK) {
            State s = karel();
            int n = 0;
            while (s.isFree(s.x + (n + 1) * DX[s.dir], s.y + (n + 1) * DY[s.dir])) {
                n++;
            }
            return n;
        }
    }

    /// How many times Karel has to move forward to stand on the next beeper
    /// ahead: 1 if the beeper is on the cell in front of Karel, or -1 if there
    /// is no beeper between Karel and the wall ahead.
    public static int distanceToBeeper() {
        synchronized (LOCK) {
            State s = karel();
            int n = 1;
            while (s.isFree(s.x + n * DX[s.dir], s.y + n * DY[s.dir])) {
                if (s.beepers[s.x + n * DX[s.dir]][s.y + n * DY[s.dir]] > 0) {
                    return n;
                }
                n++;
            }
            return -1;
        }
    }

    // ------------------------------------------------------------------ internals

    static State current() {
        if (state == null) {
            throw new KarelException("Call openWorld(...) first");
        }
        return state;
    }

    /// The state with Karel; a world for robots only has no Karel to command.
    // [impl->req~robot.world-without-karel~1]
    private static State karel() {
        State s = current();
        if (!s.hasKarel()) {
            throw new KarelException(
                    "This world has no Karel: give the commands to a robot, e.g. robot1.moveForward()");
        }
        return s;
    }

    /// Adds a robot created by the program and shows it; called by the `Robot` constructor.
    // [impl->req~robot.create~1]
    static void addRobot(Robot robot) {
        int last;
        synchronized (LOCK) {
            State s = current();
            if (robot.x < 0 || robot.y < 0 || robot.x >= s.width || robot.y >= s.height) {
                throw new KarelException("Cannot place "
                        + robot.name
                        + " at ("
                        + robot.x
                        + ", "
                        + robot.y
                        + "): the world has columns 0 to "
                        + (s.width - 1)
                        + " and rows 0 to "
                        + (s.height - 1));
            }
            if (!s.isFree(robot.x, robot.y)) {
                throw new KarelException("Cannot place " + robot.name + " at (" + robot.x + ", " + robot.y + "): wall");
            }
            ROBOTS.add(robot);
            HISTORY.add(snapshot());
            last = HISTORY.size() - 1;
        }
        if (!HEADLESS) {
            showStep(last, last);
            pause();
        }
    }

    /// Number of robots created so far; the next robot gets this number plus one.
    static int robotCount() {
        synchronized (LOCK) {
            return ROBOTS.size();
        }
    }

    /// The current state for the history; call with `LOCK` held.
    private static Snapshot snapshot() {
        int[] robots = new int[ROBOTS.size() * 3];
        for (int i = 0; i < ROBOTS.size(); i++) {
            Robot r = ROBOTS.get(i);
            robots[3 * i] = r.x;
            robots[3 * i + 1] = r.y;
            robots[3 * i + 2] = r.dir;
        }
        shownRobots = robots;
        return new Snapshot(state.toMap(), robots);
    }

    /// Shows a recorded state; call with `LOCK` held.
    private static void restore(Snapshot snapshot) {
        state = new State(snapshot.map());
        shownRobots = snapshot.robots();
    }

    private static void turn(int quarterTurns) {
        synchronized (LOCK) {
            State s = karel();
            s.dir = (s.dir + quarterTurns) % 4;
        }
        step();
    }

    private static boolean isClear(int quarterTurns) {
        synchronized (LOCK) {
            State s = karel();
            int d = (s.dir + quarterTurns) % 4;
            return s.isFree(s.x + DX[d], s.y + DY[d]);
        }
    }

    static void step() {
        int last;
        synchronized (LOCK) {
            HISTORY.add(snapshot());
            last = HISTORY.size() - 1;
        }
        steps++;
        if (!HEADLESS) {
            showStep(last, last);
            updateStatus("Step " + steps, Color.BLACK);
            pause();
        }
    }

    private static void pause() {
        panel.repaint();
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /// Waits for the end of the program, then compares the world with the goal.
    // [impl->req~world.goal-check~1]
    private static void finish(Thread program) {
        try {
            program.join();
        } catch (InterruptedException e) {
            return;
        }
        String message;
        Color color;
        synchronized (LOCK) {
            if (error != null) {
                message = "Error after " + steps + " steps: " + error.getMessage();
                color = Color.RED.darker();
            } else if (goal == null) {
                message = "Program ended after " + steps + " steps (own world without goal)";
                color = Color.BLACK;
            } else if (state.toMap().equals(goal.toMap()) && robotDifferences().isEmpty()) {
                message = "Goal reached in " + steps + " steps";
                color = new Color(0x2E7D32);
            } else {
                message = "Goal not reached: " + difference();
                color = Color.RED.darker();
            }
        }
        IO.println(worldName + ": " + message);
        if (HEADLESS) {
            synchronized (LOCK) {
                IO.print(state.toMap());
                ROBOTS.forEach(IO::println);
            }
        } else {
            finalMessage = message;
            finalColor = color;
            updateStatus(message, color);
            running = false;
            SwingUtilities.invokeLater(() -> {
                replay.setEnabled(true);
                stepSlider.setEnabled(true);
                runAgain.setEnabled(true);
            });
        }
    }

    /// Moves the step slider to `index` of `last` steps; callable from any thread.
    private static void showStep(int index, int last) {
        SwingUtilities.invokeLater(() -> {
            sliderUpdate = true;
            stepSlider.setMaximum(last);
            stepSlider.setValue(index);
            sliderUpdate = false;
            stepLabel.setText(index + " / " + last);
        });
    }

    /// Edit mode: a left click cycles the cell (empty, beeper, wall). A right
    /// click turns Karel on its cell, adds a beeper to a cell with beepers, up
    /// to `MAX_EDIT_STACK`, moves Karel to an empty cell in the same direction,
    /// and removes a wall. Shift+click puts Karel on any free cell, also on beepers.
    // [impl->req~window.edit~2]
    private static void editCell(MouseEvent e) {
        synchronized (LOCK) {
            double worldW = state.width * CELL + 2;
            double worldH = state.height * CELL + 2;
            double scale = Math.min(panel.getWidth() / worldW, panel.getHeight() / worldH);
            double offX = (panel.getWidth() - worldW * scale) / 2 + 1;
            double offY = (panel.getHeight() - worldH * scale) / 2 + 1;
            int col = (int) Math.floor((e.getX() - offX) / scale / CELL);
            int row = (int) Math.floor((e.getY() - offY) / scale / CELL);
            if (col < 0 || row < 0 || col >= state.width || row >= state.height) {
                return;
            }
            boolean karelHere = col == state.x && row == state.y;
            boolean right = SwingUtilities.isRightMouseButton(e);
            if (karelHere && (right || e.isShiftDown())) {
                state.dir = (state.dir + 1) % 4;
            } else if (e.isShiftDown() || (right && !state.block[col][row] && state.beepers[col][row] == 0)) {
                if (!state.block[col][row]) {
                    state.x = col;
                    state.y = row;
                }
            } else if (right && state.beepers[col][row] > 0) {
                state.beepers[col][row] = Math.min(state.beepers[col][row] + 1, MAX_EDIT_STACK);
            } else if (karelHere) {
                state.beepers[col][row] = state.beepers[col][row] == 0 ? 1 : 0;
            } else if (state.block[col][row]) {
                state.block[col][row] = false;
            } else if (state.beepers[col][row] == 0) {
                state.beepers[col][row] = 1;
            } else {
                state.beepers[col][row] = 0;
                state.block[col][row] = true;
            }
        }
        restartFromEdit();
        panel.repaint();
    }

    /// An edit makes the shown world the new start: the recorded run belongs to
    /// the old world, so the step slider and Replay begin again here.
    // [impl->req~window.edit-restart~1]
    private static void restartFromEdit() {
        synchronized (LOCK) {
            ROBOTS.clear(); // Run again creates them again
            HISTORY.clear();
            HISTORY.add(snapshot());
        }
        showStep(0, 0);
        replay.setEnabled(false);
        stepSlider.setEnabled(false);
        runAgain.setEnabled(!running);
        updateStatus("Edited: Run again starts the program in this world", Color.BLACK);
    }

    /// Shows the recorded state after step `index`; called when the user drags
    /// the step slider.
    // [impl->req~window.step-slider~1]
    private static void selectStep(int index) {
        synchronized (LOCK) {
            restore(HISTORY.get(index));
        }
        stepLabel.setText(index + " / " + (HISTORY.size() - 1));
        panel.repaint();
    }

    /// Plays the recorded run again at the current speed; does not run the program again.
    // [impl->req~window.replay~1]
    private static void replay() {
        int last = HISTORY.size() - 1;
        for (int i = 0; i <= last; i++) {
            synchronized (LOCK) {
                restore(HISTORY.get(i));
            }
            showStep(i, last);
            updateStatus("Replay: step " + i + " of " + last, Color.BLACK);
            pause();
        }
        updateStatus(finalMessage, finalColor);
        SwingUtilities.invokeLater(() -> {
            replay.setEnabled(true);
            stepSlider.setEnabled(true);
            runAgain.setEnabled(true);
        });
    }

    private static String difference() {
        int wrongBeepers = 0;
        for (int col = 0; col < state.width; col++) {
            for (int row = 0; row < state.height; row++) {
                if (state.beepers[col][row] != goal.beepers[col][row]) {
                    wrongBeepers++;
                }
            }
        }
        List<String> parts = new ArrayList<>();
        if (wrongBeepers > 0) {
            parts.add(
                    wrongBeepers + (wrongBeepers == 1 ? " cell has" : " cells have") + " the wrong number of beepers");
        }
        if (!goal.hasKarel()) {
            // nothing to compare for Karel
        } else if (state.x != goal.x || state.y != goal.y) {
            parts.add("Karel is not at the goal position");
        } else if (state.dir != goal.dir) {
            parts.add("Karel should face " + DIRECTIONS[goal.dir]);
        }
        parts.addAll(robotDifferences());
        return String.join(", ", parts) + " (tick \"Show goal\")";
    }

    /// Robots of the goal map that are missing, elsewhere or facing another way;
    /// robots without a goal line may end anywhere. Call with `LOCK` held.
    // [impl->req~robot.goal~2]
    private static List<String> robotDifferences() {
        List<String> parts = new ArrayList<>();
        for (Entry<Integer, RobotGoal> e : goal.robots.entrySet()) {
            int n = e.getKey();
            RobotGoal want = e.getValue();
            if (n > ROBOTS.size()) {
                parts.add("robot " + n + " was not created");
                continue;
            }
            Robot r = ROBOTS.get(n - 1);
            if (r.x != want.x() || r.y != want.y()) {
                parts.add(r.name + " is not at the goal position");
            } else if (r.dir != want.direction().ordinal()) {
                parts.add(r.name + " should face " + DIRECTIONS[want.direction().ordinal()]);
            }
        }
        return parts;
    }

    /// The shown world as a complete call `openWorld(start, goal, ...)` (since
    /// 1.7.0): the start map with Karel and without robots, the goal map with only
    /// walls and beepers, then `karelAt` for Karel and `robotAt` per shown robot.
    /// Call with `LOCK` held.
    // [impl->req~window.copy-map~1]
    private static String openWorldCall() {
        String indent = "        ";
        StringBuilder sb = new StringBuilder("openWorld(\"\"\"\n");
        appendBlock(sb, state.toMap(), indent);
        sb.append(indent).append("\"\"\", \"\"\"\n");
        appendBlock(sb, beepersOnly(state), indent);
        sb.append(indent).append("\"\"\"");
        if (state.hasKarel()) {
            sb.append(", karelAt(")
                    .append(goalArgs(state.x, state.y, state.dir))
                    .append(')');
        }
        for (int i = 0; i + 2 < shownRobots.length; i += 3) {
            sb.append(",\n")
                    .append(indent)
                    .append("robotAt(")
                    .append(goalArgs(shownRobots[i], shownRobots[i + 1], shownRobots[i + 2]))
                    .append(')');
        }
        return sb.append(");\n").toString();
    }

    private static void appendBlock(StringBuilder sb, String map, String indent) {
        for (String line : map.strip().split("\\R")) {
            sb.append(indent).append(line).append('\n');
        }
    }

    /// `x, y, Direction.D` for `karelAt` and `robotAt`.
    private static String goalArgs(int x, int y, int dir) {
        return x + ", " + y + ", Direction." + DIRECTIONS[dir].toUpperCase(Locale.ROOT);
    }

    /// The map of a state with only walls and beepers: a digit counts the beepers
    /// of a cell, also under Karel.
    private static String beepersOnly(State s) {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < s.height; row++) {
            for (int col = 0; col < s.width; col++) {
                int n = s.beepers[col][row];
                sb.append(s.block[col][row] ? '#' : n == 0 ? '.' : (char) ('0' + Math.min(n, 9)));
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ window

    private static final int CELL = 48;

    // [impl->req~window.world~1]
    private static void createWindow() {
        try {
            // native look of the operating system (Windows, macOS) instead of Java's own "Metal" look
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // keep the default look
        }
        JFrame frame = new JFrame("Karel " + VERSION + " (" + RELEASE_DATE + ") – " + worldName);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                synchronized (LOCK) {
                    // scale the world to the window size, centred (e.g. maximised on a projector)
                    double worldW = state.width * CELL + 2;
                    double worldH = state.height * CELL + 2;
                    double scale = Math.min(getWidth() / worldW, getHeight() / worldH);
                    g2.translate((getWidth() - worldW * scale) / 2 + 1, (getHeight() - worldH * scale) / 2 + 1);
                    g2.scale(scale, scale);
                    paintWorld(g2, showGoal.isSelected());
                }
            }
        };
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(state.width * CELL + 1, state.height * CELL + 1));

        // [impl->req~window.speed~1]
        JSlider speed = new JSlider(0, 1000, 1000 - delay);
        speed.addChangeListener(e -> delay = 1000 - speed.getValue());
        // [impl->req~window.show-goal~1]
        showGoal = new JCheckBox("Show goal");
        showGoal.setEnabled(goal != null);
        showGoal.addActionListener(e -> panel.repaint());
        // [impl->req~window.edit~2]
        edit = new JCheckBox("Edit");
        edit.setToolTipText(
                "Click: empty, beeper, wall; right-click: empty cell: Karel there, beepers: one more, Karel: turn;"
                        + " Shift+click: Karel there");
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (edit.isSelected()) {
                    editCell(e);
                }
            }
        });
        JButton copyMap = new JButton("Copy map");
        copyMap.setToolTipText(
                "Copies openWorld(start, goal, ...) for the shown world: start and goal maps, karelAt, robotAt");
        copyMap.addActionListener(e -> {
            String text;
            synchronized (LOCK) {
                text = openWorldCall();
            }
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
            updateStatus("openWorld(...) copied: paste it into main and change the start or the goal", Color.DARK_GRAY);
        });
        // [impl->req~window.status~1]
        status = new JLabel(" ");
        status.setFont(status.getFont().deriveFont(Font.BOLD));

        JPanel controls = new JPanel(new BorderLayout(8, 4));
        controls.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        // step slider: follows the run; after the end the user can drag it to any step
        stepSlider = new JSlider(0, 0, 0);
        stepSlider.setEnabled(false);
        stepSlider.addChangeListener(e -> {
            if (!sliderUpdate && stepSlider.isEnabled()) {
                selectStep(stepSlider.getValue());
            }
        });
        stepLabel = new JLabel("0 / 0");
        JLabel stepCaption = new JLabel("Step");
        JLabel speedCaption = new JLabel("Speed");
        Dimension caption = speedCaption.getPreferredSize();
        stepCaption.setPreferredSize(caption);
        stepLabel.setPreferredSize(new Dimension(
                stepLabel.getFontMetrics(stepLabel.getFont()).stringWidth("0000 / 0000"), caption.height));
        JPanel stepRow = new JPanel(new BorderLayout(8, 0));
        stepRow.add(stepCaption, BorderLayout.WEST);
        stepRow.add(stepSlider, BorderLayout.CENTER);
        stepRow.add(stepLabel, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.add(speedCaption, BorderLayout.WEST);
        top.add(speed, BorderLayout.CENTER);
        JPanel checks = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checks.add(showGoal);
        checks.add(Box.createHorizontalStrut(8));
        checks.add(edit);
        top.add(checks, BorderLayout.EAST);
        replay = new JButton("Replay");
        replay.setEnabled(false);
        // [impl->req~window.run-again~1]
        runAgain = new JButton("Run again");
        runAgain.setToolTipText("Runs the program again from the start of this world, also after Edit");
        runAgain.setEnabled(false);
        runAgain.addActionListener(e -> runAgain());
        replay.addActionListener(e -> {
            replay.setEnabled(false);
            stepSlider.setEnabled(false);
            runAgain.setEnabled(false);
            new Thread(Karel::replay).start();
        });
        JButton close = new JButton("Close");
        close.addActionListener(e -> System.exit(0));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.add(runAgain);
        buttons.add(replay);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(close);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(copyMap);
        JPanel sliders = new JPanel(new GridLayout(0, 1, 0, 2));
        sliders.add(stepRow);
        sliders.add(top);
        controls.add(sliders, BorderLayout.NORTH);
        controls.add(status, BorderLayout.CENTER);
        controls.add(buttons, BorderLayout.SOUTH);

        JTextArea task = new JTextArea(taskText);
        task.setEditable(false);
        task.setFocusable(false);
        task.setLineWrap(true);
        task.setWrapStyleWord(true);
        task.setFont(status.getFont().deriveFont(Font.PLAIN, status.getFont().getSize2D() + 1));
        task.setBackground(controls.getBackground());
        task.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));
        JPanel south = new JPanel(new BorderLayout());
        south.add(task, BorderLayout.NORTH);
        south.add(controls, BorderLayout.CENTER);
        frame.add(panel, BorderLayout.CENTER);
        frame.add(south, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationByPlatform(true);
        frame.setAlwaysOnTop(true);
        frame.setVisible(true);
    }

    private static void updateStatus(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            status.setText(text);
            status.setForeground(color);
        });
    }

    private static void paintWorld(Graphics2D g, boolean withGoal) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        State s = state;
        for (int col = 0; col < s.width; col++) {
            for (int row = 0; row < s.height; row++) {
                int px = col * CELL;
                int py = row * CELL;
                if (s.block[col][row]) {
                    g.setColor(new Color(0x5F6B7A));
                    g.fillRect(px, py, CELL, CELL);
                } else {
                    g.setColor(new Color(0xDDDDDD));
                    g.drawRect(px, py, CELL, CELL);
                }
                if (s.beepers[col][row] > 0) {
                    g.setColor(new Color(0x2E7D32));
                    g.fillPolygon(diamond(px, py, 0.32));
                }
            }
        }
        // number of beepers on a cell, if more than one: centred on the diamond, or in the corner under Karel
        for (int col = 0; col < s.width; col++) {
            for (int row = 0; row < s.height; row++) {
                if (s.beepers[col][row] > 1) {
                    boolean underKarel = col == s.x && row == s.y || robotOn(col, row);
                    drawCount(
                            g,
                            s.beepers[col][row],
                            col,
                            row,
                            underKarel,
                            underKarel ? new Color(0x2E7D32) : Color.WHITE);
                }
            }
        }
        if (s.hasKarel()) {
            paintRobot(g, s.x, s.y, s.dir, new Color(0x1565C0));
        }
        // [impl->req~robot.paint~1]
        for (int i = 0; i < shownRobots.length / 3 && i < ROBOTS.size(); i++) {
            paintRobot(g, shownRobots[3 * i], shownRobots[3 * i + 1], shownRobots[3 * i + 2], ROBOTS.get(i).color);
        }
        g.setColor(Color.DARK_GRAY);
        g.setStroke(new BasicStroke(3));
        g.drawRect(0, 0, s.width * CELL, s.height * CELL);

        if (withGoal && goal != null) {
            g.setColor(new Color(0xE65100));
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[] {4, 4}, 0));
            for (int col = 0; col < s.width; col++) {
                for (int row = 0; row < s.height; row++) {
                    if (goal.beepers[col][row] > 0) {
                        g.drawPolygon(diamond(col * CELL, row * CELL, 0.40));
                    }
                    if (goal.beepers[col][row] > 1) {
                        boolean underKarel = col == goal.x && row == goal.y;
                        drawCount(g, goal.beepers[col][row], col, row, underKarel, new Color(0xE65100));
                    }
                }
            }
            if (goal.hasKarel()) {
                g.drawPolygon(robot(goal.x, goal.y, goal.dir, 0.44));
            }
            for (RobotGoal r : goal.robots.values()) {
                if (r.x() < s.width && r.y() < s.height) {
                    g.drawPolygon(robot(r.x(), r.y(), r.direction().ordinal(), 0.44));
                }
            }
        }
    }

    /// Filled triangle with a white outline; Karel is blue, robots have their own colour.
    private static void paintRobot(Graphics2D g, int col, int row, int dir, Color color) {
        Polygon p = robot(col, row, dir, 0.38);
        g.setColor(color);
        g.fillPolygon(p);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawPolygon(p);
    }

    /// Is a shown robot on this cell?
    private static boolean robotOn(int col, int row) {
        for (int i = 0; i + 2 < shownRobots.length; i += 3) {
            if (shownRobots[i] == col && shownRobots[i + 1] == row) {
                return true;
            }
        }
        return false;
    }

    // [impl->req~dev.snapshot~1]
    private static void saveSnapshot(String file, boolean withGoal) {
        int scale = 2;
        BufferedImage image = new BufferedImage(
                (state.width * CELL + 2) * scale, (state.height * CELL + 2) * scale, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.scale(scale, scale);
        g.translate(1, 1);
        paintWorld(g, withGoal);
        g.dispose();
        try {
            ImageIO.write(image, "png", new File(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Writes `n` into the cell: centred, or small in the top right corner when
    /// Karel stands on it.
    private static void drawCount(Graphics2D g, int n, int col, int row, boolean corner, Color color) {
        Font old = g.getFont();
        g.setFont(old.deriveFont(Font.BOLD, corner ? CELL * 0.30f : CELL * 0.38f));
        String text = Integer.toString(n);
        int w = g.getFontMetrics().stringWidth(text);
        int ascent = g.getFontMetrics().getAscent();
        int tx = corner ? col * CELL + CELL - w - 3 : col * CELL + (CELL - w) / 2;
        int ty = corner ? row * CELL + ascent : row * CELL + (CELL + ascent) / 2 - 2;
        g.setColor(color);
        g.drawString(text, tx, ty);
        g.setFont(old);
    }

    private static Polygon diamond(int px, int py, double size) {
        int c = CELL / 2;
        int r = (int) (CELL * size);
        return new Polygon(
                new int[] {px + c, px + c + r, px + c, px + c - r},
                new int[] {py + c - r, py + c, py + c + r, py + c},
                4);
    }

    /// Triangle pointing in Karel's direction.
    private static Polygon robot(int col, int row, int dir, double size) {
        double cx = col * CELL + CELL / 2.0;
        double cy = row * CELL + CELL / 2.0;
        double r = CELL * size;
        double angle = -dir * Math.PI / 2;
        Polygon p = new Polygon();
        for (double a : new double[] {0, 2.4, -2.4}) {
            p.addPoint((int) Math.round(cx + r * Math.cos(angle + a)), (int) Math.round(cy + r * Math.sin(angle + a)));
        }
        return p;
    }
}
