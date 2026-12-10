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
  (:require [aoc.helpers.io :as io]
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
  "Builds a directed graph where edges point `dependency -> dependent`
   and each node's data holds the vector of rules defining it."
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
  "Parses location rules and builds their dependency graph."
  [raw-input]
  (let [rules (parse-rules raw-input)]
    {:rules rules, :graph (build-dependency-graph rules)}))

(defn resolve-dag
  "Extracts the ancestor cone of `target` using O(1) `transpose` + `bfs`,
   induces the subgraph via `filter-nodes-indexed`, lifts it into an enforced
   `jaal.dag/DAG`, and evaluates coordinates in topological order."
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
    :at      {:coeffs {name 1}, :rx (:x rule), :ry (:y rule)}
    :from    {:coeffs (if (= name (:ref rule)) {} {name 1, (:ref rule) -1}),
              :rx     (:dx rule),
              :ry     (:dy rule)}
    :between (let [c (-> {name 2}
                         (update (:a rule) (fnil - 0) 1)
                         (update (:b rule) (fnil - 0) 1))]
               {:coeffs (into {} (remove #(zero? (val %)) c)), :rx 0, :ry 0})))

(defn- combine-coeffs
  [c1 factor c2 skip-var]
  (reduce-kv (fn [acc k v]
               (if (= k skip-var)
                 acc
                 (let [nv (- (get acc k 0) (* factor v))]
                   (if (zero? nv) (dissoc acc k) (assoc acc k nv)))))
             c1
             c2))

(defn- reduce-eq
  [eq pivots]
  (loop [{:keys [coeffs rx ry], :as cur} eq]
    (if-let [hit (some #(when (contains? pivots %) %) (keys coeffs))]
      (let [factor (get coeffs hit)
            piv    (get pivots hit)]
        (recur {:coeffs (combine-coeffs (dissoc coeffs hit)
                                        factor
                                        (:coeffs piv)
                                        hit),
                :rx     (- rx (* factor (:rx piv))),
                :ry     (- ry (* factor (:ry piv)))}))
      cur)))

(defn- solve-sparse-rref
  "Exact sparse Gauss-Jordan elimination over Clojure rationals, solving both
   X and Y coordinates simultaneously. Uses a reverse index `var -> pivot-vars`
   for fast sparse back-substitution."
  [equations target]
  (loop [rem-eqs equations
         pivots  {}
         var->ps {}]
    (if-let [raw (first rem-eqs)]
      (let [{:keys [coeffs rx ry]} (reduce-eq raw pivots)]
        (if (empty? coeffs)
          (if (and (zero? rx) (zero? ry))
            (recur (rest rem-eqs) pivots var->ps)
            (throw (ex-info "Inconsistent linear system" {:rx rx, :ry ry})))
          ;; Prefer pivoting on non-target variables first
          (let [pvar      (or (first (remove #(= % target) (keys coeffs)))
                              target)
                pval      (get coeffs pvar)
                norm-c    (into {} (map (fn [[k v]] [k (/ v pval)]) coeffs))
                norm      {:coeffs norm-c, :rx (/ rx pval), :ry (/ ry pval)}
                ;; Back-substitute pvar out of all existing pivots that
                ;; mention it
                [pivots' var->ps']
                  (reduce
                    (fn [[ps idx] ov]
                      (let [{:keys [coeffs rx ry]} (get ps ov)]
                        (if-let [f (get coeffs pvar)]
                          (let [new-c  (combine-coeffs (dissoc coeffs pvar)
                                                       f
                                                       norm-c
                                                       pvar)
                                old-ks (set (keys coeffs))
                                new-ks (set (keys new-c))
                                idx1   (reduce #(update %1 %2 disj ov)
                                         idx
                                         (remove new-ks old-ks))
                                idx2   (reduce
                                         #(update %1 %2 (fnil conj #{}) ov)
                                         idx1
                                         (remove old-ks new-ks))]
                            [(assoc ps
                               ov {:coeffs new-c,
                                   :rx     (- rx (* f (:rx norm))),
                                   :ry     (- ry (* f (:ry norm)))}) idx2])
                          [ps idx])))
                    [pivots var->ps]
                    (get var->ps pvar))
                pivots''  (assoc pivots' pvar norm)
                var->ps'' (reduce (fn [idx k]
                                    (if (= k pvar)
                                      idx
                                      (update idx k (fnil conj #{}) pvar)))
                            var->ps'
                            (keys norm-c))]
            (recur (rest rem-eqs) pivots'' var->ps''))))
      pivots)))

(defn solve-component
  "Isolates `target`'s connected component in the undirected constraint graph
   via `jaal.transform/to-undirected` + `jaal.traversal/bfs`, then solves its
   exact linear system via sparse RREF."
  [g rules target]
  (let [comp-nodes (set (trav/bfs (tx/to-undirected g) target))
        comp-rules (filter #(contains? comp-nodes (:name %)) rules)
        pivots     (solve-sparse-rref (map rule->equation comp-rules) target)
        piv        (get pivots target)]
    (when-not (and piv (= 1 (count (:coeffs piv))))
      (throw (ex-info (str target " is not uniquely determined") {:pivot piv})))
    {:component-size (count comp-nodes),
     :equations      (count comp-rules),
     :target         [(:rx piv) (:ry piv)]}))

(defn part-1
  "Finds the `x,y` coordinates of `SHOVEL` via topological evaluation."
  [{:keys [graph]}]
  (let [[x y] (:target (resolve-dag graph "SHOVEL"))] (str x "," y)))

(defn part-2
  "Finds the `x,y` coordinates of `X` via sparse exact-rational RREF."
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
