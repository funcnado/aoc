(ns ^{:title      "Snowverload",
      :doc        "Module for solving Advent of Code 2023 Day 25 problem.",
      :url        "http://www.adventofcode.com/2023/day/25",
      :difficulty :l,
      :theme      :logistics,
      :year       2023,
      :day        25,
      :stars      2,
      :tags       [:graph :jaal :min-cut :partition]}
    aoc.year-2023.day-25
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.flow :as flow]))

(set! *warn-on-reflection* true)

(defn parse
  "Builds an undirected unit-capacity graph from component wiring lines."
  [raw-input]
  (let [edges (for [line (str/split-lines raw-input)
                    :let [[u & vs] (remove str/blank? (str/split line #":|\s"))]
                    v    vs]
                [u v 1])]
    (jaal/from-edges :undirected edges)))

(defn part-1
  "Finds the exact 3-edge minimum cut deterministically via Dinic s-t min-cut."
  [g]
  (let [[s & targets] (jaal/nodes g)
        {:keys [source-side sink-side]}
          (some (fn [t]
                  (let [cut (flow/s-t-min-cut g s t)]
                    (when (= 3 (:cut-value cut)) cut)))
                targets)]
    (* (count source-side) (count sink-side))))

(defn solve [raw-input] [(part-1 (parse raw-input)) :🎉])

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2023 25))
  (def graph (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2023 25))
     (= (solve (io/read-input-data 2023 25))
        [558376 :🎉])) := true)
