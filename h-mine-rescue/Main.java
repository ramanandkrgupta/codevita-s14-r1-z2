import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.Arrays;

public class Main {

    private static final class LongMinHeap {
        private long[] heap = new long[65536];
        private int size = 0;

        boolean isEmpty() {
            return size == 0;
        }

        void push(long val) {
            if (size == heap.length) {
                heap = Arrays.copyOf(heap, heap.length << 1);
            }
            int idx = size++;
            while (idx > 0) {
                int parent = (idx - 1) >>> 1;
                if (heap[parent] <= val) {
                    break;
                }
                heap[idx] = heap[parent];
                idx = parent;
            }
            heap[idx] = val;
        }

        long pop() {
            long min = heap[0];
            long last = heap[--size];
            if (size > 0) {
                int idx = 0;
                int half = size >>> 1;
                while (idx < half) {
                    int child = (idx << 1) + 1;
                    long cVal = heap[child];
                    int right = child + 1;
                    if (right < size && heap[right] < cVal) {
                        child = right;
                        cVal = heap[right];
                    }
                    if (last <= cVal) {
                        break;
                    }
                    heap[idx] = cVal;
                    idx = child;
                }
                heap[idx] = last;
            }
            return min;
        }
    }

    private static final class FastScanner {
        private final BufferedInputStream in = new BufferedInputStream(System.in);
        private final byte[] buf = new byte[1 << 14];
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
    }

    public static void main(String[] args) throws IOException {
        FastScanner sc = new FastScanner();
        if (!sc.hasNext()) {
            return;
        }

        int n = sc.nextInt();
        int m = sc.nextInt();
        int maxOxy = sc.nextInt();
        int k = sc.nextInt();

        int[] edgeU = new int[m];
        int[] edgeV = new int[m];
        int[] edgeTime = new int[m];
        int[] edgeOxy = new int[m];
        int[] degree = new int[n];

        for (int i = 0; i < m; i++) {
            int u = sc.nextInt() - 1;
            int v = sc.nextInt() - 1;
            int t = sc.nextInt();
            int o = sc.nextInt();
            edgeU[i] = u;
            edgeV[i] = v;
            edgeTime[i] = t;
            edgeOxy[i] = o;
            degree[u]++;
            degree[v]++;
        }

        int[] workerBit = new int[n];
        for (int i = 0; i < k; i++) {
            int chamber = sc.nextInt() - 1;
            workerBit[chamber] = 1 << i;
        }

        int r = sc.nextInt();
        boolean[] isRefill = new boolean[n];
        for (int i = 0; i < r; i++) {
            int chamber = sc.nextInt() - 1;
            isRefill[chamber] = true;
        }

        int c = sc.nextInt();
        int[][] collapseBitMatrix = new int[n][n];
        for (int i = 0; i < c; i++) {
            int u = sc.nextInt() - 1;
            int v = sc.nextInt() - 1;
            int bit = 1 << (k + i);
            collapseBitMatrix[u][v] = bit;
            collapseBitMatrix[v][u] = bit;
        }

        int start = sc.nextInt() - 1;
        int dest = sc.nextInt() - 1;

        // Build compact adjacency arrays
        int[][] adjTo = new int[n][];
        int[][] adjTime = new int[n][];
        int[][] adjOxy = new int[n][];
        int[][] adjCollapse = new int[n][];
        int[] adjPos = new int[n];

        for (int i = 0; i < n; i++) {
            adjTo[i] = new int[degree[i]];
            adjTime[i] = new int[degree[i]];
            adjOxy[i] = new int[degree[i]];
            adjCollapse[i] = new int[degree[i]];
        }

        for (int i = 0; i < m; i++) {
            int u = edgeU[i];
            int v = edgeV[i];
            int t = edgeTime[i];
            int o = edgeOxy[i];
            int cBit = collapseBitMatrix[u][v];

            int pu = adjPos[u]++;
            adjTo[u][pu] = v;
            adjTime[u][pu] = t;
            adjOxy[u][pu] = o;
            adjCollapse[u][pu] = cBit;

            int pv = adjPos[v]++;
            adjTo[v][pv] = u;
            adjTime[v][pv] = t;
            adjOxy[v][pv] = o;
            adjCollapse[v][pv] = cBit;
        }

        int totalMasks = 1 << (k + c);
        int allWorkersMask = (1 << k) - 1;
        int oxyStride = maxOxy + 1;
        int totalUMasks = n * totalMasks;
        int totalStates = totalUMasks * oxyStride;

        int[] dist = new int[totalStates];
        Arrays.fill(dist, Integer.MAX_VALUE);

        int[] maxOxyPopped = new int[totalUMasks];
        Arrays.fill(maxOxyPopped, -1);

        int initMask = workerBit[start];
        int initState = (start * totalMasks + initMask) * oxyStride + maxOxy;
        dist[initState] = 0;

        LongMinHeap heap = new LongMinHeap();
        heap.push(initState);

        while (!heap.isEmpty()) {
            long entry = heap.pop();
            int curDist = (int) (entry >>> 20);
            int state = (int) (entry & 0xFFFFFL);

            if (curDist != dist[state]) {
                continue;
            }

            int uMask = state / oxyStride;
            int curOxy = state - uMask * oxyStride;

            if (curOxy <= maxOxyPopped[uMask]) {
                continue;
            }
            maxOxyPopped[uMask] = curOxy;

            int u = uMask / totalMasks;
            int mask = uMask - u * totalMasks;

            if (u == dest && (mask & allWorkersMask) == allWorkersMask) {
                System.out.print(curDist);
                return;
            }

            int[] toArr = adjTo[u];
            int[] timeArr = adjTime[u];
            int[] oxyArr = adjOxy[u];
            int[] colArr = adjCollapse[u];

            for (int i = 0; i < toArr.length; i++) {
                int reqOxy = oxyArr[i];
                if (curOxy < reqOxy) {
                    continue;
                }
                int cBit = colArr[i];
                if (cBit != 0 && (mask & cBit) != 0) {
                    continue;
                }

                int v = toArr[i];
                int nextOxy = isRefill[v] ? maxOxy : (curOxy - reqOxy);
                int nextMask = mask | cBit | workerBit[v];
                int nextUMask = v * totalMasks + nextMask;

                if (nextOxy <= maxOxyPopped[nextUMask]) {
                    continue;
                }

                int nextState = nextUMask * oxyStride + nextOxy;
                int nextDist = curDist + timeArr[i];

                if (nextDist < dist[nextState]) {
                    dist[nextState] = nextDist;
                    heap.push((((long) nextDist) << 20) | nextState);
                }
            }
        }

        System.out.print(-1);
    }
}
