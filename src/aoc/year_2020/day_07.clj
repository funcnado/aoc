(ns ^{:title      "Handy Haversacks",
      :doc        "Module for solving Advent of Code 2020 Day 7 problem.",
      :url        "http://www.adventofcode.com/2020/day/7",
      :difficulty :m,
      :theme      :travel,
      :year       2020,
      :day        7,
      :stars      2,
      :tags       [:dag :graph :jaal :traversal]}
    aoc.year-2020.day-07
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.dag :as dag]))

(set! *warn-on-reflection* true)

(defn to-bag-label [bag-str] (keyword (str/replace bag-str #"\s" "-")))

(defn parse-line
  [line]
  (let [[_ src rst] (re-find #"([a-z\s]+) bags contain (.+)" line)
        parent      (to-bag-label src)
        children    (for [part  (str/split rst #", ")
                          :let  [clean (str/trim
                                         (str/replace part #"bags?.?" ""))]
                          :when (not= clean "no other")
                          :let  [[_ cnt bag] (re-find #"(\d+) (.+)" clean)]]
                      [(to-bag-label bag) (parse-long cnt)])]
    [parent children]))

(defn parse
  "Builds a weighted DAG where edge `parent -> child` carries the containment count."
  [raw-input]
  (let [entries (map parse-line (str/split-lines raw-input))
        g       (reduce (fn [acc [parent children]]
                          (reduce (fn [g2 [child cnt]]
                                    (jaal/add-edge g2 parent child cnt))
                            (jaal/add-node acc parent)
                            children))
                  (jaal/directed)
                  entries)]
    (dag/from-graph g)))

(defn part-1
  "Number of bag colors that can eventually contain at least one :shiny-gold bag."
  [d]
  (count (disj (dag/ancestors d :shiny-gold) :shiny-gold)))

(defn part-2
  "Total individual bags required inside a single :shiny-gold bag."
  [d]
  (let [totals (reduce (fn [acc u]
                         (let [sub (reduce (fn [s [v cnt]]
                                             (+ s (* cnt (inc (get acc v 0)))))
                                     0
                                     (dag/successors d u))]
                           (assoc acc u sub)))
                 {}
                 (rseq (vec (dag/topological-sort d))))]
    (get totals :shiny-gold 0)))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2020 7))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2020 7))
     (= (solve (io/read-input-data 2020 7))
        [355 5312])) := true)
