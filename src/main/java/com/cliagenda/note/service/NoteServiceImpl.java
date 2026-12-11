package com.cliagenda.note.service;

import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;
import com.cliagenda.note.mapper.NoteMapper;
import com.cliagenda.note.model.Note;
import com.cliagenda.note.repository.NoteRepository;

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
        NoteDto noteDto = NoteMapper.toDto(noteSaved);
        return noteDto;
    }

    private void validate (CreateNoteDto dto){
        if( dto.title() == null || dto.title().isBlank()) {
            //aqui voy a poner excepcion personalizada de Runtime
        }
        if(dto.title().length() > MAX_TITLE_LENGTH)
        {
            //aqui tambien excepcion de Runtime
        }
    }
}
