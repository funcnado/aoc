(ns ^{:title      "High-Entropy Passphrases",
      :doc        "Module for solving Advent of Code 2017 Day 4 problem.",
      :url        "http://www.adventofcode.com/2017/day/4",
      :difficulty :xs,
      :theme      :security,
      :year       2017,
      :day        4,
      :stars      2,
      :tags       [:frequency :string]}
    aoc.year-2017.day-04
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse
  [input]
  (->> input
       (io/lines #(str/split % #" "))))

(defn valid?
  [word-freq]
  (->> (vals word-freq)
       (into #{})
       (= #{1})))

(defn has-anagram?
  [words]
  (->> words
       (map (comp #(apply str %) sort))
       frequencies
       valid?))

(defn part-1
  [input]
  (->> input
       (map frequencies)
       (filter valid?)
       count))

(defn part-2
  [input]
  (->> input
       (filter has-anagram?)
       count))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def input-data (io/read-input-data 2017 4))
  (def input (parse input-data))
  (time (solve input-data))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2017 4))
     (= (solve (io/read-input-data 2017 4))
        [455 186])) := true)
