import java.time.LocalDateTime;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class ReminderService {

    public static void startReminder(List<Task> tasks, Runnable refreshUI) {

        Timer timer = new Timer(true);

        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {

                for (Task task : tasks) {

                    if (task.getStatus() != Status.DONE &&
                            task.getDueDate().isBefore(LocalDateTime.now())) {

                        task.setStatus(Status.OVERDUE);
                    }
                }

                refreshUI.run(); // update GUI
            }
        }, 0, 60000); // every minute
    }
}