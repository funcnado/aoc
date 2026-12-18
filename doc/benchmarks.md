# Benchmarks

[Home](/README.md) | [By Difficulty](/doc/difficulty.md) | [By Theme](/doc/themes.md) | [By Tag](/doc/tags/README.md)

_Measured on Linux amd64 · OpenJDK 64-Bit Server VM 25.0.5.1 · Clojure 1.12.2 · 20 CPUs · Updated 2026-12-18 (pre-loaded inputs; Criterium for < 50 ms, warmed sampling for slower puzzles)_

## Summary (126/128 solutions — total 59.20 s)

| Vibe | Tier | Range | Solutions |
|:---:|:---|:---|---:|
| :zap: | Instant | < 10 ms | 74 |
| :rocket: | Fast | 10–50 ms | 23 |
| :runner: | Brisk | 50–500 ms | 16 |
| :walking: | Moderate | 500–1000 ms | 7 |
| :turtle: | Slow | 1–2 s | 2 |
| :snail: | Glacial | 2 s+ | 4 |

## Top 10 Slowest

| # | Year | Day | Problem | Theme | Time | Vibe | Links | Tags |
|---:|:---:|:---:|:---|:---:|---:|:---:|:---:|:---|
| 1 | [2016](/src/aoc/year_2016/) | 14 | [One-Time Pad](http://www.adventofcode.com/2016/day/14) | [:lock:](/doc/themes.md#security) | 22.02 s | :snail: | [day_14.clj](/src/aoc/year_2016/day_14.clj) | [hashing](/doc/tags/hashing.md), [md5](/doc/tags/md5.md), [memoization](/doc/tags/memoization.md), [slow](/doc/tags/slow.md) |
| 2 | [2016](/src/aoc/year_2016/) | 05 | [How About a Nice Game of Chess?](http://www.adventofcode.com/2016/day/5) | [:lock:](/doc/themes.md#security) | 14.47 s | :snail: | [day_05.clj](/src/aoc/year_2016/day_05.clj) | [hashing](/doc/tags/hashing.md), [md5](/doc/tags/md5.md), [slow](/doc/tags/slow.md) |
| 3 | [2016](/src/aoc/year_2016/) | 18 | [Like a Rogue](http://www.adventofcode.com/2016/day/18) | [:game_die:](/doc/themes.md#games) | 9.79 s | :snail: | [day_18.clj](/src/aoc/year_2016/day_18.clj) | [needs-improvement](/doc/tags/needs-improvement.md), [partition](/doc/tags/partition.md), [slow](/doc/tags/slow.md) |
| 4 | [2015](/src/aoc/year_2015/) | 11 | [Corporate Policy](http://www.adventofcode.com/2015/day/11) | [:lock:](/doc/themes.md#security) | 2.17 s | :snail: | [day_11.clj](/src/aoc/year_2015/day_11.clj) | [sequence](/doc/tags/sequence.md), [slow](/doc/tags/slow.md), [string](/doc/tags/string.md) |
| 5 | [2017](/src/aoc/year_2017/) | 25 | [The Halting Problem](http://www.adventofcode.com/2017/day/25) | [:computer:](/doc/themes.md#computers) | 1.52 s | :turtle: | [day_25.clj](/src/aoc/year_2017/day_25.clj) | [parsing](/doc/tags/parsing.md), [slow](/doc/tags/slow.md), [state-machine](/doc/tags/state-machine.md) |
| 6 | [2021](/src/aoc/year_2021/) | 25 | [Sea Cucumber](http://www.adventofcode.com/2021/day/25) | [:ocean:](/doc/themes.md#submarine) | 1.07 s | :turtle: | [day_25.clj](/src/aoc/year_2021/day_25.clj) | [simulation](/doc/tags/simulation.md), [slow](/doc/tags/slow.md) |
| 7 | [2015](/src/aoc/year_2015/) | 04 | [The Ideal Stocking Stuffer](http://www.adventofcode.com/2015/day/4) | [:lock:](/doc/themes.md#security) | 871.30 ms | :walking: | [day_04.clj](/src/aoc/year_2015/day_04.clj) | [hashing](/doc/tags/hashing.md), [md5](/doc/tags/md5.md), [slow](/doc/tags/slow.md) |
| 8 | [2025](/src/aoc/year_2025/) | 08 | [Playground](http://www.adventofcode.com/2025/day/8) | [:game_die:](/doc/themes.md#games) | 828.41 ms | :walking: | [day_08.clj](/src/aoc/year_2025/day_08.clj) | [graph](/doc/tags/graph.md), [jaal](/doc/tags/jaal.md), [kruskal](/doc/tags/kruskal.md), [union-find](/doc/tags/union-find.md) |
| 9 | [2025](/src/aoc/year_2025/) | 09 | [Movie Theater](http://www.adventofcode.com/2025/day/9) | [:game_die:](/doc/themes.md#games) | 815.04 ms | :walking: | [day_09.clj](/src/aoc/year_2025/day_09.clj) | [geometry](/doc/tags/geometry.md), [polygon](/doc/tags/polygon.md) |
| 10 | [2024](/src/aoc/year_2024/) | 06 | [Guard Gallivant](http://www.adventofcode.com/2024/day/6) | [:santa:](/doc/themes.md#north-pole) | 728.04 ms | :walking: | [day_06.clj](/src/aoc/year_2024/day_06.clj) | [grid](/doc/tags/grid.md), [traversal](/doc/tags/traversal.md) |

[2015 (13)](#y2015) | [2016 (14)](#y2016) | [2017 (11)](#y2017) | [2018 (6)](#y2018) | [2019 (4)](#y2019) | [2020 (12)](#y2020) | [2021 (11)](#y2021) | [2022 (11)](#y2022) | [2023 (10)](#y2023) | [2024 (12)](#y2024) | [2025 (12)](#y2025) | [2026 (12)](#y2026)

<a id="y2015"></a>
## 2015 (13 solutions — 4.11 s)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Not Quite Lisp](http://www.adventofcode.com/2015/day/1) | [:santa:](/doc/themes.md#north-pole) | 1.13 ms | :zap: | [day_01.clj](/src/aoc/year_2015/day_01.clj) |
| 02 | [I Was Told There Would Be No Math](http://www.adventofcode.com/2015/day/2) | [:package:](/doc/themes.md#logistics) | 1.01 ms | :zap: | [day_02.clj](/src/aoc/year_2015/day_02.clj) |
| 03 | [Perfectly Spherical Houses in a Vacuum](http://www.adventofcode.com/2015/day/3) | [:compass:](/doc/themes.md#travel) | 1.88 ms | :zap: | [day_03.clj](/src/aoc/year_2015/day_03.clj) |
| 04 | [The Ideal Stocking Stuffer](http://www.adventofcode.com/2015/day/4) | [:lock:](/doc/themes.md#security) | 871.30 ms | :walking: | [day_04.clj](/src/aoc/year_2015/day_04.clj) |
| 05 | [Doesn't He Have Intern-Elves For This?](http://www.adventofcode.com/2015/day/5) | [:santa:](/doc/themes.md#north-pole) | 9.46 ms | :zap: | [day_05.clj](/src/aoc/year_2015/day_05.clj) |
| 06 | [Probably a Fire Hazard](http://www.adventofcode.com/2015/day/6) | [:santa:](/doc/themes.md#north-pole) | 157.64 ms | :runner: | [day_06.clj](/src/aoc/year_2015/day_06.clj) |
| 07 | [Some Assembly Required](http://www.adventofcode.com/2015/day/7) | [:computer:](/doc/themes.md#computers) | 0.838 ms | :zap: | [day_07.clj](/src/aoc/year_2015/day_07.clj) |
| 08 | [Matchsticks](http://www.adventofcode.com/2015/day/8) | [:computer:](/doc/themes.md#computers) | 1.00 ms | :zap: | [day_08.clj](/src/aoc/year_2015/day_08.clj) |
| 09 | [All in a Single Night](http://www.adventofcode.com/2015/day/9) | [:compass:](/doc/themes.md#travel) | 122.15 ms | :runner: | [day_09.clj](/src/aoc/year_2015/day_09.clj) |
| 10 | [Elves Look, Elves Say](http://www.adventofcode.com/2015/day/10) | [:game_die:](/doc/themes.md#games) | 692.28 ms | :walking: | [day_10.clj](/src/aoc/year_2015/day_10.clj) |
| 11 | [Corporate Policy](http://www.adventofcode.com/2015/day/11) | [:lock:](/doc/themes.md#security) | 2.17 s | :snail: | [day_11.clj](/src/aoc/year_2015/day_11.clj) |
| 12 | [JSAbacusFramework.io](http://www.adventofcode.com/2015/day/12) | [:computer:](/doc/themes.md#computers) | 3.76 ms | :zap: | [day_12.clj](/src/aoc/year_2015/day_12.clj) |
| 25 | [Let It Snow](http://www.adventofcode.com/2015/day/25) | [:lock:](/doc/themes.md#security) | 72.93 ms | :runner: | [day_25.clj](/src/aoc/year_2015/day_25.clj) |

<a id="y2016"></a>
## 2016 (14 solutions — 46.37 s)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [No Time for a Taxicab](http://www.adventofcode.com/2016/day/1) | [:compass:](/doc/themes.md#travel) | 0.313 ms | :zap: | [day_01.clj](/src/aoc/year_2016/day_01.clj) |
| 02 | [Bathroom Security](http://www.adventofcode.com/2016/day/2) | [:lock:](/doc/themes.md#security) | 0.228 ms | :zap: | [day_02.clj](/src/aoc/year_2016/day_02.clj) |
| 03 | [Squares With Three Sides](http://www.adventofcode.com/2016/day/3) | [:package:](/doc/themes.md#logistics) | 2.40 ms | :zap: | [day_03.clj](/src/aoc/year_2016/day_03.clj) |
| 04 | [Security Through Obscurity](http://www.adventofcode.com/2016/day/4) | [:lock:](/doc/themes.md#security) | 10.08 ms | :rocket: | [day_04.clj](/src/aoc/year_2016/day_04.clj) |
| 05 | [How About a Nice Game of Chess?](http://www.adventofcode.com/2016/day/5) | [:lock:](/doc/themes.md#security) | 14.47 s | :snail: | [day_05.clj](/src/aoc/year_2016/day_05.clj) |
| 06 | [Signals and Noise](http://www.adventofcode.com/2016/day/6) | [:satellite:](/doc/themes.md#communications) | 0.547 ms | :zap: | [day_06.clj](/src/aoc/year_2016/day_06.clj) |
| 07 | [Internet Protocol Version 7](http://www.adventofcode.com/2016/day/7) | [:satellite:](/doc/themes.md#communications) | 58.39 ms | :runner: | [day_07.clj](/src/aoc/year_2016/day_07.clj) |
| 08 | [Two-Factor Authentication](http://www.adventofcode.com/2016/day/8) | [:lock:](/doc/themes.md#security) | 10.92 ms | :rocket: | [day_08.clj](/src/aoc/year_2016/day_08.clj) |
| 09 | [Explosives in Cyberspace](http://www.adventofcode.com/2016/day/9) | [:computer:](/doc/themes.md#computers) | 10.28 ms | :rocket: | [day_09.clj](/src/aoc/year_2016/day_09.clj) |
| 10 | [Balance Bots](http://www.adventofcode.com/2016/day/10) | [:package:](/doc/themes.md#logistics) | 0.810 ms | :zap: | [day_10.clj](/src/aoc/year_2016/day_10.clj) |
| 14 | [One-Time Pad](http://www.adventofcode.com/2016/day/14) | [:lock:](/doc/themes.md#security) | 22.02 s | :snail: | [day_14.clj](/src/aoc/year_2016/day_14.clj) |
| 18 | [Like a Rogue](http://www.adventofcode.com/2016/day/18) | [:game_die:](/doc/themes.md#games) | 9.79 s | :snail: | [day_18.clj](/src/aoc/year_2016/day_18.clj) |
| 19 | [An Elephant Named Joseph](http://www.adventofcode.com/2016/day/19) | [:game_die:](/doc/themes.md#games) | 0.006 ms | :zap: | [day_19.clj](/src/aoc/year_2016/day_19.clj) |
| 25 | [Clock Signal](http://www.adventofcode.com/2016/day/25) | [:satellite:](/doc/themes.md#communications) | 0.133 ms | :zap: | [day_25.clj](/src/aoc/year_2016/day_25.clj) |

<a id="y2017"></a>
## 2017 (11 solutions — 1.69 s)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Inverse Captcha](http://www.adventofcode.com/2017/day/1) | [:lock:](/doc/themes.md#security) | 0.661 ms | :zap: | [day_01.clj](/src/aoc/year_2017/day_01.clj) |
| 02 | [Corruption Checksum](http://www.adventofcode.com/2017/day/2) | [:computer:](/doc/themes.md#computers) | 0.110 ms | :zap: | [day_02.clj](/src/aoc/year_2017/day_02.clj) |
| 03 | [Spiral Memory](http://www.adventofcode.com/2017/day/3) | [:computer:](/doc/themes.md#computers) | 47.66 ms | :rocket: | [day_03.clj](/src/aoc/year_2017/day_03.clj) |
| 04 | [High-Entropy Passphrases](http://www.adventofcode.com/2017/day/4) | [:lock:](/doc/themes.md#security) | 2.67 ms | :zap: | [day_04.clj](/src/aoc/year_2017/day_04.clj) |
| 05 | [A Maze of Twisty Trampolines, All Alike](http://www.adventofcode.com/2017/day/5) | [:computer:](/doc/themes.md#computers) | 76.64 ms | :runner: | [day_05.clj](/src/aoc/year_2017/day_05.clj) |
| 06 | [Memory Reallocation](http://www.adventofcode.com/2017/day/6) | [:computer:](/doc/themes.md#computers) | 17.08 ms | :rocket: | [day_06.clj](/src/aoc/year_2017/day_06.clj) |
| 07 | [Recursive Circus](http://www.adventofcode.com/2017/day/7) | [:computer:](/doc/themes.md#computers) | 2.84 ms | :zap: | [day_07.clj](/src/aoc/year_2017/day_07.clj) |
| 08 | [I Heard You Like Registers](http://www.adventofcode.com/2017/day/8) | [:computer:](/doc/themes.md#computers) | 3.60 ms | :zap: | [day_08.clj](/src/aoc/year_2017/day_08.clj) |
| 09 | [Stream Processing](http://www.adventofcode.com/2017/day/9) | [:computer:](/doc/themes.md#computers) | 1.37 ms | :zap: | [day_09.clj](/src/aoc/year_2017/day_09.clj) |
| 10 | [Knot Hash](http://www.adventofcode.com/2017/day/10) | [:lock:](/doc/themes.md#security) | 12.96 ms | :rocket: | [day_10.clj](/src/aoc/year_2017/day_10.clj) |
| 25 | [The Halting Problem](http://www.adventofcode.com/2017/day/25) | [:computer:](/doc/themes.md#computers) | 1.52 s | :turtle: | [day_25.clj](/src/aoc/year_2017/day_25.clj) |

<a id="y2018"></a>
## 2018 (6 solutions — 279.90 ms)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Chronal Calibration](http://www.adventofcode.com/2018/day/1) | [:santa:](/doc/themes.md#north-pole) | 33.05 ms | :rocket: | [day_01.clj](/src/aoc/year_2018/day_01.clj) |
| 02 | [Inventory Management System](http://www.adventofcode.com/2018/day/2) | [:package:](/doc/themes.md#logistics) | 5.05 ms | :zap: | [day_02.clj](/src/aoc/year_2018/day_02.clj) |
| 03 | [No Matter How You Slice It](http://www.adventofcode.com/2018/day/3) | [:package:](/doc/themes.md#logistics) | 194.68 ms | :runner: | [day_03.clj](/src/aoc/year_2018/day_03.clj) |
| 04 | [Repose Record](http://www.adventofcode.com/2018/day/4) | [:santa:](/doc/themes.md#north-pole) | 6.06 ms | :zap: | [day_04.clj](/src/aoc/year_2018/day_04.clj) |
| 05 | [Alchemical Reduction](http://www.adventofcode.com/2018/day/5) | [:evergreen_tree:](/doc/themes.md#nature) | 40.90 ms | :rocket: | [day_05.clj](/src/aoc/year_2018/day_05.clj) |
| 07 | [The Sum of Its Parts](http://www.adventofcode.com/2018/day/7) | [:package:](/doc/themes.md#logistics) | 0.155 ms | :zap: | [day_07.clj](/src/aoc/year_2018/day_07.clj) |

<a id="y2019"></a>
## 2019 (4 solutions — 75.56 ms)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [The Tyranny of the Rocket Equation](http://www.adventofcode.com/2019/day/1) | [:compass:](/doc/themes.md#travel) | 0.022 ms | :zap: | [day_01.clj](/src/aoc/year_2019/day_01.clj) |
| 02 | [1202 Program Alarm](http://www.adventofcode.com/2019/day/2) | [:computer:](/doc/themes.md#computers) | 12.70 ms | :rocket: | [day_02.clj](/src/aoc/year_2019/day_02.clj) |
| 03 | [Crossed Wires](http://www.adventofcode.com/2019/day/3) | [:computer:](/doc/themes.md#computers) | 7.65 ms | :zap: | [day_03.clj](/src/aoc/year_2019/day_03.clj) |
| 04 | [Secure Container](http://www.adventofcode.com/2019/day/4) | [:lock:](/doc/themes.md#security) | 55.19 ms | :runner: | [day_04.clj](/src/aoc/year_2019/day_04.clj) |

<a id="y2020"></a>
## 2020 (12 solutions — 34.42 ms)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Report Repair](http://www.adventofcode.com/2020/day/1) | [:santa:](/doc/themes.md#north-pole) | 0.045 ms | :zap: | [day_01.clj](/src/aoc/year_2020/day_01.clj) |
| 02 | [Password Philosophy](http://www.adventofcode.com/2020/day/2) | [:lock:](/doc/themes.md#security) | 1.21 ms | :zap: | [day_02.clj](/src/aoc/year_2020/day_02.clj) |
| 03 | [Toboggan Trajectory](http://www.adventofcode.com/2020/day/3) | [:compass:](/doc/themes.md#travel) | 0.314 ms | :zap: | [day_03.clj](/src/aoc/year_2020/day_03.clj) |
| 04 | [Passport Processing](http://www.adventofcode.com/2020/day/4) | [:compass:](/doc/themes.md#travel) | 1.91 ms | :zap: | [day_04.clj](/src/aoc/year_2020/day_04.clj) |
| 05 | [Binary Boarding](http://www.adventofcode.com/2020/day/5) | [:compass:](/doc/themes.md#travel) | 2.42 ms | :zap: | [day_05.clj](/src/aoc/year_2020/day_05.clj) |
| 06 | [Custom Customs](http://www.adventofcode.com/2020/day/6) | [:compass:](/doc/themes.md#travel) | 2.54 ms | :zap: | [day_06.clj](/src/aoc/year_2020/day_06.clj) |
| 07 | [Handy Haversacks](http://www.adventofcode.com/2020/day/7) | [:compass:](/doc/themes.md#travel) | 4.07 ms | :zap: | [day_07.clj](/src/aoc/year_2020/day_07.clj) |
| 08 | [Handheld Halting](http://www.adventofcode.com/2020/day/8) | [:computer:](/doc/themes.md#computers) | 2.51 ms | :zap: | [day_08.clj](/src/aoc/year_2020/day_08.clj) |
| 09 | [Encoding Error](http://www.adventofcode.com/2020/day/9) | [:lock:](/doc/themes.md#security) | 1.53 ms | :zap: | [day_09.clj](/src/aoc/year_2020/day_09.clj) |
| 10 | [Adapter Array](http://www.adventofcode.com/2020/day/10) | [:satellite:](/doc/themes.md#communications) | 0.063 ms | :zap: | [day_10.clj](/src/aoc/year_2020/day_10.clj) |
| 12 | [Rain Risk](http://www.adventofcode.com/2020/day/12) | [:compass:](/doc/themes.md#travel) | 0.292 ms | :zap: | [day_12.clj](/src/aoc/year_2020/day_12.clj) |
| 25 | [Combo Breaker](http://www.adventofcode.com/2020/day/25) | [:lock:](/doc/themes.md#security) | 17.52 ms | :rocket: | [day_25.clj](/src/aoc/year_2020/day_25.clj) |

<a id="y2021"></a>
## 2021 (11 solutions — 1.21 s)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Sonar Sweep](http://www.adventofcode.com/2021/day/1) | [:ocean:](/doc/themes.md#submarine) | 1.55 ms | :zap: | [day_01.clj](/src/aoc/year_2021/day_01.clj) |
| 02 | [Dive!](http://www.adventofcode.com/2021/day/2) | [:ocean:](/doc/themes.md#submarine) | 0.295 ms | :zap: | [day_02.clj](/src/aoc/year_2021/day_02.clj) |
| 03 | [Binary Diagnostic](http://www.adventofcode.com/2021/day/3) | [:ocean:](/doc/themes.md#submarine) | 4.95 ms | :zap: | [day_03.clj](/src/aoc/year_2021/day_03.clj) |
| 04 | [Giant Squid](http://www.adventofcode.com/2021/day/4) | [:game_die:](/doc/themes.md#games) | 2.66 ms | :zap: | [day_04.clj](/src/aoc/year_2021/day_04.clj) |
| 05 | [Hydrothermal Venture](http://www.adventofcode.com/2021/day/5) | [:ocean:](/doc/themes.md#submarine) | 71.53 ms | :runner: | [day_05.clj](/src/aoc/year_2021/day_05.clj) |
| 06 | [Lanternfish](http://www.adventofcode.com/2021/day/6) | [:ocean:](/doc/themes.md#submarine) | 0.680 ms | :zap: | [day_06.clj](/src/aoc/year_2021/day_06.clj) |
| 07 | [The Treachery of Whales](http://www.adventofcode.com/2021/day/7) | [:ocean:](/doc/themes.md#submarine) | 0.596 ms | :zap: | [day_07.clj](/src/aoc/year_2021/day_07.clj) |
| 08 | [Seven Segment Search](http://www.adventofcode.com/2021/day/8) | [:satellite:](/doc/themes.md#communications) | 1.99 ms | :zap: | [day_08.clj](/src/aoc/year_2021/day_08.clj) |
| 09 | [Smoke Basin](http://www.adventofcode.com/2021/day/9) | [:ocean:](/doc/themes.md#submarine) | 55.79 ms | :runner: | [day_09.clj](/src/aoc/year_2021/day_09.clj) |
| 10 | [Syntax Scoring](http://www.adventofcode.com/2021/day/10) | [:computer:](/doc/themes.md#computers) | 0.518 ms | :zap: | [day_10.clj](/src/aoc/year_2021/day_10.clj) |
| 25 | [Sea Cucumber](http://www.adventofcode.com/2021/day/25) | [:ocean:](/doc/themes.md#submarine) | 1.07 s | :turtle: | [day_25.clj](/src/aoc/year_2021/day_25.clj) |

<a id="y2022"></a>
## 2022 (11 solutions — 49.23 ms)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Calorie Counting](http://www.adventofcode.com/2022/day/1) | [:santa:](/doc/themes.md#north-pole) | 0.640 ms | :zap: | [day_01.clj](/src/aoc/year_2022/day_01.clj) |
| 02 | [Rock Paper Scissors](http://www.adventofcode.com/2022/day/2) | [:game_die:](/doc/themes.md#games) | 1.16 ms | :zap: | [day_02.clj](/src/aoc/year_2022/day_02.clj) |
| 03 | [Rucksack Reorganization](http://www.adventofcode.com/2022/day/3) | [:package:](/doc/themes.md#logistics) | 1.46 ms | :zap: | [day_03.clj](/src/aoc/year_2022/day_03.clj) |
| 04 | [Camp Cleanup](http://www.adventofcode.com/2022/day/4) | [:evergreen_tree:](/doc/themes.md#nature) | 0.842 ms | :zap: | [day_04.clj](/src/aoc/year_2022/day_04.clj) |
| 05 | [Supply Stacks](http://www.adventofcode.com/2022/day/5) | [:package:](/doc/themes.md#logistics) | 0.855 ms | :zap: | [day_05.clj](/src/aoc/year_2022/day_05.clj) |
| 06 | [Tuning Trouble](http://www.adventofcode.com/2022/day/6) | [:satellite:](/doc/themes.md#communications) | 2.36 ms | :zap: | [day_06.clj](/src/aoc/year_2022/day_06.clj) |
| 07 | [No Space Left On Device](http://www.adventofcode.com/2022/day/7) | [:computer:](/doc/themes.md#computers) | 0.759 ms | :zap: | [day_07.clj](/src/aoc/year_2022/day_07.clj) |
| 08 | [Treetop Tree House](http://www.adventofcode.com/2022/day/8) | [:evergreen_tree:](/doc/themes.md#nature) | 11.42 ms | :rocket: | [day_08.clj](/src/aoc/year_2022/day_08.clj) |
| 09 | [Rope Bridge](http://www.adventofcode.com/2022/day/9) | [:compass:](/doc/themes.md#travel) | 29.44 ms | :rocket: | [day_09.clj](/src/aoc/year_2022/day_09.clj) |
| 10 | [Cathode-Ray Tube](http://www.adventofcode.com/2022/day/10) | [:computer:](/doc/themes.md#computers) | 0.063 ms | :zap: | [day_10.clj](/src/aoc/year_2022/day_10.clj) |
| 25 | [Full of Hot Air](http://www.adventofcode.com/2022/day/25) | [:compass:](/doc/themes.md#travel) | 0.236 ms | :zap: | [day_25.clj](/src/aoc/year_2022/day_25.clj) |

<a id="y2023"></a>
## 2023 (10 solutions — 608.30 ms)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Trebuchet?!](http://www.adventofcode.com/2023/day/1) | [:santa:](/doc/themes.md#north-pole) | 4.12 ms | :zap: | [day_01.clj](/src/aoc/year_2023/day_01.clj) |
| 02 | [Cube Conundrum](http://www.adventofcode.com/2023/day/2) | [:game_die:](/doc/themes.md#games) | 39.23 ms | :rocket: | [day_02.clj](/src/aoc/year_2023/day_02.clj) |
| 03 | [Gear Ratios](http://www.adventofcode.com/2023/day/3) | [:package:](/doc/themes.md#logistics) | 3.50 ms | :zap: | [day_03.clj](/src/aoc/year_2023/day_03.clj) |
| 04 | [Scratchcards](http://www.adventofcode.com/2023/day/4) | [:game_die:](/doc/themes.md#games) | 2.22 ms | :zap: | [day_04.clj](/src/aoc/year_2023/day_04.clj) |
| 05 | [If You Give A Seed A Fertilizer](http://www.adventofcode.com/2023/day/5) | [:evergreen_tree:](/doc/themes.md#nature) | 0.404 ms | :zap: | [day_05.clj](/src/aoc/year_2023/day_05.clj) |
| 06 | [Wait For It](http://www.adventofcode.com/2023/day/6) | [:game_die:](/doc/themes.md#games) | 531.10 ms | :walking: | [day_06.clj](/src/aoc/year_2023/day_06.clj) |
| 07 | [Camel Cards](http://www.adventofcode.com/2023/day/7) | [:game_die:](/doc/themes.md#games) | 4.32 ms | :zap: | [day_07.clj](/src/aoc/year_2023/day_07.clj) |
| 08 | [Haunted Wasteland](http://www.adventofcode.com/2023/day/8) | [:evergreen_tree:](/doc/themes.md#nature) | 7.36 ms | :zap: | [day_08.clj](/src/aoc/year_2023/day_08.clj) |
| 09 | [Mirage Maintenance](http://www.adventofcode.com/2023/day/9) | [:evergreen_tree:](/doc/themes.md#nature) | 7.03 ms | :zap: | [day_09.clj](/src/aoc/year_2023/day_09.clj) |
| 25 | [Snowverload](http://www.adventofcode.com/2023/day/25) | [:package:](/doc/themes.md#logistics) | 9.01 ms | :zap: | [day_25.clj](/src/aoc/year_2023/day_25.clj) |

<a id="y2024"></a>
## 2024 (12 solutions — 1.94 s)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Historian Hysteria](http://www.adventofcode.com/2024/day/1) | [:santa:](/doc/themes.md#north-pole) | 1.43 ms | :zap: | [day_01.clj](/src/aoc/year_2024/day_01.clj) |
| 02 | [Red-Nosed Reports](http://www.adventofcode.com/2024/day/2) | [:package:](/doc/themes.md#logistics) | 13.00 ms | :rocket: | [day_02.clj](/src/aoc/year_2024/day_02.clj) |
| 03 | [Mull It Over](http://www.adventofcode.com/2024/day/3) | [:computer:](/doc/themes.md#computers) | 0.505 ms | :zap: | [day_03.clj](/src/aoc/year_2024/day_03.clj) |
| 04 | [Ceres Search](http://www.adventofcode.com/2024/day/4) | [:game_die:](/doc/themes.md#games) | 46.42 ms | :rocket: | [day_04.clj](/src/aoc/year_2024/day_04.clj) |
| 05 | [Print Queue](http://www.adventofcode.com/2024/day/5) | [:package:](/doc/themes.md#logistics) | 12.73 ms | :rocket: | [day_05.clj](/src/aoc/year_2024/day_05.clj) |
| 06 | [Guard Gallivant](http://www.adventofcode.com/2024/day/6) | [:santa:](/doc/themes.md#north-pole) | 728.04 ms | :walking: | [day_06.clj](/src/aoc/year_2024/day_06.clj) |
| 07 | [Bridge Repair](http://www.adventofcode.com/2024/day/7) | [:compass:](/doc/themes.md#travel) | 218.26 ms | :runner: | [day_07.clj](/src/aoc/year_2024/day_07.clj) |
| 08 | [Resonant Collinearity](http://www.adventofcode.com/2024/day/8) | [:satellite:](/doc/themes.md#communications) | 26.83 ms | :rocket: | [day_08.clj](/src/aoc/year_2024/day_08.clj) |
| 09 | [Disk Fragmenter](http://www.adventofcode.com/2024/day/9) | [:computer:](/doc/themes.md#computers) | 250.81 ms | :runner: | [day_09.clj](/src/aoc/year_2024/day_09.clj) |
| 10 | [Hoof It](http://www.adventofcode.com/2024/day/10) | [:compass:](/doc/themes.md#travel) | 547.97 ms | :walking: | [day_10.clj](/src/aoc/year_2024/day_10.clj) |
| 11 | [Plutonian Pebbles](http://www.adventofcode.com/2024/day/11) | [:evergreen_tree:](/doc/themes.md#nature) | 65.48 ms | :runner: | [day_11.clj](/src/aoc/year_2024/day_11.clj) |
| 25 | [Code Chronicle](http://www.adventofcode.com/2024/day/25) | [:lock:](/doc/themes.md#security) | 25.09 ms | :rocket: | [day_25.clj](/src/aoc/year_2024/day_25.clj) |

<a id="y2025"></a>
## 2025 (12 solutions — 2.18 s)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Secret Entrance](http://www.adventofcode.com/2025/day/1) | [:lock:](/doc/themes.md#security) | 0.909 ms | :zap: | [day_01.clj](/src/aoc/year_2025/day_01.clj) |
| 02 | [Gift Shop](http://www.adventofcode.com/2025/day/2) | [:santa:](/doc/themes.md#north-pole) | 305.75 ms | :runner: | [day_02.clj](/src/aoc/year_2025/day_02.clj) |
| 03 | [Lobby](http://www.adventofcode.com/2025/day/3) | [:santa:](/doc/themes.md#north-pole) | 32.46 ms | :rocket: | [day_03.clj](/src/aoc/year_2025/day_03.clj) |
| 04 | [Printing Department](http://www.adventofcode.com/2025/day/4) | [:package:](/doc/themes.md#logistics) | 140.16 ms | :runner: | [day_04.clj](/src/aoc/year_2025/day_04.clj) |
| 05 | [Cafeteria](http://www.adventofcode.com/2025/day/5) | [:santa:](/doc/themes.md#north-pole) | 1.82 ms | :zap: | [day_05.clj](/src/aoc/year_2025/day_05.clj) |
| 06 | [Trash Compactor](http://www.adventofcode.com/2025/day/6) | [:package:](/doc/themes.md#logistics) | 8.14 ms | :zap: | [day_06.clj](/src/aoc/year_2025/day_06.clj) |
| 07 | [Laboratories](http://www.adventofcode.com/2025/day/7) | [:computer:](/doc/themes.md#computers) | 2.03 ms | :zap: | [day_07.clj](/src/aoc/year_2025/day_07.clj) |
| 08 | [Playground](http://www.adventofcode.com/2025/day/8) | [:game_die:](/doc/themes.md#games) | 828.41 ms | :walking: | [day_08.clj](/src/aoc/year_2025/day_08.clj) |
| 09 | [Movie Theater](http://www.adventofcode.com/2025/day/9) | [:game_die:](/doc/themes.md#games) | 815.04 ms | :walking: | [day_09.clj](/src/aoc/year_2025/day_09.clj) |
| 10 | [Factory](http://www.adventofcode.com/2025/day/10) | [:package:](/doc/themes.md#logistics) | 33.22 ms | :rocket: | [day_10.clj](/src/aoc/year_2025/day_10.clj) |
| 11 | [Reactor](http://www.adventofcode.com/2025/day/11) | [:package:](/doc/themes.md#logistics) | 5.99 ms | :zap: | [day_11.clj](/src/aoc/year_2025/day_11.clj) |
| 12 | [Christmas Tree Farm](http://www.adventofcode.com/2025/day/12) | [:evergreen_tree:](/doc/themes.md#nature) | 2.08 ms | :zap: | [day_12.clj](/src/aoc/year_2025/day_12.clj) |

<a id="y2026"></a>
## 2026 (12 solutions — 670.19 ms)

| Day | Problem | Theme | Time | Vibe | Links |
|:---:|:---|:---:|---:|:---:|:---:|
| 01 | [Dusty Shed](http://www.adventofcode.com/2026/day/1) | [:santa:](/doc/themes.md#north-pole) | 0.508 ms | :zap: | [day_01.clj](/src/aoc/year_2026/day_01.clj) |
| 02 | [Fulminating Farmland](http://www.adventofcode.com/2026/day/2) | [:evergreen_tree:](/doc/themes.md#nature) | 1.01 ms | :zap: | [day_02.clj](/src/aoc/year_2026/day_02.clj) |
| 03 | [Foggy Forest](http://www.adventofcode.com/2026/day/3) | [:evergreen_tree:](/doc/themes.md#nature) | 25.03 ms | :rocket: | [day_03.clj](/src/aoc/year_2026/day_03.clj) |
| 04 | [Perilous Pier](http://www.adventofcode.com/2026/day/4) | [:ocean:](/doc/themes.md#submarine) | 1.53 ms | :zap: | [day_04.clj](/src/aoc/year_2026/day_04.clj) |
| 05 | [Rhythmic Factory](http://www.adventofcode.com/2026/day/5) | [:package:](/doc/themes.md#logistics) | 11.11 ms | :rocket: | [day_05.clj](/src/aoc/year_2026/day_05.clj) |
| 06 | [Obscured Airfield](http://www.adventofcode.com/2026/day/6) | [:compass:](/doc/themes.md#travel) | 6.54 ms | :zap: | [day_06.clj](/src/aoc/year_2026/day_06.clj) |
| 07 | [Lava Flows](http://www.adventofcode.com/2026/day/7) | [:evergreen_tree:](/doc/themes.md#nature) | 41.75 ms | :rocket: | [day_07.clj](/src/aoc/year_2026/day_07.clj) |
| 08 | [Word Pass](https://adventofcode.com/2026/day/8) | [:lock:](/doc/themes.md#security) | 0.009 ms | :zap: | [day_08.clj](/src/aoc/year_2026/day_08.clj) |
| 09 | [Peaceful Parlor](http://www.adventofcode.com/2026/day/9) | [:computer:](/doc/themes.md#computers) | 437.65 ms | :runner: | [day_09.clj](/src/aoc/year_2026/day_09.clj) |
| 10 | [Icy Expanse](https://adventofcode.com/2026/day/10) | [:compass:](/doc/themes.md#travel) | — | — | [day_10.clj](/src/aoc/year_2026/day_10.clj) |
| 11 | [Sprawling Warehouse](https://adventofcode.com/2026/day/11) | [:package:](/doc/themes.md#logistics) | — | — | [day_11.clj](/src/aoc/year_2026/day_11.clj) |
| 12 | [Unfathomable Workshop](https://adventofcode.com/2026/day/12) | [:package:](/doc/themes.md#logistics) | 145.06 ms | :runner: | [day_12.clj](/src/aoc/year_2026/day_12.clj) |

