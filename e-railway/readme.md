Railway
Problem Description

Railways are one of the world's largest transportation networks, carrying passengers and cargo every day. Efficient train management is essential to ensure smooth and safe operations. Let's implement a Railway Management System to simulate train movement across the network.

A country's railway network consists of railway tracks, Junctions and exactly one Terminus. Several trains move across the network at the same time. Every train attempts to reach the Terminus using connected tracks. However, some tracks may be disconnected from the Terminus, making it impossible for trains on those tracks to reach it.

Network layout

Every track is a straight segment between two points. Tracks are connected only where they share an endpoint; tracks that cross without sharing an endpoint are not connected. Tracks have no direction, so a train may travel along a track either way.

The Terminus is the closed triangle formed by 3 tracks.

A Junction is a closed loop formed by exactly 4 tracks that shares no track with the Terminus or with another Junction.

Every other track is an ordinary track.

A position is an ordinary track, a Junction, or the Terminus. Two positions are adjacent if they share at least one point.

A train whose starting track is a side of a Junction starts inside that Junction. A train whose starting track is a side of the Terminus has already arrived.

Train Categories

There are three categories of train, in this priority order:

Super > Passenger > Mail Express

Clockwise Priority Rule

The priority rules determine the movement order among all trains that are able to move during the same second, even when they are moving towards different positions.

When category and entry-time priorities are equal, the train with the smaller clockwise approach angle receives higher priority.

A train's approach direction is the clockwise angle, measured from North (the +y direction), of the direction from the point where the train's track meets the contested position back along that track. A smaller angle means higher priority:

North (0°) > North-East (45°) > East (90°) > South-East (135°) > South (180°) > South-West (225°) > West (270°) > North-West (315°)

Tracks may point in any direction, so any angle from 0° up to (but not including) 360° is possible. The eight names above are reference points only; trains are always compared by the exact angle. For example, a train approaching at 27° has priority over one approaching at 45°.

Example: if two Mail Express trains compete, one approaching from the North and one from the East, the North train goes first.

Movement

Each move to an adjacent position takes exactly 1 second, whatever the length of the track or the size of the Junction.

An ordinary track holds at most 1 train. A Junction holds at most 2 trains. The Terminus has no limit.

Each ordinary track and each Junction releases at most one train per second.

Each second, a train either moves to the next position on its route or waits where it is.

Route

Each train follows a shortest route to the Terminus, measured by the minimum number of moves.

Every second, a train considers only adjacent positions whose shortest distance to the Terminus is exactly one less than its current position.

If multiple such positions exist, the train first prefers a position that is not full.

If several positions remain equally preferred, the connecting-track clockwise angle is compared. The position with the smaller angle is preferred.

If the angles are equal, the position with the lower internal number is chosen.

The route is not permanently fixed in advance. The next position is selected again whenever the train attempts to move, so available capacity can affect its choice.

Order of moves within one second

Repeat the following until no further train can move: among trains that have not yet moved this second, the highest-priority train that is able to move makes its move.

A train is able to move when all of these hold:

it is not at the Terminus;
its current position has not already released a train this second;
its next position has room. For the Terminus, this means no train has entered it yet this second.
Space freed by a move can be used by another train in the same second. Each train moves at most once per second.

Priority Rules for Entering a Junction and Terminus.

Category: Super > Passenger > Mail Express.

Approach direction (Clockwise Priority Rule): The train with the smaller clockwise bearing gets higher priority. The bearing is calculated using the train's current track, measured from the Junction it is approaching.

Lower track number: The train with the lower current track number gets higher priority.

Priority Rules for Exiting a Junction

Category: Super > Passenger > Mail Express.

Entry time (FCFS): The train that entered the Junction earlier gets higher priority. A train that started inside the Junction is considered to have entered at second 0.

Approach direction (Clockwise Priority Rule): The train with the smaller clockwise bearing gets higher priority. The bearing is calculated using the track on which the train entered the Junction. For a train that started inside the Junction, its starting track is used.

Lower track number: The train with the lower arrival track number gets higher priority. For a train that started inside the Junction, its starting track number is used.

Priority rules are applied in order: if Rule 1 is tied, apply Rule 2; if Rule 2 is also tied, apply Rule 3, and so on.

Junction Management Rules

A Junction lets a train in only while it holds fewer than 2 trains, and it releases at most one train per second. When several trains want to enter, or are waiting inside to leave, they are ordered using the priority rules above. A higher category always goes first, even over a train that entered the Junction earlier. Within the same category, the train that entered first leaves first. Trains that entered in the same second are ordered by the Clockwise Priority Rule.

Junction and Terminus

The Terminus admits at most one train per second. Platforms are numbered from 1 in the order trains enter the Terminus, and there is no limit on the number of platforms.

Delay: a train's delay is its arrival second minus the minimum number of seconds it would need with no other trains on the network (its number of moves along a shortest route).

Objective: simulate the network and report the platform and delay of the query train.

Guarantees

Train names are unique and the query train exists.

Every track number is between 1 and N.

The network contains exactly one 3-track loop (the Terminus).

A train occupies its whole starting track.

No two 4-track loops share a track, and no 4-track loop shares a track with the Terminus.

At most 2 trains can occupy any one Junction at a time.

Constraints

6 <= N <= 30

1 <= x1, y1 <= 25

1 <= x2, y2 <= 25

Input

The first line contains a single integer N, the number of tracks.

