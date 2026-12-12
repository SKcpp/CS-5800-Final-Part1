import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

/** The State pattern: which status changes are allowed from each status. */
class WatchStateTest 
{

    @Test
    void plannedCanStartOrDrop() 
    {
        Title a = TestTitles.movie(1, "Up", 2009, 96);
        a.start();
        assertEquals(WatchStatus.WATCHING, a.status());
        Title b = TestTitles.movie(2, "Cars", 2006, 117);
        b.drop();
        assertEquals(WatchStatus.DROPPED, b.status());
    }

    @Test
    void plannedCannotResumeOrBeRated() 
    {
        Title t = TestTitles.movie(1, "Up", 2009, 96);
        assertEquals("Cannot resume Up while it is PLANNED",
                assertThrows(IllegalStateException.class, t::resume).getMessage());
        assertEquals("Start watching Up before rating it",
                assertThrows(IllegalStateException.class, () -> t.rate(7)).getMessage());
    }

    @Test
    void watchingMovieCompletesWhenLogged() 
    {
        Title t = TestTitles.movie(1, "Up", 2009, 96);
        t.logProgress(0);
        assertEquals(WatchStatus.COMPLETED, t.status());
        assertEquals(96, t.minutesWatched());
    }

    @Test
    void seriesStaysWatchingUntilLastEpisode() 
    {
        Title t = TestTitles.series(1, "Lost", 2004, 4, 45);
        t.logProgress(3);
        assertEquals(WatchStatus.WATCHING, t.status());
        assertEquals(1, t.sittingsLeft());
        t.logProgress(5);                       // capped at 4
        assertEquals(WatchStatus.COMPLETED, t.status());
        assertEquals(4, t.episodesWatched());
        assertEquals(180, t.minutesWatched());
    }

    @Test
    void droppedMustBeResumedBeforeMoreProgress() 
    {
        Title t = TestTitles.series(1, "Lost", 2004, 4, 45);
        t.drop();
        assertEquals("Lost is dropped. Resume it first",
                assertThrows(IllegalStateException.class, () -> t.logProgress(1)).getMessage());
        t.resume();
        t.logProgress(1);
        assertEquals(WatchStatus.WATCHING, t.status());
    }

    @Test
    void completedIsFinal() 
    {
        Title t = TestTitles.movie(1, "Up", 2009, 96);
        t.logProgress(0);
        assertThrows(IllegalStateException.class, t::start);
        assertThrows(IllegalStateException.class, t::drop);
        assertEquals("Up is already completed",
                assertThrows(IllegalStateException.class, () -> t.logProgress(0)).getMessage());
        t.rate(10);                              // rating is still allowed
        assertEquals(10, t.rating());
    }

    @Test
    void refusedProgressLeavesSeriesUnchanged() 
    {
        Title t = TestTitles.series(1, "Lost", 2004, 4, 45);
        assertThrows(IllegalArgumentException.class, () -> t.logProgress(0));
        assertEquals(WatchStatus.PLANNED, t.status());
        assertEquals(0, t.episodesWatched());
    }
}
