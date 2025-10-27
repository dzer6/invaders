(ns radar.core-test
  (:require [clojure.test :refer [deftest is testing]]
            [radar.core :as core]
            [clojure.string :as string]))

;; MECE: Test extract-filename function
;; Mutually Exclusive cases: path with extension, without extension, nested paths
;; Collectively Exhaustive: covers all filename extraction scenarios

(deftest test-extract-filename
  (testing "Extract filename from various path formats"
    (is (= "invader1" (core/extract-filename "resources/invader1.txt"))
        "Relative path with extension")
    (is (= "radar" (core/extract-filename "path/to/radar.txt"))
        "Nested path with extension")
    (is (= "test" (core/extract-filename "/absolute/path/to/test.dat"))
        "Absolute path with extension")
    (is (= "file" (core/extract-filename "file"))
        "Filename without path or extension")))

;; MECE: Test validate-args function
;; Mutually Exclusive outcomes: help request, errors (various types), valid args
;; Collectively Exhaustive: all possible CLI input scenarios

(deftest test-validate-args-help
  (testing "Help flag returns help message"
    (let [result (core/validate-args ["--help"])]
      (is (:ok? result) "Help request marked as OK")
      (is (:exit-message result) "Help message present")
      (is (string/includes? (:exit-message result) "Space Invaders"))
      (is (nil? (:options result)) "No options when help requested"))))

(deftest test-validate-args-errors
  (testing "Invalid arguments return errors"
    (testing "No arguments"
      (let [result (core/validate-args [])]
        (is (not (:ok? result)) "Marked as not OK")
        (is (:exit-message result) "Error message present")
        (is (string/includes? (string/lower-case (:exit-message result)) "at least one"))))
    
    (testing "Only radar file, no invader files"
      (let [result (core/validate-args ["radar.txt"])]
        (is (not (:ok? result)))
        (is (string/includes? (string/lower-case (:exit-message result)) "at least one"))))
    
    (testing "Invalid max-mismatches: negative number"
      (let [result (core/validate-args ["--max-mismatches" "-5" "r.txt" "i.txt"])]
        (is (:exit-message result))
        (is (string/includes? (:exit-message result) "Error"))))
    
    (testing "Invalid max-mismatches: non-numeric"
      (let [result (core/validate-args ["--max-mismatches" "abc" "r.txt" "i.txt"])]
        (is (:exit-message result))
        (is (string/includes? (:exit-message result) "Error"))))))

(deftest test-validate-args-valid
  (testing "Valid arguments are correctly parsed"
    (testing "Minimum valid: one radar, one invader, default mismatches"
      (let [result (core/validate-args ["radar.txt" "invader1.txt"])]
        (is (nil? (:exit-message result)) "No error message")
        (is (= "radar.txt" (:radar-file result)))
        (is (= ["invader1.txt"] (:invader-files result)))
        (is (= 5 (get-in result [:options :max-mismatches])) "Default is 5")))
    
    (testing "Multiple invader files"
      (let [result (core/validate-args ["r.txt" "i1.txt" "i2.txt" "i3.txt"])]
        (is (nil? (:exit-message result)))
        (is (= ["i1.txt" "i2.txt" "i3.txt"] (:invader-files result)))
        (is (= 3 (count (:invader-files result))))))
    
    (testing "Custom max-mismatches"
      (let [result (core/validate-args ["--max-mismatches" "10" "r.txt" "i.txt"])]
        (is (nil? (:exit-message result)))
        (is (= 10 (get-in result [:options :max-mismatches])))))
    
    (testing "Max-mismatches with short flag"
      (let [result (core/validate-args ["-m" "15" "r.txt" "i.txt"])]
        (is (nil? (:exit-message result)))
        (is (= 15 (get-in result [:options :max-mismatches])))))
    
    (testing "Zero max-mismatches is valid"
      (let [result (core/validate-args ["-m" "0" "r.txt" "i.txt"])]
        (is (nil? (:exit-message result)))
        (is (= 0 (get-in result [:options :max-mismatches])))))))

;; MECE: Test usage and error-msg (simple pure functions)

