#!/bin/sh
# Runs the test programs in test/ headless against the compiled engine and checks their output.
# Usage (from the repository root): javac -d out src/karel/*.java && ./test/run.sh [classes]
# Extra JVM options in JAVA_OPTS, e.g. JAVA_OPTS="-Duser.language=tr -Duser.country=TR" ./test/run.sh
CLASSES="${1:-out}"
failed=0

# expect <program> <text the output must contain>
expect() {
  output=$(java $JAVA_OPTS -Dkarel.headless=true -cp "$CLASSES" "test/$1" 2>&1)
  if printf '%s\n' "$output" | grep -qF -- "$2"; then
    echo "ok   $1"
  else
    echo "FAIL $1: expected \"$2\" in"
    printf '%s\n' "$output"
    failed=1
  fi
}

expect RobotGoalsReached.java "own world: Goal reached in 6 steps"
expect RobotGoalsNotReached.java "Goal not reached: robot 2 (blue) is not at the goal position, robot 3 was not created"
expect RobotGoalsLines.java "own world: Goal reached in 3 steps"
expect MapDigits.java "own world: Goal reached in 4 steps"
expect RobotGoalsConflict.java "KarelException: the goal map already names robots in \"robot n at ...\" lines"
expect KarelGoalTyped.java "own world: Goal reached in 11 steps"
expect KarelGoalConflict.java "KarelException: the goal map already has a Karel"
expect KarelGoalWrongDirection.java "Goal not reached: Karel should face west"
expect CopyMapCall.java "own world: Goal reached in 2 steps"
exit $failed
