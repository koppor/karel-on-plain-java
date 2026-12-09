import static karel.Karel.openWorld;

import java.awt.Color;
import karel.Direction;
import karel.Robot;

// Robots are objects (since Karel 1.5.0). "new Robot(...)" creates one; each robot has its own position, direction and colour.
// new Robot(x, y, colour): column x and row y, both counted from 0 (row 0 is the top row); the robot faces east
// new Robot(x, y, Direction.NORTH, colour): the robot faces north
// Commands and conditions as for Karel, with the robot in front: robot1.moveForward(); robot2.frontIsClear()
// Colours: Color.RED, Color.BLUE, Color.ORANGE, ... or your own: new Color(255, 136, 0)
void main() {
    openWorld("""
            ..........
            ..........
            ..........
            """);
    Robot robot1 = new Robot(0, 0, Color.ORANGE);
    Robot robot2 = new Robot(0, 2, Direction.EAST, Color.MAGENTA);
    robot1.moveForward();
    robot2.moveForward();
    robot2.moveForward();
    IO.println(robot1);
    IO.println(robot2);
}
