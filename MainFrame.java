package gui;

import model.Task;
import service.TaskService;
import service.ReminderService;
import storage.FileStorage;
import threads.ReminderChecker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Unit V + VI - Swing GUI
public class MainFrame extends JFrame {

    private TaskService taskService         = new TaskService();
    private ReminderService reminderService = new ReminderService();
    private FileStorage storage             = new FileStorage();
    private ReminderChecker checker;

    // Swing components - Unit VI
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField titleField, subjectField, dueDateField;
    private JComboBox<String> priorityBox;    // Unit VI - Combo box
    private JTextArea reminderArea;
    private JTabbedPane tabbedPane;           // Unit VI - Tabbed pane

    public MainFrame() {
        // Unit V - JFrame setup
        super("Study Task & Reminder System");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Load saved data
        taskService.setTasks(storage.loadTasks());
        reminderService.setReminders(storage.loadReminders());

        // Unit IV - Start background reminder thread
        checker = new ReminderChecker(reminderService);
        checker.start();

        buildUI();
        refreshTable();
        setVisible(true);
    }

    private void buildUI() {
        // Unit VI - Tabbed Pane
        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Tasks",     buildTaskPanel());
        tabbedPane.addTab("Reminders", buildReminderPanel());

        add(tabbedPane, BorderLayout.CENTER);   // Unit V - BorderLayout

        // Bottom save button
        JButton saveBtn = new JButton("Save & Exit");
        saveBtn.addActionListener(e -> saveAndExit());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));  // Unit V - FlowLayout
        bottom.add(saveBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    // ── Task Panel ──────────────────────────────────────────
    private JPanel buildTaskPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Input form — Unit V - GridLayout
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Add New Task"));

        titleField   = new JTextField();
        subjectField = new JTextField();
        dueDateField = new JTextField(LocalDate.now().toString());

        // Unit VI - JComboBox
        priorityBox  = new JComboBox<>(new String[]{"HIGH", "MEDIUM", "LOW"});

        form.add(new JLabel("Title:"));      form.add(titleField);
        form.add(new JLabel("Subject:"));    form.add(subjectField);
        form.add(new JLabel("Due Date:"));   form.add(dueDateField);
        form.add(new JLabel("Priority:"));   form.add(priorityBox);

        JButton addBtn = new JButton("Add Task");
        addBtn.addActionListener(e -> addTask());
        form.add(new JLabel(""));
        form.add(addBtn);

        // Table — Unit VI
        String[] cols = {"ID", "Title", "Subject", "Due Date", "Priority", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        taskTable  = new JTable(tableModel);
        taskTable.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(taskTable);  // Unit VI - ScrollPane

        // Buttons row
        JPanel btnRow = new JPanel(new FlowLayout());
        JButton doneBtn   = new JButton("Mark Complete");
        JButton deleteBtn = new JButton("Delete Task");
        JButton todayBtn  = new JButton("Due Today");

        doneBtn.addActionListener(e   -> markComplete());
        deleteBtn.addActionListener(e -> deleteTask());
        todayBtn.addActionListener(e  -> showDueToday());

        btnRow.add(doneBtn);
        btnRow.add(deleteBtn);
        btnRow.add(todayBtn);

        panel.add(form,   BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    // ── Reminder Panel ───────────────────────────────────────
    private JPanel buildReminderPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Add Reminder"));

        JTextField taskIdField  = new JTextField();
        JTextField messageField = new JTextField();
        JTextField timeField    = new JTextField(
                LocalDateTime.now().toString().substring(0, 16));

        form.add(new JLabel("Task ID:"));      form.add(taskIdField);
        form.add(new JLabel("Message:"));      form.add(messageField);
        form.add(new JLabel("Remind At (YYYY-MM-DDTHH:MM):")); form.add(timeField);

        JButton addRem = new JButton("Set Reminder");
        addRem.addActionListener(e -> {
            try {
                int tid = Integer.parseInt(taskIdField.getText().trim());
                String msg = messageField.getText().trim();
                LocalDateTime at = LocalDateTime.parse(timeField.getText().trim());
                reminderService.addReminder(tid, msg, at);
                refreshReminders();
                JOptionPane.showMessageDialog(this, "Reminder set!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid input: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        form.add(new JLabel(""));
        form.add(addRem);

        // Unit VI - JTextArea + ScrollPane
        reminderArea = new JTextArea();
        reminderArea.setEditable(false);
        reminderArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(reminderArea);

        panel.add(form,   BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        refreshReminders();
        return panel;
    }

    // ── Actions ──────────────────────────────────────────────
    private void addTask() {
        try {
            String title    = titleField.getText().trim();
            String subject  = subjectField.getText().trim();
            LocalDate due   = LocalDate.parse(dueDateField.getText().trim());
            String priority = (String) priorityBox.getSelectedItem();

            if (title.isEmpty() || subject.isEmpty())
                throw new Exception("Title and Subject cannot be empty.");

            taskService.addTask(title, subject, due, priority);
            refreshTable();
            titleField.setText("");
            subjectField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(), "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markComplete() {
        int row = taskTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task first.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        taskService.markComplete(id);
        refreshTable();
    }

    private void deleteTask() {
        int row = taskTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a task first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        taskService.deleteTask(id);
        refreshTable();
    }

    private void showDueToday() {
        List<Task> today = taskService.getTasksDueToday();
        if (today.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tasks due today!");
        } else {
            StringBuilder sb = new StringBuilder("Tasks due today:\n\n");
            today.forEach(t -> sb.append(t).append("\n"));
            JOptionPane.showMessageDialog(this, sb.toString());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Task t : taskService.getAllTasks()) {
            tableModel.addRow(new Object[]{
                t.getId(), t.getTitle(), t.getSubject(),
                t.getDueDate(), t.getPriority(),
                t.isCompleted() ? "DONE" : "PENDING"
            });
        }
    }

    private void refreshReminders() {
        if (reminderArea == null) return;
        reminderArea.setText("");
        reminderService.getAllReminders()
                .forEach(r -> reminderArea.append(r + "\n"));
    }

    private void saveAndExit() {
        storage.saveTasks(taskService.getAllTasks());
        storage.saveReminders(reminderService.getAllReminders());
        checker.stopChecker();
        JOptionPane.showMessageDialog(this, "Data saved! Goodbye.");
        System.exit(0);
    }
}