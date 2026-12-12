import java.util.List;

/**
 * STRATEGY pattern.
 * Each way of answering "what should I watch?" is a separate, interchangeable class.
 * The facade picks one by name at run time. Adding a new mode (e.g. "surprise me") is a new
 * class plus one line of registration; no existing code needs to change.
 */

public interface RecommendationStrategy 
{

    /** Name the user types to choose this strategy. */
    String name();

    /** Returns suitable titles, best first. */
    List<Title> recommend(List<Title> library, int minutesAvailable);
}
