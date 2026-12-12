import java.util.function.Consumer;

/** Congratulates the user every time their number of completed titles reaches a multiple of five. */
public class MilestoneListener implements LibraryListener 
{

    static final int EVERY = 5;
    private final TitleRepository repository;
    private final Consumer<String> notifier;

    public MilestoneListener(TitleRepository repository, Consumer<String> notifier) 
    {
        this.repository = repository;
        this.notifier = notifier;
    }

    @Override
    public void onEvent(LibraryEvent event) 
    {
        if (event.type() != LibraryEvent.Type.PROGRESS_LOGGED
                || event.title().status() != WatchStatus.COMPLETED) 
        {
            return;
        }
        long completed = repository.findAll().stream().filter(t -> t.status() == WatchStatus.COMPLETED).count();
        if (completed % EVERY == 0) 
        {
            notifier.accept("Milestone: " + completed + " titles completed!");
        }
    }
}