Time Series
Problem Description

In an airport, a runway handles different activities such as landing, takeoff, reservations, and emergencies. The runway condition may change over time because of these activities, inspections, or unexpected blockages. The airport system continuously records these changes. Your task is to determine the runway condition at a given time.

An airport has one runway that handles different operations such as LANDING, TAKEOFF, RESERVE, and EMERGENCY. At any time, the runway can be in one of seven states: FREE, RESERVED, LANDING, TAKEOFF, INSPECTION, BLOCKED, or EMERGENCY.

Each operation occurs at a specific time and requires a certain duration to complete. Only one operation can use the runway at a time. If the runway is busy, the new operation waits until it gets a chance to use the runway.

Waiting operations are processed in the following priority order:

EMERGENCY > INSPECTION > LANDING > TAKEOFF > RESERVED

Waiting operations are selected according to their priority. If two waiting operations have the same priority, the operation that entered the system earlier is selected first. If both operations entered at the same time, their original input order is used. A paused operation retains its original priority and queue order. When the runway becomes available, the highest-priority waiting operation is selected, even if another operation was paused earlier.

An EMERGENCY has the highest priority. If an EMERGENCY arrives while a LANDING, TAKEOFF, RESERVED, or INSPECTION operation is running, the current operation is paused, and the EMERGENCY takes control of the runway. The paused operation retains its remaining duration and original queue order. An EMERGENCY cannot interrupt another running EMERGENCY. If the runway is already handling an EMERGENCY or is BLOCKED, the newly arriving EMERGENCY must wait. Once the runway becomes available, waiting operations are selected according to their priority.

Every completed LANDING or EMERGENCY generates one mandatory INSPECTION lasting exactly 2 time units. The INSPECTION is added to the waiting queue with INSPECTION priority. Waiting EMERGENCY operations have higher priority. Multiple INSPECTION operations follow their creation order when they have equal priority. Automatic inspections cannot be cancelled.

A BLOCK command makes the runway unavailable for its specified duration, even if the runway is FREE. Any running operation is paused and retains its remaining duration and original queue order. No operation, including EMERGENCY, can run during a BLOCK. If another BLOCK occurs while the runway is blocked, the blocked period is extended only if the new BLOCK ends later. After the blockage ends, waiting operations are selected according to priority.

A CANCEL command removes the specified waiting, paused, or running operation. A cancelled running operation stops immediately. If the operation does not exist, has not yet arrived, or has already completed, CANCEL has no effect. Cancelling an operation during BLOCK does not end the blockage. Automatic inspections cannot be cancelled. A cancelled LANDING or EMERGENCY does not generate an INSPECTION.

If multiple events occur at the same time, they are processed in the following order:

Completion / Block End

CANCEL

BLOCK

EMERGENCY

LANDING

TAKEOFF

RESERVED

T Query

The input commands may be given in any order, but they are processed according to their time. If multiple operations have the same time and priority, their original input order is used.

A command T time asks for the runway condition after all events at that time have been processed.

For every T query, print only one value:

2 - if the runway is FREE, RESERVED, LANDING, or TAKEOFF.

3 - if the runway is INSPECTION, BLOCKED, or EMERGENCY.

Paused operation: An operation paused by an EMERGENCY or BLOCK returns to the waiting queue with its remaining duration, original priority, and original queue order. It resumes only when it is the highest-priority waiting operation. If multiple waiting operations have the same priority, their original queue order is used.

Inspections: Each completed LANDING or EMERGENCY creates its own 2-unit INSPECTION. Inspections queue (earlier created first) and run one after another. Completed INSPECTION, TAKEOFF and RESERVATION create none.

Same-time order: At each timestamp, completions and block endings are processed first. If the runway becomes available, the highest-priority waiting operation starts immediately. Then commands are processed in this order: CANCEL, BLOCK, EMERGENCY, LAND, TAKEOFF, RESERVE. If multiple commands have the same timestamp and priority, their original input order is used. After processing these commands, the highest-priority waiting operation starts if the runway is available. Finally, all T queries at that timestamp are answered.
Then commands are processed in this order:

CANCEL, BLOCK, EMERGENCY, LAND, TAKEOFF, RESERVE.

 If multiple commands have the same timestamp and priority, their original input order is used. After processing these commands, the highest-priority waiting operation starts if the runway is available. Finally, all T queries at that timestamp are answered.

