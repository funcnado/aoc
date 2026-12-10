(ns aoc.meta.format
  "CLI entrypoint for formatting Clojure source files with zprint."
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [zprint.core :as zp])
  (:import [java.io File]))

(set! *warn-on-reflection* true)

(def ^:private default-opts {:style :justified})

(defn load-opts
  "Loads zprint options from `.zprint.edn` if present, falling back to `default-opts`."
  []
  (let [f (io/file ".zprint.edn")]
    (if (.exists f) (edn/read-string (slurp f)) default-opts)))

(defn collect-clj-files
  "Expands `paths` (files or directories) into a sorted vector of `.clj`/`.cljc` `File`s."
  [paths]
  (->> paths
       (mapcat
         (fn [^String path]
           (let [f (io/file path)]
             (cond
               (not (.exists f)) (throw (ex-info (str "Path not found: " path)
                                                 {:path path}))
               (.isDirectory f)  (filter (fn [^File x]
                                           (and (.isFile x)
                                                (or (str/ends-with? (.getName x)
                                                                    ".clj")
                                                    (str/ends-with? (.getName x)
                                                                    ".cljc"))))
                                   (file-seq f))
               :else             [f]))))
       (sort-by #(.getPath ^File %))
       distinct
       vec))

(defn format-file!
  "Formats `file` with `opts`. When `check?` is true, does not write to disk.
   Returns true if the file needed formatting."
  [^File file opts check?]
  (let [path      (.getPath file)
        original  (slurp file)
        formatted (zp/zprint-file-str original path opts)
        changed?  (not= original formatted)]
    (when (and changed? (not check?)) (spit file formatted))
    changed?))

(defn -main
  [& args]
  (let [check?  (boolean (some #{"--check" "-c"} args))
        targets (vec (remove #{"--check" "-c"} args))
        paths   (if (seq targets) targets ["src"])
        opts    (load-opts)
        files   (collect-clj-files paths)
        changed (filterv #(format-file! % opts check?) files)]
    (if check?
      (if (seq changed)
        (do (println (format "%d file(s) need formatting:" (count changed)))
            (doseq [^File f changed] (println " " (.getPath f)))
            (System/exit 1))
        (println (format "All %d file(s) are formatted." (count files))))
      (println
        (format "Formatted %d of %d file(s)." (count changed) (count files))))))
