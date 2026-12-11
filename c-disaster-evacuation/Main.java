import java.io.*;
import java.util.*;

public class Main {
    static int[] head, next, to, level, work;
    static long[] capacity;
    static int edgeCount;

    static void addEdge(int u, int v, long cap) {
        to[edgeCount] = v;
        capacity[edgeCount] = cap;
        next[edgeCount] = head[u];
        head[u] = edgeCount++;

        to[edgeCount] = u;
        capacity[edgeCount] = 0;
        next[edgeCount] = head[v];
        head[v] = edgeCount++;
    }

    static boolean bfs(int source, int sink) {
        Arrays.fill(level, -1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        level[source] = 0;
        queue.add(source);

        while (!queue.isEmpty()) {
            int u = queue.poll();

            for (int e = head[u]; e != -1; e = next[e]) {
                int v = to[e];

                if (capacity[e] > 0 && level[v] == -1) {
                    level[v] = level[u] + 1;
                    queue.add(v);
                }
            }
        }

        return level[sink] != -1;
    }

    static long dfs(int u, int sink, long pushed) {
        if (u == sink || pushed == 0) {
            return pushed;
        }

        for (int e = work[u]; e != -1; e = next[e]) {
            work[u] = e;
            int v = to[e];

            if (capacity[e] > 0 && level[v] == level[u] + 1) {
                long sent = dfs(v, sink, Math.min(pushed, capacity[e]));

                if (sent > 0) {
                    capacity[e] -= sent;
                    capacity[e ^ 1] += sent;
                    return sent;
                }
            }

            work[u] = next[e];
        }

        return 0;
    }

    static long maxFlow(int source, int sink, int nodes) {
        long flow = 0;
        final long INF = Long.MAX_VALUE / 4;

        while (bfs(source, sink)) {
            System.arraycopy(head, 0, work, 0, nodes);

            long pushed;
            while ((pushed = dfs(source, sink, INF)) > 0) {
                flow += pushed;
            }
        }

        return flow;
    }

    static int node(int zone, int time, int h) {
        return (zone - 1) * (h + 1) + time;
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner(System.in);

        int n = fs.nextInt();
        int m = fs.nextInt();
        int s = fs.nextInt(); // Number of residential zones
        int d = fs.nextInt();

        int[] residents = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            residents[i] = fs.nextInt();
        }

        int[][] roads = new int[m][5];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < 5; j++) {
                roads[i][j] = fs.nextInt();
            }
        }

        int[] centerZone = new int[d];
        int[] centerCapacity = new int[d];

        for (int i = 0; i < d; i++) {
            centerZone[i] = fs.nextInt();
            centerCapacity[i] = fs.nextInt();
        }

        int h = fs.nextInt();

        int zoneTimeNodes = n * (h + 1);
        int source = zoneTimeNodes + d;
        int sink = source + 1;
        int nodes = sink + 1;

        // Maximum number of forward edges:
        // source edges + waiting edges + road edges + center edges.
        int maxForwardEdges = n + n * h + m * (h + 1) + 2 * d + 5;
        int maxEdges = 2 * maxForwardEdges;

        head = new int[nodes];
        Arrays.fill(head, -1);

        next = new int[maxEdges];
        to = new int[maxEdges];
        capacity = new long[maxEdges];

        level = new int[nodes];
        work = new int[nodes];
        edgeCount = 0;

        final long INF = 1_000_000_000L;

        // All residents are available at time 0.
        for (int zone = 1; zone <= n; zone++) {
            if (residents[zone] > 0) {
                addEdge(source, node(zone, 0, h), residents[zone]);
            }
        }

        // Waiting in a zone from time t to t + 1.
        for (int zone = 1; zone <= n; zone++) {
            for (int time = 0; time < h; time++) {
                addEdge(
                        node(zone, time, h),
                        node(zone, time + 1, h),
                        INF);
            }
        }

        // Road entry is allowed only when time < closure time.
        // Arrival must be no later than the deadline H.
        for (int[] road : roads) {
            int u = road[0];
            int v = road[1];
            int c = road[2];
            int travelTime = road[3];
            int closeTime = road[4];

            for (int time = 0; time < closeTime && time + travelTime <= h; time++) {

                addEdge(
                        node(u, time, h),
                        node(v, time + travelTime, h),
                        c);
            }
        }

        // Since waiting is unlimited, every resident who reaches a
        // center zone by H can be admitted at time H.
        for (int i = 0; i < d; i++) {
            int centerNode = zoneTimeNodes + i;

            addEdge(
                    node(centerZone[i], h, h),
                    centerNode,
                    INF);

            addEdge(centerNode, sink, centerCapacity[i]);
        }

        System.out.print(maxFlow(source, sink, nodes));
    }

    static class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = in;
        }

        private int read() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;

                if (len <= 0) {
                    return -1;
                }
            }

            return buffer[ptr++];
        }

        int nextInt() throws IOException {
            int c;

            do {
                c = read();
            } while (c <= ' ' && c != -1);

            int sign = 1;

            if (c == '-') {
                sign = -1;
                c = read();
            }

            int value = 0;

            while (c > ' ') {
                value = value * 10 + (c - '0');
                c = read();
            }

            return value * sign;
        }
    }
}
