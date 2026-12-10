(ns ^{:title      "Hoof It",
      :doc        "Module for solving Advent of Code 2024 Day 10 problem.",
      :url        "http://www.adventofcode.com/2024/day/10",
      :difficulty :s,
      :theme      :travel,
      :year       2024,
      :day        10,
      :stars      2,
      :tags       [:graph :grid :jaal :traversal]}
    aoc.year-2024.day-10
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.dag :as dag]
            [jaal.grid :as grid]
            [jaal.traversal :as trav]))

(set! *warn-on-reflection* true)

(defn parse
  "Builds a directed 4-way height-step DAG where edges connect cells with height + 1."
  [raw-input]
  (let [rows (->> (str/split-lines raw-input)
                  (mapv (fn [line]
                          (mapv #(Character/getNumericValue (char %)) line))))
        g    (grid/to-graph (grid/from-2d rows
                                          {:kind      :directed,
                                           :topology  :rook,
                                           :can-move? (fn [h1 h2]
                                                        (= (inc h1) h2))}))]
    {:graph      g,
     :dag        (dag/from-graph g),
     :trailheads (keep (fn [[u h]] (when (zero? h) u)) (:nodes g))}))

(defn part-1
  "Sum of distinct height-9 peaks reachable from each trailhead."
  [{:keys [graph trailheads]}]
  (reduce (fn [acc h]
            (+ acc
               (count (filter #(= 9 (jaal/node-data graph %))
                        (trav/bfs graph h)))))
    0
    trailheads))

(defn part-2
  "Total number of distinct hiking trails from all trailheads to height-9 peaks."
  [{:keys [graph dag trailheads]}]
  (reduce (fn [acc h]
            (let [peaks (filter #(= 9 (jaal/node-data graph %))
                          (trav/bfs graph h))]
              (reduce (fn [s p] (+ s (dag/path-count dag h p))) acc peaks)))
    0
    trailheads))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2024 10))
  (parse raw-input)
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2024 10))
     (= (solve (io/read-input-data 2024 10))
        [617 1477])) := true)
