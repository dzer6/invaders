(ns radar.parser-test
  (:require [clojure.test :refer [deftest is testing]]
            [radar.parser :as parser]))

(deftest test-char->bit
  (testing "Character to bit conversion"
    (testing "lowercase 'o' converts to 1"
      (is (= 1 (parser/char->bit \o))))
    (testing "uppercase 'O' converts to 1"
      (is (= 1 (parser/char->bit \O))))
    (testing "dash '-' converts to 0"
      (is (= 0 (parser/char->bit \-))))
    (testing "any other character converts to 0"
      (is (= 0 (parser/char->bit \x)))
      (is (= 0 (parser/char->bit \space))))))

(deftest test-line->bits
  (testing "Line to bits conversion"
    (testing "simple line conversion"
      (is (= [1 0 1 0 1] (parser/line->bits "o-o-o"))))
    (testing "mixed case conversion"
      (is (= [1 1 0 0 1] (parser/line->bits "Oo--o"))))
    (testing "empty string"
      (is (= [] (parser/line->bits ""))))
    (testing "single character"
      (is (= [1] (parser/line->bits "o"))))))

(deftest test-lines->matrix
  (testing "Lines to matrix conversion"
    (testing "simple 2D matrix"
      (is (= [[1 0 1]
              [0 1 0]
              [1 0 1]]
             (parser/lines->matrix ["o-o"
                                    "-o-"
                                    "o-o"]))))
    (testing "maintains row structure"
      (let [result (parser/lines->matrix ["oo" "---" "o-o"])]
        (is (= 3 (count result)))
        (is (= [1 1] (first result)))
        (is (= [0 0 0] (second result)))))
    (testing "empty input"
      (is (= [] (parser/lines->matrix []))))
    (testing "handles mixed case"
      (is (= [[1 1] [0 0]]
             (parser/lines->matrix ["Oo" "--"]))))))

(deftest test-parse-file
  (testing "File parsing"
    (testing "parse invader file"
      (let [result (parser/parse-file "resources/invader1.txt")]
        (is (vector? result))
        (is (= 8 (count result)))
        (is (every? vector? result))
        (is (every? #(every? (fn [x] (or (= x 0) (= x 1))) %) result))))))

;; MECE: Edge case tests for parser
;; Mutually Exclusive: various character types, empty inputs, special cases
;; Collectively Exhaustive: all edge scenarios for parsing

(deftest test-char->bit-edge-cases
  (testing "Character to bit conversion edge cases"
    (testing "various non-standard characters should convert to 0"
      (is (= 0 (parser/char->bit \a)))
      (is (= 0 (parser/char->bit \1)))
      (is (= 0 (parser/char->bit \newline)))
      (is (= 0 (parser/char->bit \.)))
      (is (= 0 (parser/char->bit \*))))
    (testing "whitespace characters convert to 0"
      (is (= 0 (parser/char->bit \space)))
      (is (= 0 (parser/char->bit \tab))))))

(deftest test-line->bits-edge-cases
  (testing "Line to bits conversion edge cases"
    (testing "line with mixed valid and invalid characters"
      (is (= [1 0 1 0 0 1] (parser/line->bits "o-o.xO"))))
    (testing "line with only invalid characters"
      (is (= [0 0 0 0] (parser/line->bits "abc1"))))
    (testing "line with spaces and tabs"
      (is (= [1 0 0 1] (parser/line->bits "o \tO"))))))

(deftest test-lines->matrix-edge-cases
  (testing "Lines to matrix conversion edge cases"
    (testing "single line matrix"
      (is (= [[1 0 1]] (parser/lines->matrix ["o-o"]))))
    (testing "single character per line"
      (is (= [[1] [0] [1]] (parser/lines->matrix ["o" "-" "o"]))))
    (testing "jagged lines (different lengths)"
      (let [result (parser/lines->matrix ["oo" "o" "ooo"])]
        (is (= 3 (count result)))
        (is (= 2 (count (first result))))
        (is (= 1 (count (second result))))
        (is (= 3 (count (nth result 2))))))))

(deftest test-parse-file-edge-cases
  (testing "File parsing edge cases"
    (testing "file with blank lines are filtered"
      (let [result (parser/parse-file "resources/invader1.txt")]
        (is (every? seq result) "No empty vectors in result")))
    (testing "file with trailing newline"
      (let [result (parser/parse-file "resources/invader1.txt")]
        (is (every? #(every? (fn [x] (or (= x 0) (= x 1))) %) result)
            "All rows contain only 0s and 1s")))))

