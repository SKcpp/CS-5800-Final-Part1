import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/** The Command pattern: each change can be undone, newest first. */
class CommandHistoryTest 
{

    private final CommandHistory history = new CommandHistory();

    @Test
    void undoesInReverseOrder() 
    {
        Title t = TestTitles.series(1, "Lost", 2004, 10, 45);
        history.run(new LogProgressCommand(t, 2));
        history.run(new RateTitleCommand(t, 8));

        assertEquals("rate Lost", history.undoLast().description());
        assertNull(t.rating());
        assertEquals(2, t.episodesWatched());

        assertEquals("log progress on Lost", history.undoLast().description());
        assertEquals(0, t.episodesWatched());
        assertEquals(WatchStatus.PLANNED, t.status());
    }

    @Test
    void failedCommandIsNotRecorded() 
    {
        Title t = TestTitles.movie(1, "Up", 2009, 96);
        assertThrows(IllegalStateException.class, () -> history.run(new RateTitleCommand(t, 8)));
        assertEquals(0, history.size());
        assertEquals("Nothing to undo", assertThrows(IllegalStateException.class, history::undoLast).getMessage());
    }

    @Test
    void addTitleUndoRemovesIt() 
    {
        InMemoryTitleRepository repo = new InMemoryTitleRepository();
        history.run(new AddTitleCommand(repo, TestTitles.movie(1, "Up", 2009, 96)));
        assertTrue(repo.findById(1).isPresent());
        history.undoLast();
        assertTrue(repo.findById(1).isEmpty());
    }

    @Test
    void statusChangeUndoRestoresPreviousStatus() 
    {
        Title t = TestTitles.movie(1, "Up", 2009, 96);
        history.run(new ChangeStatusCommand(t, ChangeStatusCommand.Action.DROP));
        assertEquals("drop Up", history.undoLast().description());
        assertEquals(WatchStatus.PLANNED, t.status());
    }

    @Test
    void actionParsing() 
    {
        assertEquals(ChangeStatusCommand.Action.RESUME, ChangeStatusCommand.Action.parse(" Resume"));
        assertEquals("Action must be start, drop or resume", assertThrows(IllegalArgumentException.class,
                () -> ChangeStatusCommand.Action.parse("pause")).getMessage());
    }
}