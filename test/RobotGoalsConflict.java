import static karel.Karel.*;

import karel.Direction;

// Test: the goal map names robots in lines and robotAt names them as well.
// Expected: a KarelException "the goal map already names robots ..."
void main() {
    openWorld("""
            ....
            """, """
            ....
            robot 1 at (3, 0) facing east
            """,
            robotAt(3, 0, Direction.EAST));
}
