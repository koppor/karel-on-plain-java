// SPDX-License-Identifier: MIT
// Test (since 1.7.0): the call that Copy map writes for a world with Karel and a robot compiles and reaches its goal
import static karel.Karel.*;

import java.awt.Color;
import karel.Direction;
import karel.Robot;

void main() {
    openWorld("""
            >2..
            """, """
            .2..
            """, karelAt(1, 0, Direction.EAST),
            robotAt(3, 0, Direction.EAST));
    Robot robot = new Robot(2, 0, Color.RED);
    moveForward();
    robot.moveForward();
}
