(ns ^{:title      "The Tyranny of the Rocket Equation",
      :doc        "Module for solving Advent of Code 2019 Day 1 problem.",
      :url        "http://www.adventofcode.com/2019/day/1",
      :year       2019,
      :day        1,
      :difficulty :xs,
      :theme      :travel,
      :stars      2,
      :tags       [:formula :recursion]}
    aoc.year-2019.day-01
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse
  [input]
  (->> input
       str/split-lines
       (map parse-long)))

(defn get-fuel-1
  [mass]
  (-> mass
      (quot 3)
      (- 2)))

(defn part-1
  [input]
  (->> input
       (map get-fuel-1)
       (reduce +)))

(defn get-fuel-2
  [mass]
  (loop [fuel-part mass
         total     0]
    (let [new-fuel-part (get-fuel-1 fuel-part)]
      (if (< new-fuel-part 1)
        total
        (recur new-fuel-part (+ total (long new-fuel-part)))))))

(defn part-2
  [input]
  (->> input
       (map get-fuel-2)
       (reduce +)))


(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def input-data (io/read-input-data 2019 1))
  (time (solve input-data))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2019 1))
     (= (solve (io/read-input-data 2019 1))
        [3421505 5129386])) := true)
