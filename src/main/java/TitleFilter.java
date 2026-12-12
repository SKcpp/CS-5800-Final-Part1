import java.util.Locale;
import java.util.function.Predicate;

/** Turns the search text the user typed (blank, genre:x, status:x, text:x) into a test for each title. */
public final class TitleFilter 
{

    private TitleFilter() { }

    public static Predicate<Title> parse(String filter) 
    {
        String f = filter == null ? "" : filter.trim();
        if (f.isEmpty())
        {
            return t -> true;
        }
        if (f.startsWith("genre:")) 
        {
            String genre = f.substring("genre:".length());
            return t -> t.hasGenre(genre);
        }
        if (f.startsWith("status:")) 
        {
            String status = f.substring("status:".length()).trim();
            return t -> t.status().name().equalsIgnoreCase(status);
        }
        if (f.startsWith("text:")) 
        {
            String text = f.substring("text:".length()).trim().toLowerCase(Locale.ROOT);
            return t -> t.name().toLowerCase(Locale.ROOT).contains(text);
        }
        throw new IllegalArgumentException("Unknown filter. Use genre:, status: or text:");
    }
}
