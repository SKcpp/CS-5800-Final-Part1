import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Template Method pattern: the base class fixes the steps, subclasses fill them in. */
class ReportExporterTest 
{

    @TempDir
    Path tmp;

    private final List<Title> titles = List.of(
            TestTitles.movie(1, "Crouching Tiger, Hidden Dragon", 2000, 120, "Action"),
            TestTitles.series(2, "Lost", 2004, 10, 45, "Mystery", "Drama"));

    @Test
    void templateRunsHeaderRowsFooterInOrder() throws Exception 
    {
        ReportExporter recording = new ReportExporter() 
        {
            @Override public String format() 
            {
                return "test"; 
            }

            @Override protected void writeHeader(PrintWriter out) 
            { 
                out.println("H"); 
            }

            @Override protected void writeRow(PrintWriter out, Title t) 
            { 
                out.println("R" + t.id()); 
            }

            @Override protected void writeFooter(PrintWriter out, int count) 
            { 
                out.println("F" + count); 
            }
        };
        Path file = tmp.resolve("x.txt");
        assertEquals(2, recording.export(titles, file));
        assertEquals(List.of("H", "R1", "R2", "F2"), Files.readAllLines(file));
    }

    @Test
    void csvQuotesNamesContainingCommas() throws Exception 
    {
        Path file = tmp.resolve("x.csv");
        new CsvExporter().export(titles, file);
        List<String> lines = Files.readAllLines(file);
        assertEquals("1,MOVIE,\"Crouching Tiger, Hidden Dragon\",2000,PLANNED,,Action", lines.get(1));
        assertEquals("2,SERIES,Lost,2004,PLANNED,,Mystery;Drama", lines.get(2));
    }

    @Test
    void markdownHasTableAndFooter() throws Exception 
    {
        Path file = tmp.resolve("x.md");
        new MarkdownExporter().export(titles, file);
        String text = Files.readString(file);
        assertTrue(text.startsWith("# My CineShelf"));
        assertTrue(text.contains("| 2 | SERIES | Lost | 2004 | PLANNED | - | Mystery, Drama |"));
        assertTrue(text.trim().endsWith("_2 titles_"));
    }
}