/**
 * FACTORY pattern.
 * The only place that decides which concrete class (Movie or Series) to instantiate.
 * Titles are created from two sources: new user input ({@link #create}) and the saved file
 * ({@link #restore}). Both go through here, so adding a new kind of title (e.g. a documentary
 * mini-series) means changing one switch instead of hunting for "MOVIE"/"SERIES" strings.
 */
public final class TitleFactory 
{

    public Title create(int id, TitleSpec spec) 
    {
        return switch (spec.type()) 
        {
            case MOVIE -> new Movie(id, spec.name(), spec.year(), spec.genres(), spec.runtimeMinutes());
            case SERIES -> new Series(id, spec.name(), spec.year(), spec.genres(), spec.runtimeMinutes(),
                    spec.totalEpisodes());
        };
    }

    /** Rebuilds a saved title, including its progress, status and rating. */
    public Title restore(int id, TitleSpec spec, TitleSnapshot progress) 
    {
        Title title = create(id, spec);
        title.restore(progress);
        return title;
    }
}
