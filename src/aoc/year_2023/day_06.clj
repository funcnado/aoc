(ns ^{:title      "Wait For It",
      :doc        "Module for solving Advent of Code 2023 Day 6 problem.",
      :url        "http://www.adventofcode.com/2023/day/6",
      :difficulty :m,
      :theme      :games,
      :year       2023,
      :day        6,
      :stars      2,
      :tags       [:math]}
    aoc.year-2023.day-06
  (:require [aoc.helpers.io :as io]
            [aoc.helpers.matrix :as mat]
            [clojure.string :as str]
            [clojure.core.reducers :as r]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse
  [raw-input]
  (->> raw-input
       str/split-lines
       (map (comp #(mapv parse-long %) rest #(str/split % #"\s+")))
       ((fn [[time distance]] (zipmap time distance)))
       (into [])))

;; TODO: Check if quadratic equation formula can be applied here.

(defn win? [time distance x] (> (* (- time x) x) distance))

(defn ways-to-win
  [[time distance]]
  (->> (range 1 time)
       (r/filter #(win? time distance %))
       (r/reduce (fn [acc _] (inc acc)) 0)))

(defn part-1
  [input]
  (->> input
       (map ways-to-win)
       (reduce *)))

(defn part-2
  [input]
  (->> (mat/transpose input)
       (map (partial apply str))
       (mapv parse-long)
       ways-to-win))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2023 6))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2023 6))
     (= (solve (io/read-input-data 2023 6))
        [440000 26187338])) := true)
