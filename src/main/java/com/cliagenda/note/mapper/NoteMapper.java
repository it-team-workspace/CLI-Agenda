package com.cliagenda.note.mapper;

import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;
import com.cliagenda.note.dto.UpdateNoteDto;
import com.cliagenda.note.model.Note;

import java.util.List;

public final class NoteMapper {
    private NoteMapper() { }

    public static Note toEntity(CreateNoteDto dto) {
        return Note.createNote(dto.getIdTask(), dto.getTitle(), dto.getDescription(), dto.getTag(), dto.getIsImportant());
    }

    public static void updateEntity(Note note, UpdateNoteDto dto) {
        note.setIdTask(dto.getIdTask());
        note.setTitle(dto.getTitle());
        note.setDescription(dto.getDescription());
        note.setTag(dto.getTag());
        note.setImportant(dto.getIsImportant());
    }

    public static NoteDto toDto(Note note) {
        return new NoteDto(note.getId(), note.getIdTask(), note.getTitle(), note.getDescription(), note.getTag(),
                note.getIsImportant(), note.getCreatedAt(), note.getUpdatedAt());
    }

    public static List<NoteDto> toDtoList(List<Note> notes) {
        return notes.stream().map(NoteMapper::toDto).toList();
    }
}
