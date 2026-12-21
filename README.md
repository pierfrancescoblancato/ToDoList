# To-Do List Manager (Java)

🇬🇧 [English](#-english) · 🇮🇹 [Italiano](#-italiano)

---

## 🇬🇧 English

### Description
A Java task manager with a dark-themed Swing GUI (TaskFlow). It supports three kinds of tasks (normal, urgent with a deadline, recurring with a frequency), and lets you add, remove, favorite and change the status of tasks. Tasks can be saved to and loaded from a text file, with saving done on a background thread. It uses custom exceptions, interfaces and inheritance.

### Features
- Add tasks of three types: **TASK**, **URGENT** (with deadline) and **RECURRING** (with frequency)
- Each task has a title, description, scheduled date and time, priority (`LOW`, `MEDIUM`, `HIGH`) and status (`PENDING`, `IN_PROGRESS`, `COMPLETED`)
- Update the status of a task
- Mark or unmark a task as favorite
- Remove a task (with confirmation)
- Table view with colored priority and status, and a detail window on double-click
- Task counter in the sidebar
- Duplicate detection when adding a task
- Save to file in the background (separate thread) and load from file

### Tech stack
Java 21 (the code uses pattern matching for `instanceof` and `switch` expressions) · Swing · `java.time` · IntelliJ IDEA project

### Project structure
```
07_ToDoList/
└── src/
    ├── Main.java                  # Starts the GUI and runs console tests
    ├── MainGUI.java               # Swing interface
    ├── ToDoList.java              # In-memory task manager
    ├── TaskManagementFile.java    # Save/load to text file
    ├── FileSaveThread.java        # Runnable for background saving
    ├── tasks/
    │   ├── Task.java              # Base class, enums Priority and TaskStatus
    │   ├── UrgentTask.java        # Adds a deadline
    │   └── RecurringTask.java     # Adds a frequency
    ├── interfaceTask/
    │   ├── ToDoListManager.java   # Interface for list operations
    │   └── TaskFileManager.java   # Interface for file operations
    ├── exceptionsCustoms/
    │   ├── DuplicateTaskException.java
    │   ├── TaskNotFoundException.java
    │   └── InvalidTaskException.java
    └── data/
        └── task                   # Saved tasks (text file)
```

### Concepts used
- **Inheritance and polymorphism**: `UrgentTask` and `RecurringTask` extend `Task`
- **Interfaces**: `ToDoListManager` and `TaskFileManager` separate the contract from the implementation
- **Custom unchecked exceptions** for duplicates, missing tasks and invalid titles
- **Multithreading**: `FileSaveThread` saves in the background
- **File I/O** with `BufferedReader` and `BufferedWriter`

### Build and run
Requires JDK 21 or newer. Clone into a folder named `07_ToDoList` (`git clone https://github.com/pierfrancescoblancato/ToDoList.git 07_ToDoList`), then from its `src` folder:
```bash
javac -d out $(find . -name "*.java")
java -cp out Main
```
Or open the project in IntelliJ IDEA and run `Main`.

The file path is relative to the project's parent folder (`07_ToDoList/src/data/task`), so run the program from the folder that contains `07_ToDoList`, or change `FILENAME` in `TaskManagementFile.java`. The `data` folder must exist.

### File format
One task per line, fields separated by `;`:
```
TASK;title;description;scheduledDateTime;priority;status;favorite
URGENT;...;favorite;deadline
RECURRING;...;favorite;frequency
```
Titles and descriptions must not contain `;`.

### Known issues
- **Duplicate detection does not work:** `Task.equals()` compares `scheduledDateTime` with `==`, which compares object references, not values. Use `Objects.equals(...)`. The same problem is in `UrgentTask` (`deadline`) and `RecurringTask` (`frequency`, a `String`).
- **Saving appends to the file:** `FileWriter(FILENAME, true)` adds the whole list at the end each time, so the file fills up with duplicates (see the saved `task` file). Use `false` to overwrite.
- **Loading urgent tasks:** `TaskManagementFile` reads the deadline from `p[3]` (the scheduled date) instead of `p[7]`. Every loaded urgent task gets its scheduled date as its deadline.
- **Empty descriptions:** a `null` description is saved as the text `null`.
- **Main also opens the GUI:** `Main` starts the GUI and then runs console tests on a separate `ToDoList`, so the two do not share data. The tasks loaded from file in `Main` are not used.
- **Task counter:** `Task.taskCount` only increases and does not go down when tasks are removed.

### License
Educational project. Free to use and modify.

---

## 🇮🇹 Italiano

### Descrizione
Un gestore di attività in Java con interfaccia grafica Swing a tema scuro (TaskFlow). Supporta tre tipi di attività (normale, urgente con scadenza, ricorrente con frequenza) e permette di aggiungere, rimuovere, segnare come preferite e cambiare lo stato delle attività. Le attività si salvano e si caricano da un file di testo, con il salvataggio eseguito in un thread in background. Usa eccezioni personalizzate, interfacce ed ereditarietà.

### Funzionalità
- Aggiunta di attività di tre tipi: **TASK**, **URGENT** (con scadenza) e **RECURRING** (con frequenza)
- Ogni attività ha titolo, descrizione, data e ora pianificate, priorità (`LOW`, `MEDIUM`, `HIGH`) e stato (`PENDING`, `IN_PROGRESS`, `COMPLETED`)
- Modifica dello stato di un'attività
- Aggiunta o rimozione dai preferiti
- Rimozione di un'attività (con conferma)
- Tabella con priorità e stato colorati e finestra di dettaglio con doppio clic
- Contatore delle attività nella barra laterale
- Rilevamento dei duplicati all'aggiunta
- Salvataggio su file in background (thread separato) e caricamento da file

### Tecnologie
Java 21 (il codice usa il pattern matching di `instanceof` e le `switch` expression) · Swing · `java.time` · progetto IntelliJ IDEA

### Struttura del progetto
```
07_ToDoList/
└── src/
    ├── Main.java                  # Avvia la GUI ed esegue test da console
    ├── MainGUI.java               # Interfaccia Swing
    ├── ToDoList.java              # Gestore delle attività in memoria
    ├── TaskManagementFile.java    # Salvataggio e caricamento su file di testo
    ├── FileSaveThread.java        # Runnable per il salvataggio in background
    ├── tasks/
    │   ├── Task.java              # Classe base, enum Priority e TaskStatus
    │   ├── UrgentTask.java        # Aggiunge una scadenza
    │   └── RecurringTask.java     # Aggiunge una frequenza
    ├── interfaceTask/
    │   ├── ToDoListManager.java   # Interfaccia per le operazioni sulla lista
    │   └── TaskFileManager.java   # Interfaccia per le operazioni su file
    ├── exceptionsCustoms/
    │   ├── DuplicateTaskException.java
    │   ├── TaskNotFoundException.java
    │   └── InvalidTaskException.java
    └── data/
        └── task                   # Attività salvate (file di testo)
```

### Concetti utilizzati
- **Ereditarietà e polimorfismo**: `UrgentTask` e `RecurringTask` estendono `Task`
- **Interfacce**: `ToDoListManager` e `TaskFileManager` separano il contratto dall'implementazione
- **Eccezioni personalizzate** (unchecked) per duplicati, attività non trovate e titoli non validi
- **Multithreading**: `FileSaveThread` salva in background
- **I/O su file** con `BufferedReader` e `BufferedWriter`

### Compilazione ed esecuzione
Serve il JDK 21 o successivo. Clona in una cartella chiamata `07_ToDoList` (`git clone https://github.com/pierfrancescoblancato/ToDoList.git 07_ToDoList`), poi dalla sua cartella `src`:
```bash
javac -d out $(find . -name "*.java")
java -cp out Main
```
Oppure apri il progetto in IntelliJ IDEA ed esegui `Main`.

Il percorso del file è relativo alla cartella che contiene il progetto (`07_ToDoList/src/data/task`), quindi avvia il programma dalla cartella che contiene `07_ToDoList`, oppure modifica `FILENAME` in `TaskManagementFile.java`. La cartella `data` deve esistere.

### Formato del file
Una attività per riga, campi separati da `;`:
```
TASK;titolo;descrizione;dataOraPianificata;priorità;stato;preferita
URGENT;...;preferita;scadenza
RECURRING;...;preferita;frequenza
```
Titoli e descrizioni non devono contenere `;`.

### Problemi noti
- **Il rilevamento dei duplicati non funziona:** `Task.equals()` confronta `scheduledDateTime` con `==`, che confronta i riferimenti agli oggetti e non i valori. Usa `Objects.equals(...)`. Lo stesso problema c'è in `UrgentTask` (`deadline`) e `RecurringTask` (`frequency`, una `String`).
- **Il salvataggio aggiunge in coda:** `FileWriter(FILENAME, true)` accoda l'intera lista ogni volta, quindi il file si riempie di duplicati (si vede nel file `task` salvato). Con `false` il file viene sovrascritto.
- **Caricamento delle attività urgenti:** `TaskManagementFile` legge la scadenza da `p[3]` (la data pianificata) invece che da `p[7]`. Ogni attività urgente caricata riceve la data pianificata come scadenza.
- **Descrizioni vuote:** una descrizione `null` viene salvata come testo `null`.
- **`Main` apre anche la GUI:** `Main` avvia la GUI e poi esegue test da console su un'altra `ToDoList`, quindi i due non condividono i dati. Le attività caricate da file in `Main` non vengono usate.
- **Contatore delle attività:** `Task.taskCount` aumenta soltanto e non scende quando si rimuovono attività.

### Licenza
Progetto didattico. Libero uso e modifica.
