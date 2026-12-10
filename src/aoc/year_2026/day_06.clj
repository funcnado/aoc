(ns ^{:title      "Obscured Airfield",
      :doc        "Module for solving Advent of Code 2026 Day 6 problem.",
      :url        "http://www.adventofcode.com/2026/day/6",
      :difficulty :m,
      :theme      :travel,
      :year       2026,
      :day        6,
      :stars      2,
      :tags       [:geometry :graph :grid :jaal :traversal]}
    aoc.year-2026.day-06
  (:require [aoc.helpers.io :as io]
            [hyperfiddle.rcf :as rcf]
            [jaal.core :as jaal]
            [jaal.traversal :as trav]))

(set! *warn-on-reflection* true)

(def ^:private default-pins {1 [47 30], 2 [29 59], 3 [56 35]})

(def ^:private default-target-id 2026)

(defn- bfs-distances
  [g start]
  (persistent! (trav/fold-walk g
                               start
                               (transient {})
                               (fn [acc node {:keys [depth]}]
                                 [:continue (assoc! acc node depth)]))))

(defn reconstruct-grid
  "Reconstructs local `[r c]` grid coordinates for every node from BFS distances
   anchored at two adjacent corners of the square grid."
  [g]
  (let [n       (Math/round (Math/sqrt (double (jaal/order g))))
        corners (filter #(= 2 (jaal/out-degree g %)) (jaal/nodes g))
        c0      (first corners)
        d0      (bfs-distances g c0)
        c1      (first (filter #(= (dec n) (d0 %)) (rest corners)))
        d1      (bfs-distances g c1)]
    {:n      n,
     :coords (into {}
                   (for [v    (jaal/nodes g)
                         :let [a (long (d0 v))
                               b (long (d1 v))
                               r (quot (+ a b (- (dec n))) 2)
                               c (quot (+ a (- b) (dec n)) 2)]]
                     [v [r c]]))}))

(defn parse
  "Parses the airfield light adjacency list and reconstructs its local grid."
  [raw-input]
  (->> (io/lines raw-input)
       (mapcat (fn [line]
                 (let [[src & dsts] (io/collect-uints line)]
                   (map #(vector src %) dsts))))
       (jaal/from-edges :undirected)
       reconstruct-grid))

(defn part-1
  "Returns the light ID sitting at the exact center of the odd-sided square grid."
  [{:keys [n coords]}]
  (let [mid [(quot ^long n 2) (quot ^long n 2)]]
    (some (fn [[node pos]] (when (= pos mid) node)) coords)))

(def ^:private symmetries
  "All 8 rigid transformations of a square grid (D4: 4 rotations x 2 reflections)."
  [(fn [[r c]] [r c]) (fn [[r c]] [r (- ^long c)]) (fn [[r c]] [(- ^long r) c])
   (fn [[r c]] [(- ^long r) (- ^long c)]) (fn [[r c]] [c r])
   (fn [[r c]] [c (- ^long r)]) (fn [[r c]] [(- ^long c) r])
   (fn [[r c]] [(- ^long c) (- ^long r)])])

(defn locate-light
  "Aligns the local grid to global airfield coordinates using `pins` and returns
   the `[x y]` coordinate of `target-id`."
  [{:keys [coords]} pins target-id]
  (let [[[a-id [ax ay]] & rest-pins] (seq pins)
        a-local (coords a-id)
        align   (some (fn [sym]
                        (let [[tx ty] (sym a-local)
                              dx      (- ^long ax ^long tx)
                              dy      (- ^long ay ^long ty)
                              f       (fn [p]
                                        (let [[u v] (sym p)]
                                          [(+ ^long u dx) (+ ^long v dy)]))]
                          (when (every? (fn [[id expected]]
                                          (= expected (f (coords id))))
                                        rest-pins)
                            f)))
                      symmetries)]
    (when-not align
      (throw (ex-info "No grid orientation matches all anchor pins"
                      {:pins pins})))
    (align (coords target-id))))

(defn part-2
  "Finds the global `x,y` coordinate of the target light aligned by anchor pins."
  ([grid] (part-2 grid default-pins default-target-id))
  ([grid pins target-id]
   (let [[x y] (locate-light grid pins target-id)] (str x "," y))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2026 6))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2026 6))
     (= (solve (io/read-input-data 2026 6))
        [1538 "43,38"])) := true)