(deftest test-usage
  (testing "Usage message contains all required sections"
    (let [msg (core/usage "TEST_OPTIONS")]
      (is (string/includes? msg "Space Invaders Radar Detection System"))
      (is (string/includes? msg "Usage:"))
      (is (string/includes? msg "TEST_OPTIONS"))
      (is (string/includes? msg "RADAR_FILE"))
      (is (string/includes? msg "INVADER_FILE"))
      (is (string/includes? msg "Example:")))))

(deftest test-error-msg
  (testing "Error message formatting"
    (let [msg (core/error-msg ["Error 1" "Error 2"])]
      (is (string/includes? msg "Error parsing arguments"))
      (is (string/includes? msg "Error 1"))
      (is (string/includes? msg "Error 2")))))

;; MECE: Test format-results function
;; Mutually Exclusive: no matches, single match, multiple matches, mismatch count variants
;; Collectively Exhaustive: all output formatting scenarios

(deftest test-format-results-no-matches
  (testing "Formatting when no matches found"
    (let [output (with-out-str
                   (core/format-results [{:invader "test" :matches []}]))]
      (is (string/includes? output "Invader: test"))
      (is (string/includes? output "No matches found")))))

(deftest test-format-results-single-match
  (testing "Formatting single match scenarios"
    (testing "One mismatch (singular)"
      (let [output (with-out-str
                     (core/format-results [{:invader "inv1"
                                            :matches [{:x 10 :y 20 :mismatches 1}]}]))]
        (is (string/includes? output "Invader: inv1"))
        (is (string/includes? output "Match at (x=10, y=20)"))
        (is (string/includes? output "1 mismatch"))
        (is (not (string/includes? output "mismatches")))
        "Should use singular 'mismatch'"))
    
    (testing "Zero mismatches (plural)"
      (let [output (with-out-str
                     (core/format-results [{:invader "perfect"
                                            :matches [{:x 0 :y 0 :mismatches 0}]}]))]
        (is (string/includes? output "0 mismatches"))
        "Should use plural 'mismatches'"))
    
    (testing "Multiple mismatches (plural)"
      (let [output (with-out-str
                     (core/format-results [{:invader "inv2"
                                            :matches [{:x 5 :y 10 :mismatches 3}]}]))]
        (is (string/includes? output "3 mismatches"))
        "Should use plural 'mismatches'")))) 

