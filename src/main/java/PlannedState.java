/** On the watchlist, not started. Can be started (or watched directly), or dropped. Cannot be rated yet. */
final class PlannedState implements WatchState 
{
    static final PlannedState INSTANCE = new PlannedState();

    private PlannedState() { }

    @Override
    public WatchStatus status() 
    {
        return WatchStatus.PLANNED;
    }

    @Override
    public WatchState start(Title t) 
    {
        return WatchingState.INSTANCE;
    }

    @Override
    public WatchState watch(Title t) 
    {
        return WatchingState.INSTANCE;
    }

    @Override
    public WatchState drop(Title t) 
    {
        return DroppedState.INSTANCE;
    }

    @Override
    public void checkCanRate(Title t) 
    {
        throw new IllegalStateException("Start watching " + t.name() + " before rating it");
    }
}
