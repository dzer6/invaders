(ns radar.matcher-test
  (:require [clojure.test :refer [deftest is testing]]
            [radar.matcher :as matcher]
            [radar.parser :as parser]))

(deftest test-find-matches-exact
  (testing "Finding exact matches (max-mismatches = 0)"
    (let [invader [[1 0 1]
                   [0 1 0]
                   [1 0 1]]
          radar [[0 0 0 0 0]
                 [0 1 0 1 0]
                 [0 0 1 0 0]
                 [0 1 0 1 0]
                 [0 0 0 0 0]]]
      (testing "exact match at position (1,1)"
        (let [matches (matcher/find-matches radar invader 0)]
          (is (= 1 (count matches)))
          (is (= {:x 1 :y 1 :mismatches 0} (first matches)))))
      
      (testing "no match when no exact pattern exists"
        (let [different-invader [[1 1 1]
                                 [1 1 1]
                                 [1 1 1]]
              matches (matcher/find-matches radar different-invader 0)]
          (is (empty? matches)))))))

(deftest test-find-matches-fuzzy
  (testing "Finding fuzzy matches (max-mismatches > 0)"
    (let [invader [[1 0 1]
                   [0 1 0]
                   [1 0 1]]
          radar-with-noise [[0 0 0 0 0]
                            [0 1 1 1 0]
                            [0 0 1 0 0]
                            [0 1 0 1 0]
                            [0 0 0 0 0]]]
      (testing "match with one mismatch"
        (let [matches (matcher/find-matches radar-with-noise invader 1)]
          (is (= 1 (count matches)))
          (is (= 1 (:mismatches (first matches))))))
      
      (testing "no match when mismatches exceed threshold"
        (let [matches (matcher/find-matches radar-with-noise invader 0)]
          (is (empty? matches)))))))