(deftest test-format-results-multiple-matches
  (testing "Formatting multiple matches for single invader"
    (let [output (with-out-str
                   (core/format-results [{:invader "inv"
                                          :matches [{:x 1 :y 1 :mismatches 2}
                                                   {:x 5 :y 10 :mismatches 3}
                                                   {:x 20 :y 30 :mismatches 1}]}]))]
      (is (string/includes? output "Invader: inv"))
      (is (string/includes? output "Match at (x=1, y=1)"))
      (is (string/includes? output "Match at (x=5, y=10)"))
      (is (string/includes? output "Match at (x=20, y=30)"))
      (is (= 3 (count (re-seq #"Match at" output)))
          "Should have exactly 3 match lines"))))

(deftest test-format-results-multiple-invaders
  (testing "Formatting multiple invaders with varying matches"
    (let [output (with-out-str
                   (core/format-results [{:invader "inv1" 
                                          :matches [{:x 1 :y 1 :mismatches 1}]}
                                        {:invader "inv2"
                                          :matches []}
                                        {:invader "inv3"
                                          :matches [{:x 2 :y 2 :mismatches 2}
                                                   {:x 3 :y 3 :mismatches 3}]}]))]
      (is (string/includes? output "Invader: inv1"))
      (is (string/includes? output "Invader: inv2"))
      (is (string/includes? output "Invader: inv3"))
      (is (string/includes? output "No matches found"))
      (is (= 3 (count (re-seq #"Match at" output)))))))

;; MECE: Test run function with real files
;; Collectively Exhaustive: valid execution path

(deftest test-run-integration
  (testing "Integration test with real files"
    (let [output (with-out-str
                   (core/run {:options {:max-mismatches 10}
                              :radar-file "resources/radar.txt"
                              :invader-files ["resources/invader1.txt" 
                                             "resources/invader2.txt"]}))]
      (is (string/includes? output "Scanning radar with max-mismatches=10"))
      (is (string/includes? output "Invader: invader1"))
      (is (string/includes? output "Invader: invader2"))
      (is (or (string/includes? output "Match at")
              (string/includes? output "No matches found"))
          "Should show results"))))

(deftest test-run-with-single-invader
  (testing "Run with single invader file"
    (let [output (with-out-str
                   (core/run {:options {:max-mismatches 15}
                              :radar-file "resources/radar.txt"
                              :invader-files ["resources/invader2.txt"]}))]
      (is (string/includes? output "Scanning radar with max-mismatches=15"))
      (is (string/includes? output "Invader: invader2")))))

;; MECE: Edge case tests for core
;; Mutually Exclusive: extreme values, boundary conditions, special characters
;; Collectively Exhaustive: all edge scenarios for CLI and file handling

(deftest test-extract-filename-edge-cases
  (testing "Extract filename edge cases"
    (testing "multiple dots in filename"
      (is (= "file.backup" (core/extract-filename "path/file.backup.txt"))))
    (testing "no extension"
      (is (= "readme" (core/extract-filename "path/to/readme"))))
    (testing "hidden file (starts with dot)"
      (is (= "" (core/extract-filename "path/.gitignore"))))
    (testing "file with spaces"
      (is (= "my file" (core/extract-filename "path/my file.txt"))))
    (testing "deeply nested path"
      (is (= "file" (core/extract-filename "/a/b/c/d/e/f/file.dat"))))))

(deftest test-validate-args-edge-cases
  (testing "Validate arguments edge cases"
    (testing "very large max-mismatches value"
      (let [result (core/validate-args ["-m" "999999" "r.txt" "i.txt"])]
        (is (nil? (:exit-message result)))
        (is (= 999999 (get-in result [:options :max-mismatches])))))
    
    (testing "many invader files"
      (let [files (vec (concat ["r.txt"] (map #(str "i" % ".txt") (range 100))))
            result (core/validate-args files)]
        (is (nil? (:exit-message result)))
        (is (= 100 (count (:invader-files result))))))
    
    (testing "max-mismatches with equals sign format"
      (let [result (core/validate-args ["--max-mismatches=7" "r.txt" "i.txt"])]
        (is (nil? (:exit-message result)))
        (is (= 7 (get-in result [:options :max-mismatches])))))
    
    (testing "files with special characters in names"
      (let [result (core/validate-args ["radar-v2.txt" "invader_1.txt" "invader-2.txt"])]
        (is (nil? (:exit-message result)))
        (is (= 2 (count (:invader-files result))))))
    
    (testing "invalid option before files"
      (let [result (core/validate-args ["--unknown-option" "r.txt" "i.txt"])]
        (is (:exit-message result))
        (is (string/includes? (:exit-message result) "Error"))))
    
    (testing "multiple help flags"
      (let [result (core/validate-args ["-h" "--help"])]
        (is (:ok? result))
        (is (:exit-message result))))))

(deftest test-format-results-edge-cases
  (testing "Formatting results edge cases"
    (testing "very large coordinates"
      (let [output (with-out-str
                     (core/format-results [{:invader "test"
                                            :matches [{:x 999999 :y 888888 :mismatches 0}]}]))]
        (is (string/includes? output "x=999999"))
        (is (string/includes? output "y=888888"))))
    
    (testing "many matches for single invader"
      (let [matches (vec (map (fn [i] {:x i :y i :mismatches 0}) (range 100)))
            output (with-out-str
                     (core/format-results [{:invader "busy" :matches matches}]))]
        (is (= 100 (count (re-seq #"Match at" output))))))
    
    (testing "invader name with special characters"
      (let [output (with-out-str
                     (core/format-results [{:invader "inv-1_v2.0"
                                            :matches [{:x 1 :y 1 :mismatches 1}]}]))]
        (is (string/includes? output "Invader: inv-1_v2.0"))))
    
    (testing "zero coordinates (top-left corner)"
      (let [output (with-out-str
                     (core/format-results [{:invader "corner"
                                            :matches [{:x 0 :y 0 :mismatches 0}]}]))]
        (is (string/includes? output "(x=0, y=0)"))))
    
    (testing "very high mismatch count"
      (let [output (with-out-str
                     (core/format-results [{:invader "noisy"
                                            :matches [{:x 1 :y 1 :mismatches 9999}]}]))]
        (is (string/includes? output "9999 mismatches"))))))
