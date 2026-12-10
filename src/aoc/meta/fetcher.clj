(ns aoc.meta.fetcher
  (:require [babashka.http-client :as http]
            [clojure.string :as str]
            [reaver :refer [parse extract-from text]]))

(defonce session-key (System/getenv "AOC_SESSION_KEY"))

(def user-agent (or (System/getenv "AOC_USER_AGENT") "github.com/funcnado/aoc"))

(defn fetch-problem-title
  "Fetches the title of the problem from Advent of Code page.
   Returns \"[Could not fetch title]\" if there was a problem fetching the title."
  [year day]
  (try (or (last (re-find #"--- Day \d+: (.+) ---"
                          (-> "https://adventofcode.com/%d/day/%d"
                              (format year day)
                              (http/get {:headers {"User-Agent" user-agent}})
                              :body
                              parse
                              (extract-from ".day-desc > h2" [] "h2" text)
                              first)))
           "[Could not fetch title]")
       (catch Exception _ "[Could not fetch title]")))

(defn get-input-data
  "Fetches puzzle input from Advent of Code using AOC_SESSION_KEY.
   Returns nil if AOC_SESSION_KEY is unset or if the request fails."
  [year day]
  (if (str/blank? session-key)
    (do (println "AOC_SESSION_KEY is not set; skipping input download.") nil)
    (try (-> "https://adventofcode.com/%d/day/%d/input"
             (format year day)
             (http/get {:headers {"User-Agent" user-agent,
                                  :cookie      (format "session=%s"
                                                       session-key)}})
             :body)
         (catch Exception e
           (println (format "Could not fetch input for %d/%d: %s"
                            year
                            day
                            (.getMessage e)))
           nil))))
