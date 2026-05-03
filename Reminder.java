package model;

import java.time.LocalDateTime;

// Unit II - Subclass of TaskItem
public class Reminder extends TaskItem {
    private int taskId;
    private String message;
    private LocalDateTime remindAt;
    private boolean triggered;

    public Reminder(int id, int taskId, String message, LocalDateTime remindAt) {
        super(id, message);   // Unit II - super constructor
        this.taskId = taskId;
        this.message = message;
        this.remindAt = remindAt;
        this.triggered = false;
    }

    @Override
    public String getType() { return "REMINDER"; }

    @Override
    public void display() {
        System.out.println(toString());
    }

    public int getTaskId()               { return taskId; }
    public String getMessage()           { return message; }
    public LocalDateTime getRemindAt()   { return remindAt; }
    public boolean isTriggered()         { return triggered; }
    public void setTriggered(boolean t)  { this.triggered = t; }

    @Override
    public String toString() {
        return String.format("[Reminder %d] Task#%d: %s at %s %s",
                id, taskId, message, remindAt,
                triggered ? "(sent)" : "(pending)");
    }
}