package model;

import interfaces.Displayable;

// Unit II - Superclass (parent class for Task)
public abstract class TaskItem implements Displayable {
    protected int id;
    protected String title;
    protected boolean completed;

    // Unit I - Constructor
    public TaskItem(int id, String title) {
        this.id = id;
        this.title = title;
        this.completed = false;
    }

    // Unit II - Abstract method (child must override)
    public abstract String getType();

    // Unit I - Getters
    public int getId()           { return id; }
    public String getTitle()     { return title; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean c) { this.completed = c; }

    // Unit II - Method overriding (child classes will override this)
    @Override
    public String getSummary() {
        return "[" + id + "] " + title + " (" + (completed ? "DONE" : "PENDING") + ")";
    }
}