package com.cliagenda.note.repository;

import com.cliagenda.note.model.Note;
import com.cliagenda.task.model.Task;

import java.util.List;
import java.util.Optional;

public interface NoteRepository {
    Note save(Note Note);

    Optional<Note> findById(int id);

    List<Note> findAll();

    boolean update(Note note);

    boolean deleteById(int id);
}
