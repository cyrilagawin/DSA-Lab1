# CpE 211 – Data Structures and Algorithms


## Lab 1 – Arrays and Complexity Basics

**Course:** CpE 211 – Data Structures and Algorithms
**Program:** Computer Engineering
**Institution:** Cor Jesu College – College of Engineering
**Instructor:** Engr. Jamie Eduardo Rosal, MSCpE
**Deliverable:** `ScoreArrayManager.java`

---
```powershell
javac ScoreArrayManager.java
java ScoreArrayManager
```

Requirements: JDK 8+. The class contains its own main test harness, so no external input is needed.
---

## Scenario

A class adviser maintains a list of quiz scores and needs to inspect or update a score by position. The list starts with a chosen capacity but doubles automatically when it fills up, so it is not permanently fixed-size.

## Implementation – `ScoreArrayManager`

An int[] scores backing array plus three fields: scores, capacity, and the active size. Elements scores[0..size-1] are valid; slots scores[size..capacity-1] are unused.

|----------|----------|------|
| `Method` | Behavior | Cost |
|----------|----------|------|

`grow() (private)` | Doubles capacity, copies only active elements into a new array | O(n) |
`addInitial(int value)`	|Seeds a value during setup; reports an error if already full; never grows | O(1) |
`display()`	| Prints the whole backing array, active size, and capacity	| O(n) |
`getScore(int index)` | Returns the score as OptionalInt, or empty if out of bounds	| O(1) |
`updateScore(int index, int value)`	| Overwrites a score by position | O(1) |
`insertAt(int index, int value)` | Grows if full, shifts elements right, then inserts | O(n) worst / O(1) best |
`deleteAt(int index)` | Shifts elements left, clears the stale slot, then shrinks | O(n) worst / O(1) best |
`bubbleSort()` | In-place sort with early exit on a clean pass | O(n²) worst / O(n) best | 


## Design notes

- size vs capacity. capacity is how much memory was reserved; size is how many elements are in use. They diverge as soon as an insert or delete happens, so bounds checks validate against size, never against capacity.

- getScore returns OptionalInt, not int. A sentinel such as -1 would make a failed lookup indistinguishable from a genuine score of -1. See Test 1b.

- Index validation happens before grow(). An invalid index can never succeed, so it must not trigger an allocation.

- Growth is doubling, not incrementing. Over n appends the total copy work is 1 + 2 + 4 + … + n/2 ≈ n, which makes the amortised cost per append O(1). Growing by a constant per insert would make it O(n) amortised.

- addInitial deliberately does not grow. It is a setup helper, so it must be possible to construct a full array (Test 8 depends on it).

## Manual Trace 1 — insertAt(1, 88)
Into [72, 90, 84, 0, 0], active size = 3, capacity = 5 (no growth needed).

```
Step 0 (before): [72, 90, 84, 0, 0]   size = 3
Step 1: i = 3  scores[3] = scores[2]  [72, 90, 84, 84, 0]   84 moved right
Step 2: i = 2  scores[2] = scores[1]  [72, 90, 90, 84, 0]   90 moved right
Step 3: i = 1  scores[1] = scores[0]  [72, 72, 90, 84, 0]   72 moved right
Step 4: scores[1] = 88                [72, 88, 90, 84, 0]   size = 4
The loop counts down from size to index + 1. Counting up would read a slot that had already been overwritten and cascade one value across the array.
```

## Manual Trace 2 — insertAt(2, 25) on a full array (growth)
Into [10, 20, 30, 40], active size = 4, capacity = 4.

```
Step 0 (before): [10, 20, 30, 40]                    size = 4, capacity = 4  (full)
Step 1: size == capacity, so grow()
        newCapacity = 4 * 2 = 8, copy 4 live elements
                 [10, 20, 30, 40, 0, 0, 0, 0]        capacity = 8
Step 2: i = 4  scores[4] = scores[3]  [10, 20, 30, 40, 40, 0, 0, 0]   40 moved right
Step 3: i = 3  scores[3] = scores[2]  [10, 20, 30, 30, 40, 0, 0, 0]   30 moved right
Step 4: i = 2  scores[2] = scores[1]  [10, 20, 20, 30, 40, 0, 0, 0]   20 moved right
Step 5: scores[2] = 25                [10, 20, 25, 30, 40, 0, 0, 0]   size = 5
```

## Manual Trace 3 — bubbleSort() on [99, 75, 88, 90]

