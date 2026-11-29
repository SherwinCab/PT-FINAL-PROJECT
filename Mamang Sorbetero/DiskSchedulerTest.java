/** Console tests for the algorithm core. Run: javac DiskScheduler.java DiskSchedulerTest.java && java DiskSchedulerTest */
public class DiskSchedulerTest {
    static int passed = 0, failed = 0;

    static void report(boolean ok, String line) {
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + line);
        if (ok) passed++; else failed++;
    }

    // Compares as strings so Integer vs Long (or int vs long) never causes a false FAIL.
    static void check(String label, Object expected, Object actual) {
        boolean ok = String.valueOf(expected).equals(String.valueOf(actual));
        report(ok, label + "  expected=" + expected + "  actual=" + actual);
    }

    static DiskScheduler.Input make(int head, int mn, int mx, boolean up, String q) {
        DiskScheduler.Input in = new DiskScheduler.Input();
        in.head = head; in.minCyl = mn; in.maxCyl = mx; in.up = up;
        in.req = DiskScheduler.parseList(q);
        return in;
    }

    static String seq(DiskScheduler.Input in, DiskScheduler.Result r) {
        return DiskScheduler.join(DiskScheduler.path(in, r), " ");
    }

    static void expectInvalid(String label, DiskScheduler.Input in) {
        String err = DiskScheduler.validate(in);
        report(err != null, label + ": " + err);
    }

    // Accepts either validate() returning an error OR parseList/make throwing.
    static void expectInvalidQueue(String label, int head, int mn, int mx, String q) {
        try {
            DiskScheduler.Input in = make(head, mn, mx, true, q);
            expectInvalid(label, in);
        } catch (IllegalArgumentException e) {
            report(true, label + ": " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("=== TC1: textbook sample (head 53, range 0-199) ===");
        DiskScheduler.Input t1 = make(53, 0, 199, true, "98 183 37 122 14 124 65 67");
        check("TC1 FCFS total", 640, DiskScheduler.fcfs(t1).total);
        check("TC1 SSTF total", 236, DiskScheduler.sstf(t1).total);
        check("TC1 SCAN up total", 331, DiskScheduler.scan(t1).total);
        check("TC1 SSTF sequence", "53 65 67 37 14 98 122 124 183", seq(t1, DiskScheduler.sstf(t1)));
        check("TC1 SCAN up sequence", "53 65 67 98 122 124 183 199 37 14", seq(t1, DiskScheduler.scan(t1)));
        t1.up = false;
        check("TC1 SCAN down total", 236, DiskScheduler.scan(t1).total);
        check("TC1 SCAN down sequence", "53 37 14 0 65 67 98 122 124 183", seq(t1, DiskScheduler.scan(t1)));

        System.out.println("\n=== TC2: different values (head 50, range 0-199) ===");
        DiskScheduler.Input t2 = make(50, 0, 199, true, "82, 170, 43, 140, 24, 16, 190");
        check("TC2 FCFS total", 642, DiskScheduler.fcfs(t2).total);
        check("TC2 SSTF total", 208, DiskScheduler.sstf(t2).total);
        check("TC2 SCAN up total", 332, DiskScheduler.scan(t2).total);
        t2.up = false;
        check("TC2 SCAN down total", 240, DiskScheduler.scan(t2).total);

        System.out.println("\n=== TC3: edge cases ===");
        check("TC3 SCAN down from boundary", 20, DiskScheduler.scan(make(0, 0, 50, false, "5 10 20")).total);
        DiskScheduler.Input t3b = make(20, 0, 50, true, "20");
        check("TC3 FCFS single request at head", 0, DiskScheduler.fcfs(t3b).total);
        check("TC3 SSTF single request at head", 0, DiskScheduler.sstf(t3b).total);
        // Pure SCAN always travels to the boundary (50) before stopping; a LOOK-style implementation would give 0.
        check("TC3 SCAN single request at head (goes to boundary 50)", 30, DiskScheduler.scan(t3b).total);
        check("TC3 SCAN up with request on min boundary", 190, DiskScheduler.scan(make(10, 0, 100, true, "20 0")).total);
        DiskScheduler.Input t3d = make(50, 0, 100, true, "40 60");
        check("TC3 SSTF tie-break (lower first)", "50 40 60", seq(t3d, DiskScheduler.sstf(t3d)));

        System.out.println("\n=== TC4: validation ===");
        expectInvalid("request outside range rejected", make(53, 0, 199, true, "98 250"));
        expectInvalid("head outside range rejected", make(300, 0, 199, true, "10 20"));
        expectInvalid("min >= max rejected", make(50, 50, 50, true, "50"));
        expectInvalidQueue("empty queue rejected", 10, 0, 100, "");
        try {
            DiskScheduler.parseList("12, abc, 5");
            report(false, "non-number rejected");
        } catch (IllegalArgumentException e) {
            report(true, "non-number rejected: " + e.getMessage());
        }

        System.out.println("\n=== Sample report (TC1, SCAN up) ===");
        t1.up = true;
        System.out.println(DiskScheduler.formatResult(t1, DiskScheduler.scan(t1)));
        System.out.println(DiskScheduler.formatComparison(t1, DiskScheduler.fcfs(t1), DiskScheduler.sstf(t1), DiskScheduler.scan(t1)));

        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}