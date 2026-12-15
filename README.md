# Lab 01: Main Memory Management

**Operating Systems Lab Exercise**  
**Duration:** 6 sessions of 45 minutes (Tuesday: Sessions 1–4, Wednesday: Sessions 5–6)  
**Language:** Java 17 or later  
**Testing:** JUnit 5 (set up for you by Maven)  
**Lecture material:** Chapter 9, slides 4–20 (protection, contiguous allocation, First / Best / Worst Fit)

## What you will build

Over the six sessions you build a small memory manager, one piece at a time:

| Session | You build | Slides |
|---|---|---|
| 1. Protection | Base and limit checking, and a CPU that switches between processes | 5–6, 12, 17–18 |
| 2. Choosing a hole | First Fit, Best Fit and Worst Fit | 20 |
| 3. Real allocation | An allocator that splits holes when it allocates and merges them when memory is freed | 19–20 |
| 4. Experiment | A comparison of the three strategies on the same stream of requests | 20 |
| 5. Speed | A count of how much searching each strategy does | 20 |
| 6. Consolidation | Catch-up, a paper worksheet and a short quiz | 7–20 |

Each session builds on the one before. Every session has **core** tasks (everyone should finish these) and a **stretch** task (if you finish early). If you don't finish the core tasks, carry on with them at the start of the next session. Session 6 has catch-up time.

## Project setup (first 5 minutes of Session 1)

1. Download `cs4023-lab-01.zip` and unzip it somewhere you can find it again (for example your Documents folder). Don't work from inside the zip file.

2. In IntelliJ IDEA: **File → Open**, choose the unzipped `cs4023-lab-01` folder (the one that contains `pom.xml`), and click **Trust Project** if asked. IntelliJ reads `pom.xml` and downloads JUnit 5 for you. The first time, this needs an internet connection and can take a minute.
3. Check that it works: in the Project panel, right-click `src/test/java/ie/ul/andrew/session1` and choose **Run 'Tests in session1'**. The tests run and fail: that's expected, because you haven't written any code yet.

**Run one session's tests at a time** by right-clicking that session's folder under `src/test/java/ie/ul/andrew/`. Tests for later sessions fail until you get to them.

```
src/main/java/ie/ul/andrew/
    session1/  MemoryManager.java, Cpu.java
    session2/  AllocationStrategy.java          (Session 5 comes back to this file)
    session3/  Hole.java, Strategy.java, Allocator.java
    session4/  Experiment.java
src/test/java/ie/ul/andrew/
    session1/ ... session5/                      (one test folder per session)
```

---

# Tuesday

## Session 1: Protection (45 minutes)

**Concept (slides 5–6, 17–18):** each process has a **base** register (where its memory starts) and a **limit** register (how much memory it has). The hardware checks every address a process uses: a legal logical address is at least 0 and less than the limit. The physical address is base + logical address. An illegal address causes a trap to the operating system.

### Task 1.1: Address translation (10 min) — core

**File:** `session1/MemoryManager.java`

Complete `translate(logicalAddress, baseRegister, limitRegister)` by filling in the three `TODO` steps.

**Tests:** `MemoryManagerTest` (4 tests).

### Task 1.2: Switching between processes (15 min) — core

**File:** `session1/Cpu.java`

The CPU has only **one** pair of base and limit registers, but many processes. The kernel keeps each process's base and limit in its process control block (PCB). On a context switch, it loads them into the registers.

1. Complete `contextSwitch`: load the process's base and limit from its PCB into the registers.
2. Complete `access`: translate the address with the `MemoryManager` (the `mmu` field), using the current registers.

**Tests:** `CpuTest` (4 tests).

### Checkpoint 1 (10 min)

