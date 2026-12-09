import com.cliagenda.common.config.DatabaseConnection;
import com.cliagenda.note.model.Note;
import com.cliagenda.note.repository.NoteRepository;

import java.util.List;
import java.util.Optional;

//  ESTO NO SE ENTREGA, ES PARA COMPROBAR LOS METODOS, ANTES DE HACER LOS TESTS CON MOCKITO.

public class NoteRepositoryTest {

    public static void main(String[] args) {

        DatabaseConnection database = DatabaseConnection.getInstance();

        NoteRepository repository = new NoteRepository(database);
        Note note = Note.createNote(
                2,
                "Prueba JDBC",
                "Mi primera nota guardada desde Java",
                "pruebas",
                true
        );

        List<Note> savedNote = repository.findAll();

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