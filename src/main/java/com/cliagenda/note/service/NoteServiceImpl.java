package com.cliagenda.note.service;

import com.cliagenda.common.exception.ValidationException;
import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;
import com.cliagenda.note.dto.UpdateNoteDto;
import com.cliagenda.note.mapper.NoteMapper;
import com.cliagenda.note.model.Note;
import com.cliagenda.note.repository.NoteRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private static final int MAX_TITLE_LENGTH = 100;

    public NoteServiceImpl(NoteRepository noteRepository){
        this.noteRepository = noteRepository;
    }

    @Override
    public NoteDto create (CreateNoteDto dto){
        validate(dto);
        Note note = NoteMapper.toEntity(dto);
        Note noteSaved = noteRepository.save(note);
        return NoteMapper.toDto(noteSaved);
    }

    @Override
    public  NoteDto findById(int id){
        Note note = getNoteOrThrow(id);
        return NoteMapper.toDto(note);
    }

    public List<NoteDto> findAll(){
        return NoteMapper.toDtoList(noteRepository.findAll());
    }

    /*public List<NoteDto> findImportant(){

    }*/

    @Override
    public void deleteById(int id){
        if (!noteRepository.deleteById(id)) {
            throw new NoSuchElementException("Note " + id + " does not exist");
        }
    }

    private Note getNoteOrThrow(int id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note " + id + " does not exist"));
    }

    private void validate (String title){
        if(title == null || title.isBlank()) {
            throw new ValidationException("Note title cannot be empty");
        }
        if(title.length() > MAX_TITLE_LENGTH){
            throw new ValidationException("Note title cannot exceed " + MAX_TITLE_LENGTH + " characters");
        }
    }
}