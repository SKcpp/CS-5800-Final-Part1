import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** Planned titles that share the most genres with titles the user rated 8 or higher. Newer titles break ties. */
public class FavoriteGenresStrategy implements RecommendationStrategy 
{

    static final int LOVED_RATING = 8;

    @Override
    public String name() 
    {
        return "favorites";
    }

    @Override
    public List<Title> recommend(List<Title> library, int minutesAvailable) 
    {
        Set<String> lovedGenres = library.stream()
                .filter(t -> t.rating() != null && t.rating() >= LOVED_RATING)
                .flatMap(t -> t.genres().stream())
                .map(g -> g.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        Comparator<Title> mostShared = Comparator.comparingLong(t -> -sharedGenres(t, lovedGenres));
        return library.stream()
                .filter(t -> t.status() == WatchStatus.PLANNED)
                .sorted(mostShared
                        .thenComparing(Comparator.comparingInt(Title::year).reversed())
                        .thenComparingInt(Title::id))
                .toList();
    }

    private static long sharedGenres(Title t, Set<String> loved) 
    {
        return t.genres().stream().filter(g -> loved.contains(g.toLowerCase(Locale.ROOT))).count();
    }
}