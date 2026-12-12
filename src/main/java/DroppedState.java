/** Given up on. The only way back is resume. */
final class DroppedState implements WatchState 
{
    static final DroppedState INSTANCE = new DroppedState();

    private DroppedState() { }

    @Override
    public WatchStatus status() 
    {
        return WatchStatus.DROPPED;
    }

    @Override
    public WatchState watch(Title t) 
    {
        throw new IllegalStateException(t.name() + " is dropped. Resume it first");
    }

    @Override
    public WatchState resume(Title t) 
    {
        return WatchingState.INSTANCE;
    }
}
