(ns
  ^{:title      "Recursive Circus",
    :doc        "Module for solving Advent of Code 2017 Day 7 problem.",
    :url        "http://www.adventofcode.com/2017/day/7",
    :difficulty :m,
    :theme      :computers,
    :year       2017,
    :day        7,
    :stars      2,
    :tags       [:frequency :graph :jaal :tree]}
  aoc.year-2017.day-07
  (:require [aoc.helpers.io :as io]
            [clojure.core.match :refer [match]]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.property :as prop]
            [jaal.traversal :as trav]))

(set! *warn-on-reflection* true)

(defn parse-disc
  [line]
  (let [to-weight #(parse-long (second (re-find #"\((\d+)\)" %)))
        list-deps #(-> % (str/replace #"\s*->\s*" "") (str/split #",\s*"))]
    (match (str/split line #"\s+" 3)
      [name weight deps] [name (to-weight weight) (list-deps deps)]
      [name weight]      [name (to-weight weight) []])))

(defn parse
  "Builds a directed arborescence where each node's data is its own weight."
  [raw-input]
  (let [discs (io/lines parse-disc raw-input)
        g0    (reduce (fn [g [name weight _]] (jaal/add-node g name weight))
                      (jaal/directed)
                      discs)]
    (reduce (fn [g [name _ deps]]
              (reduce (fn [acc dep] (jaal/add-edge acc name dep 1)) g deps))
            g0
            discs)))

(defn part-1
  "Unique root of the directed program tree."
  [g]
  (prop/arborescence-root g))

(defn subtree-weights
  "Bottom-up total tower weights in reverse topological order (O(V))."
  [g]
  (reduce (fn [totals u]
            (let [own  (long (jaal/node-data g u))
                  kids (reduce (fn [s v] (+ s (long (totals v))))
                               0
                               (jaal/successor-ids g u))]
              (assoc totals u (+ own kids))))
          {}
          (rseq (vec (trav/topological-sort g)))))

(defn part-2
  "Walks from the root down the uniquely unbalanced branch to find the corrected weight."
  [g root]
  (let [totals (subtree-weights g)]
    (loop [u    root
           diff 0]
      (let [kids   (jaal/successor-ids g u)
            groups (group-by totals kids)
            odd-g  (first (filter #(= 1 (count (val %))) groups))
            ok-g   (first (filter #(> (count (val %)) 1) groups))]
        (if (and odd-g ok-g)
          (recur (first (val odd-g))
                 (- (long (key ok-g)) (long (key odd-g))))
          (+ (long (jaal/node-data g u)) diff))))))

(defn solve
  [raw-input]
  (let [g    (parse raw-input)
        root (part-1 g)]
    [root (part-2 g root)]))

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2017 7))

  (def input (parse raw-input))

  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2017 7))
     (= (solve (io/read-input-data 2017 7))
        ["hmvwl" 1853])) := true)
