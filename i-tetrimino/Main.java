import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

public class Main {

    private static final int TT_SETS = 1 << 17;
    private static final int TT_MASK = TT_SETS - 1;
    private static final long[] ttLo = new long[TT_SETS << 2];
    private static final long[] ttHi = new long[TT_SETS << 2];
    private static int ttClock = 0;

    private static int H, W, K;
    private static Orientation[][] allOris;

    private static int limit;
    private static int halfH;
    private static int bestFoundHeight;

    private static Orientation[][] activeOris;
    private static int[] activeOriCnt;
    private static int[] remMinSpan;
    private static int[] remMinW;
    private static int[] remMinHeavy;
    private static int[][] maxFillable;

    private static int[] skyline;
    private static int[][] savedSky;
    private static int[][] candBuf;
    private static int[] watchOri;
    private static int[] watchCol;

    private static final class Orientation {
        final int bh;
        final int bw;
        final int[] bot;
        final int[] top;
        final int span;
        final int thickMask;

        Orientation(int bh, int bw, int[] bot, int[] top) {
            this.bh = bh;
            this.bw = bw;
            this.bot = bot;
            this.top = top;
            int s = 0;
            int mask = 0;
            for (int j = 0; j < bw; j++) {
                int t = top[j] - bot[j];
                s += t;
                mask |= (1 << t);
            }
            this.span = s;
            this.thickMask = mask;
        }

        boolean sameAs(Orientation o) {
            if (bh != o.bh || bw != o.bw)
                return false;
            for (int j = 0; j < bw; j++) {
                if (bot[j] != o.bot[j] || top[j] != o.top[j])
                    return false;
            }
            return true;
        }
    }

    private static boolean[][] parseBlock(String line) {
        List<Integer> vx = new ArrayList<>();
        List<Integer> vy = new ArrayList<>();
        int x = 0, y = 0;
        vx.add(x);
        vy.add(y);

        int len = line.length();
        int idx = 0;
        while (idx < len) {
            char dir = line.charAt(idx++);
            if (dir <= ' ')
                continue;
            int dist = 0;
            while (idx < len && line.charAt(idx) >= '0' && line.charAt(idx) <= '9') {
                dist = dist * 10 + (line.charAt(idx) - '0');
                idx++;
            }
            if (dir == 'N')
                y += dist;
            else if (dir == 'S')
                y -= dist;
            else if (dir == 'E')
                x += dist;
            else if (dir == 'W')
                x -= dist;
            vx.add(x);
            vy.add(y);
        }

        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        for (int i = 0; i < vx.size(); i++) {
            int cx = vx.get(i), cy = vy.get(i);
            if (cx < minX)
                minX = cx;
            if (cx > maxX)
                maxX = cx;
            if (cy < minY)
                minY = cy;
            if (cy > maxY)
                maxY = cy;
        }

        int bw = maxX - minX;
        int bh = maxY - minY;
        boolean[][] toggle = new boolean[bh][bw + 1];

        for (int i = 0; i + 1 < vx.size(); i++) {
            int x1 = vx.get(i), y1 = vy.get(i);
            int x2 = vx.get(i + 1), y2 = vy.get(i + 1);
            if (x1 == x2 && y1 != y2) {
                int lo = Math.min(y1, y2) - minY;
                int hi = Math.max(y1, y2) - minY;
                int col = x1 - minX;
                for (int r = lo; r < hi; r++) {
                    toggle[r][col] ^= true;
                }
            }
        }

        boolean[][] grid = new boolean[bh][bw];
        int rMin = bh, rMax = -1, cMin = bw, cMax = -1;
        for (int r = 0; r < bh; r++) {
            boolean inside = false;
            for (int c = 0; c < bw; c++) {
                inside ^= toggle[r][c];
                grid[r][c] = inside;
                if (inside) {
                    if (r < rMin)
                        rMin = r;
                    if (r > rMax)
                        rMax = r;
                    if (c < cMin)
                        cMin = c;
                    if (c > cMax)
                        cMax = c;
                }
            }
        }

        int trimmedH = rMax - rMin + 1;
        int trimmedW = cMax - cMin + 1;
        boolean[][] trimmed = new boolean[trimmedH][trimmedW];
        for (int r = 0; r < trimmedH; r++) {
            System.arraycopy(grid[r + rMin], cMin, trimmed[r], 0, trimmedW);
        }
        return trimmed;
    }

    private static boolean[][] rotateCW(boolean[][] g) {
        int bh = g.length;
        int bw = g[0].length;
        boolean[][] next = new boolean[bw][bh];
        for (int r = 0; r < bh; r++) {
            for (int c = 0; c < bw; c++) {
                next[bw - 1 - c][r] = g[r][c];
            }
        }
        return next;
    }

