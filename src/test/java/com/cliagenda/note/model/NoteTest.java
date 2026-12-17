package com.cliagenda.note.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

    class NoteTest {

        private Note buildNote(boolean important) {
            return Note.createFromDatabase(
                    1, 1, "Title", "Description", "work",
                    important, LocalDateTime.now(), LocalDateTime.now());
        }

        @Test
        void markAsImportantMakesNoteImportant() {
            Note note = buildNote(false);
            note.markAsImportant();
            assertTrue(note.getIsImportant());
        }

        @Test
        void MarkAsNotImportantMakesNoteNotImportant() {
            Note note = buildNote(true);
            note.markAsNotImportant();
            assertFalse(note.getIsImportant());
        }

        @Test
        void markAsImportantDoesNotChangeOtherData() {
            Note note = buildNote(false);
            note.markAsImportant();

            assertEquals("Title", note.getTitle());
            assertEquals("Description", note.getDescription());
            assertEquals("work", note.getTag());
            assertEquals(1, note.getIdTask());
        }
    }
