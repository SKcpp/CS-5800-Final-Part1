/** In progress. More progress keeps it here; finishing completes it; it can be dropped. */
final class WatchingState implements WatchState 
{
    static final WatchingState INSTANCE = new WatchingState();

    private WatchingState() { }

    @Override
    public WatchStatus status() 
    {
        return WatchStatus.WATCHING;
    }

    @Override
    public WatchState watch(Title t) 
    {
        return this;
    }

    @Override
    public WatchState finish(Title t) 
    {
        return CompletedState.INSTANCE;
    }

    @Override
    public WatchState drop(Title t) 
    {
        return DroppedState.INSTANCE;
    }
}
