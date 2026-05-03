package service;

import model.Task;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskService {
    // Like Python: self.tasks = []
    private List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    // Add a task
    public Task addTask(String title, String subject, LocalDate dueDate, String priority) {
        Task task = new Task(nextId++, title, subject, dueDate, priority);
        tasks.add(task);
        System.out.println("Task added: " + task.getTitle());
        return task;
    }

    // Get all tasks — like Python: return self.tasks
    public List<Task> getAllTasks() {
        return tasks;
    }

    // Get pending tasks only — uses Java streams (similar to Python list comprehension)
    // Python: [t for t in self.tasks if not t.completed]
    public List<Task> getPendingTasks() {
        return tasks.stream()
                .filter(t -> !t.isCompleted())
                .collect(Collectors.toList());
    }

    // Get tasks due today
    public List<Task> getTasksDueToday() {
        LocalDate today = LocalDate.now();
        return tasks.stream()
                .filter(t -> t.getDueDate().equals(today) && !t.isCompleted())
                .collect(Collectors.toList());
    }

    // Mark task as complete
    public boolean markComplete(int id) {
        for (Task task : tasks) {      // Python: for task in self.tasks:
            if (task.getId() == id) {
                task.setCompleted(true);
                System.out.println("Marked complete: " + task.getTitle());
                return true;
            }
        }
        System.out.println("Task not found: " + id);
        return false;
    }

    // Delete a task
    public boolean deleteTask(int id) {
        return tasks.removeIf(t -> t.getId() == id);
    }

    // Get tasks by subject
    public List<Task> getTasksBySubject(String subject) {
        return tasks.stream()
                .filter(t -> t.getSubject().equalsIgnoreCase(subject))
                .collect(Collectors.toList());
    }

    // Set pre-loaded tasks (used by file storage)
    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        this.nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
    }
}