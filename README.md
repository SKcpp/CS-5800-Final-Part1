# CineShelf: a movie and TV library (Part 1, monolith)

CineShelf is a console application for keeping track of the movies and TV series you plan to watch,
are watching, have finished or gave up on. It logs episode progress, rates titles, suggests what
to watch tonight, shows stats, exports reports and can undo any change.

It is a **single deployable** Java 21 application: one jar, one local JSON file, no server.

## Quick start

Requirements: **Java 21+** and **Maven 3.9+**.

```bash
mvn package                       # compiles, runs all tests, builds target/cineshelf.jar
java -jar target/cineshelf.jar    # data is saved to ~/.cineshelf/library.json
java -jar target/cineshelf.jar demo.json   # or use a separate data file
```

Example session:

```
=== CineShelf ===
1) Add title  2) List/search  3) Log progress  4) Change status  5) Rate
6) What should I watch?  7) Stats  8) Export  9) Undo  0) Quit
> 1
Type (movie/series): series
Name: Severance
Year: 2022
Genres (comma separated): Drama, Sci-Fi
Number of episodes: 9
Minutes per episode: 50
Added [1] Severance (2022)
> 3
Title id: 1
Episodes watched now: 3
Severance -> WATCHING (3/9)
```

## Tests

```bash
mvn test
```

| Suite | Where | What it proves |
|---|---|---|
| **Acceptance tests** (11) | `src/test/java/CineShelfAcceptanceTest.java` | Each use case (UC1–UC9, plus persistence and invalid input) works through the real console menu, exactly as a user would type it. The same file passes on v1 and v2. |
| **Unit tests** (40) | `src/test/java/*Test.java` | Each class and pattern on its own: state transitions, undo order, listener notification, strategy ranking, template steps, JSON round trip, facade behaviour. |

## Documentation

| Document | Contents |
|---|---|
| [docs/01-context-and-requirements.md](docs/01-context-and-requirements.md) | Project context, stakeholders, functional and non-functional requirements |
| [docs/02-use-cases.md](docs/02-use-cases.md) | Use case diagram and nine use case descriptions |
| [docs/03-architecture.md](docs/03-architecture.md) | Layered monolith, layer responsibilities, why a monolith, key decisions |
| [docs/04-uml.md](docs/04-uml.md) | Class, state and sequence diagrams |
| [docs/05-design-patterns.md](docs/05-design-patterns.md) | The ten patterns: where they are and why they fit |
| [docs/06-refactoring.md](docs/06-refactoring.md) | Before / after / benefit for each refactoring, with numbers |
| [docs/07-request-flow.md](docs/07-request-flow.md) | How the final code handles one request, step by step |
| [docs/08-ai-prompts.md](docs/08-ai-prompts.md) | Prompts and instructions used with the AI |

## Project layout

All classes are in Java's default package (no `package` statements): every source file sits directly
in `src/main/java/`, and every test in `src/test/java/`. The classes still form the same layers:

| Layer | Classes |
|---|---|
| Entry point | `Main` |
| Console (presentation) | `ConsoleApp`, `TitleFormatter` |
| Application | `LibraryFacade` (Facade), `CineShelfApplication` (wiring), `LibraryStats`, `TitleFilter` |
| Commands + undo | `Command`, `CommandHistory`, `TitleChangeCommand`, `AddTitleCommand`, `LogProgressCommand`, `ChangeStatusCommand`, `RateTitleCommand` |
| Events (Observer) | `EventBus`, `LibraryEvent`, `LibraryListener`, `AutoSaveListener`, `MilestoneListener` |
| Recommendations (Strategy) | `RecommendationStrategy`, `ContinueWatchingStrategy`, `FavoriteGenresStrategy`, `QuickWatchStrategy` |
| Export (Template Method) | `ReportExporter`, `CsvExporter`, `MarkdownExporter` |
| Domain | `Title`, `Movie`, `Series`, `TitleType`, `TitleSpec`, `TitleBuilder`, `TitleFactory`, `TitleSnapshot`, `WatchStatus` |
| Watch states (State + Singleton) | `WatchState`, `PlannedState`, `WatchingState`, `CompletedState`, `DroppedState` |
| Storage | `TitleRepository`, `InMemoryTitleRepository`, `JsonFileTitleRepository`, `TitleRecord` |
