import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Repository pattern: titles survive a save and reload. */
class JsonFileTitleRepositoryTest 
{

    @TempDir
    Path tmp;

    @Test
    void savesAndReloadsTitlesWithProgress() 
    {
        Path file = tmp.resolve("lib.json");
        JsonFileTitleRepository repo = new JsonFileTitleRepository(file, new TitleFactory());
        Title lost = TestTitles.series(2, "Lost", 2004, 10, 45, "Mystery");
        lost.logProgress(3);
        lost.rate(8);
        repo.save(TestTitles.movie(1, "Up", 2009, 96, "Family"));
        repo.save(lost);
        repo.flush();

        JsonFileTitleRepository reloaded = new JsonFileTitleRepository(file, new TitleFactory());
        Title back = reloaded.require(2);
        assertInstanceOf(Series.class, back);
        assertEquals(3, back.episodesWatched());
        assertEquals(WatchStatus.WATCHING, back.status());
        assertEquals(8, back.rating());
        assertEquals(3, reloaded.nextId());
    }

    @Test
    void readsFilesWrittenByVersionOne() throws Exception 
    {
        Path file = tmp.resolve("v1.json");
        Files.writeString(file, """
                [ { "id" : 4, "type" : "MOVIE", "name" : "Dune", "year" : 2021, "genres" : [ "Sci-Fi" ],
                    "runtimeMinutes" : 155, "totalEpisodes" : 0, "episodesWatched" : 0,
                    "status" : "COMPLETED", "rating" : 9 } ]""");
        Title dune = new JsonFileTitleRepository(file, new TitleFactory()).require(4);
        assertEquals(WatchStatus.COMPLETED, dune.status());
        assertEquals(9, dune.rating());
    }

    @Test
    void missingIdGivesClearMessage() 
    {
        InMemoryTitleRepository repo = new InMemoryTitleRepository();
        assertEquals("No title with id 9",
                assertThrows(IllegalArgumentException.class, () -> repo.require(9)).getMessage());
        assertTrue(repo.findAll().isEmpty());
    }
}
