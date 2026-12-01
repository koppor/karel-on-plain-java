import static karel.Karel.*;

import java.awt.Color;
import karel.Robot;

// Karel 2.0: robots are objects. "new Robot(...)" creates one; each robot has its own position, direction and colour.
// new Robot(x, y, colour): column x and row y, both counted from 0 (row 0 is the top row); the robot faces east
// Commands and conditions as for Karel, with the robot in front: robot1.moveForward(); robot2.frontIsClear()
// Colours: Color.RED, Color.BLUE, Color.ORANGE, ... or your own: new Color(255, 136, 0)
void main() {
    openWorld("""
            ..........
            ..........
            ..........
            """);
    Robot robot1 = new Robot(0, 0, Color.RED);
    Robot robot2 = new Robot(0, 2, Color.BLUE);
    robot1.moveForward();
    robot2.moveForward();
    robot2.moveForward();
    System.out.println(robot1);
    System.out.println(robot2);
}
