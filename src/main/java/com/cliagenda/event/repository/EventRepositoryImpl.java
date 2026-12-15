package com.cliagenda.event.repository;

import com.cliagenda.common.config.DatabaseConnection;
import com.cliagenda.common.exception.DataAccessException;
import com.cliagenda.event.model.Event;
import com.cliagenda.event.model.EventType;
import com.cliagenda.event.model.Recurrence;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventRepositoryImpl implements EventRepository {
    private static final String COLUMNS =
            "id_event, title, description, event_type, starts_at, ends_at, location, " +
                    "recurrence, recurrence_until, created_at, updated_at";

    private static final String ORDER = " ORDER BY starts_at, id_event";

    private static final String INSERT =
            "INSERT INTO events (title, description, event_type, starts_at, ends_at, location, " +
                    "recurrence, recurrence_until) " +
                    "VALUES (?, ?, ?::event_type, ?, ?, ?, ?::recurrence, ?) RETURNING " + COLUMNS;

    private static final String SELECT_BY_ID =
            "SELECT " + COLUMNS + " FROM events WHERE id_event = ?";

    private static final String SELECT_ALL =
            "SELECT " + COLUMNS + " FROM events" + ORDER;

    private static final String SELECT_BY_TITLE =
            "SELECT " + COLUMNS + " FROM events WHERE title ILIKE ? ESCAPE '\\'" + ORDER;

    private static final String SELECT_BY_LOCATION =
            "SELECT " + COLUMNS + " FROM events WHERE location ILIKE ? ESCAPE '\\'" + ORDER;

    private static final String SELECT_CANDIDATES_BETWEEN =
            "SELECT " + COLUMNS + " FROM events WHERE starts_at < ? AND (" +
                    "(recurrence = 'NONE' AND COALESCE(ends_at, starts_at) >= ?) " +
                    "OR (recurrence <> 'NONE' AND (recurrence_until IS NULL OR recurrence_until >= ?)))" + ORDER;

    private static final String UPDATE =
            "UPDATE events SET title = ?, description = ?, event_type = ?::event_type, starts_at = ?, " +
                    "ends_at = ?, location = ?, recurrence = ?::recurrence, recurrence_until = ? " +
                    "WHERE id_event = ?";

    private static final String DELETE =
            "DELETE FROM events WHERE id_event = ?";

    private final DatabaseConnection database;

    public EventRepositoryImpl() {
        this(DatabaseConnection.getInstance());
    }

    public EventRepositoryImpl(DatabaseConnection database) {
        this.database = database;
    }

    @Override
    public Event save(Event event) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {

            setEventFields(ps, event);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataAccessException("Insert returned no row for event: " + event.getTitle(), null);
                }
                return toEvent(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error saving event", e);
        }
    }

    @Override
    public Optional<Event> findById(int id) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toEvent(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding event with id " + id, e);
        }
    }

    @Override
    public List<Event> findAll() {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            return toEventList(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Error listing events", e);
        }
    }

    @Override
    public List<Event> findByTitle(String text) {
        return findByText(SELECT_BY_TITLE, text, "Error searching events by title");
    }

    @Override
    public List<Event> findByLocation(String text) {
        return findByText(SELECT_BY_LOCATION, text, "Error searching events by location");
    }

    @Override
    public List<Event> findCandidatesBetween(LocalDateTime from, LocalDateTime toExclusive) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_CANDIDATES_BETWEEN)) {

            ps.setObject(1, toExclusive);
            ps.setObject(2, from);
            ps.setObject(3, from.toLocalDate());
            try (ResultSet rs = ps.executeQuery()) {
                return toEventList(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error listing events between " + from + " and " + toExclusive, e);
        }
    }

    @Override
    public boolean update(Event event) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            setEventFields(ps, event);
            ps.setInt(9, event.getId());

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Error updating event with id " + event.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting event with id " + id, e);
        }
    }

    private List<Event> findByText(String sql, String text, String errorMessage) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + escapeLikePattern(text) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return toEventList(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(errorMessage, e);
        }
    }

    private static String escapeLikePattern(String text) {
        return text.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private void setEventFields(PreparedStatement ps, Event event) throws SQLException {
        ps.setString(1, event.getTitle());
        ps.setString(2, event.getDescription());
        ps.setString(3, event.getEventType().name());
        ps.setObject(4, event.getStartsAt());
        setNullableObject(ps, 5, event.getEndsAt(), Types.TIMESTAMP);
        ps.setString(6, event.getLocation());
        ps.setString(7, event.getRecurrence().name());
        LocalDateTime until = event.getRecurrenceUntil();
        setNullableObject(ps, 8, until == null ? null : until.toLocalDate(), Types.DATE);
    }

    private List<Event> toEventList(ResultSet rs) throws SQLException {
        List<Event> events = new ArrayList<>();

        while (rs.next()) {
            events.add(toEvent(rs));
        }

        return events;
    }

    private Event toEvent(ResultSet rs) throws SQLException {
        LocalDate recurrenceUntil = rs.getObject("recurrence_until", LocalDate.class);

        return Event.createFromDatabase(
                rs.getInt("id_event"),
                rs.getString("title"),
                rs.getString("description"),
                EventType.valueOf(rs.getString("event_type")),
                rs.getObject("starts_at", LocalDateTime.class),
                rs.getObject("ends_at", LocalDateTime.class),
                rs.getString("location"),
                Recurrence.valueOf(rs.getString("recurrence")),
                recurrenceUntil == null ? null : recurrenceUntil.atStartOfDay(),
                rs.getObject("created_at", LocalDateTime.class),
                rs.getObject("updated_at", LocalDateTime.class)
        );
    }

    private void setNullableObject(PreparedStatement ps, int index, Object value, int sqlType) throws SQLException {
        if (value == null) {
            ps.setNull(index, sqlType);
        } else {
            ps.setObject(index, value);
        }
    }
}
