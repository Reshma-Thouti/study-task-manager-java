package threads;

import model.Reminder;
import service.ReminderService;
import java.util.List;

public class ReminderChecker extends Thread {
    private ReminderService reminderService;
    private boolean running = true;

    public ReminderChecker(ReminderService reminderService) {
        this.reminderService = reminderService;
        setDaemon(true);
        setName("ReminderCheckerThread");
    }

    @Override
    public void run() {
        System.out.println("Reminder checker thread started.");
        while (running) {
            try {
                synchronized (reminderService) {
                    List<Reminder> due = reminderService.checkDueReminders(); // ← now works correctly
                    if (!due.isEmpty()) {
                        System.out.println("\n*** BACKGROUND REMINDER ***");
                        due.forEach(r -> System.out.println("  >> " + r.getMessage()));
                    }
                }
                Thread.sleep(30000);
            } catch (InterruptedException e) {
                System.out.println("Reminder thread interrupted.");
                running = false;
            }
        }
    }

    public void stopChecker() {
        running = false;
        interrupt();
    }
}