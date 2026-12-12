# 5. Design patterns

CineShelf uses **ten** patterns from the course list, three more than the seven required. Each entry gives the
pattern, where it is in the code, the problem it solves here, and why it fits better than the
obvious alternative. The class comments in the code also name the pattern (search for the
pattern name in capitals, e.g. `STATE pattern`).

| # | Pattern | Type | Main classes |
|---|---|---|---|
| 1 | Builder | Creational | `TitleBuilder`, `TitleSpec` |
| 2 | Factory | Creational | `TitleFactory` |
| 3 | State | Behavioral | `WatchState` + 4 state classes |
| 4 | Command | Behavioral | `Command`, `CommandHistory`, `TitleChangeCommand` and 4 concrete commands |
| 5 | Observer | Behavioral | `EventBus`, `LibraryListener`, `AutoSaveListener`, `MilestoneListener` |
| 6 | Strategy | Behavioral | `RecommendationStrategy` + 3 strategies |
| 7 | Template Method | Behavioral | `ReportExporter`, `CsvExporter`, `MarkdownExporter` (also `TitleChangeCommand`) |
| 8 | Facade | Structural | `LibraryFacade` |
| 9 | Memento | Behavioral | `TitleSnapshot`, `Title.snapshot()` / `restore()`, kept by `TitleChangeCommand` |
| 10 | Singleton | Creational | `PlannedState.INSTANCE`, `WatchingState.INSTANCE`, `CompletedState.INSTANCE`, `DroppedState.INSTANCE` |

---

### 1. Builder: `TitleBuilder`
- **Where:** `src/main/java/TitleBuilder.java`, used in `ConsoleApp.addTitle()` and in the tests (`TestTitles`).
- **Problem:** A title has two required values and several optional or type-specific ones. v1 used a 10-argument constructor `new Title(id, type, name, year, genres, runtime, totalEpisodes, episodesWatched, status, rating)`. It is easy to swap two `int`s (runtime vs episodes) without the compiler noticing.
- **Why it fits:** Each value is named at the call site (`.episodes(9).runtimeMinutes(50)`), and all validation happens once in `build()`. The result is an immutable `TitleSpec`, so a half-built title can never reach the rest of the system.

### 2. Factory: `TitleFactory`
- **Where:** `TitleFactory.java`; called by `LibraryFacade.addTitle()` (new titles) and `JsonFileTitleRepository` (loading saved titles).
- **Problem:** Choosing between `Movie` and `Series` must happen in two places, user input and loading from disk. In v1 the string checks `type.equals("SERIES")` appeared 9 times across two classes.
- **Why it fits:** One method decides which subclass to create. A new kind of title is one new `case`; callers just ask for "a title from this spec".

### 3. State: `WatchState`
- **Where:** `WatchState.java` (interface) and `PlannedState`, `WatchingState`, `CompletedState`, `DroppedState`. `Title.start/drop/resume/rate` and `Movie/Series.logProgress` delegate to the current state.
- **Problem:** Which actions are allowed depends on the status (you cannot rate something you have not started, cannot log episodes of a dropped show, and so on). In v1 these were ten `if (status == …)` checks spread across four service methods.
- **Why it fits:** Each status is a class that lists only its legal transitions, and everything else is refused by a default method. The full set of rules is visible in four short files and matches the state diagram in [04-uml.md](04-uml.md). The states hold no data, so each is a single shared instance.

### 4. Command
- **Where:** `Command.java`, `CommandHistory`, `AddTitleCommand`, `TitleChangeCommand` and its subclasses `LogProgressCommand`, `ChangeStatusCommand`, `RateTitleCommand`. Undo uses the Memento (pattern 9).
- **Problem:** Undo. v1 deep-copied the **entire library** before every change and kept a parallel stack of description strings, so memory use grew with library size × number of changes.
- **Why it fits:** Each change is an object that can `execute()` and `undo()` itself and describe itself. `TitleChangeCommand` snapshots only the one title it changes (status, episodes, rating) before applying the change. `CommandHistory.run` records a command only if it succeeded, so failed actions cannot be undone by mistake.

