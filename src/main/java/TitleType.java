import java.util.Locale;

public enum TitleType 
{
    MOVIE, 
    SERIES;

    /** Parses user input such as "movie" or "Series". */
    public static TitleType parse(String text) 
    {
        String t = text == null ? "" : text.trim().toUpperCase(Locale.ROOT);
        for (TitleType type : values()) 
        {
            if (type.name().equals(t))
            {
                return type;
            }
        }
        throw new IllegalArgumentException("Type must be movie or series");
    }
}
