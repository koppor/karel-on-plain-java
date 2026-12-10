// SPDX-License-Identifier: MIT
package karel;

import karel.Karel.KarelException;

/// The goal position of Karel (since Karel 1.7.0): column `x`, row `y` (both
/// from 0, row 0 at the top) and the direction Karel faces at the end.
/// Created with `karelAt(x, y, direction)` and given to `openWorld`; the goal
/// map then shows only walls and beepers, also the beepers under Karel:
///
/// ```java
/// openWorld("""
///         >....
///         """, """
///         54321
///         """, karelAt(0, 0, Direction.WEST));
/// ```
// [impl->req~karel.goal-typed~1]
public record KarelGoal(int x, int y, Direction direction) {

    /// Checks the values: `x` and `y` not negative, a direction is given.
    public KarelGoal {
        if (x < 0 || y < 0) {
            throw new KarelException("Karel's goal needs x and y from 0 upwards, not (" + x + ", " + y + ")");
        }
        if (direction == null) {
            throw new KarelException("Karel's goal needs a direction, e.g. karelAt(0, 0, Direction.WEST)");
        }
    }
}
