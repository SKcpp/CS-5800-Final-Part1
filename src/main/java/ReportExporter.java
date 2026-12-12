import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * TEMPLATE METHOD pattern.
 * {@link #export} fixes the steps every report follows: open the file, write a header, write one
 * row per title, write a footer, close the file. Subclasses fill in only the format specific
 * steps. In v1 the CSV and Markdown methods each repeated the whole file-handling loop.
 */

public abstract class ReportExporter {

    /** The template method. Final so every format follows the same steps. */
    public final int export(List<Title> titles, Path path) 
    {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(path))) 
        {
            writeHeader(out);
            for (Title t : titles) 
            {
                writeRow(out, t);
            }
            writeFooter(out, titles.size());
        } 
        catch (IOException e) 
        {
            throw new UncheckedIOException("Could not write " + path, e);
        }
        return titles.size();
    }

    /** Name the user types to pick this format. */
    public abstract String format();

    protected abstract void writeHeader(PrintWriter out);

    protected abstract void writeRow(PrintWriter out, Title title);

    /** Optional hook: most formats need no footer. */
    protected void writeFooter(PrintWriter out, int count) { }
}