(ns aoc.core
  (:require [aoc.helpers.io :refer [read-input-data]]
            [aoc.helpers.meta :refer [get-ns-string valid-year-day?]]
            [aoc.meta.benchmark :as bench]
            [aoc.meta.code-org :as g]
            [aoc.meta.doc-renderer :as renderer]))

(defn solve
  "Solve the Advent of Code problem for a given year and day and
   return the solution."
  [year day]
  {:pre [(valid-year-day? year day)]}
  (let [solve-sym (symbol (get-ns-string year day) "solve")]
    (if-let [solve-fn (try (requiring-resolve solve-sym)
                           (catch java.io.FileNotFoundException _ nil))]
      (solve-fn (read-input-data year day))
      (format "[ERROR] %s/%s was not solved" year day))))

(defn generate
  "This function generates source and input files for a given year/day"
  [year day]
  (g/create-solution-stub year day))

(defn update-stats
  "This function updates the readmes and doc indexes to reflect the most recent solution status"
  []
  (renderer/generate-yearwise-readmes)
  (renderer/generate-difficulty-doc)
  (renderer/generate-theme-doc)
  (renderer/generate-tag-docs)
  (bench/generate-benchmarks-doc)
  (renderer/generate-readme)
  "Status updated for all readmes and docs")

(defn benchmark
  "Benchmarks all solved puzzles, a single year, or a single year/day and updates
   `doc/benchmarks.edn` + `doc/benchmarks.md`."
  ([] (bench/run-benchmarks!))
  ([year] (bench/run-benchmarks! year))
  ([year day] (bench/run-benchmarks! year day)))

(defn -main
  [cmd & args]
  (letfn [(extract-year-day [[year day]] [(parse-long year)
                                          (parse-long day)])]
    (try
      (case cmd
        "update-stats" (println (update-stats))
        "solve"        (time (println (apply solve (extract-year-day args))))
        "gen"          (apply generate (extract-year-day args))
        "bench"        (println (case (count args)
                                  0 (benchmark)
                                  1 (benchmark (parse-long (first args)))
                                  2 (apply benchmark (extract-year-day args))
                                  "[Usage] clj -M -m aoc.core bench [<year> [<day>]]"))
        (println
         (str "[Usage]\n\tGenerate Stub: clj -M -m aoc.core gen <year> <day>"
              "\n\tRun Solution: clj -M -m aoc.core solve <year> <day>"
              "\n\tUpdate READMEs: clj -M -m aoc.core update-stats"
              "\n\tBenchmark: clj -M -m aoc.core bench [<year> [<day>]]")))
      (finally
        (shutdown-agents)))))
