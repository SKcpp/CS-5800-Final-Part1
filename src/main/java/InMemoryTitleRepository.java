import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps titles in a map sorted by id. Used directly in tests and as the base of the JSON repository. */
public class InMemoryTitleRepository implements TitleRepository 
{

    private final Map<Integer, Title> titles = new TreeMap<>();

    @Override
    public List<Title> findAll() 
    {
        return new ArrayList<>(titles.values());
    }

    @Override
    public Optional<Title> findById(int id) 
    {
        return Optional.ofNullable(titles.get(id));
    }

    @Override
    public void save(Title title) 
    {
        titles.put(title.id(), title);
    }

    @Override
    public void delete(int id) 
    {
        titles.remove(id);
    }

    @Override
    public int nextId() 
    {
        return titles.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }
}
