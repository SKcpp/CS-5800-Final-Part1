public class RateTitleCommand extends TitleChangeCommand 
{

    private final int stars;

    public RateTitleCommand(Title title, int stars) 
    {
        super(title);
        this.stars = stars;
    }

    @Override
    protected void apply() 
    {
        title.rate(stars);
    }

    @Override
    public String description() 
    {
        return "rate " + title.name();
    }
}