/**
 * MEMENTO pattern.
 * The changeable part of a title at one moment: status, episodes watched and rating.
 * Originator: {@link Title} ({@code snapshot()} / {@code restore()}).
 * Caretaker: {@code TitleChangeCommand}, which keeps the snapshot taken before a change and hands it
 * back on undo without ever looking inside. Title's private fields stay private.
 */

public record TitleSnapshot(WatchStatus status, int episodesWatched, Integer rating) { }
