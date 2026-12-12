public class LogProgressCommand extends TitleChangeCommand 
{

    private final int episodes;

    public LogProgressCommand(Title title, int episodes) 
    {
        super(title);
        this.episodes = episodes;
    }

    @Override
    protected void apply() 
    {
        title.logProgress(episodes);
    }

    @Override
    public String description() 
    {
        return "log progress on " + title.name();
    }
}