Each of the next N lines contains four integers separated by single spaces: x1 y1 x2 y2, the endpoints of a track. Tracks are numbered 1 to N in input order.

The next three lines list the Super, Passenger and Mail Express trains, in that order. Each entry consists of a train name containing uppercase English letters (A-Z), followed immediately by its starting track number, e.g. K22L23.

e.g. K22L23. A line containing NULL means there are no trains of that category.

For example, K22L23 represents two trains: K starts on track 22, and L starts on track 23

The last line contains the query train's name T.

Example K

Output

If the query train reaches the Terminus, print:

(PlatformNumber)P-(DelayTime)sec

where:

PlatformNumber is the platform assigned to the train at the Terminus.

DelayTime is the train's delay, as defined in the Problem Description.

sec represents delay time in seconds.

For example:

1P-0sec

indicates that the train was assigned to Platform 1 and experienced 0 seconds of delay.

If the query train's starting track is not connected to the Terminus, print:

-1

Time Limit (secs)

1

Examples

Example 1

Input

12

18 2 22 2

22 2 18 6

18 6 18 2

10 2 14 2

14 2 14 6

14 6 10 6

10 6 10 2

14 2 18 2

6 6 6 10

6 6 10 6

10 10 10 6

2 20 6 20

A8

B9

C10D11

D

Output

2P-0sec

Explanation

The Terminus is the triangle (18,2)-(22,2)-(18,6), formed by tracks 1-3. The Junction is the square (10,2)-(14,2)-(14,6)-(10,6), formed by tracks 4-7. Track 12 is not connected to anything and has no effect.

Train

Category

Start (direction of travel)

Minimum time

A

Super

track 8: (14,2) -> (18,2)

1 s

B

Passenger

track 9: (6,10) -> (6,6)

4 s

C

Mail Express

track 10: (6,6) -> (10,6)

3 s

D

Mail Express

track 11: (10,10) -> (10,6)

3 s

After 1 second

A enters the Terminus and gets Platform 1 -> A-1P-0sec.
C and D both reach the Junction. They are the same category, and D approaches from the North (0°) while C approaches from the West (270°), so D enters first. The Junction holds 2 trains, so C also enters.
Track 10 is now free, so B moves onto it: (6,6) -> (10,6).
After 2 seconds

The Junction releases one train. D and C entered in the same second, and D has the higher clockwise priority, so D leaves onto track 8: (14,2) -> (18,2).
That frees a space, so B enters the Junction.
C waits (total wait 1 s).
After 3 seconds

D enters the Terminus and gets Platform 2 -> D-2P-0sec (arrives at 3, minimum 3).
B (Passenger) outranks C (Mail Express) even though C entered earlier, so B leaves onto track 8.
C waits (total wait 2 s).
After 4 seconds

B enters the Terminus and gets Platform 3 -> B-3P-0sec.
C leaves the Junction onto track 8.
After 5 seconds

C enters the Terminus and gets Platform 4 -> C-4P-2sec.
The query train is D, so the output is 2P-0sec.

com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@aa752bb:image1.gif

Fig-1.1



Example 2

Input

14

10 2 14 2

14 2 14 6

14 6 10 6

10 6 10 2

10 6 10 10

10 6 6 6

14 6 16 4

16 4 16 2

16 4 16 6

16 4 18 6

18 2 18 6

18 6 22 6

22 6 18 2

6 2 10 2

A6B5E8

C14F7

D9

D

Output

6P-5sec

Explanation

Layout. As shown in Fig-1.2, the Terminus is the triangle (18,2)-(18,6)-(22,6), formed by tracks 11-13. The Junction is the square (10,2)-(14,2)-(14,6)-(10,6), formed by tracks 1-4. Point (16,4) is only a meeting point of tracks 7-10, not a Junction, so each of those tracks holds one train.

Train

Category

Start (direction of travel)

Minimum time

A

Super

track 6: (6,6) -> (10,6)

4 s

B

Super

track 5: (10,10) -> (10,6)

4 s

E

Super

track 8: (16,2) -> (16,4)

2 s

C

Passenger

track 14: (6,2) -> (10,2)

4 s

F

Passenger

track 7: (14,6) -> (16,4)

2 s

D

Mail Express

track 9: (16,6) -> (16,4)

2 s

After 1 second

B (North) and A (West) both enter the Junction, B first. The Junction is now full.
E moves onto track 10: (16,4) -> (18,6).
C cannot enter the full Junction.
F and D cannot enter track 10 because E is on it.
After 2 seconds

E enters the Terminus -> E-1P-0sec.
F (Passenger) beats D (Mail Express) onto track 10.
That frees track 7, so the Junction releases B onto it: (14,6) -> (16,4).
A must wait, because the Junction releases only one train per second.
A Junction space is now free, so C enters.
D waits.
After 3 seconds

F enters the Terminus -> F-2P-1sec.
B moves onto track 10.
A leaves the Junction onto track 7.
C and D wait.
After 4 seconds

B enters the Terminus -> B-3P-0sec.
A moves onto track 10.
C leaves the Junction onto track 7.
D waits.
After 5 seconds

A enters the Terminus -> A-4P-1sec.
C (Passenger) beats D onto track 10.
D waits.
After 6 seconds

C enters the Terminus -> C-5P-2sec.
D moves onto track 10.
After 7 seconds

D enters the Terminus -> D-6P-5sec.
D is processed last at every conflict because of its category. The query train is D, so the output is 6P-5sec.



com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@aa752bb:image2.gif

Fig-1.2