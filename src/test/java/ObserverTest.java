import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/** The Observer pattern: the event bus notifies every listener; listeners do their own job. */
class ObserverTest 
{

    @Test
    void everyListenerReceivesEveryEventInOrder() 
    {
        EventBus bus = new EventBus();
        List<String> seen = new ArrayList<>();
        bus.subscribe(e -> seen.add("first:" + e.description()));
        bus.subscribe(e -> seen.add("second:" + e.description()));
        bus.publish(new LibraryEvent(LibraryEvent.Type.TITLE_ADDED, null, "add Up"));
        assertEquals(List.of("first:add Up", "second:add Up"), seen);
    }

    @Test
    void autoSaveFlushesTheRepository() 
    {
        int[] flushes = {0};
        InMemoryTitleRepository repo = new InMemoryTitleRepository() 
        {
            @Override
            public void flush() 
            {
                flushes[0]++;
            }
        };
        new AutoSaveListener(repo).onEvent(new LibraryEvent(LibraryEvent.Type.TITLE_RATED, null, "rate Up"));
        assertEquals(1, flushes[0]);
    }

    @Test
    void milestoneAnnouncedAtEveryFifthCompletion() 
    {
        InMemoryTitleRepository repo = new InMemoryTitleRepository();
        List<String> messages = new ArrayList<>();
        MilestoneListener listener = new MilestoneListener(repo, messages::add);
        for (int i = 1; i <= 5; i++) 
        {
            Title t = TestTitles.movie(i, "Movie " + i, 2000 + i, 90);
            repo.save(t);
            t.logProgress(0);
            listener.onEvent(new LibraryEvent(LibraryEvent.Type.PROGRESS_LOGGED, t, "log"));
        }
        assertEquals(List.of("Milestone: 5 titles completed!"), messages);
    }

    @Test
    void milestoneIgnoresOtherEvents() 
    {
        List<String> messages = new ArrayList<>();
        new MilestoneListener(new InMemoryTitleRepository(), messages::add)
                .onEvent(new LibraryEvent(LibraryEvent.Type.CHANGE_UNDONE, null, "undo"));
        assertTrue(messages.isEmpty());
    }
}