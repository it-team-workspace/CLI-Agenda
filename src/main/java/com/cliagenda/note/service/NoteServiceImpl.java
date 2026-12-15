package com.cliagenda.note.service;

import com.cliagenda.common.exception.ValidationException;
import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;
import com.cliagenda.note.dto.UpdateNoteDto;
import com.cliagenda.note.mapper.NoteMapper;
import com.cliagenda.note.model.Note;
import com.cliagenda.note.repository.NoteRepository;
import com.cliagenda.task.dto.TaskDto;
import com.cliagenda.task.mapper.TaskMapper;
import com.cliagenda.task.model.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int MAX_TAG_LENGTH = 45;

    public NoteServiceImpl(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Override
    public NoteDto create(CreateNoteDto dto) {
        validateTitle(dto.title());
        Note note = NoteMapper.toEntity(dto);
        Note noteSaved = noteRepository.save(note);
        return NoteMapper.toDto(noteSaved);
    }

    @Override
    public NoteDto findById(int id) {
        Note note = getNoteOrThrow(id);
        return NoteMapper.toDto(note);
    }

    public List<NoteDto> findAll() {
        return NoteMapper.toDtoList(noteRepository.findAll());
    }

    @Override
    public NoteDto update(UpdateNoteDto dto) {
        validateTitle(dto.title());
        Note currentNote = getNoteOrThrow(dto.id());

        Note updatedNote = Note.createFromDatabase(
                currentNote.getId(),
                currentNote.getIdTask(),
                dto.title(),
                dto.description(),
                dto.tag(),
                dto.important(),
                currentNote.getCreatedAt(),
                currentNote.getUpdatedAt()
        );
        boolean updated = noteRepository.update(updatedNote);
        if (!updated) {
            throw new NoSuchElementException("Note " + dto.id() + " does not exist");
        }
        Note note = getNoteOrThrow(updatedNote.getId());
        return NoteMapper.toDto(note);
    }

    @Override
    public void deleteById(int id) {
        if (!noteRepository.deleteById(id)) {
            throw new NoSuchElementException("Note " + id + " does not exist");
        }
    }

    @Override
    public NoteDto markAsImportant(int id) {
        Note note = getNoteOrThrow(id);
        if (note.getIsImportant()) {
            throw new ValidationException("Note " + id + " is already marked as important.");
        }
        note.markAsImportant();
        return persist(note);
    }

    @Override
    public NoteDto markAsNotImportant(int id) {
        Note note = getNoteOrThrow(id);
        if (!note.getIsImportant()) {
            throw new ValidationException("Note " + id + " is already marked as not important.");
        }
        note.markAsNotImportant();
        return persist(note);
    }

    @Override
    public List<NoteDto> findImportant() {
        return NoteMapper.toDtoList(noteRepository.findImportant());
    }

    @Override
    public NoteDto tagNote(int id, String tag){
        validateTag(tag);
        Note note = getNoteOrThrow(id);
        note.setTag(tag.trim());
        return persist(note);
    }

    @Override
    public List<NoteDto> findByTag(String tag){
        return NoteMapper.toDtoList(noteRepository.findByTag(tag.trim()));
    }

    @Override
    public List<NoteDto> findByKeyword(String keyword) {
        return NoteMapper.toDtoList(noteRepository.findByKeyword(keyword.trim()));
    }

    @Override
    public List<NoteDto> findByCreatedDate(LocalDate date) {
        validateDate(date);
        return NoteMapper.toDtoList(noteRepository.findByCreatedDate(date));
    }

    private Note getNoteOrThrow(int id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note " + id + " does not exist"));
    }

    private void validateDate(LocalDate date) {
        if (date == null) {
            throw new ValidationException("Search date cannot be empty");
        }
    }

    private void validateTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ValidationException("Note tag cannot be empty");
        }
        if (tag.trim().length() > MAX_TAG_LENGTH) {
            throw new ValidationException("Note tag cannot exceed " + MAX_TAG_LENGTH + " characters");
        }
    }

    private void validateTitle (String title){
        if(title == null || title.isBlank()) {
            throw new ValidationException("Note title cannot be empty");
        }
        if(title.length() > MAX_TITLE_LENGTH){
            throw new ValidationException("Note title cannot exceed " + MAX_TITLE_LENGTH + " characters");
        }
    }

    private NoteDto persist(Note note) {
        if (!noteRepository.update(note)) {
            throw new NoSuchElementException("Note " + note.getId() + " does not exist");
        }
        return NoteMapper.toDto(getNoteOrThrow(note.getId()));
    }
}