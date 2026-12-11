Safe Path
Problem Description

A man travels through a warehouse where cooling zones become active at given times and make some cells unusable at some time steps. The aim is to determine whether exactly one complete valid path exists, using the given cooling zone records. If exactly one complete valid path exists, print the characters of the cells along that path.

A man travels through a warehouse represented by a grid with N rows and M columns. Each cell contains a single character. His journey takes place over T time steps, numbered 1 to T, and cooling zones in the warehouse may affect which cells he can use.

There are K cooling zone records. Each record defines one cooling zone and has an activation time t and a rectangle given by its top-left corner (R1, C1) and bottom-right corner (R2, C2).

The zone covers every cell (r, c) with R1 <= r <= R2 and C1 <= c <= C2. Several zones may share the same activation time, and records may be given in any order of t. More than one cooling zone can cover the same cell, and every record is counted separately, even if two records describe the same rectangle. Safety is checked separately at each time step: for a cell and a time step, count the active cooling zones that cover that cell. If the count is 0 or 1, the cell is safe at that time step. If the count is 2 or more, the cell is blocked at that time step and the man cannot be on it.

The size of a cooling zone is the number of cells it covers, that is (R2 - R1 + 1) × (C2 - C1 + 1). If a cooling zone covers 4 or fewer cells (including exactly 4 cells), it is active only at its activation time t. If it covers more than 4 cells (that is, 5 or more), it is active for exactly two time steps: its activation time t and the immediately following time step t + 1. Zone activity after time step T has no effect; for example, a zone with more than 4 cells and t = T is active only at time step T.

At time step 1, the man may start from any cell that is safe at time step 1. At every following time step, he must move exactly one cell up, down, left, or right from his cell at the previous time step, and the cell he moves into must be safe at that time step. He cannot stay in the same cell, move diagonally, move outside the grid, enter a cell that is blocked at that time step, or visit a cell that he has already visited earlier in the same path. Safety is checked only for the cell he occupies at that time step; it does not matter whether a cell he has already left becomes blocked later.

A path that follows all the rules above and visits exactly T distinct cells, one at each time step from 1 to T (that is, T - 1 moves), is called a complete valid path. If T = 1, a complete valid path is a single cell that is safe at time step 1. If T > N × M, no complete valid path exists, because no cell may be visited twice. During the journey, the characters of the visited cells are collected in the same order.

Two complete valid paths are considered different if they visit a different cell at any time step, even if the collected characters are the same. If exactly one complete valid path exists, print the collected characters as a single string with no spaces. If no complete valid path exists, or more than one complete valid path exists, print Impossible (case-sensitive, without quotes). Both situations produce the same output.

Constraints

1 <= N <= 15

1 <= M <= 15

1 <= T <= 15

0 <= K <= 50

1 <= t <= T

1 <= R1 <= R2 <= N

1 <= C1 <= C2 <= M

Each grid cell contains a single non-whitespace character . Characters are case-sensitive.

Input

The first line contains two integers N and M, representing the number of rows and columns in the warehouse. Rows are numbered from 1 to N from top to bottom, and columns are numbered from 1 to M from left to right. All values on a line are separated by single spaces.

The next N lines contain M space-separated characters representing the grid. Each cell contains a single non-whitespace character.

The next line contains an integer T, representing the total number of time steps.

The next line contains an integer K, representing the number of cooling zone records.

Then K cooling zone records follow, each given in two lines:

The first line contains its activation time t.

The next line contains four integers R1 C1 R2 C2, where (R1, C1) is the top-left corner and (R2, C2) is the bottom-right corner of the rectangular cooling zone.

Output

If exactly one complete valid path exists, print the characters collected along that path as a single string with no spaces.

Otherwise, print Impossible (case-sensitive, without quotes), that is, if no complete valid path exists or more than one complete valid path exists.

Time Limit (secs)

1

Examples
Example 1

Input

3 3

A B C

D E F

G H I

3

12

1

2 1 3 3

1

2 1 3 3

1

1 2 1 3

1

1 2 1 3

2

1 1 1 1

2

1 1 1 1

2

2 1 3 3

2

2 1 3 3

3

1 1 1 2

3

1 1 1 2

3

2 1 3 3

3

2 1 3 3

Output

ABC

Explanation

Positions are written as (row, column). The zones 2 1 3 3 cover 6 cells, so each is active at times t and t + 1. All other zones cover 4 or fewer cells, so each is active only at its own time t.

At time 1, rows 2 and 3, and also B and C, are covered by two active cooling zones each, so they are blocked. Only A is safe, so the man starts at A at (1,1).

At time 2, A is covered by two active cooling zones and the cells in rows 2 and 3 by four, so only B and C are safe. From A the only adjacent safe cell is B at (1,2).

At time 3, A and B are covered by two active cooling zones each and the cells in rows 2 and 3 by four, so only C is safe. From B the only adjacent safe cell is C at (1,3).

The only complete valid path is:

A->B->C

Example 2

Input

3 3

A B C

D E F

G H I

3

2

1

1 1 1 3

1

1 1 1 3

Output

Impossible

Explanation

Both cooling zones cover 3 cells, so each is active only at time 1. At time 1, A, B and C are covered by two active cooling zones and are blocked, so the man can start only from D, E, F, G, H or I.

No cooling zone is active at times 2 and 3, so every cell is safe at those time steps. The man can continue moving to adjacent safe cells.

For example, both of these are complete valid paths:

D -> E -> F

D -> G -> H

Since more than one complete valid path exists, the path cannot be uniquely determined.

Therefore, the output is Impossible.