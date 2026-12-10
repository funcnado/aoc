(ns ^{:title      "Peaceful Parlor",
      :doc        "Module for solving Advent of Code 2026 Day 9 problem.",
      :url        "http://www.adventofcode.com/2026/day/9",
      :difficulty :l,
      :theme      :computers,
      :year       2026,
      :day        9,
      :stars      2,
      :tags       [:backtracking :graph :grid :jaal]}
    aoc.year-2026.day-09
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.connectivity :as conn]
            [jaal.core :as jaal]
            [jaal.grid :as grid]))

(set! *warn-on-reflection* true)

(def ^:private char->dirs
  {\| #{[-1 0] [1 0]},
   \- #{[0 -1] [0 1]},
   \F #{[1 0] [0 1]},
   \7 #{[1 0] [0 -1]},
   \L #{[-1 0] [0 1]},
   \J #{[-1 0] [0 -1]}})

(def ^:private dirs->char (into {} (map (fn [[k v]] [v k]) char->dirs)))

(def ^:private base-time {\| 2, \- 3, \F 5, \7 7, \L 11, \J 13})

(defn parse
  "Builds candidate and fixed undirected circuit graphs from the board grid."
  [raw-input]
  (let [rows         (mapv vec (io/lines (str/trim raw-input)))
        gm           (grid/from-2d rows
                                   {:topology  :rook,
                                    :can-move? (grid/avoiding \#)})
        cols         (:cols gm)
        g0           (grid/to-graph gm)
        cand0        (reduce (fn [g id]
                               (if (= \# (jaal/node-data g id))
                                 (jaal/remove-node g id)
                                 g))
                       g0
                       (jaal/nodes g0))
        fixed0       (reduce (fn [g id]
                               (jaal/add-node g id (jaal/node-data cand0 id)))
                       (jaal/undirected)
                       (jaal/nodes cand0))
        [cand fixed] (reduce
                       (fn [[c f] u]
                         (let [ch (jaal/node-data c u)]
                           (if-let [dirs (char->dirs ch)]
                             (let [[r col] (grid/id->coord u cols)
                                   req     (into #{}
                                                 (map (fn [[dr dc]]
                                                        (grid/coord->id
                                                          (+ ^long r ^long dr)
                                                          (+ ^long col ^long dc)
                                                          cols)))
                                                 dirs)
                                   f'      (reduce #(jaal/add-edge %1 u %2)
                                             f
                                             req)
                                   c'      (reduce (fn [g v]
                                                     (if (contains? req v)
                                                       g
                                                       (jaal/remove-edge g
                                                                         u
                                                                         v)))
                                             c
                                             (jaal/neighbor-ids c u))]
                               [c' f'])
                             [c f])))
                       [cand0 fixed0]
                       (jaal/nodes cand0))]
    {:rows (count rows), :cols cols, :cand cand, :fixed fixed}))

(defn- local-step
  [cand fixed]
  (loop [nodes    (jaal/nodes cand)
         c        cand
         f        fixed
         changed? false]
    (if-let [u (first nodes)]
      (let [c-deg (long (jaal/out-degree c u))
            f-deg (long (jaal/out-degree f u))]
        (cond
          (or (< c-deg 2) (> f-deg 2))  nil
          (and (= c-deg 2) (< f-deg 2)) (let [f'
                                                (reduce #(jaal/add-edge %1 u %2)
                                                  f
                                                  (jaal/neighbor-ids c u))]
                                          (recur (rest nodes) c f' true))
          (and (= f-deg 2) (> c-deg 2)) (let [c'
                                                (reduce
                                                  (fn [g v]
                                                    (if (jaal/has-edge? f u v)
                                                      g
                                                      (jaal/remove-edge g u v)))
                                                  c
                                                  (jaal/neighbor-ids c u))]
                                          (recur (rest nodes) c' f true))
          :else                         (recur (rest nodes) c f changed?)))
      [c f changed?])))

(defn- prune-subloops
  [cand fixed]
  (let [total      (long (jaal/order fixed))
        comps      (conn/connected-components fixed)
        premature? (some (fn [comp]
                           (and (< (count comp) total)
                                (every? #(= 2 (jaal/out-degree fixed %)) comp)))
                         comps)]
    (if premature?
      nil
      (let [node->info    (into {}
                                (mapcat (fn [[cid comp]]
                                          (let [sz (count comp)]
                                            (map (fn [v] [v [cid sz]]) comp)))
                                  (map-indexed vector comps)))
            [c' changed?] (reduce (fn [[c ch?] u]
                                    (let [[cu sz] (node->info u)]
                                      (if (< ^long sz total)
                                        (reduce
                                          (fn [[c2 ch2?] v]
                                            (if (and
                                                  (< ^long u ^long v)
                                                  (not
                                                    (jaal/has-edge? fixed u v))
                                                  (= cu (first (node->info v))))
                                              [(jaal/remove-edge c2 u v) true]
                                              [c2 ch2?]))
                                          [c ch?]
                                          (jaal/neighbor-ids c u))
                                        [c ch?])))
                            [cand false]
                            (jaal/nodes cand))]
        [c' changed?]))))

(defn propagate
  "Runs degree-2 constraint propagation (and optional subloop pruning) to a fixpoint."
  [{:keys [cand fixed]} single-loop?]
  (loop [c cand
         f fixed]
    (when-let [[c1 f1 ch1?] (local-step c f)]
      (if ch1?
        (recur c1 f1)
        (if single-loop?
          (when-let [[c2 ch2?] (prune-subloops c1 f1)]
            (if ch2? (recur c2 f1) {:cand c1, :fixed f1}))
          {:cand c1, :fixed f1})))))

(defn- pick-branch-edge
  [cand fixed]
  (->> (jaal/nodes cand)
       (filter #(> ^long (jaal/out-degree cand %)
                   ^long (jaal/out-degree fixed %)))
       (sort-by #(- ^long (jaal/out-degree cand %)
                    ^long (jaal/out-degree fixed %)))
       (some (fn [u]
               (some (fn [v] (when (not (jaal/has-edge? fixed u v)) [u v]))
                     (jaal/neighbor-ids cand u))))))

(defn solve-single-loop
  "Backtracking search with constraint propagation and subloop pruning to find
   a single Hamiltonian cycle through all non-wall cells."
  [state]
  (when-let [{:keys [cand fixed], :as s} (propagate state true)]
    (if-let [[u v] (pick-branch-edge cand fixed)]
      (or (solve-single-loop {:cand cand, :fixed (jaal/add-edge fixed u v)})
          (solve-single-loop {:cand (jaal/remove-edge cand u v), :fixed fixed}))
      (when (conn/connected? fixed) s))))

(defn deduced-char
  [fixed cols u]
  (when (= 2 (jaal/out-degree fixed u))
    (let [[r c] (grid/id->coord u cols)
          dirs  (into #{}
                      (map (fn [v]
                             (let [[r2 c2] (grid/id->coord v cols)]
                               [(- ^long r2 ^long r) (- ^long c2 ^long c)])))
                      (jaal/neighbor-ids fixed u))]
      (dirs->char dirs))))

(defn print-time
  [fixed cols]
  (reduce (fn [acc u]
            (if-let [ch (deduced-char fixed cols u)]
              (let [[r c] (grid/id->coord u cols)]
                (+ ^long acc
                   (* ^long (base-time ch) (+ 1 ^long r (* 1000 ^long c)))))
              acc))
    0
    (jaal/nodes fixed)))

(defn render-board
  [{:keys [rows cols]} fixed]
  (str/join "\n"
            (for [r (range rows)]
              (apply str
                (for [c    (range cols)
                      :let [id (grid/coord->id r c cols)]]
                  (if (jaal/has-node? fixed id)
                    (or (deduced-char fixed cols id) \.)
                    \#))))))

(defn part-1
  "Print time of all traces deducible by local degree-2 propagation."
  [board]
  (let [{:keys [fixed]} (or (propagate board false)
                            (throw (ex-info "No valid degree-2 assignment found"
                                            {})))]
    (print-time fixed (:cols board))))

(defn part-2
  "Print time of the full board resolved into a single continuous loop."
  [board]
  (let [{:keys [fixed]}
          (or (solve-single-loop board)
              (throw (ex-info "No valid single-loop assignment found" {})))]
    (print-time fixed (:cols board))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2026 9))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2026 9))
     (= (solve (io/read-input-data 2026 9))
        [7975420938 8776924393])) := true)
