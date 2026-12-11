import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.Arrays;

public class Main {

    private static int[] leftChild;
    private static int[] rightChild;
    private static int[] unprotCnt;
    private static int[] protCnt;
    private static boolean[] lazyClear;
    private static char[] leafChar;
    private static int nodeCount = 1; // Node 0 is the empty sentinel node

    private static void initPool(int initialCapacity) {
        leftChild = new int[initialCapacity];
        rightChild = new int[initialCapacity];
        unprotCnt = new int[initialCapacity];
        protCnt = new int[initialCapacity];
        lazyClear = new boolean[initialCapacity];
        leafChar = new char[initialCapacity];
    }

    private static int newNode() {
        if (nodeCount == leftChild.length) {
            int nextCapacity = leftChild.length << 1;
            leftChild = Arrays.copyOf(leftChild, nextCapacity);
            rightChild = Arrays.copyOf(rightChild, nextCapacity);
            unprotCnt = Arrays.copyOf(unprotCnt, nextCapacity);
            protCnt = Arrays.copyOf(protCnt, nextCapacity);
            lazyClear = Arrays.copyOf(lazyClear, nextCapacity);
            leafChar = Arrays.copyOf(leafChar, nextCapacity);
        }
        return nodeCount++;
    }

    private static int makeInternal(int lc, int rc) {
        int node = newNode();
        leftChild[node] = lc;
        rightChild[node] = rc;
        unprotCnt[node] = unprotCnt[lc] + unprotCnt[rc];
        protCnt[node] = protCnt[lc] + protCnt[rc];
        lazyClear[node] = false;
        return node;
    }

    private static int applyClear(int node) {
        if (node == 0 || unprotCnt[node] == 0) {
            return node;
        }
        int lc = leftChild[node];
        int rc = rightChild[node];
        int pCnt = protCnt[node];
        char ch = leafChar[node];

        int copy = newNode();
        leftChild[copy] = lc;
        rightChild[copy] = rc;
        unprotCnt[copy] = 0;
        protCnt[copy] = pCnt;
        lazyClear[copy] = true;
        leafChar[copy] = ch;
        return copy;
    }

    private static int setLeaf(int node, int tl, int tr, int pos, char ch, int uCnt, int pCnt) {
        if (tl == tr) {
            int copy = newNode();
            unprotCnt[copy] = uCnt;
            protCnt[copy] = pCnt;
            lazyClear[copy] = false;
            leafChar[copy] = ch;
            return copy;
        }
        int lc = leftChild[node];
        int rc = rightChild[node];
        if (lazyClear[node]) {
            lc = applyClear(lc);
            rc = applyClear(rc);
        }
        int mid = (tl + tr) >>> 1;
        if (pos <= mid) {
            lc = setLeaf(lc, tl, mid, pos, ch, uCnt, pCnt);
        } else {
            rc = setLeaf(rc, mid + 1, tr, pos, ch, uCnt, pCnt);
        }
        return makeInternal(lc, rc);
    }

    private static int toggleLock(int node, int tl, int tr, int pos) {
        if (tl == tr) {
            int newU = protCnt[node];
            int newP = unprotCnt[node];
            char ch = leafChar[node];

            int copy = newNode();
            unprotCnt[copy] = newU;
            protCnt[copy] = newP;
            lazyClear[copy] = false;
            leafChar[copy] = ch;
            return copy;
        }
        int lc = leftChild[node];
        int rc = rightChild[node];
        if (lazyClear[node]) {
            lc = applyClear(lc);
            rc = applyClear(rc);
        }
        int mid = (tl + tr) >>> 1;
        if (pos <= mid) {
            lc = toggleLock(lc, tl, mid, pos);
        } else {
            rc = toggleLock(rc, mid + 1, tr, pos);
        }
        return makeInternal(lc, rc);
    }

    private static int clearUnprotRange(int node, int tl, int tr, int ql, int qr) {
        if (node == 0 || unprotCnt[node] == 0 || ql > tr || qr < tl) {
            return node;
        }
        if (ql <= tl && tr <= qr) {
            return applyClear(node);
        }
        int mid = (tl + tr) >>> 1;
        int lc = clearUnprotRange(leftChild[node], tl, mid, ql, qr);
        int rc = clearUnprotRange(rightChild[node], mid + 1, tr, ql, qr);
        return makeInternal(lc, rc);
    }

