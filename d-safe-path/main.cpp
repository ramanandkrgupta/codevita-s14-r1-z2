#pragma GCC optimize("O3")
#include <algorithm>
#include <cstdint>
#include <iostream>
#include <string>
#include <unordered_map>
#include <vector>

using namespace std;

struct Mask {
  uint64_t w[4] = {0, 0, 0, 0};

  inline void set(int i) { w[i >> 6] |= (1ULL << (i & 63)); }
  inline void reset(int i) { w[i >> 6] &= ~(1ULL << (i & 63)); }
  inline bool test(int i) const { return (w[i >> 6] >> (i & 63)) & 1ULL; }

  inline Mask operator|(const Mask &o) const {
    return {{w[0] | o.w[0], w[1] | o.w[1], w[2] | o.w[2], w[3] | o.w[3]}};
  }
  inline Mask operator&(const Mask &o) const {
    return {{w[0] & o.w[0], w[1] & o.w[1], w[2] & o.w[2], w[3] & o.w[3]}};
  }
  inline Mask andNot(const Mask &o) const {
    return {{w[0] & ~o.w[0], w[1] & ~o.w[1], w[2] & ~o.w[2], w[3] & ~o.w[3]}};
  }
  inline bool overlaps(const Mask &o) const {
    return (w[0] & o.w[0]) | (w[1] & o.w[1]) | (w[2] & o.w[2]) |
           (w[3] & o.w[3]);
  }
  inline int count() const {
    return __builtin_popcountll(w[0]) + __builtin_popcountll(w[1]) +
           __builtin_popcountll(w[2]) + __builtin_popcountll(w[3]);
  }
  inline bool operator==(const Mask &o) const {
    return w[0] == o.w[0] && w[1] == o.w[1] && w[2] == o.w[2] && w[3] == o.w[3];
  }
};

struct MaskHash {
  size_t operator()(const Mask &m) const {
    uint64_t h = m.w[0] ^ (m.w[1] * 0x9e3779b97f4a7c15ULL);
    h ^= (m.w[2] * 0xbf58476d1ce4e5b9ULL);
    h ^= (m.w[3] * 0x94d049bb133111ebULL);
    h ^= h >> 30;
    h *= 0xbf58476d1ce4e5b9ULL;
    h ^= h >> 27;
    h *= 0x94d049bb133111ebULL;
    h ^= h >> 31;
    return static_cast<size_t>(h);
  }
};

struct PathEntry {
  Mask mask;
  int count;
  int path[16];
};

int N, M, T, K, V, midT;
vector<char> cellChar;
int adj[225][4];
int parity[225];
Mask parityMask[2];

bool usable[16][225];
uint8_t inMask[16][225], outMask[16][225];
Mask pastSet[16][225], futureSet[16][225];

int totalPaths = 0;
int ansPath[16];

Mask blocked, curMask;
int curPath[16];
vector<PathEntry> halfEntries;
unordered_map<Mask, int, MaskHash> halfIdx;
unordered_map<Mask, bool, MaskHash> seenSecond;

inline bool checkParity(const Mask &avail, int startParity, int remSteps) {
  if (remSteps == 0)
    return true;
  int needOpp = (remSteps + 1) >> 1;
  int needSame = remSteps >> 1;
  if ((avail & parityMask[1 - startParity]).count() < needOpp)
    return false;
  if ((avail & parityMask[startParity]).count() < needSame)
    return false;
  return true;
}

void dfsCollectLeft(int t, int u) {
  if (t == 1) {
    auto it = halfIdx.find(curMask);
    if (it == halfIdx.end()) {
      halfIdx[curMask] = static_cast<int>(halfEntries.size());
      PathEntry e;
      e.mask = curMask;
      e.count = 1;
      for (int i = 1; i < midT; ++i)
        e.path[i] = curPath[i];
      halfEntries.push_back(e);
    } else if (halfEntries[it->second].count < 2) {
      halfEntries[it->second].count = 2;
    }
    return;
  }

  Mask avail = pastSet[t][u].andNot(blocked);
  if (!checkParity(avail, parity[u], t - 1))
    return;

  uint8_t im = inMask[t][u];
  for (int d = 0; d < 4; ++d) {
    if (!((im >> d) & 1))
      continue;
    int v = adj[u][d];
    if (!((outMask[t - 1][v] >> (d ^ 1)) & 1))
      continue;
    if (blocked.test(v))
      continue;

    blocked.set(v);
    curMask.set(v);
    curPath[t - 1] = v;
    dfsCollectLeft(t - 1, v);
    blocked.reset(v);
    curMask.reset(v);
  }
}

