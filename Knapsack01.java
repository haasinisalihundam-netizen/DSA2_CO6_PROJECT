import java.util.*;

/**
 * CO6 – Dynamic Programming: 0/1 Knapsack for Bangalore-Mumbai Cargo Loading
 *
 * 8 consignments, capacity W=24 tons.
 *
 * Item  Weight(t)  Value(₹k)  v/w ratio
 *   A      5          40       8.00
 *   B      8          50       6.25
 *   C      3          20       6.67
 *   D     10          70       7.00
 *   E      4          30       7.50
 *   F      6          35       5.83
 *   G      7          45       6.43
 *   H      2          15       7.50
 *
 * Sub (a): Greedy by v/w ratio – show failure, then argue optimal.
 * Sub (b): Full DP table (9×25), optimal value, backtraced items.
 * Sub (c): Complete Java boilerplate + space optimisation discussion.
 * Sub (d): Fractional knapsack exchange-argument proof + real-world fit.
 */
public class Knapsack01 {

    static final String[] ITEM_NAMES = {"A","B","C","D","E","F","G","H"};
    static final int[] WEIGHTS = {5, 8, 3, 10, 4, 6, 7, 2};
    static final int[] VALUES  = {40,50,20, 70,30,35,45,15};
    static final int W = 24;
    static final int N = WEIGHTS.length;

    // ---------------------------------------------------------------
    // Sub (a): Greedy by v/w ratio
    // ---------------------------------------------------------------
    static void greedyAttempt() {
        System.out.println("=== Sub (a): Greedy Attempt (v/w ratio descending) ===");
        System.out.println();

        // Sort items by v/w ratio descending
        Integer[] idx = new Integer[N];
        for (int i = 0; i < N; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Double.compare(
            (double) VALUES[b] / WEIGHTS[b],
            (double) VALUES[a] / WEIGHTS[a]));

        System.out.printf("%-6s %-8s %-8s %-8s %-12s %-10s%n",
            "Item","Weight","Value","v/w","Cumul.Wt","Action");
        System.out.println("-".repeat(60));

        int totalW = 0, totalV = 0;
        List<Integer> packed = new ArrayList<>();
        for (int i : idx) {
            double ratio = (double) VALUES[i] / WEIGHTS[i];
            String action;
            if (totalW + WEIGHTS[i] <= W) {
                totalW += WEIGHTS[i];
                totalV += VALUES[i];
                packed.add(i);
                action = "PACK";
            } else {
                action = "SKIP (overflow)";
            }
            System.out.printf("%-6s %-8d %-8d %-8.2f %-12d %-10s%n",
                ITEM_NAMES[i], WEIGHTS[i], VALUES[i], ratio, totalW, action);
        }

        System.out.println();
        System.out.println("Greedy result:");
        System.out.print("  Items packed: ");
        for (int i : packed) System.out.print(ITEM_NAMES[i] + " ");
        System.out.println();
        System.out.printf("  Total weight: %d t%n", totalW);
        System.out.printf("  Total value : ₹%dk%n", totalV);

        System.out.println();
        System.out.printf("  Greedy value = ₹%dk. The DP solution (Sub b) confirms whether%n", totalV);
        System.out.println("  this is actually optimal, or whether a different combination wins.");
        System.out.println("  (For THIS instance greedy happens to tie the optimum — but greedy is");
        System.out.println("  not guaranteed to do so in general: once an item is skipped because it");
        System.out.println("  doesn't fit remaining capacity, greedy can never reconsider it even if");
        System.out.println("  swapping an earlier pick would free up room for a better combination.)");
    }

    // ---------------------------------------------------------------
    // Sub (b) + (c): 0/1 Knapsack DP + backtrace
    // ---------------------------------------------------------------
    /** Returns indices (1-based) of items included in the optimal subset. */
    static List<Integer> knapsack01(int[] weights, int[] values, int capacity) {
        int n = weights.length;
        int[][] dp = new int[n + 1][capacity + 1];

        // dp[0][*] = 0 by Java default
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {
                // TODO 1: skip-item case
                dp[i][w] = dp[i - 1][w];
                // TODO 2 & 3: take-item case (if feasible)
                if (weights[i - 1] <= w) {
                    dp[i][w] = Math.max(dp[i][w],
                        dp[i - 1][w - weights[i - 1]] + values[i - 1]);
                }
            }
        }

