(ns aoc.meta.benchmark
  (:require [aoc.helpers.io :as aoc-io]
            [aoc.helpers.meta :as meta]
            [aoc.meta.doc-renderer :as renderer]
            [aoc.meta.stats :as stats]
            [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.pprint :as pprint]
            [clojure.string :as str]
            [criterium.core :as crit]
            [hyperfiddle.rcf :as rcf]))

(def benchmarks-edn-path "doc/benchmarks.edn")
(def benchmarks-md-path "doc/benchmarks.md")

(def speed-tiers
  "Ordered speed vibe tiers: `[tier-key max-ms icon label range-label]`."
  [[:instant  10.0                     ":zap:"     "Instant"  "< 10 ms"]
   [:fast     50.0                     ":rocket:"  "Fast"     "10–50 ms"]
   [:brisk    500.0                    ":runner:"  "Brisk"    "50–500 ms"]
   [:moderate 1000.0                   ":walking:" "Moderate" "500–1000 ms"]
   [:slow     2000.0                   ":turtle:"  "Slow"     "1–2 s"]
   [:glacial  Double/POSITIVE_INFINITY ":snail:"   "Glacial"  "2 s+"]])

(defn speed-tier
  "Returns the matching tier tuple `[tier-key max-ms icon label range-label]` for `ms`."
  [ms]
  (when (number? ms)
    (some (fn [[_ max-ms :as tier]]
            (when (< ms max-ms) tier))
          speed-tiers)))

(defn render-vibe
  "Renders the GitHub emoji icon for a runtime in milliseconds."
  [ms]
  (if-let [[_ _ icon _ _] (speed-tier ms)]
    icon
    "—"))

(defn format-ms
  "Formats a duration in milliseconds into a human-readable string."
  [ms]
  (cond
    (nil? ms)     "—"
    (< ms 1.0)    (format "%.3f ms" (double ms))
    (< ms 1000.0) (format "%.2f ms" (double ms))
    :else         (format "%.2f s" (/ (double ms) 1000.0))))

(defn- round4
  [x]
  (/ (Math/round (* (double x) 10000.0)) 10000.0))

(defn- time-once-ms
  [f]
  (let [t0 (System/nanoTime)]
    (f)
    (/ (- (System/nanoTime) t0) 1e6)))

(defn- median
  [xs]
  (let [sorted (vec (sort xs))
        n      (count sorted)
        mid    (quot n 2)]
    (if (odd? n)
      (nth sorted mid)
      (/ (+ (nth sorted (dec mid)) (nth sorted mid)) 2.0))))

(def ^:private fast-criterium-opts
  {:overhead              0.0,
   :samples               10,
   :warmup-jit-period     100000000,
   :target-execution-time 50000000,
   :bootstrap-size        200})