1. A process has Base = **2000** and Limit = **100**. What is the physical address for logical address **50**? What happens with logical address **100**?
2. In `Cpu`, the registers are `private`, and only `contextSwitch` (the kernel) sets them. Slide 6 says the instructions that load base and limit are **privileged**. What could a user program do if it could load them itself?
3. `Cpu` adds the base to every address *while the program runs*. Slide 12 calls this **execution-time binding**. Because of it, the kernel can move a running process to another part of memory. Apart from copying the process's memory, what else would the kernel need to change?

> **Answers**
>
> 1. Logical address 50 maps to physical address **2050** (2000 + 50). The valid logical addresses are 0–99, so address 100 triggers a trap.
> 2. A program could change its base and limit to read or overwrite memory belonging to another process or the kernel.
> 3. The kernel must update the base in the process's PCB. If the process is running, it must also reload the CPU's base register. The limit stays the same because the size of the allocation has not changed.

### Stretch

Add a method `relocate(String name, int newBase)` to `Cpu` that moves a process to a new base. Think about what must also happen if that process is the one running right now. Write a test for it.

---

## Session 2: Choosing a hole (45 minutes)

**Concept (slide 20):** memory has free blocks of various sizes, called **holes**. When a process arrives, the OS must pick a hole that is big enough:

* **First Fit:** the first hole that is big enough.
* **Best Fit:** the smallest hole that is big enough. This must search the entire list, unless the list is ordered by size.
* **Worst Fit:** the largest hole. This must also search the entire list.

In this session a hole is just its size. The list of holes is in **memory-address order** (lowest address first), which is why "first" in First Fit means something. Each method returns the **index** of the chosen hole, or `-1` if no hole is big enough.

**File:** `session2/AllocationStrategy.java` (ignore the Session 5 part at the bottom for now).

### Task 2.1: Fix First Fit (5 min) — core
Find and fix the bug in `firstFit`. Test: `firstFitShouldReturnFirstSuitableHole`.

### Task 2.2: Best Fit (10 min) — core
Complete `bestFit`. Test: `bestFitShouldReturnSmallestSuitableHole`.

### Task 2.3: Worst Fit (10 min) — core
Complete `worstFit`. Test: `worstFitShouldReturnLargestSuitableHole`.

Then run all of `AllocationStrategyTest` (5 tests), including the exact-fit and no-fit tests.

### Task 2.4: Trace on paper (10 min) — core
The holes are **100, 500, 200, 400, 600** (in address order). Starting from that same list each time, which hole (give its size) does each strategy choose for a request of:

| Request | First Fit | Best Fit | Worst Fit |
|---|---|---|---|
| 150 | 500 | 200 | 600 |
| 450 | 500 | 500 | 600 |
| 600 | 600 | 600 | 600 |
| 50 | 100 | 100 | 600 |

### Checkpoint 2 (5 min)
1. Why is First Fit generally faster than Best Fit or Worst Fit?
2. Best Fit leaves the smallest leftover hole and Worst Fit leaves the largest. What is each one hoping to achieve?
3. Slide 20 claims that First Fit and Best Fit beat Worst Fit for storage use. **Write down whether you believe it**: you will test the claim in Session 4.

> **Answers**
>
> 1. First Fit stops as soon as a hole fits. For a request of 150, it checks just 100 and 500. Best Fit and Worst Fit scan all five holes because the list is in address order.
> 2. Best Fit aims to preserve larger holes for future requests. Worst Fit aims to leave a remainder large enough for another process to use.
> 3. I expect the claim to hold on average. For example, if a request for 50 is followed by one for 600, First Fit and Best Fit use the 100-unit hole first and can still satisfy the second request. Worst Fit reduces the 600-unit hole to 550, so the second request fails.

### Stretch
If two holes are equally good, which index does your `bestFit` return? Write a test that pins this down.

---

## Session 3: Real allocation (45 minutes)

**Concept (slide 19):** now holes have real addresses. A `Hole` has a `start` and a `size`, and `end()` is the first address after it. The OS keeps two lists: the **holes** (free memory, in address order) and the **allocated** blocks. Allocating takes memory from a hole. Freeing gives it back: *"Process exiting frees its partition, adjacent free partitions combined"*.

