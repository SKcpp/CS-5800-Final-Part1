import java.io.PrintWriter;

public class MarkdownExporter extends ReportExporter 
{

    @Override
    public String format() 
    {
        return "md";
    }

    @Override
    protected void writeHeader(PrintWriter out) 
    {
        out.println("# My CineShelf");
        out.println();
        out.println("| ID | Type | Name | Year | Status | Rating | Genres |");
        out.println("|---|---|---|---|---|---|---|");
    }

    @Override
    protected void writeRow(PrintWriter out, Title t) 
    {
        out.println("| " + t.id() + " | " + t.type() + " | " + t.name() + " | " + t.year() + " | " + t.status()
                + " | " + (t.rating() == null ? "-" : t.rating() + "/10") + " | " + String.join(", ", t.genres())
                + " |");
    }

    @Override
    protected void writeFooter(PrintWriter out, int count) 
    {
        out.println();
        out.println("_" + count + " titles_");
    }
}
