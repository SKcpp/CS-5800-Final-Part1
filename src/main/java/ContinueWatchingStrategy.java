import java.util.Comparator;
import java.util.List;

/** Titles already in progress, closest to being finished first. */
public class ContinueWatchingStrategy implements RecommendationStrategy 
{

    @Override
    public String name() 
    {
        return "continue";
    }

    @Override
    public List<Title> recommend(List<Title> library, int minutesAvailable) 
    {
        return library.stream()
                .filter(t -> t.status() == WatchStatus.WATCHING)
                .sorted(Comparator.comparingInt(Title::sittingsLeft).thenComparingInt(Title::id))
                .toList();
    }
}
