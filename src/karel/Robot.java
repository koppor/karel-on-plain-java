// SPDX-License-Identifier: MIT
package karel;

import java.awt.Color;
import java.util.Locale;

import karel.Karel.KarelException;
import karel.Karel.State;

/// A robot in the world opened by `openWorld` (since Karel 1.5.0). A program
/// can create several robots; each one has its own position, direction and
/// colour and understands the same commands and conditions as Karel.
///
/// ```java
/// import static karel.Karel.*;
///
/// import java.awt.Color;
/// import karel.Robot;
///
/// void main() {
///     openWorld("""
///             ........
///             ........
///             """);
///     Robot robot1 = new Robot(0, 0, Color.RED);
///     Robot robot2 = new Robot(0, 1, Color.BLUE);
///     robot1.moveForward();
///     robot2.moveForward();
///     robot2.moveForward();
///     IO.println(robot1);
/// }
/// ```
///
/// Positions are column `x` and row `y` of the map, both counted from 0; row 0
/// is the top row. Robots do not block each other. A goal map names the robots
/// by number in lines after the map, e.g. `robot 1 at (3, 0) facing east`.
public final class Robot {

    int x;
    int y;
    int dir;
    final Color color;
    final String name;

    /// Creates a robot on the free cell in column `x` and row `y` (both from 0,
    /// row 0 at the top), facing east, drawn in `color`, e.g.
    /// `new Robot(0, 0, Color.RED)`. Call `openWorld` first.
    // [impl->req~robot.create~1]
    public Robot(int x, int y, Color color) {
        this(x, y, Direction.EAST, color);
    }

    /// Creates a robot like `Robot(x, y, color)`, facing `direction`, e.g.
    /// `new Robot(0, 0, Direction.NORTH, Color.RED)`.
    // [impl->req~robot.direction~1]
    public Robot(int x, int y, Direction direction,
                 Color color) {
        if (direction == null) {
            throw new KarelException("A robot needs a direction, e.g. Direction.EAST");
        }
        if (color == null) {
            throw new KarelException("A robot needs a colour, e.g. Color.RED");
        }
        this.x = x;
        this.y = y;
        this.dir = direction.ordinal();
        this.color = color;
        this.name = "robot "
                    + (Karel.robotCount() + 1)
                    + " ("
                    + colourName(color)
                    + ")";
        Karel.addRobot(this);
    }

    // ------------------------------------------------------------------ commands

    /// The robot moves one cell forward.
    // [impl->req~robot.commands~1]
    public void moveForward() {
        synchronized (Karel.LOCK) {
            State s = Karel.current();
            int nx = x + Karel.DX[dir];
            int ny = y + Karel.DY[dir];
            if (!s.isFree(nx, ny)) {
                throw new KarelException(name + " cannot move forward: wall ahead");
            }
            x = nx;
            y = ny;
        }
        Karel.step();
    }

    /// The robot turns 90 degrees counterclockwise.
    public void turnLeft() {
        turn(1);
    }

    /// The robot turns 90 degrees clockwise.
    public void turnRight() {
        turn(3);
    }

    /// The robot turns 180 degrees.
    public void turnAround() {
        turn(2);
    }

    /// The robot picks up a beeper from its cell.
    public void pickBeeper() {
        synchronized (Karel.LOCK) {
            State s = Karel.current();
            if (s.beepers[x][y] == 0) {
                throw new KarelException(name + " cannot pick a beeper: there is none here");
            }
            s.beepers[x][y]--;
        }
        Karel.step();
    }

    /// The robot drops a beeper on its cell; a cell can hold any number of beepers.
    public void dropBeeper() {
        synchronized (Karel.LOCK) {
            Karel.current().beepers[x][y]++;
        }
        Karel.step();
    }

    // ------------------------------------------------------------------ conditions

    /// Is there at least one beeper on the robot's cell?
    public boolean onBeeper() {
        synchronized (Karel.LOCK) {
            return Karel.current().beepers[x][y] > 0;
        }
    }

