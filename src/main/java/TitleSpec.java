import java.util.List;

/** A validated description of a new title, produced by {@link TitleBuilder} and consumed by {@link TitleFactory}. */
public record TitleSpec(TitleType type, String name, int year, List<String> genres,
                        int runtimeMinutes, int totalEpisodes) 
{
    public TitleSpec 
    {
        genres = List.copyOf(genres);
    }
}
