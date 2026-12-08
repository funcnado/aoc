(ns
  ^{:title      "Playground",
    :doc        "Module for solving Advent of Code 2025 Day 8 problem.",
    :url        "http://www.adventofcode.com/2025/day/8",
    :difficulty :m,
    :theme      :games,
    :year       2025,
    :day        8,
    :stars      2,
    :tags       [:graph :jaal :kruskal :union-find]}
  aoc.year-2025.day-08
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [jaal.disjoint-set :as dsu]))

(set! *warn-on-reflection* true)

(defn parse
  [raw-input]
  (mapv (comp #(mapv parse-long %)
              #(str/split % #","))
        (io/lines raw-input)))

(defn squared-dist
  [[x y z] [x' y' z']]
  (let [dx (- x x')
        dy (- y y')
        dz (- z z')]
    (+ (* dx dx) (* dy dy) (* dz dz))))

(defn build-sorted-edges
  [coords]
  (let [n (count coords)]
    (->> (for [i (range n)
               j (range (inc i) n)]
           [[i j] (squared-dist (coords i) (coords j))])
         (sort-by second))))

(defn part-1
  [coords]
  (let [n      (count coords)
        dsu0   (reduce dsu/add (dsu/disjoint-set) (range n))
        dsu1   (reduce (fn [d [[i j] _]] (dsu/union d i j))
                       dsu0
                       (take n (build-sorted-edges coords)))]
    (->> (dsu/sets dsu1)
         (map count)
         (sort >)
         (take 3)
         (apply *))))

(defn part-2
  [coords]
  (let [n    (count coords)
        dsu0 (reduce dsu/add (dsu/disjoint-set) (range n))]
    (loop [edges        (build-sorted-edges coords)
           d            dsu0
           num-circuits n]
      (let [[[i j] _] (first edges)
            [d1 ri]   (dsu/find d i)
            [d2 rj]   (dsu/find d1 j)]
        (if (not= ri rj)
          (if (= num-circuits 2)
            (* (nth (coords i) 0) (nth (coords j) 0))
            (recur (rest edges)
                   (dsu/union d2 i j)
                   (dec num-circuits)))
          (recur (rest edges) d2 num-circuits))))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input
    (io/read-input-data 2025 8))

  (def input (parse raw-input))

  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)

(rcf/tests
 (or (not (io/input-exists? 2025 8))
     (= (solve (io/read-input-data 2025 8))
        [175500 6934702555])) := true)
