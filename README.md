# aoc -- Advent of Code with Clojure

[Advent of Code](https://adventofcode.com) puzzle solutions in Clojure (2015 - 2026).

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
* To run tests: `clj -M:test`
* I've tried to document important pieces of the code, you can view the documentation in literate programming style with the command `clj -M:marginalia`.

## Progress
### :star: 0/548 :dart: 548 :trophy: 0/274 :dart: 274

| Day | [2015](src/aoc/year_2015) | [2016](src/aoc/year_2016) | [2017](src/aoc/year_2017) | [2018](src/aoc/year_2018) | [2019](src/aoc/year_2019) | [2020](src/aoc/year_2020) | [2021](src/aoc/year_2021) | [2022](src/aoc/year_2022) | [2023](src/aoc/year_2023) | [2024](src/aoc/year_2024) | [2025](src/aoc/year_2025) | [2026](src/aoc/year_2026) |
|:---:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| :star: | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 1 |   |   |   |   |   |   |   |   |   |   |   |   |
| 2 |   |   |   |   |   |   |   |   |   |   |   |   |
| 3 |   |   |   |   |   |   |   |   |   |   |   |   |
| 4 |   |   |   |   |   |   |   |   |   |   |   |   |
| 5 |   |   |   |   |   |   |   |   |   |   |   |   |
| 6 |   |   |   |   |   |   |   |   |   |   |   |   |
| 7 |   |   |   |   |   |   |   |   |   |   |   |   |
| 8 |   |   |   |   |   |   |   |   |   |   |   |   |
| 9 |   |   |   |   |   |   |   |   |   |   |   |   |
| 10 |   |   |   |   |   |   |   |   |   |   |   |   |
| 11 |   |   |   |   |   |   |   |   |   |   |   |   |
| 12 |   |   |   |   |   |   |   |   |   |   |   |   |
| 13 |   |   |   |   |   |   |   |   |   |   | — | — |
| 14 |   |   |   |   |   |   |   |   |   |   | — | — |
| 15 |   |   |   |   |   |   |   |   |   |   | — | — |
| 16 |   |   |   |   |   |   |   |   |   |   | — | — |
| 17 |   |   |   |   |   |   |   |   |   |   | — | — |
| 18 |   |   |   |   |   |   |   |   |   |   | — | — |
| 19 |   |   |   |   |   |   |   |   |   |   | — | — |
| 20 |   |   |   |   |   |   |   |   |   |   | — | — |
| 21 |   |   |   |   |   |   |   |   |   |   | — | — |
| 22 |   |   |   |   |   |   |   |   |   |   | — | — |
| 23 |   |   |   |   |   |   |   |   |   |   | — | — |
| 24 |   |   |   |   |   |   |   |   |   |   | — | — |
| 25 |   |   |   |   |   |   |   |   |   |   | — | — |
