/** Something that changed in the library. */
public record LibraryEvent(Type type, Title title, String description) 
{

    public enum Type { TITLE_ADDED, PROGRESS_LOGGED, STATUS_CHANGED, TITLE_RATED, CHANGE_UNDONE }
}
