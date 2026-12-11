Flood Scape
Problem Description

A person is traveling through a flooded city to reach a safe destination. Different roads may contain floods, mud, obstacles, shelters, switches, and gates. The goal is to find the minimum time required to reach the destination safely.

A city is represented as a grid containing different types of roads and locations. A person starts at S and must reach the destination X in the minimum possible time.

The person can move one cell at a time in four directions: up, down, left, or right. Diagonal movement and movement outside the grid are not allowed.

Each cell in the grid has a specific meaning:

S = Starting position

X = Destination

. = Normal road

# = Blocked road

M = Muddy road

F = Flooded road

O = Oxygen shelter

a-e = Switches

A-E = Gates

The movement rules are as follows:

1. Normal Road

Moving onto a normal road (.) takes 1 unit of time.

2. Blocked Road

A blocked road (#) cannot be entered.

3. Muddy Road

Moving onto a muddy road (M) takes 3 units of time.

4. Flooded Road

Moving onto a flooded road (F) takes 2 units of time and consumes 1 oxygen unit. The person must have at least 1 oxygen unit before entering a flooded road. After entering it, 1 oxygen unit is deducted.

5. Oxygen

The person starts the journey with B oxygen units, where B is the maximum oxygen capacity.

Oxygen is used only when entering a flooded road.

A person with 0 oxygen units can still move onto any other type of cell, provided that the cell is otherwise accessible.

6. Oxygen Shelter

Moving onto an oxygen shelter (O) takes 1 unit of time.

When the person enters O, the oxygen level is immediately restored to the maximum capacity B.

7. Switches and Gates

Each lowercase switch opens its corresponding uppercase gate:

a opens A

b opens B

c opens C

d opens D

e opens E

Moving onto a switch takes 1 unit of time.

The switch is activated immediately when the person enters its cell. Once activated, the corresponding gate remains open for the rest of the journey.

A gate cannot be entered until its corresponding switch has been activated.

Moving onto an opened gate takes 1 unit of time.

8. Destination

Moving onto the destination X takes 1 unit of time.

The journey ends as soon as the person reaches X.

9. Revisiting Cells

The person may visit the same cell more than once.

A cell may be reached with different remaining oxygen levels or different activated switches.

10. Total Time

The total travel time is the sum of the movement times of all cells entered during the journey.

The starting cell S does not add any travel time.

The goal is to find the minimum total time required to travel from S to X while following all movement, oxygen, switch, and gate rules.

If X cannot be reached, print -1.

Constraints

1 <= N <= 20

1 <= M <= 20

1 <= B <= 5

0 <= K <= 5

The grid contains exactly one S and one X.

 Each grid row contains exactly M characters.

 Only the following characters are used:

S, X, ., #, M, F, O, a-e, A-E

Input

The first line contains four space-separated integers:

N M B K

where:

N = Number of rows in the city grid

M = Number of columns in the city grid

B = Maximum oxygen capacity (not to be confused with gate B)

K = Number of switch-gate pairs

The K switch-gate pairs are the first K letters: a to the K-th lowercase letter (switches) and A to the K-th uppercase letter (gates). Any other letter from a-e or A-E in the grid behaves as a normal road (1 unit of time).

The next N lines contain the city grid.

Each line contains exactly M characters representing the cells of the grid.

The grid contains S as the starting position and X as the destination.

The input is guaranteed to satisfy all stated constraints. Each grid row contains exactly M characters, and the grid contains exactly one S and one X.

Output

Print a single integer:

 The minimum total time required to reach the destination X from the starting position S.

 Print -1 if the destination X cannot be reached.

Time Limit (secs)

1

Examples

Example 1

Input

8 12 3 2

S.FO..bF#A#M

.Fa.OM.....M

.##OM.#..#..

M.......##.F

.M...FF#..F.

.F.F.O..#M.M

..M#M.##MB#.

.#M.M..###.X

Output

22

Explanation

The city contains 8 rows and 12 columns. The person starts at S with a maximum oxygen capacity of 3.

The grid contains normal roads, flooded roads, muddy roads, oxygen shelters, switches, gates, and blocked roads.

While travelling, the person must manage the remaining oxygen, use switches when required to open gates, and choose roads based on their travel time.

After considering all valid routes, the minimum total time required to reach X is: 22

Example 2

Input

10 14 2 3

S..F......FF..

.FbF#.#.CM.MF.

#.FF.#..c..M..

.a...M.##M#...

.#.#...M.#.F.O

...M......F.FM

M....OM...##.#

F..#MF..F.#.A.

#....#...BOF#.

#.FF#...F.MM.X

Output

26

Explanation

The city contains 10 rows and 14 columns. The person starts at S with a maximum oxygen capacity of 2.

The grid contains multiple flooded and muddy roads, oxygen shelters, switches, gates, and blocked roads. The person must carefully choose a valid route while managing oxygen and activated switches.

Different routes may require different travel times. After considering all valid possibilities, the minimum total time required to reach X is: 26