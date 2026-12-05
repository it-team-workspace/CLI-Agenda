package com.cliagenda.note.mapper;

import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;
import com.cliagenda.note.dto.UpdateNoteDto;
import com.cliagenda.note.model.Note;

import java.util.List;

public final class NoteMapper {
    private NoteMapper() { }

    public static Note toEntity(CreateNoteDto dto) {
        return Note.createNote(dto.idTask(), dto.title(), dto.description(), dto.tag(), dto.important());
    }

    public static void updateEntity(Note note, UpdateNoteDto dto) {
        note.setIdTask(dto.idTask());
        note.setTitle(dto.title());
        note.setDescription(dto.description());
        note.setTag(dto.tag());
        note.setImportant(dto.important());
    }

    public static NoteDto toDto(Note note) {
        return new NoteDto(note.getId(), note.getIdTask(), note.getTitle(), note.getDescription(), note.getTag(),
                note.getIsImportant(), note.getCreatedAt(), note.getUpdatedAt());
    }

    public static List<NoteDto> toDtoList(List<Note> notes) {
        return notes.stream().map(NoteMapper::toDto).toList();
    }
}
