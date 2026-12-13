//Console Menu (Main) ──► TaskManager (Validates input, handles workflows) ──► TaskDAO (Runs SQL)
package managers;

import data.TaskDAO;
import data.TaskDAOImpl;
import exceptions.InvalidTaskInputException;
import exceptions.TaskNotFoundException;
import models.Priority;
import models.Status;
import models.Task;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {

    private final TaskDAO taskDAO;

    public TaskManager() {
        this.taskDAO = new TaskDAOImpl();
    }

    public void createTask(String title, String description, LocalDate dueDate, Priority priority)
            throws InvalidTaskInputException {
        validateTaskInput(title, priority);

        String cleanTitle = title.trim();
        String cleanDesc = (description != null) ? description.trim() : "";

        Task newTask = new Task(cleanTitle, cleanDesc, dueDate, priority);
        taskDAO.addTask(newTask);
    }

    public List<Task> getAllTasks() {
        return taskDAO.getAllTasks();
    }

    public Task getTaskById(int taskId) throws TaskNotFoundException {
        return taskDAO.getTaskById(taskId);
    }

    public void markTaskCompleted(int taskId) throws TaskNotFoundException {
        Task task = taskDAO.getTaskById(taskId);
        task.setStatus(Status.COMPLETED);
        taskDAO.updateTask(task);
    }

    public void updateTask(int taskId, String title, String description, LocalDate dueDate,
                           Priority priority, Status status)
            throws TaskNotFoundException, InvalidTaskInputException {
        validateTaskInput(title, priority);
        if (status == null) {
            throw new InvalidTaskInputException("Task status cannot be empty.");
        }

        Task existingTask = taskDAO.getTaskById(taskId);
        existingTask.setTitle(title.trim());
        existingTask.setDescription(description != null ? description.trim() : "");
        existingTask.setDueDate(dueDate);
        existingTask.setPriority(priority);
        existingTask.setStatus(status);

        taskDAO.updateTask(existingTask);
    }

    public void deleteTask(int taskId) throws TaskNotFoundException {
        taskDAO.deleteTask(taskId);
    }

    public List<Task> getTasksByStatus(Status status) {
        List<Task> filtered = new ArrayList<>();
        for (Task task : taskDAO.getAllTasks()) {
            if (task.getStatus() == status) {
                filtered.add(task);
            }
        }
        return filtered;
    }

    public List<Task> getTasksByPriority(Priority priority) {
        List<Task> filtered = new ArrayList<>();
        for (Task task : taskDAO.getAllTasks()) {
            if (task.getPriority() == priority) {
                filtered.add(task);
            }
        }
        return filtered;
    }

    private void validateTaskInput(String title, Priority priority) throws InvalidTaskInputException {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidTaskInputException("Task title cannot be empty.");
        }
        if (priority == null) {
            throw new InvalidTaskInputException("Task priority must be HIGH, MEDIUM, or LOW.");
        }
    }
}