        // Back-trace
        List<Integer> chosen = new ArrayList<>();
        int w = capacity;
        for (int i = n; i >= 1; i--) {
            // TODO 4: if dp[i][w] != dp[i-1][w], item i was taken
            if (dp[i][w] != dp[i - 1][w]) {
                chosen.add(i);              // 1-based index
                w -= weights[i - 1];
            }
        }
        Collections.reverse(chosen);
        return chosen;
    }

    // ---------------------------------------------------------------
    // Print full DP table
    // ---------------------------------------------------------------
    static void printDPTable(int[] weights, int[] values, int capacity) {
        int n = weights.length;
        int[][] dp = new int[n + 1][capacity + 1];
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {
                dp[i][w] = dp[i - 1][w];
                if (weights[i - 1] <= w) {
                    dp[i][w] = Math.max(dp[i][w],
                        dp[i - 1][w - weights[i - 1]] + values[i - 1]);
                }
            }
        }

        System.out.println("=== Sub (b): Full DP Table dp[i][w] ===");
        System.out.printf("%-6s", "i\\w");
        for (int w = 0; w <= capacity; w++) System.out.printf("%4d", w);
        System.out.println();
        System.out.println("-".repeat(6 + 4 * (capacity + 1)));
        for (int i = 0; i <= n; i++) {
            if (i == 0) System.out.printf("%-6s", "i=0");
            else System.out.printf("i=%-3d", i);
            for (int w = 0; w <= capacity; w++) System.out.printf("%4d", dp[i][w]);
            System.out.println();
        }
        System.out.printf("%nOptimal value dp[%d][%d] = ₹%dk%n", n, capacity, dp[n][capacity]);
    }

    // ---------------------------------------------------------------
    // 1D space-optimised Knapsack
    // ---------------------------------------------------------------
    static int knapsack1D(int[] weights, int[] values, int capacity) {
        int[] dp = new int[capacity + 1];
        for (int i = 0; i < weights.length; i++) {
            // Iterate W in REVERSE to prevent using item i twice
            for (int w = capacity; w >= weights[i]; w--) {
                dp[w] = Math.max(dp[w], dp[w - weights[i]] + values[i]);
            }
        }
        return dp[capacity];
    }

    // ---------------------------------------------------------------
    // Sub (d): Fractional knapsack proof + real-world note (printed)
    // ---------------------------------------------------------------
    static void fractionalKnapsackProof() {
        System.out.println("\n=== Sub (d): When Greedy Works – Fractional Knapsack ===");
        System.out.println();
        System.out.println("Exchange-argument proof sketch:");
        System.out.println("  Suppose OPT solution does NOT pick items in v/w-descending order.");
        System.out.println("  Let item i have higher v/w than item j, but OPT takes fraction x_j of j");
        System.out.println("  and fraction x_i < 1 of i (with room to take more of i).");
        System.out.println("  Exchange: replace δ tons of j with δ tons of i (δ = min(x_j, 1-x_i)).");
        System.out.println("  Value change = δ·(v_i/w_i) - δ·(v_j/w_j) > 0 (since v_i/w_i > v_j/w_j).");
        System.out.println("  Weight unchanged. So OPT was not optimal – contradiction.");
        System.out.println("  → Greedy (sort by v/w desc, fill greedily, split last item) is OPTIMAL.");
        System.out.println();
        System.out.println("Real-world fractional fit:");
        System.out.println("  Bulk liquid cargo (edible oil, petroleum) or grain shipments:");
        System.out.println("  You can load any fraction of a tanker or a grain consignment.");
        System.out.println("  The 'items' are infinitely divisible → fractional knapsack applies.");
        System.out.println("  0/1 knapsack would be wrong here because splitting IS allowed.");
    }

    // ---------------------------------------------------------------
    // Main
    // ---------------------------------------------------------------
    public static void main(String[] args) {
        // Sub (a)
        greedyAttempt();

        System.out.println();

        // Sub (b): full DP table
        printDPTable(WEIGHTS, VALUES, W);
        System.out.println();

        // Sub (b) + (c): item recovery
        List<Integer> chosen = knapsack01(WEIGHTS, VALUES, W);
        System.out.println("Optimal items (1-based indices): " + chosen);
        int totalW = 0, totalV = 0;
        System.out.print("Items: ");
        for (int idx : chosen) {
            System.out.print(ITEM_NAMES[idx - 1] + " ");
            totalW += WEIGHTS[idx - 1];
            totalV += VALUES[idx - 1];
        }
        System.out.printf("%nTotal weight: %d t  Total value: ₹%dk%n", totalW, totalV);

        // Sub (c): 1D optimisation verification
        System.out.println();
        System.out.println("=== Sub (c): 1D-array space optimisation ===");
        int opt1D = knapsack1D(WEIGHTS, VALUES, W);
        System.out.printf("Optimal value (1D dp): ₹%dk  (matches 2D: %b)%n", opt1D, opt1D == totalV);
        System.out.println("Complexity:");
        System.out.println("  Time : O(n × W) = O(8 × 24) = 192 cell-fills");
        System.out.println("  Space: O(n × W) = 9×25 ints for 2D; O(W) = 25 ints for 1D");
        System.out.println("  1D trick: iterate w from W down to weights[i] → item i used at most once.");

        // Sub (d)
        fractionalKnapsackProof();
    }
}
