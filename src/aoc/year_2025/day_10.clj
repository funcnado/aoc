(ns ^{:title      "Factory",
      :doc        "Module for solving Advent of Code 2025 Day 10 problem.",
      :url        "http://www.adventofcode.com/2025/day/10",
      :difficulty :xl,
      :theme      :logistics,
      :year       2025,
      :day        10,
      :stars      2,
      :tags       [:binary-decomposition :parity-matching :tricky]}
    aoc.year-2025.day-10
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn parse-line
  [line]
  (let [[lights & tl] (str/split line #"\s+")
        lights        (mapv #(= % \#) (subs lights 1 (dec (count lights))))
        joltages      (io/collect-ints (last tl))
        buttons       (mapv io/collect-ints (butlast tl))]
    [lights buttons joltages]))


(defn parse [input] (map parse-line (str/split-lines input)))
(defn toggle
  [state button]
  (reduce (fn [state idx] (update state idx not)) state button))

(defn press-buttons
  [[goal buttons _]]
  (loop [[[lights buttons presses] & states'] (list [goal buttons 0])
         best-result 999999]
    (cond (nil? lights) best-result
          (every? false? lights) (recur states' (long presses))
          (and (seq buttons) (< (inc presses) best-result))
            (let [[button & buttons'] buttons
                  lights' (toggle lights button)]
              (recur (conj states'
                           [lights' buttons' (inc presses)]
                           [lights buttons' presses])
                     best-result))
          :else (recur states' best-result))))

(defn light-parity
  [idx->cnt]
  (reduce-kv (fn [mask idx cnt]
               (if (odd? cnt) (bit-set (long mask) (long idx)) mask))
             0
             idx->cnt))

(defn all-states
  [k buttons]
  (let [empty-deltas (vec (repeat k 0))
        deltas->min  (reduce (fn [acc button]
                               (reduce-kv
                                 (fn [m deltas presses]
                                   (let [d' (reduce #(update %1 %2 inc)
                                              deltas
                                              button)
                                         p' (inc (long presses))]
                                     (if-let [prev (m d')]
                                       (if (< p' (long prev)) (assoc m d' p') m)
                                       (assoc m d' p'))))
                                 acc
                                 acc))
                       {empty-deltas 0}
                       buttons)]
    (group-by (comp light-parity key) deltas->min)))

(defn new-state
  [joltages [deltas presses]]
  (let [n (count joltages)]
    (loop [i   0
           acc (transient [])]
      (if (= i n)
        [(persistent! acc) presses]
        (let [d (- (long (nth joltages i)) (long (nth deltas i)))]
          (when-not (neg? d)
            (recur (inc i) (conj! acc (bit-shift-right d 1)))))))))

(defn press-buttons-2
  [states joltages]
  (let [self (volatile! nil)
        f    (memoize
               (fn [joltages]
                 (if (every? zero? joltages)
                   0
                   (let [solve-rec @self
                         parity    (light-parity joltages)]
                     (reduce (fn [best entry]
                               (if-let [[j' presses] (new-state joltages entry)]
                                 (Math/min (long best)
                                           (+ (long presses)
                                              (* 2 (long (solve-rec j')))))
                                 best))
                       100000
                       (states parity))))))]
    (vreset! self f)
    (f joltages)))

(defn part-1 [data] (reduce + (map press-buttons data)))

(defn part-2
  [data]
  (reduce +
    (pmap (fn [[_ buttons joltages]]
            (press-buttons-2 (all-states (count joltages) buttons) joltages))
          data)))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2025 10))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (or (not (io/input-exists? 2025 10))
     (= (solve (io/read-input-data 2025 10))
        [375 15377])) := true)

