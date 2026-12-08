(ns
  ^{:title      "JSAbacusFramework.io",
    :doc        "Module for solving Advent of Code 2015 Day 12 problem.",
    :url        "http://www.adventofcode.com/2015/day/12",
    :difficulty :s,
    :theme      :computers,
    :year       2015,
    :day        12,
    :stars      2,
    :tags       [:json :tree]}
  aoc.year-2015.day-12
  (:require [aoc.helpers.io :as io]
            [cheshire.core :as json]
            [clojure.walk :refer [postwalk]]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn red? [m] (some #((set %) "red") m))

(defn part-1
  [input]
  (reduce + (map parse-long (re-seq #"-?[0-9]+" input))))

(defn part-2
  [input]
  (->> input
       json/decode
       (postwalk #(cond
                    (and (map? %) (red? %)) nil
                    (map? %) (seq %)
                    :else %))
       flatten
       (filter number?)
       (reduce +)))

(def solve (io/generic-solver part-1 part-2 io/line))

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2015 12))

  (time (solve raw-input))
  "</Explore>"
)

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2015 12))
     (= (solve (io/read-input-data 2015 12))
        [119433 68466])) := true)
