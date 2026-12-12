import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * FACADE pattern.
 * The one class the user interface talks to. Each public method is one use case. Behind it sit the
 * repository, factory, commands, events, strategies and exporters, but the console (or a future
 * web or GUI front end) only sees these simple methods.
 *
 * Every change follows the same path: find the title -> wrap the change in a Command -> run it
 * through the history (so it can be undone) -> publish an event (so listeners can save, etc.).
 */

public class LibraryFacade 
{

    static final int MAX_SUGGESTIONS = 3;

    private final TitleRepository repository;
    private final TitleFactory factory;
    private final CommandHistory history = new CommandHistory();
    private final EventBus events;
    private final Map<String, RecommendationStrategy> strategies = new LinkedHashMap<>();
    private final Map<String, ReportExporter> exporters = new LinkedHashMap<>();

    public LibraryFacade(TitleRepository repository, TitleFactory factory, EventBus events,
                         List<RecommendationStrategy> strategies, List<ReportExporter> exporters) 
    {
        this.repository = repository;
        this.factory = factory;
        this.events = events;
        strategies.forEach(s -> this.strategies.put(s.name(), s));
        exporters.forEach(e -> this.exporters.put(e.format(), e));
    }

    // ----- use cases that change the library

    public Title addTitle(TitleSpec spec) 
    {
        Title title = factory.create(repository.nextId(), spec);
        return change(LibraryEvent.Type.TITLE_ADDED, title, new AddTitleCommand(repository, title));
    }

    public Title logProgress(int id, int episodes) 
    {
        Title title = repository.require(id);
        return change(LibraryEvent.Type.PROGRESS_LOGGED, title, new LogProgressCommand(title, episodes));
    }

    public Title changeStatus(int id, String action) 
    {
        Title title = repository.require(id);
        ChangeStatusCommand.Action parsed = ChangeStatusCommand.Action.parse(action);
        return change(LibraryEvent.Type.STATUS_CHANGED, title, new ChangeStatusCommand(title, parsed));
    }

    public Title rate(int id, int stars) 
    {
        Title title = repository.require(id);
        return change(LibraryEvent.Type.TITLE_RATED, title, new RateTitleCommand(title, stars));
    }

    /** Undoes the most recent change and returns its description. */
    public String undo() 
    {
        Command undone = history.undoLast();
        events.publish(new LibraryEvent(LibraryEvent.Type.CHANGE_UNDONE, null, undone.description()));
        return undone.description();
    }

    private Title change(LibraryEvent.Type type, Title title, Command command) 
    {
        history.run(command);
        events.publish(new LibraryEvent(type, title, command.description()));
        return title;
    }

    // ----- read-only use cases

    public Title get(int id) 
    {
        return repository.require(id);
    }

    public List<Title> search(String filter) 
    {
        return repository.findAll().stream().filter(TitleFilter.parse(filter)).toList();
    }

    public List<Title> recommend(String mode, int minutesAvailable) 
    {
        RecommendationStrategy strategy = strategies.get(key(mode));
        if (strategy == null) 
        {
            throw new IllegalArgumentException("Mode must be " + options(strategies.keySet()));
        }
        return strategy.recommend(repository.findAll(), minutesAvailable).stream().limit(MAX_SUGGESTIONS).toList();
    }

    public LibraryStats stats() 
    {
        return LibraryStats.of(repository.findAll());
    }

    public int export(String format, Path path) 
    {
        ReportExporter exporter = exporters.get(key(format));
        if (exporter == null) 
        {
            throw new IllegalArgumentException("Format must be " + options(exporters.keySet()));
        }
        return exporter.export(repository.findAll(), path);
    }

    private static String key(String text) 
    {
        return text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
    }

    /** "a, b or c" */
    private static String options(java.util.Collection<String> names) 
    {
        List<String> list = List.copyOf(names);
        if (list.size() == 1)
        {
            return list.get(0);
        }
        return String.join(", ", list.subList(0, list.size() - 1)) + " or " + list.get(list.size() - 1);
    }
}