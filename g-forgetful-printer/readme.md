Forgetful Printer
Problem Description

A printer processes a sequence of commands to construct a page of text. However, it does not behave like an ordinary printer. Certain characters automatically remove previously printed characters, some elements are invisible, and some characters can be protected from deletion.

The printer maintains an internal tape consisting of visible characters and invisible markers. It also maintains an undo history that allows previous successful operations to be reversed.

Printer Rules

The printer supports five types of commands.

1. PRINT c

The behavior depends on the character c:

Lowercase letter (a-z): Append the character to the end of the tape as a visible, unprotected character.
Uppercase letter (A-Z): First delete the rightmost unprotected visible character in the current segment, if one exists. Then append the uppercase character as a visible, unprotected character. If no eligible character exists, simply append the character.
# (Invisible marker): Append an invisible marker to the tape. It divides the tape into segments and cannot be removed by normal deletion operations.
~ (Automatic deletion): Delete the rightmost unprotected visible character in the current segment. The character ~ itself is never printed. This operation succeeds only if a character is deleted.
2. BACKSPACE

Delete the rightmost unprotected visible character in the current segment. If no eligible character exists, the operation fails. This is equivalent to PRINT ~.

3. LOCK

Toggle the protection status of the rightmost visible character in the current segment. Unlike deletion operations, LOCK also considers protected characters: if the rightmost visible character is already protected, LOCK makes it unprotected again (for example, LOCK followed by LOCK leaves the character unprotected).

An unprotected character becomes protected.
A protected character becomes unprotected.
If no visible character exists in the current segment, the operation fails.
Protection is independent of character case. Uppercase characters are not automatically protected.

4. ERASE k

Delete the k rightmost unprotected visible characters from the current segment. Protected characters are skipped and do not count toward k. If fewer than k unprotected characters exist in the current segment, delete all of them. The operation never crosses an invisible marker. It succeeds if at least one character is deleted; otherwise, it fails.

5. UNDO

Reverse the most recent successful operation that has not already been undone. Every successful PRINT (including PRINT #, and an uppercase PRINT even when it deleted nothing), LOCK, BACKSPACE, and ERASE is one undoable operation.

UNDO must restore the complete previous state, including deleted characters, inserted characters, protection statuses, and invisible markers.

Each successful operation is treated as one indivisible operation, even if it modifies multiple entries. Failed operations do not enter the undo history.

The UNDO command does not create a new history entry. If no successful operation remains to undo, it does nothing. There is no redo operation.

Additional Rules

All commands are processed in the given order.
The current segment is the portion of the tape after the rightmost invisible marker. If no invisible marker exists, the entire tape is the current segment.
Deletion operations never cross an invisible marker.
Protected characters are skipped during deletion searches.
Invisible markers cannot be deleted using BACKSPACE, ERASE, or automatic deletion.
An uppercase PRINT always appends its character, even if no character can be deleted.
BACKSPACE, PRINT ~, and ERASE k fail if they cannot delete any character.
Failed operations leave the tape unchanged and do not affect undo history.
Your Task

Your task is to simulate all commands and determine the final visible text. The final visible text may be empty.

Constraints

10 ≤ N ≤ 50000

In PRINT c, c is exactly one of: a lowercase letter (a-z), an uppercase letter (A-Z), #, or ~.

In ERASE k, k is an integer with 1 ≤ k ≤ 50000.

Input

The first line contains an integer N, the number of commands. If N = 0, there are no further lines.

The next N lines contain one command each, in one of the formats described in the Printer Rules. Tokens are separated by a single space, and the possible command lines are PRINT c, BACKSPACE, LOCK, ERASE k, and UNDO.

Output

Print the final visible text after all commands have been processed.

Only visible alphabetic characters should be printed.
Invisible markers must not appear.
Preserve the original order and case of all visible characters. If no visible characters remain, print an empty line.
Time Limit (secs)
1

Examples

Example 1

Input

10

PRINT a

PRINT b

PRINT C

LOCK

PRINT #

PRINT d

PRINT E

BACKSPACE

UNDO

UNDO

Output

aCd

Explanation

PRINT a, PRINT b: The page becomes ab.
PRINT C: Deletes b and appends C. Page: aC.
LOCK: Protects C.
PRINT #: Adds an invisible marker and starts a new segment.
PRINT d: Appends d. Page: aCd.
PRINT E: Deletes d and appends E. Page: aCE.
BACKSPACE: Deletes E. Page: aC.
First UNDO: Reverses BACKSPACE, restoring E. Page: aCE.
Second UNDO: Reverses PRINT E, restoring d. Page: aCd.
Therefore, the final output is aCd.

Example 2

Input

12

PRINT a

PRINT b

PRINT c

LOCK

PRINT D

PRINT #

PRINT e

PRINT f

LOCK

ERASE 3

UNDO

BACKSPACE

Output

acDf

Explanation

The first three commands produce abc.
LOCK protects c.
PRINT D deletes b and appends D. The page becomes acD.
PRINT # creates a new segment.
PRINT e and PRINT f append both characters. The page becomes acDef.
LOCK protects f.
ERASE 3 skips protected f and deletes e and stops at invisible marker, so a, c and D are untouched. The page becomes acDf.
UNDO restores e. The page becomes acDef.
BACKSPACE skips the protected f and deletes e. The page becomes acDf.
Therefore, the final output is acDf.