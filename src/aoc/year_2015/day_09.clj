(ns ^{:title      "All in a Single Night",
      :doc        "Module for solving Advent of Code 2015 Day 9 problem.",
      :url        "http://www.adventofcode.com/2015/day/9",
      :difficulty :s,
      :theme      :travel,
      :year       2015,
      :day        9,
      :stars      2,
      :tags       [:combinatorics :graph :jaal :tsp]}
    aoc.year-2015.day-09
  (:require [aoc.helpers.io :as io]
            [clojure.math.combinatorics :as combinatorics]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]))

(set! *warn-on-reflection* true)

(defn parse
  "Builds an undirected weighted city distance graph."
  [raw-input]
  (let [edges (io/lines (fn [line]
                          (let [[_ from to dist]
                                  (re-find #"(\w+) to (\w+) = (\d+)" line)]
                            [from to (parse-long dist)]))
                        raw-input)]
    (jaal/from-edges :undirected edges)))

(defn route-distance
  [g route]
  (reduce (fn [acc [u v]] (+ acc (long (jaal/edge-data g u v))))
    0
    (partition 2 1 route)))

(defn solve
  [raw-input]
  (let [g         (parse raw-input)
        distances (map #(route-distance g %)
                    (combinatorics/permutations (jaal/nodes g)))]
    [(apply min distances) (apply max distances)]))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2015 9))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2015 9))
     (= (solve (io/read-input-data 2015 9))
        [117 909])) := true)
