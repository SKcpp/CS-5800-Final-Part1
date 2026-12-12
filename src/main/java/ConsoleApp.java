import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The text menu. Each option is a small method registered in a map. 
 * The console only collects input and prints results; every decision is made
 * behind the {@link LibraryFacade}.
 */
public class ConsoleApp 
{

    private final BufferedReader in;
    private final PrintStream out;
    private final LibraryFacade library;
    private final Map<String, Runnable> options = new LinkedHashMap<>();

    public ConsoleApp(BufferedReader in, PrintStream out, LibraryFacade library) 
    {
        this.in = in;
        this.out = out;
        this.library = library;
        options.put("1", this::addTitle);
        options.put("2", this::listTitles);
        options.put("3", this::logProgress);
        options.put("4", this::changeStatus);
        options.put("5", this::rate);
        options.put("6", this::recommend);
        options.put("7", () -> out.println(library.stats()));
        options.put("8", this::export);
        options.put("9", () -> out.println("Undid: " + library.undo()));
    }

    public void run() 
    {
        while (true) 
        {
            printMenu();
            try 
            {
                String choice = ask("> ").trim();
                if (choice.equals("0")) 
                {
                    break;
                }
                options.getOrDefault(choice, () -> out.println("Unknown option")).run();
            } 
            catch (IllegalArgumentException | IllegalStateException e) 
            {
                out.println("Error: " + e.getMessage());
            } 
            catch (EndOfInput e) 
            {
                out.println();
                break;
            }
        }
        out.println("Bye!");
    }

    private void printMenu() 
    {
        out.println();
        out.println("=== CineShelf ===");
        out.println("1) Add title  2) List/search  3) Log progress  4) Change status  5) Rate");
        out.println("6) What should I watch?  7) Stats  8) Export  9) Undo  0) Quit");
    }

    // ----- one method per menu option

    private void addTitle() 
    {
        String typeText = ask("Type (movie/series): ");
        String name = ask("Name: ");
        int year = number(ask("Year: "));
        List<String> genres = Arrays.asList(ask("Genres (comma separated): ").split(","));
        boolean series = typeText.trim().equalsIgnoreCase("series");
        int episodes = series ? number(ask("Number of episodes: ")) : 0;
        int runtime = number(ask(series ? "Minutes per episode: " : "Runtime in minutes: "));

        TitleType type = TitleType.parse(typeText);
        Title t = library.addTitle(new TitleBuilder(type, name)
                .year(year).genres(genres).episodes(episodes).runtimeMinutes(runtime).build());
        out.println("Added [" + t.id() + "] " + t.name() + " (" + t.year() + ")");
    }

    private void listTitles() 
    {
        List<Title> found = library.search(ask("Filter (blank = all, genre:x, status:x, text:x): "));
        if (found.isEmpty())
        {
            out.println("(no titles)");
        }
        found.forEach(t -> out.println(TitleFormatter.line(t)));
    }

    private void logProgress() 
    {
        Title t = library.get(number(ask("Title id: ")));
        int episodes = t.type() == TitleType.SERIES ? number(ask("Episodes watched now: ")) : 0;
        out.println(TitleFormatter.progress(library.logProgress(t.id(), episodes)));
    }

    private void changeStatus() 
    {
        int id = number(ask("Title id: "));
        String action = ask("Action (start/drop/resume): ");
        out.println(TitleFormatter.progress(library.changeStatus(id, action)));
    }

    private void rate() 
    {
        int id = number(ask("Title id: "));
        int stars = number(ask("Rating (1-10): "));
        Title t = library.rate(id, stars);
        out.println("Rated " + t.name() + " " + t.rating() + "/10");
    }

    private void recommend() 
    {
        String mode = ask("Mode (continue/favorites/quick): ");
        int minutes = mode.trim().equalsIgnoreCase("quick") ? number(ask("Minutes available: ")) : 0;
        List<Title> picks = library.recommend(mode, minutes);
        if (picks.isEmpty()) 
        {
            out.println("No suggestions right now.");
            return;
        }
        out.println("Try:");
        picks.forEach(t -> out.println("  - " + TitleFormatter.line(t)));
    }

    private void export() 
    {
        String format = ask("Format (csv/md): ");
        Path path = Path.of(ask("File path: ").trim());
        out.println("Exported " + library.export(format, path) + " titles to " + path);
    }

    // ----- input helpers

    private String ask(String prompt) 
    {
        out.print(prompt);
        try 
        {
            String line = in.readLine();
            if (line == null)
            {
                throw new EndOfInput();
            }
            return line;
        } 
        catch (IOException e) 
        {
            throw new UncheckedIOException(e);
        }
    }

    private static int number(String s) 
    {
        try 
        {
            return Integer.parseInt(s.trim());
        } 
        catch (NumberFormatException e) 
        {
            throw new IllegalArgumentException("Please enter a number");
        }
    }

    /** Thrown when the input stream ends (Ctrl+D, or the end of a scripted test). */
    private static final class EndOfInput extends RuntimeException { }
}