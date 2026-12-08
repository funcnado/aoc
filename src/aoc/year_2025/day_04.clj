(ns
  ^{:title      "Printing Department",
    :doc        "Module for solving Advent of Code 2025 Day 4 problem.",
    :url        "http://www.adventofcode.com/2025/day/4",
    :difficulty :s,
    :theme      :logistics,
    :year       2025,
    :day        4,
    :stars      2,
    :tags       [:graph :grid :jaal :k-core]}
  aoc.year-2025.day-04
  (:require [aoc.helpers.io :as io]
            [hyperfiddle.rcf :as rcf]
            [jaal.connectivity :as conn]
            [jaal.core :as jaal]
            [jaal.grid :as grid]
            [jaal.transform :as tx]))

(set! *warn-on-reflection* true)

(defn parse
  "Builds an undirected 8-way (queen) grid graph of paper-roll (`@`) cells."
  [raw-input]
  (-> (io/lines raw-input)
      (grid/from-2d {:topology  :queen
                     :can-move? (grid/walkable \@)})
      grid/to-graph
      (tx/filter-nodes #(= \@ %))))

(defn part-1
  "Rolls with fewer than 4 adjacent rolls."
  [g]
  (count (filter #(< (jaal/out-degree g %) 4) (jaal/nodes g))))

(defn part-2
  "Total rolls removed by iteratively peeling degree < 4 vertices = |V| - |4-core(G)|."
  [g]
  (- (jaal/order g) (jaal/order (conn/k-core g 4))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2025 4))

  (def input (parse raw-input))

  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2025 4))
     (= (solve (io/read-input-data 2025 4))
        [1395 8451])) := true)
