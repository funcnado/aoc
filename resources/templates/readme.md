# aoc -- Advent of Code with Clojure

[Advent of Code](https://adventofcode.com) puzzle solutions in Clojure (2015 - {{current-year}}).

## Setup

To automatically download puzzle inputs when generating stubs, set your Advent of Code session cookie and (optionally) a custom `User-Agent`:

```bash
export AOC_SESSION_KEY="<your-session-cookie>"
export AOC_USER_AGENT="github.com/<your-user>/aoc by <your-contact>"
```

Puzzle inputs under `resources/inputs/*.txt` are gitignored to respect Advent of Code's guidelines.

## Commands

* To run a solution: `./bin/solve.sh <year> <day>` (or `clj -M -m aoc.core solve <year> <day>`). Will display error if the day is not solved yet.
* To generate artifacts to solve a new problem: `./bin/gen.sh <year> <day>` (or `clj -M -m aoc.core gen <year> <day>`). Will not over-write if file existed.
* To update the READMEs with latest progress/stars: `./bin/stats.sh` (or `clj -M -m aoc.core update-stats`).
* To benchmark solutions (all, one year, or one day) and update `doc/benchmarks.md`: `./bin/bench.sh [<year> [<day>]]` (or `clj -M -m aoc.core bench [<year> [<day>]]`).
* To run tests: `./bin/test.sh [kaocha-args...]` (or `clj -M:test`).
* To format source files with zprint: `./bin/fmt.sh [--check] [paths...]` (or `clj -M:fmt`).
* I've tried to document important pieces of the code, you can view the documentation in literate programming style with the command `clj -M:marginalia`.

## Progress
### :star: {{stars}}/{{total-stars}} :dart: {{target-stars}} :trophy: {{completed}}/{{total-trophies}} :dart: {{target-trophies}}

Browse solutions: [By Difficulty](doc/difficulty.md) | [By Theme](doc/themes.md) | [By Tag](doc/tags/README.md) | [Benchmarks](doc/benchmarks.md)

{{ table|safe }}
