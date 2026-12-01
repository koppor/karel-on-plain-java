// SPDX-License-Identifier: MIT
package karel;

/// The four directions a robot can face (since Karel 1.5.0), e.g.
/// `new Robot(0, 0, Direction.NORTH, Color.RED)` or `robot1.getDirection()`.
// [impl->req~robot.direction~1]
public enum Direction {
    EAST,
    NORTH,
    WEST,
    SOUTH
}
