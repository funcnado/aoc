(ns ^{:title      "Mull It Over",
      :doc        "Module for solving Advent of Code 2024 Day 3 problem.",
      :url        "http://www.adventofcode.com/2024/day/3",
      :difficulty :s,
      :theme      :computers,
      :year       2024,
      :day        3,
      :stars      2,
      :tags       [:regex :state-machine]}
    aoc.year-2024.day-03
  (:require [aoc.helpers.io :as io]
            [clojure.core.match :refer [match]]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn part-1
  [input]
  (->> input
       (re-seq #"mul\((\d+),(\d+)\)")
       (map (comp (partial apply *) #(map parse-long %) rest))
       (reduce +)))

(defn part-2
  [input]
  (letfn [(multiply [s]
            (->> (re-seq #"mul\((\d+),(\d+)\)" s)
                 (mapcat rest)
                 (map parse-long)
                 (apply *)))]
    (->> input
         (re-seq #"do\(\)|don't\(\)|mul\(\d+,\d+\)")
         (reduce (fn [[collect? muls :as acc] tok]
                   (match [collect? tok]
                     [_ "don't()"] [false muls]
                     [_ "do()"]    [true muls]
                     [_ nil]       acc
                     [true _]      [true (+ muls (multiply tok))]
                     :else         acc))
           [true 0])
         second)))

(def solve (io/generic-solver part-1 part-2 identity))

(comment
  "<Explore>"
  (def input-data (io/read-input-data 2024 3))
  (time (solve input-data))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2024 3))
     (= (solve (io/read-input-data 2024 3))
        [190604937 82857512])) := true)
