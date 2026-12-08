import static karel.Karel.*;

import java.awt.Color;
import karel.Direction;
import karel.Robot;

// Test: typed robot goals (robotAt), every robot reaches its goal. Expected: "Goal reached"
void main() {
    String start = """
            ....
            ....
            ....
            """;
    openWorld(start, start,
            robotAt(3, 0, Direction.EAST),   // robot 1
            robotAt(3, 2, Direction.EAST),   // robot 2
            robotAt(0, 1, Direction.NORTH)); // robot 3
    Robot robot1 = new Robot(0, 0, Color.RED);
    Robot robot2 = new Robot(0, 2, Color.BLUE);
    Robot robot3 = new Robot(0, 1, Direction.NORTH, Color.ORANGE);
    robot1.moveForward();
    robot1.moveForward();
    robot1.moveForward();
    robot2.moveForward();
    robot2.moveForward();
    robot2.moveForward();
    IO.println(robot3);
}
