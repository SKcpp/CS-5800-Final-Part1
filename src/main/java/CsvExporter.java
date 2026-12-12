import java.io.PrintWriter;

public class CsvExporter extends ReportExporter 
{

    @Override
    public String format() 
    {
        return "csv";
    }

    @Override
    protected void writeHeader(PrintWriter out) 
    {
        out.println("id,type,name,year,status,rating,genres");
    }

    @Override
    protected void writeRow(PrintWriter out, Title t) 
    {
        out.println(t.id() + "," + t.type() + "," + escape(t.name()) + "," + t.year() + "," + t.status() + ","
                + (t.rating() == null ? "" : t.rating()) + "," + escape(String.join(";", t.genres())));
    }

    static String escape(String s) 
    {
        return s.contains(",") || s.contains("\"") ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
}
