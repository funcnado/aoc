(ns aoc.core
  (:require [aoc.helpers.io :refer [read-input-data]]
            [aoc.helpers.meta :refer [get-ns-string valid-year-day?]]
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
  (renderer/generate-readme)
  "Status updated for all readmes and docs")

(defn -main
  [cmd & args]
  (letfn [(extract-year-day [[year day]] [(parse-long year)
                                          (parse-long day)])]
    (try
      (case cmd
        "update-stats" (println (update-stats))
        "solve"        (time (println (apply solve (extract-year-day args))))
        "gen"          (apply generate (extract-year-day args))
        (println
         (str "[Usage]\n\tGenerate Stub: clj -M -m aoc.core gen <year> <day>"
              "\n\tRun Solution: clj -M -m aoc.core solve <year> <day>"
              "\n\tUpdate READMEs: clj -M -m aoc.core update-stats")))
      (finally
        (shutdown-agents)))))