```
Pass 0  (bound = size-2-0 = 2, so i = 0..2)
  i = 0: 99 > 75  swap   [75, 99, 88, 90, 0]
  i = 1: 99 > 88  swap   [75, 88, 99, 90, 0]
  i = 2: 99 > 90  swap   [75, 88, 90, 99, 0]   swapped = true
Pass 1  (bound = size-2-1 = 1, so i = 0..1)
  i = 0: 75 > 88  no swap
  i = 1: 88 > 90  no swap                      swapped = false -> break
Result [75, 88, 90, 99, 0], 5 comparisons. The worst case for n = 4 would be 4·3/2 = 6, so the early exit saved one comparison.
```

## Test-Evidence Table

|----- | ---------------- | -------- | ------------- |
| Test | `Input / action` | Expected | Actual result |
|----- | ---------------- | -------- | ------------- |
 
Access first index	| `getScore(0)` | 72, O(1) | OptionalInt[72], O(1) |
Access last valid index	| `getScore(2)` | 84, O(1) | OptionalInt[84], O(1) |
Access invalid index | `getScore(5)` | Error + empty	| [Error] Access failed: Index 5 out of active bounds. → OptionalInt.empty |
Real -1 score | `getScore(0) where value is -1`	| Present | OptionalInt[-1], present: true |
Missing index |	`getScore(9)`	| Empty	| OptionalInt.empty, present: false |
Middle insert | `insertAt(1, 88)`	| [72, 88, 90, 84, 0]	| Same |
Front insert | `insertAt(0, 99)` | All shift right, [99, 72, 88, 90, 84] | Same |
Update | `updateScore(1, 75)`	| [99, 75, 88, 90, 84]	| Same |
Delete final active	| `deleteAt(4)` | [99, 75, 88, 90, 0] |	Same |
Reject invalid insert |	`insertAt(-1, 50), insertAt(10, 50)`	| Error	| [Error] Insert failed: Index ... out of bounds [0, 4]. |
Reject invalid update/delete | `updateScore(99, 50), deleteAt(99)` | Error | [Error] ... out of active bounds. / out of bounds. |
Sort nearly ordered |	`bubbleSort() on size 4` | [75, 88, 90, 99, 0]	| Same, 5 comparisons |
Growth on full array | `insertAt(2, 25) where size = capacity = 4` | Capacity 4 → 8	| [grow] Capacity 4 -> 8 (copied 4 active element(s)) |
No growth with spare room	| `insertAt(0, 5) after growth`	| No grow line	 | No grow line emitted |
Growth from empty |	`insertAt(0, 42) where capacity = 0`	| Capacity 0 → 2 | [grow] Capacity 0 -> 2 (copied 0 active element(s)) |
Seed past capacity	| `addInitial(3) where capacity = 2`	| Error	| [Error] Seed failed: Array is full (capacity 2). |
Sort worst case |	`bubbleSort() on reverse-sorted n = 5` | 	10 comparisons	| 10 comparisons |
Sort best case	| `bubbleSort() on sorted n = 5`	| 4 comparisons | 	4 comparisons |


