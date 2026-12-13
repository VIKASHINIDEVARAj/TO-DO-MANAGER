import exceptions.InvalidTaskInputException;
import exceptions.TaskNotFoundException;
import managers.TaskManager;
import models.Priority;
import models.Status;
import models.Task;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final TaskManager taskManager = new TaskManager();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1 -> handleAddTask();
                    case 2 -> handleViewAllTasks();
                    case 3 -> handleViewTaskById();
                    case 4 -> handleMarkCompleted();
                    case 5 -> handleUpdateTask();
                    case 6 -> handleDeleteTask();
                    case 7 -> handleFilterByStatus();
                    case 8 -> handleFilterByPriority();
                    case 0 -> {
                        running = false;
                        System.out.println("Exiting Task Manager. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please choose between 0 and 8.");
                }
            } catch (TaskNotFoundException | InvalidTaskInputException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("       PERSONAL TASK MANAGER (MySQL)      ");
        System.out.println("==========================================");
        System.out.println("1. Add New Task");
        System.out.println("2. View All Tasks");
        System.out.println("3. View Task by ID");
        System.out.println("4. Mark Task as Completed");
        System.out.println("5. Update Task Details");
        System.out.println("6. Delete Task");
        System.out.println("7. Filter Tasks by Status");
        System.out.println("8. Filter Tasks by Priority");
        System.out.println("0. Exit");
        System.out.println("==========================================");
    }

    private static void handleAddTask() throws InvalidTaskInputException {
        System.out.print("Enter title: ");
        String title = scanner.nextLine();

        System.out.print("Enter description (optional): ");
        String description = scanner.nextLine();

        LocalDate dueDate = readDate("Enter due date (YYYY-MM-DD, or press Enter to skip): ", true);
        Priority priority = readPriority("Enter priority (HIGH / MEDIUM / LOW): ");

        taskManager.createTask(title, description, dueDate, priority);
        System.out.println("Task added successfully!");
    }

    private static void handleViewAllTasks() {
        List<Task> tasks = taskManager.getAllTasks();
        printTaskList("ALL TASKS", tasks);
    }

    private static void handleViewTaskById() throws TaskNotFoundException {
        int id = readInt("Enter Task ID: ");
        Task task = taskManager.getTaskById(id);
        System.out.println("\n" + task);
    }

    private static void handleMarkCompleted() throws TaskNotFoundException {
        int id = readInt("Enter Task ID to mark as COMPLETED: ");
        taskManager.markTaskCompleted(id);
        System.out.println("Task #" + id + " marked as COMPLETED!");
    }

    private static void handleUpdateTask() throws TaskNotFoundException, InvalidTaskInputException {
        int id = readInt("Enter Task ID to update: ");
        Task existing = taskManager.getTaskById(id);

        System.out.println("Current task: " + existing);
        System.out.println("(Press Enter on any field to keep its current value)");

        System.out.print("New title [" + existing.getTitle() + "]: ");
        String titleInput = scanner.nextLine().trim();
        String title = titleInput.isEmpty() ? existing.getTitle() : titleInput;

        System.out.print("New description [" + existing.getDescription() + "]: ");
        String descInput = scanner.nextLine().trim();
        String description = descInput.isEmpty() ? existing.getDescription() : descInput;

        String currentDue = existing.getDueDate() != null ? existing.getDueDate().toString() : "None";
        LocalDate dueDate = readDate("New due date (YYYY-MM-DD) [" + currentDue + "]: ", true);
        if (dueDate == null) {
            dueDate = existing.getDueDate();
        }

        System.out.print("New priority (HIGH/MEDIUM/LOW) [" + existing.getPriority() + "]: ");
        String prioInput = scanner.nextLine().trim();
        Priority priority = prioInput.isEmpty() ? existing.getPriority() : parsePriority(prioInput);

        System.out.print("New status (PENDING/COMPLETED/OVERDUE) [" + existing.getStatus() + "]: ");
        String statusInput = scanner.nextLine().trim();
        Status status = statusInput.isEmpty() ? existing.getStatus() : parseStatus(statusInput);

        taskManager.updateTask(id, title, description, dueDate, priority, status);
        System.out.println("Task #" + id + " updated successfully!");
    }

    private static void handleDeleteTask() throws TaskNotFoundException {
        int id = readInt("Enter Task ID to delete: ");
        taskManager.deleteTask(id);
        System.out.println("Task #" + id + " deleted successfully!");
    }

    private static void handleFilterByStatus() throws InvalidTaskInputException {
        System.out.print("Enter status (PENDING / COMPLETED / OVERDUE): ");
        Status status = parseStatus(scanner.nextLine().trim());
        List<Task> tasks = taskManager.getTasksByStatus(status);
        printTaskList("TASKS WITH STATUS: " + status, tasks);
    }

    private static void handleFilterByPriority() throws InvalidTaskInputException {
        Priority priority = readPriority("Enter priority (HIGH / MEDIUM / LOW): ");
        List<Task> tasks = taskManager.getTasksByPriority(priority);
        printTaskList("TASKS WITH PRIORITY: " + priority, tasks);
    }

    private static void printTaskList(String heading, List<Task> tasks) {
        System.out.println("\n--- " + heading + " (" + tasks.size() + ") ---");
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        for (Task task : tasks) {
            System.out.println(task);
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter digits only.");
            }
        }
    }

    private static LocalDate readDate(String prompt, boolean allowEmpty) throws InvalidTaskInputException {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty() && allowEmpty) {
            return null;
        }
        try {
            return LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            throw new InvalidTaskInputException("Invalid date format. Use YYYY-MM-DD (e.g., 2026-12-20).");
        }
    }

    private static Priority readPriority(String prompt) throws InvalidTaskInputException {
        System.out.print(prompt);
        return parsePriority(scanner.nextLine().trim());
    }

    private static Priority parsePriority(String input) throws InvalidTaskInputException {
        try {
            return Priority.valueOf(input.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidTaskInputException("Invalid priority. Allowed values: HIGH, MEDIUM, LOW.");
        }
    }

    private static Status parseStatus(String input) throws InvalidTaskInputException {
        try {
            return Status.valueOf(input.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidTaskInputException("Invalid status. Allowed values: PENDING, COMPLETED, OVERDUE.");
        }
    }
}