package com.cliagenda.note.repository;

import com.cliagenda.common.config.DatabaseConnection;
import com.cliagenda.note.model.Note;

//  ESTO NO SE ENTREGA, ES PARA COMPROBAR LOS METODOS, ANTES DE HACER LOS TESTS CON MOCKITO.

public class NoteRepositoryTest {

    public static void main(String[] args) {

        DatabaseConnection database = DatabaseConnection.getInstance();

        NoteRepositoryImpl repository = new NoteRepositoryImpl(database);
        Note note = Note.createNote(
                2,
                "Prueba JDBC",
                "Mi primera nota guardada desde Java",
                "pruebas",
                true
        );

        boolean savedNote = repository.delete(7);

        System.out.println(savedNote);

        /*
        System.out.println("Nota guardada:");
        System.out.println("ID: " + savedNote.getId());
        System.out.println("Título: " + savedNote.getTitle());
        System.out.println("Descripción: " + savedNote.getDescription());
        System.out.println("Etiqueta: " + savedNote.getTag());
        System.out.println("Importante: " + savedNote.getIsImportant());
        System.out.println("Creada: " + savedNote.getCreatedAt());
        System.out.println("Actualizada: " + savedNote.getUpdatedAt());
         */
    }
}