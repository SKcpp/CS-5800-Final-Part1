import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY pattern.
 * The rest of the application asks for titles through this interface and never knows how
 * or where they are stored. Tests use {@link InMemoryTitleRepository}; the app uses
 * {@link JsonFileTitleRepository}. A database version could be added without touching callers.
 */

public interface TitleRepository 
{

    /** All titles, ordered by id. */
    List<Title> findAll();

    Optional<Title> findById(int id);

    default Title require(int id) 
    {
        return findById(id).orElseThrow(() -> new IllegalArgumentException("No title with id " + id));
    }

    void save(Title title);

    void delete(int id);

    /** Next free id: one more than the largest id in use. */
    int nextId();

    /** Writes pending changes to permanent storage (no-op for in-memory storage). */
    default void flush() { }
}
