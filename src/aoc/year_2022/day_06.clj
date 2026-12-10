(ns ^{:title      "Tuning Trouble",
      :doc        "Module for solving Advent of Code 2022 Day 6 problem.",
      :url        "http://www.adventofcode.com/2022/day/6",
      :difficulty :s,
      :theme      :communications,
      :year       2022,
      :day        6,
      :stars      2,
      :tags       [:sliding-window]}
    aoc.year-2022.day-06
  (:require [aoc.helpers.io :as io]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(def parse vec)

(defn start-of-packet
  [len buffer]
  (letfn [(unique? [xs] (= (count xs) (count (into #{} xs))))]
    (loop [start  0
           marker len]
      (let [prefix (subvec buffer start marker)]
        (if (unique? prefix) marker (recur (inc start) (inc marker)))))))

(def part-1 (partial start-of-packet 4))
(def part-2 (partial start-of-packet 14))
(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2022 6))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2022 6))
     (= (solve (io/read-input-data 2022 6))
        [1651 3837])) := true)