### 5. Observer: `EventBus` and listeners
- **Where:** `EventBus.java` (subject), `LibraryListener` (observer interface), `AutoSaveListener`, `MilestoneListener`; subscriptions are set up in `CineShelfApplication`.
- **Problem:** After every change the library must be saved (and now also checked for milestones). In v1 `save()` was called by hand in five places. A sixth method that forgot to call it would silently lose data.
- **Why it fits:** The facade publishes one event per successful change and does not know who is listening. Saving, milestones or a future activity log are added by registering a listener, without editing the business methods (open/closed principle).

### 6. Strategy: `RecommendationStrategy`
- **Where:** `RecommendationStrategy.java`, `ContinueWatchingStrategy`, `FavoriteGenresStrategy`, `QuickWatchStrategy`. The facade keeps them in a map keyed by `name()`.
- **Problem:** "What should I watch?" has several unrelated algorithms. v1 had one 40-line `switch` on a mode string inside the god class.
- **Why it fits:** Each algorithm is a separate class with the same signature, testable on its own (see `RecommendationStrategiesTest`). The error message listing the valid modes is generated from the registered strategies, so it cannot fall out of date.

### 7. Template Method: `ReportExporter`
- **Where:** `ReportExporter.export()` is the final template method; `CsvExporter` and `MarkdownExporter` implement `writeHeader` and `writeRow` and optionally override the `writeFooter` hook. `TitleChangeCommand.execute()` uses the same idea (snapshot → `apply()` → remember).
- **Problem:** Every report follows the same steps (open the file, header, one row per title, footer, close, handle errors). v1 copied that loop and the try/catch into two methods.
- **Why it fits:** The steps and error handling are written once and cannot be changed by subclasses, because the method is `final`. A new format (HTML, JSON) only fills in the parts that differ.

### 8. Facade: `LibraryFacade`
- **Where:** `LibraryFacade.java`, used by `ConsoleApp`.
- **Problem:** Behind the menu there are now about 35 classes. The UI should not need to know that logging progress means "find the title, wrap the change in a command, run it through history, publish an event".
- **Why it fits:** The facade offers one simple method per use case and hides the subsystem. The console shrinks to input and output only, and a future GUI or REST front end would call the same nine methods.

### 9. Memento: `TitleSnapshot`
- **Where:** `TitleSnapshot.java` is the memento. `Title` is the **originator**: `snapshot()` creates one and `restore()` puts it back. `TitleChangeCommand` is the **caretaker**: it stores the snapshot taken before `apply()` and hands it back on `undo()`.
- **Problem:** To undo a change, the old status, episode count and rating are needed. They are private to `Title`, and v1 got around that by deep-copying the whole library through public setters.
- **Why it fits:** The title saves and restores its own state, so no other class reads or sets its private fields (encapsulation is kept). The caretaker only holds the snapshot; it never looks inside. Each undo step stores three values instead of a copy of the library.

### 10. Singleton: the watch-state objects
- **Where:** `PlannedState`, `WatchingState`, `CompletedState`, `DroppedState`. Each has a `private` constructor and one `static final INSTANCE`; `WatchState.of(status)` returns it.
- **Problem:** Every title holds a current state object. Creating a new state object on every transition would make thousands of identical objects.
- **Why it fits:** The state objects hold no data (the data lives in `Title`), so one shared instance per state is safe and thread-safe. This is the classic pairing of State with Singleton. Singleton is used only here; see below for why the repository is not one.

## How the patterns were chosen

We started from the **problems in v1**, not from a list of patterns. Each pattern was adopted only
where it removed a concrete smell (duplicated type checks, scattered status rules, wasteful undo,
forgotten saves, a growing switch statement, duplicated I/O loops, a UI tangled with logic). The
mapping from smell to pattern is in [06-refactoring.md](06-refactoring.md). Patterns we considered
but rejected:

- **Singleton** for the repository: it holds data, so a global instance would hide dependencies and
  make tests share state. Constructor injection does the same job openly. (Singleton is used only for
  the stateless State objects, pattern 10.)
- **Decorator** for caching or logging the repository: there is no slow storage to cache in a local
  app, so it would be a pattern without a problem.