import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Keeps titles in memory and writes them to a JSON file on {@link #flush()}. */
public final class JsonFileTitleRepository extends InMemoryTitleRepository 
{

    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public JsonFileTitleRepository(Path file, TitleFactory factory) 
    {
        this.file = file;
        if (Files.exists(file)) 
        {
            try 
            {
                List<TitleRecord> records = mapper.readValue(file.toFile(), new TypeReference<>() { });
                for (TitleRecord r : records) 
                {
                    save(factory.restore(r.id(), r.spec(), r.progress()));
                }
            } 
            catch (IOException e) 
            {
                throw new UncheckedIOException("Could not read " + file, e);
            }
        }
    }

    @Override
    public void flush() 
    {
        try 
        {
            mapper.writeValue(file.toFile(), findAll().stream().map(TitleRecord::from).toList());
        } 
        catch (IOException e) 
        {
            throw new UncheckedIOException("Could not save " + file, e);
        }
    }
}
