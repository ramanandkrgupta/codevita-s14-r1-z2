#include <limits.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define MAX_R 40
#define MAX_C 40
#define MAX_K 12
#define MAX_T 100
#define MAX_MASK (1 << MAX_K)
#define DIRS 8
#define INF 4000000000000000000LL

typedef struct {
  int r, c;
  int vr, vc;
} Aircraft;

static long long dp[MAX_MASK][DIRS][MAX_T + 1];

static const int dr[DIRS] = {-1, -1, 0, 1, 1, 1, 0, -1};
static const int dc[DIRS] = {0, 1, 1, 1, 0, -1, -1, -1};

static int direction_id(const char *s) {
  if (strcmp(s, "N") == 0)
    return 0;
  if (strcmp(s, "NE") == 0)
    return 1;
  if (strcmp(s, "E") == 0)
    return 2;
  if (strcmp(s, "SE") == 0)
    return 3;
  if (strcmp(s, "S") == 0)
    return 4;
  if (strcmp(s, "SW") == 0)
    return 5;
  if (strcmp(s, "W") == 0)
    return 6;
  return 7; /* NW */
}

static int turn_steps(int from, int to) {
  int d = abs(from - to);
  return d < 8 - d ? d : 8 - d;
}

/* Move one axis by one second, reflecting only after crossing an edge. */
static void move_axis(int *position, int *velocity, int size) {
  if (size == 1) {
    *position = 0;
    *velocity = 0;
    return;
  }

  int next = *position + *velocity;

  if (next < 0) {
    next = -next;
    *velocity = -*velocity;
  } else if (next > size - 1) {
    next = 2 * (size - 1) - next;
    *velocity = -*velocity;
  }

  *position = next;
}

/*
 * Return the direction and distance of an aircraft from the gun.
 * Return -1 if it is not on one of the eight firing rays, is on the
 * gun cell, or is hidden behind an obstacle.
 */
static int visible_target(int gun_r, int gun_c, int target_r, int target_c,
                          char grid[MAX_R][MAX_C], int *distance) {
  int y = target_r - gun_r;
  int x = target_c - gun_c;
  int dir = -1;
  int dist = 0;

  if (y == 0 && x == 0)
    return -1;

  if (y < 0 && x == 0) {
    dir = 0;
    dist = -y;
  } else if (y < 0 && x > 0 && -y == x) {
    dir = 1;
    dist = -y;
  } else if (y == 0 && x > 0) {
    dir = 2;
    dist = x;
  } else if (y > 0 && x > 0 && y == x) {
    dir = 3;
    dist = y;
  } else if (y > 0 && x == 0) {
    dir = 4;
    dist = y;
  } else if (y > 0 && x < 0 && y == -x) {
    dir = 5;
    dist = y;
  } else if (y == 0 && x < 0) {
    dir = 6;
    dist = -x;
  } else if (y < 0 && x < 0 && y == x) {
    dir = 7;
    dist = -y;
  } else {
    return -1;
  }

  /* Only cells strictly between the gun and target block visibility. */
  for (int step = 1; step < dist; ++step) {
    int rr = gun_r + step * dr[dir];
    int cc = gun_c + step * dc[dir];
    if (grid[rr][cc] == '#')
      return -1;
  }

  *distance = dist;
  return dir;
}

