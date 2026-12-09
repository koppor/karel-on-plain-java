// SPDX-License-Identifier: MIT
// Test (since 1.6.0): map digits 0 (empty) and 1 (one beeper) work like . and *
import static karel.Karel.*;

void main() {
    openWorld("""
            >1.0
            """, """
            .0E0
            """);
    moveForward();
    pickBeeper();
    moveForward();
    dropBeeper();
}
