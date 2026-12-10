(ns ^{:title      "Lava Flows",
      :doc        "Module for solving Advent of Code 2026 Day 7 problem.",
      :url        "http://www.adventofcode.com/2026/day/7",
      :difficulty :l,
      :theme      :nature,
      :year       2026,
      :day        7,
      :stars      2,
      :tags       [:dag :graph :jaal :math :parsing :topological-sort]}
    aoc.year-2026.day-07
  (:require [aoc.algorithms.linear-algebra :as la]
            [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [instaparse.core :as insta]
            [jaal.core :as jaal]
            [jaal.dag :as dag]
            [jaal.transform :as tx]
            [jaal.traversal :as trav]))

(set! *warn-on-reflection* true)

(def rule-parser
  (insta/parser
    "lines   = line (<#'\\r?\\n'> line)*
    <line>  = at | from | between
    at      = name <' is at '> num <','> num
    from    = name <' is '> num <','> num <' from '> name
    between = name <' is between '> name <' and '> name
    name    = #'[A-Z]+'
    num     = #'[+-]?\\d+'"))

(defn parse-rules
  [raw-input]
  (let [tree (rule-parser (str/trim raw-input))]
    (when (insta/failure? tree)
      (throw (ex-info (pr-str (insta/get-failure tree)) {:failure tree})))
    (insta/transform
      {:name    identity,
       :num     parse-long,
       :at      (fn [name x y] {:op :at, :name name, :x x, :y y}),
       :from    (fn [name dx dy ref]
                  {:op :from, :name name, :dx dx, :dy dy, :ref ref}),
       :between (fn [name a b] {:op :between, :name name, :a a, :b b}),
       :lines   vector}
      tree)))

(defn build-dependency-graph
  [rules]
  (reduce (fn [g {:keys [op name], :as rule}]
            (let [g' (tx/update-node g name [rule] #(conj (or % []) rule))]
              (case op
                :at      g'
                :from    (jaal/add-edge g' (:ref rule) name)
                :between (-> g'
                             (jaal/add-edge (:a rule) name)
                             (jaal/add-edge (:b rule) name)))))
    (jaal/directed)
    rules))

(defn parse
  [raw-input]
  (let [rules (parse-rules raw-input)]
    {:rules rules, :graph (build-dependency-graph rules)}))

(defn resolve-dag
  [g target]
  (let [cone   (set (trav/bfs (jaal/transpose g) target))
        sub    (tx/filter-nodes-indexed g (fn [id _] (contains? cone id)))
        d      (dag/from-graph! sub)
        g-dag  (dag/to-graph d)
        coords (reduce
                 (fn [acc node]
                   (let [node-rules (jaal/node-data g-dag node)
                         _ (when-not (= 1 (count node-rules))
                             (throw (ex-info "Expected unique rule in DAG cone"
                                             {:node node, :rules node-rules})))
                         rule       (first node-rules)
                         xy         (case (:op rule)
                                      :at      [(:x rule) (:y rule)]
                                      :from    (let [[x y] (acc (:ref rule))]
                                                 [(+ x (:dx rule))
                                                  (+ y (:dy rule))])
                                      :between (let [[x1 y1] (acc (:a rule))
                                                     [x2 y2] (acc (:b rule))]
                                                 [(/ (+ x1 x2) 2)
                                                  (/ (+ y1 y2) 2)]))]
                     (assoc acc node xy)))
                 {}
                 (dag/topological-sort d))]
    {:dag d, :coords coords, :target (coords target)}))

(defn- rule->equation
  [{:keys [op name], :as rule}]
  (case op
    :at      {:coeffs {name 1}, :rhs [(:x rule) (:y rule)]}
    :from    {:coeffs (if (= name (:ref rule)) {} {name 1, (:ref rule) -1}),
              :rhs    [(:dx rule) (:dy rule)]}
    :between (let [c (-> {name 2}
                         (update (:a rule) (fnil - 0) 1)
                         (update (:b rule) (fnil - 0) 1))]
               {:coeffs c, :rhs [0 0]})))

(defn solve-component
  [g rules target]
  (let [comp-nodes (set (trav/bfs (tx/to-undirected g) target))
        comp-rules (filter #(contains? comp-nodes (:name %)) rules)
        solved     (la/solve-system (map rule->equation comp-rules)
                                    {:defer-vars [target]})
        xy         (get solved target)]
    (when-not xy
      (throw (ex-info (str target " is not uniquely determined")
                      {:target target})))
    {:component-size (count comp-nodes),
     :equations      (count comp-rules),
     :target         xy}))

(defn part-1
  [{:keys [graph]}]
  (let [[x y] (:target (resolve-dag graph "SHOVEL"))] (str x "," y)))

(defn part-2
  [{:keys [graph rules]}]
  (let [[x y] (:target (solve-component graph rules "X"))] (str x "," y)))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2026 7))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2026 7))
     (= (solve (io/read-input-data 2026 7))
        ["11830,11144" "12567,15474"])) := true)