void dfsCollectRight(int t, int u) {
  if (t == T) {
    auto it = halfIdx.find(curMask);
    if (it == halfIdx.end()) {
      halfIdx[curMask] = static_cast<int>(halfEntries.size());
      PathEntry e;
      e.mask = curMask;
      e.count = 1;
      for (int i = midT + 1; i <= T; ++i)
        e.path[i] = curPath[i];
      halfEntries.push_back(e);
    } else if (halfEntries[it->second].count < 2) {
      halfEntries[it->second].count = 2;
    }
    return;
  }

  Mask avail = futureSet[t][u].andNot(blocked);
  if (!checkParity(avail, parity[u], T - t))
    return;

  uint8_t om = outMask[t][u];
  for (int d = 0; d < 4; ++d) {
    if (!((om >> d) & 1))
      continue;
    int v = adj[u][d];
    if (!((inMask[t + 1][v] >> (d ^ 1)) & 1))
      continue;
    if (blocked.test(v))
      continue;

    blocked.set(v);
    curMask.set(v);
    curPath[t + 1] = v;
    dfsCollectRight(t + 1, v);
    blocked.reset(v);
    curMask.reset(v);
  }
}

void dfsMatchRight(int t, int u, int midCell) {
  if (totalPaths >= 2)
    return;
  if (t == T) {
    auto it = seenSecond.find(curMask);
    if (it != seenSecond.end()) {
      if (it->second)
        totalPaths = 2;
      return;
    }
    bool matched = false;
    for (const auto &e : halfEntries) {
      if (!curMask.overlaps(e.mask)) {
        matched = true;
        totalPaths += e.count;
        if (totalPaths == 1) {
          for (int i = 1; i < midT; ++i)
            ansPath[i] = e.path[i];
          ansPath[midT] = midCell;
          for (int i = midT + 1; i <= T; ++i)
            ansPath[i] = curPath[i];
        } else {
          return;
        }
      }
    }
    seenSecond[curMask] = matched;
    return;
  }

  Mask avail = futureSet[t][u].andNot(blocked);
  if (!checkParity(avail, parity[u], T - t))
    return;

  uint8_t om = outMask[t][u];
  for (int d = 0; d < 4; ++d) {
    if (!((om >> d) & 1))
      continue;
    int v = adj[u][d];
    if (!((inMask[t + 1][v] >> (d ^ 1)) & 1))
      continue;
    if (blocked.test(v))
      continue;

    blocked.set(v);
    curMask.set(v);
    curPath[t + 1] = v;
    dfsMatchRight(t + 1, v, midCell);
    blocked.reset(v);
    curMask.reset(v);
    if (totalPaths >= 2)
      return;
  }
}

void dfsMatchLeft(int t, int u, int midCell) {
  if (totalPaths >= 2)
    return;
  if (t == 1) {
    auto it = seenSecond.find(curMask);
    if (it != seenSecond.end()) {
      if (it->second)
        totalPaths = 2;
      return;
    }
    bool matched = false;
    for (const auto &e : halfEntries) {
      if (!curMask.overlaps(e.mask)) {
        matched = true;
        totalPaths += e.count;
        if (totalPaths == 1) {
          for (int i = 1; i < midT; ++i)
            ansPath[i] = curPath[i];
          ansPath[midT] = midCell;
          for (int i = midT + 1; i <= T; ++i)
            ansPath[i] = e.path[i];
        } else {
          return;
        }
      }
    }
    seenSecond[curMask] = matched;
    return;
  }

  Mask avail = pastSet[t][u].andNot(blocked);
  if (!checkParity(avail, parity[u], t - 1))
    return;

  uint8_t im = inMask[t][u];
  for (int d = 0; d < 4; ++d) {
    if (!((im >> d) & 1))
      continue;
    int v = adj[u][d];
    if (!((outMask[t - 1][v] >> (d ^ 1)) & 1))
      continue;
    if (blocked.test(v))
      continue;

    blocked.set(v);
    curMask.set(v);
    curPath[t - 1] = v;
    dfsMatchLeft(t - 1, v, midCell);
    blocked.reset(v);
    curMask.reset(v);
    if (totalPaths >= 2)
      return;
  }
}