**File:** `session3/Allocator.java`. It uses your Session 2 strategies to pick the hole, so finish Session 2 first.

### Task 3.1: Allocate (15 min) — core
Complete `allocate`. The new block goes at the **start** of the chosen hole:

```
before:   [ hole 300..799 (500)                 ]
allocate 350:
after:    [ block 300..649 (350) ][ hole 650..799 (150) ]   <- the leftover stays in the same place in the list
```

If the request fits the hole exactly, remove the hole. Record the block in `allocated` and return its start address.

**Tests:** the six tests under the `Task 3.1` comment in `AllocatorTest`: `firstFitAllocatesAtStartOfHoleAndShrinksIt`, `bestFitUsesTheSmallestHoleThatFits`, `worstFitUsesTheLargestHole`, `exactFitRemovesTheHole`, `failedAllocationChangesNothing` and `allocationsFromEmptyMemoryGoOneAfterAnother`.

### Task 3.2: Free and merge (25 min) — core
Complete `addHole`, which `free` calls with the freed block. Insert the block into the hole list in address order, then merge it with any neighbour it touches. There are four cases:

```
1. no free neighbours:     [used][FREED][used]   -> one new hole
2. hole after:             [used][FREED][hole]   -> merge with the hole after
3. hole before:            [hole][FREED][used]   -> merge with the hole before
4. holes on both sides:    [hole][FREED][hole]   -> all three become one hole
```

Two blocks touch when one's `end()` equals the other's `start()`.

**Tests:** the six tests under the `Task 3.2` comment in `AllocatorTest`. They also use your `allocate`, so finish Task 3.1 first. When you're done, all 12 tests in `AllocatorTest` pass.

### Checkpoint 3 (5 min)
1. Why does merging need the hole list to be kept in address order?
2. You allocate four blocks from an empty memory and then free all four, in any order. How many holes should be left? Which test checks this?
3. Without merging, what would go wrong after a process exits?

> **Answers**
>
> 1. In address order, only the entries immediately before and after the newly freed block can touch it. Checking those two neighbours is enough to merge in both directions.
> 2. One hole should cover the entire memory. `freeingEverythingInAnyOrderGivesOneHole` in `AllocatorTest` checks this.
> 3. The allocator would treat adjacent free blocks as separate holes. For example, a request for 250 would fail even if two adjacent holes of 100 and 200 formed a continuous region of 300 units.

### Stretch
Write a method that prints a memory map, such as `[0-99 used][100-199 free][200-999 free]`. Would `[100-199 free][200-999 free]` ever appear once your merging works?

---

## Session 4: Experiment — which strategy is best? (45 minutes)

**Concept (slide 20):** the slide claims *"First-fit and best-fit better than worst-fit in terms of speed and storage utilization"*. `session4/Experiment.java` puts the **same** stream of requests through your allocator three times, once per strategy, and measures what happens. Processes arrive and exit at random, but repeatably (the `SEED` setting).

### Task 4.1: Spot a special kind of failure (10 min) — core
Some requests fail even though enough memory is free **in total**, because it isn't in one piece. Complete the `TODO` in `Experiment.run` so that these failures are counted in `failedButEnoughFree`.

**Test:** `ExperimentTest`. Read the comment in that test for a small worked example.

### Task 4.2: Run it (15 min) — core
1. **Before you run it, predict:** which strategy will fail the fewest requests? Which will use memory best?
2. Run `Experiment.main` (the green arrow next to `main`). Copy the first table here:

**Prediction**

Best Fit should fail the fewest requests and have the highest average memory use because it keeps larger holes available for later requests.

**Results for `SEED = 16`**

All three strategies received the same 204 allocation requests over 400 steps.

| Strategy | Failed | Failed, enough free in total | Avg memory used |
|---|---|---|---|
| FIRST_FIT | 29 | 28 | 62.4% |
| BEST_FIT | 27 | 21 | 63.7% |
| WORST_FIT | 38 | 36 | 59.1% |

