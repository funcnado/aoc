(ns aoc.helpers.io
  (:require [clojure.java.io :as io]
            [aoc.helpers.meta :refer [get-input-file-name]]
            [hyperfiddle.rcf :as rcf]
            [clojure.string :as str]))

(defn input-exists?
  "Returns true if the input resource for a given year and day exists."
  ([year day prefix]
   (boolean (io/resource (get-input-file-name year day prefix))))
  ([year day] (input-exists? year day "inputs")))

(defn read-input-data
  "Read the input data for a given year and day.
  If a prefix is provided, it will be used to construct the file path.
  The default prefix is 'inputs'."
  ([year day prefix]
   (if-let [res (io/resource (get-input-file-name year day prefix))]
     (slurp res)
     (throw (ex-info (format "Input file not found: %s"
                             (get-input-file-name year day prefix))
                     {:year year, :day day, :prefix prefix}))))
  ([year day] (read-input-data year day "inputs")))

(defn lines
  "Splits s into vector lines. If `by` is given, then it
   transforms each lines accordingly"
  ([by s]
   (->> (str/split-lines s)
        (mapv by)))
  ([s] (lines identity s)))

(defn line
  "Extracts the single line of s. If `by` is given, then it
   transforms each lines accordingly"
  ([by s]
   (by (str/trim s)))
  ([s] (line identity s)))

(defn collect-ints
  "Collects signed integers from a string into a vector"
  [word]
  (->> word
       (re-seq #"-?\d+")
       (mapv parse-long)))

(defn collect-uints
  "Collects unsigned integers (digits only) from a string into a vector"
  [word]
  (->> word
       (re-seq #"\d+")
       (mapv parse-long)))

(defn generic-solver
  "Generic template for solvers.
   Runs [part-1 part-2] in parallel over the parsed input."
  [part-1 part-2 parse]
  (fn [input]
    (let [data (parse input)]
      (vec (pmap #(% data) [part-1 part-2])))))

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (input-exists? 2015 1 "test_inputs") := true
 (input-exists? 2015 99 "test_inputs") := false
 (read-input-data 2015 1 "test_inputs") := "data for 2015_01"
 (read-input-data 2024 12 "test_inputs") := "data for 2024_12")

(rcf/tests
 (lines "a\nb\nc\n") := ["a" "b" "c"]
 (lines parse-long "1\n10\n100\n") := [1 10 100]
 (lines parse-long "a\n1\nb\n2") := [nil 1 nil 2]
 (collect-ints "p=-3,4 v=12,-5") := [-3 4 12 -5]
 (collect-uints "(888)-300-23232") := [888 300 23232])