    private static Orientation buildOrientation(boolean[][] g) {
        int bh = g.length;
        int bw = g[0].length;
        int[] bot = new int[bw];
        int[] top = new int[bw];
        for (int c = 0; c < bw; c++) {
            int b = bh;
            int t = -1;
            for (int r = 0; r < bh; r++) {
                if (g[r][c]) {
                    if (r < b)
                        b = r;
                    t = r + 1;
                }
            }
            bot[c] = b;
            top[c] = t;
        }
        return new Orientation(bh, bw, bot, top);
    }

    private static boolean fitsAt(Orientation o, int c) {
        int maxY = limit - o.bh;
        int[] bot = o.bot;
        for (int j = 0; j < o.bw; j++) {
            if (skyline[c + j] - bot[j] > maxY) {
                return false;
            }
        }
        return true;
    }

    private static boolean blockCanStillFit(int b) {
        int cnt = activeOriCnt[b];
        Orientation[] oris = activeOris[b];
        int wo = watchOri[b];
        int wc = watchCol[b];
        if (wo < cnt && wc <= W - oris[wo].bw && fitsAt(oris[wo], wc)) {
            return true;
        }
        for (int oi = 0; oi < cnt; oi++) {
            Orientation o = oris[oi];
            int maxC = W - o.bw;
            for (int c = 0; c <= maxC; c++) {
                if (fitsAt(o, c)) {
                    watchOri[b] = oi;
                    watchCol[b] = c;
                    return true;
                }
            }
        }
        return false;
    }

    private static int ttBucket(long keyLo, long keyHi) {
        long h = (keyLo * 0x9e3779b97f4a7c15L) ^ (keyHi * 0xbf58476d1ce4e5b9L);
        h ^= (h >>> 30);
        h *= 0xbf58476d1ce4e5b9L;
        h ^= (h >>> 27);
        return (((int) (h ^ (h >>> 32))) & TT_MASK) << 2;
    }

    private static boolean ttContains(int base, long keyLo, long keyHi) {
        for (int i = 0; i < 4; i++) {
            if (ttLo[base + i] == keyLo && ttHi[base + i] == keyHi) {
                return true;
            }
        }
        return false;
    }

    private static void ttInsert(int base, long keyLo, long keyHi) {
        for (int i = 0; i < 4; i++) {
            if (ttLo[base + i] == 0L) {
                ttLo[base + i] = keyLo;
                ttHi[base + i] = keyHi;
                return;
            }
        }
        int slot = base + (ttClock++ & 3);
        ttLo[slot] = keyLo;
        ttHi[slot] = keyHi;
    }

