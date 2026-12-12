/**
 * Base for commands that change one existing title. It takes a snapshot before the change and
 * restores it on undo, so subclasses only say what the change is.
 */
public abstract class TitleChangeCommand implements Command 
{

    protected final Title title;
    private TitleSnapshot before;

    protected TitleChangeCommand(Title title) 
    {
        this.title = title;
    }

    @Override
    public final void execute() 
    {
        TitleSnapshot snapshot = title.snapshot();
        apply();                 // may throw: then nothing changed and nothing is recorded
        before = snapshot;
    }

    @Override
    public final void undo() 
    {
        title.restore(before);
    }

    protected abstract void apply();
}
