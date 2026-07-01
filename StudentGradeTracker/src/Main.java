import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class Main extends JFrame {

    // ── Data ────────────────────────────────────────────────────────────────
    static class Student {
        String name, roll;
        double[] scores; // -1 = skipped

        Student(String name, String roll, double[] scores) {
            this.name = name; this.roll = roll; this.scores = scores;
        }
        double average() {
            double sum = 0; int n = 0;
            for (double s : scores) if (s >= 0) { sum += s; n++; }
            return n > 0 ? sum / n : 0;
        }
        double highest() {
            double m = -1;
            for (double s : scores) if (s >= 0 && s > m) m = s;
            return m < 0 ? 0 : m;
        }
        double lowest() {
            double m = 101;
            for (double s : scores) if (s >= 0 && s < m) m = s;
            return m > 100 ? 0 : m;
        }
        String grade() {
            double a = average();
            if (a >= 90) return "A+"; if (a >= 80) return "A";
            if (a >= 70) return "B";  if (a >= 60) return "C";
            if (a >= 40) return "D";  return "F";
        }
        boolean pass() { return average() >= 40; }
    }

    static final String[] SUBJECTS = {"Mathematics","Science","English","History","Computer Sci","Physical Ed"};

    // ── Palette ─────────────────────────────────────────────────────────────
    static final Color BG        = new Color(0xF7F7F5);
    static final Color SURFACE   = Color.WHITE;
    static final Color BORDER    = new Color(0xE2E0D8);
    static final Color ACCENT    = new Color(0x1A1A1A);
    static final Color MUTED     = new Color(0x888780);
    static final Color SUCCESS   = new Color(0x3B6D11);
    static final Color SUCCESS_BG= new Color(0xEAF3DE);
    static final Color DANGER    = new Color(0xA32D2D);
    static final Color DANGER_BG = new Color(0xFCEBEB);
    static final Color INFO      = new Color(0x185FA5);
    static final Color INFO_BG   = new Color(0xE6F1FB);
    static final Color WARN      = new Color(0x854F0B);
    static final Color WARN_BG   = new Color(0xFAEEDA);
    static final Color GOLD      = new Color(0xBA7517);

    // ── State ────────────────────────────────────────────────────────────────
    ArrayList<Student> students = new ArrayList<>();
    DefaultTableModel tableModel;
    JLabel lTotal, lAvg, lHigh, lLow;
    JPanel analyticsPanel;
    JTextField searchField;

    // ── Bootstrap ────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new Main().setVisible(true);
        });
    }

    public Main() {
        setTitle("Student Grade Tracker");
        setSize(980, 680);
        setMinimumSize(new Dimension(860, 580));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMain(),    BorderLayout.CENTER);
        refreshAll();
    }

    // ── Sidebar ──────────────────────────────────────────────────────────────
    JPanel buildSidebar() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(ACCENT);
        p.setPreferredSize(new Dimension(220, 0));
        p.setBorder(new EmptyBorder(24, 0, 24, 0));

        // Logo
        JLabel logo = new JLabel("  Grade Tracker");
        logo.setFont(new Font("SansSerif", Font.BOLD, 15));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        logo.setBorder(new EmptyBorder(0, 20, 20, 0));
        p.add(logo);

        JLabel sub = new JLabel("  Student management");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(0xAAAAAA));
        sub.setAlignmentX(LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(0, 8, 24, 0));
        p.add(sub);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x333333));
        sep.setMaximumSize(new Dimension(220, 1));
        p.add(sep);
        p.add(Box.createVerticalStrut(16));

        // Metric tiles
        p.add(metricTile("TOTAL STUDENTS", "0", Color.WHITE, ref -> lTotal = ref));
        p.add(Box.createVerticalStrut(8));
        p.add(metricTile("CLASS AVERAGE",  "—",  new Color(0x7EC8A4), ref -> lAvg  = ref));
        p.add(Box.createVerticalStrut(8));
        p.add(metricTile("HIGHEST AVG",    "—",  new Color(0xF6C96B), ref -> lHigh = ref));
        p.add(Box.createVerticalStrut(8));
        p.add(metricTile("LOWEST AVG",     "—",  new Color(0xF4937A), ref -> lLow  = ref));

        p.add(Box.createVerticalGlue());

        // Footer
        JLabel foot = new JLabel("  Passing mark: 40 / 100");
        foot.setFont(new Font("SansSerif", Font.PLAIN, 10));
        foot.setForeground(new Color(0x666666));
        foot.setAlignmentX(LEFT_ALIGNMENT);
        p.add(foot);

        return p;
    }

    JPanel metricTile(String label, String val, Color valColor, java.util.function.Consumer<JLabel> ref) {
        JPanel t = new JPanel(new BorderLayout(0, 4));
        t.setBackground(new Color(0x2A2A2A));
        t.setBorder(new EmptyBorder(12, 20, 12, 20));
        t.setMaximumSize(new Dimension(220, 70));
        t.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lbl.setForeground(new Color(0x999999));

        JLabel v = new JLabel(val);
        v.setFont(new Font("SansSerif", Font.BOLD, 20));
        v.setForeground(valColor);
        ref.accept(v);

        t.add(lbl, BorderLayout.NORTH);
        t.add(v,   BorderLayout.CENTER);
        return t;
    }

    // ── Main ─────────────────────────────────────────────────────────────────
    JTabbedPane buildMain() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG);
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.addTab("  Add Student  ",   buildAddTab());
        tabs.addTab("  All Students  ",  buildTableTab());
        tabs.addTab("  Analytics  ",     buildAnalyticsTab());
        return tabs;
    }

    // ── Add Tab ───────────────────────────────────────────────────────────────
    JTextField fName, fRoll;
    JTextField[] fScores = new JTextField[6];
    JLabel errorLabel;

    JPanel buildAddTab() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(28, 32, 28, 32)
        ));
        card.setMaximumSize(new Dimension(560, 9999));

        card.add(sectionTitle("Add New Student"));
        card.add(Box.createVerticalStrut(20));

        // Name + Roll row
        JPanel nameRow = new JPanel(new GridLayout(1, 2, 16, 0));
        nameRow.setBackground(SURFACE);
        fName = new JTextField(); fRoll = new JTextField();
        nameRow.add(formField("Student Name", fName));
        nameRow.add(formField("Roll Number", fRoll));
        nameRow.setMaximumSize(new Dimension(9999, 70));
        card.add(nameRow);
        card.add(Box.createVerticalStrut(20));

        card.add(sectionSubtitle("Subject Scores  (0 – 100, leave blank to skip)"));
        card.add(Box.createVerticalStrut(10));

        JPanel grid = new JPanel(new GridLayout(2, 3, 12, 12));
        grid.setBackground(SURFACE);
        grid.setMaximumSize(new Dimension(9999, 130));
        for (int i = 0; i < 6; i++) {
            fScores[i] = new JTextField();
            grid.add(formField(SUBJECTS[i], fScores[i]));
        }
        card.add(grid);
        card.add(Box.createVerticalStrut(20));

        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        errorLabel.setForeground(DANGER);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(8));

        JButton btn = accentButton("+ Add Student");
        btn.setMaximumSize(new Dimension(9999, 40));
        btn.addActionListener(e -> doAddStudent());
        card.add(btn);

        outer.add(card);
        return outer;
    }

    void doAddStudent() {
        String name = fName.getText().trim();
        String roll = fRoll.getText().trim();
        if (name.isEmpty()) { showError("Name cannot be empty."); return; }
        if (roll.isEmpty()) { showError("Roll number cannot be empty."); return; }
        for (Student s : students) {
            if (s.roll.equalsIgnoreCase(roll)) { showError("Roll number already exists."); return; }
        }
        double[] scores = new double[6];
        boolean any = false;
        for (int i = 0; i < 6; i++) {
            String t = fScores[i].getText().trim();
            if (t.isEmpty()) { scores[i] = -1; continue; }
            try {
                double v = Double.parseDouble(t);
                if (v < 0 || v > 100) { showError(SUBJECTS[i] + ": score must be 0–100."); return; }
                scores[i] = v; any = true;
            } catch (NumberFormatException ex) { showError(SUBJECTS[i] + ": invalid number."); return; }
        }
        if (!any) { showError("Enter at least one subject score."); return; }

        students.add(new Student(name, roll, scores));
        errorLabel.setText(" ");
        fName.setText(""); fRoll.setText("");
        for (JTextField f : fScores) f.setText("");
        refreshAll();
        JOptionPane.showMessageDialog(this,
                "\"" + name + "\" added successfully!",
                "Student Added", JOptionPane.INFORMATION_MESSAGE);
    }

    void showError(String msg) { errorLabel.setText("⚠  " + msg); }

    // ── Table Tab ─────────────────────────────────────────────────────────────
    JPanel buildTableTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setBackground(BG);
        searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by name or roll…");
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(240, 32));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });

        JButton delBtn = new JButton("Remove Selected");
        delBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        delBtn.setForeground(DANGER);
        delBtn.setBackground(DANGER_BG);
        delBtn.setBorder(new CompoundBorder(new LineBorder(new Color(0xF7C1C1), 1, true), new EmptyBorder(6, 14, 6, 14)));
        delBtn.setFocusPainted(false);
        delBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        delBtn.addActionListener(e -> doDelete());

        toolbar.add(searchField, BorderLayout.WEST);
        toolbar.add(delBtn,      BorderLayout.EAST);
        p.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"#","Name","Roll No.","Math","Sci","Eng","Hist","CS","PE","Average","Grade","Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        styleTable(table);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    void styleTable(JTable t) {
        t.setRowHeight(34);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setGridColor(BORDER);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(INFO_BG);
        t.setSelectionForeground(ACCENT);
        t.setBackground(SURFACE);
        t.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = t.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setBackground(new Color(0xF1EFE8));
        header.setForeground(MUTED);
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        header.setReorderingAllowed(false);

        // Col widths
        int[] widths = {32, 150, 90, 55, 55, 55, 55, 55, 55, 70, 55, 60};
        for (int i = 0; i < widths.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Grade + status cell renderer
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                cell.setBorder(new EmptyBorder(0, 8, 0, 8));
                cell.setHorizontalAlignment(col <= 2 ? LEFT : CENTER);
                if (!sel) {
                    cell.setBackground(row % 2 == 0 ? SURFACE : new Color(0xFAFAF8));
                    cell.setForeground(ACCENT);
                }
                if (val != null) {
                    String s = val.toString();
                    if (col == 10) { // Grade
                        cell.setOpaque(true);
                        switch (s) {
                            case "A+": case "A": cell.setBackground(SUCCESS_BG); cell.setForeground(SUCCESS); break;
                            case "B":  cell.setBackground(INFO_BG);    cell.setForeground(INFO);    break;
                            case "C":  cell.setBackground(WARN_BG);    cell.setForeground(WARN);    break;
                            default:   cell.setBackground(DANGER_BG);  cell.setForeground(DANGER);  break;
                        }
                    }
                    if (col == 11) {
                        cell.setOpaque(true);
                        if (s.equals("PASS")) { cell.setBackground(SUCCESS_BG); cell.setForeground(SUCCESS); }
                        else                  { cell.setBackground(DANGER_BG);  cell.setForeground(DANGER);  }
                    }
                }
                return cell;
            }
        });
    }

    void doDelete() {
        // find selected row by matching name+roll in filtered view
        // Since we rebuild the table from students, map row index to student
        // We tag each row with index via the "#" column
        JTable table = findTable();
        if (table == null) return;
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String roll = tableModel.getValueAt(row, 2).toString();
        students.removeIf(s -> s.roll.equals(roll));
        refreshAll();
    }

    JTable findTable() {
        // walk component tree to find the JTable
        return findTableIn(getContentPane());
    }

    JTable findTableIn(Container c) {
        for (Component comp : c.getComponents()) {
            if (comp instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) comp;
                if (sp.getViewport().getView() instanceof JTable) return (JTable) sp.getViewport().getView();
            }
            if (comp instanceof Container) {
                JTable t = findTableIn((Container) comp);
                if (t != null) return t;
            }
        }
        return null;
    }

    void filterTable() {
        String q = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        int rank = 1;
        ArrayList<Student> sorted = new ArrayList<>(students);
        sorted.sort((a, b) -> Double.compare(b.average(), a.average()));
        for (Student s : sorted) {
            if (!q.isEmpty() && !s.name.toLowerCase().contains(q) && !s.roll.toLowerCase().contains(q)) continue;
            tableModel.addRow(buildRow(rank++, s));
        }
    }

    Object[] buildRow(int rank, Student s) {
        Object[] row = new Object[12];
        row[0] = rank;
        row[1] = s.name;
        row[2] = s.roll;
        for (int i = 0; i < 6; i++) row[3 + i] = s.scores[i] >= 0 ? String.format("%.0f", s.scores[i]) : "—";
        row[9]  = String.format("%.1f", s.average());
        row[10] = s.grade();
        row[11] = s.pass() ? "PASS" : "FAIL";
        return row;
    }

    // ── Analytics Tab ─────────────────────────────────────────────────────────
    JPanel buildAnalyticsTab() {
        analyticsPanel = new JPanel(new BorderLayout());
        analyticsPanel.setBackground(BG);
        analyticsPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        return analyticsPanel;
    }

    void refreshAnalytics() {
        analyticsPanel.removeAll();
        if (students.isEmpty()) {
            JLabel empty = new JLabel("Add students to see analytics", SwingConstants.CENTER);
            empty.setFont(new Font("SansSerif", Font.PLAIN, 14));
            empty.setForeground(MUTED);
            analyticsPanel.add(empty, BorderLayout.CENTER);
            analyticsPanel.revalidate(); analyticsPanel.repaint();
            return;
        }

        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setBackground(BG);
        grid.add(buildGradeDistChart());
        grid.add(buildSubjectChart());
        analyticsPanel.add(buildBarChart(),   BorderLayout.NORTH);
        analyticsPanel.add(grid,              BorderLayout.CENTER);
        analyticsPanel.revalidate();
        analyticsPanel.repaint();
    }

    JPanel buildBarChart() {
        JPanel card = chartCard("Student Averages");
        JPanel bars = new JPanel();
        bars.setLayout(new BoxLayout(bars, BoxLayout.Y_AXIS));
        bars.setBackground(SURFACE);

        ArrayList<Student> sorted = new ArrayList<>(students);
        sorted.sort((a, b) -> Double.compare(b.average(), a.average()));

        for (Student s : sorted) {
            double a = s.average();
            bars.add(barRow(s.name, a, barColor(a)));
            bars.add(Box.createVerticalStrut(6));
        }
        JScrollPane sp = new JScrollPane(bars);
        sp.setBorder(null);
        sp.setBackground(SURFACE);
        sp.getViewport().setBackground(SURFACE);
        card.add(sp, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 200));
        return card;
    }

    JPanel buildGradeDistChart() {
        JPanel card = chartCard("Grade Distribution");
        String[] grades = {"A+","A","B","C","D","F"};
        Color[] colors  = {SUCCESS, SUCCESS, INFO, new Color(0xBA7517), DANGER, new Color(0x791F1F)};
        Color[] bgs     = {SUCCESS_BG, SUCCESS_BG, INFO_BG, WARN_BG, DANGER_BG, new Color(0xFCEBEB)};

        JPanel bars = new JPanel();
        bars.setLayout(new BoxLayout(bars, BoxLayout.Y_AXIS));
        bars.setBackground(SURFACE);

        int total = Math.max(students.size(), 1);
        for (int i = 0; i < grades.length; i++) {
            final String g = grades[i];
            long cnt = students.stream().filter(s -> s.grade().equals(g)).count();
            bars.add(gradeBar(g, (int) cnt, total, colors[i], bgs[i]));
            bars.add(Box.createVerticalStrut(6));
        }
        card.add(bars, BorderLayout.CENTER);
        return card;
    }

    JPanel buildSubjectChart() {
        JPanel card = chartCard("Subject Averages");
        JPanel bars = new JPanel();
        bars.setLayout(new BoxLayout(bars, BoxLayout.Y_AXIS));
        bars.setBackground(SURFACE);

        for (int i = 0; i < 6; i++) {
            final int idx = i;
            double avg = students.stream()
                    .filter(s -> s.scores[idx] >= 0)
                    .mapToDouble(s -> s.scores[idx])
                    .average().orElse(0);
            bars.add(barRow(SUBJECTS[i], avg, INFO));
            bars.add(Box.createVerticalStrut(6));
        }
        card.add(bars, BorderLayout.CENTER);
        return card;
    }

    JPanel chartCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(SURFACE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 13));
        t.setForeground(ACCENT);
        card.add(t, BorderLayout.NORTH);
        return card;
    }

    JPanel barRow(String label, double value, Color color) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(SURFACE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(MUTED);
        lbl.setPreferredSize(new Dimension(130, 18));

        JPanel track = new JPanel(null) {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xEEECE4));
                g2.fillRoundRect(0, 4, getWidth(), 8, 8, 8);
                int w = (int)(getWidth() * value / 100.0);
                g2.setColor(color);
                if (w > 0) g2.fillRoundRect(0, 4, w, 8, 8, 8);
            }
        };
        track.setBackground(SURFACE);

        JLabel val = new JLabel(String.format("%.1f", value));
        val.setFont(new Font("SansSerif", Font.PLAIN, 11));
        val.setForeground(MUTED);
        val.setPreferredSize(new Dimension(38, 18));
        val.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(lbl,   BorderLayout.WEST);
        row.add(track, BorderLayout.CENTER);
        row.add(val,   BorderLayout.EAST);
        return row;
    }

    JPanel gradeBar(String grade, int count, int total, Color fg, Color bg) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(SURFACE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel lbl = new JLabel(grade);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(fg);
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setBorder(new EmptyBorder(2, 8, 2, 8));
        lbl.setPreferredSize(new Dimension(36, 22));
        lbl.setHorizontalAlignment(SwingConstants.CENTER);

        final double pct = total > 0 ? (count * 100.0 / total) : 0;
        JPanel track = new JPanel(null) {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xEEECE4));
                g2.fillRoundRect(0, 4, getWidth(), 10, 10, 10);
                int w = (int)(getWidth() * pct / 100.0);
                g2.setColor(fg);
                if (w > 0) g2.fillRoundRect(0, 4, w, 10, 10, 10);
            }
        };
        track.setBackground(SURFACE);

        JLabel val = new JLabel(count + " (" + String.format("%.0f%%", pct) + ")");
        val.setFont(new Font("SansSerif", Font.PLAIN, 11));
        val.setForeground(MUTED);
        val.setPreferredSize(new Dimension(60, 22));
        val.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(lbl,   BorderLayout.WEST);
        row.add(track, BorderLayout.CENTER);
        row.add(val,   BorderLayout.EAST);
        return row;
    }

    Color barColor(double a) {
        if (a >= 80) return SUCCESS;
        if (a >= 60) return INFO;
        if (a >= 40) return GOLD;
        return DANGER;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    void refreshAll() {
        // Metrics
        lTotal.setText(String.valueOf(students.size()));
        if (students.isEmpty()) {
            lAvg.setText("—"); lHigh.setText("—"); lLow.setText("—");
        } else {
            double classAvg = students.stream().mapToDouble(Student::average).average().orElse(0);
            double high = students.stream().mapToDouble(Student::average).max().orElse(0);
            double low  = students.stream().mapToDouble(Student::average).min().orElse(0);
            lAvg.setText(String.format("%.1f", classAvg));
            lHigh.setText(String.format("%.1f", high));
            lLow.setText(String.format("%.1f", low));
        }
        filterTable();
        refreshAnalytics();
    }

    JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 16));
        l.setForeground(ACCENT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    JLabel sectionSubtitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    JPanel formField(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setBackground(SURFACE);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(MUTED);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    JButton accentButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(0x333333)); }
            public void mouseExited(MouseEvent e)  { b.setBackground(ACCENT); }
        });
        return b;
    }
}