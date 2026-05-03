package storage;

import model.Reminder;
import model.Task;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Unit III - File Streams + Exception Handling
public class FileStorage {
    private static final String TASKS_FILE     = "tasks.txt";
    private static final String REMINDERS_FILE = "reminders.txt";

    // Unit III - FileOutputStream / PrintWriter (Byte + Char stream)
    public void saveTasks(List<Task> tasks) {
        try (FileOutputStream fos = new FileOutputStream(TASKS_FILE);
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(fos))) {

            for (Task t : tasks) {
                writer.println(t.getId() + "," + t.getTitle() + "," +
                        t.getSubject() + "," + t.getDueDate() + "," +
                        t.getPriority() + "," + t.isCompleted());
            }
            System.out.println("Tasks saved successfully.");

        } catch (FileNotFoundException e) {
            // Unit III - Built-in exception handling
            System.out.println("File not found: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("IO Error while saving tasks: " + e.getMessage());
        }
    }

    // Unit III - FileInputStream / BufferedReader
    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        File file = new File(TASKS_FILE);

        if (!file.exists()) return tasks;

        try (FileInputStream fis = new FileInputStream(file);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    Task t = new Task(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            parts[2],
                            LocalDate.parse(parts[3]),
                            parts[4]
                    );
                    t.setCompleted(Boolean.parseBoolean(parts[5]));
                    tasks.add(t);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        } catch (Exception e) {
            // Unit III - Custom catch for parsing errors
            System.out.println("Data corrupted, skipping: " + e.getMessage());
        }
        return tasks;
    }

    public void saveReminders(List<Reminder> reminders) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(REMINDERS_FILE))) {
            for (Reminder r : reminders) {
                writer.println(r.getId() + "," + r.getTaskId() + "," +
                        r.getMessage() + "," + r.getRemindAt() + "," +
                        r.isTriggered());
            }
        } catch (IOException e) {
            System.out.println("Error saving reminders: " + e.getMessage());
        }
    }

    public List<Reminder> loadReminders() {
        List<Reminder> reminders = new ArrayList<>();
        File file = new File(REMINDERS_FILE);
        if (!file.exists()) return reminders;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    Reminder r = new Reminder(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            parts[2],
                            LocalDateTime.parse(parts[3])
                    );
                    r.setTriggered(Boolean.parseBoolean(parts[4]));
                    reminders.add(r);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading reminders: " + e.getMessage());
        }
        return reminders;
    }
}