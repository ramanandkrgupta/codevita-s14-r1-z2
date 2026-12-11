import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class main {

  private static final int[] ROW_DELTAS = { -1, 1, 0, 0 };
  private static final int[] COL_DELTAS = { 0, 0, -1, 1 };

  private static int rows;
  private static int cols;
  private static int totalSteps;
  private static int coolingZoneCount;
  private static int totalCells;
  private static int midStep;

  private static char[] gridChars;
  private static int[][] neighbors;
  private static int[] cellParity;

  private static final long[] parityMask0 = new long[2];
  private static final long[] parityMask1 = new long[2];
  private static final long[] parityMask2 = new long[2];
  private static final long[] parityMask3 = new long[2];

  private static boolean[][] isUsable;
  private static int[][] incomingMask;
  private static int[][] outgoingMask;

  private static long[][] pastW0, pastW1, pastW2, pastW3;
  private static long[][] futureW0, futureW1, futureW2, futureW3;

  private static int validPathCount = 0;
  private static int[] uniquePath;
  private static int[] currentPath;

  private static final List<HalfPathEntry> halfPaths = new ArrayList<>();
  private static final Map<CellMask, Integer> halfPathIndexMap = new HashMap<>();
  private static final Map<CellMask, Boolean> checkedSecondHalf = new HashMap<>();
  private static final CellMask lookupKey = new CellMask(0L, 0L, 0L, 0L);

  private static final class CellMask {
    long w0, w1, w2, w3;

    CellMask(long w0, long w1, long w2, long w3) {
      this.w0 = w0;
      this.w1 = w1;
      this.w2 = w2;
      this.w3 = w3;
    }

    void set(long w0, long w1, long w2, long w3) {
      this.w0 = w0;
      this.w1 = w1;
      this.w2 = w2;
      this.w3 = w3;
    }

    @Override
    public int hashCode() {
      long h = w0 ^ (w1 * 0x9e3779b97f4a7c15L);
      h ^= (w2 * 0xbf58476d1ce4e5b9L);
      h ^= (w3 * 0x94d049bb133111ebL);
      h ^= (h >>> 30);
      h *= 0xbf58476d1ce4e5b9L;
      h ^= (h >>> 27);
      h *= 0x94d049bb133111ebL;
      h ^= (h >>> 31);
      return (int) (h ^ (h >>> 32));
    }

    @Override
    public boolean equals(Object obj) {
      if (this == obj)
        return true;
      if (!(obj instanceof CellMask))
        return false;
      CellMask other = (CellMask) obj;
      return w0 == other.w0 && w1 == other.w1 && w2 == other.w2 && w3 == other.w3;
    }
  }

  private static final class HalfPathEntry {
    final long w0, w1, w2, w3;
    final int[] steps;
    int count;

    HalfPathEntry(long w0, long w1, long w2, long w3, int[] steps) {
      this.w0 = w0;
      this.w1 = w1;
      this.w2 = w2;
      this.w3 = w3;
      this.steps = steps;
      this.count = 1;
    }

    boolean overlaps(long o0, long o1, long o2, long o3) {
      return ((w0 & o0) | (w1 & o1) | (w2 & o2) | (w3 & o3)) != 0L;
    }
  }

  private static final class FastScanner {
    private final BufferedInputStream input = new BufferedInputStream(System.in);
    private final byte[] buffer = new byte[1 << 14];
    private int pointer = 0;
    private int bytesRead = 0;

    private int readByte() throws IOException {
      if (pointer >= bytesRead) {
        bytesRead = input.read(buffer);
        pointer = 0;
        if (bytesRead <= 0)
          return -1;
      }
      return buffer[pointer++];
    }

    boolean hasNext() throws IOException {
      int c = readByte();
      while (c != -1 && c <= ' ') {
        c = readByte();
      }
      if (c == -1)
        return false;
      pointer--;
      return true;
    }

    int nextInt() throws IOException {
      int c = readByte();
      while (c != -1 && c <= ' ') {
        c = readByte();
      }
      int sign = 1;
      if (c == '-') {
        sign = -1;
        c = readByte();
      }
      int value = 0;
      while (c > ' ') {
        value = value * 10 + (c - '0');
        c = readByte();
      }
      return value * sign;
    }

    char nextChar() throws IOException {
      int c = readByte();
      while (c != -1 && c <= ' ') {
        c = readByte();
      }
      return (char) c;
    }
  }

  private static int bitCount(long w0, long w1, long w2, long w3) {
    return Long.bitCount(w0) + Long.bitCount(w1) + Long.bitCount(w2) + Long.bitCount(w3);
  }

  private static boolean hasEnoughParityCells(
      long avail0, long avail1, long avail2, long avail3,
      int startParity, int remainingSteps) {
    if (remainingSteps == 0)
      return true;
    int oppositeParity = 1 - startParity;
    int neededOpposite = (remainingSteps + 1) >>> 1;
    int neededSame = remainingSteps >>> 1;

    int oppCount = bitCount(
        avail0 & parityMask0[oppositeParity],
        avail1 & parityMask1[oppositeParity],
        avail2 & parityMask2[oppositeParity],
        avail3 & parityMask3[oppositeParity]);
    if (oppCount < neededOpposite)
      return false;

    int sameCount = bitCount(
        avail0 & parityMask0[startParity],
        avail1 & parityMask1[startParity],
        avail2 & parityMask2[startParity],
        avail3 & parityMask3[startParity]);
    return sameCount >= neededSame;
  }

  private static void collectLeftHalf(
      int step, int cell,
      long blocked0, long blocked1, long blocked2, long blocked3,
      long cur0, long cur1, long cur2, long cur3) {
    if (step == 1) {
      lookupKey.set(cur0, cur1, cur2, cur3);
      Integer existingIdx = halfPathIndexMap.get(lookupKey);
      if (existingIdx == null) {
        int[] savedSteps = new int[totalSteps + 1];
        System.arraycopy(currentPath, 1, savedSteps, 1, midStep - 1);
        halfPathIndexMap.put(new CellMask(cur0, cur1, cur2, cur3), halfPaths.size());
        halfPaths.add(new HalfPathEntry(cur0, cur1, cur2, cur3, savedSteps));
      } else {
        HalfPathEntry entry = halfPaths.get(existingIdx);
        if (entry.count < 2)
          entry.count = 2;
      }
      return;
    }

    if (!hasEnoughParityCells(
        pastW0[step][cell] & ~blocked0,
        pastW1[step][cell] & ~blocked1,
        pastW2[step][cell] & ~blocked2,
        pastW3[step][cell] & ~blocked3,
        cellParity[cell], step - 1)) {
      return;
    }

    int inMask = incomingMask[step][cell];
    for (int dir = 0; dir < 4; dir++) {
      if (((inMask >>> dir) & 1) == 0)
        continue;
      int prevCell = neighbors[cell][dir];
      if (((outgoingMask[step - 1][prevCell] >>> (dir ^ 1)) & 1) == 0)
        continue;

      int wordIdx = prevCell >>> 6;
      long bit = 1L << (prevCell & 63);
      long wordVal = (wordIdx == 0) ? blocked0 : (wordIdx == 1) ? blocked1 : (wordIdx == 2) ? blocked2 : blocked3;
      if ((wordVal & bit) != 0L)
        continue;

      currentPath[step - 1] = prevCell;
      collectLeftHalf(
          step - 1, prevCell,
          blocked0 | (wordIdx == 0 ? bit : 0L),
          blocked1 | (wordIdx == 1 ? bit : 0L),
          blocked2 | (wordIdx == 2 ? bit : 0L),
          blocked3 | (wordIdx == 3 ? bit : 0L),
          cur0 | (wordIdx == 0 ? bit : 0L),
          cur1 | (wordIdx == 1 ? bit : 0L),
          cur2 | (wordIdx == 2 ? bit : 0L),
          cur3 | (wordIdx == 3 ? bit : 0L));
    }
  }

  private static void collectRightHalf(
      int step, int cell,
      long blocked0, long blocked1, long blocked2, long blocked3,
      long cur0, long cur1, long cur2, long cur3) {
    if (step == totalSteps) {
      lookupKey.set(cur0, cur1, cur2, cur3);
      Integer existingIdx = halfPathIndexMap.get(lookupKey);
      if (existingIdx == null) {
        int[] savedSteps = new int[totalSteps + 1];
        System.arraycopy(currentPath, midStep + 1, savedSteps, midStep + 1, totalSteps - midStep);
        halfPathIndexMap.put(new CellMask(cur0, cur1, cur2, cur3), halfPaths.size());
        halfPaths.add(new HalfPathEntry(cur0, cur1, cur2, cur3, savedSteps));
      } else {
        HalfPathEntry entry = halfPaths.get(existingIdx);
        if (entry.count < 2)
          entry.count = 2;
      }
      return;
    }

    if (!hasEnoughParityCells(
        futureW0[step][cell] & ~blocked0,
        futureW1[step][cell] & ~blocked1,
        futureW2[step][cell] & ~blocked2,
        futureW3[step][cell] & ~blocked3,
        cellParity[cell], totalSteps - step)) {
      return;
    }

    int outMask = outgoingMask[step][cell];
    for (int dir = 0; dir < 4; dir++) {
      if (((outMask >>> dir) & 1) == 0)
        continue;
      int nextCell = neighbors[cell][dir];
      if (((incomingMask[step + 1][nextCell] >>> (dir ^ 1)) & 1) == 0)
        continue;

      int wordIdx = nextCell >>> 6;
      long bit = 1L << (nextCell & 63);
      long wordVal = (wordIdx == 0) ? blocked0 : (wordIdx == 1) ? blocked1 : (wordIdx == 2) ? blocked2 : blocked3;
      if ((wordVal & bit) != 0L)
        continue;

      currentPath[step + 1] = nextCell;
      collectRightHalf(
          step + 1, nextCell,
          blocked0 | (wordIdx == 0 ? bit : 0L),
          blocked1 | (wordIdx == 1 ? bit : 0L),
          blocked2 | (wordIdx == 2 ? bit : 0L),
          blocked3 | (wordIdx == 3 ? bit : 0L),
          cur0 | (wordIdx == 0 ? bit : 0L),
          cur1 | (wordIdx == 1 ? bit : 0L),
          cur2 | (wordIdx == 2 ? bit : 0L),
          cur3 | (wordIdx == 3 ? bit : 0L));
    }
  }

  private static void matchRightHalf(
      int step, int cell, int midCell,
      long blocked0, long blocked1, long blocked2, long blocked3,
      long cur0, long cur1, long cur2, long cur3) {
    if (validPathCount >= 2)
      return;

    if (step == totalSteps) {
      lookupKey.set(cur0, cur1, cur2, cur3);
      Boolean previousMatch = checkedSecondHalf.get(lookupKey);
      if (previousMatch != null) {
        if (previousMatch)
          validPathCount = 2;
        return;
      }

      boolean matched = false;
      for (int i = 0; i < halfPaths.size(); i++) {
        HalfPathEntry leftEntry = halfPaths.get(i);
        if (!leftEntry.overlaps(cur0, cur1, cur2, cur3)) {
          matched = true;
          validPathCount += leftEntry.count;
          if (validPathCount == 1) {
            System.arraycopy(leftEntry.steps, 1, uniquePath, 1, midStep - 1);
            uniquePath[midStep] = midCell;
            System.arraycopy(currentPath, midStep + 1, uniquePath, midStep + 1, totalSteps - midStep);
          } else {
            return;
          }
        }
      }
      checkedSecondHalf.put(new CellMask(cur0, cur1, cur2, cur3), matched);
      return;
    }

    if (!hasEnoughParityCells(
        futureW0[step][cell] & ~blocked0,
        futureW1[step][cell] & ~blocked1,
        futureW2[step][cell] & ~blocked2,
        futureW3[step][cell] & ~blocked3,
        cellParity[cell], totalSteps - step)) {
      return;
    }

    int outMask = outgoingMask[step][cell];
    for (int dir = 0; dir < 4; dir++) {
      if (((outMask >>> dir) & 1) == 0)
        continue;
      int nextCell = neighbors[cell][dir];
      if (((incomingMask[step + 1][nextCell] >>> (dir ^ 1)) & 1) == 0)
        continue;

      int wordIdx = nextCell >>> 6;
      long bit = 1L << (nextCell & 63);
      long wordVal = (wordIdx == 0) ? blocked0 : (wordIdx == 1) ? blocked1 : (wordIdx == 2) ? blocked2 : blocked3;
      if ((wordVal & bit) != 0L)
        continue;

      currentPath[step + 1] = nextCell;
      matchRightHalf(
          step + 1, nextCell, midCell,
          blocked0 | (wordIdx == 0 ? bit : 0L),
          blocked1 | (wordIdx == 1 ? bit : 0L),
          blocked2 | (wordIdx == 2 ? bit : 0L),
          blocked3 | (wordIdx == 3 ? bit : 0L),
          cur0 | (wordIdx == 0 ? bit : 0L),
          cur1 | (wordIdx == 1 ? bit : 0L),
          cur2 | (wordIdx == 2 ? bit : 0L),
          cur3 | (wordIdx == 3 ? bit : 0L));
      if (validPathCount >= 2)
        return;
    }
  }

  private static void matchLeftHalf(
      int step, int cell, int midCell,
      long blocked0, long blocked1, long blocked2, long blocked3,
      long cur0, long cur1, long cur2, long cur3) {
    if (validPathCount >= 2)
      return;

    if (step == 1) {
      lookupKey.set(cur0, cur1, cur2, cur3);
      Boolean previousMatch = checkedSecondHalf.get(lookupKey);
      if (previousMatch != null) {
        if (previousMatch)
          validPathCount = 2;
        return;
      }

      boolean matched = false;
      for (int i = 0; i < halfPaths.size(); i++) {
        HalfPathEntry rightEntry = halfPaths.get(i);
        if (!rightEntry.overlaps(cur0, cur1, cur2, cur3)) {
          matched = true;
          validPathCount += rightEntry.count;
          if (validPathCount == 1) {
            System.arraycopy(currentPath, 1, uniquePath, 1, midStep - 1);
            uniquePath[midStep] = midCell;
            System.arraycopy(rightEntry.steps, midStep + 1, uniquePath, midStep + 1, totalSteps - midStep);
          } else {
            return;
          }
        }
      }
      checkedSecondHalf.put(new CellMask(cur0, cur1, cur2, cur3), matched);
      return;
    }

    if (!hasEnoughParityCells(
        pastW0[step][cell] & ~blocked0,
        pastW1[step][cell] & ~blocked1,
        pastW2[step][cell] & ~blocked2,
        pastW3[step][cell] & ~blocked3,
        cellParity[cell], step - 1)) {
      return;
    }

    int inMask = incomingMask[step][cell];
    for (int dir = 0; dir < 4; dir++) {
      if (((inMask >>> dir) & 1) == 0)
        continue;
      int prevCell = neighbors[cell][dir];
      if (((outgoingMask[step - 1][prevCell] >>> (dir ^ 1)) & 1) == 0)
        continue;

      int wordIdx = prevCell >>> 6;
      long bit = 1L << (prevCell & 63);
      long wordVal = (wordIdx == 0) ? blocked0 : (wordIdx == 1) ? blocked1 : (wordIdx == 2) ? blocked2 : blocked3;
      if ((wordVal & bit) != 0L)
        continue;

      currentPath[step - 1] = prevCell;
      matchLeftHalf(
          step - 1, prevCell, midCell,
          blocked0 | (wordIdx == 0 ? bit : 0L),
          blocked1 | (wordIdx == 1 ? bit : 0L),
          blocked2 | (wordIdx == 2 ? bit : 0L),
          blocked3 | (wordIdx == 3 ? bit : 0L),
          cur0 | (wordIdx == 0 ? bit : 0L),
          cur1 | (wordIdx == 1 ? bit : 0L),
          cur2 | (wordIdx == 2 ? bit : 0L),
          cur3 | (wordIdx == 3 ? bit : 0L));
      if (validPathCount >= 2)
        return;
    }
  }

  public static void main(String[] args) throws IOException {
    FastScanner scanner = new FastScanner();
    if (!scanner.hasNext())
      return;

    rows = scanner.nextInt();
    cols = scanner.nextInt();
    totalCells = rows * cols;
    gridChars = new char[totalCells];

    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        gridChars[r * cols + c] = scanner.nextChar();
      }
    }

    totalSteps = scanner.nextInt();
    coolingZoneCount = scanner.nextInt();

    int[][] coverageCount = new int[totalSteps + 1][totalCells];
    for (int i = 0; i < coolingZoneCount; i++) {
      int activationTime = scanner.nextInt();
      int topRow = scanner.nextInt() - 1;
      int leftCol = scanner.nextInt() - 1;
      int bottomRow = scanner.nextInt() - 1;
      int rightCol = scanner.nextInt() - 1;

      int zoneArea = (bottomRow - topRow + 1) * (rightCol - leftCol + 1);
      int endTime = (zoneArea > 4) ? Math.min(totalSteps, activationTime + 1) : activationTime;

      for (int step = activationTime; step <= endTime; step++) {
        for (int r = topRow; r <= bottomRow; r++) {
          int rowOffset = r * cols;
          for (int c = leftCol; c <= rightCol; c++) {
            coverageCount[step][rowOffset + c]++;
          }
        }
      }
    }

    if (totalSteps > totalCells) {
      System.out.print("Impossible");
      return;
    }

    isUsable = new boolean[totalSteps + 1][totalCells];
    for (int step = 1; step <= totalSteps; step++) {
      for (int cell = 0; cell < totalCells; cell++) {
        isUsable[step][cell] = (coverageCount[step][cell] <= 1);
      }
    }

    if (totalSteps == 1) {
      int safeCount = 0;
      int onlySafeCell = -1;
      for (int cell = 0; cell < totalCells; cell++) {
        if (isUsable[1][cell]) {
          safeCount++;
          onlySafeCell = cell;
        }
      }
      if (safeCount == 1) {
        System.out.print(gridChars[onlySafeCell]);
      } else {
        System.out.print("Impossible");
      }
      return;
    }

    neighbors = new int[totalCells][4];
    cellParity = new int[totalCells];
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        int cell = r * cols + c;
        int parity = (r + c) & 1;
        cellParity[cell] = parity;

        int wordIdx = cell >>> 6;
        long bit = 1L << (cell & 63);
        if (wordIdx == 0)
          parityMask0[parity] |= bit;
        else if (wordIdx == 1)
          parityMask1[parity] |= bit;
        else if (wordIdx == 2)
          parityMask2[parity] |= bit;
        else
          parityMask3[parity] |= bit;

        for (int dir = 0; dir < 4; dir++) {
          int nextRow = r + ROW_DELTAS[dir];
          int nextCol = c + COL_DELTAS[dir];
          if (nextRow >= 0 && nextRow < rows && nextCol >= 0 && nextCol < cols) {
            neighbors[cell][dir] = nextRow * cols + nextCol;
          } else {
            neighbors[cell][dir] = -1;
          }
        }
      }
    }

    incomingMask = new int[totalSteps + 1][totalCells];
    outgoingMask = new int[totalSteps + 1][totalCells];
    pastW0 = new long[totalSteps + 1][totalCells];
    pastW1 = new long[totalSteps + 1][totalCells];
    pastW2 = new long[totalSteps + 1][totalCells];
    pastW3 = new long[totalSteps + 1][totalCells];
    futureW0 = new long[totalSteps + 1][totalCells];
    futureW1 = new long[totalSteps + 1][totalCells];
    futureW2 = new long[totalSteps + 1][totalCells];
    futureW3 = new long[totalSteps + 1][totalCells];

    boolean changed = true;
    while (changed) {
      changed = false;

      for (int step = 1; step <= totalSteps; step++) {
        for (int cell = 0; cell < totalCells; cell++) {
          incomingMask[step][cell] = 0;
          outgoingMask[step][cell] = 0;
        }
      }

      for (int cell = 0; cell < totalCells; cell++) {
        if (!isUsable[1][cell])
          continue;
        for (int dir = 0; dir < 4; dir++) {
          int nextCell = neighbors[cell][dir];
          if (nextCell != -1 && isUsable[2][nextCell]) {
            incomingMask[2][nextCell] |= (1 << (dir ^ 1));
          }
        }
      }
      for (int step = 2; step < totalSteps; step++) {
        for (int cell = 0; cell < totalCells; cell++) {
          if (!isUsable[step][cell] || incomingMask[step][cell] == 0)
            continue;
          int inMask = incomingMask[step][cell];
          for (int dir = 0; dir < 4; dir++) {
            if ((inMask & ~(1 << dir)) == 0)
              continue;
            int nextCell = neighbors[cell][dir];
            if (nextCell != -1 && isUsable[step + 1][nextCell]) {
              incomingMask[step + 1][nextCell] |= (1 << (dir ^ 1));
            }
          }
        }
      }

      for (int cell = 0; cell < totalCells; cell++) {
        if (!isUsable[totalSteps - 1][cell])
          continue;
        for (int dir = 0; dir < 4; dir++) {
          int nextCell = neighbors[cell][dir];
          if (nextCell != -1 && isUsable[totalSteps][nextCell]) {
            outgoingMask[totalSteps - 1][cell] |= (1 << dir);
          }
        }
      }
      for (int step = totalSteps - 2; step >= 1; step--) {
        for (int cell = 0; cell < totalCells; cell++) {
          if (!isUsable[step][cell])
            continue;
          for (int dir = 0; dir < 4; dir++) {
            int nextCell = neighbors[cell][dir];
            if (nextCell != -1 && isUsable[step + 1][nextCell]
                && (outgoingMask[step + 1][nextCell] & ~(1 << (dir ^ 1))) != 0) {
              outgoingMask[step][cell] |= (1 << dir);
            }
          }
        }
      }

      for (int step = 1; step <= totalSteps; step++) {
        for (int cell = 0; cell < totalCells; cell++) {
          if (!isUsable[step][cell])
            continue;
          boolean valid;
          if (step == 1) {
            valid = outgoingMask[1][cell] != 0;
          } else if (step == totalSteps) {
            valid = incomingMask[totalSteps][cell] != 0;
          } else {
            int inMask = incomingMask[step][cell];
            int outMask = outgoingMask[step][cell];
            valid = (inMask != 0 && outMask != 0
                && !((inMask == outMask) && ((inMask & (inMask - 1)) == 0)));
          }
          if (!valid) {
            isUsable[step][cell] = false;
            changed = true;
          }
        }
      }
      if (changed)
        continue;

      for (int cell = 0; cell < totalCells; cell++) {
        pastW0[1][cell] = pastW1[1][cell] = pastW2[1][cell] = pastW3[1][cell] = 0L;
        if (isUsable[1][cell]) {
          int wordIdx = cell >>> 6;
          long bit = 1L << (cell & 63);
          if (wordIdx == 0)
            pastW0[1][cell] = bit;
          else if (wordIdx == 1)
            pastW1[1][cell] = bit;
          else if (wordIdx == 2)
            pastW2[1][cell] = bit;
          else
            pastW3[1][cell] = bit;
        }
      }
      for (int step = 2; step <= totalSteps; step++) {
        for (int cell = 0; cell < totalCells; cell++) {
          if (!isUsable[step][cell]) {
            pastW0[step][cell] = pastW1[step][cell] = pastW2[step][cell] = pastW3[step][cell] = 0L;
            continue;
          }
          int wordIdx = cell >>> 6;
          long bit = 1L << (cell & 63);
          long w0 = (wordIdx == 0) ? bit : 0L;
          long w1 = (wordIdx == 1) ? bit : 0L;
          long w2 = (wordIdx == 2) ? bit : 0L;
          long w3 = (wordIdx == 3) ? bit : 0L;

          int inMask = incomingMask[step][cell];
          for (int dir = 0; dir < 4; dir++) {
            if (((inMask >>> dir) & 1) == 0)
              continue;
            int prevCell = neighbors[cell][dir];
            if (((outgoingMask[step - 1][prevCell] >>> (dir ^ 1)) & 1) != 0) {
              w0 |= pastW0[step - 1][prevCell];
              w1 |= pastW1[step - 1][prevCell];
              w2 |= pastW2[step - 1][prevCell];
              w3 |= pastW3[step - 1][prevCell];
            }
          }
          pastW0[step][cell] = w0;
          pastW1[step][cell] = w1;
          pastW2[step][cell] = w2;
          pastW3[step][cell] = w3;
        }
      }

      for (int cell = 0; cell < totalCells; cell++) {
        futureW0[totalSteps][cell] = futureW1[totalSteps][cell] = 0L;
        futureW2[totalSteps][cell] = futureW3[totalSteps][cell] = 0L;
        if (isUsable[totalSteps][cell]) {
          int wordIdx = cell >>> 6;
          long bit = 1L << (cell & 63);
          if (wordIdx == 0)
            futureW0[totalSteps][cell] = bit;
          else if (wordIdx == 1)
            futureW1[totalSteps][cell] = bit;
          else if (wordIdx == 2)
            futureW2[totalSteps][cell] = bit;
          else
            futureW3[totalSteps][cell] = bit;
        }
      }
      for (int step = totalSteps - 1; step >= 1; step--) {
        for (int cell = 0; cell < totalCells; cell++) {
          if (!isUsable[step][cell]) {
            futureW0[step][cell] = futureW1[step][cell] = 0L;
            futureW2[step][cell] = futureW3[step][cell] = 0L;
            continue;
          }
          int wordIdx = cell >>> 6;
          long bit = 1L << (cell & 63);
          long w0 = (wordIdx == 0) ? bit : 0L;
          long w1 = (wordIdx == 1) ? bit : 0L;
          long w2 = (wordIdx == 2) ? bit : 0L;
          long w3 = (wordIdx == 3) ? bit : 0L;

          int outMask = outgoingMask[step][cell];
          for (int dir = 0; dir < 4; dir++) {
            if (((outMask >>> dir) & 1) == 0)
              continue;
            int nextCell = neighbors[cell][dir];
            if (((incomingMask[step + 1][nextCell] >>> (dir ^ 1)) & 1) != 0) {
              w0 |= futureW0[step + 1][nextCell];
              w1 |= futureW1[step + 1][nextCell];
              w2 |= futureW2[step + 1][nextCell];
              w3 |= futureW3[step + 1][nextCell];
            }
          }
          futureW0[step][cell] = w0;
          futureW1[step][cell] = w1;
          futureW2[step][cell] = w2;
          futureW3[step][cell] = w3;
        }
      }

      for (int step = 1; step <= totalSteps; step++) {
        int remainingInclusive = totalSteps - step + 1;
        for (int cell = 0; cell < totalCells; cell++) {
          if (!isUsable[step][cell])
            continue;
          int parity = cellParity[cell];
          int oppositeParity = 1 - parity;

          boolean valid = true;
          if (bitCount(
              pastW0[step][cell] & parityMask0[parity],
              pastW1[step][cell] & parityMask1[parity],
              pastW2[step][cell] & parityMask2[parity],
              pastW3[step][cell] & parityMask3[parity]) < (step + 1) / 2
              || bitCount(
                  pastW0[step][cell] & parityMask0[oppositeParity],
                  pastW1[step][cell] & parityMask1[oppositeParity],
                  pastW2[step][cell] & parityMask2[oppositeParity],
                  pastW3[step][cell] & parityMask3[oppositeParity]) < step / 2) {
            valid = false;
          }

          if (valid && (bitCount(
              futureW0[step][cell] & parityMask0[parity],
              futureW1[step][cell] & parityMask1[parity],
              futureW2[step][cell] & parityMask2[parity],
              futureW3[step][cell] & parityMask3[parity]) < (remainingInclusive + 1) / 2
              || bitCount(
                  futureW0[step][cell] & parityMask0[oppositeParity],
                  futureW1[step][cell] & parityMask1[oppositeParity],
                  futureW2[step][cell] & parityMask2[oppositeParity],
                  futureW3[step][cell] & parityMask3[oppositeParity]) < remainingInclusive / 2)) {
            valid = false;
          }

          if (valid && bitCount(
              pastW0[step][cell] | futureW0[step][cell],
              pastW1[step][cell] | futureW1[step][cell],
              pastW2[step][cell] | futureW2[step][cell],
              pastW3[step][cell] | futureW3[step][cell]) < totalSteps) {
            valid = false;
          }

          if (!valid) {
            isUsable[step][cell] = false;
            changed = true;
          }
        }
      }

      for (int step = 1; step <= totalSteps; step++) {
        int usableCount = 0;
        int onlyCell = -1;
        for (int cell = 0; cell < totalCells; cell++) {
          if (isUsable[step][cell]) {
            usableCount++;
            onlyCell = cell;
          }
        }
        if (usableCount == 0) {
          System.out.print("Impossible");
          return;
        }
        if (usableCount == 1) {
          for (int otherStep = 1; otherStep <= totalSteps; otherStep++) {
            if (otherStep != step && isUsable[otherStep][onlyCell]) {
              isUsable[otherStep][onlyCell] = false;
              changed = true;
            }
          }
        }
      }
    }

    midStep = (1 + totalSteps) / 2;
    uniquePath = new int[totalSteps + 1];
    currentPath = new int[totalSteps + 1];

    for (int midCell = 0; midCell < totalCells && validPathCount < 2; midCell++) {
      if (!isUsable[midStep][midCell])
        continue;

      halfPaths.clear();
      halfPathIndexMap.clear();
      checkedSecondHalf.clear();

      int wordIdx = midCell >>> 6;
      long midBit = 1L << (midCell & 63);
      long midW0 = (wordIdx == 0) ? midBit : 0L;
      long midW1 = (wordIdx == 1) ? midBit : 0L;
      long midW2 = (wordIdx == 2) ? midBit : 0L;
      long midW3 = (wordIdx == 3) ? midBit : 0L;

      int pastCount = bitCount(
          pastW0[midStep][midCell], pastW1[midStep][midCell],
          pastW2[midStep][midCell], pastW3[midStep][midCell]);
      int futureCount = bitCount(
          futureW0[midStep][midCell], futureW1[midStep][midCell],
          futureW2[midStep][midCell], futureW3[midStep][midCell]);

      currentPath[midStep] = midCell;

      if (pastCount <= futureCount) {
        collectLeftHalf(midStep, midCell, midW0, midW1, midW2, midW3, 0L, 0L, 0L, 0L);
        if (halfPaths.isEmpty())
          continue;

        HalfPathEntry first = halfPaths.get(0);
        long inter0 = first.w0, inter1 = first.w1, inter2 = first.w2, inter3 = first.w3;
        long union0 = first.w0, union1 = first.w1, union2 = first.w2, union3 = first.w3;
        for (int i = 1; i < halfPaths.size(); i++) {
          HalfPathEntry e = halfPaths.get(i);
          inter0 &= e.w0;
          inter1 &= e.w1;
          inter2 &= e.w2;
          inter3 &= e.w3;
          union0 |= e.w0;
          union1 |= e.w1;
          union2 |= e.w2;
          union3 |= e.w3;
        }

        if (bitCount(
            union0 | futureW0[midStep][midCell],
            union1 | futureW1[midStep][midCell],
            union2 | futureW2[midStep][midCell],
            union3 | futureW3[midStep][midCell]) < totalSteps) {
          continue;
        }

        matchRightHalf(
            midStep, midCell, midCell,
            inter0 | midW0, inter1 | midW1, inter2 | midW2, inter3 | midW3,
            0L, 0L, 0L, 0L);
      } else {
        collectRightHalf(midStep, midCell, midW0, midW1, midW2, midW3, 0L, 0L, 0L, 0L);
        if (halfPaths.isEmpty())
          continue;

        HalfPathEntry first = halfPaths.get(0);
        long inter0 = first.w0, inter1 = first.w1, inter2 = first.w2, inter3 = first.w3;
        long union0 = first.w0, union1 = first.w1, union2 = first.w2, union3 = first.w3;
        for (int i = 1; i < halfPaths.size(); i++) {
          HalfPathEntry e = halfPaths.get(i);
          inter0 &= e.w0;
          inter1 &= e.w1;
          inter2 &= e.w2;
          inter3 &= e.w3;
          union0 |= e.w0;
          union1 |= e.w1;
          union2 |= e.w2;
          union3 |= e.w3;
        }

        if (bitCount(
            union0 | pastW0[midStep][midCell],
            union1 | pastW1[midStep][midCell],
            union2 | pastW2[midStep][midCell],
            union3 | pastW3[midStep][midCell]) < totalSteps) {
          continue;
        }

        matchLeftHalf(
            midStep, midCell, midCell,
            inter0 | midW0, inter1 | midW1, inter2 | midW2, inter3 | midW3,
            0L, 0L, 0L, 0L);
      }
    }

    if (validPathCount == 1) {
      StringBuilder answer = new StringBuilder(totalSteps);
      for (int step = 1; step <= totalSteps; step++) {
        answer.append(gridChars[uniquePath[step]]);
      }
      System.out.print(answer);
    } else {
      System.out.print("Impossible");
    }
  }
}
