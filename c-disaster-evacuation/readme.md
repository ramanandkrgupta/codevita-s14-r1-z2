Disaster Evacuation
Problem Description

After a major disaster strikes a city, an emergency response team must move as many residents as possible to designated evacuation centers before conditions become critical.

The city consists of several zones linked by a road network. Each zone holds a known number of residents awaiting evacuation, and some zones serve as evacuation centers, where residents are safe on arrival.

The evacuation is complicated, however, by the following constraints:

Road Capacity: Each road can carry only a limited number of people per time unit.
Travel Time: Traveling along each road takes a fixed amount of time.
Road Closures: As conditions worsen, some roads close at specified times and cannot be used for evacuation afterward.
Evacuation Center Capacity: Each evacuation center can hold only a maximum number of people.
Evacuation Deadline: The entire operation must finish within a fixed time limit.
City Network

The city consists of N zones connected by M one-way roads. Each zone is identified by a unique number from 1 to N, and each road connects a starting zone to a destination zone.

Each road links two zones and has these properties:

U: The zone where the road starts.
V: The zone where the road ends.
C: The maximum number of people who can enter the road per time unit.
T: The time needed to travel from zone U to zone V.
K: The closure time. A person can use the road only if they enter it before time K.
Roads are one-way, so a road from zone U to zone V does not necessarily allow travel from V back to U.

Evacuation centers are located in specific zones, and each has a maximum capacity.

Residents in different zones can start evacuating at the same time, and several routes can be used simultaneously.

Note: The sum of residential zones and evacuation-center zones is not necessarily equal to N. There may be intermediate zones which are not residential-zones or evacuation-centers.

A zone may contain both residents and one or more evacuation centers. Such residents may be admitted to a center in their own zone at time 0 without traveling, subject to the center capacity.

Evacuation Rules

The evacuation follows these rules:

Starting Population: Any zone may contain residents who need evacuation, and all of them are available at time 0. Residents are treated as individuals: the residents of a zone can be split across different roads and different entry times.
Road Capacity: A road with capacity C accepts at most C people in each time unit. For example, a road with capacity 5 can accept up to 5 people at time 0, another 5 at time 1, and so on.
Travel Time: A person who enters a road spends exactly T time units reaching the destination zone, and cannot leave the road or change route along the way.
Road Closure: A road with closure time K accepts people only at times strictly before K. Anyone who entered before the closure may finish the journey, even if they arrive after time K.
Intermediate Zones: Residents may pass through several zones on the way to an evacuation center, including zones that are not evacuation centers themselves.
Evacuation Centers: Each center can hold at most its specified capacity over the whole evacuation (this is a total, not a per-time-unit limit). Once it is full, no more residents can be evacuated to it.
No Re-evacuation: A resident who is admitted to an evacuation center is safely evacuated and is counted at most once. Passing through a zone that contains a center without being admitted to that center does not count as evacuation.
Evacuation Deadline: A resident counts as evacuated only if they are admitted to an evacuation center at a time less than or equal to H. Entering a road at a time t with t + T greater than H cannot lead to a successful evacuation.
Simultaneous Movement: Different groups can travel on different roads at the same time, but each road's capacity limit applies separately in every time unit.
Waiting: Residents may wait at any zone before entering another road. Waiting uses no road capacity, and a zone can hold an unlimited number of waiting residents.
Your Task

Find the maximum number of residents who can be evacuated to any evacuation center within the time limit.

Constraints

4 ≤ N ≤ 50

4 ≤ M ≤ 200

1 ≤ S, D ≤ 30

1 ≤ C ≤ 6

1 ≤ T ≤ 2

2 ≤ K ≤ 10

3 ≤ H ≤ 15

6 ≤ CAP ≤ 26

0 ≤ number of residents in each zone ≤ 26

All the times are measured in the same units, and time starts at 0. All times and resident counts are non-negative integers, and a resident may enter a road only at an integer time.

Input

The first line has four integers: N M S D

N – Count of zones in the city.
M – Count of directed roads.
S – Count of zones with residents.
D – Count of designated evacuation centers.
The second line has N integers; the i-th is the initial number of residents in zone i.

The next M lines describe the roads, each with five integers: U V C T K

U – Zone where the road starts.
V – Zone where the road ends.
C – Maximum number of people the road accepts per time unit.
T – Time needed to travel the road.
K – Time at which the road closes.
The next D lines describe the evacuation centers, each with two integers: Z CAP

Z – Zone where the evacuation center is located.
CAP – Maximum number of residents the center can hold.
The last line contains a single integer H, the maximum time available for the evacuation.

Output

Print one integer: the maximum number of residents who can be evacuated within the time limit.

Time Limit (secs)
1

Examples

Example 1

Input

5 6 3 2

10 8 6 0 0

1 3 4 2 5

2 3 3 1 4

3 4 3 2 10

3 5 2 1 10

1 4 2 4 8

2 5 2 3 7

4 7

5 6

5

Output

13

Explanation

The evacuation centers are:

Zone 4, with room for 7 residents.
Zone 5, with room for 6 residents.
The evacuation deadline is time 5.

One optimal arrangement is:

Zone 1 to Zone 4:

At time 0, 2 residents enter the direct road and arrive at time 4.
At time 1, another 2 enter and arrive at time 5.
Subtotal: 4 residents.

Zone 2 to Zone 5:

At time 0, 2 residents enter the direct road and arrive at time 3.
At time 1, another 2 enter and arrive at time 4.
At time 2, another 2 enter and arrive at time 5.
Subtotal: 6 residents.

Zone 3 to Zone 4:

At time 0, 3 residents enter the road to zone 4.
They arrive at time 2.
Subtotal: 3 residents.

Overall total: 4 + 6 + 3 = 13 residents.

Example 2

Input

4 4 2 1

5 4 0 0

1 3 2 1 3

2 3 2 1 2

3 4 3 1 5

1 4 1 2 3

4 7

3

Output

7

Explanation

The city has 4 zones, with 5 residents in zone 1 and 4 in zone 2. Zone 4 is the evacuation center and holds at most 7 residents. The evacuation deadline is time 3.

One possible arrangement is:

From zone 1:

At time 0, 2 residents go from zone 1 to zone 3 and arrive at time 1.
At time 1, the same 2 residents go from zone 3 to zone 4 and arrive at time 2.
At time 0, 1 more resident goes directly from zone 1 to zone 4 and arrives at time 2.
From zone 2:

At time 0, 2 residents go from zone 2 to zone 3 and arrive at time 1.
At time 1, 1 of them goes from zone 3 to zone 4 and arrives at time 2.
At time 2, the other resident goes from zone 3 to zone 4 and arrives at time 3.
At time 1, another 2 residents go from zone 2 to zone 3 and arrive at time 2. Both of them continue to zone 4 at time 2 and arrive at time 3.
The total number of residents evacuated is:

Zone 1: 3 residents.
Zone 2: 4 residents.
Overall total: 3 + 4 = 7 residents.

