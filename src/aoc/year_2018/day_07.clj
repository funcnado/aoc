(ns ^{:title      "The Sum of Its Parts",
      :doc        "Module for solving Advent of Code 2018 Day 7 problem.",
      :url        "http://www.adventofcode.com/2018/day/7",
      :difficulty :xl,
      :theme      :logistics,
      :year       2018,
      :day        7,
      :stars      1,
      :tags       [:graph :jaal :topological-sort]}
    aoc.year-2018.day-07
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.traversal :as trav]))

(set! *warn-on-reflection* true)

(defn parse
  "Builds a directed dependency graph where edge A -> B means A must finish before B."
  [raw-input]
  (let [line-re #"([A-Z]) must be finished before step ([A-Z])"
        edges   (->> raw-input
                     str/split-lines
                     (map (comp #(subvec % 1) #(re-find line-re %))))]
    (jaal/from-edges :directed edges)))

(defn part-1
  "Lexicographically smallest topological ordering of steps."
  [g]
  (apply str (trav/lexicographical-topological-sort g)))

(defn part-2 [g] (jaal/edge-count g))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2018 7))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2018 7))
     (= (solve (io/read-input-data 2018 7))
        ["BCADPVTJFZNRWXHEKSQLUYGMIO" 101])) := true)