(defn benchmark-one
  "Benchmarks `solve` for `[year day]` (excluding disk I/O).
   Uses Criterium for fast puzzles (< 50 ms) and adaptive warmed sampling for
   slower puzzles so full-repo runs finish quickly."
  [year day]
  (if-not (aoc-io/input-exists? year day)
    (do
      (println (format "[SKIP] %d/day_%02d (no input file)" year day))
      nil)
    (let [solve-sym (symbol (meta/get-ns-string year day) "solve")
          solve-fn  (requiring-resolve solve-sym)
          raw-input (aoc-io/read-input-data year day)
          null-out  (java.io.Writer/nullWriter)
          run!      #(binding [*out* null-out] (solve-fn raw-input))
          probe-ms  (time-once-ms run!)]
      (cond
        (< probe-ms 50.0)
        (let [res        (crit/quick-benchmark (run!) fast-criterium-opts)
              mean-ms    (* 1000.0 (first (:mean res)))
              lower-q-ms (* 1000.0 (first (:lower-q res)))
              upper-q-ms (* 1000.0 (first (:upper-q res)))]
          {:mean-ms    (round4 mean-ms),
           :lower-q-ms (round4 lower-q-ms),
           :upper-q-ms (round4 upper-q-ms),
           :method     :criterium})

        (< probe-ms 500.0)
        (let [samples (repeatedly 5 #(time-once-ms run!))]
          {:mean-ms   (round4 (/ (reduce + samples) (count samples))),
           :median-ms (round4 (median samples)),
           :min-ms    (round4 (apply min samples)),
           :max-ms    (round4 (apply max samples)),
           :samples   5,
           :method    :sampled})

        (< probe-ms 2000.0)
        (let [samples (repeatedly 3 #(time-once-ms run!))]
          {:mean-ms   (round4 (/ (reduce + samples) (count samples))),
           :median-ms (round4 (median samples)),
           :min-ms    (round4 (apply min samples)),
           :max-ms    (round4 (apply max samples)),
           :samples   3,
           :method    :sampled})

        :else
        (let [warm-ms (time-once-ms run!)]
          {:mean-ms (round4 warm-ms),
           :samples 1,
           :method  :warm-single})))))

(defn current-env
  "Captures basic runtime environment details for the benchmark report."
  []
  {:os      (str (System/getProperty "os.name") " " (System/getProperty "os.arch")),
   :jvm     (str (System/getProperty "java.vm.name") " " (System/getProperty "java.version")),
   :clojure (clojure-version),
   :cpus    (.availableProcessors (Runtime/getRuntime)),
   :updated (str (java.time.LocalDate/now))})

(defn load-benchmarks
  "Reads cached benchmark results from `doc/benchmarks.edn` if present."
  ([] (load-benchmarks benchmarks-edn-path))
  ([path]
   (let [f (io/file path)]
     (if (.exists f)
       (let [data (edn/read-string (slurp f))]
         (update data :results #(into (sorted-map) %)))
       {:env {}, :results (sorted-map)}))))

(defn save-benchmarks!
  "Writes benchmark results to `doc/benchmarks.edn` in deterministic sorted order."
  ([data] (save-benchmarks! benchmarks-edn-path data))
  ([path data]
   (let [f         (io/file path)
         ordered   {:env     (:env data),
                    :results (into (sorted-map) (:results data))}]
     (io/make-parents f)
     (spit f (with-out-str (pprint/pprint ordered))))))

;; ----------------------------------------------------- Markdown Renderer

(defn- render-slowest-row
  [rank {:keys [year day title url theme tags mean-ms]}]
  (format "| %d | [%d](/src/aoc/year_%d/) | %02d | [%s](%s) | %s | %s | %s | %s | %s |"
          rank
          year
          year
          day
          title
          url
          (renderer/render-theme theme)
          (format-ms mean-ms)
          (render-vibe mean-ms)
          (renderer/source-md-link year day)
          (renderer/render-tags tags)))

(defn- render-year-row
  [{:keys [year day title url theme mean-ms]}]
  (format "| %02d | [%s](%s) | %s | %s | %s | %s |"
          day
          title
          url
          (renderer/render-theme theme)
          (format-ms mean-ms)
          (render-vibe mean-ms)
          (renderer/source-md-link year day)))

(defn render-benchmarks-doc
  "Renders `doc/benchmarks.md` from `solutions` metadata and cached `bench-data`."
  [solutions {:keys [env results]}]
  (let [enriched    (mapv (fn [{:keys [year day], :as sol}]
                            (let [entry (get results [year day])]
                              (assoc sol
                                     :mean-ms (:mean-ms entry)
                                     :method  (:method entry))))
                          solutions)
        measured    (filter #(some? (:mean-ms %)) enriched)
        total-ms    (reduce + 0.0 (map :mean-ms measured))
        tier-counts (frequencies (map #(first (speed-tier (:mean-ms %))) measured))
        env-line    (when (seq env)
                      (format "_Measured on %s · %s · Clojure %s · %d CPUs · Updated %s (pre-loaded inputs; Criterium for < 50 ms, warmed sampling for slower puzzles)_"
                              (:os env)
                              (:jvm env)
                              (:clojure env)
                              (:cpus env)
                              (:updated env)))
        tier-header (str/join "\n"
                              ["| Vibe | Tier | Range | Solutions |"
                               "|:---:|:---|:---|---:|"])
        tier-rows   (for [[k _ icon label range-label] speed-tiers]
                      (format "| %s | %s | %s | %d |"
                              icon
                              label
                              range-label
                              (get tier-counts k 0)))
        summary     (str/join "\n"
                              (concat [(format "## Summary (%d/%d solutions — total %s)"
                                               (count measured)
                                               (count enriched)
                                               (format-ms total-ms))
                                       ""
                                       tier-header]
                                      tier-rows))
        top-slowest (->> measured
                         (sort-by :mean-ms >)
                         (take 10))
        slow-section (when (seq top-slowest)
                       (str/join "\n"
                                 (concat ["## Top 10 Slowest"
                                          ""
                                          "| # | Year | Day | Problem | Theme | Time | Vibe | Links | Tags |"
                                          "|---:|:---:|:---:|:---|:---:|---:|:---:|:---:|:---|"]
                                         (map-indexed #(render-slowest-row (inc %1) %2) top-slowest))))
        by-year     (group-by :year enriched)
        years       (filter #(seq (get by-year %)) meta/aoc-years)
        year-nav    (->> years
                         (map #(format "[%d (%d)](#y%d)" % (count (get by-year %)) %))
                         (str/join " | "))
        year-header (str/join "\n"
                              ["| Day | Problem | Theme | Time | Vibe | Links |"
                               "|:---:|:---|:---:|---:|:---:|:---:|"])
        year-secs   (for [year years
                          :let [sols     (get by-year year)
                                year-ms  (reduce + 0.0 (keep :mean-ms sols))
                                heading  (format "<a id=\"y%d\"></a>\n## %d (%d solutions — %s)"
                                                 year
                                                 year
                                                 (count sols)
                                                 (format-ms year-ms))
                                rows     (map render-year-row sols)]]
                      (str/join "\n" (concat [heading "" year-header] rows)))]
    (str/join "\n\n"
              (concat ["# Benchmarks"
                       "[Home](/README.md) | [By Difficulty](/doc/difficulty.md) | [By Theme](/doc/themes.md) | [By Tag](/doc/tags/README.md)"]
                      (when env-line [env-line])
                      [summary]
                      (when slow-section [slow-section])
                      [year-nav]
                      year-secs
                      [""]))))

(defn generate-benchmarks-doc
  "Renders `doc/benchmarks.md` from `doc/benchmarks.edn` if the cache exists."
  []
  (when (.exists (io/file benchmarks-edn-path))
    (let [solutions  (stats/all-solutions)
          bench-data (load-benchmarks)
          out-file   (io/file benchmarks-md-path)]
      (io/make-parents out-file)
      (spit out-file (render-benchmarks-doc solutions bench-data))
      benchmarks-md-path)))

(defn run-benchmarks!
  "Runs benchmarks for:
   - all solved puzzles (0 args)
   - all solved puzzles in `year` (1 arg)
   - a single `[year day]` puzzle (2 args)
   Merges results into `doc/benchmarks.edn` and regenerates `doc/benchmarks.md`."
  ([]
   (let [targets (mapv (juxt :year :day) (stats/all-solutions))]
     (run-benchmarks! targets)))
  ([year-or-targets]
   (if (number? year-or-targets)
     (let [targets (->> (:solutions (stats/summarize year-or-targets))
                        (mapv (juxt :year :day)))]
       (run-benchmarks! targets))
     (let [targets  (vec year-or-targets)
           total    (count targets)
           existing (load-benchmarks)
           updated  (reduce (fn [acc [idx [year day]]]
                              (if-let [res (benchmark-one year day)]
                                (do
                                  (println (format "[%3d/%d] %d/day_%02d  %10s  %s"
                                                   (inc idx)
                                                   total
                                                   year
                                                   day
                                                   (format-ms (:mean-ms res))
                                                   (render-vibe (:mean-ms res))))
                                  (flush)
                                  (assoc acc [year day] res))
                                acc))
                            (:results existing)
                            (map-indexed vector targets))
           data     {:env (current-env), :results updated}]
       (save-benchmarks! data)
       (generate-benchmarks-doc)
       (format "Benchmarked %d solution(s) -> %s" total benchmarks-md-path))))
  ([year day]
   {:pre [(meta/valid-year-day? year day)]}
   (run-benchmarks! [[year day]])))

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (render-vibe 0.5) := ":zap:"
 (render-vibe 9.99) := ":zap:"
 (render-vibe 10.0) := ":rocket:"
 (render-vibe 49.9) := ":rocket:"
 (render-vibe 50.0) := ":runner:"
 (render-vibe 499.9) := ":runner:"
 (render-vibe 500.0) := ":walking:"
 (render-vibe 999.9) := ":walking:"
 (render-vibe 1000.0) := ":turtle:"
 (render-vibe 1999.9) := ":turtle:"
 (render-vibe 2000.0) := ":snail:"
 (render-vibe nil) := "—"
 (format-ms 0.1234) := "0.123 ms"
 (format-ms 12.345) := "12.35 ms"
 (format-ms 1500.0) := "1.50 s"
 (format-ms nil) := "—")
