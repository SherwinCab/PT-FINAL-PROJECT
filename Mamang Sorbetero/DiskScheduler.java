import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Core logic for Topic 4: Disk Scheduling (FCFS, SSTF, SCAN/Elevator).
 * No GUI code here, so it can be tested separately (see DiskSchedulerTest.java).
 */
public class DiskScheduler {

    // ------------------------------------------------------------ data types
    public static class Input {
        public int head = 0;            // initial head position
        public int minCyl = 0;          // minimum cylinder
        public int maxCyl = 199;        // maximum cylinder
        public boolean up = true;       // initial SCAN direction: true = toward max, false = toward min
        public List<Integer> req = new ArrayList<>();   // request queue in arrival order
    }

    public static class Step {
        public int from, to, dist;      // dist = |to - from|
        public boolean boundary;        // true when the move only reaches the disk boundary (SCAN)
        public String note;
    }

    public static class Result {
        public String name;
        public List<Step> steps = new ArrayList<>();
        public int total;               // total head movement
    }

    // --------------------------------------------------------------- parsing
    /** Returns the parsed whole number, or null if the text is not a valid whole number. */
    public static Integer parseInt(String s) {
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Numbers separated by commas, spaces, semicolons or new lines. */
    public static List<Integer> parseList(String s) {
        List<Integer> out = new ArrayList<>();
        String t = s.trim();
        if (t.isEmpty()) return out;
        for (String tok : t.split("[,;\\s]+")) {
            if (tok.isEmpty()) continue;
            Integer v = parseInt(tok);
            if (v == null) {
                throw new IllegalArgumentException(
                        "Invalid number in the request queue: '" + tok + "'. Use whole numbers only.");
            }
            out.add(v);
        }
        return out;
    }

    // ------------------------------------------------------------ validation
    /** Returns an error message, or null if the input is valid. */
    public static String validate(Input in) {
        if (in.minCyl >= in.maxCyl) return "Minimum cylinder must be less than the maximum cylinder.";
        if (in.head < in.minCyl || in.head > in.maxCyl)
            return "Initial head position (" + in.head + ") must be between " + in.minCyl + " and " + in.maxCyl + ".";
        if (in.req.isEmpty()) return "The request queue is empty. Enter at least one cylinder number.";
        if (in.req.size() > 500) return "Too many requests (maximum is 500).";
        for (int c : in.req) {
            if (c < in.minCyl || c > in.maxCyl)
                return "Request " + c + " is outside the disk range (" + in.minCyl + " - " + in.maxCyl + ").";
        }
        return null;
    }

    // ------------------------------------------------------------ algorithms
    private static void addStep(Result r, int from, int to, boolean boundary, String note) {
        Step s = new Step();
        s.from = from;
        s.to = to;
        s.dist = Math.abs(to - from);   // movement = absolute difference
        s.boundary = boundary;
        s.note = note;
        r.total += s.dist;
        r.steps.add(s);
    }

    /** First-Come First-Served: serve requests exactly in arrival order. */
    public static Result fcfs(Input in) {
        Result r = new Result();
        r.name = "FCFS";
        int cur = in.head;
        for (int c : in.req) {
            addStep(r, cur, c, false, "Serve (arrival order)");
            cur = c;
        }
        return r;
    }

    /**
     * Shortest Seek Time First: always serve the pending request closest to the head.
     * Tie-break: if two requests are equally close, the LOWER cylinder is served first.
     */
    public static Result sstf(Input in) {
        Result r = new Result();
        r.name = "SSTF";
        List<Integer> pending = new ArrayList<>(in.req);
        int cur = in.head;
        while (!pending.isEmpty()) {
            int best = 0;
            for (int i = 1; i < pending.size(); i++) {
                int di = Math.abs(pending.get(i) - cur);
                int db = Math.abs(pending.get(best) - cur);
                if (di < db || (di == db && pending.get(i) < pending.get(best))) best = i;
            }
            int c = pending.remove(best);
            addStep(r, cur, c, false, "Serve (nearest to head)");
            cur = c;
        }
        return r;
    }

    /**
     * SCAN (Elevator): move in the initial direction serving requests, travel all the way to the
     * disk boundary, then reverse and serve the remaining requests.
     */
    public static Result scan(Input in) {
        Result r = new Result();
        r.name = "SCAN";
        List<Integer> first = new ArrayList<>(), second = new ArrayList<>();
        for (int c : in.req) {
            if (in.up) { if (c >= in.head) first.add(c); else second.add(c); }
            else       { if (c <= in.head) first.add(c); else second.add(c); }
        }
        if (in.up) {
            Collections.sort(first);                                // ascending
            Collections.sort(second, Collections.reverseOrder());   // descending
        } else {
            Collections.sort(first, Collections.reverseOrder());    // descending
            Collections.sort(second);                               // ascending
        }
        int cur = in.head;
        for (int c : first) {
            addStep(r, cur, c, false, "Serve");
            cur = c;
        }
        int boundary = in.up ? in.maxCyl : in.minCyl;
        if (cur != boundary) {
            addStep(r, cur, boundary, true,
                    second.isEmpty() ? "Reach disk boundary" : "Reach disk boundary, then reverse");
            cur = boundary;
        }
        for (int c : second) {
            addStep(r, cur, c, false, "Serve (after reversing)");
            cur = c;
        }
        return r;
    }

    // ------------------------------------------------------------ formatting
    public static String join(List<Integer> v, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < v.size(); i++) {
            if (i > 0) sb.append(sep);
            sb.append(v.get(i));
        }
        return sb.toString();
    }

