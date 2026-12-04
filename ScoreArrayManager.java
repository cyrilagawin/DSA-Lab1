import java.util.OptionalInt;

public class ScoreArrayManager {

    private int[] scores;
    private int capacity;
    private int size;

    public ScoreArrayManager(int initialCapacity) {
        // Guard against a negative capacity (new int[-1] would throw)
        this.capacity = Math.max(0, initialCapacity);
        this.scores = new int[this.capacity];
        this.size = 0;
    }

    /**
     * Doubles the backing array once the active region fills the capacity.
     * Time: O(size)  |  Space: O(size) transient
     */
    private void grow() {
        int newCapacity = (this.capacity == 0) ? 2 : this.capacity * 2;
        int[] newScores = new int[newCapacity];

        // Copy only the live elements, not the whole backing array
        System.arraycopy(this.scores, 0, newScores, 0, this.size);

        System.out.println("  [grow] Capacity " + this.capacity + " -> " + newCapacity
                + " (copied " + this.size + " active element(s)) | Cost: O(n)");

        this.scores = newScores;
        this.capacity = newCapacity;
    }

    /**
     * Seeds the array during setup. Deliberately does NOT grow:
     * it is a convenience for demos, not a general-purpose insert.
     */
    public void addInitial(int value) {
        if (this.size < this.capacity) {
            this.scores[this.size++] = value;
        } else {
            System.out.println("[Error] Seed failed: Array is full (capacity " + this.capacity + ").");
        }
    }

    /**
     * Prints the whole backing array so unused slots and growth are visible.
     * Time: O(n)  |  Space: O(1)
     */
    public void display() {
        System.out.print("Scores: [");

        for (int i = 0; i < this.capacity; i++) {
            System.out.print(this.scores[i] + (i < this.capacity - 1 ? ", " : ""));
        }

        System.out.println("] | Active Size: " + this.size
                + " | Capacity: " + this.capacity
                + " | Cost: O(n)\n");
    }

    /**
     * Returns the score at index, or an empty OptionalInt if the index is invalid.
     *
     * An empty Optional is used instead of a sentinel such as -1, because a score
     * of -1 is a legal value: with a sentinel, "lookup failed" and "the score is
     * -1" would be indistinguishable.
     *
     * Time: O(1)
     */
    public OptionalInt getScore(int index) {
        if (index >= 0 && index < this.size) {
            System.out.println("Accessed index " + index + " = " + this.scores[index] + " | Cost: O(1)");
            return OptionalInt.of(this.scores[index]);
        } else {
            System.out.println("[Error] Access failed: Index " + index + " out of active bounds.");
            return OptionalInt.empty();
        }
    }

    /**
     * Time: O(1)
     */
    public void updateScore(int index, int value) {
        if (index >= 0 && index < this.size) {
            this.scores[index] = value;
            System.out.println("Updated index " + index + " to " + value + " | Cost: O(1)");
        } else {
            System.out.println("[Error] Update failed: Index " + index + " out of active bounds.");
        }
    }

    /**
     * Shifts elements right to open a hole, then writes the new value.
     * Grows the backing array instead of failing when full.
     * Time: O(n) worst / O(1) best  |  amortized O(1) per insert across a sequence
     */
    public void insertAt(int index, int value) {
        // Validate the index FIRST so an invalid call never allocates memory
        if (index < 0 || index > this.size) {
            System.out.println("[Error] Insert failed: Index " + index + " out of bounds [0, " + this.size + "].");
            return;
        }

        if (this.size >= this.capacity) {
            grow();
        }

        // Shift right, iterating BACKWARDS so no element is overwritten
        for (int i = this.size; i > index; i--) {
            this.scores[i] = this.scores[i - 1];
        }

        this.scores[index] = value;
        ++this.size;
        System.out.println("Inserted " + value + " at index " + index + " | Cost: O(n)");
    }

    /**
     * Shifts elements left to close the gap left behind.
     * Time: O(n) worst / O(1) best (deleting the last element)
     */
    public void deleteAt(int index) {
        if (index >= 0 && index < this.size) {
            for (int i = index; i < this.size - 1; i++) {
                this.scores[i] = this.scores[i + 1];
            }

            // Clear the now-duplicated trailing slot, then shrink
            this.scores[this.size - 1] = 0;
            --this.size;
            System.out.println("Deleted element at index " + index + " | Cost: O(n)");
        } else {
            System.out.println("[Error] Delete failed: Index " + index + " out of bounds.");
        }
    }

