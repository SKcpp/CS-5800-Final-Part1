/** Finished. No more progress or status changes; it can still be rated. */
final class CompletedState implements WatchState 
{
    static final CompletedState INSTANCE = new CompletedState();

    private CompletedState() { }

    @Override
    public WatchStatus status() 
    {
        return WatchStatus.COMPLETED;
    }

    @Override
    public WatchState watch(Title t) 
    {
        throw new IllegalStateException(t.name() + " is already completed");
    }
}
