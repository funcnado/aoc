(ns ^{:title      "Haunted Wasteland",
      :doc        "Module for solving Advent of Code 2023 Day 8 problem.",
      :url        "http://www.adventofcode.com/2023/day/8",
      :difficulty :l,
      :theme      :nature,
      :year       2023,
      :day        8,
      :stars      2,
      :tags       [:lcm :map :tricky]}
    aoc.year-2023.day-08
  (:require [aoc.helpers.io :as io]
            [fastmath.core :as math]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse-edges
  [edges]
  (->> (re-find #"(...) = \((...), (...)\)" edges)
       rest
       ((fn [[key left right]] [key {:L left, :R right}]))))

(defn parse
  "Parse raw string input into a processable data structure"
  [raw-input]
  (let [[dirs & [_ & edges]] (str/split-lines raw-input)
        dirs  (map (comp keyword str) dirs)
        graph (->> edges
                   (map parse-edges)
                   (into {}))]
    [dirs graph]))

(defn steps-until
  [term? start [dirs graph]]
  (letfn [(step [dir src] ((graph src) dir))]
    (->> (cycle dirs)
         (reduce (fn [[n src] dir]
                   (let [dst (step dir src)]
                     (if (term? dst) (reduced n) [(inc n) dst])))
           [1 start]))))

(def part-1 (partial steps-until #{"ZZZ"} "AAA"))

(defn part-2
  [input]
  (let [srcs  (filter #(str/ends-with? % "A") (keys (last input)))
        term? #(str/ends-with? % "Z")]
    (reduce (fn [lcm src] (math/lcm (steps-until term? src input) lcm))
      1
      srcs)))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2023 8))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2023 8))
     (= (solve (io/read-input-data 2023 8))
        [20093 22103062509257])) := true)
