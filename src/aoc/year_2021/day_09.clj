(ns ^{:title      "Smoke Basin",
      :doc        "Module for solving Advent of Code 2021 Day 9 problem.",
      :url        "http://www.adventofcode.com/2021/day/9",
      :difficulty :m,
      :theme      :submarine,
      :year       2021,
      :day        9,
      :stars      2,
      :tags       [:flood-fill :graph :grid :jaal]}
    aoc.year-2021.day-09
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.connectivity :as conn]
            [jaal.core :as jaal]
            [jaal.grid :as grid]
            [jaal.transform :as tx]))

(set! *warn-on-reflection* true)

(defn parse
  "Builds an undirected 4-way grid graph where each cell's node data is its height."
  [raw-input]
  (let [rows (->> raw-input
                  str/split-lines
                  (mapv (fn [line]
                          (mapv #(Character/getNumericValue (char %)) line))))]
    (grid/to-graph (grid/from-2d rows {:topology :rook}))))

(defn part-1
  "Sum of risk levels (1 + height) across all local minima."
  [g]
  (reduce-kv (fn [acc u h]
               (if (every? #(< h (jaal/node-data g %)) (jaal/neighbor-ids g u))
                 (+ acc (inc h))
                 acc))
             0
             (:nodes g)))

(defn part-2
  "Product of the three largest basin sizes (connected components after removing 9s)."
  [g]
  (let [basins (tx/filter-nodes g #(< % 9))]
    (->> (conn/connected-components basins)
         (map count)
         (sort >)
         (take 3)
         (reduce *))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2021 9))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2021 9))
     (= (solve (io/read-input-data 2021 9))
        [528 920448])) := true)
