# CLI-Agenda
CLI-Agenda is a console application written in Java, which allows you to manage notes, tasks and important events from the terminal.

## Console input

Every feature menu (tasks, notes and events) reads user input through the shared `ConsoleReader` class in `com.cliagenda.common.cli`.

### Sharing the scanner

The `Scanner` is created once by the main menu and passed to every feature menu and to `ConsoleReader`. It is never closed by them, so that all menus can share the same `System.in`; closing it would also close `System.in` for the rest of the application.

### Reading values

- Required values (`readInt`, `readText`, `readDate`) are asked for again until the input is valid.
- Optional values (`readOptionalInt`, `readOptionalText`, `readOptionalDate`) return `null` when the user just presses Enter.
- Dates use the format `yyyy-MM-dd`.
- `confirm` accepts `y`/`yes` or `n`/`no`.

### Choosing from an enum

`readOption`, `readOptionalOption` and `readOptionOrKeep` work with any enum. They receive the enum values and a function that returns the label shown for each one, for example:

```java
reader.readOption("Priority", Priority.values(), Priority::getLabel);
```

The options are listed numbered from 1, and the user can choose one by its number, its constant name or its label (case-insensitive).

- `readOptionalOption` returns `null` when the user presses Enter.
- `readOptionOrKeep` keeps the current value when the user presses Enter.

### Updating values

When updating an existing record, the `...OrKeep` methods show the current value in brackets:

- Pressing Enter keeps the current value.
- For optional fields, typing `-` (`ConsoleReader.CLEAR_VALUE`) clears the value.
- Any other input is validated, and the user is asked again if it is not valid.
