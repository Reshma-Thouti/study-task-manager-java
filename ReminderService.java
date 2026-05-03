package service;

import model.Reminder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReminderService {
    private List<Reminder> reminders = new ArrayList<>();  // ← Reminder, not TaskItem
    private int nextId = 1;

    public Reminder addReminder(int taskId, String message, LocalDateTime remindAt) {
        Reminder r = new Reminder(nextId++, taskId, message, remindAt);  // ← Reminder object
        reminders.add(r);
        System.out.println("Reminder set for: " + remindAt);
        return r;
    }

    public List<Reminder> checkDueReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> due = reminders.stream()
                .filter(r -> !r.isTriggered() && r.getRemindAt().isBefore(now))
                .collect(Collectors.toList());
        due.forEach(r -> r.setTriggered(true));
        return due;
    }

    public List<Reminder> getAllReminders() {
        return reminders;
    }

    public boolean deleteReminder(int id) {
        return reminders.removeIf(r -> r.getId() == id);
    }

    public void setReminders(List<Reminder> reminders) {
        this.reminders = reminders;
        this.nextId = reminders.stream().mapToInt(Reminder::getId).max().orElse(0) + 1;
    }
}