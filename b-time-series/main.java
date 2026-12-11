import java.util.*;

public class Main {

    static class Command {
        String type, id;
        int time, duration, index;

        Command(String type, int time, String id, int duration, int index) {
            this.type = type;
            this.time = time;
            this.id = id;
            this.duration = duration;
            this.index = index;
        }
    }

    static class Operation {
        String type, id;
        int remaining, priority, orderTime;
        long orderSeq;
        boolean cancelled = false;
        boolean completed = false;

        Operation(String type, String id, int duration, int time, long seq) {
            this.type = type;
            this.id = id;
            this.remaining = duration;
            this.orderTime = time;
            this.orderSeq = seq;

            switch (type) {
                case "EMERGENCY":
                    priority = 0;
                    break;
                case "INSPECTION":
                    priority = 1;
                    break;
                case "LAND":
                    priority = 2;
                    break;
                case "TAKEOFF":
                    priority = 3;
                    break;
                default:
                    priority = 4;
            }
        }
    }

    static class Simulator {
        PriorityQueue<Operation> waiting = new PriorityQueue<>((a, b) -> {
            if (a.priority != b.priority)
                return Integer.compare(a.priority, b.priority);
            if (a.orderTime != b.orderTime)
                return Integer.compare(a.orderTime, b.orderTime);
            return Long.compare(a.orderSeq, b.orderSeq);
        });

        HashMap<String, Operation> byId = new HashMap<>();
        Operation current = null;
        boolean blocked = false;
        int blockEnd = -1;
        int inspectionCount = 0;
        int totalCommands;

        Simulator(int n) {
            totalCommands = n;
        }

        void startNext() {
            if (blocked || current != null)
                return;

            while (!waiting.isEmpty()) {
                Operation op = waiting.poll();
                if (op.cancelled || op.completed)
                    continue;
                current = op;
                return;
            }
        }

        void beginTime(int time) {
            if (current != null && current.remaining == 0) {
                Operation finished = current;
                current = null;
                finished.completed = true;

                if (finished.type.equals("LAND") ||
                        finished.type.equals("EMERGENCY")) {
                    Operation inspection = new Operation(
                            "INSPECTION",
                            null,
                            2,
                            time,
                            (long) totalCommands + inspectionCount++);
                    waiting.add(inspection);
                }
            }

            if (blocked && time >= blockEnd)
                blocked = false;

            startNext();
        }

        void process(Command c) {
            switch (c.type) {
                case "CANCEL": {
                    Operation op = byId.get(c.id);
                    if (op != null && !op.cancelled && !op.completed) {
                        op.cancelled = true;
                        if (current == op)
                            current = null;
                    }
                    break;
                }

                case "BLOCK": {
                    if (current != null) {
                        waiting.add(current);
                        current = null;
                    }

                    int newEnd = c.time + c.duration;
                    if (!blocked) {
                        blocked = true;
                        blockEnd = newEnd;
                    } else {
                        blockEnd = Math.max(blockEnd, newEnd);
                    }
                    break;
                }

                case "EMERGENCY":
                case "LAND":
                case "TAKEOFF":
                case "RESERVE": {
                    Operation op = new Operation(
                            c.type, c.id, c.duration, c.time, c.index);
                    byId.put(c.id, op);

                    if (c.type.equals("EMERGENCY") &&
                            !blocked &&
                            current != null &&
                            !current.type.equals("EMERGENCY")) {
                        waiting.add(current);
                        current = null;
                    }

                    waiting.add(op);
                    break;
                }
            }
        }

        int getState() {
            if (blocked)
                return 3;
            if (current == null)
                return 2;
            if (current.type.equals("EMERGENCY") ||
                    current.type.equals("INSPECTION"))
                return 3;
            return 2;
        }

        void tick() {
            if (!blocked && current != null)
                current.remaining--;
        }
    }

    static int getRank(String type) {
        switch (type) {
            case "CANCEL":
                return 0;
            case "BLOCK":
                return 1;
            case "EMERGENCY":
                return 2;
            case "LAND":
                return 3;
            case "TAKEOFF":
                return 4;
            case "RESERVE":
                return 5;
            default:
                return 6;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        ArrayList<Command> commands = new ArrayList<>();
        int[] queries = new int[151];
        int maxTime = 0;

        for (int i = 0; i < n; i++) {
            String type = sc.next();
            int time = sc.nextInt();
            maxTime = Math.max(maxTime, time);

            if (type.equals("T")) {
                queries[time]++;
            } else if (type.equals("BLOCK")) {
                int duration = sc.nextInt();
                commands.add(new Command(type, time, null, duration, i));
            } else if (type.equals("CANCEL")) {
                String id = sc.next();
                commands.add(new Command(type, time, id, 0, i));
            } else {
                String id = sc.next();
                int duration = sc.nextInt();
                commands.add(new Command(type, time, id, duration, i));
            }
        }

        commands.sort((a, b) -> {
            if (a.time != b.time)
                return Integer.compare(a.time, b.time);
            if (getRank(a.type) != getRank(b.type))
                return Integer.compare(getRank(a.type), getRank(b.type));
            return Integer.compare(a.index, b.index);
        });

        Simulator sim = new Simulator(n);
        StringBuilder answer = new StringBuilder();
        boolean firstAnswer = true;
        int ptr = 0;

        for (int t = 0; t <= maxTime; t++) {
            // Completion and block ending
            sim.beginTime(t);

            // Commands at this timestamp
            while (ptr < commands.size() && commands.get(ptr).time == t) {
                sim.process(commands.get(ptr));
                ptr++;
            }

            // Dispatch, then answer queries
            sim.startNext();

            for (int j = 0; j < queries[t]; j++) {
                if (!firstAnswer)
                    answer.append('\n');
                answer.append(sim.getState());
                firstAnswer = false;
            }

            // Advance one time unit
            sim.tick();
        }

        System.out.print(answer);
        sc.close();
    }
}