(The "Holes looked at" column shows 0.00 until Session 5.)

### Task 4.3: Is one run enough? (15 min) — core
1. Change `SEED` to 2, then 3, then 4, and rerun each time. Look at the **Failed** column in the first table: does the same strategy always fail the fewest requests, and the same one the most?
2. Look at the second table, the average over 200 workloads. Rank the three strategies by **Failed**, then by **Avg memory used**. Does that agree with slide 20?
3. Try `MAX_REQUEST = 300`, then put it back to 200 and try `BUSY = 12`. Change only one setting at a time. Does the ranking in the **second** table stay the same?

**1. Failed requests by seed**

| Seed | First Fit | Best Fit | Worst Fit |
|---|---:|---:|---:|
| 2 | 36 | 39 | 42 |
| 3 | 30 | 30 | 32 |
| 4 | 35 | 32 | 35 |
| 16 | 29 | 27 | 38 |

First Fit had the fewest failures at seed 2. It tied with Best Fit at seed 3, and Best Fit won at seeds 4 and 16. Worst Fit had the most failures in each run, sharing last place with First Fit at seed 4.

**2. Averages over 200 workloads (seeds 1–200) with the default settings**

| Strategy | Failed | Failed, enough free in total | Avg memory used |
|---|---:|---:|---:|
| Best Fit | 31.0 | 25.1 | 62.9% |
| First Fit | 33.3 | 28.4 | 61.8% |
| Worst Fit | 36.9 | 34.0 | 59.3% |

Best Fit had the fewest failures and the highest memory use. First Fit ranked second on both measures, and Worst Fit ranked last. This supports the storage utilisation claim on slide 20. Session 5 measures search cost.

**3. Changing one setting at a time**

Each cell gives the mean number of failed requests and the mean percentage of memory used across the same 200 seeds.

| Settings | First Fit | Best Fit | Worst Fit |
|---|---:|---:|---:|
| `MAX_REQUEST = 300`, `BUSY = 8` | 67.1 / 64.3% | 66.1 / 65.9% | 69.2 / 62.3% |
| `MAX_REQUEST = 200`, `BUSY = 12` | 65.0 / 69.3% | 63.8 / 71.0% | 68.3 / 66.3% |

Both changes increased the average number of failures for all three strategies. The rankings stayed the same for both measures.

### Checkpoint 4 (5 min)
1. In the averaged table, which strategy failed the most requests and used memory the worst? Why might Worst Fit's idea of leaving large leftover holes not work out?
2. The "failed, enough free in total" requests are an example of **external fragmentation**, which the next lecture covers (slides 21–22). Which strategy suffers from it most?
3. Why can a single run be misleading?

> **Answers**
>
> 1. Worst Fit averaged **36.9 failures** and **59.3% memory use**. Repeatedly splitting the largest hole can leave several smaller holes, so a later large request may have nowhere to go.
> 2. Worst Fit suffered most from external fragmentation. On average, it failed **34.0** requests despite having enough free memory in total, compared with **28.4** for First Fit and **25.1** for Best Fit.
> 3. The order of arrivals and exits changes the sizes and locations of the holes. Seed 2 alone would suggest that First Fit fails the fewest requests, but Best Fit had fewer failures on average over 200 workloads.

### Stretch
Add a column to the results: the number of holes at the end of the run. Does the strategy with the most failures also leave the most holes?

---

# Wednesday

## Session 5: Speed (45 minutes)

**Concept (slide 20):** Best Fit and Worst Fit *"must search entire list, unless ordered by size"*. First Fit can stop at the first hole that fits. You will measure this.

**File:** `session2/AllocationStrategy.java` (the Session 5 part at the bottom), plus your loops from Session 2.

### Task 5.1: Count the holes looked at (10 min) — core
Add `examined++` to `firstFit`, `bestFit` and `worstFit` so it runs **once for every hole the loop looks at**, whether or not that hole fits. Put it at the top of the loop body.

