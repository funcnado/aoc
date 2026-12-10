(ns aoc.meta.code-org
  (:require [aoc.meta.fetcher :as fetcher]
            [aoc.helpers.meta :as meta]
            [clojure.java.io :as io]
            [selmer.parser :as parser]))

(defn- get-source-path
  [year day]
  (io/file "src"
           "aoc"
           (str "year_" year)
           (str "day_" (meta/get-padded-day day) ".clj")))

(defn get-input-path
  [year day]
  (io/file "resources"
           "inputs"
           (str year "_" (meta/get-padded-day day) ".txt")))

(defn- render-content-for
  [year day template & {:keys [title theme], :or {title "", theme :todo}}]
  (when (and (not= theme :todo) (not (meta/valid-theme? theme)))
    (println (format "[WARN] Unknown theme %s for %d/%02d — valid themes: %s"
                     theme
                     year
                     day
                     (sort meta/valid-theme-keys))))
  (let [padded-day (meta/get-padded-day day)]
    (parser/render-file template
                        {:year       year,
                         :day        day,
                         :padded-day padded-day,
                         :title      title,
                         :theme      (name theme)})))

(defn render-source-content
  ([year day] (render-source-content year day :todo))
  ([year day theme]
   (let [title (fetcher/fetch-problem-title year day)]
     (render-content-for year
                         day
                         "templates/source.txt"
                         :title title
                         :theme theme))))

(defn- stub-creator
  [year day path-getter renderer]
  (let [file-obj  (path-getter year day)
        file-name (.getPath file-obj)]
    (if (.exists file-obj)
      (do (println (format "File %s already exists" file-name)) false)
      (if-let [content (renderer year day)]
        (do (io/make-parents file-obj)
            (spit file-obj content)
            (println (format "File %s created" file-name))
            true)
        (do (println (format "Skipped creating %s (no content available)"
                             file-name))
            false)))))

(defn create-source-stub
  [year day]
  (stub-creator year day get-source-path render-source-content))

(defn create-input-stub
  [year day]
  (stub-creator year day get-input-path fetcher/get-input-data))

(defn create-solution-stub
  "Creates the stubs for input and source if they aren't created already"
  [year day]
  {:pre [(meta/valid-year-day? year day)]}
  (let [input-created?  (create-input-stub year day)
        source-created? (create-source-stub year day)]
    {:input input-created?, :source source-created?}))
