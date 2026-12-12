import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The Strategy pattern: each strategy ranks the same library differently. */
class RecommendationStrategiesTest 
{

    private Title arrival, lost, up, bear, dune;
    private List<Title> library;

    @BeforeEach
    void setUp() 
    {
        arrival = TestTitles.movie(1, "Arrival", 2016, 116, "Sci-Fi", "Drama");
        lost = TestTitles.series(2, "Lost", 2004, 10, 45, "Mystery", "Drama");
        up = TestTitles.movie(3, "Up", 2009, 96, "Family");
        bear = TestTitles.series(4, "The Bear", 2022, 8, 30, "Comedy", "Drama");
        dune = TestTitles.movie(5, "Dune", 2021, 155, "Sci-Fi");
        library = List.of(arrival, lost, up, bear, dune);
    }

    private static List<String> names(List<Title> titles) 
    {
        return titles.stream().map(Title::name).toList();
    }

    @Test
    void continueWatchingPutsClosestToFinishFirst() 
    {
        lost.logProgress(2);      // 8 left
        bear.logProgress(7);      // 1 left
        assertEquals(List.of("The Bear", "Lost"), names(new ContinueWatchingStrategy().recommend(library, 0)));
    }

    @Test
    void favoritesPreferGenresOfHighlyRatedTitles() 
    {
        arrival.logProgress(0);
        arrival.rate(9);          // loves Sci-Fi and Drama
        // Lost: Drama (1), The Bear: Drama (1), Dune: Sci-Fi (1), Up: none (0). Ties: newest first.
        assertEquals(List.of("The Bear", "Dune", "Lost", "Up"),
                names(new FavoriteGenresStrategy().recommend(library, 0)));
    }

    @Test
    void favoritesIgnoreLowRatings() 
    {
        arrival.logProgress(0);
        arrival.rate(5);
        // nothing loved -> newest planned first
        assertEquals("The Bear", new FavoriteGenresStrategy().recommend(library, 0).get(0).name());
    }

    @Test
    void quickWatchOnlyReturnsWhatFitsLongestFirst() 
    {
        assertEquals(List.of("Up", "Lost", "The Bear"), names(new QuickWatchStrategy().recommend(library, 100)));
        assertThrows(IllegalArgumentException.class, () -> new QuickWatchStrategy().recommend(library, 0));
    }

    @Test
    void quickWatchSkipsFinishedAndDroppedTitles() 
    {
        up.logProgress(0);
        lost.drop();
        assertEquals(List.of("The Bear"), names(new QuickWatchStrategy().recommend(library, 100)));
    }
}