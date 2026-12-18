package com.cliagenda.note.repository;

import com.cliagenda.common.config.DatabaseConnection;
import com.cliagenda.common.exception.DataAccessException;
import com.cliagenda.note.model.Note;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NoteRepositoryImpl implements NoteRepository{

    private static final String COLUMNS = "id_note, id_task, title, description, tag, is_important, created_at, updated_at";
    private static final String INSERT = "INSERT INTO notes (id_task, title, description, tag, is_important) " +
            "VALUES (?, ?, ?, ?, ?) RETURNING " + COLUMNS;

    private static final String SELECT_BY_ID = "SELECT " + COLUMNS + " FROM notes WHERE id_note = ?";
    private static final String SELECT_ALL = "SELECT " + COLUMNS + " FROM notes";
    private static final String UPDATE = "UPDATE notes SET id_task = ?, title = ?, description = ?, tag = ?, is_important = ?, updated_at = CURRENT_TIMESTAMP WHERE id_note = ?";
    private static final String DELETE = "DELETE FROM notes WHERE id_note = ?";
    private static final String FIND_IMPORTANT = "SELECT " + COLUMNS + " FROM notes WHERE is_important = TRUE ORDER BY id_note";
    private static final String FIND_BY_TAG = "SELECT " + COLUMNS + " FROM notes WHERE LOWER(tag) = LOWER(?) ORDER BY id_note";
    private static final String FIND_BY_KEYWORD = "SELECT " + COLUMNS + " FROM notes WHERE title ILIKE ? OR description ILIKE ? ORDER BY id_note";
    private static final String FIND_BY_CREATED_DATE = "SELECT " + COLUMNS + " FROM notes WHERE CAST(created_at AS DATE) = ? ORDER BY id_note";


    private final DatabaseConnection database;

    public NoteRepositoryImpl() {
        this(DatabaseConnection.getInstance());
    }

    public NoteRepositoryImpl(DatabaseConnection database) {
        this.database = database;
    }

    @Override
    public Note save(Note note) {
        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement(INSERT)) {

            setNullableInt(ps, 1, note.getIdTask());
            ps.setString(2, note.getTitle());
            ps.setString(3, note.getDescription());
            ps.setString(4, note.getTag());
            ps.setBoolean(5, note.getIsImportant());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataAccessException("Insert returned no row for note: " + note.getTitle(), null);
                }
                return toNote(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error saving note", e);
        }
    }

    @Override
    public Optional<Note> findById(int id) {
        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toNote(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding note with id " + id, e);
        }
    }

    @Override
    public List<Note> findAll() {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            return toNoteList(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Error listing notes", e);
        }
    }

    @Override
    public boolean update(Note note) {
        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement(UPDATE)) {

            setNullableInt(ps, 1, note.getIdTask());
            ps.setString(2, note.getTitle());
            ps.setString(3, note.getDescription());
            ps.setString(4, note.getTag());
            ps.setBoolean(5, note.getIsImportant());
            ps.setInt(6, note.getId());

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Error updating note with id " + note.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement(DELETE)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            throw new DataAccessException("Error deleting note with id " + id, e);
        }
    }

    @Override
    public List<Note> findImportant() {
        List<Note> notes = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement(FIND_IMPORTANT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                notes.add(toNote(rs));
            }
            return notes;
        } catch (SQLException e) {
            throw new DataAccessException("Error listing important notes", e);
        }
    }

    @Override
    public List<Note> findByTag(String tag) {
        List<Note> notes = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement(FIND_BY_TAG)) {
            ps.setString(1, tag);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notes.add(toNote(rs));
                }
            }
            return notes;
        } catch (SQLException e) {
            throw new DataAccessException("Error searching notes by tag " + tag, e);
        }
    }

    @Override
    public List<Note> findByKeyword(String keyword) {
        List<Note> notes = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement(FIND_BY_KEYWORD)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notes.add(toNote(rs));
                }
            }
            return notes;
        } catch (SQLException e) {
            throw new DataAccessException("Error searching notes by keyword " + keyword, e);
        }
    }

    @Override
    public List<Note> findByCreatedDate(LocalDate date) {
        List<Note> notes = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement(FIND_BY_CREATED_DATE)) {
            ps.setObject(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notes.add(toNote(rs));
                }
            }
            return notes;
        } catch (SQLException e) {
            throw new DataAccessException("Error searching notes by creation date " + date, e);
        }
    }

    private Note toNote(ResultSet rs) throws SQLException {
        return Note.createFromDatabase(rs.getInt("id_note"),
                rs.getObject("id_task", Integer.class),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("tag"),
                rs.getBoolean("is_important"),
                rs.getObject("created_at", LocalDateTime.class),
                rs.getObject("updated_at", LocalDateTime.class));

    }

    private List<Note> toNoteList(ResultSet rs) throws SQLException {
        List<Note> notes = new ArrayList<>();

        while (rs.next()) {
            notes.add(toNote(rs));
        }
        return notes;
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }
}

