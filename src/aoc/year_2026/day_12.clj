(ns ^{:title      "Unfathomable Workshop",
      :doc        "Module for solving Advent of Code 2026 Day 12 problem.",
      :url        "https://adventofcode.com/2026/day/12",
      :difficulty :l,
      :theme      :logistics,
      :year       2026,
      :day        12,
      :stars      2,
      :tags       [:dynamic-programming :graph :grid :jaal :recursion]}
 aoc.year-2026.day-12
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.grid :as grid]
            [jaal.pathfinding :as pf]))

(set! *warn-on-reflection* true)

(def ^:private dirs [:n :s :w :e])

(defn- parse-room-block
  [block]
  (let [[header & body] (remove str/blank? (str/split-lines block))
        [_ id]    (re-find #"Room \"(.)\"" header)
        n         (quot (count body) 2)
        [rec mun] (split-at n body)]
    [(first id) {:recursive (mapv vec rec), :mundane (mapv vec mun)}]))

(defn parse
  [raw-input]
  (->> (str/split raw-input #"(?m)^(?=Room )")
       (remove str/blank?)
       (into {} (map parse-room-block))))

(defn- door-distances
  "Computes shortest distances between unordered doorway pairs in `g`
   as a vector of `[dir-a dir-b dist]` triples."
  [g door-nodes]
  (vec (for [[a & rest-dirs] (take 3 (iterate rest dirs))
             :let  [dist (pf/single-source-distances g (door-nodes a))]
             b     rest-dirs
             :let  [d (dist (door-nodes b))]
             :when d]
         [a b d])))

(defn- mundane-doors
  [grid-2d]
  (let [{:keys [graph rows cols]} (grid/from-2d grid-2d
                                                {:can-move? (grid/walkable \.)})
        mid-r (quot rows 2)
        mid-c (quot cols 2)]
    (door-distances graph
                    {:n (grid/coord->id 0 mid-c cols),
                     :s (grid/coord->id (dec rows) mid-c cols),
                     :w (grid/coord->id mid-r 0 cols),
                     :e (grid/coord->id mid-r (dec cols) cols)})))

(defn- build-grid-graph
  "Builds an undirected doorway graph over a recursive room grid using
   the precomputed `[dir-a dir-b dist]` doorway edges of each child room."
  [room-grid child-edges]
  (let [n (count room-grid)]
    (jaal/add-edges
     (jaal/undirected)
     (for [r    (range n)
           c    (range n)
           edge (concat (for [[a b d] (child-edges (get-in room-grid [r c]))]
                          [[r c a] [r c b] d])
                        (when (< (inc c) n) [[[r c :e] [r (inc c) :w] 1]])
                        (when (< (inc r) n) [[[r c :s] [(inc r) c :n] 1]]))]
       edge))))

(defn- pmap-vals [m f] (into {} (pmap (fn [[k v]] [k (f v)]) m)))

(defn- expand-level
  [rooms child-edges]
  (pmap-vals rooms
             (fn [{:keys [recursive]}]
               (let [n   (count recursive)
                     mid (quot n 2)]
                 (door-distances (build-grid-graph recursive child-edges)
                                 {:n [0 mid :n],
                                  :s [(dec n) mid :s],
                                  :w [mid 0 :w],
                                  :e [mid (dec n) :e]})))))

(defn- fewest-steps
  [rooms expansions]
  (let [base-edges  (pmap-vals rooms (comp mundane-doors :mundane))
        child-edges (nth (iterate #(expand-level rooms %) base-edges)
                         expansions)
        root-grid   (get-in rooms [\T :recursive])
        n           (count root-grid)
        g           (jaal/add-edges (build-grid-graph root-grid child-edges)
                                    (mapcat (fn [r] [[:start [r 0 :w] 0]
                                                     [[r (dec n) :e] :end 0]])
                                            (range n)))]
    (:weight (pf/dijkstra g :start :end))))

(defn part-1 [rooms] (fewest-steps rooms 8))

(defn part-2 [_rooms] :🎉)

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2026 12))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 "Puzzle input (skipped when local input file is absent, e.g. in CI)"
 (or (not (io/input-exists? 2026 12))
     (= (solve (io/read-input-data 2026 12)) [993937559795074 :🎉])) := true)