    private static int queryUnprot(int node, int tl, int tr, int ql, int qr) {
        if (node == 0 || unprotCnt[node] == 0 || ql > tr || qr < tl) {
            return 0;
        }
        if (ql <= tl && tr <= qr) {
            return unprotCnt[node];
        }
        int mid = (tl + tr) >>> 1;
        return queryUnprot(leftChild[node], tl, mid, ql, qr)
                + queryUnprot(rightChild[node], mid + 1, tr, ql, qr);
    }

    private static int findRightmostUnprot(int node, int tl, int tr, int ql, int qr) {
        if (node == 0 || unprotCnt[node] == 0 || ql > tr || qr < tl) {
            return -1;
        }
        if (tl == tr) {
            return tl;
        }
        int mid = (tl + tr) >>> 1;
        int rightRes = findRightmostUnprot(rightChild[node], mid + 1, tr, ql, qr);
        if (rightRes != -1) {
            return rightRes;
        }
        return findRightmostUnprot(leftChild[node], tl, mid, ql, qr);
    }

    private static int findRightmostVisible(int node, int tl, int tr, int ql, int qr, boolean cleared) {
        if (node == 0 || ql > tr || qr < tl) {
            return -1;
        }
        boolean effCleared = cleared || lazyClear[node];
        int visible = protCnt[node] + (effCleared ? 0 : unprotCnt[node]);
        if (visible == 0) {
            return -1;
        }
        if (tl == tr) {
            return tl;
        }
        int mid = (tl + tr) >>> 1;
        int rightRes = findRightmostVisible(rightChild[node], mid + 1, tr, ql, qr, effCleared);
        if (rightRes != -1) {
            return rightRes;
        }
        return findRightmostVisible(leftChild[node], tl, mid, ql, qr, effCleared);
    }

    private static int findKthUnprotFromRight(int node, int tl, int tr, int k) {
        if (tl == tr) {
            return tl;
        }
        int mid = (tl + tr) >>> 1;
        int rightCount = unprotCnt[rightChild[node]];
        if (rightCount >= k) {
            return findKthUnprotFromRight(rightChild[node], mid + 1, tr, k);
        }
        return findKthUnprotFromRight(leftChild[node], tl, mid, k - rightCount);
    }

    private static void collectVisible(int node, int tl, int tr, int limitLen, boolean cleared, StringBuilder out) {
        if (node == 0 || tl >= limitLen) {
            return;
        }
        boolean effCleared = cleared || lazyClear[node];
        int visible = protCnt[node] + (effCleared ? 0 : unprotCnt[node]);
        if (visible == 0) {
            return;
        }
        if (tl == tr) {
            out.append(leafChar[node]);
            return;
        }
        int mid = (tl + tr) >>> 1;
        collectVisible(leftChild[node], tl, mid, limitLen, effCleared, out);
        collectVisible(rightChild[node], mid + 1, tr, limitLen, effCleared, out);
    }

    private static final class FastScanner {
        private final BufferedInputStream in = new BufferedInputStream(System.in);
        private final byte[] buf = new byte[1 << 15];
        private int ptr = 0;
        private int len = 0;

        private int readByte() throws IOException {
            if (ptr >= len) {
                len = in.read(buf);
                ptr = 0;
                if (len <= 0) {
                    return -1;
                }
            }
            return buf[ptr++];
        }

        boolean hasNext() throws IOException {
            int c = readByte();
            while (c != -1 && c <= ' ') {
                c = readByte();
            }
            if (c == -1) {
                return false;
            }
            ptr--;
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
            int val = 0;
            while (c > ' ') {
                val = val * 10 + (c - '0');
                c = readByte();
            }
            return val * sign;
        }

