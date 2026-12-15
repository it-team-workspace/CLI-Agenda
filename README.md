# CLI-Agenda
CLI-Agenda is a console application written in Java, which allows you to manage notes, tasks and important events from the terminal.

## Design patterns

The code is organised by feature (`event`, `task`, `note`), and each feature is split into layers. These are the design and architecture patterns used and why:

- **Layered architecture** (`cli` → `service` → `repository` → database). Each layer only talks to the one below: menus read input and print results, services apply the business rules, and repositories run the SQL. A change in one layer (for example, the database) does not affect the others. Events and notes do not have their menu (`cli`) yet.
- **Repository** (`EventRepository`, `TaskRepository`, `NoteRepository` and their `...Impl` classes). The interface says *what* can be done with the data, and the implementation decides *how* (JDBC and PostgreSQL). Services only know the interface, so they do not depend on SQL and can be tested with a mock repository.
- **Service layer** (the `EventService`, `TaskService` and `NoteService` interfaces and their `...Impl` classes). It holds the use cases of each feature (create, search, update…) and the rules that involve more than one object, such as expanding repeating events. This keeps the menus simple and lets the same logic be reused and tested without the console. As with the repositories, the menus only know the interface, so the implementation can change without touching them.
- **DTO (Data Transfer Object)** (`CreateEventDto`, `UpdateEventDto`, `EventDto`, `EventOccurrenceDto`…). Records that carry the data between the menus and the services. The menus never receive or change the entities directly, and each operation receives only the fields it needs (for example, `CreateEventDto` has no `id`).
- **Mapper (DTO Assembler)** (`EventMapper`, `TaskMapper`, `NoteMapper`). Classes with static methods that convert between entities and DTOs. Keeping these conversions in one place avoids repeating them in every service method.
- **Singleton** (`DatabaseConnection.getInstance()`). The database settings are read only once and the same object is shared by all the repositories.
- **Static factory methods** (`Event.createEvent` / `Event.createFromDatabase`, `Task.createTask` / `Task.fromDatabase`, `Note.createNote` / `Note.createFromDatabase`). The constructor is private and there is one method for each way of creating an object, with a name that explains it. This lets each way apply its own rules: a new event cannot start in the past and a new task cannot be due before today, but the ones loaded from the database can, because they were saved earlier.
- **Dependency injection through the constructor**. Services receive their repository, and repositories receive the `DatabaseConnection` (in events and tasks, the constructor without parameters uses the singleton). Objects do not create their own dependencies: `MainMenu` creates them and connects them (for example, `new TaskServiceImpl(new TaskRepositoryImpl())`), and the tests pass Mockito mocks instead.

## Other design decisions

These are not design patterns, but good practices used in the code:

- **Self-validating entities** (`Event`, `Task`). The constructor and setters validate every value and throw an exception if it is not valid (`ValidationException` in `Event`, `IllegalArgumentException` in `Task`), so the entity can never be in an invalid state, wherever it is created. `Note` does not validate its values: `NoteServiceImpl` checks the title and the tag.
- **Methods with business meaning in the entities** (`Task.markAsCompleted`, `Note.markAsImportant`, `Event.reschedule`…). Instead of changing fields one by one from outside, the entity offers an action with a clear name. The code reads like what the user does, and the related changes and checks happen together (for example, `reschedule` validates the new dates, the recurrence and its end date at once).
- **Enums with behaviour** (`Recurrence`). Each value knows how to calculate its own dates (`advance`, `repetitionsBetween`), so the service does not need a `switch` on the recurrence type every time.
- **Exception translation** (`DataAccessException`). Repositories catch the checked `SQLException` and throw an unchecked `DataAccessException`, so the upper layers do not depend on JDBC exceptions.

## Console input

The menus read user input through the shared `ConsoleReader` class in `com.cliagenda.common.cli`.

### Sharing the scanner

The `Scanner` is created once in `Main` and passed to the main menu, to every feature menu and to `ConsoleReader`. The menus never close it, so that all of them can share the same `System.in`; closing it would also close `System.in` for the rest of the application. Only `Main` closes it, when the application ends.

### Reading values

- Required values (`readInt`, `readText`, `readDate`) are asked for again until the input is valid.
- Optional values (`readOptionalInt`, `readOptionalText`, `readOptionalDate`) return `null` when the user just presses Enter.
- Dates use the format `yyyy-MM-dd`.
- `confirm` accepts `y`/`yes` or `n`/`no`.

### Choosing from a list

`readOption`, `readOptionalOption` and `readOptionOrKeep` receive an array with the text of each option. The options are listed numbered from 1, the user types the number, and the method returns the position of the chosen option in the array (starting at 0). For example, with an enum:

```java
int index = reader.readOption("Priority", labels);
Priority priority = Priority.values()[index];
```

- `readOptionalOption` returns `-1` when the user presses Enter.
- `readOptionOrKeep` receives the position of the current option and returns it when the user presses Enter.

### Updating values

When updating an existing record, the `...OrKeep` methods show the current value in brackets:

- Pressing Enter keeps the current value.
- For optional fields, typing `-` (`ConsoleReader.CLEAR_VALUE`) clears the value.
- Any other input is validated, and the user is asked again if it is not valid.

## Events

### Repeating events

An event can repeat daily, weekly, monthly or yearly (`Recurrence`). A repeating event is stored as a single row in the database: `starts_at` is the date of the first occurrence, and `recurrence_until` is the last day it can repeat (inclusive; `NULL` means it repeats forever). The dates of the other occurrences are calculated when they are listed.

`Recurrence` calculates those dates:

- `advance(start, repetitions)` returns the date of the occurrence that comes the given number of repetitions after `start`. For example, `WEEKLY.advance(1 Dec, 2)` returns 15 Dec. With `NONE` it always returns `start`.
- `repetitionsBetween(start, end)` returns how many whole repetitions fit between `start` and `end`. It returns 0 for `NONE`, or when `end` is before `start`.

### Listing occurrences

`EventService.findBetween(from, to)` returns the occurrences between both dates, inclusive. `findUpcoming(days)` returns the occurrences from now until the given number of days ahead. In both, repeating events are expanded: each occurrence is returned as an `EventOccurrenceDto`, which holds the event as stored (`event`) and the dates of that occurrence (`startsAt`, `endsAt`).

How the occurrences are calculated:

1. `EventRepository.findCandidatesBetween` only pre-filters in SQL the events that may have an occurrence in the range: those that start before the end of the range and, in addition, end after its start (non-repeating events) or keep repeating until its start (repeating events). The service then expands the repeating events and keeps only the occurrences inside the range.
2. To avoid iterating from the first occurrence (for example, a yearly birthday that started in 1990), the service uses `repetitionsBetween` to jump straight to the first occurrence that may still be running when the range starts. An occurrence that starts before `from` minus the event's duration has already ended before the range, so the service starts from the occurrence at that moment, or just before.
3. Every occurrence is always calculated from the first start date, never from the previous occurrence. That way, an event repeating monthly on day 31 falls on 28/29 February and goes back to 31 March.

### Saving events

`EventRepositoryImpl` uses the same method (`setEventFields`) to set the parameters 1 to 8 of both the `INSERT` and the `UPDATE`, since both statements take the same fields in the same order. The `UPDATE` then adds the event id as parameter 9.

After updating an event, `EventServiceImpl.update` reads it again from the database to return the `updated_at` value, which is set by a database trigger.
