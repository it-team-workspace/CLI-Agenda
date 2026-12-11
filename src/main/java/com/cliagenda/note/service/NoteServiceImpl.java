package com.cliagenda.note.service;

import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;
import com.cliagenda.note.mapper.NoteMapper;
import com.cliagenda.note.model.Note;
import com.cliagenda.note.repository.NoteRepository;

public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;

    public NoteServiceImpl(NoteRepository noteRepository){
        this.noteRepository = noteRepository;
    }

    @Override
    public NoteDto create (CreateNoteDto dto){
        //hare un metodo para esta comprobacion, para que se lea de un vistazo
        if( dto.title() == null || dto.title().isBlank() || dto.title().length() > 100){
            //aqui pongo la excepcion
        }
        Note note = NoteMapper.toEntity(dto);
        Note noteSaved = noteRepository.save(note);
        NoteDto noteDto = NoteMapper.toDto(noteSaved);
        return noteDto;
    }
}
