(ns aoc.helpers.meta
  (:require [hyperfiddle.rcf :as rcf]))

(def current-year 2026)
(def aoc-years (range 2015 (inc current-year)))

(defn days-in-year
  "Returns the number of Advent of Code puzzle days for a given year.
   2015-2024 have 25 days; 2025 onward have 12 days."
  [year]
  (if (>= year 2025) 12 25))

(defn max-stars-in-year
  "Returns the maximum number of stars available in a given year."
  [year]
  (* 2 (days-in-year year)))

(def total-trophies (reduce + (map days-in-year aoc-years)))
(def total-stars (* 2 total-trophies))

(def themes
  "Canonical registry of allowed puzzle themes (ordered for documentation).
   Each entry is `[theme-key icon label description]`."
  [[:computers      ":computer:"       "Computers & VM"           "Intcode, assembly, registers, circuits, memory, disks, and hardware"]
   [:security       ":lock:"           "Security & Crypto"        "Passwords, passphrases, MD5/hashing, keypads, locks, and ciphers"]
   [:travel         ":compass:"        "Travel & Navigation"      "Sleigh routes, taxis, flights, passports, trails, bridges, and rockets"]
   [:submarine      ":ocean:"          "Submarine & Ocean"        "Sonar, diving, vents, marine life, smoke basins, and piers"]
   [:logistics      ":package:"        "Logistics & Factory"      "Wrapping, packing, inventory, cranes, printing, gears, and factories"]
   [:games          ":game_die:"       "Games & Puzzles"          "Cards, bingo, chess, word searches, Josephus, and playgrounds"]
   [:communications ":satellite:"      "Signals & Communications" "Signals, IPv7, radios, antennas, tuning, adapters, and beacons"]
   [:nature         ":evergreen_tree:" "Nature & Expedition"      "Snow, forests, gardens, seeds, wastelands, farmland, and alchemy"]
   [:north-pole     ":santa:"          "North Pole & Elves"       "Santa's house, lights, elves, cafeteria, gift shops, and time travel"]])

(def theme-icons
  "Map of theme keyword to GitHub emoji shortcode."
  (into {} (map (fn [[k icon _ _]] [k icon]) themes)))

(def valid-theme-keys
  "Set of all registered theme keywords."
  (set (map first themes)))

(defn valid-theme?
  "Returns true if `theme` is in the canonical `themes` registry."
  [theme]
  (contains? valid-theme-keys theme))

(defn get-padded-day
  "Returns padded day, as represented in various codes/docs
   1 becomes 01, 10 remains 10"
  [day]
  (format "%02d" day))

(defn get-ns-string
  "Returns the namespace string for a given solution
   (i.e for 2015 1 - aoc.year-2015.day-01)"
  [year day]
  (let [padded-day (get-padded-day day)]
    (str "aoc.year-" year ".day-" padded-day)))

(defn valid-year-day?
  "Check if the year and day are valid.
  Year should be between 2015 and current-year, and day should be valid for that year."
  [year day]
  (and (<= 2015 year current-year)
       (<= 1 day (days-in-year year))))

(defn get-input-file-name
  "Construct the input file name based on year and day.
  If a prefix is provided, it will be used to construct the file path.
  The default prefix is 'inputs'."
  ([year day prefix] (str prefix "/" year "_" (get-padded-day day) ".txt"))
  ([year day] (get-input-file-name year day "inputs")))

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 (get-ns-string 2015 1) := "aoc.year-2015.day-01"
 (get-ns-string 2025 12) := "aoc.year-2025.day-12"
 (get-input-file-name 2015 1) := "inputs/2015_01.txt"
 (get-input-file-name 2024 12) := "inputs/2024_12.txt"
 (get-input-file-name 2015 1 "test") := "test/2015_01.txt"
 (get-input-file-name 2024 12 "test") := "test/2024_12.txt")

(rcf/tests
 (days-in-year 2015) := 25
 (days-in-year 2024) := 25
 (days-in-year 2025) := 12
 (days-in-year 2026) := 12
 (max-stars-in-year 2024) := 50
 (max-stars-in-year 2025) := 24)

(rcf/tests
 (valid-year-day? 2015 1) := true
 (valid-year-day? 2024 12) := true
 (valid-year-day? 2024 25) := true
 (valid-year-day? 2024 26) := false
 (valid-year-day? 2025 12) := true
 (valid-year-day? 2025 13) := false
 (valid-year-day? 2026 1) := true
 (valid-year-day? 2026 12) := true
 (valid-year-day? 2026 13) := false
 (valid-year-day? 2027 1) := false
 (valid-year-day? 2011 1) := false
 (valid-year-day? 2024 0) := false
 (valid-theme? :computers) := true
 (valid-theme? :submarine) := true
 (theme-icons :computers) := ":computer:"
 (theme-icons :submarine) := ":ocean:"
 (valid-theme? :random-made-up-theme) := false
 (valid-theme? nil) := false)
