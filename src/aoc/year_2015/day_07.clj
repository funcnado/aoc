(ns
  ^{:title      "Some Assembly Required",
    :doc        "Module for solving Advent of Code 2015 Day 7 problem.",
    :url        "http://www.adventofcode.com/2015/day/7",
    :difficulty :m,
    :theme      :computers,
    :year       2015,
    :day        7,
    :stars      2,
    :tags       [:graph :jaal :topological-sort]}
  aoc.year-2015.day-07
  (:require [aoc.helpers.io :as io]
            [clojure.core.match :refer [match]]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.traversal :as trav]))

(set! *warn-on-reflection* true)

(defn numeric-string? [s] (boolean (re-matches #"\d+" s)))

(defn bit-not-16 [n] (bit-and (bit-not n) 0xFFFF))

(defn evaluate
  [k params table]
  (letfn [(at [tab a] (if (numeric-string? a) (parse-long a) (tab a)))]
    (if-let [assigned-val (table k)]
      assigned-val
      (match params
        [:val a]    a
        [:assign a] (table a)
        [f a]       (f (at table a))
        [f a b]     (f (at table a)
                       (at table b))))))

(defn parse-rule
  [tokens]
  (match tokens
    [a "AND" b]    [[bit-and a b] #{a b}]
    [a "OR" b]     [[bit-or a b] #{a b}]
    [a "LSHIFT" b] [[bit-shift-left a b] #{a b}]
    [a "RSHIFT" b] [[bit-shift-right a b] #{a b}]
    ["NOT" a]      [[bit-not-16 a] #{a}]
    [a]            (if (numeric-string? a)
                     [[:val (parse-long a)] #{}]
                     [[:assign a] #{a}])))

(defn parse
  "Builds a directed dependency graph where node data holds each wire's gate rule."
  [raw-input]
  (let [entries (io/lines (fn [line]
                            (let [[lhs [rhs]] (map #(str/split % #"\s+")
                                                   (str/split line #" -> "))]
                              [rhs (parse-rule lhs)]))
                          raw-input)
        g0      (reduce (fn [g [wire [params _]]] (jaal/add-node g wire params))
                        (jaal/directed)
                        entries)
        g       (reduce (fn [g [wire [_ deps]]]
                          (reduce (fn [acc dep]
                                    (if (numeric-string? dep)
                                      acc
                                      (jaal/add-edge acc dep wire 1)))
                                  g
                                  deps))
                        g0
                        entries)]
    {:graph g
     :order (trav/topological-sort g)}))

(defn build-signal-table
  [{:keys [graph order]} init]
  (reduce (fn [table wire]
            (assoc table wire (evaluate wire (jaal/node-data graph wire) table)))
          init
          order))

(defn solve
  [raw-input]
  (let [input  (parse raw-input)
        part-1 (get (build-signal-table input {}) "a")
        part-2 (get (build-signal-table input {"b" part-1}) "a")]
    [part-1 part-2]))

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2015 7))

  (def input (parse raw-input))

  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2015 7))
     (= (solve (io/read-input-data 2015 7))
        [46065 14134])) := true)
