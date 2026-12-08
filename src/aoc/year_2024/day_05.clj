(ns
  ^{:title      "Print Queue",
    :doc        "Module for solving Advent of Code 2024 Day 5 problem.",
    :url        "http://www.adventofcode.com/2024/day/5",
    :difficulty :m,
    :theme      :logistics,
    :year       2024,
    :day        5,
    :stars      2,
    :tags       [:graph :jaal :sorting :topological-sort]}
  aoc.year-2024.day-05
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.transform :as tx]
            [jaal.traversal :as trav]))

(set! *warn-on-reflection* true)

(defn parse-each-by
  [sep lines]
  (->> (str/split-lines lines)
       (mapv (comp #(mapv parse-long %)
                   #(str/split % sep)))))

(defn reorder-update
  "Topologically sorts an update using the induced subgraph of active ordering rules."
  [rule-graph pages]
  (let [sub (reduce jaal/add-node
                    (tx/subgraph rule-graph (set pages))
                    pages)]
    [pages (vec (trav/topological-sort sub))]))

(defn parse
  [raw-input]
  (let [[rule-part page-part] (str/split raw-input #"\n\n")
        rule-graph            (jaal/from-edges :directed (parse-each-by #"\|" rule-part))]
    (mapv #(reorder-update rule-graph %)
          (parse-each-by #"," page-part))))

(defn mid-of [coll] (coll (quot (count coll) 2)))

(defn part-1
  [input]
  (->> input
       (keep (fn [[actual fixed]]
               (when (= actual fixed) (mid-of actual))))
       (reduce +)))

(defn part-2
  [input]
  (->> input
       (keep (fn [[actual fixed]]
               (when (not= actual fixed) (mid-of fixed))))
       (reduce +)))

(def solve (io/generic-solver part-1 part-2 parse))

(rcf/tests
 (or (not (io/input-exists? 2024 5))
     (= (solve (io/read-input-data 2024 5))
        [5391 6142])) := true)

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2024 5))

  (def input (parse raw-input))

  (time (solve raw-input))
  "</Explore>")