int main() {
  ios::sync_with_stdio(false);
  cin.tie(nullptr);

  if (!(cin >> N >> M))
    return 0;
  V = N * M;
  cellChar.resize(V);
  for (int r = 0; r < N; ++r) {
    for (int c = 0; c < M; ++c) {
      cin >> cellChar[r * M + c];
    }
  }

  cin >> T >> K;

  vector<vector<int>> cover(T + 1, vector<int>(V, 0));
  for (int i = 0; i < K; ++i) {
    int t, r1, c1, r2, c2;
    cin >> t >> r1 >> c1 >> r2 >> c2;
    --r1;
    --c1;
    --r2;
    --c2;
    int area = (r2 - r1 + 1) * (c2 - c1 + 1);
    int endT = (area > 4) ? min(T, t + 1) : t;
    for (int s = t; s <= endT; ++s) {
      for (int r = r1; r <= r2; ++r) {
        for (int c = c1; c <= c2; ++c) {
          cover[s][r * M + c]++;
        }
      }
    }
  }

  if (T > V) {
    cout << "Impossible";
    return 0;
  }

  for (int s = 1; s <= T; ++s) {
    for (int u = 0; u < V; ++u) {
      usable[s][u] = (cover[s][u] <= 1);
    }
  }

  if (T == 1) {
    int cnt = 0, lastU = -1;
    for (int u = 0; u < V; ++u) {
      if (usable[1][u]) {
        cnt++;
        lastU = u;
      }
    }
    if (cnt == 1)
      cout << cellChar[lastU];
    else
      cout << "Impossible";
    return 0;
  }

  const int dr[4] = {-1, 1, 0, 0};
  const int dc[4] = {0, 0, -1, 1};
  for (int r = 0; r < N; ++r) {
    for (int c = 0; c < M; ++c) {
      int u = r * M + c;
      parity[u] = (r + c) & 1;
      parityMask[parity[u]].set(u);
      for (int d = 0; d < 4; ++d) {
        int nr = r + dr[d], nc = c + dc[d];
        adj[u][d] =
            (nr >= 0 && nr < N && nc >= 0 && nc < M) ? (nr * M + nc) : -1;
      }
    }
  }

  bool changed = true;
  while (changed) {
    changed = false;

    for (int t = 1; t <= T; ++t) {
      for (int u = 0; u < V; ++u) {
        inMask[t][u] = 0;
        outMask[t][u] = 0;
      }
    }

    for (int u = 0; u < V; ++u) {
      if (!usable[1][u])
        continue;
      for (int d = 0; d < 4; ++d) {
        int v = adj[u][d];
        if (v != -1 && usable[2][v])
          inMask[2][v] |= (1 << (d ^ 1));
      }
    }
    for (int t = 2; t < T; ++t) {
      for (int u = 0; u < V; ++u) {
        if (!usable[t][u] || inMask[t][u] == 0)
          continue;
        for (int d = 0; d < 4; ++d) {
          if ((inMask[t][u] & ~(1 << d)) == 0)
            continue;
          int v = adj[u][d];
          if (v != -1 && usable[t + 1][v])
            inMask[t + 1][v] |= (1 << (d ^ 1));
        }
      }
    }

    for (int u = 0; u < V; ++u) {
      if (!usable[T - 1][u])
        continue;
      for (int d = 0; d < 4; ++d) {
        int v = adj[u][d];
        if (v != -1 && usable[T][v])
          outMask[T - 1][u] |= (1 << d);
      }
    }
    for (int t = T - 2; t >= 1; --t) {
      for (int u = 0; u < V; ++u) {
        if (!usable[t][u])
          continue;
        for (int d = 0; d < 4; ++d) {
          int v = adj[u][d];
          if (v != -1 && usable[t + 1][v] &&
              ((outMask[t + 1][v] & ~(1 << (d ^ 1))) != 0)) {
            outMask[t][u] |= (1 << d);
          }
        }
      }
    }

    for (int t = 1; t <= T; ++t) {
      for (int u = 0; u < V; ++u) {
        if (!usable[t][u])
          continue;
        bool ok = false;
        if (t == 1) {
          ok = (outMask[1][u] != 0);
        } else if (t == T) {
          ok = (inMask[T][u] != 0);
        } else {
          uint8_t im = inMask[t][u], om = outMask[t][u];
          ok = (im != 0 && om != 0 && !((im == om) && ((im & (im - 1)) == 0)));
        }
        if (!ok) {
          usable[t][u] = false;
          changed = true;
        }
      }
    }
    if (changed)
      continue;

    for (int u = 0; u < V; ++u) {
      pastSet[1][u] = Mask{};
      if (usable[1][u])
        pastSet[1][u].set(u);
    }
    for (int t = 2; t <= T; ++t) {
      for (int u = 0; u < V; ++u) {
        pastSet[t][u] = Mask{};
        if (!usable[t][u])
          continue;
        pastSet[t][u].set(u);
        for (int d = 0; d < 4; ++d) {
          if (!((inMask[t][u] >> d) & 1))
            continue;
          int v = adj[u][d];
          if ((outMask[t - 1][v] >> (d ^ 1)) & 1) {
            pastSet[t][u] = pastSet[t][u] | pastSet[t - 1][v];
          }
        }
      }
    }

    for (int u = 0; u < V; ++u) {
      futureSet[T][u] = Mask{};
      if (usable[T][u])
        futureSet[T][u].set(u);
    }
    for (int t = T - 1; t >= 1; --t) {
      for (int u = 0; u < V; ++u) {
        futureSet[t][u] = Mask{};
        if (!usable[t][u])
          continue;
        futureSet[t][u].set(u);
        for (int d = 0; d < 4; ++d) {
          if (!((outMask[t][u] >> d) & 1))
            continue;
          int v = adj[u][d];
          if ((inMask[t + 1][v] >> (d ^ 1)) & 1) {
            futureSet[t][u] = futureSet[t][u] | futureSet[t + 1][v];
          }
        }
      }
    }

    for (int t = 1; t <= T; ++t) {
      for (int u = 0; u < V; ++u) {
        if (!usable[t][u])
          continue;
        int p = parity[u];
        bool ok = true;
        if ((pastSet[t][u] & parityMask[p]).count() < (t + 1) / 2 ||
            (pastSet[t][u] & parityMask[1 - p]).count() < t / 2) {
          ok = false;
        }
        int rem = T - t + 1;
        if (ok && ((futureSet[t][u] & parityMask[p]).count() < (rem + 1) / 2 ||
                   (futureSet[t][u] & parityMask[1 - p]).count() < rem / 2)) {
          ok = false;
        }
        if (ok && (pastSet[t][u] | futureSet[t][u]).count() < T) {
          ok = false;
        }
        if (!ok) {
          usable[t][u] = false;
          changed = true;
        }
      }
    }

    for (int t = 1; t <= T; ++t) {
      int cnt = 0, onlyU = -1;
      for (int u = 0; u < V; ++u) {
        if (usable[t][u]) {
          cnt++;
          onlyU = u;
        }
      }
      if (cnt == 0) {
        cout << "Impossible";
        return 0;
      }
      if (cnt == 1) {
        for (int t2 = 1; t2 <= T; ++t2) {
          if (t2 != t && usable[t2][onlyU]) {
            usable[t2][onlyU] = false;
            changed = true;
          }
        }
      }
    }
  }

  midT = (1 + T) / 2;

  for (int u = 0; u < V && totalPaths < 2; ++u) {
    if (!usable[midT][u])
      continue;

    halfEntries.clear();
    halfIdx.clear();
    seenSecond.clear();

    if (pastSet[midT][u].count() <= futureSet[midT][u].count()) {
      blocked = Mask{};
      blocked.set(u);
      curMask = Mask{};
      curPath[midT] = u;
      dfsCollectLeft(midT, u);
      if (halfEntries.empty())
        continue;

      Mask inter = halfEntries[0].mask;
      Mask uni = halfEntries[0].mask;
      for (size_t i = 1; i < halfEntries.size(); ++i) {
        inter = inter & halfEntries[i].mask;
        uni = uni | halfEntries[i].mask;
      }
      if ((uni | futureSet[midT][u]).count() < T)
        continue;

      blocked = inter;
      blocked.set(u);
      curMask = Mask{};
      curPath[midT] = u;
      dfsMatchRight(midT, u, u);
    } else {
      blocked = Mask{};
      blocked.set(u);
      curMask = Mask{};
      curPath[midT] = u;
      dfsCollectRight(midT, u);
      if (halfEntries.empty())
        continue;

      Mask inter = halfEntries[0].mask;
      Mask uni = halfEntries[0].mask;
      for (size_t i = 1; i < halfEntries.size(); ++i) {
        inter = inter & halfEntries[i].mask;
        uni = uni | halfEntries[i].mask;
      }
      if ((uni | pastSet[midT][u]).count() < T)
        continue;

      blocked = inter;
      blocked.set(u);
      curMask = Mask{};
      curPath[midT] = u;
      dfsMatchLeft(midT, u, u);
    }
  }

  if (totalPaths == 1) {
    string result;
    result.reserve(T);
    for (int t = 1; t <= T; ++t)
      result.push_back(cellChar[ansPath[t]]);
    cout << result;
  } else {
    cout << "Impossible";
  }

  return 0;
}
