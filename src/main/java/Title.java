import java.util.List;

/**
 * A movie or series in the library. Common data and behaviour live here; the differences
 * (how progress is logged, how much has been watched) are in {@link Movie} and {@link Series}.
 * The current watch status is a {@link WatchState} object, which decides which changes are allowed.
 */

public abstract class Title 
{
    private final int id;
    private final String name;
    private final int year;
    private final List<String> genres;
    private final int runtimeMinutes;
    private WatchState state = WatchState.of(WatchStatus.PLANNED);
    private Integer rating;

    protected Title(int id, String name, int year, List<String> genres, int runtimeMinutes) 
    {
        this.id = id;
        this.name = name;
        this.year = year;
        this.genres = List.copyOf(genres);
        this.runtimeMinutes = runtimeMinutes;
    }

    public abstract TitleType type();

    /** Records that the user watched something: the whole movie, or a number of episodes. */
    public abstract void logProgress(int episodes);

    /** How many sittings are left: 1 for a movie, remaining episodes for a series. */
    public abstract int sittingsLeft();

    public abstract int minutesWatched();

    // ----- status changes: each asks the current State object, which returns the next state or refuses

    public void start() 
    {
        state = state.start(this);
    }

    public void drop() 
    {
        state = state.drop(this);
    }

    public void resume() 
    {
        state = state.resume(this);
    }

    public void rate(int stars) 
    {
        if (stars < 1 || stars > 10) throw new IllegalArgumentException("Rating must be 1-10");
        state.checkCanRate(this);
        this.rating = stars;
    }

    /** Used by subclasses when progress is logged. */
    protected final void moveTo(WatchState next) 
    {
        this.state = next;
    }

    protected final WatchState state() 
    {
        return state;
    }

    // ----- undo support

    public TitleSnapshot snapshot() 
    {
        return new TitleSnapshot(status(), episodesWatched(), rating);
    }

    public void restore(TitleSnapshot snapshot) 
    {
        this.state = WatchState.of(snapshot.status());
        this.rating = snapshot.rating();
        restoreEpisodes(snapshot.episodesWatched());
    }

    protected void restoreEpisodes(int episodesWatched) { }

    // ----- read-only accessors

    public int id() 
    { 
        return id; 
    }

    public String name() 
    { 
        return name; 
    }

    public int year() 
    { 
        return year; 
    }

    public List<String> genres() 
    { 
        return genres; 
    }

    public int runtimeMinutes() 
    { 
        return runtimeMinutes; 
    }

    public WatchStatus status() 
    { 
        return state.status(); 
    }

    public Integer rating() 
    { 
        return rating; 
    }

    public boolean isOpen() 
    { 
        return status() == WatchStatus.PLANNED || status() == WatchStatus.WATCHING; 
    }

    public int episodesWatched() 
    { 
        return 0; 
    }

    public int totalEpisodes() 
    { 
        return 0; 
    }

    public boolean hasGenre(String genre) 
    {
        return genres.stream().anyMatch(g -> g.equalsIgnoreCase(genre.trim()));
    }
}