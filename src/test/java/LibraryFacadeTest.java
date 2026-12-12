import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The Facade: each use case runs a command, records it for undo and publishes one event. */
class LibraryFacadeTest 
{

    private final List<LibraryEvent> events = new ArrayList<>();
    private LibraryFacade facade;

    @BeforeEach
    void setUp() 
    {
        EventBus bus = new EventBus();
        bus.subscribe(events::add);
        facade = new LibraryFacade(new InMemoryTitleRepository(), new TitleFactory(), bus,
                List.of(new QuickWatchStrategy()), List.of(new CsvExporter()));
        for (int i = 1; i <= 4; i++) 
        {
            facade.addTitle(new TitleBuilder(TitleType.MOVIE, "Short " + i).runtimeMinutes(80 + i).build());
        }
        events.clear();
    }

    @Test
    void successfulChangePublishesOneEvent() 
    {
        Title t = facade.logProgress(1, 0);
        assertEquals(WatchStatus.COMPLETED, t.status());
        assertEquals(1, events.size());
        assertEquals(LibraryEvent.Type.PROGRESS_LOGGED, events.get(0).type());
    }

    @Test
    void failedChangePublishesNothingAndCannotBeUndone() 
    {
        assertThrows(IllegalStateException.class, () -> facade.rate(1, 8));
        assertTrue(events.isEmpty());
        facade.undo();                       // undoes the last *add*, not the failed rating
        assertEquals(3, facade.search("").size());
    }

    @Test
    void undoPublishesAnEvent() 
    {
        facade.changeStatus(2, "drop");
        assertEquals("drop Short 2", facade.undo());
        assertEquals(LibraryEvent.Type.CHANGE_UNDONE, events.get(events.size() - 1).type());
        assertEquals(WatchStatus.PLANNED, facade.get(2).status());
    }

    @Test
    void recommendationsAreLimitedToThree() 
    {
        assertEquals(3, facade.recommend("quick", 120).size());
    }

    @Test
    void unknownStrategyOrFormatListsTheRegisteredOptions() 
    {
        assertEquals("Mode must be quick",
                assertThrows(IllegalArgumentException.class, () -> facade.recommend("random", 0)).getMessage());
        assertEquals("Format must be csv",
                assertThrows(IllegalArgumentException.class, () -> facade.export("pdf", Path.of("x"))).getMessage());
    }

    @Test
    void searchFiltersAndRejectsUnknownFilters() 
    {
        assertEquals(1, facade.search("text:short 3").size());
        assertThrows(IllegalArgumentException.class, () -> facade.search("year:2020"));
    }

    @Test
    void statsSummariseTheLibrary() 
    {
        facade.logProgress(1, 0);
        facade.rate(1, 7);
        LibraryStats stats = facade.stats();
        assertEquals(4, stats.total());
        assertEquals(81, stats.minutesWatched());
        assertEquals(7.0, stats.averageRating().getAsDouble());
    }
}