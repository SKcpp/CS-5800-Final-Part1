/**
 * STATE pattern.
 * Each watch status is its own object that knows which transitions it allows.
 * Every transition returns the next state. By default a transition is refused; each concrete
 * state overrides only the transitions that are legal from it.
 *
 * <pre>
 *   PLANNED --start/watch--> WATCHING --finish--> COMPLETED
 *      |                        |
 *      +---------drop-----------+--> DROPPED --resume--> WATCHING
 * </pre>
 */
public interface WatchState 
{

    WatchStatus status();

    default WatchState start(Title t) 
    {
        throw refused("start", t);
    }

    default WatchState drop(Title t)
    {
        throw refused("drop", t);
    }

    default WatchState resume(Title t) 
    {
        throw refused("resume", t);
    }

    /** Called when the user logs watching something. Returns the WATCHING state or refuses. */
    WatchState watch(Title t);

    /** Called when the last part has been watched. */
    default WatchState finish(Title t) 
    {
        throw refused("finish", t);
    }

    default void checkCanRate(Title t) 
    {
        // allowed unless a state says otherwise
    }

    default IllegalStateException refused(String action, Title t) 
    {
        return new IllegalStateException("Cannot " + action + " " + t.name() + " while it is " + status());
    }

    /**
     * Maps a saved status name back to its state object.
     * SINGLETON pattern: the states hold no data, so each has a private constructor and exactly one
     * shared {@code INSTANCE}.
     */
    static WatchState of(WatchStatus status) 
    {
        return switch (status) 
        {
            case PLANNED -> PlannedState.INSTANCE;
            case WATCHING -> WatchingState.INSTANCE;
            case COMPLETED -> CompletedState.INSTANCE;
            case DROPPED -> DroppedState.INSTANCE;
        };
    }
}