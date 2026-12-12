/** OBSERVER pattern: anything that wants to react to library changes implements this. */
@FunctionalInterface
public interface LibraryListener 
{
    void onEvent(LibraryEvent event);
}
