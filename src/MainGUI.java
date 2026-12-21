import exceptionsCustoms.*;
import interfaceTask.ToDoListManager;
import tasks.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class MainGUI extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────────────
    private static final Color BG_DARK      = new Color(18,  18,  24);
    private static final Color BG_PANEL     = new Color(26,  26,  36);
    private static final Color BG_CARD      = new Color(34,  34,  48);
    private static final Color BG_HOVER     = new Color(44,  44,  62);
    private static final Color ACCENT       = new Color(120, 86, 255);   // violet
    private static final Color ACCENT_SOFT  = new Color(90,  60, 200);
    private static final Color TEXT_PRIMARY = new Color(230, 228, 255);
    private static final Color TEXT_MUTED   = new Color(140, 136, 170);
    private static final Color GREEN        = new Color(72,  199, 142);
    private static final Color ORANGE       = new Color(255, 179, 71);
    private static final Color RED          = new Color(255, 90,  90);
    private static final Color YELLOW       = new Color(255, 214, 70);

    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font FONT_SUB    = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_MONO   = new Font("Consolas",  Font.PLAIN, 12);
    private static final Font FONT_BADGE  = new Font("Segoe UI", Font.BOLD,  11);

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ── State ─────────────────────────────────────────────────────────────────
    private final ToDoListManager manager = new ToDoList();
    private final TaskManagementFile fileManager = new TaskManagementFile();
    private DefaultTableModel tableModel;
    private JTable taskTable;
    private JLabel countLabel;

    // ─────────────────────────────────────────────────────────────────────────
    public MainGUI() {
        applyGlobalLAF();
        setTitle("✦ To-Do Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 640);
        setMinimumSize(new Dimension(760, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);

        setLayout(new BorderLayout(0, 0));
        add(buildSidebar(),  BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);

        setVisible(true);
    }

    // ── Global LAF tweaks ────────────────────────────────────────────────────
    private void applyGlobalLAF() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UIManager.put("Panel.background",          BG_DARK);
        UIManager.put("OptionPane.background",     BG_PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("TextField.background",      BG_CARD);
        UIManager.put("TextField.foreground",      TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", ACCENT);
        UIManager.put("TextField.border",
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT.darker(), 1),
                        BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        UIManager.put("ComboBox.background",       BG_CARD);
        UIManager.put("ComboBox.foreground",       TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("Button.background",         ACCENT);
        UIManager.put("Button.foreground",         Color.WHITE);
        UIManager.put("Button.font",               FONT_SUB);
        UIManager.put("Label.foreground",          TEXT_PRIMARY);
        UIManager.put("Label.font",                FONT_BODY);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(BG_PANEL);
        side.setPreferredSize(new Dimension(210, 0));
        side.setLayout(new BorderLayout());
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1,
                new Color(50, 50, 70)));

        // Logo area
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 18));
        logo.setBackground(BG_PANEL);
        JLabel logoLbl = new JLabel("✦ TaskFlow");
        logoLbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logoLbl.setForeground(ACCENT);
        logo.add(logoLbl);

        // Nav buttons
        JPanel nav = new JPanel();
        nav.setBackground(BG_PANEL);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(8, 0, 8, 0));

        nav.add(sideBtn("＋  Add Task",    e -> showAddTaskDialog()));
        nav.add(sideBtn("✎  Edit Status",  e -> showEditStatusDialog()));
        nav.add(sideBtn("♥  Toggle Fav",   e -> showToggleFavDialog()));
        nav.add(sideBtn("✕  Remove Task",  e -> showRemoveDialog()));
        nav.add(Box.createVerticalStrut(16));
        nav.add(sideSeparator());
        nav.add(Box.createVerticalStrut(16));
        nav.add(sideBtn("⬆  Save to File", e -> saveInBackground()));
        nav.add(sideBtn("⬇  Load from File", e -> loadFromFile()));

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
        footer.setBackground(BG_PANEL);
        countLabel = new JLabel("0 tasks");
        countLabel.setFont(FONT_BADGE);
        countLabel.setForeground(TEXT_MUTED);
        footer.add(countLabel);

        side.add(logo, BorderLayout.NORTH);
        side.add(nav,  BorderLayout.CENTER);
        side.add(footer, BorderLayout.SOUTH);
        return side;
    }

    private JButton sideBtn(String text, ActionListener al) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setFont(FONT_BODY);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(BG_PANEL);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 18, 0, 18));
        btn.addActionListener(al);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(BG_HOVER);
                btn.setForeground(ACCENT);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(BG_PANEL);
                btn.setForeground(TEXT_PRIMARY);
            }
        });
        return btn;
    }

    private JSeparator sideSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(50, 50, 70));
        sep.setBackground(BG_PANEL);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ── Main area (header + table) ────────────────────────────────────────────
    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(BG_DARK);
        main.add(buildHeader(), BorderLayout.NORTH);
        main.add(buildTablePanel(), BorderLayout.CENTER);
        return main;
    }

    private JPanel buildHeader() {
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(BG_DARK);
        hdr.setBorder(new EmptyBorder(24, 28, 16, 28));

        JLabel title = new JLabel("Your Tasks");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);

        JLabel sub = new JLabel("Manage and track your work");
        sub.setFont(FONT_BODY);
        sub.setForeground(TEXT_MUTED);

        JPanel left = new JPanel();
        left.setBackground(BG_DARK);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(sub);

        hdr.add(left, BorderLayout.WEST);
        return hdr;
    }

    private JScrollPane buildTablePanel() {
        String[] cols = {"  ♥", "Title", "Type", "Priority", "Status", "Scheduled", "Extra"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        taskTable = new JTable(tableModel);
        taskTable.setBackground(BG_CARD);
        taskTable.setForeground(TEXT_PRIMARY);
        taskTable.setFont(FONT_BODY);
        taskTable.setRowHeight(40);
        taskTable.setShowGrid(false);
        taskTable.setIntercellSpacing(new Dimension(0, 0));
        taskTable.setSelectionBackground(ACCENT_SOFT);
        taskTable.setSelectionForeground(Color.WHITE);
        taskTable.setFillsViewportHeight(true);

        // Header style
        JTableHeader header = taskTable.getTableHeader();
        header.setBackground(BG_PANEL);
        header.setForeground(TEXT_MUTED);
        header.setFont(FONT_BADGE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(50,50,70)));
        header.setReorderingAllowed(false);

        // Column widths
        taskTable.getColumnModel().getColumn(0).setMaxWidth(40);
        taskTable.getColumnModel().getColumn(0).setMinWidth(40);
        taskTable.getColumnModel().getColumn(2).setMaxWidth(90);
        taskTable.getColumnModel().getColumn(3).setMaxWidth(80);
        taskTable.getColumnModel().getColumn(4).setMaxWidth(100);
        taskTable.getColumnModel().getColumn(5).setMaxWidth(130);

        // Custom cell renderer
        TaskCellRenderer renderer = new TaskCellRenderer();
        for (int i = 0; i < cols.length; i++) taskTable.getColumnModel().getColumn(i).setCellRenderer(renderer);

        // Double-click → detail
        taskTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showTaskDetail();
            }
        });

        JScrollPane scroll = new JScrollPane(taskTable);
        scroll.setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    // ── Cell Renderer ─────────────────────────────────────────────────────────
    private class TaskCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                                                       boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            setBackground(sel ? ACCENT_SOFT : (row % 2 == 0 ? BG_CARD : BG_DARK));
            setForeground(TEXT_PRIMARY);
            setFont(FONT_BODY);
            setBorder(new EmptyBorder(0, 10, 0, 10));

            String txt = val == null ? "" : val.toString();

            if (col == 0) {  // fav
                setText(txt.equals("true") ? "♥" : "");
                setForeground(YELLOW);
                setHorizontalAlignment(CENTER);
                setFont(new Font("Segoe UI", Font.PLAIN, 16));
            } else if (col == 2) {  // type badge
                setHorizontalAlignment(CENTER);
                if (txt.equals("URGENT"))    { setForeground(RED);    }
                else if (txt.equals("RECURRING")) { setForeground(ORANGE); }
                else                          { setForeground(TEXT_MUTED); }
            } else if (col == 3) {  // priority
                setHorizontalAlignment(CENTER);
                if (txt.equals("HIGH"))   setForeground(RED);
                else if (txt.equals("MEDIUM")) setForeground(ORANGE);
                else setForeground(GREEN);
            } else if (col == 4) {  // status
                setHorizontalAlignment(CENTER);
                if (txt.equals("COMPLETED"))  setForeground(GREEN);
                else if (txt.equals("IN_PROGRESS")) setForeground(ORANGE);
                else setForeground(TEXT_MUTED);
            } else {
                setHorizontalAlignment(LEFT);
            }
            return this;
        }
    }

    // ── Table refresh ─────────────────────────────────────────────────────────
    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Task> tasks = manager.getAllTasks();
        for (Task t : tasks) {
            String type  = (t instanceof UrgentTask) ? "URGENT"
                    : (t instanceof RecurringTask) ? "RECURRING" : "TASK";
            String extra = (t instanceof UrgentTask ut)
                    ? "⏰ " + ut.getDeadline().format(DT_FMT)
                    : (t instanceof RecurringTask rt)
                      ? "↻ " + rt.getFrequency()
                      : "—";
            tableModel.addRow(new Object[]{
                    t.isFavorites(),
                    t.getTitle(),
                    type,
                    t.getPriority().name(),
                    t.getTaskStatus().name(),
                    t.getScheduledDateTime().format(DT_FMT),
                    extra
            });
        }
        countLabel.setText(tasks.size() + (tasks.size() == 1 ? " task" : " tasks"));
        countLabel.setForeground(tasks.isEmpty() ? TEXT_MUTED : ACCENT);
    }

    // ── Dialogs ───────────────────────────────────────────────────────────────

    /** Styled dialog with dark background */
    private int styledDialog(JPanel panel, String title) {
        panel.setBackground(BG_PANEL);
        return JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    }

    private JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setBackground(BG_CARD);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70,70,100), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_MUTED);
        l.setFont(FONT_BADGE);
        return l;
    }

    private <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setBackground(BG_CARD);
        c.setForeground(TEXT_PRIMARY);
        c.setFont(FONT_BODY);
        return c;
    }

    // ADD TASK
    private void showAddTaskDialog() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_PANEL);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField titleF   = styledField(20);
        JTextField descF    = styledField(20);
        JTextField dateF    = styledField(20);
        dateF.setText("dd/MM/yyyy HH:mm");
        dateF.setForeground(TEXT_MUTED);
        dateF.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (dateF.getText().equals("dd/MM/yyyy HH:mm")) {
                    dateF.setText(""); dateF.setForeground(TEXT_PRIMARY); }
            }
        });

        String[] types = {"TASK", "URGENT", "RECURRING"};
        JComboBox<String> typeC = styledCombo(types);
        JComboBox<Task.Priority> priC = styledCombo(Task.Priority.values());
        JComboBox<Task.TaskStatus> statC = styledCombo(Task.TaskStatus.values());

        JTextField extraF = styledField(20);
        extraF.setEnabled(false);
        JLabel extraLbl = styledLabel("Extra info:");

        typeC.addActionListener(e -> {
            String sel = (String) typeC.getSelectedItem();
            boolean active = !sel.equals("TASK");
            extraF.setEnabled(active);
            extraLbl.setText("URGENT".equals(sel) ? "Deadline (dd/MM/yyyy HH:mm):" : "Frequency:");
        });

        int r = 0;
        gc.gridx=0; gc.gridy=r; p.add(styledLabel("Title:"), gc);
        gc.gridx=1; p.add(titleF, gc); r++;
        gc.gridx=0; gc.gridy=r; p.add(styledLabel("Description:"), gc);
        gc.gridx=1; p.add(descF, gc); r++;
        gc.gridx=0; gc.gridy=r; p.add(styledLabel("Scheduled (dd/MM/yyyy HH:mm):"), gc);
        gc.gridx=1; p.add(dateF, gc); r++;
        gc.gridx=0; gc.gridy=r; p.add(styledLabel("Type:"), gc);
        gc.gridx=1; p.add(typeC, gc); r++;
        gc.gridx=0; gc.gridy=r; p.add(styledLabel("Priority:"), gc);
        gc.gridx=1; p.add(priC, gc); r++;
        gc.gridx=0; gc.gridy=r; p.add(styledLabel("Status:"), gc);
        gc.gridx=1; p.add(statC, gc); r++;
        gc.gridx=0; gc.gridy=r; p.add(extraLbl, gc);
        gc.gridx=1; p.add(extraF, gc);

        if (styledDialog(p, "Add New Task") != JOptionPane.OK_OPTION) return;

        String title = titleF.getText().trim();
        if (title.isEmpty()) { error("Title cannot be empty."); return; }

        LocalDateTime dt;
        try { dt = LocalDateTime.parse(dateF.getText().trim(), DT_FMT); }
        catch (DateTimeParseException ex) { error("Invalid date format. Use dd/MM/yyyy HH:mm"); return; }

        Task.Priority pri   = (Task.Priority)   priC.getSelectedItem();
        Task.TaskStatus stat= (Task.TaskStatus) statC.getSelectedItem();
        String selectedType = (String) typeC.getSelectedItem();

        try {
            Task task = switch (selectedType) {
                case "URGENT" -> {
                    LocalDateTime deadline;
                    try { deadline = LocalDateTime.parse(extraF.getText().trim(), DT_FMT); }
                    catch (DateTimeParseException ex) { error("Invalid deadline format."); yield null; }
                    yield new UrgentTask(title, descF.getText().trim(), dt, pri, stat, false, deadline);
                }
                case "RECURRING" -> {
                    if (extraF.getText().trim().isEmpty()) { error("Frequency cannot be empty."); yield null; }
                    yield new RecurringTask(title, descF.getText().trim(), dt, pri, stat, false, extraF.getText().trim());
                }
                default -> new Task(title, descF.getText().trim(), dt, pri, stat, false);
            };
            if (task != null) {
                manager.addTask(task);
                refreshTable();
                success("Task \"" + title + "\" added!");
            }
        } catch (DuplicateTaskException ex) {
            error("Duplicate task: " + ex.getMessage());
        }
    }

    // EDIT STATUS
    private void showEditStatusDialog() {
        String title = pickTitle("Edit Task Status");
        if (title == null) return;

        JComboBox<Task.TaskStatus> combo = styledCombo(Task.TaskStatus.values());
        JPanel p = panel2("New status:", combo);

        if (styledDialog(p, "Update Status — " + title) != JOptionPane.OK_OPTION) return;
        try {
            manager.updateTaskStatus(title, (Task.TaskStatus) combo.getSelectedItem());
            refreshTable();
            success("Status updated!");
        } catch (TaskNotFoundException ex) { error(ex.getMessage()); }
    }

    // TOGGLE FAVORITE
    private void showToggleFavDialog() {
        String title = pickTitle("Toggle Favourite");
        if (title == null) return;
        try {
            manager.toggleFavorite(title);
            refreshTable();
            boolean fav = manager.findTaskByTitle(title).isFavorites();
            success(fav ? "♥ Added to favourites!" : "Removed from favourites.");
        } catch (TaskNotFoundException ex) { error(ex.getMessage()); }
    }

    // REMOVE
    private void showRemoveDialog() {
        String title = pickTitle("Remove Task");
        if (title == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                styledMsg("Remove \"" + title + "\"?"),
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            manager.removeTaskByTitle(title);
            refreshTable();
            success("Task removed.");
        } catch (TaskNotFoundException ex) { error(ex.getMessage()); }
    }

    // TASK DETAIL on double-click
    private void showTaskDetail() {
        int row = taskTable.getSelectedRow();
        if (row < 0) return;
        String title = (String) tableModel.getValueAt(row, 1);
        Task t;
        try { t = manager.findTaskByTitle(title); }
        catch (TaskNotFoundException ex) { return; }

        JPanel p = new JPanel();
        p.setBackground(BG_PANEL);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(12, 16, 12, 16));

        p.add(detailRow("Title",       t.getTitle()));
        p.add(detailRow("Description", t.getDescription() == null ? "—" : t.getDescription()));
        p.add(detailRow("Scheduled",   t.getScheduledDateTime().format(DT_FMT)));
        p.add(detailRow("Priority",    t.getPriority().name()));
        p.add(detailRow("Status",      t.getTaskStatus().name()));
        p.add(detailRow("Favourite",   t.isFavorites() ? "♥ Yes" : "No"));
        if (t instanceof UrgentTask ut)
            p.add(detailRow("Deadline", ut.getDeadline().format(DT_FMT)));
        if (t instanceof RecurringTask rt)
            p.add(detailRow("Frequency", rt.getFrequency()));

        JOptionPane.showMessageDialog(this, p, "Task Detail — " + title,
                JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel detailRow(String key, String val) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setBackground(BG_PANEL);
        row.setBorder(new EmptyBorder(4, 0, 4, 0));
        JLabel k = new JLabel(key);
        k.setFont(FONT_BADGE);
        k.setForeground(ACCENT);
        k.setPreferredSize(new Dimension(100, 0));
        JLabel v = new JLabel(val);
        v.setFont(FONT_BODY);
        v.setForeground(TEXT_PRIMARY);
        row.add(k, BorderLayout.WEST);
        row.add(v, BorderLayout.CENTER);
        return row;
    }

    // ── File ops ──────────────────────────────────────────────────────────────
    private void saveInBackground() {
        FileSaveThread fst = new FileSaveThread(fileManager, (ArrayList<Task>) manager.getAllTasks());
        Thread t = new Thread(fst);
        t.setDaemon(true);
        t.start();
        success("Saving in background…");
    }

    private void loadFromFile() {
        ArrayList<Task> loaded = fileManager.loadFromFile();
        if (loaded.isEmpty()) { error("No tasks found in file."); return; }
        // ask before overwriting
        int confirm = JOptionPane.showConfirmDialog(this,
                styledMsg("Load " + loaded.size() + " tasks? Current list will be replaced."),
                "Load from File", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        // re-build manager
        for (Task t : new ArrayList<>(manager.getAllTasks()))
            manager.removeTaskByTitle(t.getTitle());
        for (Task t : loaded) {
            try { manager.addTask(t); } catch (DuplicateTaskException ignored) {}
        }
        refreshTable();
        success("Loaded " + loaded.size() + " tasks from file.");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String pickTitle(String dialogTitle) {
        List<Task> tasks = manager.getAllTasks();
        if (tasks.isEmpty()) { error("No tasks in the list."); return null; }
        String[] titles = tasks.stream().map(Task::getTitle).toArray(String[]::new);
        JComboBox<String> combo = styledCombo(titles);
        JPanel p = panel2("Select task:", combo);
        int res = styledDialog(p, dialogTitle);
        return res == JOptionPane.OK_OPTION ? (String) combo.getSelectedItem() : null;
    }

    private JPanel panel2(String label, JComponent comp) {
        JPanel p = new JPanel(new GridLayout(2, 1, 6, 6));
        p.setBackground(BG_PANEL);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(styledLabel(label));
        p.add(comp);
        return p;
    }

    private JLabel styledMsg(String msg) {
        JLabel l = new JLabel("<html>" + msg + "</html>");
        l.setForeground(TEXT_PRIMARY);
        l.setFont(FONT_BODY);
        return l;
    }

    private void success(String msg) {
        JOptionPane.showMessageDialog(this, styledMsg(msg), "✓ Done",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, styledMsg(msg), "⚠ Error",
                JOptionPane.ERROR_MESSAGE);
    }
}