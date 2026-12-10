(ns ^{:title      "Mirage Maintenance",
      :doc        "Module for solving Advent of Code 2023 Day 9 problem.",
      :url        "http://www.adventofcode.com/2023/day/9",
      :difficulty :xs,
      :theme      :nature,
      :year       2023,
      :day        9,
      :stars      2,
      :tags       [:sequence]}
    aoc.year-2023.day-09
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse
  "Parse raw string input into a processable data structure"
  [raw-input]
  (->> (str/split-lines raw-input)
       (mapv (comp (partial mapv parse-long) #(str/split % #"\s+")))))

(defn delta ([a b] (- b a)) ([[a b]] (delta a b)))

(defn extrapolate-for
  [fun data]
  (loop [current data
         output  []]
    (if (every? zero? current)
      (fun output)
      (recur (mapv delta (partitionv 2 1 current)) (conj output current)))))

(defn part-1
  [input]
  (letfn [(forward-fn [coll] (reduce + (map last coll)))]
    (reduce + (map (partial extrapolate-for forward-fn) input))))

(defn part-2
  [input]
  (letfn [(backwards-fn [coll]
            (->> (reverse coll)
                 (map first)
                 (reduce delta)))]
    (reduce + (map (partial extrapolate-for backwards-fn) input))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2023 9))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2023 9))
     (= (solve (io/read-input-data 2023 9))
        [1939607039 1041])) := true)
