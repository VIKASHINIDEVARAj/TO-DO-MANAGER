package data;

import exceptions.TaskNotFoundException;
import models.Task;
import java.util.List;

public interface TaskDAO {
    void addTask(Task task);
    List<Task> getAllTasks();
    Task getTaskById(int taskId) throws TaskNotFoundException;
    void updateTask(Task task) throws TaskNotFoundException;
    void deleteTask(int taskId) throws TaskNotFoundException;
}