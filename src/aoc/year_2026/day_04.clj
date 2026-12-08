(ns
 ^{:title      "Perilous Pier",
   :doc        "Module for solving Advent of Code 2026 Day 4 problem.",
   :url        "http://www.adventofcode.com/2026/day/4",
   :difficulty :m,
   :theme      :submarine,
   :year       2026,
   :day        4,
   :stars      2,
   :tags       [:string :validation]}
 aoc.year-2026.day-04
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse [raw-input] (io/lines raw-input))

(defn valid-column?
  [^String s p offset]
  (not= ::conflict
        (reduce (fn [^Character seen i]
                  (let [c (.charAt s i)]
                    (cond
                      (= \? c)    seen
                      (nil? seen) c
                      (= seen c)  seen
                      :else       (reduced ::conflict))))
                nil
                (range offset (.length s) p))))

(defn valid-period?
  [^String s p]
  (let [n (.length s)]
    (every? #(valid-column? s p %)
            (range (min p (- n p))))))

(defn min-period
  [s]
  (some #(when (valid-period? s %) %)
        (range 1 (inc (count s)))))

(defn part-1 [lines] (reduce + (map min-period lines)))
(defn part-2 [lines] (min-period (str/join lines)))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2026 4)) 

  (def input (parse raw-input))

  (->> input)

  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2026 4))
     (= (solve (io/read-input-data 2026 4))
        [7960 1681])) := true)
