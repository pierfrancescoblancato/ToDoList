// import customs package
import exceptionsCustoms.*;
import interfaceTask.ToDoListManager;
import tasks.*;

//libraries
import javax.swing.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {

        // initialize class todolist and filemanager
        ToDoListManager manager = new ToDoList();
        TaskManagementFile fileManager = new TaskManagementFile();

        SwingUtilities.invokeLater(MainGUI::new);

        System.out.println("\n[TEST] Loading tasks from file...");
        ArrayList<Task> loaded = fileManager.loadFromFile();

        //create object task
        Task t1 = new Task("Buy milk",
                "Get semi-skimmed milk",
                LocalDateTime.of(2026, 1, 13, 10, 30),
                Task.Priority.LOW,
                Task.TaskStatus.PENDING,
                false);

        Task t2 = new UrgentTask("Study Java",
                "Review inheritance and polymorphism",
                LocalDateTime.of(2026, 6, 13, 10, 30),
                Task.Priority.HIGH,
                Task.TaskStatus.IN_PROGRESS,
                false,
                LocalDateTime.of(2026, 6, 13, 10, 30));

        Task t3 = new RecurringTask("Go to the gym",
                "Legs and shoulders workout",
                LocalDateTime.of(2026, 6, 13, 10, 30),
                Task.Priority.MEDIUM,
                Task.TaskStatus.PENDING,
                false,
                "Every Monday and Thursday");

        //testing
        System.out.println("\n[TEST] Adding 3 tasks to the manager...");
        manager.addTask(t1);
        manager.addTask(t2);
        manager.addTask(t3);

        System.out.println("\n[TEST] entered task number: " + Task.getTaskCount());

        System.out.println("\n[TEST] Verifying duplicate blocking (should throw an error):");
        try {
            manager.addTask(t1);
        } catch (DuplicateTaskException e) {
            System.out.println("-> OK! The system blocked the duplicate saying: " + e.getMessage());
        }

        System.out.println("\n--- CURRENT TASK LIST ---");
        for (Task t : manager.getAllTasks()) {
            System.out.println(t);
        }

        System.out.println("\n[TEST] Toggling favorites on 'Study Java'...");
        manager.toggleFavorite("Study Java");
        System.out.println("-> Is 'Study Java' in favorites now? " + manager.findTaskByTitle("Study Java").isFavorites());

        System.out.println("\n[TEST] Changing status of 'Buy milk' to COMPLETED...");
        manager.updateTaskStatus("Buy milk", Task.TaskStatus.COMPLETED);
        System.out.println("-> New status: " + manager.findTaskByTitle("Buy milk").getTaskStatus());

        System.out.println("\n[TEST] Removing task 'Go to the gym'...");
        System.out.println("-> Deletion successful? " + manager.removeTaskByTitle("Go to the gym"));

        System.out.println("\n--- FINAL TASK LIST AFTER TESTS ---");
        for (Task t : manager.getAllTasks()) {
            System.out.println(t);
        }

            System.out.println("\n[TEST] Saving tasks in background...");
            FileSaveThread fst = new FileSaveThread(fileManager, (ArrayList<Task>) manager.getAllTasks());
            Thread saveThread = new Thread(fst);
            saveThread.start();

        }
}