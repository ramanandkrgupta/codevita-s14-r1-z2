import java.util.*;
import java.util.regex.*;

public class Main {
    static final double EPS = 1e-9;
    static final int TRACK = 0, JUNCTION = 1, TERMINUS = 2;

    static int N;
    static int[] tA, tB;                 // endpoint point-ids of each track (1-based tracks)
    static List<long[]> pts = new ArrayList<>(); // point id -> {x, y}
    static Map<Long, Integer> ptId = new HashMap<>();

    // positions
    static List<Integer> pType = new ArrayList<>();
    static List<Set<Integer>> pPts = new ArrayList<>();
    static List<Integer> pNum = new ArrayList<>();     // internal number (smallest track number)
    static List<Integer> pTrack = new ArrayList<>();   // track id for ordinary tracks, -1 otherwise
    static int[] posOfTrack;
    static List<List<Integer>> adj = new ArrayList<>();
    static int[] dist;
    static int[] occ;
    static boolean[] released;
    static boolean termEntered;
    static int termPos;

    static class Train {
        String name; int cat; int startTrack;
        int pos; int curTrack; int entryTime; int entryTrack;
        boolean arrived; int arrival; int platform; int minTime;
        int target; double bearing; int trackNo;
    }

    static int pid(long x, long y) {
        long k = x * 1000 + y;
        Integer v = ptId.get(k);
        if (v == null) { v = pts.size(); ptId.put(k, v); pts.add(new long[]{x, y}); }
        return v;
    }

    // clockwise angle from North of vector from point p to point q
    static double ang(int p, int q) {
        double dx = pts.get(q)[0] - pts.get(p)[0];
        double dy = pts.get(q)[1] - pts.get(p)[1];
        double a = Math.toDegrees(Math.atan2(dx, dy));
        if (a < 0) a += 360.0;
        if (a >= 360.0 - EPS) a = 0;
        return a;
    }

    // angle measured from the end of track t lying in set s, pointing back along t
    static double angFrom(int t, Set<Integer> s) {
        if (s.contains(tA[t]) && !s.contains(tB[t])) return ang(tA[t], tB[t]);
        if (s.contains(tB[t]) && !s.contains(tA[t])) return ang(tB[t], tA[t]);
        return ang(tA[t], tB[t]);
    }

    static boolean room(int p) {
        int ty = pType.get(p);
        if (ty == TERMINUS) return !termEntered;
        if (ty == JUNCTION) return occ[p] < 2;
        return occ[p] < 1;
    }

    static int addPos(int type, Set<Integer> ps, int num, int track) {
        pType.add(type); pPts.add(ps); pNum.add(num); pTrack.add(track);
        return pType.size() - 1;
    }

