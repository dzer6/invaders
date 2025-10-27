(ns radar.core
  "Main entry point and CLI orchestration for the radar invader detection system."
  (:require [clojure.tools.cli :refer [parse-opts]]
            [clojure.string :as string]
            [radar.parser :as parser]
            [radar.matcher :as matcher])
  (:gen-class))

(def cli-options
  [["-m" "--max-mismatches NUM" "Maximum number of allowed mismatches (default: 5)"
    :default 5
    :parse-fn #(Integer/parseInt %)
    :validate [#(>= % 0) "Must be a non-negative integer"]]
   ["-h" "--help" "Show this help message"]])

(defn usage [options-summary]
  (->> ["Space Invaders Radar Detection System"
        ""
        "Usage: clj -M -m radar.core [options] RADAR_FILE INVADER_FILE..."
        ""
        "Options:"
        options-summary
        ""
        "Arguments:"
        "  RADAR_FILE     Path to the radar sample file"
        "  INVADER_FILE   One or more invader pattern files"
        ""
        "Example:"
        "  clj -M -m radar.core resources/radar.txt resources/invader1.txt resources/invader2.txt"
        "  clj -M -m radar.core --max-mismatches 3 resources/radar.txt resources/invader1.txt"]
       (string/join \newline)))

(defn error-msg [errors]
  (str "Error parsing arguments:\n\n"
       (string/join \newline errors)))

(defn extract-filename
  "Extract just the filename without path or extension for display."
  [filepath]
  (-> filepath
      (string/split #"/")
      last
      (string/replace #"\.[^.]+$" "")))

(defn format-results
  "Format detection results for human-readable output."
  [results]
  (doseq [{:keys [invader matches]} results]
    (println (str "\nInvader: " invader))
    (if (empty? matches)
      (println "  No matches found")
      (doseq [{:keys [x y mismatches]} matches]
        (println (str "  Match at (x=" x ", y=" y ") with " mismatches 
                      (if (= mismatches 1) " mismatch" " mismatches")))))))

(defn validate-args
  "Validate command line arguments."
  [args]
  (let [{:keys [options arguments errors summary]} (parse-opts args cli-options)]
    (cond
      (:help options)
      {:exit-message (usage summary) :ok? true}
      
      errors
      {:exit-message (error-msg errors)}
      
      (< (count arguments) 2)
      {:exit-message (str "Error: At least one radar file and one invader file required.\n\n"
                          (usage summary))}
      
      :else
      {:options options
       :radar-file (first arguments)
       :invader-files (rest arguments)})))

(defn run
  "Main application logic."
  [{:keys [options radar-file invader-files]}]
  (try
    (let [max-mismatches (:max-mismatches options)
          radar-bits (parser/parse-file radar-file)
          invaders (into {} (map (fn [filepath]
                                   [(extract-filename filepath)
                                    (parser/parse-file filepath)])
                                 invader-files))
          results (matcher/detect-invaders radar-bits invaders max-mismatches)]
      (println (str "Scanning radar with max-mismatches=" max-mismatches "...\n"))
      (format-results results)
      (println))
    (catch Exception e
      (println "Error:" (.getMessage e))
      (System/exit 1))))

(defn -main
  "Entry point for the application."
  [& args]
  (let [{:keys [exit-message ok? options radar-file invader-files]} (validate-args args)]
    (if exit-message
      (do
        (println exit-message)
        (System/exit (if ok? 0 1)))
      (run {:options options :radar-file radar-file :invader-files invader-files}))))

