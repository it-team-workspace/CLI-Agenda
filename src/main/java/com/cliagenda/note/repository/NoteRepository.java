package com.cliagenda.note.repository;

import com.cliagenda.common.config.DatabaseConnection;
import com.cliagenda.common.exception.DataAccessException;
import com.cliagenda.note.model.Note;

import java.sql.*;
import java.time.LocalDateTime;

public class NoteRepository {

    private final DatabaseConnection database;

    public NoteRepository(DatabaseConnection database) {
        this.database = database;
    }
    public Note save(Note note) {

        try (Connection connection = database.getConnection();
             PreparedStatement ps = connection.prepareStatement("INSERT INTO notes (id_task, title, description, tag, is_important) VALUES (?, ?, ?, ?, ?) RETURNING id_note, id_task, title, description, tag, is_important, created_at, updated_at")) {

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
        }
        catch (SQLException e) {
            throw new DataAccessException("Error saving note", e);
        }
    }

    private Note toNote(ResultSet rs) throws SQLException {
        return Note.createFromDatabase(rs.getInt("id_note"), rs.getObject("id_task", Integer.class), rs.getString("title"),
                rs.getString("description"), rs.getString("tag"), rs.getBoolean("is_important"),
                rs.getObject("created_at", LocalDateTime.class), rs.getObject("updated_at", LocalDateTime.class));

    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }
}