**Tests:** `firstFitStopsAtTheFirstHoleThatFits`, `bestFitLooksAtEveryHole`, `worstFitLooksAtEveryHole` and `countsAddUpUntilReset` in `session5/SearchCostTest`.

### Task 5.2: Best Fit on a size-sorted list (10 min) — core
Complete `bestFitSorted`. The holes are sorted by size, smallest first, so the first hole that is big enough is also the best fit. Count every hole you look at.

**Tests:** `sortedBestFitStopsEarly` and `sortedBestFitWithNoFitLooksAtEveryHole`. When you're done, all 6 tests in `SearchCostTest` pass.

### Task 5.3: Measure (15 min) — core
Rerun `Experiment.main`. The "Holes looked at per request" column now has numbers. Which strategy does the least searching? Does that match slide 20?

### Checkpoint 5 (10 min)
1. Our allocator keeps holes in **address order**, because `free` needs that to merge. To use `bestFitSorted`, the OS would also need a list sorted by size. What extra work would every allocate and free then cost?
2. With about 5 holes, is a size-sorted list worth it? With 10,000 holes?
3. Putting Sessions 4 and 5 together: which strategy would you choose for an OS, and why?

### Stretch
Add a `BEST_FIT_SORTED` option to `Strategy` and `Allocator.chooseHole` that uses `bestFitSorted`. You will need to translate the index in the sorted list back to the index in the address-ordered list. Sort with a stable sort (Java's `List.sort` is stable), so holes of equal size stay in address order. Then it should give the same results as `BEST_FIT` in the experiment, with less searching.

---

## Session 6: Consolidation (45 minutes)

* **First 15 minutes:** finish any core task from Sessions 1–5. All the tests in `src/test/java` should pass.
* **Next 20 minutes:** the worksheet below, on paper and without running code. This is the kind of question you will see in the exam.
* **Last 10 minutes:** a short quiz and discussion.

### Worksheet

**Q1. Base and limit.** A process has Base = **4000** and Limit = **1200**. For each logical address, give the physical address or write *trap*: **0, 650, 1199, 1200, −5**.

**Q2. Address binding (slide 8).** When are addresses bound in each case: compile time, load time or execution time? Which case needs hardware support such as a relocation register?
(a) A program for a small embedded device always runs at address 0, and its addresses are fixed when it is compiled.
(b) A program is placed wherever there is room when it starts, and it never moves after that.
(c) The OS can move a running process to a different part of memory.

**Q3. Fit strategies with real allocation.** The holes, in address order, are **250, 700, 300, 150, 600, 100** (holes 1 to 6). Processes arrive in this order: **120, 450, 280, 160, 400**. Each allocation takes memory from the start of a hole, and the leftover stays in place. For First Fit, Best Fit and Worst Fit, say which hole each process goes into, and give the sizes of holes 1 to 6 at the end. If two holes are equally good, use the one at the lower address. Does any strategy fail to place a process?

**Q4. Dynamic loading and dynamic linking (slides 14–15).** Which one is described in each case? (You can use the same answer more than once.)
(a) A routine is not loaded until it is called.
(b) A small piece of code, the stub, finds the library routine in memory the first time it is called.
(c) This needs help from the operating system, because several processes share one copy of the routine.

**Q5. Logical and physical addresses (slides 10–12).** Which kind of address does the CPU generate, and which does the memory unit see? Which part of the hardware converts one to the other?

**Q6. Choosing a strategy.** Your experiments found that First Fit searches the least and Best Fit uses storage best. Describe a situation where you would choose First Fit anyway.

That's the end of Lab 01, well done!

---

## 📚 Additional resources

* **Operating System Concepts, 10th Edition** (Silberschatz, Galvin, Gagne): Chapter 9, Main Memory (sections 9.1–9.2)
* **JUnit 5 user guide:** https://junit.org/junit5/docs/current/user-guide/
