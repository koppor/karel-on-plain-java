// SPDX-License-Identifier: MIT
package karel;

import karel.Karel.KarelException;

/// The goal position of a robot (since Karel 1.6.0): column `x`, row `y` (both
/// from 0, row 0 at the top) and the direction the robot faces at the end.
/// Created with `robotAt(x, y, direction)` and given to `openWorld`:
///
/// ```java
/// openWorld(start, goal,
///         robotAt(9, 0, Direction.EAST),   // robot 1
///         robotAt(9, 2, Direction.EAST),   // robot 2
///         robotAt(9, 1, Direction.EAST));  // robot 3
/// ```
///
/// The i-th goal belongs to the i-th robot the program creates, the same as the
/// line `robot i at (x, y) facing d` after a goal map.
// [impl->req~robot.goal-typed~1]
public record RobotGoal(int x, int y, Direction direction) {

    /// Checks the values: `x` and `y` not negative, a direction is given.
    public RobotGoal {
        if (x < 0 || y < 0) {
            throw new KarelException("a robot goal needs x and y from 0 upwards, not (" + x + ", " + y + ")");
        }
        if (direction == null) {
            throw new KarelException("a robot goal needs a direction, e.g. robotAt(3, 0, Direction.EAST)");
        }
    }
}
