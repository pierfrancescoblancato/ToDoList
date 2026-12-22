import tasks.*;
import interfaceTask.*;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class TaskManagementFile implements TaskFileManager {

    private static final String FILENAME = "07_ToDoList/src/data/task";

    public void saveToFile(ArrayList<Task> dataToSave) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILENAME, false))) {
            System.out.println("Saving " + dataToSave.size() + " tasks...");
            for (Task t : dataToSave) {
                writer.write(t.toString());
                writer.newLine();
            }
            System.out.println("-> Saved successfully!");
        } catch (IOException e) {
            System.out.println("Error while saving: " + e.getMessage());
        }
    }

    public ArrayList<Task> loadFromFile() {
        ArrayList<Task> tasks = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILENAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(";");
                Task task = switch (p[0]) {
                    case "URGENT"    -> new UrgentTask(p[1], p[2],LocalDateTime.parse(p[3]),
                            Task.Priority.valueOf(p[4]), Task.TaskStatus.valueOf(p[5]),
                            Boolean.parseBoolean(p[6]), LocalDateTime.parse(p[7]));

                    case "RECURRING" -> new RecurringTask(p[1], p[2], LocalDateTime.parse(p[3]),
                            Task.Priority.valueOf(p[4]), Task.TaskStatus.valueOf(p[5]),
                            Boolean.parseBoolean(p[6]), p[7]);

                    default          -> new Task(p[1], p[2], LocalDateTime.parse(p[3]),
                            Task.Priority.valueOf(p[4]), Task.TaskStatus.valueOf(p[5]),
                            Boolean.parseBoolean(p[6]));
                };
                tasks.add(task);
            }
            System.out.println("-> Loaded " + tasks.size() + " tasks successfully!");
        } catch (IOException e) {
            System.out.println("Error while loading: " + e.getMessage());
        }
        return tasks;
    }
}