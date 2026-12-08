(ns ^{:title      "Squares With Three Sides",
      :doc        "Module for solving Advent of Code 2016 Day 3 problem.",
      :url        "http://www.adventofcode.com/2016/day/3",
      :difficulty :xs,
      :theme      :logistics,
      :year       2016,
      :day        3,
      :stars      2,
      :tags       [:geometry :matrix]}
    aoc.year-2016.day-03
  (:require [aoc.helpers.io :as io]
            [aoc.helpers.matrix :as mat]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse
  [input]
  (->> input
       (io/lines (comp #(mapv parse-long %)
                       #(str/split % #"\s+")
                       io/line))))

(defn triangle?
  [[a b c]]
  (and (> (+ a b) c)
       (> (+ b c) a)
       (> (+ c a) b)))

(defn transpose-triplets
  [triplets]
  (->> triplets
       mat/transpose
       (apply concat)
       (partition 3)))

(defn count-triangles
  [triplets]
  (->> triplets
       (filter triangle?)
       count))

(defn part-1 [input] (count-triangles input))
(defn part-2
  [input]
  (-> input
      transpose-triplets
      count-triangles))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def input-data (io/read-input-data 2016 3))
  (def input (parse input-data))
  (time (solve input-data))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2016 3))
     (= (solve (io/read-input-data 2016 3))
        [993 1849])) := true)
