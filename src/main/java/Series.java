import java.util.List;

public final class Series extends Title 
{
    private final int totalEpisodes;
    private int episodesWatched;

    public Series(int id, String name, int year, List<String> genres, int episodeMinutes, int totalEpisodes) 
    {
        super(id, name, year, genres, episodeMinutes);
        this.totalEpisodes = totalEpisodes;
    }

    @Override
    public TitleType type() 
    {
        return TitleType.SERIES;
    }

    /** Adds watched episodes (capped at the total). Finishing the last episode completes the series. */
    @Override
    public void logProgress(int episodes) 
    {
        WatchState next = state().watch(this);            // refuses if dropped or completed
        if (episodes <= 0)
        {
            throw new IllegalArgumentException("Episodes must be positive");
        }
        episodesWatched = Math.min(totalEpisodes, episodesWatched + episodes);
        moveTo(episodesWatched == totalEpisodes ? next.finish(this) : next);
    }

    @Override
    public int sittingsLeft() 
    {
        return totalEpisodes - episodesWatched;
    }

    @Override
    public int minutesWatched() 
    {
        return episodesWatched * runtimeMinutes();
    }

    @Override
    protected void restoreEpisodes(int episodesWatched) 
    {
        this.episodesWatched = episodesWatched;
    }

    @Override
    public int episodesWatched() 
    {
        return episodesWatched;
    }

    @Override
    public int totalEpisodes() 
    {
        return totalEpisodes;
    }
}
