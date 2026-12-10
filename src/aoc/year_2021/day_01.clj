(ns ^{:title      "Sonar Sweep",
      :doc        "Module for solving Advent of Code 2021 Day 1 problem.",
      :url        "http://www.adventofcode.com/2021/day/1",
      :year       2021,
      :day        1,
      :difficulty :xs,
      :theme      :submarine,
      :stars      2,
      :tags       [:sequence]}
    aoc.year-2021.day-01
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse
  [input]
  (->> input
       str/split-lines
       (map parse-long)))

(defn- count-increasing
  [freq-pairs]
  (->> freq-pairs
       (filter #(apply < %))
       count))

(defn part-1
  [input]
  (->> input
       (partition 2 1)
       count-increasing))

(defn part-2
  [input]
  (->> input
       (partition 4 1)
       (map (juxt first last))
       count-increasing))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def input-data (io/read-input-data 2021 1))
  (def input (parse input-data))
  (time (solve input-data))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2021 1))
     (= (solve (io/read-input-data 2021 1))
        [1139 1103])) := true)
