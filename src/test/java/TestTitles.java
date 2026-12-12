import java.util.List;

/** Small helpers so unit tests can create titles in one line. */
public final class TestTitles 
{
    private static final TitleFactory FACTORY = new TitleFactory();

    private TestTitles() { }

    public static Title movie(int id, String name, int year, int minutes, String... genres) 
    {
        return FACTORY.create(id, new TitleBuilder(TitleType.MOVIE, name)
                .year(year).genres(List.of(genres)).runtimeMinutes(minutes).build());
    }

    public static Title series(int id, String name, int year, int episodes, int minutes, String... genres) 
    {
        return FACTORY.create(id, new TitleBuilder(TitleType.SERIES, name)
                .year(year).genres(List.of(genres)).episodes(episodes).runtimeMinutes(minutes).build());
    }
}