public class AddTitleCommand implements Command 
{

    private final TitleRepository repository;
    private final Title title;

    public AddTitleCommand(TitleRepository repository, Title title) 
    {
        this.repository = repository;
        this.title = title;
    }

    @Override
    public void execute() 
    {
        repository.save(title);
    }

    @Override
    public void undo() 
    {
        repository.delete(title.id());
    }

    @Override
    public String description() 
    {
        return "add " + title.name();
    }
}
