/** Saves the library to disk after every change. Replaces the five save() calls scattered through v1. */
public class AutoSaveListener implements LibraryListener 
{

    private final TitleRepository repository;

    public AutoSaveListener(TitleRepository repository) 
    {
        this.repository = repository;
    }

    @Override
    public void onEvent(LibraryEvent event) 
    {
        repository.flush();
    }
}
