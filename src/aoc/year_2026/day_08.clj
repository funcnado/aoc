(ns ^{:title      "Word Pass",
      :doc        "Module for solving Advent of Code 2026 Day 8 problem.",
      :url        "https://adventofcode.com/2026/day/8",
      :difficulty :m,
      :theme      :security,
      :year       2026,
      :day        8,
      :stars      2,
      :tags       [:formula :math :recursion :string]}
    aoc.year-2026.day-08
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(def ^:private part-2-offset 100000000000000)

(defn parse
  [raw-input]
  (let [[seed-line start-line len-line] (io/lines raw-input)]
    {:seed   (str/trim (second (str/split seed-line #":"))),
     :start  (first (io/collect-uints start-line)),
     :length (first (io/collect-uints len-line))}))

(defn- step-for-offset
  "Finds the exact step `k >= 1` such that `k*(k-1)/2 <= d < k*(k+1)/2`."
  ^long [^long d]
  (let [k0 (long (Math/floor (/ (+ 1.0 (Math/sqrt (+ 1.0 (* 8.0 (double d)))))
                                2.0)))]
    (loop [k k0]
      (cond (> (quot (* k (dec k)) 2) d)  (recur (dec k))
            (<= (quot (* k (inc k)) 2) d) (recur (inc k))
            :else                         k))))

(defn char-at
  [^String seed ^long idx]
  (let [n (.length seed)]
    (loop [p idx]
      (if (< p n)
        (.charAt seed p)
        (let [d      (- p n)
              k      (step-for-offset d)
              offset (- d (quot (* k (dec k)) 2))]
          (recur (- (* 2 k) 2 offset)))))))

(defn extract-password
  [^String seed ^long start ^long length]
  (let [start-0 (dec start)]
    (apply str (map #(char-at seed %) (range start-0 (+ start-0 length))))))

(defn part-1 [{:keys [seed start length]}] (extract-password seed start length))

(defn part-2
  [{:keys [seed start length]}]
  (extract-password seed (+ ^long start ^long part-2-offset) length))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2026 8))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

(def ^:private sample-input
  "Seed: abcde\nPassword start: 60\nPassword length: 8")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 "Sample input"
 (solve sample-input) := ["dceacbed" "edebcaac"]

 "Puzzle input (skipped when local input file is absent, e.g. in CI)"
 (or (not (io/input-exists? 2026 8))
     (= (solve (io/read-input-data 2026 8))
        ["qvbdtwnjwqjdtwqv" "vbwtwnjvbdtqwnjv"])) := true)