int main(void) {
  int rows, cols;
  if (scanf("%d %d", &rows, &cols) != 2)
    return 0;

  char grid[MAX_R][MAX_C];
  int gun_r = -1, gun_c = -1;

  for (int r = 0; r < rows; ++r) {
    scanf("%s", grid[r]);
    for (int c = 0; c < cols; ++c) {
      if (grid[r][c] == '+') {
        gun_r = r;
        gun_c = c;
      }
    }
  }

  char initial_direction[8];
  scanf("%7s", initial_direction);
  int initial_dir = direction_id(initial_direction);

  int k;
  scanf("%d", &k);

  Aircraft aircraft[MAX_K];
  for (int i = 0; i < k; ++i) {
    scanf("%d %d %d %d", &aircraft[i].r, &aircraft[i].c, &aircraft[i].vr,
          &aircraft[i].vc);
  }

  int prerequisite[MAX_K] = {0};
  int d;
  scanf("%d", &d);

  for (int i = 0; i < d; ++i) {
    int a, b;
    scanf("%d %d", &a, &b);
    --a;
    --b;
    prerequisite[b] |= (1 << a);
  }

  int rotation_cost, fire_cost, cooldown;
  scanf("%d %d %d", &rotation_cost, &fire_cost, &cooldown);

  int deadline;
  scanf("%d", &deadline);

  if (gun_r < 0 || gun_c < 0 || k < 1 || k > MAX_K || deadline < 0 ||
      deadline > MAX_T) {
    printf("-1\n");
    return 0;
  }

  /* Precompute each aircraft's visible firing opportunity at each time. */
  signed char shot_dir[MAX_T + 1][MAX_K];
  unsigned char shot_dist[MAX_T + 1][MAX_K];

  for (int t = 0; t <= deadline; ++t) {
    for (int i = 0; i < k; ++i) {
      int dist = 0;
      int dir = visible_target(gun_r, gun_c, aircraft[i].r, aircraft[i].c, grid,
                               &dist);

      shot_dir[t][i] = (signed char)dir;
      shot_dist[t][i] = (unsigned char)dist;
    }

    /* Prepare aircraft positions for the next integer time. */
    if (t < deadline) {
      for (int i = 0; i < k; ++i) {
        move_axis(&aircraft[i].r, &aircraft[i].vr, rows);
        move_axis(&aircraft[i].c, &aircraft[i].vc, cols);
      }
    }
  }

  int state_count = 1 << k;

  /* Initialize all DP states as unreachable. */
  for (int mask = 0; mask < state_count; ++mask) {
    for (int dir = 0; dir < DIRS; ++dir) {
      for (int t = 0; t <= deadline; ++t) {
        dp[mask][dir][t] = INF;
      }
    }
  }

  /*
   * First shot: the gun starts at initial_dir and is available at time 0.
   * It needs turn_steps(initial_dir, target_dir) seconds to rotate.
   */
  for (int i = 0; i < k; ++i) {
    if (prerequisite[i] != 0)
      continue;

    int bit = 1 << i;
    for (int t = 0; t <= deadline; ++t) {
      int dir = shot_dir[t][i];
      if (dir < 0)
        continue;

      int turns = turn_steps(initial_dir, dir);
      if (t < turns)
        continue;

      long long energy = (long long)turns * rotation_cost +
                         (long long)shot_dist[t][i] * fire_cost;

      if (energy < dp[bit][dir][t])
        dp[bit][dir][t] = energy;
    }
  }

  /*
   * dp[mask][lastDir][time] is the minimum energy after destroying
   * exactly the aircraft in mask, with the last shot at 'time' and
   * the gun facing lastDir.
   *
   * For each state, prefix[dir][t] stores the best value whose last
   * shot happened at or before t. This makes the waiting-time choice
   * efficient.
   */
  for (int mask = 1; mask < state_count - 1; ++mask) {
    long long prefix[DIRS][MAX_T + 1];
    int has_state = 0;

    for (int dir = 0; dir < DIRS; ++dir) {
      long long best = INF;
      for (int t = 0; t <= deadline; ++t) {
        if (dp[mask][dir][t] < best)
          best = dp[mask][dir][t];
        prefix[dir][t] = best;
        if (best < INF)
          has_state = 1;
      }
    }

    if (!has_state)
      continue;

    for (int next = 0; next < k; ++next) {
      int bit = 1 << next;
      if (mask & bit)
        continue;

      /* Every prerequisite of this aircraft must already be gone. */
      if ((prerequisite[next] & mask) != prerequisite[next])
        continue;

      int next_mask = mask | bit;

      for (int t = 0; t <= deadline; ++t) {
        int new_dir = shot_dir[t][next];
        if (new_dir < 0)
          continue;

        long long best_before_fire = INF;

        for (int old_dir = 0; old_dir < DIRS; ++old_dir) {
          int turns = turn_steps(old_dir, new_dir);
          int latest_previous_time = t - cooldown - turns;

          if (latest_previous_time < 0)
            continue;

          long long previous = prefix[old_dir][latest_previous_time];

          if (previous == INF)
            continue;

          long long candidate = previous + (long long)turns * rotation_cost;

          if (candidate < best_before_fire)
            best_before_fire = candidate;
        }

        if (best_before_fire == INF)
          continue;

        long long total =
            best_before_fire + (long long)shot_dist[t][next] * fire_cost;

        if (total < dp[next_mask][new_dir][t])
          dp[next_mask][new_dir][t] = total;
      }
    }
  }

  int full_mask = state_count - 1;
  long long answer = INF;

  for (int dir = 0; dir < DIRS; ++dir) {
    for (int t = 0; t <= deadline; ++t) {
      if (dp[full_mask][dir][t] < answer)
        answer = dp[full_mask][dir][t];
    }
  }

  printf("%lld", answer == INF ? -1LL : answer);
  return 0;
}
