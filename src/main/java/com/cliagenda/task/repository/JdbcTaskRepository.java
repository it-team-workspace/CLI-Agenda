package com.cliagenda.task.repository;

import com.cliagenda.common.config.DatabaseConnection;
import com.cliagenda.common.exception.DataAccessException;
import com.cliagenda.task.model.Priority;
import com.cliagenda.task.model.Task;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTaskRepository implements TaskRepository {
    private static final String COLUMNS =
            "id_task, id_event, title, description, priority, due_date, completed_at, created_at, updated_at";

    private static final String INSERT =
            "INSERT INTO tasks (id_event, title, description, priority, due_date) " +
                    "VALUES (?, ?, ?, ?::priority, ?) RETURNING " + COLUMNS;

    private static final String SELECT_BY_ID =
            "SELECT " + COLUMNS + " FROM tasks WHERE id_task = ?";

    private static final String SELECT_ALL =
            "SELECT " + COLUMNS + " FROM tasks ORDER BY due_date NULLS LAST, id_task";

    private static final String SELECT_BY_EVENT =
            "SELECT " + COLUMNS + " FROM tasks WHERE id_event = ? ORDER BY due_date NULLS LAST, id_task";

    private static final String SELECT_COMPLETED =
            "SELECT " + COLUMNS + " FROM tasks WHERE completed_at IS NOT NULL ORDER BY completed_at DESC, id_task";

    private static final String SELECT_PENDING =
            "SELECT " + COLUMNS + " FROM tasks WHERE completed_at IS NULL ORDER BY due_date NULLS LAST, id_task";

    private static final String SELECT_BY_TITLE =
            "SELECT " + COLUMNS + " FROM tasks WHERE title ILIKE ? ESCAPE '\\' ORDER BY due_date NULLS LAST, id_task";

    private static final String SELECT_BY_PRIORITY =
            "SELECT " + COLUMNS + " FROM tasks WHERE priority = ?::priority ORDER BY due_date NULLS LAST, id_task";

    private static final String SELECT_BY_DUE_DATE_RANGE =
            "SELECT " + COLUMNS + " FROM tasks WHERE due_date BETWEEN ? AND ? ORDER BY due_date, id_task";

    private static final String SELECT_OVERDUE =
            "SELECT " + COLUMNS + " FROM tasks WHERE completed_at IS NULL AND due_date < ? ORDER BY due_date, id_task";

    private static final String UPDATE =
            "UPDATE tasks SET id_event = ?, title = ?, description = ?, priority = ?::priority, " +
                    "due_date = ?, completed_at = ? WHERE id_task = ?";

    private static final String DELETE =
            "DELETE FROM tasks WHERE id_task = ?";

    private static final String DELETE_COMPLETED =
            "DELETE FROM tasks WHERE completed_at IS NOT NULL";

    private final DatabaseConnection database;

    public JdbcTaskRepository() {
        this(DatabaseConnection.getInstance());
    }

    public JdbcTaskRepository(DatabaseConnection database) {
        this.database = database;
    }

    @Override
    public Task save(Task task) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {

            setNullableInt(ps, 1, task.getIdEvent());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getDescription());
            ps.setString(4, task.getPriority().name());
            setNullableObject(ps, 5, task.getDueDate(), Types.DATE);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataAccessException("Insert returned no row for task: " + task.getTitle(), null);
                }

                return toTask(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error saving task", e);
        }
    }

    @Override
    public Optional<Task> findById(int id) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toTask(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding task with id " + id, e);
        }
    }

    @Override
    public List<Task> findAll() {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            return toTaskList(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Error listing tasks", e);
        }
    }

    @Override
    public List<Task> findByEventId(int idEvent) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_EVENT)) {

            ps.setInt(1, idEvent);
            try (ResultSet rs = ps.executeQuery()) {
                return toTaskList(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error listing tasks of event " + idEvent, e);
        }
    }

    @Override
    public List<Task> findCompleted() {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_COMPLETED);
             ResultSet rs = ps.executeQuery()) {

            return toTaskList(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Error listing completed tasks", e);
        }
    }

    @Override
    public List<Task> findPending() {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_PENDING);
             ResultSet rs = ps.executeQuery()) {

            return toTaskList(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Error listing pending tasks", e);
        }
    }

    @Override
    public List<Task> findByTitle(String text) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_TITLE)) {

            ps.setString(1, "%" + escapeLikePattern(text) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return toTaskList(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error searching tasks by title", e);
        }
    }

    @Override
    public List<Task> findByPriority(Priority priority) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PRIORITY)) {

            ps.setString(1, priority.name());
            try (ResultSet rs = ps.executeQuery()) {
                return toTaskList(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error listing tasks with priority " + priority, e);
        }
    }

    @Override
    public List<Task> findByDueDateBetween(LocalDate from, LocalDate to) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_DUE_DATE_RANGE)) {

            ps.setObject(1, from, Types.DATE);
            ps.setObject(2, to, Types.DATE);
            try (ResultSet rs = ps.executeQuery()) {
                return toTaskList(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error listing tasks due between " + from + " and " + to, e);
        }
    }

    @Override
    public List<Task> findOverdue(LocalDate today) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_OVERDUE)) {

            ps.setObject(1, today, Types.DATE);
            try (ResultSet rs = ps.executeQuery()) {
                return toTaskList(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error listing overdue tasks", e);
        }
    }

    private static String escapeLikePattern(String text) {
        return text.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    @Override
    public boolean update(Task task) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            setNullableInt(ps, 1, task.getIdEvent());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getDescription());
            ps.setString(4, task.getPriority().name());
            setNullableObject(ps, 5, task.getDueDate(), Types.DATE);
            setNullableObject(ps, 6, task.getCompletedAt(), Types.TIMESTAMP);
            ps.setInt(7, task.getId());

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Error updating task with id " + task.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting task with id " + id, e);
        }
    }

    @Override
    public int deleteCompleted() {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_COMPLETED)) {

            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting completed tasks", e);
        }
    }

    private List<Task> toTaskList(ResultSet rs) throws SQLException {
        List<Task> tasks = new ArrayList<>();

        while (rs.next()) {
            tasks.add(toTask(rs));
        }

        return tasks;
    }

    private Task toTask(ResultSet rs) throws SQLException {
        return Task.fromDatabase(
                rs.getInt("id_task"),
                rs.getObject("id_event", Integer.class),
                rs.getString("title"),
                rs.getString("description"),
                Priority.valueOf(rs.getString("priority")),
                rs.getObject("due_date", LocalDate.class),
                rs.getObject("completed_at", LocalDateTime.class),
                rs.getObject("created_at", LocalDateTime.class),
                rs.getObject("updated_at", LocalDateTime.class)
        );
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private void setNullableObject(PreparedStatement ps, int index, Object value, int sqlType) throws SQLException {
        if (value == null) {
            ps.setNull(index, sqlType);
        } else{
            ps.setObject(index, value);
        }
    }
}
