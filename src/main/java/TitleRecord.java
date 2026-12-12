import java.util.List;

/**
 * The shape of one title in the JSON file. Kept separate from the domain classes so the file
 * format can stay stable while the domain changes (it is the same format v1 wrote, so old
 * library files still load).
 */
public record TitleRecord(int id, String type, String name, int year, List<String> genres,
                          int runtimeMinutes, int totalEpisodes, int episodesWatched,
                          String status, Integer rating)
{

    static TitleRecord from(Title t) 
    {
        return new TitleRecord(t.id(), t.type().name(), t.name(), t.year(), t.genres(), t.runtimeMinutes(),
                t.totalEpisodes(), t.episodesWatched(), t.status().name(), t.rating());
    }

    TitleSpec spec() 
    {
        return new TitleSpec(TitleType.valueOf(type), name, year, genres == null ? List.of() : genres,
                runtimeMinutes, totalEpisodes);
    }

    TitleSnapshot progress() 
    {
        return new TitleSnapshot(WatchStatus.valueOf(status), episodesWatched, rating);
    }
}