    static boolean isCycle(int[] ts, int k) {
        Map<Integer, Integer> deg = new HashMap<>();
        Set<Long> pairs = new HashSet<>();
        for (int t : ts) {
            if (tA[t] == tB[t]) return false;
            int a = Math.min(tA[t], tB[t]), b = Math.max(tA[t], tB[t]);
            if (!pairs.add((long) a * 100000 + b)) return false;
            deg.merge(a, 1, Integer::sum);
            deg.merge(b, 1, Integer::sum);
        }
        if (deg.size() != k) return false;
        for (int d : deg.values()) if (d != 2) return false;
        return true;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        N = sc.nextInt();
        tA = new int[N + 1]; tB = new int[N + 1];
        for (int i = 1; i <= N; i++) {
            long x1 = sc.nextLong(), y1 = sc.nextLong(), x2 = sc.nextLong(), y2 = sc.nextLong();
            tA[i] = pid(x1, y1); tB[i] = pid(x2, y2);
        }
        String[] lines = new String[3];
        for (int i = 0; i < 3; i++) lines[i] = sc.next();
        String query = sc.next();

        // ---- find Terminus (3-track loop) ----
        posOfTrack = new int[N + 1];
        Arrays.fill(posOfTrack, -1);
        int[] term = null;
        outer:
        for (int i = 1; i <= N; i++)
            for (int j = i + 1; j <= N; j++)
                for (int k = j + 1; k <= N; k++)
                    if (isCycle(new int[]{i, j, k}, 3)) { term = new int[]{i, j, k}; break outer; }
        boolean[] used = new boolean[N + 1];
        {
            Set<Integer> s = new HashSet<>();
            for (int t : term) { s.add(tA[t]); s.add(tB[t]); used[t] = true; }
            termPos = addPos(TERMINUS, s, term[0], -1);
            for (int t : term) posOfTrack[t] = termPos;
        }
        // ---- find Junctions (4-track loops not sharing tracks) ----
        for (int i = 1; i <= N; i++) {
            if (used[i]) continue;
            for (int j = i + 1; j <= N && !used[i]; j++) {
                if (used[j]) continue;
                for (int k = j + 1; k <= N && !used[i] && !used[j]; k++) {
                    if (used[k]) continue;
                    for (int l = k + 1; l <= N; l++) {
                        if (used[l] || used[i] || used[j] || used[k]) continue;
                        int[] q = {i, j, k, l};
                        if (isCycle(q, 4)) {
                            Set<Integer> s = new HashSet<>();
                            for (int t : q) { s.add(tA[t]); s.add(tB[t]); used[t] = true; }
                            int p = addPos(JUNCTION, s, i, -1);
                            for (int t : q) posOfTrack[t] = p;
                        }
                    }
                }
            }
        }
        // ---- ordinary tracks ----
        for (int t = 1; t <= N; t++) {
            if (posOfTrack[t] != -1) continue;
            Set<Integer> s = new HashSet<>();
            s.add(tA[t]); s.add(tB[t]);
            posOfTrack[t] = addPos(TRACK, s, t, t);
        }
        int P = pType.size();
        for (int i = 0; i < P; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < P; i++)
            for (int j = i + 1; j < P; j++) {
                boolean share = false;
                for (int x : pPts.get(i)) if (pPts.get(j).contains(x)) { share = true; break; }
                if (share) { adj.get(i).add(j); adj.get(j).add(i); }
            }
        // ---- BFS distances to Terminus ----
        dist = new int[P];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[termPos] = 0;
        ArrayDeque<Integer> dq = new ArrayDeque<>();
        dq.add(termPos);
        while (!dq.isEmpty()) {
            int u = dq.poll();
            for (int v : adj.get(u)) if (dist[v] == Integer.MAX_VALUE) { dist[v] = dist[u] + 1; dq.add(v); }
        }

        // ---- trains ----
        List<Train> trains = new ArrayList<>();
        Pattern pat = Pattern.compile("([A-Z]+)(\\d+)");
        for (int c = 0; c < 3; c++) {
            if (lines[c].equals("NULL")) continue;
            Matcher m = pat.matcher(lines[c]);
            while (m.find()) {
                Train tr = new Train();
                tr.name = m.group(1); tr.cat = c; tr.startTrack = Integer.parseInt(m.group(2));
                trains.add(tr);
            }
        }
        occ = new int[P];
        int platform = 0;
        Train q = null;
        for (Train tr : trains) {
            int p = posOfTrack[tr.startTrack];
            tr.pos = p;
            tr.minTime = dist[p];
            if (tr.name.equals(query)) q = tr;
            int ty = pType.get(p);
            if (ty == TERMINUS) {
                tr.arrived = true; tr.arrival = 0; tr.platform = ++platform;
            } else {
                occ[p]++;
                tr.curTrack = ty == TRACK ? tr.startTrack : -1;
                tr.entryTime = 0;
                tr.entryTrack = tr.startTrack;
            }
        }
        if (q == null || dist[q.pos] == Integer.MAX_VALUE) { System.out.println(-1); return; }

        released = new boolean[P];
        int time = 0;
        while (!q.arrived) {
            time++;
            Arrays.fill(released, false);
            termEntered = false;
            Set<Train> moved = new HashSet<>();
            while (true) {
                Train best = null;
                for (Train tr : trains) {
                    if (tr.arrived || moved.contains(tr)) continue;
                    int cur = tr.pos;
                    if (dist[cur] == Integer.MAX_VALUE || released[cur]) continue;
                    int tgt = chooseNext(tr);
                    if (tgt < 0 || !room(tgt)) continue;
                    tr.target = tgt;
                    if (pType.get(cur) == TRACK) {
                        tr.bearing = angFrom(tr.curTrack, pPts.get(tgt));
                        tr.trackNo = tr.curTrack;
                    } else {
                        tr.bearing = angFrom(tr.entryTrack, pPts.get(cur));
                        tr.trackNo = tr.entryTrack;
                    }
                    if (best == null || better(tr, best)) best = tr;
                }
                if (best == null) break;
                // perform the move
                int cur = best.pos, tgt = best.target;
                occ[cur]--;
                released[cur] = true;
                moved.add(best);
                if (pType.get(tgt) == TERMINUS) {
                    termEntered = true;
                    best.arrived = true; best.arrival = time; best.platform = ++platform;
                    best.pos = tgt;
                } else {
                    occ[tgt]++;
                    if (pType.get(tgt) == JUNCTION) {
                        best.entryTime = time;
                        if (pType.get(cur) == TRACK) best.entryTrack = best.curTrack;
                    }
                    best.curTrack = pType.get(tgt) == TRACK ? pTrack.get(tgt) : -1;
                    best.pos = tgt;
                }
            }
        }
        System.out.println(q.platform + "P-" + (q.arrival - q.minTime) + "sec");
    }

    static int chooseNext(Train tr) {
        int cur = tr.pos;
        int best = -1; boolean bFull = true; double bAng = 0; int bNum = 0;
        for (int v : adj.get(cur)) {
            if (dist[v] != dist[cur] - 1) continue;
            boolean full = !room(v);
            double a;
            if (pType.get(v) == TRACK) a = angFrom(pTrack.get(v), pPts.get(cur));
            else if (pType.get(cur) == TRACK) a = angFrom(tr.curTrack, pPts.get(v));
            else a = 0;
            int num = pNum.get(v);
            boolean take;
            if (best == -1) take = true;
            else if (full != bFull) take = !full;
            else if (Math.abs(a - bAng) > EPS) take = a < bAng;
            else take = num < bNum;
            if (take) { best = v; bFull = full; bAng = a; bNum = num; }
        }
        return best;
    }

    // true if a has higher priority than b
    static boolean better(Train a, Train b) {
        if (a.cat != b.cat) return a.cat < b.cat;
        boolean aj = pType.get(a.pos) == JUNCTION, bj = pType.get(b.pos) == JUNCTION;
        if (aj && bj && a.entryTime != b.entryTime) return a.entryTime < b.entryTime;
        if (Math.abs(a.bearing - b.bearing) > EPS) return a.bearing < b.bearing;
        return a.trackNo < b.trackNo;
    }
}
