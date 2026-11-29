import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SeekWise - Disk Head Scheduling Visualizer (FCFS, SSTF, SCAN) with a Swing GUI.
 * Run: javac DiskScheduler.java SeekWise.java   then   java SeekWise
 */
public class SeekWise extends JFrame {

    private static final Color COL_FCFS = new Color(200, 40, 40);
    private static final Color COL_SSTF = new Color(30, 140, 60);
    private static final Color COL_SCAN = new Color(30, 80, 200);

    private final JTextField tfHead = new JTextField();
    private final JTextField tfMin = new JTextField("0");
    private final JTextField tfMax = new JTextField("199");
    private final JTextArea taQueue = new JTextArea(3, 20);
    private final JComboBox<String> cbDir =
            new JComboBox<>(new String[]{"Toward maximum (up)", "Toward minimum (down)"});
    private final JTextArea taOut = new JTextArea();
    private final GraphPanel graph = new GraphPanel();

    public SeekWise() {
        super("SeekWise - Disk Head Scheduling Visualizer (FCFS, SSTF, SCAN)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildInputPanel(), BorderLayout.WEST);

        taOut.setEditable(false);
        taOut.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        taOut.setMargin(new Insets(6, 8, 6, 8));
        taOut.setText("Enter the inputs on the left, then choose an algorithm.\n\n"
                + "Tip: click \"Load Sample\" to fill in an example.");
        JScrollPane sp = new JScrollPane(taOut);

        graph.setPreferredSize(new Dimension(660, 240));
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.add(sp, BorderLayout.CENTER);
        center.add(graph, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        setSize(1020, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------ input panel
    private JPanel buildInputPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(300, 600));

        JLabel title = new JLabel("SEEKWISE - DISK SCHEDULING");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        addLeft(p, title);
        p.add(Box.createVerticalStrut(10));

        addLeft(p, new JLabel("Initial head position:"));
        addLeft(p, fix(tfHead));
        p.add(Box.createVerticalStrut(8));
        addLeft(p, new JLabel("Minimum cylinder:"));
        addLeft(p, fix(tfMin));
        p.add(Box.createVerticalStrut(8));
        addLeft(p, new JLabel("Maximum cylinder:"));
        addLeft(p, fix(tfMax));
        p.add(Box.createVerticalStrut(8));
        addLeft(p, new JLabel("Request queue (comma or space separated):"));
        taQueue.setLineWrap(true);
        taQueue.setWrapStyleWord(true);
        JScrollPane qs = new JScrollPane(taQueue);
        qs.setPreferredSize(new Dimension(280, 70));
        qs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        addLeft(p, qs);
        p.add(Box.createVerticalStrut(8));
        addLeft(p, new JLabel("Initial SCAN direction:"));
        addLeft(p, fix(cbDir));
        p.add(Box.createVerticalStrut(14));

        JPanel grid = new JPanel(new GridLayout(3, 2, 8, 8));
        grid.add(button("FCFS", e -> run("FCFS")));
        grid.add(button("SSTF", e -> run("SSTF")));
        grid.add(button("SCAN (Elevator)", e -> run("SCAN")));
        grid.add(button("Compare All", e -> run("ALL")));
        grid.add(button("Load Sample", e -> loadSample()));
        grid.add(button("Clear", e -> clearAll()));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        addLeft(p, grid);
        p.add(Box.createVerticalStrut(8));
        JButton exit = button("Exit", e -> System.exit(0));
        exit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        addLeft(p, exit);
        p.add(Box.createVerticalStrut(14));

        JTextArea tip = new JTextArea("Tip: click \"Load Sample\" for a ready-made example, then \"Compare All\" "
                + "to see all three algorithms side by side.");
        tip.setEditable(false);
        tip.setOpaque(false);
        tip.setLineWrap(true);
        tip.setWrapStyleWord(true);
        tip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        addLeft(p, tip);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private static void addLeft(JPanel p, JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);
    }

    private static JComponent fix(JComponent c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        c.setPreferredSize(new Dimension(280, 28));
        return c;
    }

    private static JButton button(String text, java.awt.event.ActionListener l) {
        JButton b = new JButton(text);
        b.addActionListener(l);
        return b;
    }

    // ---------------------------------------------------------------- actions
    private DiskScheduler.Input readInput() {
        DiskScheduler.Input in = new DiskScheduler.Input();
        Integer head = DiskScheduler.parseInt(tfHead.getText());
        if (head == null) throw new IllegalArgumentException("Initial head position must be a whole number.");
        Integer mn = DiskScheduler.parseInt(tfMin.getText());
        if (mn == null) throw new IllegalArgumentException("Minimum cylinder must be a whole number.");
        Integer mx = DiskScheduler.parseInt(tfMax.getText());
        if (mx == null) throw new IllegalArgumentException("Maximum cylinder must be a whole number.");
        in.head = head;
        in.minCyl = mn;
        in.maxCyl = mx;
        in.req = DiskScheduler.parseList(taQueue.getText());
        in.up = cbDir.getSelectedIndex() == 0;
        String err = DiskScheduler.validate(in);
        if (err != null) throw new IllegalArgumentException(err);
        return in;
    }

    private void run(String which) {
        DiskScheduler.Input in;
        try {
            in = readInput();
        } catch (IllegalArgumentException ex) {
            graph.clear();
            taOut.setText("INPUT ERROR:\n  " + ex.getMessage() + "\n\nPlease correct the input and try again.");
            taOut.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DiskScheduler.Result a = DiskScheduler.fcfs(in);
        DiskScheduler.Result b = DiskScheduler.sstf(in);
        DiskScheduler.Result c = DiskScheduler.scan(in);
        List<Series> list = new ArrayList<>();
        String text;
        switch (which) {
            case "FCFS":
                text = DiskScheduler.formatResult(in, a);
                list.add(new Series("FCFS", DiskScheduler.path(in, a), COL_FCFS));
                break;
            case "SSTF":
                text = DiskScheduler.formatResult(in, b);
                list.add(new Series("SSTF", DiskScheduler.path(in, b), COL_SSTF));
                break;
            case "SCAN":
                text = DiskScheduler.formatResult(in, c);
                list.add(new Series("SCAN", DiskScheduler.path(in, c), COL_SCAN));
                break;
            default:
                text = DiskScheduler.formatComparison(in, a, b, c) + "\n" + DiskScheduler.formatResult(in, a)
                        + "\n" + DiskScheduler.formatResult(in, b) + "\n" + DiskScheduler.formatResult(in, c);
                list.add(new Series("FCFS", DiskScheduler.path(in, a), COL_FCFS));
                list.add(new Series("SSTF", DiskScheduler.path(in, b), COL_SSTF));
                list.add(new Series("SCAN", DiskScheduler.path(in, c), COL_SCAN));
        }
        taOut.setText(text);
        taOut.setCaretPosition(0);
        graph.setData(list, in.minCyl, in.maxCyl);
    }

    private void loadSample() {
        tfHead.setText("53");
        tfMin.setText("0");
        tfMax.setText("199");
        taQueue.setText("98, 183, 37, 122, 14, 124, 65, 67");
        cbDir.setSelectedIndex(0);
    }

    private void clearAll() {
        tfHead.setText("");
        tfMin.setText("0");
        tfMax.setText("199");
        taQueue.setText("");
        cbDir.setSelectedIndex(0);
        taOut.setText("Enter the inputs on the left, then choose an algorithm.");
        graph.clear();
    }

    // ------------------------------------------------------------------ graph
    private static class Series {
        final String name;
        final List<Integer> path;
        final Color color;

        Series(String name, List<Integer> path, Color color) {
            this.name = name;
            this.path = path;
            this.color = color;
        }
    }

    /** x-axis = cylinder, y-axis = step number (time goes downward). */
    private static class GraphPanel extends JPanel {
        private List<Series> series = new ArrayList<>();
        private int gmin = 0, gmax = 199;

        GraphPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Color.BLACK));
        }

        void setData(List<Series> s, int mn, int mx) {
            series = s;
            gmin = mn;
            gmax = mx;
            repaint();
        }

        void clear() {
            series = new ArrayList<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            FontMetrics fm = g.getFontMetrics();
            if (series.isEmpty()) {
                String msg = "Head movement graph appears here after you run an algorithm.";
                g.setColor(Color.DARK_GRAY);
                g.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
                return;
            }
            int left = 45, right = w - 25, top = 42, bottom = h - 14;
            int span = gmax - gmin;   // always > 0 (validated)
            int maxSteps = 1;
            for (Series s : series) maxSteps = Math.max(maxSteps, s.path.size() - 1);

            // legend and axis labels
            int lx = 10;
            for (Series s : series) {
                g.setColor(s.color);
                g.drawString("--- " + s.name, lx, 16);
                lx += 90;
            }
            g.setColor(new Color(60, 60, 60));
            String lo = String.valueOf(gmin), hi = String.valueOf(gmax);
            g.drawString(lo, left - fm.stringWidth(lo) / 2, 34);
            g.drawString(hi, right - fm.stringWidth(hi) / 2, 34);
            g.setColor(new Color(170, 170, 170));
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{2f, 3f}, 0f));
            g.drawLine(left, top - 6, left, bottom);
            g.drawLine(right, top - 6, right, bottom);

            g.setStroke(new BasicStroke(2f));
            for (Series s : series) {
                g.setColor(s.color);
                int n = s.path.size();
                int[] xs = new int[n], ys = new int[n];
                for (int i = 0; i < n; i++) {
                    xs[i] = left + (int) ((long) (s.path.get(i) - gmin) * (right - left) / span);
                    ys[i] = top + (int) ((long) i * (bottom - top) / maxSteps);
                }
                g.drawPolyline(xs, ys, n);
                for (int i = 0; i < n; i++) {
                    g.fillOval(xs[i] - 3, ys[i] - 3, 7, 7);
                    if (series.size() == 1) {
                        g.setColor(new Color(40, 40, 40));
                        g.drawString(String.valueOf(s.path.get(i)), xs[i] + 6, ys[i] + 4);
                        g.setColor(s.color);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------- main
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // use the default look and feel
        }
        SwingUtilities.invokeLater(() -> new SeekWise().setVisible(true));
    }
}
