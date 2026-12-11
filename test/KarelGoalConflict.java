// SPDX-License-Identifier: MIT
// Test (since 1.7.0): a goal map with a Karel together with karelAt is an error
import static karel.Karel.*;

import karel.Direction;

void main() {
    openWorld("""
            >..
            """, """
            ..>
            """, karelAt(2, 0, Direction.EAST));
}
