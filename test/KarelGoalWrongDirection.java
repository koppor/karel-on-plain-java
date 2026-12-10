// SPDX-License-Identifier: MIT
// Test (since 1.7.0): karelAt checks the direction Karel faces at the end
import static karel.Karel.*;

import karel.Direction;

void main() {
    openWorld("""
            >..
            """, """
            ...
            """, karelAt(2, 0, Direction.WEST));
    moveForward();
    moveForward();
}