(deftest test-find-matches-multiple
  (testing "Finding multiple matches in same radar"
    (let [invader [[1 0]
                   [0 1]]
          radar [[1 0 1 0]
                 [0 1 0 1]
                 [1 0 1 0]]]
      (testing "finds all overlapping matches"
        (let [matches (matcher/find-matches radar invader 0)]
          (is (= 3 (count matches)))
          (is (some #(= {:x 0 :y 0 :mismatches 0} %) matches))
          (is (some #(= {:x 2 :y 0 :mismatches 0} %) matches))
          (is (some #(= {:x 1 :y 1 :mismatches 0} %) matches)))))))

(deftest test-find-matches-edge-cases
  (testing "Edge cases for pattern matching"
    (testing "invader same size as radar"
      (let [pattern [[1 0]
                     [0 1]]
            matches (matcher/find-matches pattern pattern 0)]
        (is (= 1 (count matches)))
        (is (= {:x 0 :y 0 :mismatches 0} (first matches)))))
    
    (testing "invader at corner positions"
      (let [invader [[1 1]
                     [1 1]]
            radar [[1 1 0 0]
                   [1 1 0 0]
                   [0 0 1 1]
                   [0 0 1 1]]
            matches (matcher/find-matches radar invader 0)]
        (is (= 2 (count matches)))
        (is (some #(= {:x 0 :y 0 :mismatches 0} %) matches))
        (is (some #(= {:x 2 :y 2 :mismatches 0} %) matches))))))

(deftest test-detect-invaders
  (testing "Detecting multiple invaders"
    (let [radar [[1 0 1 0 0 1]
                 [0 1 0 0 1 0]
                 [1 0 1 0 0 1]]
          invader1 [[1 0]
                    [0 1]
                    [1 0]]
          invader2 [[0 1]
                    [1 0]
                    [0 1]]
          invaders {"inv1" invader1
                    "inv2" invader2}]
      (testing "detects both invaders with their matches"
        (let [results (matcher/detect-invaders radar invaders 0)]
          (is (= 2 (count results)))
          (let [inv1-result (first (filter #(= "inv1" (:invader %)) results))
                inv2-result (first (filter #(= "inv2" (:invader %)) results))]
            (is (seq (:matches inv1-result)))
            (is (seq (:matches inv2-result)))))))))

(deftest test-with-real-patterns
  (testing "Real invader patterns from files"
    (let [invader1 (parser/parse-file "resources/invader1.txt")
          invader2 (parser/parse-file "resources/invader2.txt")
          radar (parser/parse-file "resources/radar.txt")]
      (testing "invader patterns are correctly parsed"
        (is (= 8 (count invader1)))
        (is (= 8 (count invader2))))
      
      (testing "can search for invaders in radar"
        (let [matches1 (matcher/find-matches radar invader1 10)
              matches2 (matcher/find-matches radar invader2 10)]
          (is (coll? matches1))
          (is (coll? matches2))
          (is (or (seq matches1) (seq matches2))))))))

;; MECE: Edge case tests for matcher
;; Mutually Exclusive: boundary sizes, extreme thresholds, empty inputs
;; Collectively Exhaustive: all edge scenarios for pattern matching

(deftest test-find-matches-size-edge-cases
  (testing "Pattern matching with extreme size relationships"
    (testing "invader is 1x1"
      (let [invader [[1]]
            radar [[1 0 1]
                   [0 1 0]
                   [1 0 1]]
            matches (matcher/find-matches radar invader 0)]
        (is (= 5 (count matches)))
        (is (some #(= {:x 0 :y 0 :mismatches 0} %) matches))
        (is (some #(= {:x 2 :y 0 :mismatches 0} %) matches))))
    
    (testing "radar is 1x1, invader is 1x1"
      (let [pattern [[1]]
            matches-exact (matcher/find-matches pattern pattern 0)
            matches-diff (matcher/find-matches [[0]] pattern 0)]
        (is (= 1 (count matches-exact)))
        (is (= {:x 0 :y 0 :mismatches 0} (first matches-exact)))
        (is (empty? matches-diff))))
    
    (testing "invader larger than radar - no matches possible"
      (let [large-invader [[1 0 1]
                           [0 1 0]
                           [1 0 1]]
            small-radar [[1 0]]
            matches (matcher/find-matches small-radar large-invader 0)]
        (is (empty? matches))))
    
    (testing "invader same height as radar"
      (let [invader [[1]
                     [0]
                     [1]]
            radar [[1 0 1]
                   [0 1 0]
                   [1 0 1]]
            matches (matcher/find-matches radar invader 0)]
        (is (= 2 (count matches)))
        (is (some #(= {:x 0 :y 0 :mismatches 0} %) matches))
        (is (some #(= {:x 2 :y 0 :mismatches 0} %) matches))))
    
    (testing "invader same width as radar"
      (let [invader [[1 0 1]]
            radar [[1 0 1]
                   [0 1 0]
                   [1 0 1]]
            matches (matcher/find-matches radar invader 0)]
        (is (= 2 (count matches)))
        (is (some #(= {:x 0 :y 0 :mismatches 0} %) matches))
        (is (some #(= {:x 0 :y 2 :mismatches 0} %) matches))))))

(deftest test-find-matches-threshold-edge-cases
  (testing "Pattern matching with extreme mismatch thresholds"
    (let [invader [[1 0 1]
                   [0 1 0]
                   [1 0 1]]
          radar [[0 0 0 0]
                 [0 1 0 1 0]
                 [0 0 1 0 0]
                 [0 1 0 1 0]]]
      (testing "max-mismatches = 0 requires exact match"
        (let [matches (matcher/find-matches radar invader 0)]
          (is (= 1 (count matches)))))
      
      (testing "max-mismatches exceeds total pattern size allows everything"
        (let [matches (matcher/find-matches radar invader 100)]
          (is (pos? (count matches)))
          (is (every? #(<= (:mismatches %) 100) matches))))
      
      (testing "max-mismatches = total pattern size - 1"
        (let [pattern-size 9
              matches (matcher/find-matches radar invader (dec pattern-size))]
          (is (every? #(< (:mismatches %) pattern-size) matches)))))))

(deftest test-find-matches-empty-edge-cases
  (testing "Pattern matching with empty inputs"
    (testing "empty radar returns empty results"
      (let [invader [[1 0] [0 1]]
            matches (matcher/find-matches [] invader 5)]
        (is (empty? matches))))
    
    (testing "empty invader matches everywhere (edge case behavior)"
      (let [radar [[1 0 1] [0 1 0] [1 0 1]]
            matches (matcher/find-matches radar [] 5)]
        ;; Empty pattern technically matches with 0 mismatches at every position
        ;; This is mathematically correct: hamming-distance of empty matrices is 0
        (is (seq matches))
        (is (every? #(= 0 (:mismatches %)) matches))))))

(deftest test-find-matches-dense-patterns
  (testing "Pattern matching with all-ones and all-zeros"
    (testing "all-ones invader in all-ones radar"
      (let [invader [[1 1] [1 1]]
            radar [[1 1 1] [1 1 1] [1 1 1]]
            matches (matcher/find-matches radar invader 0)]
        (is (= 4 (count matches)))
        (is (every? #(= 0 (:mismatches %)) matches))))
    
    (testing "all-zeros invader in all-zeros radar"
      (let [invader [[0 0] [0 0]]
            radar [[0 0 0] [0 0 0] [0 0 0]]
            matches (matcher/find-matches radar invader 0)]
        (is (= 4 (count matches)))
        (is (every? #(= 0 (:mismatches %)) matches))))
    
    (testing "all-ones invader in all-zeros radar with tolerance"
      (let [invader [[1 1] [1 1]]
            radar [[0 0 0] [0 0 0] [0 0 0]]
            matches-strict (matcher/find-matches radar invader 3)
            matches-loose (matcher/find-matches radar invader 4)]
        (is (empty? matches-strict))
        (is (= 4 (count matches-loose)))
        (is (every? #(= 4 (:mismatches %)) matches-loose))))))

(deftest test-detect-invaders-edge-cases
  (testing "Detecting invaders edge cases"
    (testing "empty invaders map"
      (let [radar [[1 0] [0 1]]
            results (matcher/detect-invaders radar {} 5)]
        (is (empty? results))))
    
    (testing "single invader with no matches"
      (let [radar [[0 0] [0 0]]
            invader [[1 1] [1 1]]
            results (matcher/detect-invaders radar {"inv" invader} 0)]
        (is (= 1 (count results)))
        (is (= "inv" (:invader (first results))))
        (is (empty? (:matches (first results))))))
    
    (testing "multiple invaders all matching at same position"
      (let [radar [[1 0 1]
                   [0 1 0]
                   [1 0 1]]
            inv1 [[1 0] [0 1]]
            inv2 [[0 1] [1 0]]
            results (matcher/detect-invaders radar {"i1" inv1 "i2" inv2} 0)]
        (is (= 2 (count results)))
        (is (every? #(seq (:matches %)) results))))))

