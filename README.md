# Advent of Code

My solutions, one Gradle project per year (Kotlin).

| Folder | Notes |
| --- | --- |
| `2020`–`2022` | Stand-alone projects |
| `2023`–`2025` | Stand-alone projects, each with its own copy of the helpers |
| `2026` | Uses the shared [`common`](common/README.md) module |
| `common` | Shared utilities: input parsing, grids, graph search, math, daily-challenge runner |

## Starting a year / day

Inside a year folder (see `2026`):

```sh
AOC_SESSION=<your session cookie> ./retrieve_input.zsh 3   # downloads src/main/resources/day3-input.txt
./new_day.zsh 13                                            # scaffolds Day13 + Day13Test + empty resources
```

Days 1–12 for 2026 are already scaffolded. Workflow per day:
1. Paste the example into `src/test/resources/dayN-test-input.txt`.
2. Fill in `DayN.kt`, set the expected values in `DayNTest.kt` and remove `@Disabled`.
3. Point `Main.kt` at the day and run `./gradlew run`.

The session cookie is read from the environment and is never stored in the repo.
