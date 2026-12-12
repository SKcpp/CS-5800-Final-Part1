import java.util.ArrayList;
import java.util.List;

/**
 * OBSERVER pattern (the subject).
 * The facade publishes one event after every successful change. Listeners subscribe without the
 * facade knowing what they do, so saving, milestones or a future activity log are added by
 * registering a listener rather than editing every method that changes data.
 */
public class EventBus 
{

    private final List<LibraryListener> listeners = new ArrayList<>();

    public void subscribe(LibraryListener listener) 
    {
        listeners.add(listener);
    }

    public void publish(LibraryEvent event) 
    {
        for (LibraryListener listener : listeners) 
        {
            listener.onEvent(event);
        }
    }
}
