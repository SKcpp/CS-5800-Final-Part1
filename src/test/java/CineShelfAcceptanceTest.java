import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Acceptance tests: each test drives the real application through its console menu, exactly as a
 * user would type it, and checks what the user would see. They test behaviour, not classes, so the
 * same file passes the code.
 */

class CineShelfAcceptanceTest 
{

    @TempDir
    Path tmp;

    private Path dataFile() 
    {
        return tmp.resolve("library.json");
    }

    /** Runs one session with the given typed lines and returns everything printed. */
    private String session(List<String> typedLines) 
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new StringReader(String.join("\n", typedLines) + "\n"));
        Main.run(in, out, dataFile());
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static List<String> lines(String... l) 
    {
        return new ArrayList<>(Arrays.asList(l));
    }

    /** Typed lines that add five titles: ids 1..5. */
    private static List<String> seed() 
    {
        return lines(
                "1", "movie", "Inception", "2010", "Sci-Fi, Thriller", "148",
                "1", "series", "Severance", "2022", "Drama, Sci-Fi", "9", "50",
                "1", "movie", "Paddington 2", "2017", "Comedy, Family", "104",
                "1", "movie", "Dune", "2021", "Sci-Fi, Adventure", "155",
                "1", "series", "The Bear", "2022", "Comedy, Drama", "8", "30");
    }

    private static List<String> plus(List<String> first, String... more) 
    {
        List<String> all = new ArrayList<>(first);
        all.addAll(Arrays.asList(more));
        return all;
    }

    @Test
    @DisplayName("UC1 Add titles: a user adds a movie and a series and sees them in the library")
    void addAndListTitles() 
    {
        String out = session(plus(seed(), "2", ""));
        assertTrue(out.contains("Added [1] Inception (2010)"));
        assertTrue(out.contains("Added [5] The Bear (2022)"));
        assertTrue(out.contains("[1] Inception (2010) MOVIE PLANNED | Sci-Fi, Thriller"));
        assertTrue(out.contains("[2] Severance (2022) SERIES PLANNED 0/9 eps | Drama, Sci-Fi"));
    }

    @Test
    @DisplayName("UC1 Add titles: invalid input is rejected with a clear message")
    void invalidTitleIsRejected() 
    {
        String out = session(lines("1", "podcast", "Serial", "2014", "True crime", "45",
                "1", "movie", "Bad Year", "abc", "9", "wrong menu option"));
        assertTrue(out.contains("Error: Type must be movie or series"));
        assertTrue(out.contains("Error: Please enter a number"));
        assertTrue(out.contains("Unknown option"));
    }

    @Test
    @DisplayName("UC2 Log progress: episodes move a series to WATCHING, then COMPLETED; a movie completes")
    void logProgress() 
    {
        String out = session(plus(seed(),
                "3", "2", "3",      // 3 episodes of Severance
                "3", "2", "10",     // the rest (capped at 9)
                "3", "1"));         // watch Inception
        assertTrue(out.contains("Severance -> WATCHING (3/9)"));
        assertTrue(out.contains("Severance -> COMPLETED (9/9)"));
        assertTrue(out.contains("Inception -> COMPLETED"));
    }

    @Test
    @DisplayName("UC3 Change status: drop and resume follow the watch-status rules")
    void statusRules() 
    {
        String out = session(plus(seed(),
                "4", "2", "drop",
                "3", "2", "1",           // cannot log a dropped show
                "4", "2", "resume",
                "4", "2", "start",       // already watching
                "4", "9", "start"));     // unknown id
        assertTrue(out.contains("Severance -> DROPPED (0/9)"));
        assertTrue(out.contains("Error: Severance is dropped. Resume it first"));
        assertTrue(out.contains("Severance -> WATCHING (0/9)"));
        assertTrue(out.contains("Error: Cannot start Severance while it is WATCHING"));
        assertTrue(out.contains("Error: No title with id 9"));
    }

    @Test
    @DisplayName("UC4 Rate: only titles you have started can be rated, from 1 to 10")
    void rating() 
    {
        String out = session(plus(seed(),
                "5", "1", "9",           // not started yet
                "3", "1",
                "5", "1", "11",
                "5", "1", "9",
                "2", "text:incep"));
        assertTrue(out.contains("Error: Start watching Inception before rating it"));
        assertTrue(out.contains("Error: Rating must be 1-10"));
        assertTrue(out.contains("Rated Inception 9/10"));
        assertTrue(out.contains("[1] Inception (2010) MOVIE COMPLETED rated 9/10 | Sci-Fi, Thriller"));
    }

    @Test
    @DisplayName("UC5 Search: filter by genre, status and text")
    void search() 
    {
        String[] answers = afterEach(session(plus(seed(),
                "3", "1",
                "2", "genre:comedy",
                "2", "status:completed",
                "2", "text:zzz")), "Filter (");
        assertTrue(answers[1].contains("[3] Paddington 2 (2017) MOVIE PLANNED | Comedy, Family"));
        assertTrue(answers[1].contains("[5] The Bear (2022) SERIES PLANNED 0/8 eps | Comedy, Drama"));
        assertFalse(answers[1].contains("Inception"));
        assertTrue(answers[2].contains("[1] Inception (2010) MOVIE COMPLETED | Sci-Fi, Thriller"));
        assertFalse(answers[2].contains("Severance"));
        assertTrue(answers[3].contains("(no titles)"));
    }

    @Test
    @DisplayName("UC6 Recommend: continue-watching, favorites and quick-watch suggestions")
    void recommendations() 
    {
        String[] answers = afterEach(session(plus(seed(),
                "3", "1", "5", "1", "9",       // loved Inception (Sci-Fi, Thriller)
                "3", "2", "3",                 // Severance 3/9
                "3", "5", "7",                 // The Bear 7/8
                "6", "continue",
                "6", "favorites",
                "6", "quick", "60")), "Mode (");
        String cont = answers[1];
        assertTrue(cont.indexOf("The Bear") < cont.indexOf("Severance"), "closest to finishing comes first");
        String fav = answers[2];
        assertTrue(fav.indexOf("Dune") > 0 && fav.indexOf("Dune") < fav.indexOf("Paddington"),
                "planned titles sharing a genre with a loved title come first");
        assertFalse(fav.contains("Severance"), "titles already being watched are not suggested");
        String quick = answers[3];
        assertTrue(quick.indexOf("Severance") > 0 && quick.indexOf("Severance") < quick.indexOf("The Bear"));
        assertFalse(quick.contains("Dune"), "only titles that fit in 60 minutes");
    }

    @Test
    @DisplayName("UC7 Stats: counts per status, average rating and minutes watched")
    void stats() 
    {
        String out = session(plus(seed(),
                "3", "1", "5", "1", "9",
                "3", "2", "3",
                "3", "5", "7",
                "7"));
        assertTrue(out.contains("Titles: 5 (planned 2, watching 2, completed 1, dropped 0)"));
        assertTrue(out.contains("Average rating: 9.0"));
        assertTrue(out.contains("Minutes watched: 508"));   // 148 + 3*50 + 7*30
    }

    @Test
    @DisplayName("UC8 Export: the library is written as CSV or as a Markdown table")
    void export() throws Exception 
    {
        Path csv = tmp.resolve("shelf.csv");
        Path md = tmp.resolve("shelf.md");
        String out = session(plus(seed(), "8", "csv", csv.toString(), "8", "md", md.toString()));
        assertTrue(out.contains("Exported 5 titles to " + csv));
        List<String> csvLines = Files.readAllLines(csv);
        assertEquals("id,type,name,year,status,rating,genres", csvLines.get(0));
        assertEquals("2,SERIES,Severance,2022,PLANNED,,Drama;Sci-Fi", csvLines.get(2));
        String table = Files.readString(md);
        assertTrue(table.contains("| 1 | MOVIE | Inception | 2010 | PLANNED | - | Sci-Fi, Thriller |"));
    }

    @Test
    @DisplayName("UC9 Undo: the last change is reverted, one step at a time")
    void undo() 
    {
        String out = session(plus(seed(),
                "3", "2", "3",
                "9",
                "2", "text:sever",
                "9", "9", "9", "9", "9",
                "9"));
        assertTrue(out.contains("Undid: log progress on Severance"));
        assertTrue(out.contains("[2] Severance (2022) SERIES PLANNED 0/9 eps"));
        assertTrue(out.contains("Undid: add Inception"));
        assertTrue(out.contains("Error: Nothing to undo"));
    }

    @Test
    @DisplayName("Persistence: the library is still there when the app is started again")
    void persistence() 
    {
        session(plus(seed(), "3", "2", "4", "0"));
        String second = session(lines("2", ""));
        assertTrue(second.contains("[2] Severance (2022) SERIES WATCHING 4/9 eps"));
        assertFalse(second.contains("Error"));
    }

    /** Splits the transcript at each prompt; element i holds what was printed after the i-th prompt. */
    private static String[] afterEach(String transcript, String prompt) 
    {
        String[] parts = transcript.split(java.util.regex.Pattern.quote(prompt));
        for (int i = 1; i < parts.length; i++) 
        {
            int menu = parts[i].indexOf("=== CineShelf");
            if (menu >= 0)
            {
                parts[i] = parts[i].substring(0, menu);
            }
        }
        return parts;
    }
}