(ns ^{:title      "Rhythmic Factory",
      :doc        "Module for solving Advent of Code 2026 Day 5 problem.",
      :url        "http://www.adventofcode.com/2026/day/5",
      :difficulty :m,
      :theme      :logistics,
      :year       2026,
      :day        5,
      :stars      2,
      :tags       [:graph :jaal :parsing :traversal]}
    aoc.year-2026.day-05
  (:require [aoc.helpers.io :as io]
            [clojure.string :as str]
            [hyperfiddle.rcf :as rcf]
            [instaparse.core :as insta]
            [jaal.traversal.implicit :as imp]))

(set! *warn-on-reflection* true)

(def ^:private max-screen-value 9999)

(def button-parser
  (insta/parser
    "buttons  = button (<#'\\s+'> button)*
    <button> = <'['> (bksp | oct | mul | div | replace | append) <']'>
    bksp     = <'bksp'>
    oct      = <'oct'>
    mul      = <'*'> num
    div      = <'/'> num
    replace  = digits <'->'> digits
    append   = digits
    num      = #'\\d+'
    digits   = #'\\d+'"))

(defn parse
  "Parses button definitions into a vector of screen-value transition functions."
  [raw-input]
  (let [tree (button-parser (str/trim raw-input))]
    (when (insta/failure? tree)
      (throw (ex-info (pr-str (insta/get-failure tree)) {:failure tree})))
    (insta/transform
      {:num     parse-long,
       :digits  identity,
       :bksp    (constantly #(quot ^long % 10)),
       :oct     (constantly #(parse-long (Long/toOctalString (long %)))),
       :mul     (fn [k] #(* ^long % ^long k)),
       :div     (fn [k] #(quot ^long % ^long k)),
       :replace (fn [^String a ^String b]
                  #(parse-long (str/replace (str %) a b))),
       :append  (fn [d] #(parse-long (str (when-not (zero? ^long %) %) d))),
       :buttons vector}
      tree)))

(defn part-1
  "Sum of all distinct values reachable from 0 in at most 3 button presses."
  [buttons]
  (let [succ (fn [n] (map #(% n) buttons))]
    (imp/fold-walk
      0 succ
      0 (fn [sum n {:keys [depth]}] [(if (>= ^long depth 3) :stop :continue)
                                     (+ ^long sum ^long n)]))))

(defn part-2
  "Sum of all distinct values (0..9999) reachable from 0 with unlimited presses."
  [buttons]
  (let [succ (fn [n]
               (->> buttons
                    (map #(% n))
                    (filter #(<= ^long % ^long max-screen-value))))]
    (reduce + (imp/walk 0 succ))))

(def solve (io/generic-solver part-1 part-2 parse))

(comment
  "<Explore>"
  (def raw-input (io/read-input-data 2026 5))
  (def input (parse raw-input))
  (time (solve raw-input))
  "</Explore>")

(def ^:private sample-input "[9] [*9] [/2] [1->9] [oct] [bksp]")

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 "Sample input"
 (solve sample-input) := [4268 35332647]

 "Puzzle input (skipped when local input file is absent, e.g. in CI)"
 (or (not (io/input-exists? 2026 5))
     (= (solve (io/read-input-data 2026 5))
        [22560 38494475])) := true)
