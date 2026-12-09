import static karel.Karel.*;

import java.awt.Color;
import karel.Robot;

// Test: robot goals as lines after the goal map still work (task 35 builds such maps as strings). Expected: "Goal reached"
void main() {
    openWorld("""
            ....
            ....
            """, """
            ....
            ....
            robot 1 at (2, 0) facing east
            robot 2 (blue) at (1, 1) facing east
            """);
    Robot robot1 = new Robot(0, 0, Color.RED);
    Robot robot2 = new Robot(0, 1, Color.BLUE);
    robot1.moveForward();
    robot1.moveForward();
    robot2.moveForward();
}
