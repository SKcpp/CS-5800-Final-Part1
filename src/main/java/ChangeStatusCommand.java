import java.util.Locale;

public class ChangeStatusCommand extends TitleChangeCommand 
{

    /** The status changes a user can ask for from the menu. */
    public enum Action 
    {
        START, 
        DROP, 
        RESUME;

        public static Action parse(String text) 
        {
            String a = text == null ? "" : text.trim().toUpperCase(Locale.ROOT);
            for (Action action : values()) 
            {
                if (action.name().equals(a))
                {
                    return action;
                }
            }
            throw new IllegalArgumentException("Action must be start, drop or resume");
        }
    }

    private final Action action;

    public ChangeStatusCommand(Title title, Action action) 
    {
        super(title);
        this.action = action;
    }

    @Override
    protected void apply() 
    {
        switch (action) {
            case START -> title.start();
            case DROP -> title.drop();
            case RESUME -> title.resume();
        }
    }

    @Override
    public String description() 
    {
        return action.name().toLowerCase(Locale.ROOT) + " " + title.name();
    }
}
