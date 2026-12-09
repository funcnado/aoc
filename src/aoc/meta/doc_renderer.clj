(ns aoc.meta.doc-renderer
  (:require [aoc.meta.stats :as stats]
            [aoc.helpers.meta :refer
             [aoc-years
              current-year
              days-in-year
              get-padded-day
              max-stars-in-year
              theme-icons
              themes
              total-stars
              total-trophies
              valid-theme?
              valid-theme-keys]]
            [aoc.helpers.matrix :as mat]
            [clojure.java.io :as io]
            [selmer.parser :as parser]
            [clojure.string :as str]))

;; ----------------------------------------------------- Protocols
(defprotocol IRender
  (render [this]))

(defprotocol IGenerator
  (generate [this]))

;; ----------------------------------------------------- Common Markdown
;; Renderers
(defn render-md-link [name url] (format "[%s](%s)" name url))
(defn render-star
  [num]
  (case num
    1 ":star:"
    2 ":star2: :star2:"
    ":skull:"))

(defn render-trophy
  [num]
  (case num
    1   ":2nd_place_medal:"
    2   ":1st_place_medal:"
    :na "—"
    " "))

(defn render-difficulty
  [level]
  (let [repetition (case level
                     :xs 1
                     :s  2
                     :m  3
                     :l  4
                     :xl 5
                     0)]
    (str/join " " (repeat repetition ":snowflake:"))))

(defn code-metadata
  [year day]
  (let [padded-day      (get-padded-day day)
        source-filename (format "day_%s.clj" padded-day)
        source-path     (format "/src/aoc/year_%s/%s" year source-filename)]
    {:name    source-filename,
     :path    source-path,
     :md-link (render-md-link source-filename source-path)}))

(defn source-md-link [year day] ((code-metadata year day) :md-link))

