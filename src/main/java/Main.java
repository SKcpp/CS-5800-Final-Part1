import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Entry point: java -jar cineshelf.jar [path/to/library.json] */
public final class Main 
{
    private Main() { }

    public static void main(String[] args) throws IOException 
    {
        Path data = args.length > 0
                ? Path.of(args[0])
                : Path.of(System.getProperty("user.home"), ".cineshelf", "library.json");
        if (data.getParent() != null)
        {
            Files.createDirectories(data.getParent());
        }
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), System.out, data);
    }

    /** Runs one session against the given input/output. Also used by the acceptance tests. */
    public static void run(BufferedReader in, PrintStream out, Path dataFile) 
    {
        LibraryFacade library = CineShelfApplication.create(dataFile, out::println);
        new ConsoleApp(in, out, library).run();
    }
}