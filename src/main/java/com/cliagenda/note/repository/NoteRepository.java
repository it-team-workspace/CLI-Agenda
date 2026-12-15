package com.cliagenda.note.repository;

import com.cliagenda.note.model.Note;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface NoteRepository {

    Note save(Note note);

    Optional<Note> findById(int id);

    List<Note> findAll();

    boolean update(Note note);

    boolean deleteById(int id);

    List<Note> findImportant();

    List<Note> findByTag(String tag);

    List<Note> findByKeyword(String keyword);

    List<Note> findByCreatedDate(LocalDate date);
}