Drone Attacker
Problem Description

In air defense, radar tracks moving aircraft so that a defense gun can destroy threats quickly while using as little energy as possible. This problem is based on that idea.

The sky is a grid with Rows rows and Columns columns. Rows are numbered from 0 (top) to Rows - 1 (bottom), and columns are numbered from 0 (left) to Columns - 1 (right). The cell marked '+' is the defense gun. The gun never moves, but it can rotate.

Cells marked '#' are obstacles. Obstacles only block the gun's line of sight (see the visibility rules below).

All other cells are marked '.' and are empty.

There are K aircraft, numbered from 1 to K. Each aircraft has:

A starting position (row, column) at time 0.

A velocity (velocityRow, velocityColumn).

Every second, an aircraft moves velocityRow rows (positive means down) and velocityColumn columns (positive means right). A velocity component can be larger than 1.

For example:

Velocity (-1,0) means the aircraft moves one cell upward every second.

Velocity (1,0) means the aircraft moves one cell downward every second.

Velocity (0,1) means the aircraft moves one cell to the right every second.

Velocity (0,-1) means the aircraft moves one cell to the left every second.

Velocity (-1,1) means the aircraft moves diagonally toward the North-East direction.

The first move happens from time 0 to time 1. If a move would go past the edge of the grid, the aircraft bounces back into the grid and that velocity component changes sign.

On each axis, let n be the size of that axis (Rows or Columns) and p be the position after adding the velocity.

If p < 0, the aircraft is placed at -p.

If p > n - 1, the aircraft is placed at 2 × (n - 1) - p.

In either case, the velocity component on that axis changes sign.

Under the given constraints, at most one reflection per axis is needed during each second.

If an axis has size 1, the position on that axis always remains 0.

Landing exactly on the first or last row (or column) does not change the velocity. The sign changes only when the move goes past the edge.

Under the constraints, an aircraft bounces at most once per axis in one second.

Aircraft ignore obstacles, the gun cell, and each other. They may pass through or stop on any cell.

Example: in a 6 × 6 grid (rows and columns 0 to 5), an aircraft starts at (2,1) with velocity (1,2). Its positions at times 0, 1, 2, 3 and 4 are (2,1), (3,3), (4,5), (5,3) and (4,1). At time 2 it lands exactly on the last column, so its velocity does not change. At time 3 the column would be 7, so it bounces to column 2 × 5 - 7 = 3 and velocityColumn becomes -2. At time 4 the row would be 6, so it bounces to row 2 × 5 - 6 = 4 and velocityRow becomes -1.

The gun always faces one of the following eight directions, numbered 0 to 7:

0: North (N)

1: North-East (NE)

2: East (E)

3: South-East (SE)

4: South (S)

5: South-West (SW)

6: West (W)

7: North-West (NW)

Each direction has a fixed step (rowStep, columnStep):

Direction

Row step

Column step

N

-1

0

NE

-1

+1

E

0

+1

SE

+1

+1

S

+1

0

SW

+1

-1

W

0

-1

NW

-1

-1

At a given time, an aircraft is visible in direction dir at firing distance dist (dist >= 1) only if both of the following are true:

Its position is (gunRow + dist × rowStep(dir), gunColumn + dist × columnStep(dir)).
No cell strictly between the gun and the aircraft is an obstacle. An obstacle on the aircraft's own cell does not block it, and other aircraft never block it.
The gun may fire at aircraft X at time t only if, at time t, the gun is not in cooldown, the gun faces X's direction, X is visible, and every aircraft that X depends on is already destroyed. A shot destroys only X and costs dist × fireCost energy. Shots happen only at integer times and take no time.

An aircraft on the gun cell is not visible and cannot be fired at. It keeps moving normally.

One rotation step turns the gun 45 degrees to a neighboring direction, takes exactly 1 second, and costs rotationCost energy. Turning from direction i to direction j takes min(|i - j|, 8 - |i - j|) steps. Before each shot, the gun turns to the target's direction: from initialDirection for the first shot, otherwise from the direction of the previous shot. The gun is available at time a, where a = 0 before the first shot and a = t + cooldown after a shot at time t. If it needs s rotation steps, the earliest time it can fire is a + s.

If the gun fires at time t, it cannot rotate or fire before time t + cooldown.

If cooldown is 0, the gun can fire several shots at the same integer time when no rotation is needed between them. The shots happen one after another, and an aircraft destroyed by an earlier shot counts as destroyed for the dependency checks of later shots.

Time starts at 0. Every shot must be fired at a time <= Deadline; a shot at exactly Deadline is valid.

The gun may wait in its current direction for any amount of time, for example for a better opportunity. Waiting costs no energy.

A dependency rule A B means aircraft B can be destroyed only after aircraft A has been destroyed.

At each integer time t, events happen in this order: (1) aircraft move to their positions for time t; (2) any rotation step ending at time t is completed; (3) if all firing conditions hold, the gun may fire.

Destroy every aircraft no later than Deadline using the minimum total energy (rotation energy + firing energy).

