import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Main extends JFrame {

    private ArrayList<Task> tasks = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;

    public Main() {

        setTitle("Todo List with Reminder");
        setSize(950, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- Table setup ---
        String[] columns = {"Title", "Description", "Due Date", "Priority", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);

        // Table striped rows and colored Priority & Status
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // striped rows
                if (isSelected) {
                    c.setBackground(new Color(255, 220, 150));
                    c.setForeground(Color.BLACK);
                } else if (row % 2 == 0) {
                    c.setBackground(new Color(245, 245, 245));
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }

                // Priority column coloring
                if (column == 3 && value != null) {
                    Priority p = (Priority) value;
                    switch (p) {
                        case HIGH -> c.setForeground(Color.RED);
                        case MEDIUM -> c.setForeground(new Color(255, 140, 0)); // dark orange
                        case LOW -> c.setForeground(new Color(0, 128, 0)); // green
                    }
                }

                // Status column coloring
                if (column == 4 && value != null) {
                    Status s = (Status) value;
                    switch (s) {
                        case PENDING -> c.setForeground(new Color(218, 165, 32)); // goldenrod
                        case IN_PROGRESS -> c.setForeground(new Color(30, 144, 255)); // dodger blue
                        case DONE -> c.setForeground(new Color(34, 139, 34)); // forest green
                    }
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // --- Buttons panel ---
        JPanel panel = new JPanel();
        panel.setBackground(new Color(220, 235, 255));

        JButton addBtn = createColoredButton("Add", new Color(60, 179, 113));
        JButton editBtn = createColoredButton("Edit", new Color(100, 149, 237));
        JButton deleteBtn = createColoredButton("Delete", new Color(220, 20, 60));
        JButton updateStatusBtn = createColoredButton("Update Status", new Color(255, 165, 0));

        panel.add(addBtn);
        panel.add(editBtn);
        panel.add(deleteBtn);
        panel.add(updateStatusBtn);

        add(panel, BorderLayout.SOUTH);

        // --- Button actions ---
        addBtn.addActionListener(e -> showTaskDialog(null));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                showTaskDialog(tasks.get(row));
            }
        });
        deleteBtn.addActionListener(e -> deleteTask());
        updateStatusBtn.addActionListener(e -> updateStatus());

        // Start reminders
        ReminderService.startReminder(tasks, this::refreshTable);

        setVisible(true);
    }

    // --- Create colored button with hover effect ---
    private JButton createColoredButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    // --- Show Add/Edit Dialog ---
    private void showTaskDialog(Task task) {
        JDialog dialog = new JDialog(this, task == null ? "Add Task" : "Edit Task", true);
        dialog.setSize(400, 350);
        dialog.setLayout(new GridLayout(6, 2, 5, 5));
        dialog.setLocationRelativeTo(this);

        JTextField title = new JTextField(task != null ? task.getTitle() : "");
        JTextField description = new JTextField(task != null ? task.getDescription() : "");

        SpinnerDateModel dateModel = task != null
                ? new SpinnerDateModel(java.util.Date.from(task.getDueDate().atZone(java.time.ZoneId.systemDefault()).toInstant()), null, null, java.util.Calendar.MINUTE)
                : new SpinnerDateModel();
        JSpinner dueDateSpinner = new JSpinner(dateModel);
        dueDateSpinner.setEditor(new JSpinner.DateEditor(dueDateSpinner, "yyyy-MM-dd HH:mm"));

        JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
        if (task != null) priorityBox.setSelectedItem(task.getPriority());

        JComboBox<Status> statusBox = new JComboBox<>(Status.values());
        if (task != null) statusBox.setSelectedItem(task.getStatus());

        dialog.add(new JLabel("Title:"));
        dialog.add(title);
        dialog.add(new JLabel("Description:"));
        dialog.add(description);
        dialog.add(new JLabel("Due Date:"));
        dialog.add(dueDateSpinner);
        dialog.add(new JLabel("Priority:"));
        dialog.add(priorityBox);
        dialog.add(new JLabel("Status:"));
        dialog.add(statusBox);

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            LocalDateTime date = LocalDateTime.ofInstant(
                    ((java.util.Date) dueDateSpinner.getValue()).toInstant(),
                    java.time.ZoneId.systemDefault()
            );

            if (task == null) {
                Task newTask = new Task(title.getText().trim(), description.getText().trim(), date,
                        (Priority) priorityBox.getSelectedItem(), (Status) statusBox.getSelectedItem());
                tasks.add(newTask);
            } else {
                task.setTitle(title.getText().trim());
                task.setDescription(description.getText().trim());
                task.setDueDate(date);
                task.setPriority((Priority) priorityBox.getSelectedItem());
                task.setStatus((Status) statusBox.getSelectedItem());
            }

            refreshTable();
            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(saveBtn);
        dialog.add(cancelBtn);

        dialog.setVisible(true);
    }

    // --- Delete Task ---
    private void deleteTask() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        tasks.remove(row);
        refreshTable();
    }

    // --- Update Status ---
    private void updateStatus() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        Status newStatus = (Status) JOptionPane.showInputDialog(
                this,
                "Select Status:",
                "Update Status",
                JOptionPane.PLAIN_MESSAGE,
                null,
                Status.values(),
                Status.PENDING
        );

        if (newStatus != null) {
            tasks.get(row).setStatus(newStatus);
            refreshTable();
        }
    }

    // --- Refresh Table ---
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Task t : tasks) {
            tableModel.addRow(new Object[]{
                    t.getTitle(),
                    t.getDescription(),
                    t.getDueDate().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    t.getPriority(),
                    t.getStatus()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}