Tetrimino
Problem Description

Tetrimino is a block-placement game in which the objective is to construct a tower with the minimum possible height.

The game begins with an empty screen of H rows and W columns. The K blocks are released one at a time at the top of the screen, in the order defined below, and each falls vertically downward. Every block must be placed completely inside the screen, and the final height of the tower must be as small as possible.

Block Falling Rules

Each block appears at the top of the screen, and you must choose its horizontal position: the column of the screen over which the leftmost column of the block will fall (so the block occupies consecutive columns, all within columns 1 to W).
Each block can take one of the four orientations (an orientation whose width exceeds W or whose height exceeds H is not allowed):
Original, as given in the input
Rotated 1 time clockwise
Rotated 2 times clockwise
Rotated 3 times clockwise
Once a block starts falling, its horizontal position cannot be changed.
The block falls straight down from above the screen and stops at the first position where moving it one more row down would make it overlap one of the following (it cannot move sideways while falling, so it cannot enter a cavity that is covered by an overhang):
the ground, or
a previously placed block.
Scoring

The score is the height of the tower, i.e., the number of the highest occupied row, counted from the ground as row 1. Over all the possible choices of orientation and horizontal position for every block (blocks being released in the fixed order above), the goal is to obtain the minimum possible score.

Game Over Condition

If no choice of orientations and horizontal positions allows all blocks to be placed completely inside the screen (rows 1 to H, columns 1 to W), the game ends and the output is "GAME OVER!".

Objective

Choose the orientation and horizontal position of every block so that all blocks are placed and the final tower height (score) is the minimum possible.

Notes:

Each block is defined by a sequence of instructions using the four cardinal directions:
N (North), S (South), E (East), W (West)
Each direction is followed by a distance (e.g., N3, E5).

The instructions always form a closed rectilinear shape, which represents the block.
Constraints

10 ≤ H, W ≤ 20

2 ≤ K ≤ 11

The height and width of each block, in its original orientation, do not exceed H and W, respectively. A rotated block may exceed these limits, in which case that orientation cannot be used.

Input

The first line contains two space-separated integers, H and W, representing the height and width of the screen.

The second line contains a single integer K, representing the number of blocks.

Each of the next K lines contains the instructions for one block.

Output

A single integer representing the final score if all blocks are successfully placed,

OR

"GAME OVER!" if the blocks cannot all be placed.

Time Limit (secs)
1

Examples

Example 1

Input

10 10

3

N3E1S2E1S1W2

N3W1N1E3S1W1S3W1

N3W1N1E2S3E1S1W2

Output

3

Explanation

When the instructions have been executed from some specific coordinate, let's say, from (0, 0), the three blocks will be in the shape as below.

com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@751c5975:image1.png

com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@751c5975:image2.png

When the blocks start falling sequentially, there may be several ways of positioning in the screen. One of the ways is described below in which the blocks can be positioned to keep the height of the tower as small as possible. Here, to minimize the height of the tower, the second and third input blocks are rotated clockwise.

com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@751c5975:image3.gif

GIF 1: Illustration of example 1

Example 2

Input

10 10

2

N3E1S2E1S1W2

N10E10S10W10

Output

GAME OVER!

Explanation

When the blocks start falling sequentially, the first block can be placed inside the screen. However, the second block (10 × 10) cannot fit, because the first block already occupies part of the screen, whatever orientation it is placed in. Hence, the output of the game is GAME OVER!

com.tcs.cv.automata.ei.middleware.DocxToHtmlConverter@751c5975:image4.gif

GIF 2: Illustration of example 2