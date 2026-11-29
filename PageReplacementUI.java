import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PageReplacementUI extends JFrame {

    // ---------- Theme ----------
    static final Color BG      = new Color(0x0A1020);
    static final Color CARD    = new Color(0x121B30);
    static final Color BORDER  = new Color(0x22304D);
    static final Color TEXT    = new Color(0xE6EDF7);
    static final Color MUTED   = new Color(0x8A9AB8);
    static final Color ACCENT  = new Color(0x22D3EE);
    static final Color HIT     = new Color(0x34D399);
    static final Color FAULT   = new Color(0xF87171);
    static final Font  UI      = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font  UI_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    static final Font  MONO    = new Font("Consolas", Font.PLAIN, 15);

    // ---------- Simulation ----------
    static class Sim {
        int[][] rows; boolean[] hit; int[] loaded; int[] pages; int hits, faults, n;
    }

    static Sim run(String algo, int[] pages, int n) {
        Sim s = new Sim();
        s.pages = pages; s.n = n;
        s.rows = new int[pages.length][]; s.hit = new boolean[pages.length]; s.loaded = new int[pages.length];
        int[] frames = new int[n], lastUsed = new int[n];
        java.util.Arrays.fill(frames, -1);
        int ptr = 0;

        for (int i = 0; i < pages.length; i++) {
            int p = pages[i], idx = -1;
            for (int j = 0; j < n; j++) if (frames[j] == p) idx = j;
            s.loaded[i] = -1;
            if (idx >= 0) {
                s.hit[i] = true; s.hits++;
                lastUsed[idx] = i;
            } else {
                s.faults++;
                int spot = -1;
                for (int j = 0; j < n; j++) if (frames[j] == -1) { spot = j; break; }
                if (algo.equals("FIFO")) {
                    spot = ptr; ptr = (ptr + 1) % n;
                } else if (spot == -1 && algo.equals("LRU")) {
                    spot = 0;
                    for (int j = 1; j < n; j++) if (lastUsed[j] < lastUsed[spot]) spot = j;
                } else if (spot == -1) { // Optimal
                    int farthest = -1; spot = 0;
                    for (int j = 0; j < n; j++) {
                        int k = i + 1;
                        while (k < pages.length && pages[k] != frames[j]) k++;
                        if (k > farthest) { farthest = k; spot = j; }
                    }
                }
                frames[spot] = p; lastUsed[spot] = i; s.loaded[i] = spot;
            }
            s.rows[i] = frames.clone();
        }
        return s;
    }

    // ---------- Components ----------
    static class RoundPanel extends JPanel {
        RoundPanel(LayoutManager lm) { super(lm); setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class GlowButton extends JButton {
        GlowButton(String t) {
            super(t);
            setFont(UI_BOLD); setForeground(BG); setFocusPainted(false);
            setBorder(new EmptyBorder(10, 26, 10, 26)); setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color top = getModel().isRollover() ? new Color(0x67E8F9) : ACCENT;
            g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), new Color(0x0EA5C4)));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static JTextField field(String value, int cols) {
        JTextField f = new JTextField(value, cols);
        f.setFont(MONO); f.setForeground(TEXT); f.setBackground(BG); f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
        return f;
    }

    static JLabel label(String t, Font f, Color c) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l;
    }

    static JPanel statCard(String name, String value, Color color) {
        RoundPanel p = new RoundPanel(new GridLayout(2, 1, 0, 2));
        p.setBorder(new EmptyBorder(12, 18, 12, 18));
        p.add(label(name.toUpperCase(), new Font("Segoe UI", Font.BOLD, 11), MUTED));
        p.add(label(value, new Font("Segoe UI", Font.BOLD, 24), color));
        return p;
    }

    // ---------- Results ----------
    JTabbedPane tabs = new JTabbedPane();
    JTextField refField = field("7 0 1 2 0 3 0 4 2 3 0 3 2", 28);
    JTextField frameField = field("3", 4);
    JLabel error = label(" ", UI, FAULT);

    JPanel resultPanel(Sim s) {
        String[] cols = new String[s.n + 3];
        cols[0] = "Step"; cols[1] = "Ref";
        for (int j = 0; j < s.n; j++) cols[2 + j] = "F" + (j + 1);
        cols[cols.length - 1] = "Result";

        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < s.pages.length; i++) {
            Object[] row = new Object[cols.length];
            row[0] = i + 1; row[1] = s.pages[i];
            for (int j = 0; j < s.n; j++) row[2 + j] = s.rows[i][j] == -1 ? "-" : String.valueOf(s.rows[i][j]);
            row[cols.length - 1] = s.hit[i] ? "HIT" : "FAULT";
            m.addRow(row);
        }

        JTable t = new JTable(m);
        t.setRowHeight(34); t.setShowGrid(false); t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(CARD); t.setFont(MONO); t.setFocusable(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setHorizontalAlignment(CENTER); l.setFont(MONO);
                l.setOpaque(true);
                l.setBackground(r % 2 == 0 ? CARD : new Color(0x0F1729));
                l.setForeground(TEXT);
                if (c == 0) l.setForeground(MUTED);
                if (c == 1) { l.setForeground(ACCENT); l.setFont(MONO.deriveFont(Font.BOLD)); }
                if (c >= 2 && c < cols.length - 1 && s.loaded[r] == c - 2) {
                    l.setForeground(ACCENT); l.setFont(MONO.deriveFont(Font.BOLD));
                    l.setBackground(new Color(0x12334A));
                }
                if (c == cols.length - 1) {
                    boolean h = "HIT".equals(v);
                    l.setForeground(h ? HIT : FAULT); l.setFont(UI_BOLD);
                }
                return l;
            }
        });
        JTableHeader th = t.getTableHeader();
        th.setReorderingAllowed(false);
        th.setDefaultRenderer((tb, v, sel, foc, r, c) -> {
            JLabel l = label(String.valueOf(v), new Font("Segoe UI", Font.BOLD, 12), MUTED);
            l.setHorizontalAlignment(SwingConstants.CENTER); l.setOpaque(true);
            l.setBackground(BG); l.setBorder(new EmptyBorder(10, 0, 10, 0));
            return l;
        });

        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        sp.getViewport().setBackground(CARD);

        double total = s.pages.length;
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total hits", String.valueOf(s.hits), HIT));
        stats.add(statCard("Total faults", String.valueOf(s.faults), FAULT));
        stats.add(statCard("Hit ratio", String.format("%.2f%%", s.hits / total * 100), ACCENT));
        stats.add(statCard("Fault ratio", String.format("%.2f%%", s.faults / total * 100), TEXT));

        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false); p.setBorder(new EmptyBorder(14, 0, 0, 0));
        p.add(sp, BorderLayout.CENTER);
        p.add(stats, BorderLayout.SOUTH);
        return p;
    }

    void simulate() {
        try {
            String[] parts = refField.getText().trim().split("[\\s,]+");
            int[] pages = new int[parts.length];
            for (int i = 0; i < parts.length; i++) pages[i] = Integer.parseInt(parts[i]);
            int n = Integer.parseInt(frameField.getText().trim());
            if (n < 1 || n > 10) throw new IllegalArgumentException("Frames must be between 1 and 10.");
            if (refField.getText().isBlank()) throw new IllegalArgumentException("Enter a reference string.");

            tabs.removeAll();
            for (String a : new String[] { "FIFO", "LRU", "Optimal" })
                tabs.addTab(a, resultPanel(run(a, pages, n)));
            error.setText(" ");
        } catch (NumberFormatException ex) {
            error.setText("Use whole numbers only, e.g. 7 0 1 2 0 3");
        } catch (IllegalArgumentException ex) {
            error.setText(ex.getMessage());
        }
    }

    // ---------- Frame ----------
    PageReplacementUI() {
        super("Page Replacement Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(BG); root.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        header.add(label("PAGE REPLACEMENT SIMULATOR", new Font("Segoe UI", Font.BOLD, 22), TEXT));
        header.add(label("Compare FIFO, LRU and Optimal side by side", UI, MUTED));

        // Controls
        RoundPanel controls = new RoundPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        controls.setBorder(new EmptyBorder(16, 16, 16, 16));
        GlowButton go = new GlowButton("Run simulation");
        go.addActionListener(e -> simulate());
        refField.addActionListener(e -> simulate());
        frameField.addActionListener(e -> simulate());
        controls.add(label("Reference string", UI, MUTED)); controls.add(refField);
        controls.add(label("Frames", UI, MUTED)); controls.add(frameField);
        controls.add(go);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(controls, BorderLayout.CENTER);
        top.add(error, BorderLayout.SOUTH);

        // Tabs
        tabs.setFont(UI_BOLD); tabs.setBackground(BG); tabs.setForeground(TEXT);
        tabs.setOpaque(false); tabs.setBorder(null);

        root.add(top, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
        simulate();
        setSize(900, 720); setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        UIManager.put("TabbedPane.contentAreaColor", BG);
        UIManager.put("TabbedPane.selected", CARD);
        UIManager.put("TabbedPane.borderHightlightColor", BG);
        UIManager.put("TabbedPane.darkShadow", BG);
        UIManager.put("TabbedPane.light", BG);
        UIManager.put("TabbedPane.focus", BG);
        UIManager.put("ScrollBar.thumb", BORDER);
        SwingUtilities.invokeLater(() -> new PageReplacementUI().setVisible(true));
    }
}
