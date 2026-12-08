(ns
  ^{:title      "Foggy Forest",
    :doc        "Module for solving Advent of Code 2026 Day 3 problem.",
    :url        "http://www.adventofcode.com/2026/day/3",
    :difficulty :m,
    :theme      :nature,
    :year       2026,
    :day        3,
    :stars      2,
    :tags       [:grid]}
  aoc.year-2026.day-03
  (:require [aoc.helpers.io :as io]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse [raw-input] (io/lines raw-input))

(defn tree-cols
  [row]
  (into [] (keep-indexed (fn [idx ch] (when (= \# ch) idx)) row)))

(defn part-1
  [grid]
  (count
   (let [h (count grid)]
     (for [r      (range h)
           :let   [cols (tree-cols (grid r))
                   n    (count cols)]
           i      (range n)
           :let   [c1 (cols i)]
           j      (range (inc i) n)
           :let   [c2 (cols j)
                   s  (- c2 c1)]
           :while (< (+ r s) h)
           :let   [bottom (grid (+ r s))]
           :when  (and (= \# (nth bottom c1))
                       (= \# (nth bottom c2)))]
       1))))

(defn part-2
  [grid]
  (let [h     (count grid)
        trees (vec (for [r     (range h)
                         c     (range (count (grid r)))
                         :when (= \# (nth (grid r) c))]
                     [r c]))
        n     (count trees)]
    (count
     (for [i      (range n)
           :let   [[r1 c1] (trees i)]
           j      (range (inc i) n)
           :let   [[r2 c2] (trees j)
                   dr      (- r2 r1)]
           :while (<= dr c1)
           :let   [dc (- c2 c1)]
           :when  (and (pos? dc)
                       (< (+ r2 dc) h)
                       (= \#
                          (nth (grid (+ r1 dc))
                               (- c1
                                  dr)))
                       (= \#
                          (nth (grid (+ r2 dc))
                               (- c2
                                  dr))))]
       1))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2026 3))

  (def input (parse raw-input))

  (->> input)

  (time (solve raw-input))
  "</Explore>"
)

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2026 3))
     (= (solve (io/read-input-data 2026 3))
        [275 906])) := true)
