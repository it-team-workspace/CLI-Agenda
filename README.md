# CLI-Agenda
CLI-Agenda is a console application written in Java, which allows you to manage notes, tasks and important events from the terminal. The data is stored in a PostgreSQL database.

## Features

The main menu gives access to three sections. In each one, you choose an option by typing its number.

- **Events**: birthdays, reminders, appointments and other events, with an optional end, location and repetition (daily, weekly, monthly or yearly). You can list all events, the events between two dates or the upcoming ones, search them by title or location, and see the tasks of an event.
- **Tasks**: tasks with a priority and an optional due date, which can belong to an event. You can list them all, or only the pending, completed or overdue ones, filter them by priority or due date range, search them by title, mark them as completed or pending, and delete all the completed ones at once.
- **Notes**: notes with an optional tag, which can belong to a task and can be marked as important. You can list all notes or only the important ones, and search them by tag, keyword or creation date.

Every section also lets you create, show, update and delete its records.

## Requirements

- Java 25
- Maven
- Docker, with Docker Compose

## Getting started

1. Start the database:

   ```bash
   docker compose up -d
   ```

   This starts PostgreSQL 18 on port 5432. The first time, it also runs `bbdd/schema.sql`, which creates the tables. The data is kept in a Docker volume, so it is not lost when the container stops.

2. Run the application:

   ```bash
   mvn compile exec:java
   ```

3. Run the tests (they do not need the database):

   ```bash
   mvn test
   ```

To start again with an empty database, remove the container and its volume with `docker compose down -v`, then run `docker compose up -d` again.

### Database settings

The application reads the connection settings from `src/main/resources/database.properties`. They match the default values in `docker-compose.yml`:

| Setting | Property | Environment variable | Default value |
|---------|----------|----------------------|---------------|
| URL | `db.url` | `DB_URL` | `jdbc:postgresql://localhost:5432/cli_agenda` |
| User | `db.user` | `DB_USER` | `cli_agenda` |
| Password | `db.password` | `DB_PASSWORD` | `cli_agenda` |

An environment variable, when it is set, takes priority over the property. Docker Compose also accepts `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` and `POSTGRES_PORT` to change the database it creates.

## Project structure

```text
src/main/java/com/cliagenda
├── Main.java          Starts the application
├── common
│   ├── cli            Main menu, console input (ConsoleReader) and error messages
│   ├── config         Database connection
│   └── exception      DataAccessException and ValidationException
├── event              Events
├── task               Tasks
└── note               Notes
```

Each feature (`event`, `task`, `note`) has the same packages:

| Package | Contents |
|---------|----------|
| `cli` | The menu and the class that prints the results |
| `dto` | The records that carry the data between the menu and the service |
| `mapper` | The conversions between entities and DTOs |
| `model` | The entity and its enums |
| `repository` | The interface and the JDBC implementation |
| `service` | The interface and the implementation of the use cases |

The tests are in `src/test/java`, with the same packages. Other files:

- `bbdd/schema.sql`: the database schema.
- `docker-compose.yml`: the PostgreSQL container.
- `docs/cli-agenda.puml`: the entity relationship diagram (PlantUML).

## Database

There are three tables: `events`, `tasks` and `notes`.

- A task can belong to an event (`tasks.id_event`), and a note can belong to a task (`notes.id_task`). Both are optional.
- Deleting an event deletes its tasks, and deleting a task deletes its notes (`ON DELETE CASCADE`).
- The event type, the repetition and the priority are PostgreSQL enums.
- `created_at` is set when a row is inserted, and a trigger updates `updated_at` on every `UPDATE`.
- Check constraints make sure that titles are not blank, that an event ends after it starts, and that `recurrence_until` is only set on repeating events.

## Design patterns

The code is organised by feature (`event`, `task`, `note`), and each feature is split into layers. These are the design and architecture patterns used and why:

