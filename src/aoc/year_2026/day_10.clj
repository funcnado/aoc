(ns
 ^{:title      "Icy Expanse"
   :doc        "Module for solving Advent of Code 2026 Day 10 problem."
   :url        "https://adventofcode.com/2026/day/10"
   :difficulty :xl
   :theme      :travel
   :year       2026
   :day        10
   :stars      2
   :tags       [:graph :grid :matching :search :jaal :slow]}
 aoc.year-2026.day-10
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.grid :as grid]
            [jaal.matching :as matching]
            [jaal.pathfinding :as pf]))

(set! *warn-on-reflection* true)

(defn parse
  [raw-input]
  (->> (str/split (str/trim raw-input) #"\n\s*\n")
       (mapv #(mapv vec (io/lines (str/trim %))))))

(defn- min-instructions
  [rows]
  (let [g        (-> (grid/from-2d rows {:can-move? (grid/avoiding \#)})
                     grid/to-graph)
        ids      (fn [ch]
                   (filter #(= ch (jaal/node-data g %)) (jaal/nodes g)))
        shelters (ids \S)
        bip      (reduce (fn [bg r]
                           (let [dist (pf/single-source-distances g r)]
                             (reduce (fn [bg s]
                                       (if-let [d (dist s)]
                                         (jaal/add-edge bg [:robot r] [:shelter s] d)
                                         bg))
                                     bg
                                     shelters)))
                         (jaal/undirected)
                         (ids \@))]
    (:total-weight (matching/hungarian bip))))

(defn part-1
  [regions]
  (->> regions
       (map min-instructions)
       (reduce *)))

(defn- broadcast-instructions
  [rows]
  (let [cols     (count (first rows))
        g        (-> (grid/from-2d rows {:can-move? (grid/avoiding \#)})
                     grid/to-graph)
        ids      (fn [ch]
                   (filter #(= ch (jaal/node-data g %)) (jaal/nodes g)))
        shelters (set (ids \S))
        deltas   [1 -1 cols (- cols)]
        step     (fn [robots delta]
                   (->> (if (pos? delta) (rseq robots) robots)
                        (reduce (fn [occ r]
                                  (let [t (+ r delta)]
                                    (if (and (jaal/has-edge? g r t)
                                             (not (contains? occ t)))
                                      (conj occ t)
                                      (conj occ r))))
                                #{})
                        sort
                        vec))
        ;; Admissible heuristic: each broadcast moves a robot at most one
        ;; cell, so the farthest robot from its nearest shelter bounds the cost.
        nearest  (reduce (fn [m s]
                           (merge-with min m (pf/single-source-distances g s)))
                         {}
                         shelters)
        h        (fn [robots] (reduce max 0 (map #(get nearest % 0) robots)))
        succ     (fn [robots]
                   (for [d deltas] [(step robots d) 1]))]
    (:weight (pf/implicit-a-star (vec (sort (ids \@)))
                                 succ
                                 #(every? shelters %)
                                 h))))

(defn part-2
  [regions]
  (->> regions
       (map broadcast-instructions)
       (reduce *)))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2026 10))

  (def input (parse raw-input))

  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2026 10))
     (= (solve (io/read-input-data 2026 10)) [32286965760 669222000])) := true)
