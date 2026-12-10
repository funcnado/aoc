(ns ^{:title      "Historian Hysteria",
      :doc        "Module for solving Advent of Code 2024 Day 1 problem.",
      :url        "http://www.adventofcode.com/2024/day/1",
      :year       2024,
      :day        1,
      :difficulty :xs,
      :theme      :north-pole,
      :stars      2,
      :tags       [:sequence]}
    aoc.year-2024.day-01
  (:require [aoc.helpers.io :as io]
            [aoc.helpers.matrix :as mat]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse
  [input]
  (->> input
       str/split-lines
       (mapv #(mapv parse-long (str/split % #"\s+")))
       mat/transpose))

(defn part-1
  [[left right]]
  (->> (zipmap (sort left) (sort right))
       (map (fn [[a b]] (abs (- b a))))
       (reduce +)))

(defn part-2
  [[left right]]
  (let [freq (frequencies right)]
    (->> left
         (map (fn [i] (* i (get freq i 0))))
         (reduce +))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def input-data (io/read-input-data 2024 1))
  (def input (parse input-data))
  (time (solve input-data))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2024 1))
     (= (solve (io/read-input-data 2024 1))
        [2742123 21328497])) := true)
