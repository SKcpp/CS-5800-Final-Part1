/**
 * COMMAND pattern.
 * Every change to the library is an object that knows how to do itself and how to undo itself.
 */
public interface Command 
{

    void execute();

    void undo();

    /** Short text shown after undo, e.g. "rate Inception". */
    String description();
}
