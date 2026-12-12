import java.util.Comparator;
import java.util.List;

/** Unfinished titles whose next sitting (a movie, or one episode) fits in the time available. Longest first. */
public class QuickWatchStrategy implements RecommendationStrategy 
{

    @Override
    public String name() 
    {
        return "quick";
    }

    @Override
    public List<Title> recommend(List<Title> library, int minutesAvailable) 
    {
        if (minutesAvailable <= 0)
        {
            throw new IllegalArgumentException("Minutes must be positive");
        }
        return library.stream()
                .filter(Title::isOpen)
                .filter(t -> t.runtimeMinutes() <= minutesAvailable)
                .sorted(Comparator.comparingInt(Title::runtimeMinutes).reversed().thenComparingInt(Title::id))
                .toList();
    }
}