- **Layered architecture** (`cli` → `service` → `repository` → database). Each layer only talks to the one below: menus read input and print results, services apply the business rules, and repositories run the SQL. A change in one layer (for example, the database) does not affect the others.
- **Repository** (`EventRepository`, `TaskRepository`, `NoteRepository` and their `...Impl` classes). The interface says *what* can be done with the data, and the implementation decides *how* (JDBC and PostgreSQL). Services only know the interface, so they do not depend on SQL and can be tested with a mock repository.
- **Service layer** (the `EventService`, `TaskService` and `NoteService` interfaces and their `...Impl` classes). It holds the use cases of each feature (create, search, update…) and the rules that involve more than one object, such as expanding repeating events. This keeps the menus simple and lets the same logic be reused and tested without the console. As with the repositories, the menus only know the interface, so the implementation can change without touching them.
- **DTO (Data Transfer Object)** (`CreateEventDto`, `UpdateEventDto`, `EventDto`, `EventOccurrenceDto`…). Records that carry the data between the menus and the services. The menus never receive or change the entities directly, and each operation receives only the fields it needs (for example, `CreateEventDto` has no `id`).
- **Mapper (DTO Assembler)** (`EventMapper`, `TaskMapper`, `NoteMapper`). Classes with static methods that convert between entities and DTOs. Keeping these conversions in one place avoids repeating them in every service method.
- **Singleton** (`DatabaseConnection.getInstance()`). The database settings are read only once and the same object is shared by all the repositories.
- **Static factory methods** (`Event.createEvent` / `Event.createFromDatabase`, `Task.createTask` / `Task.fromDatabase`, `Note.createNote` / `Note.createFromDatabase`). The constructor is private and there is one method for each way of creating an object, with a name that explains it. This lets each way apply its own rules: a new event cannot start in the past and a new task cannot be due before today, but the ones loaded from the database can, because they were saved earlier.
- **Dependency injection through the constructor**. Menus receive their services, services receive their repository, and repositories receive the `DatabaseConnection` (their constructor without parameters uses the singleton). Objects do not create their own dependencies: `MainMenu` creates them and connects them (for example, `new TaskServiceImpl(new TaskRepositoryImpl())`), and the tests pass Mockito mocks instead. The events menu also receives the `TaskService`, to show the tasks of an event.

## Other design decisions

These are not design patterns, but good practices used in the code:

- **Self-validating entities** (`Event`, `Task`). The constructor and setters validate every value and throw an exception if it is not valid (`ValidationException` in `Event`, `IllegalArgumentException` in `Task`), so the entity can never be in an invalid state, wherever it is created. `Note` does not validate its values: `NoteServiceImpl` checks the title and the tag.
- **Methods with business meaning in the entities** (`Task.markAsCompleted`, `Note.markAsImportant`, `Event.reschedule`…). Instead of changing fields one by one from outside, the entity offers an action with a clear name. The code reads like what the user does, and the related changes and checks happen together (for example, `reschedule` validates the new dates, the recurrence and its end date at once).
- **Enums with behaviour** (`Recurrence`). Each value knows how to calculate its own dates (`advance`, `repetitionsBetween`), so the service does not need a `switch` on the recurrence type every time.
- **Exception translation** (`DataAccessException`). Repositories catch the checked `SQLException` and throw an unchecked `DataAccessException`, so the upper layers do not depend on JDBC exceptions.
- **Error messages** (`ConsoleMessages.printError`). The menus catch the errors of each option and show them in red, so a wrong value or a missing record does not close the application.

## Console input

The menus read user input through the shared `ConsoleReader` class in `com.cliagenda.common.cli`.

### Sharing the scanner

The `Scanner` is created once in `Main` and passed to the main menu, to every feature menu and to `ConsoleReader`. The menus never close it, so that all of them can share the same `System.in`; closing it would also close `System.in` for the rest of the application. Only `Main` closes it, when the application ends.

### Reading values

- Required values (`readInt`, `readText`, `readDate`, `readDateTime`) are asked for again until the input is valid.
- Optional values (`readOptionalInt`, `readOptionalText`, `readOptionalDate`, `readOptionalDateTime`) return `null` when the user just presses Enter.
- Dates use the format `yyyy-MM-dd`, and dates with time use `yyyy-MM-dd HH:mm`.
- `confirm` accepts `y` or `n`.

### Dates with a limit

Some date methods receive a limit and ask again while the date does not respect it:

- With an `earliest` value (`readDateTime`, `readOptionalDate`, `readDateTimeOrKeep`, `readOptionalDateOrKeep`), the date cannot be earlier than the limit. For example, a new event cannot start in the past, and a new task cannot be due before today.
- With a `lowerBound` value (`readOptionalDateTimeAfter`, `readOptionalDateTimeAfterOrKeep`), the date must be later than the limit. For example, an event must end after it starts.

When updating, the current value is always accepted, even if it is earlier than the limit.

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

## Licence

This project is released under the MIT Licence. See [LICENSE](LICENSE).
