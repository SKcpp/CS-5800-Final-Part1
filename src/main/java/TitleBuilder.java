import java.util.ArrayList;
import java.util.List;

/**
 * BUILDER pattern.
 * A title has a required type and name plus several optional or type-specific fields.
 * Instead of a constructor with many positional ints (easy to mix up runtime and episodes),
 * callers name each value and {@link #build()} validates everything in one place.
 *
 * <pre>
 * TitleSpec spec = new TitleBuilder(TitleType.SERIES, "Severance")
 *         .year(2022).genres(List.of("Drama", "Sci-Fi"))
 *         .episodes(9).runtimeMinutes(50)
 *         .build();
 * </pre>
 */

public final class TitleBuilder 
{
    private final TitleType type;
    private final String name;
    private int year;
    private final List<String> genres = new ArrayList<>();
    private int runtimeMinutes;
    private int totalEpisodes;

    public TitleBuilder(TitleType type, String name) 
    {
        this.type = type;
        this.name = name;
    }

    public TitleBuilder year(int year) 
    {
        this.year = year;
        return this;
    }

    /** Adds genres, ignoring blanks and trimming spaces (so "Drama, Sci-Fi" split on commas works). */
    public TitleBuilder genres(List<String> genres) 
    {
        for (String g : genres) 
        {
            if (g != null && !g.isBlank())
            {
                this.genres.add(g.trim());
            }
        }
        return this;
    }

    /** Length of the movie, or of one episode for a series. */
    public TitleBuilder runtimeMinutes(int minutes) 
    {
        this.runtimeMinutes = minutes;
        return this;
    }

    public TitleBuilder episodes(int totalEpisodes) 
    {
        this.totalEpisodes = totalEpisodes;
        return this;
    }

    public TitleSpec build() 
    {
        if (name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Name is required");
        }

        if (runtimeMinutes <= 0)
        {
            throw new IllegalArgumentException("Runtime must be positive");
        }
        
        if (type == TitleType.SERIES && totalEpisodes <= 0) 
        {
            throw new IllegalArgumentException("A series needs at least one episode");
        }
        return new TitleSpec(type, name.trim(), year, genres, runtimeMinutes,
                type == TitleType.SERIES ? totalEpisodes : 0);
    }
}