## Sample Console Log
```
--- Initial State ---
Scores: [72, 90, 84, 0, 0] | Active Size: 3 | Capacity: 5 | Cost: O(n)

--- Test 1: Access first and last valid indexes ---
Accessed index 0 = 72 | Cost: O(1)
Accessed index 2 = 84 | Cost: O(1)
[Error] Access failed: Index 5 out of active bounds.
Returned -> first: OptionalInt[72], last: OptionalInt[84], invalid: OptionalInt.empty
Scores: [72, 90, 84, 0, 0] | Active Size: 3 | Capacity: 5 | Cost: O(n)

--- Test 1b: A real score of -1 is no longer confused with an error ---
Accessed index 0 = -1 | Cost: O(1)
[Error] Access failed: Index 9 out of active bounds.
Index 0 holds a genuine -1 -> OptionalInt[-1] (present: true)
Index 9 does not exist      -> OptionalInt.empty (present: false)
--- Test 2: Insert 88 at index 1 (middle) ---
Inserted 88 at index 1 | Cost: O(n)
Scores: [72, 88, 90, 84, 0] | Active Size: 4 | Capacity: 5 | Cost: O(n)

--- Test 3: Insert 99 at index 0 (front, all shift right) ---
Inserted 99 at index 0 | Cost: O(n)
Scores: [99, 72, 88, 90, 84] | Active Size: 5 | Capacity: 5 | Cost: O(n)

--- Test 4: Update index 1 to 75 ---
Updated index 1 to 75 | Cost: O(1)
Scores: [99, 75, 88, 90, 84] | Active Size: 5 | Capacity: 5 | Cost: O(n)

--- Test 5: Delete final active element (index 4) ---
Deleted element at index 4 | Cost: O(n)
Scores: [99, 75, 88, 90, 0] | Active Size: 4 | Capacity: 5 | Cost: O(n)

--- Test 6: Reject invalid indexes ---
[Error] Insert failed: Index -1 out of bounds [0, 4].
[Error] Insert failed: Index 10 out of bounds [0, 4].
[Error] Update failed: Index 99 out of active bounds.
[Error] Delete failed: Index 99 out of bounds.
Scores: [99, 75, 88, 90, 0] | Active Size: 4 | Capacity: 5 | Cost: O(n)

--- Test 7: Bubble sort the active scores ---
Bubble sorted 4 element(s) | Comparisons: 5 | Cost: O(n^2) worst / O(n) best
Scores: [75, 88, 90, 99, 0] | Active Size: 4 | Capacity: 5 | Cost: O(n)

--- Test 8: Capacity growth (doubling) on a full array ---
State before growth (size == capacity == 4):
Scores: [10, 20, 30, 40] | Active Size: 4 | Capacity: 4 | Cost: O(n)

Insert 25 at index 2 -> array is full, so grow() fires:
  [grow] Capacity 4 -> 8 (copied 4 active element(s)) | Cost: O(n)
Inserted 25 at index 2 | Cost: O(n)
Scores: [10, 20, 25, 30, 40, 0, 0, 0] | Active Size: 5 | Capacity: 8 | Cost: O(n)

Insert 5 at index 0 -> spare capacity remains, no growth:
Inserted 5 at index 0 | Cost: O(n)
Scores: [5, 10, 20, 25, 30, 40, 0, 0] | Active Size: 6 | Capacity: 8 | Cost: O(n)

--- Test 9: Growth from a zero-capacity array ---
State before growth (capacity 0):
Scores: [] | Active Size: 0 | Capacity: 0 | Cost: O(n)

  [grow] Capacity 0 -> 2 (copied 0 active element(s)) | Cost: O(n)
Inserted 42 at index 0 | Cost: O(n)
Scores: [42, 0] | Active Size: 1 | Capacity: 2 | Cost: O(n)

--- Test 9b: Seeding past capacity is reported, not silently dropped ---
[Error] Seed failed: Array is full (capacity 2).
Scores: [1, 2] | Active Size: 2 | Capacity: 2 | Cost: O(n)

--- Test 10: Worst case vs best case for bubble sort ---
Reverse-sorted (worst case, expect n(n-1)/2 = 10 comparisons):
Bubble sorted 5 element(s) | Comparisons: 10 | Cost: O(n^2) worst / O(n) best
Scores: [10, 20, 30, 40, 50] | Active Size: 5 | Capacity: 5 | Cost: O(n)

Already sorted (best case, expect n-1 = 4 comparisons):
Bubble sorted 5 element(s) | Comparisons: 4 | Cost: O(n^2) worst / O(n) best
Scores: [10, 20, 30, 40, 50] | Active Size: 5 | Capacity: 5 | Cost: O(n)
```

## Viva Questions – Lab 1
Q1: Why is scores[index] O(1), while inserting at index 0 is O(n)?

arr[index] is  𝑂(1) (Constant Time) because the computer can directly calculate the exact memory address of the element using base address arithmetic (Memory Address = Base Address + (index * element_size)), regardless of how large the array is. Inserting at index 0 is  𝑂(𝑛) 𝑛 (Linear Time) because every single existing element in the array must be shifted one position to the right to make room at the front. As the number of elements ( ) grows, the number of shift operations grows proportionally. 


## AI-Use Declaration
The guided OpenCode workflow in the lab was followed:

1. **Plan:**  described the data (int[] with capacity and size), required operations, and expected output before prompting.
1. **Ask:** requested pseudocode/explanation first, and explained each algorithm back (insert shift, delete shift, bubble sort bounds) before any final code was written.
3. **Inspect:** reviewed every loop, bounds condition, and shift direction chosen.
4. **Test:** ran normal, edge, and growth cases independently; all figures in the evidence table come from actual console output.
5. **Document:** this report records the process.

|------|--------|
| Item | Record |
|------|--------|
Model used	| OpenCode (instructor-approved agentic-AI workflow) |
Prompt used	| "Act as a Java tutor. Help me design pseudocode for Arrays and Complexity Basics. Do not write full code until I explain the algorithm back to you." |
Suggestion adopted	| Doubling growth with amortised O(1) appends; index validation before grow(); OptionalInt return from getScore instead of a -1 sentinel; cost annotations and a comparison counter in the output
Suggestion rejected |	Fixed capacity that throws when full (replaced by growth); tombstone deletion with a -1 marker (replaced by shift-left) |
Verification	| Every method exercised in main; the manual traces above match the actual console output

## AI Collaboration Statement
This lab report and code repository were developed using an AI-assisted workflow. Generative AI was used to assist in structuring pseudocode, formatting execution traces, and organizing documentation. The final logic, bounds checking, and complexity analyses were verified and executed by the student in compliance with CpE 211 course policies.