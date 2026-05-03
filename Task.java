package model;

import java.time.LocalDate;

// Unit II - Subclass (inherits TaskItem)
public class Task extends TaskItem {
    private String subject;
    private LocalDate dueDate;
    private String priority;

    // Unit I - Constructor
    public Task(int id, String title, String subject, LocalDate dueDate, String priority) {
        super(id, title);   // calls parent constructor (Unit II)
        this.subject = subject;
        this.dueDate = dueDate;
        this.priority = priority;
    }

    // Unit II - Method Overriding
    @Override
    public String getType() { return "TASK"; }

    // Unit II - Method Overloading (same name, different parameters)
    public void display() {
        System.out.println(toString());
    }

    public void display(String prefix) {
        System.out.println(prefix + toString());
    }

    // Getters
    public String getSubject()    { return subject; }
    public LocalDate getDueDate() { return dueDate; }
    public String getPriority()   { return priority; }
    public void setPriority(String p) { this.priority = p; }

    // Unit II - Overriding getSummary from TaskItem
    @Override
    public String getSummary() {
        return subject + " - " + title;
    }

    // Unit I - toString
    @Override
    public String toString() {
        return String.format("[%d] %s | %s | Due: %s | Priority: %s | %s",
                id, title, subject, dueDate, priority,
                completed ? "DONE" : "PENDING");
    }
}