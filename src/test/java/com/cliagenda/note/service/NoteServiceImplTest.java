package com.cliagenda.note.service;

import com.cliagenda.common.exception.ValidationException;
import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;
import com.cliagenda.note.dto.UpdateNoteDto;
import com.cliagenda.note.model.Note;
import com.cliagenda.note.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NoteServiceImplTest {

    private NoteRepository noteRepository;
    private NoteService noteService;

    @BeforeEach
    void setUp() {
        noteRepository = mock(NoteRepository.class);
        noteService = new NoteServiceImpl(noteRepository);
    }

    private Note buildNote(boolean important) {
        return Note.createFromDatabase(
                1, 1, "Title", "Description", "work",
                important, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void create_SavesNoteWhenDataIsValid() {
        CreateNoteDto dto = new CreateNoteDto(1, "Title", "Description", "work", false);
        when(noteRepository.save(any(Note.class))).thenReturn(buildNote(false));

        NoteDto result = noteService.create(dto);

        assertEquals("Title", result.title());
        verify(noteRepository).save(any(Note.class));
    }

    @Test
    void create_ThrowsWhenTitleIsEmpty() {
        CreateNoteDto dto = new CreateNoteDto(1, "   ", "Description", "work", false);

        assertThrows(ValidationException.class, () -> noteService.create(dto));
        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void create_ThrowsWhenTitleIsTooLong() {
        CreateNoteDto dto = new CreateNoteDto(1, "a".repeat(101), "Description", "work", false);

        assertThrows(ValidationException.class, () -> noteService.create(dto));
        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void findById_ReturnsNoteWhenExists() {
        when(noteRepository.findById(1)).thenReturn(Optional.of(buildNote(false)));

        NoteDto result = noteService.findById(1);

        assertEquals(1, result.id());
    }

    @Test
    void findById_ThrowsWhenNoteDoesNotExist() {
        when(noteRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> noteService.findById(99));
    }

    @Test
    void update_ThrowsWhenTitleIsEmpty() {
        UpdateNoteDto dto = new UpdateNoteDto(1, 1, "  ", "New description", "home", true);

        assertThrows(ValidationException.class, () -> noteService.update(dto));
        verify(noteRepository, never()).update(any(Note.class));
    }

    @Test
    void update_ThrowsWhenRepositoryDoesNotUpdateAnyRow() {
        UpdateNoteDto dto = new UpdateNoteDto(1, 1, "New title", "New description", "home", true);
        when(noteRepository.findById(1)).thenReturn(Optional.of(buildNote(false)));
        when(noteRepository.update(any(Note.class))).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> noteService.update(dto));
    }

    @Test
    void deleteById_ThrowsWhenNoteDoesNotExist() {
        when(noteRepository.deleteById(99)).thenReturn(false);
        assertThrows(NoSuchElementException.class, () -> noteService.deleteById(99));
    }

    @Test
    void markAsImportantMarksNote() {
        Note note = buildNote(false);
        when(noteRepository.findById(1)).thenReturn(Optional.of(note));
        when(noteRepository.update(note)).thenReturn(true);

        NoteDto result = noteService.markAsImportant(1);

        assertTrue(result.important());
        verify(noteRepository).update(note);
    }

    @Test
    void markAsImportantThrowsWhenAlreadyImportant() {
        when(noteRepository.findById(1)).thenReturn(Optional.of(buildNote(true)));

        assertThrows(ValidationException.class, () -> noteService.markAsImportant(1));
        verify(noteRepository, never()).update(any(Note.class));
    }

    @Test
    void markAsNotImportantThrowsWhenAlreadyNotImportant() {
        when(noteRepository.findById(1)).thenReturn(Optional.of(buildNote(false)));

        assertThrows(ValidationException.class, () -> noteService.markAsNotImportant(1));
        verify(noteRepository, never()).update(any(Note.class));
    }

    @Test
    void tagNote_ThrowsWhenTagIsEmpty() {
        assertThrows(ValidationException.class, () -> noteService.tagNote(1, "  "));
        verify(noteRepository, never()).update(any(Note.class));
    }
}