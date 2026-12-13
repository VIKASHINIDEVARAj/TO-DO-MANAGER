package data;

import exceptions.TaskNotFoundException;
import models.Priority;
import models.Status;
import models.Task;

// JDBC classes for talking to MySQL
import java.sql.Connection;        // The live tunnel to MySQL from DBConnection
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

// Java date/time and list classes
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class TaskDAOImpl implements TaskDAO {

    @Override
    public void addTask(Task task) {

        String sql = "INSERT INTO tasks (title, description, due_date, priority, status) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {


            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());

            ps.setDate(3, task.getDueDate() != null ? Date.valueOf(task.getDueDate()) : null);
            ps.setString(4, task.getPriority().name());
            ps.setString(5, task.getStatus().name());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error adding task: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();

        String sql = "SELECT * FROM tasks ORDER BY due_date ASC";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Convert the current database row into a Java Task object and add it to our list
                tasks.add(mapRowToTask(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching tasks: " + e.getMessage(), e);
        }

        // Return the filled list of Task objects back to whoever called getAllTasks()
        return tasks;
    }


    @Override
    public Task getTaskById(int taskId) throws TaskNotFoundException {
        String sql = "SELECT * FROM tasks WHERE task_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRowToTask(rs);
                } else {
                    throw new TaskNotFoundException("Task with ID " + taskId + " not found.");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding task: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateTask(Task task) throws TaskNotFoundException {
        // Updates all editable columns for the row matching task_id
        String sql = "UPDATE tasks SET title = ?, description = ?, due_date = ?, priority = ?, status = ? WHERE task_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setDate(3, task.getDueDate() != null ? Date.valueOf(task.getDueDate()) : null);
            ps.setString(4, task.getPriority().name());
            ps.setString(5, task.getStatus().name());
            ps.setInt(6, task.getTaskId());


            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new TaskNotFoundException("Cannot update. Task with ID " + task.getTaskId() + " not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating task: " + e.getMessage(), e);
        }
    }
    @Override
    public void deleteTask(int taskId) throws TaskNotFoundException {
        String sql = "DELETE FROM tasks WHERE task_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, taskId);
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                throw new TaskNotFoundException("Cannot delete. Task with ID " + taskId + " not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting task: " + e.getMessage(), e);
        }
    }

    private Task mapRowToTask(ResultSet rs) throws SQLException {
        int id = rs.getInt("task_id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        Date sqlDueDate = rs.getDate("due_date");
        LocalDate dueDate = (sqlDueDate != null) ? sqlDueDate.toLocalDate() : null;
        Priority priority = Priority.valueOf(rs.getString("priority").toUpperCase());
        Status status = Status.valueOf(rs.getString("status").toUpperCase());
        Timestamp sqlCreated = rs.getTimestamp("created_date");
        LocalDateTime createdDate = (sqlCreated != null) ? sqlCreated.toLocalDateTime() : null;
        return new Task(id, title, description, dueDate, priority, status, createdDate);
    }

    public static void main(String[] args) {
        TaskDAO dao = new TaskDAOImpl();
        List<Task> allTasks = dao.getAllTasks();

        System.out.println("=== TASKS FETCHED FROM MYSQL (" + allTasks.size() + ") ===");
        for (Task t : allTasks) {
            System.out.println(t);
        }
    }
}