    private static boolean dfs(int depth) {
        if (depth == K - 1) {
            int baseMax = 0;
            for (int col = 0; col < W; col++) {
                if (skyline[col] > baseMax)
                    baseMax = skyline[col];
            }
            int best = limit + 1;
            int cnt = activeOriCnt[depth];
            Orientation[] oris = activeOris[depth];
            for (int oi = 0; oi < cnt; oi++) {
                Orientation o = oris[oi];
                int bw = o.bw;
                int bh = o.bh;
                int[] bot = o.bot;
                int maxC = W - bw;
                for (int c = 0; c <= maxC; c++) {
                    int y = 0;
                    for (int j = 0; j < bw; j++) {
                        int req = skyline[c + j] - bot[j];
                        if (req > y)
                            y = req;
                    }
                    int peak = y + bh;
                    if (peak <= limit) {
                        int totalH = (peak > baseMax) ? peak : baseMax;
                        if (totalH < best) {
                            best = totalH;
                            if (best == baseMax) {
                                bestFoundHeight = best;
                                return true;
                            }
                        }
                    }
                }
            }
            if (best <= limit) {
                bestFoundHeight = best;
                return true;
            }
            return false;
        }

        int usableCap = 0;
        int heavyAvail = 0;
        int deadMask = 0;
        int runStart = 0;
        int runCap = 0;
        int runHeavy = 0;
        int minW = remMinW[depth];
        int[] mf = maxFillable[depth];

        for (int col = 0; col < W; col++) {
            int avail = limit - skyline[col];
            int cap = mf[avail];
            if (cap > 0) {
                runCap += cap;
                if (avail >= halfH)
                    runHeavy++;
            } else {
                int runLen = col - runStart;
                if (runLen >= minW) {
                    usableCap += runCap;
                    heavyAvail += runHeavy;
                } else if (runLen > 0) {
                    deadMask |= (((1 << runLen) - 1) << runStart);
                }
                deadMask |= (1 << col);
                runStart = col + 1;
                runCap = 0;
                runHeavy = 0;
            }
        }
        int tailLen = W - runStart;
        if (tailLen >= minW) {
            usableCap += runCap;
            heavyAvail += runHeavy;
        } else if (tailLen > 0) {
            deadMask |= (((1 << tailLen) - 1) << runStart);
        }

        if (usableCap < remMinSpan[depth] || heavyAvail < remMinHeavy[depth]) {
            return false;
        }

        long keyLo = ((long) (depth + 1)) << 50;
        long keyHi = 0L;
        int split = (W < 10) ? W : 10;
        for (int col = 0; col < split; col++) {
            long h = (((deadMask >>> col) & 1) != 0) ? limit : skyline[col];
            keyLo |= (h << (col * 5));
        }
        for (int col = 10; col < W; col++) {
            long h = (((deadMask >>> col) & 1) != 0) ? limit : skyline[col];
            keyHi |= (h << ((col - 10) * 5));
        }

        int bucket = ttBucket(keyLo, keyHi);
        if (ttContains(bucket, keyLo, keyHi)) {
            return false;
        }

        for (int m = depth + 1; m < K; m++) {
            if (!blockCanStillFit(m)) {
                ttInsert(bucket, keyLo, keyHi);
                return false;
            }
        }

        int[] cands = candBuf[depth];
        int candCnt = 0;
        int oriCnt = activeOriCnt[depth];
        Orientation[] oris = activeOris[depth];

        for (int oi = 0; oi < oriCnt; oi++) {
            Orientation o = oris[oi];
            int bw = o.bw;
            int bh = o.bh;
            int[] bot = o.bot;
            int[] top = o.top;
            int maxC = W - bw;
            int spanBits = (1 << bw) - 1;

            for (int c = 0; c <= maxC; c++) {
                if ((deadMask & (spanBits << c)) != 0)
                    continue;
                int y = 0;
                for (int j = 0; j < bw; j++) {
                    int req = skyline[c + j] - bot[j];
                    if (req > y)
                        y = req;
                }
                int peakY = y + bh;
                if (peakY > limit)
                    continue;

                int deltaSum = 0;
                for (int j = 0; j < bw; j++) {
                    deltaSum += (y + top[j]) - skyline[c + j];
                }
                cands[candCnt++] = (deltaSum << 12) | (peakY << 7) | (c << 2) | oi;
            }
        }

        // Insertion sort candidates by (deltaSum, peakY, col, ori)
        for (int i = 1; i < candCnt; i++) {
            int val = cands[i];
            int j = i - 1;
            while (j >= 0 && cands[j] > val) {
                cands[j + 1] = cands[j];
                j--;
            }
            cands[j + 1] = val;
        }

        int[] save = savedSky[depth];
        for (int i = 0; i < candCnt; i++) {
            int key = cands[i];
            int oi = key & 3;
            int c = (key >>> 2) & 31;
            Orientation o = oris[oi];
            int bw = o.bw;
            int[] bot = o.bot;
            int[] top = o.top;

            int y = 0;
            for (int j = 0; j < bw; j++) {
                int s = skyline[c + j];
                save[j] = s;
                int req = s - bot[j];
                if (req > y)
                    y = req;
            }
            for (int j = 0; j < bw; j++) {
                skyline[c + j] = y + top[j];
            }

            if (dfs(depth + 1)) {
                return true;
            }

            for (int j = 0; j < bw; j++) {
                skyline[c + j] = save[j];
            }
        }

        ttInsert(bucket, keyLo, keyHi);
        return false;
    }