    /**
     * In-place bubble sort with early exit on a clean pass.
     * Time: O(n^2) worst & average, O(n) best  |  Space: O(1)
     */
    public void bubbleSort() {
        if (this.size <= 1) {
            System.out.println("Bubble sorted (nothing to do) | Comparisons: 0 | Cost: O(1)");
            return;
        }

        int comparisons = 0;

        for (int pass = 0; pass <= this.size - 2; pass++) {
            boolean swapped = false;

            // Shrinking bound: the last `pass` slots are already final
            for (int i = 0; i <= this.size - 2 - pass; i++) {
                ++comparisons;
                if (this.scores[i] > this.scores[i + 1]) {
                    int temp = this.scores[i];
                    this.scores[i] = this.scores[i + 1];
                    this.scores[i + 1] = temp;
                    swapped = true;
                }
            }

            if (!swapped) {
                break; // Already ordered: one clean pass proves it
            }
        }

        System.out.println("Bubble sorted " + this.size + " element(s) | Comparisons: " + comparisons
                + " | Cost: O(n^2) worst / O(n) best");
    }

    public static void main(String[] args) {
        ScoreArrayManager m = new ScoreArrayManager(5);
        m.addInitial(72);
        m.addInitial(90);
        m.addInitial(84);

        System.out.println("--- Initial State ---");
        m.display();

        System.out.println("--- Test 1: Access first and last valid indexes ---");
        OptionalInt first = m.getScore(0);
        OptionalInt last = m.getScore(2);
        OptionalInt invalid = m.getScore(5);
        System.out.println("Returned -> first: " + first + ", last: " + last + ", invalid: " + invalid);
        m.display();

        System.out.println("--- Test 1b: A real score of -1 is no longer confused with an error ---");
        ScoreArrayManager negativeTest = new ScoreArrayManager(3);
        negativeTest.addInitial(-1);
        negativeTest.addInitial(10);
        OptionalInt realNegative = negativeTest.getScore(0);
        OptionalInt missing = negativeTest.getScore(9);
        System.out.println("Index 0 holds a genuine -1 -> " + realNegative + " (present: " + realNegative.isPresent() + ")");
        System.out.println("Index 9 does not exist      -> " + missing + " (present: " + missing.isPresent() + ")");

        System.out.println("--- Test 2: Insert 88 at index 1 (middle) ---");
        m.insertAt(1, 88);
        m.display();

        System.out.println("--- Test 3: Insert 99 at index 0 (front, all shift right) ---");
        m.insertAt(0, 99);
        m.display();

        System.out.println("--- Test 4: Update index 1 to 75 ---");
        m.updateScore(1, 75);
        m.display();

        System.out.println("--- Test 5: Delete final active element (index 4) ---");
        m.deleteAt(4);
        m.display();

        System.out.println("--- Test 6: Reject invalid indexes ---");
        m.insertAt(-1, 50);
        m.insertAt(10, 50);
        m.updateScore(99, 50);
        m.deleteAt(99);
        m.display();

        System.out.println("--- Test 7: Bubble sort the active scores ---");
        m.bubbleSort();
        m.display();

        // ---------------------------------------------------------------
        // Growth tests: unique to this version (the reference rejected full
        // arrays outright, so capacity could never change).
        // ---------------------------------------------------------------

        System.out.println("--- Test 8: Capacity growth (doubling) on a full array ---");
        ScoreArrayManager growTest = new ScoreArrayManager(4);
        growTest.addInitial(10);
        growTest.addInitial(20);
        growTest.addInitial(30);
        growTest.addInitial(40);
        System.out.println("State before growth (size == capacity == 4):");
        growTest.display();

        System.out.println("Insert 25 at index 2 -> array is full, so grow() fires:");
        growTest.insertAt(2, 25);
        growTest.display();

        System.out.println("Insert 5 at index 0 -> spare capacity remains, no growth:");
        growTest.insertAt(0, 5);
        growTest.display();

        System.out.println("--- Test 9: Growth from a zero-capacity array ---");
        ScoreArrayManager emptyTest = new ScoreArrayManager(0);
        System.out.println("State before growth (capacity 0):");
        emptyTest.display();
        emptyTest.insertAt(0, 42);
        emptyTest.display();

        System.out.println("--- Test 9b: Seeding past capacity is reported, not silently dropped ---");
        ScoreArrayManager seedTest = new ScoreArrayManager(2);
        seedTest.addInitial(1);
        seedTest.addInitial(2);
        seedTest.addInitial(3);
        seedTest.display();

        System.out.println("--- Test 10: Worst case vs best case for bubble sort ---");
        ScoreArrayManager worstCase = new ScoreArrayManager(5);
        worstCase.addInitial(50);
        worstCase.addInitial(40);
        worstCase.addInitial(30);
        worstCase.addInitial(20);
        worstCase.addInitial(10);
        System.out.println("Reverse-sorted (worst case, expect n(n-1)/2 = 10 comparisons):");
        worstCase.bubbleSort();
        worstCase.display();

        ScoreArrayManager bestCase = new ScoreArrayManager(5);
        bestCase.addInitial(10);
        bestCase.addInitial(20);
        bestCase.addInitial(30);
        bestCase.addInitial(40);
        bestCase.addInitial(50);
        System.out.println("Already sorted (best case, expect n-1 = 4 comparisons):");
        bestCase.bubbleSort();
        bestCase.display();
    }
}