(defn render-navlinks
  [year]
  (letfn [(render-single-year [year']
            (if (= year' year)
              year
              (render-md-link (format "Year %s" year')
                              (format "/src/aoc/year_%s/" year'))))]
    (->> aoc-years
         (mapv render-single-year)
         (str/join " | "))))

(defn render-theme
  "Renders a theme keyword as a clickable icon linking to `/doc/themes.md#<theme>`."
  [theme]
  (if-let [icon (get theme-icons theme)]
    (render-md-link icon (format "/doc/themes.md#%s" (name theme)))
    "—"))

(defn render-tags
  "Renders a collection of keyword tags as comma-separated Markdown links to
   `/doc/tags/<tag>.md`."
  [tags]
  (->> tags
       (map name)
       sort
       (map #(render-md-link % (format "/doc/tags/%s.md" %)))
       (str/join ", ")))

;; ----------------------------------------------------- RECORDS
(defrecord YearwiseRow [title year day url tags stars difficulty theme]
  IRender
    (render [{:keys [year day title url tags stars difficulty theme]}]
      (format "[%s](%s)|%s|%s|%s|%s|%s"
              title
              url
              (render-theme theme)
              (render-difficulty difficulty)
              (render-star stars)
              (source-md-link year day)
              (render-tags tags))))

(defrecord YearwiseTable [completed stars solutions]
  IRender
    (render [{:keys [solutions]}]
      (let [header (str/join "\n"
                             ["| Day | Theme | Difficulty | Stars | Links | Tags |"
                              "|:---: | :---: | :---: | :---: | :---: | :----: |"])]
        (->> solutions
             (map (comp render map->YearwiseRow))
             (cons header)
             (str/join "\n")))))

(defrecord YearwisePage [template-file year]
  IRender
    (render [{:keys [template-file year]}]
      (let [summary   (stats/summarize year)
            nav-links (render-navlinks year)
            table     (render (map->YearwiseTable summary))]
        (parser/render-file (format "templates/%s.md" template-file)
                            {:year      year,
                             :nav-links nav-links,
                             :stars     (:stars summary),
                             :max-stars (max-stars-in-year year),
                             :table     table})))
  IGenerator
    (generate [{:keys [year], :as this}]
      (let [out-file (io/file (format "src/aoc/year_%s/README.md" year))]
        (io/make-parents out-file)
        (spit out-file (render this)))))

(defn generate-solution-matrix
  "Get a score mapping of all data in a matrix format.
   Days beyond a year's puzzle count are marked :na."
  []
  (let [completed (->> aoc-years
                       (map stats/summarize)
                       (mapcat (fn [{:keys [solutions]}]
                                 (map (juxt :year :day :stars) solutions)))
                       (group-by (juxt first second))
                       (map (fn [[k [[_ _ v]]]] [k v]))
                       (into {}))
        max-days  (apply max (map days-in-year aoc-years))]
    (->> (range 1 (inc max-days))
         (map (fn [day]
                (map (fn [year]
                       (if (> day (days-in-year year))
                         :na
                         (get completed [year day] 0)))
                     aoc-years))))))

(defn render-table-md
  "Render the progress table (including header) as markdown"
  []
  (let [solution-matrix (generate-solution-matrix)
        yearwise-total  (->> solution-matrix
                             mat/transpose
                             (map #(->> % (filter number?) (reduce + 0))))
        to-table-row    #(->> %
                              (str/join " | ")
                              (format "| %s |"))
        header-row      (to-table-row
                         (cons "Day"
                               (map #(format "[%d](src/aoc/year_%d)" % %)
                                    aoc-years)))
        separator-row   (str "|:---:|"
                             (str/join "|" (repeat (count aoc-years) ":-:"))
                             "|")
        body-rows       (->> solution-matrix
                             (map-indexed (fn [idx row]
                                            (cons (inc idx)
                                                  (map render-trophy row))))
                             (cons (cons ":star:" yearwise-total))
                             (map to-table-row))]
    (str/join "\n" (concat [header-row separator-row] body-rows))))

(defn get-completion-metrics
  []
  (let [total-stars    total-stars
        total-trophies total-trophies]
    (as-> aoc-years x
      (mapv (comp #(select-keys % [:stars :completed]) stats/summarize) x)
      (reduce (partial merge-with +) x)
      (assoc x :target-stars (- total-stars (:stars x)))
      (assoc x :target-trophies (- total-trophies (:completed x)))
      (merge x {:current-year   current-year,
                :total-stars    total-stars,
                :total-trophies total-trophies}))))

(defrecord Readme [template-file]
  IRender
    (render [{:keys [template-file]}]
      (let [table (render-table-md)
            completion-metrics (get-completion-metrics)]
        (-> (format "templates/%s.md" template-file)
            (parser/render-file (merge completion-metrics {:table table})))))
  IGenerator
    (generate [this]
      (->> this
           render
           (spit "README.md"))))

;; ----------------------------------------------------- Difficulty & Tag Docs

(def ^:private difficulty-sections
  [[:xs   "XS"   "xs"]
   [:s    "S"    "s"]
   [:m    "M"    "m"]
   [:l    "L"    "l"]
   [:xl   "XL"   "xl"]
   [:todo "TODO" "todo"]])

(defn- render-difficulty-row
  [{:keys [year day title url theme stars tags]}]
  (format "| [%d](/src/aoc/year_%d/) | %02d | [%s](%s) | %s | %s | %s | %s |"
          year
          year
          day
          title
          url
          (render-theme theme)
          (render-star stars)
          (source-md-link year day)
          (render-tags tags)))

(defn render-difficulty-doc
  "Renders `doc/difficulty.md` with separate tables grouped by difficulty."
  [solutions]
  (let [grouped  (group-by :difficulty solutions)
        present  (filter (fn [[k _ _]] (seq (get grouped k))) difficulty-sections)
        nav      (->> present
                      (map (fn [[k label anchor]]
                             (format "[%s (%d)](#%s)" label (count (get grouped k)) anchor)))
                      (str/join " | "))
        header   (str/join "\n"
                           ["| Year | Day | Problem | Theme | Stars | Links | Tags |"
                            "|:---:|:---:|:---|:---:|:---:|:---:|:---|"])
        sections (for [[k label anchor] present
                       :let [sols  (get grouped k)
                             icons (render-difficulty k)
                             title (if (str/blank? icons)
                                     (format "<a id=\"%s\"></a>\n## %s (%d)" anchor label (count sols))
                                     (format "<a id=\"%s\"></a>\n## %s %s (%d)" anchor label icons (count sols)))
                             rows  (map render-difficulty-row sols)]]
                   (str/join "\n" (concat [title "" header] rows)))]
    (str/join "\n\n"
              (concat ["# Solutions by Difficulty"
                       "[Home](/README.md) | [By Theme](/doc/themes.md) | [By Tag](/doc/tags/README.md) | [Benchmarks](/doc/benchmarks.md)"
                       nav]
                      sections
                      [""]))))

(defn- render-theme-row
  [{:keys [year day title url difficulty stars tags]}]
  (format "| [%d](/src/aoc/year_%d/) | %02d | [%s](%s) | %s | %s | %s | %s |"
          year
          year
          day
          title
          url
          (render-difficulty difficulty)
          (render-star stars)
          (source-md-link year day)
          (render-tags tags)))

(defn- render-tag-row
  [{:keys [year day title url theme difficulty stars tags]}]
  (format "| [%d](/src/aoc/year_%d/) | %02d | [%s](%s) | %s | %s | %s | %s | %s |"
          year
          year
          day
          title
          url
          (render-theme theme)
          (render-difficulty difficulty)
          (render-star stars)
          (source-md-link year day)
          (render-tags tags)))

(defn validate-themes!
  "Checks every solution's `:theme` against `aoc.helpers.meta/themes` and prints
   a `[WARN]` message for any missing or unregistered theme."
  [solutions]
  (let [allowed (sort valid-theme-keys)]
    (doseq [{:keys [year day theme]} solutions]
      (when-not (valid-theme? theme)
        (println (format "[WARN] %d/day_%02d has %s :theme %s — allowed themes: %s"
                         year
                         day
                         (if (nil? theme) "missing" "unknown")
                         (pr-str theme)
                         allowed))))))

(defn render-theme-doc
  "Renders `doc/themes.md` with separate tables grouped by the canonical
   `aoc.helpers.meta/themes` registry (plus an Unclassified section if any)."
  [solutions]
  (let [grouped      (group-by :theme solutions)
        present      (filter (fn [[k _ _ _]] (seq (get grouped k))) themes)
        unclassified (remove #(valid-theme? (:theme %)) solutions)
        nav          (->> (concat (map (fn [[k icon label _]]
                                         (format "[%s %s (%d)](#%s)" icon label (count (get grouped k)) (name k)))
                                       present)
                                  (when (seq unclassified)
                                    [(format "[Unclassified (%d)](#unclassified)" (count unclassified))]))
                          (str/join " | "))
        header       (str/join "\n"
                               ["| Year | Day | Problem | Difficulty | Stars | Links | Tags |"
                                "|:---:|:---:|:---|:---:|:---:|:---:|:---|"])
        sections     (concat
                      (for [[k icon label desc] present
                            :let [sols (get grouped k)
                                  rows (map render-theme-row sols)]]
                        (str/join "\n"
                                  (concat [(format "<a id=\"%s\"></a>\n## %s %s (%d)" (name k) icon label (count sols))
                                           ""
                                           (str "_" desc "_")
                                           ""
                                           header]
                                          rows)))
                      (when (seq unclassified)
                        [(str/join "\n"
                                   (concat [(format "<a id=\"unclassified\"></a>\n## Unclassified (%d)"
                                                    (count unclassified))
                                            ""
                                            header]
                                           (map render-theme-row unclassified)))]))]
    (str/join "\n\n"
              (concat ["# Solutions by Theme"
                       "[Home](/README.md) | [By Difficulty](/doc/difficulty.md) | [By Tag](/doc/tags/README.md) | [Benchmarks](/doc/benchmarks.md)"
                       nav]
                      sections
                      [""]))))

(defn render-tag-page
  "Renders `doc/tags/<tag>.md` listing all solutions carrying `tag`."
  [tag solutions]
  (let [tag-name (name tag)
        header   (str/join "\n"
                           ["| Year | Day | Problem | Theme | Difficulty | Stars | Links | Tags |"
                            "|:---:|:---:|:---|:---:|:---:|:---:|:---:|:---|"])
        rows     (map render-tag-row solutions)]
    (str/join "\n"
              (concat [(format "# Tag: `%s` (%d)" tag-name (count solutions))
                       ""
                       "[Home](/README.md) | [All Tags](/doc/tags/README.md) | [By Difficulty](/doc/difficulty.md) | [By Theme](/doc/themes.md) | [Benchmarks](/doc/benchmarks.md)"
                       ""
                       header]
                      rows
                      [""]))))

(defn render-tags-index
  "Renders `doc/tags/README.md` indexing every tag page with its solution count."
  [by-tag]
  (let [header (str/join "\n"
                         ["| Tag | Solutions |"
                          "|:---|---:|"])
        rows   (for [[tag sols] (sort-by (comp name key) by-tag)
                     :let [tag-name (name tag)]]
                 (format "| %s | %d |"
                         (render-md-link tag-name (format "/doc/tags/%s.md" tag-name))
                         (count sols)))]
    (str/join "\n"
              (concat [(format "# Solutions by Tag (%d tags)" (count by-tag))
                       ""
                       "[Home](/README.md) | [By Difficulty](/doc/difficulty.md) | [By Theme](/doc/themes.md) | [Benchmarks](/doc/benchmarks.md)"
                       ""
                       header]
                      rows
                      [""]))))

;; ----------------------------------------------------- Public API for
;; generating READMEs & Docs

(defn generate-yearwise-readmes
  "Generates year_<year>/README.md with updated status"
  []
  (->> aoc-years
       (mapv #(->YearwisePage "yearwise_readme" %))
       (mapv generate)))

(defn generate-difficulty-doc
  "Generates `doc/difficulty.md` with solutions grouped by difficulty."
  []
  (let [out-file (io/file "doc/difficulty.md")]
    (io/make-parents out-file)
    (spit out-file (render-difficulty-doc (stats/all-solutions)))))

(defn generate-theme-doc
  "Validates themes against the canonical registry (warning on any unknown or
   missing theme) and generates `doc/themes.md`."
  []
  (let [solutions (stats/all-solutions)
        out-file  (io/file "doc/themes.md")]
    (validate-themes! solutions)
    (io/make-parents out-file)
    (spit out-file (render-theme-doc solutions))))

(defn generate-tag-docs
  "Generates `doc/tags/README.md` and one `doc/tags/<tag>.md` per tag, removing
   stale tag pages first."
  []
  (let [tags-dir  (io/file "doc/tags")
        solutions (stats/all-solutions)
        by-tag    (reduce (fn [acc sol]
                            (reduce (fn [m tag] (update m tag (fnil conj []) sol))
                                    acc
                                    (:tags sol)))
                          {}
                          solutions)]
    (.mkdirs tags-dir)
    (doseq [^java.io.File f (.listFiles tags-dir)
            :when (and (.isFile f) (str/ends-with? (.getName f) ".md"))]
      (.delete f))
    (spit (io/file tags-dir "README.md") (render-tags-index by-tag))
    (doseq [[tag sols] by-tag]
      (spit (io/file tags-dir (format "%s.md" (name tag)))
            (render-tag-page tag sols)))))

(defn generate-readme
  "Generates the main README"
  []
  (generate (->Readme "readme")))

(comment
  "<Explore>"
  (generate-solution-matrix)
  (generate-yearwise-readmes)
  (generate-difficulty-doc)
  (generate-tag-docs)
  (generate-readme)
  "</Explore>")
