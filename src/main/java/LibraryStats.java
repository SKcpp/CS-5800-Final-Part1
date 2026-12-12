import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;

/** Summary numbers for the library. Each title reports its own minutes watched (Movie and Series differ). */
public record LibraryStats(int total, Map<WatchStatus, Long> byStatus, OptionalDouble averageRating,
                           int minutesWatched) 
{

    public static LibraryStats of(List<Title> titles) 
    {
        Map<WatchStatus, Long> counts = new EnumMap<>(WatchStatus.class);
        for (WatchStatus s : WatchStatus.values())
        {
            counts.put(s, 0L);
        }
        titles.forEach(t -> counts.merge(t.status(), 1L, Long::sum));
        OptionalDouble avg = titles.stream().filter(t -> t.rating() != null).mapToInt(Title::rating).average();
        int minutes = titles.stream().mapToInt(Title::minutesWatched).sum();
        return new LibraryStats(titles.size(), counts, avg, minutes);
    }

    @Override
    public String toString() 
    {
        return "Titles: " + total + " (planned " + byStatus.get(WatchStatus.PLANNED)
                + ", watching " + byStatus.get(WatchStatus.WATCHING)
                + ", completed " + byStatus.get(WatchStatus.COMPLETED)
                + ", dropped " + byStatus.get(WatchStatus.DROPPED) + ")\n"
                + "Average rating: "
                + (averageRating.isPresent() ? String.format(Locale.ROOT, "%.1f", averageRating.getAsDouble()) : "n/a")
                + "\n"
                + "Minutes watched: " + minutesWatched;
    }
}
