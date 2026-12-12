import java.util.List;

public final class Movie extends Title 
{

    public Movie(int id, String name, int year, List<String> genres, int runtimeMinutes) 
    {
        super(id, name, year, genres, runtimeMinutes);
    }

    @Override
    public TitleType type() 
    {
        return TitleType.MOVIE;
    }

    /** Watching a movie finishes it. The episode count is ignored. */
    @Override
    public void logProgress(int episodes) 
    {
        moveTo(state().watch(this).finish(this));
    }

    @Override
    public int sittingsLeft() 
    {
        return 1;
    }

    @Override
    public int minutesWatched() 
    {
        return status() == WatchStatus.COMPLETED ? runtimeMinutes() : 0;
    }
}
