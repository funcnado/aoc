(ns ^{:title      "Sprawling Warehouse",
      :doc        "Module for solving Advent of Code 2026 Day 11 problem.",
      :url        "https://adventofcode.com/2026/day/11",
      :difficulty :l,
      :theme      :logistics,
      :year       2026,
      :day        11,
      :stars      2,
      :tags       [:assembly :dynamic-programming :range]}
 aoc.year-2026.day-11
  (:require [aoc.helpers.io :as io]
            [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(def ^:private ^:const ninf Long/MIN_VALUE)
(def ^:private ^:const pinf Long/MAX_VALUE)

(def ^:private line-re
  #"^acc = (?:acc \+ (-?\d+)|(-?\d+) - acc)(?: if acc ([<>]) (-?\d+))?$")

(defn- parse-line
  [line]
  (let [[_ add-x sub-x cmp y] (re-matches line-re line)]
    (cond-> (if add-x
              {:op :add, :x (parse-long add-x)}
              {:op :sub, :x (parse-long sub-x)})
      cmp (assoc :cmp
                 (if (= cmp "<") :< :>) :y
                 (parse-long y)))))

(defn parse [raw-input] (mapv parse-line (io/lines raw-input)))

(defn- apply-instr
  ^long [^long acc {:keys [op ^long x cmp y]}]
  (let [run? (case cmp
               :< (< acc ^long y)
               :> (> acc ^long y)
               true)]
    (if run?
      (case op
        :add (+ acc x)
        :sub (- x acc))
      acc)))

(defn run-program ^long [program ^long init] (reduce apply-instr init program))

(defn part-1 [program] (run-program program 2026))

(defn- split-segs
  "Splits `segs` at threshold `y` into `[lt-y ge-y]`."
  [segs ^long y]
  (reduce (fn [[lt ge] [^long lo ^long hi c :as seg]]
            (cond (< hi y)  [(conj lt seg) ge]
                  (>= lo y) [lt (conj ge seg)]
                  :else     [(conj lt [lo (dec y) c]) (conj ge [y hi c])]))
          [[] []]
          segs))

(defn- transform-segs
  [segs op ^long x]
  (case op
    :add (mapv (fn [[^long lo ^long hi c]] [(if (= lo ninf) ninf (+ lo x))
                                            (if (= hi pinf) pinf (+ hi x)) c])
               segs)
    :sub (into []
               (map (fn [[^long lo ^long hi c]] [(if (= hi pinf) ninf (- x hi))
                                                 (if (= lo ninf) pinf (- x lo))
                                                 c]))
               (rseq segs))))

(defn- conj-seg
  [res ^long lo ^long hi ^long c]
  (if (zero? c)
    res
    (let [prev (peek res)]
      (if (and prev (= c ^long (nth prev 2)) (= lo (inc ^long (nth prev 1))))
        (conj (pop res) [(nth prev 0) hi c])
        (conj res [lo hi c])))))

(defn- merge-segs
  "Sums two piecewise-constant interval maps `s1` and `s2`."
  [s1 s2]
  (let [events (sort-by
                first
                (mapcat (fn [[^long lo ^long hi ^long c]]
                          (if (= hi pinf) [[lo c]] [[lo c] [(inc hi) (- c)]]))
                        (concat s1 s2)))]
    (loop [ev   events
           cur  0
           prev nil
           res  []]
      (if (empty? ev)
        (if prev (conj-seg res prev pinf cur) res)
        (let [^long pos   (ffirst ev)
              [same more] (split-with #(= ^long (first %) pos) ev)
              ^long delta (reduce (fn [^long acc [_ ^long dc]] (+ acc dc))
                                  0
                                  same)
              res'        (if (and prev (< ^long prev pos))
                            (conj-seg res prev (dec pos) cur)
                            res)]
          (recur more (+ cur delta) pos res'))))))

(defn- step-segs
  [segs {:keys [op x cmp y]}]
  (case cmp
    nil (transform-segs segs op x)
    :<  (let [[lt ge] (split-segs segs y)]
          (merge-segs (transform-segs lt op x) ge))
    :>  (let [[le gt] (split-segs segs (inc ^long y))]
          (merge-segs le (transform-segs gt op x)))))

(defn part-2
  [program]
  (let [segs (reduce step-segs [[ninf pinf 1]] program)]
    (or (some (fn [[^long lo ^long hi c]] (when (<= lo 2026 hi) c)) segs) 0)))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2026 11))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 "Puzzle input (skipped when local input file is absent, e.g. in CI)"
 (or (not (io/input-exists? 2026 11))
     (= (solve (io/read-input-data 2026 11))
        [3581454849140 209163334932598])) := true)
