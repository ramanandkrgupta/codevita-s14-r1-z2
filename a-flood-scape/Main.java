import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class Main {
    static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;

    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens()) {
            String line = br.readLine();
            if (line == null)
                return null;
            st = new StringTokenizer(line);
        }
        return st.nextToken();
    }

    public static void main(String[] args) throws IOException {
        String firstToken = next();
        if (firstToken == null)
            return;

        int N = Integer.parseInt(firstToken);
        int M = Integer.parseInt(next());
        int B = Integer.parseInt(next());
        int K = Integer.parseInt(next());

        char[][] grid = new char[N][M];
        int sr = -1, sc = -1;

        for (int i = 0; i < N; i++) {
            String row = next();
            for (int j = 0; j < M; j++) {
                grid[i][j] = row.charAt(j);
                if (grid[i][j] == 'S') {
                    sr = i;
                    sc = j;
                }
            }
        }

        int maxMask = 1 << K;
        int[][][][] dist = new int[N][M][B + 1][maxMask];
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < M; c++) {
                for (int o = 0; o <= B; o++) {
                    Arrays.fill(dist[r][c][o], Integer.MAX_VALUE);
                }
            }
        }

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        dist[sr][sc][B][0] = 0;
        pq.offer(new int[] { 0, sr, sc, B, 0 });

        int[] dr = { -1, 1, 0, 0 };
        int[] dc = { 0, 0, -1, 1 };

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int cost = cur[0];
            int r = cur[1];
            int c = cur[2];
            int oxy = cur[3];
            int mask = cur[4];

            if (cost > dist[r][c][oxy][mask])
                continue;

            if (grid[r][c] == 'X') {
                System.out.print(cost);
                return;
            }

            for (int d = 0; d < 4; d++) {
                int nr = r + dr[d];
                int nc = c + dc[d];

                if (nr < 0 || nr >= N || nc < 0 || nc >= M)
                    continue;

                char cell = grid[nr][nc];
                if (cell == '#')
                    continue;

                int stepCost = 1;
                int noxy = oxy;
                int nmask = mask;

                if (cell == 'M') {
                    stepCost = 3;
                } else if (cell == 'F') {
                    if (oxy < 1)
                        continue;
                    stepCost = 2;
                    noxy = oxy - 1;
                } else if (cell == 'O') {
                    noxy = B;
                } else if (cell >= 'a' && cell < 'a' + K) {
                    nmask |= (1 << (cell - 'a'));
                } else if (cell >= 'A' && cell < 'A' + K) {
                    if ((mask & (1 << (cell - 'A'))) == 0)
                        continue;
                }

                int ncost = cost + stepCost;
                if (ncost < dist[nr][nc][noxy][nmask]) {
                    dist[nr][nc][noxy][nmask] = ncost;
                    pq.offer(new int[] { ncost, nr, nc, noxy, nmask });
                }
            }
        }

        System.out.print(-1);
    }
}