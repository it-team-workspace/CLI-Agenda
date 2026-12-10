import com.cliagenda.note.model.Note;
import java.util.List;
import java.util.Optional;

public interface NoteRepository {
    Note save(Note Note);

    Optional<Note> findById(int id);

    List<Note> findAll();

    boolean update(Note note);

    boolean deleteById(int id);
}
