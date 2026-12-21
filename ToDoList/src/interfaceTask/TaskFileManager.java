package interfaceTask;

import tasks.*;
import java.util.ArrayList;

public interface TaskFileManager {

    void saveToFile(ArrayList<Task> dataToSave);

    ArrayList<Task> loadFromFile();
}