CANCEL: Removes a waiting, paused or running operation. A cancelled LANDING or EMERGENCY never completes, so it creates no INSPECTION. A cancelled running operation frees the runway immediately.

Constraints

1 <= N <= 100

0 <= time <= 150

1 <= duration <= 150

Every LAND, TAKEOFF, RESERVE, and EMERGENCY command

has a unique ID across the entire input.

Input

The first line contains an integer N, representing the total number of commands.

The next N lines contain one command each. A command can be one of the following:

LAND time id duration

TAKEOFF time id duration

RESERVE time id duration

EMERGENCY time id duration

BLOCK time duration

CANCEL time id

T time

Here:

time represents when the command occurs.

id represents the unique ID of an aircraft or reservation.

duration represents the number of time units required by the operation.

T represents a query for the runway condition at the given time.

The commands may be given in any time order.

Output

For each T query, print a single value on a new line representing the runway condition at the specified time.

Print:

2 - if the runway is in FREE, RESERVED, LANDING, or TAKEOFF state.

3 - if the runway is in INSPECTION, BLOCKED, or EMERGENCY state.

The output is printed for all T queries in chronological order.

Time Limit (secs)

1

Examples

Example 1

Input

10

LAND 0 A1 3

TAKEOFF 1 B1 2

T 0

T 2

T 3

T 4

T 5

T 6

T 7

T 8

Output

2

2

3

3

2

2

2

2

Explanation

At time 0, A1 starts LANDING. LANDING is a normal state, so the output is 2.

At time 1, B1 requests TAKEOFF. Since A1 is still using the runway, B1 waits.

At time 2, A1 is still LANDING, so the output is 2.

At time 3, A1 completes its landing. A mandatory INSPECTION of 2 time units starts. INSPECTION is a critical state, so the output is 3.

At time 4, the runway is still under INSPECTION, so the output is 3.

At time 5, the inspection ends and B1 starts TAKEOFF. TAKEOFF is a normal state, so the output is 2.

At time 6, B1 is still taking off, so the output is 2.

At time 7, B1 completes its takeoff and the runway becomes FREE. FREE is a normal state, so the output is 2.

At time 8, the runway remains FREE, so the output is 2.

Example 2

Input

20

T 20

LAND 0 A1 6

TAKEOFF 1 D1 3

T 1

EMERGENCY 2 E1 2

T 2

T 4

BLOCK 5 3

T 5

RESERVE 6 R1 2

BLOCK 7 3

T 8

CANCEL 9 D1

T 9

T 10

T 12

T 14

T 16

T 18

T 22

Output

2

3

3

3

3

3

3

2

2

3

2

2

2

Explanation

A1 starts LANDING at time 0.

At time 1, D1 requests TAKEOFF. A1 is using the runway, so D1 waits. The runway is in LANDING state, so the output is 2.

At time 2, emergency E1 arrives. It interrupts A1. A1 has 4 time units remaining. E1 starts immediately. Since EMERGENCY is a critical state, the output is 3.

At time 4, E1 completes and a mandatory INSPECTION starts. Therefore, the output is 3.

At time 5, the runway becomes BLOCKED. The running inspection is paused with 1 time unit remaining. BLOCKED is a critical state, so the output is 3.

At time 6, reservation R1 arrives and waits.

At time 7, another BLOCK occurs. This extends the blocked period until time 10.

At times 8 and 9, the runway is still BLOCKED, so the output is 3. At time 9, waiting operation D1 is cancelled.

At time 10, the block ends and the paused INSPECTION continues. Therefore, the output is 3.

After the inspection finishes, A1 continues its remaining LANDING time.

At times 12 and 14, A1 is LANDING, so the output is 2.

At time 15, A1 completes its landing and another mandatory INSPECTION starts.

At time 16, the runway is under INSPECTION, so the output is 3.

After the inspection finishes, R1 starts its RESERVATION.

At time 18, the runway is RESERVED, so the output is 2.

After R1 completes, the runway becomes FREE.

At times 20 and 22, the runway is FREE, so the output is 2.

Although T 20 appears before the other commands in the input, commands and queries are processed according to their time.

