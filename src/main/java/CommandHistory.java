import java.util.ArrayDeque;
import java.util.Deque;

/** Runs commands and remembers the successful ones so they can be undone, newest first. */
public class CommandHistory 
{

    private final Deque<Command> done = new ArrayDeque<>();

    /** Executes the command. It is only recorded if it did not throw, so failed actions cannot be "undone". */
    public void run(Command command) 
    {
        command.execute();
        done.push(command);
    }

    public Command undoLast() 
    {
        if (done.isEmpty())
        {
            throw new IllegalStateException("Nothing to undo");
        }
        Command last = done.pop();
        last.undo();
        return last;
    }

    public int size() 
    {
        return done.size();
    }
}
