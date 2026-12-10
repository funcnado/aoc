(ns ^{:title      "Fulminating Farmland",
      :doc        "Module for solving Advent of Code 2026 Day 2 problem.",
      :url        "http://www.adventofcode.com/2026/day/2",
      :difficulty :s,
      :theme      :nature,
      :year       2026,
      :day        2,
      :stars      2,
      :tags       [:distance :modular-algebra]}
    aoc.year-2026.day-02
  (:require [aoc.helpers.io :as io]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(def ^:private pos-map (zipmap "roygbv" (range)))

(defn distance-between
  [from to]
  (inc (mod (dec (- (pos-map to) (pos-map from))) 6)))

(defn parse [raw-input] (vec (first (io/lines raw-input))))

(defn part-1 [input] (reduce + (map distance-between (cons \r input) input)))

(defn part-2
  [input]
  (->> input
       (sort-by (partial distance-between \r) >)
       part-1))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2026 2))
  (def input (parse raw-input))
  (->> input)
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2026 2))
     (= (solve (io/read-input-data 2026 2))
        [3798 6313])) := true)