    private static boolean canSolve(int targetLimit) {
        limit = targetLimit;
        halfH = (limit >>> 1) + 1;

        int[] minSpan = new int[K];
        int[] minW = new int[K];
        int[] minHeavy = new int[K];
        int[] thickMask = new int[K];

        for (int b = 0; b < K; b++) {
            int cnt = 0;
            int ms = Integer.MAX_VALUE;
            int mw = Integer.MAX_VALUE;
            int mh = Integer.MAX_VALUE;
            int tm = 0;

            for (Orientation o : allOris[b]) {
                if (o.bh <= limit) {
                    activeOris[b][cnt++] = o;
                    if (o.span < ms)
                        ms = o.span;
                    if (o.bw < mw)
                        mw = o.bw;
                    int hc = 0;
                    for (int j = 0; j < o.bw; j++) {
                        if (o.top[j] - o.bot[j] >= halfH)
                            hc++;
                    }
                    if (hc < mh)
                        mh = hc;
                    tm |= o.thickMask;
                }
            }
            if (cnt == 0)
                return false;
            activeOriCnt[b] = cnt;
            minSpan[b] = ms;
            minW[b] = mw;
            minHeavy[b] = mh;
            thickMask[b] = tm;
            watchOri[b] = 0;
            watchCol[b] = 0;
        }

        remMinSpan[K - 1] = minSpan[K - 1];
        remMinW[K - 1] = minW[K - 1];
        remMinHeavy[K - 1] = minHeavy[K - 1];
        for (int b = K - 2; b >= 0; b--) {
            remMinSpan[b] = remMinSpan[b + 1] + minSpan[b];
            remMinW[b] = Math.min(remMinW[b + 1], minW[b]);
            remMinHeavy[b] = remMinHeavy[b + 1] + minHeavy[b];
        }

        if (remMinSpan[0] > limit * W || remMinHeavy[0] > W) {
            return false;
        }

        int fullMask = (1 << (limit + 1)) - 1;
        int reachable = 1;
        for (int b = K - 1; b >= 0; b--) {
            int nextReach = reachable;
            int mask = thickMask[b];
            while (mask != 0) {
                int t = Integer.numberOfTrailingZeros(mask);
                mask &= mask - 1;
                nextReach |= (reachable << t);
            }
            reachable = nextReach & fullMask;
            int best = 0;
            int[] mf = maxFillable[b];
            for (int avail = 0; avail <= limit; avail++) {
                if (((reachable >>> avail) & 1) != 0) {
                    best = avail;
                }
                mf[avail] = best;
            }
        }

        Arrays.fill(skyline, 0);
        Arrays.fill(ttLo, 0L);
        ttClock = 0;
        bestFoundHeight = limit;

        return dfs(0);
    }

    private static String readNonEmptyLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty())
                return line;
        }
        return null;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String firstLine = readNonEmptyLine(br);
        if (firstLine == null)
            return;

        StringTokenizer st = new StringTokenizer(firstLine);
        H = Integer.parseInt(st.nextToken());
        W = Integer.parseInt(st.nextToken());

        String kLine = readNonEmptyLine(br);
        K = Integer.parseInt(kLine);

        allOris = new Orientation[K][];
        int minL = 1;
        int totalMinSpan = 0;

        for (int i = 0; i < K; i++) {
            String blockLine = readNonEmptyLine(br);
            boolean[][] g = parseBlock(blockLine);
            List<Orientation> unique = new ArrayList<>(4);

            for (int rot = 0; rot < 4; rot++) {
                if (g.length <= H && g[0].length <= W) {
                    Orientation ori = buildOrientation(g);
                    boolean dup = false;
                    for (Orientation existing : unique) {
                        if (existing.sameAs(ori)) {
                            dup = true;
                            break;
                        }
                    }
                    if (!dup)
                        unique.add(ori);
                }
                g = rotateCW(g);
            }

            if (unique.isEmpty()) {
                System.out.print("GAME OVER!");
                return;
            }

            allOris[i] = unique.toArray(new Orientation[0]);
            int blockMinH = Integer.MAX_VALUE;
            int blockMinSpan = Integer.MAX_VALUE;
            for (Orientation o : allOris[i]) {
                if (o.bh < blockMinH)
                    blockMinH = o.bh;
                if (o.span < blockMinSpan)
                    blockMinSpan = o.span;
            }
            if (blockMinH > minL)
                minL = blockMinH;
            totalMinSpan += blockMinSpan;
        }

        int areaMinL = (totalMinSpan + W - 1) / W;
        if (areaMinL > minL)
            minL = areaMinL;

        if (minL > H) {
            System.out.print("GAME OVER!");
            return;
        }

        activeOris = new Orientation[K][4];
        activeOriCnt = new int[K];
        remMinSpan = new int[K];
        remMinW = new int[K];
        remMinHeavy = new int[K];
        maxFillable = new int[K][H + 1];
        skyline = new int[W];
        savedSky = new int[K][W];
        candBuf = new int[K][4 * W];
        watchOri = new int[K];
        watchCol = new int[K];

        if (!canSolve(H)) {
            System.out.print("GAME OVER!");
            return;
        }

        int ans = bestFoundHeight;
        int lo = minL;
        int hi = ans - 1;

        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (canSolve(mid)) {
                ans = bestFoundHeight;
                hi = ans - 1;
            } else {
                lo = mid + 1;
            }
        }

        System.out.print(ans);
    }
}
