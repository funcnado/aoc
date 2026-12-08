(ns aoc.meta.stats
  (:require [aoc.helpers.meta :as meta]
            [clojure.java.io :as io]))

(defn get-stat-for
  "Get stat for a particular year/day challenge"
  [year day]
  (let [resource-path (format "aoc/year_%d/day_%s.clj"
                              year
                              (meta/get-padded-day day))]
    (when (io/resource resource-path)
      (let [ns-sym (symbol (meta/get-ns-string year day))]
        (require ns-sym)
        (meta (find-ns ns-sym))))))

(defn summarize
  "Get summary for a given year"
  [year]
  (let [days     (range 1 (inc (meta/days-in-year year)))
        metadata (->> days
                      (mapv (partial get-stat-for year))
                      (remove nil?))]
    {:completed (count (filter #(pos? (:stars % 0)) metadata)),
     :stars     (reduce + 0 (map #(:stars % 0) metadata)),
     :solutions metadata}))

(defn all-solutions
  "Returns metadata maps for all solved challenges across all years, sorted by
   `[year day]`."
  []
  (->> meta/aoc-years
       (mapcat (comp :solutions summarize))
       (sort-by (juxt :year :day))
       vec))