    /** Positions visited: the start, then every step's destination. */
    public static List<Integer> path(Input in, Result r) {
        List<Integer> p = new ArrayList<>();
        p.add(in.head);
        for (Step s : r.steps) p.add(s.to);
        return p;
    }

    /** Text report for one algorithm: sequence, step-by-step computation, total movement. */
    public static String formatResult(Input in, Result r) {
        StringBuilder o = new StringBuilder();
        o.append("==================== ").append(r.name).append(" ====================\n");
        o.append("Initial head position : ").append(in.head).append("\n");
        o.append("Disk range            : ").append(in.minCyl).append(" - ").append(in.maxCyl).append("\n");
        o.append("Request queue         : ").append(join(in.req, ", ")).append("\n");
        if (r.name.equals("SCAN"))
            o.append("Initial SCAN direction: ").append(in.up ? "toward MAX (up)" : "toward MIN (down)").append("\n");
        if (r.name.equals("SSTF"))
            o.append("Tie-break rule        : equal distance -> lower cylinder first\n");

        o.append("\nService sequence:\n  ").append(in.head);
        for (Step s : r.steps) {
            o.append(" -> ").append(s.to);
            if (s.boundary) o.append("[boundary]");
        }
        o.append("\n");

        o.append("\nHead movement per step:\n");
        o.append(String.format(Locale.US, "%5s%7s%7s   %-22s  %s\n", "Step", "From", "To", "Movement = |To - From|", "Note"));
        o.append("  ---------------------------------------------------------------\n");
        for (int i = 0; i < r.steps.size(); i++) {
            Step s = r.steps.get(i);
            String calc = "|" + s.to + " - " + s.from + "| = " + s.dist;
            o.append(String.format(Locale.US, "%5d%7d%7d   %-22s  %s\n", i + 1, s.from, s.to, calc, s.note));
        }
        o.append("\nTotal head movement = ");
        for (int i = 0; i < r.steps.size(); i++) {
            if (i > 0) o.append(" + ");
            o.append(r.steps.get(i).dist);
        }
        o.append(" = ").append(r.total).append(" cylinders\n");
        return o.toString();
    }

    /** Side-by-side comparison of all three algorithms. */
    public static String formatComparison(Input in, Result a, Result b, Result c) {
        Result[] all = {a, b, c};
        StringBuilder o = new StringBuilder();
        o.append("==================== COMPARISON ====================\n");
        o.append("Initial head: ").append(in.head).append("   Range: ").append(in.minCyl).append("-").append(in.maxCyl)
         .append("   Requests: ").append(in.req.size()).append("   SCAN direction: ")
         .append(in.up ? "up" : "down").append("\n\n");
        o.append(String.format(Locale.US, "%-12s%16s%20s%12s\n", "Algorithm", "Total movement", "Average/request", "vs FCFS"));
        o.append("  ---------------------------------------------------------------\n");
        int bestIdx = 0;
        for (int i = 0; i < 3; i++) {
            if (all[i].total < all[bestIdx].total) bestIdx = i;
            double avg = (double) all[i].total / in.req.size();
            String diff;
            if (i == 0 || a.total == 0) diff = "-";
            else diff = String.format(Locale.US, "%+.1f%%", 100.0 * (a.total - all[i].total) / a.total);
            o.append(String.format(Locale.US, "%-12s%16d%20.2f%12s\n", all[i].name, all[i].total, avg, diff));
        }
        o.append("\nShortest total head movement: ").append(all[bestIdx].name)
         .append(" (").append(all[bestIdx].total).append(" cylinders)\n");
        o.append("\nShort comparison:\n");
        o.append("  * FCFS : simplest and fair (arrival order), but usually the most head movement.\n");
        o.append("  * SSTF : usually the least movement, but far-away requests may wait too long (starvation).\n");
        o.append("  * SCAN : sweeps the disk like an elevator; no starvation and more uniform waiting time,\n");
        o.append("           but it travels to the disk boundary even when no request is there.\n");
        return o.toString();
    }
}
