[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-blue.svg?style=flat&logo=kotlin)](https://kotlinlang.org)

# Advent of Code (Kotlin)

Solutions live in `src/main/kotlin/adventOfCode<year>/DayNN.kt`, inputs in `src/main/resources/inputs/<year>/`.

## Run

```sh
./gradlew -q run                                 # latest day of the latest year
./gradlew -q run --args="2024 19"                # specific year/day
./gradlew -q run --args="2026 1 --test --debug"  # test input + debug output
```

Arguments: `[year] [day] [--test] [--debug] [--help]`

- `--test` — use the test input (`inputs/2026/DayNNTest.txt`; `inputs/testInput.txt` for 2023/2024)
- `--debug` — enable `printDebug` output (2024+)

## Build

```sh
./gradlew build                  # compile, test, ktlint
./gradlew ktlintFormat           # auto-fix style issues
./gradlew jar -x ktlintCheck     # fat jar -> build/libs/AdventOfCode.jar
java -jar build/libs/AdventOfCode.jar 2024 19 --test
```

## New day

Copy `DayXX.kt` to `DayNN.kt`, rename the class to `DayNN` and set `Puzzle(NN)`, add `inputs/<year>/DayNN.txt` (and `DayNNTest.txt`).

## License

Apache 2.0 — see [LICENSE](LICENSE).
