/** How titles look on screen. Kept out of the domain so the domain has no display code. */
final class TitleFormatter 
{

    private TitleFormatter() { }

    /** e.g. "[2] Severance (2022) SERIES WATCHING 3/9 eps rated 9/10 | Drama, Sci-Fi" */
    static String line(Title t) 
    {
        StringBuilder sb = new StringBuilder()
                .append('[').append(t.id()).append("] ").append(t.name()).append(" (").append(t.year()).append(") ")
                .append(t.type()).append(' ').append(t.status());
        if (t.type() == TitleType.SERIES) 
        {
            sb.append(' ').append(t.episodesWatched()).append('/').append(t.totalEpisodes()).append(" eps");
        }
        if (t.rating() != null)
        {
            sb.append(" rated ").append(t.rating()).append("/10");
        }
        return sb.append(" | ").append(String.join(", ", t.genres())).toString();
    }

    /** e.g. "Severance -> WATCHING (3/9)" */
    static String progress(Title t) 
    {
        String s = t.name() + " -> " + t.status();
        return t.type() == TitleType.SERIES ? s + " (" + t.episodesWatched() + "/" + t.totalEpisodes() + ")" : s;
    }
}
