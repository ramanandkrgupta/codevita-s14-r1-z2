Mine Rescue
Problem Description

An underground mine contains several chambers connected by tunnels. A rescuer must manage limited oxygen, rescue all trapped workers, and handle tunnels that may collapse after use. The task is to find the minimum time required to rescue everyone and safely reach the exit.

An underground mine contains N chambers numbered from 1 to N. The chambers are connected by M bidirectional tunnels. A rescuer starts at chamber S with full oxygen capacity B and must rescue all trapped workers and finish at the exit chamber D.

Each tunnel is described by:

u v time oxygen

where:

u - First chamber

v - Second chamber

time - Time required to cross the tunnel

oxygen - required to cross the tunnel (this same amount is deducted from the rescuer's remaining oxygen after crossing)

All tunnels are bidirectional. A tunnel between u and v can be crossed in either direction with the same time and oxygen cost.

Every tunnel connects two different chambers (u ≠ v). There is at most one tunnel between any pair of chambers.

The rescuer can cross a tunnel only if the remaining oxygen is at least equal to the oxygen required by that tunnel. After crossing the tunnel, the required oxygen is deducted. The remaining oxygen may become exactly 0.

A tunnel requiring 0 oxygen can always be crossed, even when the rescuer has 0 remaining oxygen. A rescuer with 0 remaining oxygen cannot cross a tunnel requiring positive oxygen.

Some chambers are oxygen refill stations. Whenever the rescuer enters an oxygen station, including when passing through it, the remaining oxygen is immediately restored to the full capacity B.

The oxygen required by the tunnel is deducted first, and the refill happens afterwards. Therefore, the rescuer may arrive at a refill station with exactly 0 oxygen.

The rescuer always starts at chamber S with full oxygen B, whether or not S is a refill station.

Some chambers contain trapped workers. A worker is rescued immediately when the rescuer enters that chamber, including when passing through it. If the starting chamber S contains a worker, that worker is rescued immediately.

Some tunnels are collapsing tunnels. A collapsing tunnel can be crossed at most once during the entire rescue. After it is crossed in either direction, it collapses and cannot be used again from either side. Normal tunnels may be crossed multiple times.

The rescuer may visit the same chamber multiple times. Only crossing tunnels takes time. Rescuing workers and refilling oxygen take no time. The rescuer does not need to return to S.

The rescuer may visit or pass through the exit chamber D before rescuing all workers. Visiting D earlier does not end the rescue, and the rescuer may leave D and continue. The rescue is completed only when all trapped workers have been rescued and the rescuer is at chamber D.

The goal is to find the minimum total time required to rescue all trapped workers and reach the exit.

If completing the rescue is impossible, print -1.

Constraints

2 <= N <= 30

1 <= M <= 50

1 <= B <= 20

1 <= K <= 5

0 <= R <= N

0 <= C <= 5

K + C <= 10

1 <= time <= 100

0 <= oxygen <= B

1 <= u, v, S, D <= N

u ≠ v for every tunnel; at most one tunnel between any pair of chambers (so M <= N(N-1)/2)

All worker and refill station chambers are in the range 1 to N

Worker chambers are distinct; refill station chambers are distinct

Input

The first line contains four space-separated integers:

N M B K

where:

N - Number of chambers in the mine.

M - Number of tunnels.

B - Maximum oxygen capacity of the rescuer.

K - Number of trapped workers.

The next M lines contain four space-separated integers:

u v time oxygen

where:

u and v - Chambers connected by the tunnel.

time - Time required to cross the tunnel.

oxygen - Oxygen required to cross the tunnel (and deducted after crossing).

The next line contains K distinct space-separated integers representing the chambers containing trapped workers (no two workers are in the same chamber).

The next line contains an integer R, the number of oxygen refill stations.

The next line contains R distinct space-separated integers representing the chambers containing oxygen refill stations. If R = 0, this line is empty or absent.

The next line contains an integer C, the number of collapsing tunnels.

The next C lines contain two space-separated integers (if C = 0, no such lines are present):

u v

where u and v identify a collapsing tunnel. Every listed collapsing tunnel must exist among the M tunnels given earlier, and each collapsing tunnel is listed only once. A tunnel is identified by its unordered pair of chambers, so "u v" and "v u" denote the same tunnel.

The last line contains two space-separated integers:

S D

where:

S - Starting chamber.

D - Exit chamber.

Output

Print a single integer representing the minimum total time required to rescue all trapped workers and reach the exit chamber D.

Print -1 if it is impossible to rescue all workers and reach the exit.

Time Limit (secs)

1

Examples

Example 1

Input

6 7 10 1

1 2 3 4

2 3 2 3

3 4 2 4

2 4 6 5

4 5 3 2

5 6 2 3

3 6 7 6

4

1

3

1

2 4

1 6

Output

12

Explanation

The trapped worker is in chamber 4, and chamber 3 is an oxygen refill station.

The minimum-time valid route is:

1 -> 2 -> 3 -> 4 -> 5 -> 6

The rescuer reaches chamber 3 and the oxygen is refilled to 10.

The worker is rescued at chamber 4.

The collapsing tunnel 2 -> 4 is not used. Taking it directly from chamber 2 would leave only 1 oxygen at chamber 4, which is not enough to cross tunnel 4 -> 5 (requires 2 oxygen), and chamber 4 is not a refill station.

Total time = 3 + 2 + 2 + 3 + 2 = 12

Therefore, the output is 12.

Example 2

Input

7 9 9 2

1 2 2 3

2 3 2 4

3 4 3 4

2 5 4 5

5 4 2 2

4 6 2 3

6 7 2 3

3 6 6 5

5 7 8 6

3 5

2

4 5

2

2 3

3 6

1 7

Output

18

Explanation

The trapped workers are in chambers 3 and 5.

Chambers 4 and 5 are oxygen refill stations.

The minimum-time valid route is:

1 -> 2 -> 5 -> 4 -> 3 -> 4 -> 6 -> 7

The worker in chamber 5 is rescued first, and the oxygen is refilled.

The rescuer then reaches chamber 3 and rescues the second worker.

When chamber 4 is reached again, the oxygen is refilled before continuing toward the exit.

The collapsing tunnel 2 -> 3 is not used.

The collapsing tunnel 3 -> 6 is also not used.

Total time = 2 + 4 + 2 + 3 + 3 + 2 + 2 = 18

Therefore, the output is 18.