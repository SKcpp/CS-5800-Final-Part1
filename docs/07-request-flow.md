# 7. How the final code works: request to response

This walks through one complete action, **"log 3 episodes of Severance"**, from the key press to the
printed result. Every change in CineShelf follows the same path. The sequence diagram is in
[04-uml.md §4.4](04-uml.md#44-sequence-log-progress-on-a-series-request-to-response).

## 0. Start-up (`Main` → `CineShelfApplication`)
1. `Main.main` works out the data file path (`~/.cineshelf/library.json` or the first argument).
2. `CineShelfApplication.create` builds the object graph:
   `TitleFactory` → `JsonFileTitleRepository` (loads the file, turning each `TitleRecord` into a
   `Movie` or `Series` through the factory) → `EventBus` with `AutoSaveListener` and
   `MilestoneListener` → `LibraryFacade` with the three strategies and two exporters.
3. `ConsoleApp` is created with the facade and starts its loop.

## 1. Input (`cli.ConsoleApp`)
4. The menu is printed; the user types `3`. `options.get("3")` returns the `logProgress` handler.
5. The handler asks for the id, calls `library.get(2)` to learn it is a series, then asks for the
   episode count (`3`). The console makes no decisions; it only collects input.

## 2. Use case (`app.LibraryFacade.logProgress`)
6. The facade loads the title: `repository.require(2)` (throws "No title with id 2" if missing).
7. It wraps the change in a command: `new LogProgressCommand(series, 3)`.
8. It hands the command to `CommandHistory.run`.

## 3. Command (`command.TitleChangeCommand.execute`)
9. The template takes a **snapshot** of the title (status PLANNED, 0 episodes, no rating).
10. It calls `apply()`, which calls `series.logProgress(3)`.

## 4. Domain rules (`domain.Series` + `domain.state`)
11. `Series.logProgress` asks the current state for permission: `state().watch(this)`.
    `PlannedState.watch` returns `WatchingState`. A `DroppedState` would throw
    "Severance is dropped. Resume it first", and the whole action would stop here with nothing changed.
12. It validates the count, adds 3 episodes (capped at the total) and moves to the returned state,
    or to `finish()` → `CompletedState` if that was the last episode.

## 5. Record and notify
13. Back in `CommandHistory.run`, the command succeeded, so it is pushed on the undo stack.
14. The facade publishes `LibraryEvent(PROGRESS_LOGGED, series, "log progress on Severance")`.
15. `AutoSaveListener` calls `repository.flush()`, which writes every title as a `TitleRecord` to
    `library.json`. `MilestoneListener` checks whether the completed count hit a multiple of five.

## 6. Response
16. The facade returns the title; `ConsoleApp` formats it with `TitleFormatter.progress` and prints
    `Severance -> WATCHING (3/9)`.

## Errors
Domain and validation problems are thrown as `IllegalArgumentException` (bad input) or
`IllegalStateException` (not allowed right now). They pass back through the facade untouched.
Because the command threw, it was never recorded and no event was published, so there is nothing to
save or undo. `ConsoleApp.run` catches them in one place and prints `Error: <message>`.

## The same path for every change

| Menu option | Facade method | Command | Event |
|---|---|---|---|
| 1 Add | `addTitle` | `AddTitleCommand` | `TITLE_ADDED` |
| 3 Log progress | `logProgress` | `LogProgressCommand` | `PROGRESS_LOGGED` |
| 4 Change status | `changeStatus` | `ChangeStatusCommand` | `STATUS_CHANGED` |
| 5 Rate | `rate` | `RateTitleCommand` | `TITLE_RATED` |
| 9 Undo | `undo` | (pops the last command) | `CHANGE_UNDONE` |

Read-only options (2 list, 6 recommend, 7 stats, 8 export) skip commands and events. They read from
the repository and use a filter, strategy, `LibraryStats` or exporter.
