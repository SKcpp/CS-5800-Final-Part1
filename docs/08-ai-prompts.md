# 8. AI-assisted development: prompts and instructions

**Tool:** Claude (Anthropic), model Claude Opus 5.5, in the Claude app with a code workspace.
**Role of the AI:** wrote the code, tests and documents from the prompts below.
**Role of the student:** set the goals and constraints, reviewed every file, ran the app and tests,
and is responsible for the code 

## 8.1 Prompts given to the AI

These are the actual messages sent to the AI, in order.

> **Prompt 1:** *(uploaded the assignment brief `CS_2026_Final.docx` and code with no other text)*

> **Prompt 2:** "can you show the code and each file"

(The AI built a browsable page of every source file; no code changed.)

> **Prompt 4:** "The patterns we learned in class are: Builder, Singleton, Factory, Prototype, Abstract
> Factory, Adapter, Bridge, Decorator, Facade, Flyweight, Composite, Proxy, Chain of Responsibility,
> Command, Interpreter, Iterator, Mediator, Memento, Observer, State, Strategy, Template, and Visitor"

(The AI mapped the documented patterns to this list, so only listed patterns are counted.)

> **Prompt 5:** "get rid of the package for all code"; then, asked to clarify, chose "Remove all package lines".

(Every Java file now uses the default package, directly in `src/main/java` or `src/test/java`; this was
applied to both tagged versions.)

## 8.2 Stage instructions the AI worked from

From Prompt 2 the AI broke the work into stages. The instructions for each stage are written out
below so the process can be repeated or reviewed.

**Stage A: design**
> Design a single-user, offline Java 21 console application for tracking movies and TV series
> (watchlist, progress, ratings, recommendations, stats, export, undo). It must be one deployable
> jar with local JSON storage. List the use cases and requirements first.

**Stage B: refactor
> Refactor v1 without changing behaviour: the acceptance tests must pass unchanged. Remove each
> design smell with a design pattern where it genuinely fits: type codes → subclasses + Builder +
> Factory; scattered status checks → State; whole-library undo → Command with snapshots; manual
> save calls → Observer; recommendation switch → Strategy; duplicated export loops → Template
> Method; UI talking to everything → Facade; storage mixed into logic → Repository. Use constructor
> injection with one composition root. Add unit tests for each pattern. Keep the JSON format
> compatible with v1 files.