        String nextToken() throws IOException {
            int c = readByte();
            while (c != -1 && c <= ' ') {
                c = readByte();
            }
            StringBuilder sb = new StringBuilder();
            while (c > ' ') {
                sb.append((char) c);
                c = readByte();
            }
            return sb.toString();
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner sc = new FastScanner();
        if (!sc.hasNext()) {
            return;
        }

        int n = sc.nextInt();
        if (n == 0) {
            System.out.println();
            return;
        }

        int maxIdx = n - 1;
        initPool(Math.max(4096, n * 24));

        int[] histRoot = new int[n + 1];
        int[] histLen = new int[n + 1];
        int[] histSegStart = new int[n + 1];
        int histTop = 0;

        for (int i = 0; i < n; i++) {
            String cmd = sc.nextToken();
            int curRoot = histRoot[histTop];
            int curLen = histLen[histTop];
            int curSeg = histSegStart[histTop];

            char first = cmd.charAt(0);
            if (first == 'P') { // PRINT c
                char c = sc.nextToken().charAt(0);
                if (c == '#') {
                    histTop++;
                    histRoot[histTop] = curRoot;
                    histLen[histTop] = curLen;
                    histSegStart[histTop] = curLen;
                } else if (c == '~') {
                    if (curSeg < curLen) {
                        int pos = findRightmostUnprot(curRoot, 0, maxIdx, curSeg, curLen - 1);
                        if (pos != -1) {
                            int nextRoot = setLeaf(curRoot, 0, maxIdx, pos, '\0', 0, 0);
                            histTop++;
                            histRoot[histTop] = nextRoot;
                            histLen[histTop] = curLen;
                            histSegStart[histTop] = curSeg;
                        }
                    }
                } else if (c >= 'A' && c <= 'Z') {
                    int nextRoot = curRoot;
                    if (curSeg < curLen) {
                        int pos = findRightmostUnprot(curRoot, 0, maxIdx, curSeg, curLen - 1);
                        if (pos != -1) {
                            nextRoot = setLeaf(nextRoot, 0, maxIdx, pos, '\0', 0, 0);
                        }
                    }
                    nextRoot = setLeaf(nextRoot, 0, maxIdx, curLen, c, 1, 0);
                    histTop++;
                    histRoot[histTop] = nextRoot;
                    histLen[histTop] = curLen + 1;
                    histSegStart[histTop] = curSeg;
                } else { // lowercase a-z
                    int nextRoot = setLeaf(curRoot, 0, maxIdx, curLen, c, 1, 0);
                    histTop++;
                    histRoot[histTop] = nextRoot;
                    histLen[histTop] = curLen + 1;
                    histSegStart[histTop] = curSeg;
                }
            } else if (first == 'B') { // BACKSPACE
                if (curSeg < curLen) {
                    int pos = findRightmostUnprot(curRoot, 0, maxIdx, curSeg, curLen - 1);
                    if (pos != -1) {
                        int nextRoot = setLeaf(curRoot, 0, maxIdx, pos, '\0', 0, 0);
                        histTop++;
                        histRoot[histTop] = nextRoot;
                        histLen[histTop] = curLen;
                        histSegStart[histTop] = curSeg;
                    }
                }
            } else if (first == 'L') { // LOCK
                if (curSeg < curLen) {
                    int pos = findRightmostVisible(curRoot, 0, maxIdx, curSeg, curLen - 1, false);
                    if (pos != -1) {
                        int nextRoot = toggleLock(curRoot, 0, maxIdx, pos);
                        histTop++;
                        histRoot[histTop] = nextRoot;
                        histLen[histTop] = curLen;
                        histSegStart[histTop] = curSeg;
                    }
                }
            } else if (first == 'E') { // ERASE k
                int k = sc.nextInt();
                if (curSeg < curLen) {
                    int available = queryUnprot(curRoot, 0, maxIdx, curSeg, curLen - 1);
                    if (available > 0) {
                        int nextRoot;
                        if (available <= k) {
                            nextRoot = clearUnprotRange(curRoot, 0, maxIdx, curSeg, curLen - 1);
                        } else {
                            int startPos = findKthUnprotFromRight(curRoot, 0, maxIdx, k);
                            nextRoot = clearUnprotRange(curRoot, 0, maxIdx, startPos, curLen - 1);
                        }
                        histTop++;
                        histRoot[histTop] = nextRoot;
                        histLen[histTop] = curLen;
                        histSegStart[histTop] = curSeg;
                    }
                }
            } else { // UNDO
                if (histTop > 0) {
                    histTop--;
                }
            }
        }

        StringBuilder result = new StringBuilder();
        collectVisible(histRoot[histTop], 0, maxIdx, histLen[histTop], false, result);
        if (result.length() == 0) {
            System.out.println();
        } else {
            System.out.print(result);
        }
    }
}