    /// Is there a beeper on the cell in front of the robot?
    public boolean beeperAhead() {
        synchronized (Karel.LOCK) {
            State s = Karel.current();
            int nx = x + Karel.DX[dir];
            int ny = y + Karel.DY[dir];
            return s.isFree(nx, ny) && s.beepers[nx][ny] > 0;
        }
    }

    /// Is there no wall in front of the robot?
    public boolean frontIsClear() {
        return isClear(0);
    }

    /// Is there no wall to the left of the robot?
    public boolean leftIsClear() {
        return isClear(1);
    }

    /// Is there no wall to the right of the robot?
    public boolean rightIsClear() {
        return isClear(3);
    }

    /// How many times the robot can move forward before reaching the wall ahead.
    public int distanceToWall() {
        synchronized (Karel.LOCK) {
            State s = Karel.current();
            int n = 0;
            while (s.isFree(x + (n + 1) * Karel.DX[dir], y + (n + 1) * Karel.DY[dir])) {
                n++;
            }
            return n;
        }
    }

    /// How many times the robot has to move forward to stand on the next
    /// beeper ahead, or -1 if there is none before the wall.
    public int distanceToBeeper() {
        synchronized (Karel.LOCK) {
            State s = Karel.current();
            int n = 1;
            while (s.isFree(x + n * Karel.DX[dir], y + n * Karel.DY[dir])) {
                if (s.beepers[x + n * Karel.DX[dir]][y + n * Karel.DY[dir]] > 0) {
                    return n;
                }
                n++;
            }
            return -1;
        }
    }

    // ------------------------------------------------------------------ state

    /// Column of the robot, counted from 0.
    // [impl->req~robot.state~1]
    public int getX() {
        synchronized (Karel.LOCK) {
            return x;
        }
    }

    /// Row of the robot, counted from 0 (row 0 is the top row).
    public int getY() {
        synchronized (Karel.LOCK) {
            return y;
        }
    }

    /// Direction the robot faces.
    // [impl->req~robot.direction~1]
    public Direction getDirection() {
        synchronized (Karel.LOCK) {
            return Direction.values()[dir];
        }
    }

    /// Colour of the robot, as given to the constructor.
    public Color getColor() {
        return color;
    }

    /// E.g. `robot 1 (red) at (3, 0) facing east`.
    @Override
    public String toString() {
        synchronized (Karel.LOCK) {
            return name
                    + " at ("
                    + x
                    + ", "
                    + y
                    + ") facing "
                    + Karel.DIRECTIONS[dir];
        }
    }

    // ------------------------------------------------------------------ internals

    private void turn(int quarterTurns) {
        synchronized (Karel.LOCK) {
            Karel.current();
            dir = (dir + quarterTurns) % 4;
        }
        Karel.step();
    }

    private boolean isClear(int quarterTurns) {
        synchronized (Karel.LOCK) {
            State s = Karel.current();
            int d = (dir + quarterTurns) % 4;
            return s.isFree(x + Karel.DX[d], y + Karel.DY[d]);
        }
    }

    /// Name of a colour constant of `Color` (`red`), otherwise its hex code (`#ff8800`).
    private static String colourName(Color c) {
        Color[] colours = {
            Color.RED,
            Color.GREEN,
            Color.BLUE,
            Color.YELLOW,
            Color.ORANGE,
            Color.PINK,
            Color.MAGENTA,
            Color.CYAN,
            Color.BLACK,
            Color.DARK_GRAY,
            Color.GRAY,
            Color.LIGHT_GRAY,
            Color.WHITE
        };
        String[] names = {
            "red",
            "green",
            "blue",
            "yellow",
            "orange",
            "pink",
            "magenta",
            "cyan",
            "black",
            "dark grey",
            "grey",
            "light grey",
            "white"
        };
        for (int i = 0; i < colours.length; i++) {
            if (colours[i].equals(c)) {
                return names[i];
            }
        }
        return String.format(Locale.ROOT, "#%06x", c.getRGB() & 0xFFFFFF);
    }
}
