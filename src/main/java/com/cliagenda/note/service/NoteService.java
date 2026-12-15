package com.cliagenda.note.service;

import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;

import java.time.LocalDate;
import java.util.List;
import com.cliagenda.note.dto.UpdateNoteDto;

public interface NoteService {
    NoteDto create(CreateNoteDto dto);

    NoteDto findById(int id);

    List<NoteDto> findAll();

    NoteDto update(UpdateNoteDto dto);

    void deleteById(int id);

    NoteDto markAsImportant(int id);

    NoteDto markAsNotImportant(int id);

    List<NoteDto> findImportant();

    NoteDto tagNote(int id, String tag);

    List<NoteDto> findByTag(String tag);

    List<NoteDto> findByKeyword(String keyword);

    List<NoteDto> findByCreatedDate(LocalDate date);
}