Constraints

1 <= Rows <= 40

1 <= Columns <= 40

1 <= K <= 12

0 <= row < Rows, 0 <= column < Columns

0 <= D <= 100

1 <= A, B <= K and A ≠ B (the same pair may appear more than once)

-max(0, Rows - 2) <= velocityRow <= max(0, Rows - 2)

-max(0, Columns - 2) <= velocityColumn <= max(0, Columns - 2)

0 <= rotationCost <= 1000

0 <= fireCost <= 1000

0 <= cooldown <= 1000

0 <= Deadline <= 100

Input

The first line contains two space-separated integers, Rows and Columns, representing the size of the grid.

The next Rows lines each contain one grid row, written as a single string of exactly Columns characters with no spaces. Each character is '.', '#', or '+', and the grid contains exactly one '+'.

The next line contains a single string initialDirection representing the gun's initial direction. Its value is one of N, NE, E, SE, S, SW, W, or NW.

The next line contains a single integer K, representing the number of aircraft.

Each of the next K lines contains four space-separated integers (the i-th of these lines describes aircraft i):

row column velocityRow velocityColumn

where:

row and column are the starting position of the aircraft.

velocityRow and velocityColumn are the movement per second in the row and column directions.

The next line contains a single integer D, representing the number of dependency rules.

Each of the next D lines contains two space-separated integers:

A B

Each line is one dependency rule A B, as defined in the Problem Description. If D is 0, no dependency lines follow.

The next line contains three space-separated integers:

rotationCost fireCost cooldown

where:

rotationCost is the energy required for one gun rotation step.

fireCost is the energy required per unit firing distance.

cooldown is the number of seconds the gun must wait after firing.

The last line contains a single integer Deadline, the latest time (inclusive) at which a shot may be fired.

Output

Print a single integer: the minimum total energy needed to destroy all aircraft no later than Deadline.

Print -1 if not all aircraft can be destroyed no later than Deadline.

This includes the case where the dependency rules form a cycle and the case where some aircraft is never visible at any integer time from 0 to Deadline.

Time Limit (secs)

1

Examples

Example 1

Input

7 9

.........

.........

.........

.........

....+....

.........

.........

N

2

4 6 2 -3

6 0 -2 3

0

3 2 2

15

Output

14

com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@35bfa1bb:image1.gif

Fig-1.1

Explanation

The grid is 7 × 9. The gun is at (4,4) and faces N. There are two aircraft, no obstacles and no dependencies.

1. The gun already faces N, so it does not turn. It waits.

2. At time 4, A2 is at (2,4), directly above the gun at distance 2. The gun fires. Cost +4 (2 × 2).

3. The cooldown ends at time 6. The gun turns N → NW during [6,7] and NW → W during [7,8].

4. At time 8, the gun faces W and A1 is at (4,2), distance 2. The gun fires. Cost +10 (6 to turn, 4 to fire). Answer = 14. Firing at A1 at time 12 instead gives the same total.

Example 2

Input

6 8

........

........

........

....+...

........

........

N

3

1 1 1 2

4 6 -1 -2

5 2 -2 1

3

1 2

2 3

3 1

3 2 2

30

Output

-1

com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@35bfa1bb:image2.gif

Fig-1.2

Explanation

The grid is 6 × 8 and the gun is at (3,4). There are three aircraft. This example is about dependencies.

1. The rules are: A1 before A2, A2 before A3, and A3 before A1.

These rules form the cycle A1 → A2 → A3 → A1, so no aircraft can be destroyed first. No valid plan exists, and the output is -1.

Example 3

Input

9 9

.........

.........

......#..

....#....

...#+....

.....#...

.........

.........

.........

S

3

0 0 1 2

8 8 -2 -1

4 8 1 -3

0

3 3 2

12

Output

33

com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@35bfa1bb:image3.gif

Fig-1.3

Explanation

The grid is 9 × 9. The gun is at (4,4) and faces S. There are three aircraft and four obstacles: (2,6), (3,4), (4,3) and (5,5).

1. The obstacles at (3,4), (4,3) and (5,5) block all cells beyond them in directions N, W and SE. The obstacle at (2,6) is in direction NE and blocks the cells beyond it, (1,7) and (0,8). An aircraft standing on (2,6) can still be shot, because only obstacles strictly between the gun and the aircraft block a shot.

2. From time 0, the gun turns S → SE → E (two steps). At time 2 it fires at A2 at (4,6), distance 2. Cost +12 (6 to turn, 6 to fire).

3. At time 4, the cooldown ends and A1 is at (4,8), also in direction E, distance 4. No turn is needed. Cost +12 (0 to turn, 12 to fire).

4. At time 6, the gun is available and turns E → NE (one step). A3 reaches (2,6) on the NE line at time 10, distance 2. Cost +9 (3 to turn, 6 to fire).

5. Total is 33. Another plan with the same total exists: A2 at time 2 (E), A3 at time 7 (SW, distance 1), then A1 at time 10 (S, distance 2).