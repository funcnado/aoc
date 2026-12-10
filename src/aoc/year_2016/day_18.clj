(ns ^{:title      "Like a Rogue",
      :doc        "Module for solving Advent of Code 2016 Day 18 problem.",
      :url        "http://www.adventofcode.com/2016/day/18",
      :difficulty :xs,
      :theme      :games,
      :year       2016,
      :day        18,
      :stars      2,
      :tags       [:needs-improvement :partition :slow]}
    aoc.year-2016.day-18
  (:require [aoc.helpers.io :as io]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

;; This one is slow, should use the bit-math version
;; See:
;; https://github.com/code-shoily/advent-of-scala/blob/main/src/main/scala/advent_of_scala/year_2016/Day18.scala
(defn count-safe [tiles] (count (filter #(= \. %) tiles)))

(defn with-safe-edges [line] (str "." line "."))

(def trap-guide #{[\^ \^ \.] [\. \^ \^] [\^ \. \.] [\. \. \^]})

(defn get-next-tile
  [current-tile]
  (->> current-tile
       with-safe-edges
       (partitionv 3 1)
       (map #(if (trap-guide %) "^" "."))
       (apply str)))

(defn count-safe-tiles
  [times init]
  (loop [current    init
         safe-tiles 0
         iter       0]
    (if (= times iter)
      safe-tiles
      (recur (get-next-tile current)
             (+ safe-tiles (long (count-safe current)))
             (inc iter)))))

(def part-1 (partial count-safe-tiles 40))

(def part-2 (partial count-safe-tiles 400000))

(def solve (io/generic-solver part-1 part-2 io/line))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2016 18))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2016 18))
     (= (solve (io/read-input-data 2016 18))
        [1951 20002936])) := true)
