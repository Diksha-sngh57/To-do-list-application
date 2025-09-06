import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ToDoListApp extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private List<Task> tasks = new ArrayList<>();
    private static final String FILE_NAME = "tasks.dat";

    public ToDoListApp() {
        setTitle("To-Do List Application");
        loadTasks();

        // Table model with columns
        model = new DefaultTableModel(new Object[]{"Description", "Category", "Due Date", "Completed"}, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Populate table with existing tasks
        for (Task task : tasks) {
            model.addRow(new Object[]{
                task.getDescription(),
                task.getCategory(),
                task.getDueDate() != null ? task.getDueDate().toString() : "",
                task.isCompleted()
            });
        }

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Task");
        addButton.addActionListener(e -> addTask());

        JButton removeButton = new JButton("Remove Task");
        removeButton.addActionListener(e -> removeTask());

        JButton markButton = new JButton("Mark as Complete");
        markButton.addActionListener(e -> markComplete());

        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(markButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Handle window closing for saving tasks
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveTasks();
                System.exit(0);
            }
        });

        // Set window size to half the screen and center it
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width / 2, screenSize.height / 2);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addTask() {
        JTextField descField = new JTextField(20);
        JTextField catField = new JTextField(20);
        JTextField dueField = new JTextField(20);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Category:"));
        panel.add(catField);
        panel.add(new JLabel("Due Date (YYYY-MM-DD):"));
        panel.add(dueField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Task", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String description = descField.getText().trim();
            String category = catField.getText().trim();
            String dueText = dueField.getText().trim();
            LocalDate dueDate = null;

            if (description.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Description cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!dueText.isEmpty()) {
                try {
                    dueDate = LocalDate.parse(dueText);
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid due date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            Task newTask = new Task(description, category, dueDate, false);
            tasks.add(newTask);
            model.addRow(new Object[]{
                newTask.getDescription(),
                newTask.getCategory(),
                newTask.getDueDate() != null ? newTask.getDueDate().toString() : "",
                newTask.isCompleted()
            });
        }
    }

    private void removeTask() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            tasks.remove(selectedRow);
            model.removeRow(selectedRow);
        } else {
            JOptionPane.showMessageDialog(this, "Select a task to remove.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markComplete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            Task task = tasks.get(selectedRow);
            task.setCompleted(!task.isCompleted());
            model.setValueAt(task.isCompleted(), selectedRow, 3);
        } else {
            JOptionPane.showMessageDialog(this, "Select a task to mark.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTasks() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            tasks = (List<Task>) ois.readObject();
        } catch (FileNotFoundException e) {
            // File doesn't exist yet, start with empty list
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Error loading tasks: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveTasks() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(tasks);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving tasks: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ToDoListApp::new);
    }

    static class Task implements Serializable {
        private static final long serialVersionUID = 1L;

        private String description;
        private String category;
        private LocalDate dueDate;
        private boolean completed;

        public Task(String description, String category, LocalDate dueDate, boolean completed) {
            this.description = description;
            this.category = category;
            this.dueDate = dueDate;
            this.completed = completed;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        public boolean isCompleted() {
            return completed;
        }

        public void setCompleted(boolean completed) {
            this.completed = completed;
        }
    }
}