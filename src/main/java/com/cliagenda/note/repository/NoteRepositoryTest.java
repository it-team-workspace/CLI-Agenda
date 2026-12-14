
package com.cliagenda.note.repository;

import com.cliagenda.common.config.DatabaseConnection;
import com.cliagenda.note.model.Note;

import java.util.List;

// ESTO NO SE ENTREGA. ES PARA COMPROBAR LOS METODOS ANTES DE HACER LOS TESTS CON MOCKITO.

public class NoteRepositoryTest {

    public static void main(String[] args) {

        DatabaseConnection database = DatabaseConnection.getInstance();
        NoteRepository repository = new NoteRepository(database);

        List<Note> notes = repository.findAll();

        System.out.println("Listado de notas:");

        for (Note note : notes) {
            System.out.println("--------------------");
            System.out.println("ID: " + note.getId());
            System.out.println("Título: " + note.getTitle());
            System.out.println("Descripción: " + note.getDescription());
            System.out.println("Etiqueta: " + note.getTag());
            System.out.println("Importante: " + note.getIsImportant());
            System.out.println("Creada: " + note.getCreatedAt());
            System.out.println("Actualizada: " + note.getUpdatedAt());
        }
    }
}
