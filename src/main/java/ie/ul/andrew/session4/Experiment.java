package ie.ul.andrew.session4;

import ie.ul.andrew.session3.Allocator;
import ie.ul.andrew.session3.Strategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Session 4: which strategy is best? Slide 20 claims "First-fit and best-fit better than
 * worst-fit in terms of speed and storage utilization". This program puts the same stream of
 * requests through your allocator three times, once per strategy, so you can check that claim.
 *
 * Run main() once your Session 3 tests pass.
 */
public class Experiment {

    // ---- Settings you can change (Task 4.3) ----
    static final int MEMORY_SIZE = 1000;   // units of memory
    static final int STEPS = 400;          // requests in one workload
    static final int MIN_REQUEST = 20;     // smallest allocation request
    static final int MAX_REQUEST = 200;    // largest allocation request
    static final int BUSY = 8;             // processes arrive faster than they exit until about this many are running
    static final long SEED = 16;           // change this to get a different (but repeatable) workload
    static final int RUNS = 200;           // workloads averaged in Task 4.3

    /** One step of a workload: a process asks for {@code size} units, or (size 0) exits and frees its memory. */
    public record Request(String process, int size) {
        public static Request allocate(String process, int size) {
            return new Request(process, size);
        }

        public static Request free(String process) {
            return new Request(process, 0);
        }

        public boolean isFree() {
            return size == 0;
        }
    }

    /** What happened when one strategy ran one workload. */
    public record Result(Strategy strategy, int requests, int failed, int failedButEnoughFree,
                         double averageUsedPercent, double holesExaminedPerRequest) {}

    /** Runs a workload through a fresh allocator using one strategy. */
    public static Result run(Strategy strategy, int memorySize, List<Request> workload) {
        Allocator memory = new Allocator(memorySize);
        Map<String, Integer> startOf = new HashMap<>();   // process -> start address of its block
        int requests = 0;
        int failed = 0;
        int failedButEnoughFree = 0;
        long usedTotal = 0;

        for (Request r : workload) {
            if (r.isFree()) {
                Integer start = startOf.remove(r.process());
                if (start != null) {          // a process whose request failed has nothing to free
                    memory.free(start);
                }
            } else {
                requests++;
                int start = memory.allocate(r.size(), strategy);
                if (start == -1) {
                    failed++;
                    // TODO (Task 4.1): the request failed. If there was enough free memory in TOTAL,
                    // just not in one piece, also count it in failedButEnoughFree.
                    if (memory.totalFree() >= r.size()) {
                        failedButEnoughFree++;
                    }

                } else {
                    startOf.put(r.process(), start);
                }
            }
            usedTotal += memorySize - memory.totalFree();
        }

        double averageUsedPercent = 100.0 * usedTotal / ((double) memorySize * workload.size());
        double holesExamined = requests == 0 ? 0 : (double) memory.chooser().examined() / requests;
        return new Result(strategy, requests, failed, failedButEnoughFree, averageUsedPercent, holesExamined);
    }

    /**
     * Makes a random but repeatable workload. At each step either a new process arrives or a random
     * running process exits. While fewer than {@code busy} processes are running, a new process
     * arrives 70% of the time; after that, only 30% of the time. So memory stays busy, but not swamped.
     * The workload does not depend on the strategy, so all three strategies get exactly the same requests.
     */
    public static List<Request> randomWorkload(long seed, int steps, int minSize, int maxSize, int busy) {
        Random random = new Random(seed);
        List<Request> workload = new ArrayList<>();
        List<String> running = new ArrayList<>();
        int next = 1;
        for (int i = 0; i < steps; i++) {
            double arrivalChance = running.size() < busy ? 0.7 : 0.3;
            if (running.isEmpty() || random.nextDouble() < arrivalChance) {
                String name = "P" + next++;
                workload.add(Request.allocate(name, minSize + random.nextInt(maxSize - minSize + 1)));
                running.add(name);
            } else {
                workload.add(Request.free(running.remove(random.nextInt(running.size()))));
            }
        }
        return workload;
    }

    public static void main(String[] args) {
        // ---- Task 4.2: one workload ----
        List<Request> workload = randomWorkload(SEED, STEPS, MIN_REQUEST, MAX_REQUEST, BUSY);
        System.out.printf("One workload: memory %d, %d steps, requests of %d-%d units, about %d processes, seed %d%n%n",
                MEMORY_SIZE, STEPS, MIN_REQUEST, MAX_REQUEST, BUSY, SEED);
        printHeader();
        for (Strategy s : Strategy.values()) {
            printRow(run(s, MEMORY_SIZE, workload));
        }

        // ---- Task 4.3: the average over many workloads ----
        System.out.printf("%nAverage over %d workloads (seeds 1-%d):%n%n", RUNS, RUNS);
        printHeader();
        for (Strategy s : Strategy.values()) {
            double requests = 0, failed = 0, enoughFree = 0, used = 0, examined = 0;
            for (int seed = 1; seed <= RUNS; seed++) {
                Result r = run(s, MEMORY_SIZE, randomWorkload(seed, STEPS, MIN_REQUEST, MAX_REQUEST, BUSY));
                requests += r.requests();
                failed += r.failed();
                enoughFree += r.failedButEnoughFree();
                used += r.averageUsedPercent();
                examined += r.holesExaminedPerRequest();
            }
            System.out.printf("%-10s %9.1f %8.1f %20.1f %15.1f%% %15.2f%n", s,
                    requests / RUNS, failed / RUNS, enoughFree / RUNS, used / RUNS, examined / RUNS);
        }
    }

    private static void printHeader() {
        System.out.printf("%-10s %9s %8s %20s %16s %15s%n",
                "Strategy", "Requests", "Failed", "Failed, enough free", "Avg memory used", "Holes looked at");
        System.out.printf("%-10s %9s %8s %20s %16s %15s%n", "", "", "", "in total", "", "per request");
    }

    private static void printRow(Result r) {
        System.out.printf("%-10s %9d %8d %20d %15.1f%% %15.2f%n", r.strategy(), r.requests(), r.failed(),
                r.failedButEnoughFree(), r.averageUsedPercent(), r.holesExaminedPerRequest());
    }
}
