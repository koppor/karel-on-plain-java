// SPDX-License-Identifier: MIT
// Test (since 1.7.0): Karel's goal as a value; the digit on Karel's goal cell counts the beepers under Karel
import static karel.Karel.*;

import karel.Direction;

void main() {
    openWorld("""
            >..
            """, """
            321
            """, karelAt(0, 0, Direction.WEST));
    moveForward();
    moveForward();
    dropBeeper();
    turnAround();
    moveForward();
    dropBeeper();
    dropBeeper();
    moveForward();
    dropBeeper();
    dropBeeper();
    dropBeeper();
}
