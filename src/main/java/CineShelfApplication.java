import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

/**
 * Composition root: the single place where concrete classes are chosen and wired together.
 * Everything else depends on interfaces and receives its collaborators through constructors.
 */
public final class CineShelfApplication 
{

    private CineShelfApplication() { }

    public static LibraryFacade create(Path dataFile, Consumer<String> notifier) 
    {
        TitleFactory factory = new TitleFactory();
        TitleRepository repository = new JsonFileTitleRepository(dataFile, factory);

        EventBus events = new EventBus();
        events.subscribe(new AutoSaveListener(repository));
        events.subscribe(new MilestoneListener(repository, notifier));

        return new LibraryFacade(repository, factory, events,
                List.of(new ContinueWatchingStrategy(), new FavoriteGenresStrategy(), new QuickWatchStrategy()),
                List.of(new CsvExporter(), new MarkdownExporter()));
    }
}
