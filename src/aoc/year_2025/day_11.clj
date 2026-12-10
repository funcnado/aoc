(ns ^{:title      "Reactor",
      :doc        "Module for solving Advent of Code 2025 Day 11 problem.",
      :url        "http://www.adventofcode.com/2025/day/11",
      :difficulty :m,
      :theme      :logistics,
      :year       2025,
      :day        11,
      :stars      2,
      :tags       [:dag :dynamic-programming :graph :jaal]}
    aoc.year-2025.day-11
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.dag :as dag]))

(set! *warn-on-reflection* true)

(defn parse
  "Builds a directed acyclic graph of reactor device connections."
  [raw-input]
  (let [edges (for [line (io/lines raw-input)
                    :let [[src dsts] (str/split line #":\s+")]
                    dst  (str/split dsts #" ")]
                [src dst 1])]
    (dag/from-graph (jaal/from-edges :directed edges))))

(defn part-1 [d] (dag/path-count d "you" "out"))

(defn part-2
  [d]
  (let [svr-dac (* (dag/path-count d "svr" "dac")
                   (dag/path-count d "dac" "fft")
                   (dag/path-count d "fft" "out"))
        svr-fft (* (dag/path-count d "svr" "fft")
                   (dag/path-count d "fft" "dac")
                   (dag/path-count d "dac" "out"))]
    (+ svr-dac svr-fft)))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2025 11))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2025 11))
     (= (solve (io/read-input-data 2025 11))
        [428 331468292364745])) := true)
