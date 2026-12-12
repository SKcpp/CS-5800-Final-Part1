import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

/** Builder validates and cleans input; Factory picks the right subclass. */
class TitleBuilderAndFactoryTest 
{

    private final TitleFactory factory = new TitleFactory();

    @Test
    void builderTrimsNameAndGenresAndDropsBlankGenres() 
    {
        TitleSpec spec = new TitleBuilder(TitleType.MOVIE, "  Arrival ")
                .year(2016).genres(List.of(" Sci-Fi", "", " Drama ")).runtimeMinutes(116).build();
        assertEquals("Arrival", spec.name());
        assertEquals(List.of("Sci-Fi", "Drama"), spec.genres());
    }

    @Test
    void builderRejectsMissingNameBadRuntimeAndEmptySeries() 
    {
        assertEquals("Name is required", assertThrows(IllegalArgumentException.class,
                () -> new TitleBuilder(TitleType.MOVIE, " ").runtimeMinutes(90).build()).getMessage());
        assertEquals("Runtime must be positive", assertThrows(IllegalArgumentException.class,
                () -> new TitleBuilder(TitleType.MOVIE, "Up").build()).getMessage());
        assertEquals("A series needs at least one episode", assertThrows(IllegalArgumentException.class,
                () -> new TitleBuilder(TitleType.SERIES, "Lost").runtimeMinutes(45).build()).getMessage());
    }

    @Test
    void moviesIgnoreAnEpisodeCount() 
    {
        TitleSpec spec = new TitleBuilder(TitleType.MOVIE, "Up").runtimeMinutes(96).episodes(5).build();
        assertEquals(0, spec.totalEpisodes());
    }

    @Test
    void factoryCreatesTheMatchingSubclass() 
    {
        Title movie = factory.create(1, new TitleBuilder(TitleType.MOVIE, "Up").runtimeMinutes(96).build());
        Title series = factory.create(2, new TitleBuilder(TitleType.SERIES, "Lost").episodes(3).runtimeMinutes(45)
                .build());
        assertInstanceOf(Movie.class, movie);
        assertInstanceOf(Series.class, series);
        assertEquals(WatchStatus.PLANNED, series.status());
    }

    @Test
    void factoryRestoresSavedProgress() 
    {
        TitleSpec spec = new TitleBuilder(TitleType.SERIES, "Lost").episodes(10).runtimeMinutes(45).build();
        Title t = factory.restore(7, spec, new TitleSnapshot(WatchStatus.WATCHING, 4, 8));
        assertEquals(7, t.id());
        assertEquals(WatchStatus.WATCHING, t.status());
        assertEquals(4, t.episodesWatched());
        assertEquals(8, t.rating());
    }

    @Test
    void typeParsingAcceptsAnyCaseAndRejectsOthers() 
    {
        assertEquals(TitleType.SERIES, TitleType.parse(" Series "));
        assertThrows(IllegalArgumentException.class, () -> TitleType.parse("podcast"));
    }
}