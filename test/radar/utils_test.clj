(ns radar.utils-test
  (:require [clojure.test :refer [deftest is testing]]
            [radar.utils :as utils]))

(deftest test-submatrix
  (testing "Submatrix extraction"
    (let [matrix [[1 0 1 0 1]
                  [0 1 0 1 0]
                  [1 0 1 0 1]
                  [0 1 0 1 0]]]
      (testing "extract 2x2 window at top-left"
        (is (= [[1 0]
                [0 1]]
               (utils/submatrix matrix 0 0 2 2))))
      (testing "extract 2x2 window at different position"
        (is (= [[1 0]
                [0 1]]
               (utils/submatrix matrix 1 1 2 2))))
      (testing "extract 3x3 window"
        (is (= [[1 0 1]
                [0 1 0]
                [1 0 1]]
               (utils/submatrix matrix 0 0 3 3))))
      (testing "extract single row"
        (is (= [[1 0 1 0 1]]
               (utils/submatrix matrix 0 0 1 5))))
      (testing "extract at bottom-right corner"
        (is (= [[0 1]
                [1 0]]
               (utils/submatrix matrix 2 3 2 2)))))))

(deftest test-hamming-distance
  (testing "Hamming distance calculation"
    (testing "identical matrices have distance 0"
      (is (= 0 (utils/hamming-distance [[1 0 1]
                                         [0 1 0]]
                                        [[1 0 1]
                                         [0 1 0]]))))
    (testing "completely different matrices"
      (is (= 6 (utils/hamming-distance [[1 1 1]
                                         [1 1 1]]
                                        [[0 0 0]
                                         [0 0 0]]))))
    (testing "single difference"
      (is (= 1 (utils/hamming-distance [[1 0 1]
                                         [0 1 0]]
                                        [[1 0 1]
                                         [0 0 0]]))))
    (testing "multiple differences"
      (is (= 2 (utils/hamming-distance [[1 0 1 0]
                                         [0 1 0 1]]
                                        [[0 0 0 0]
                                         [0 1 0 1]]))))
    (testing "works with single row"
      (is (= 1 (utils/hamming-distance [[1 0 1 0]]
                                        [[0 0 1 0]]))))
    (testing "works with single column"
      (is (= 1 (utils/hamming-distance [[1] [0] [1]]
                                        [[1] [0] [0]]))))))

;; MECE: Edge case tests for utils
;; Mutually Exclusive: boundary conditions, extreme sizes
;; Collectively Exhaustive: all edge scenarios for matrix operations

(deftest test-submatrix-edge-cases
  (testing "Submatrix extraction edge cases"
    (testing "extract entire matrix"
      (let [matrix [[1 0] [0 1]]]
        (is (= [[1 0] [0 1]] (utils/submatrix matrix 0 0 2 2)))))
    (testing "extract single element"
      (let [matrix [[1 0 1] [0 1 0]]]
        (is (= [[1]] (utils/submatrix matrix 0 0 1 1)))
        (is (= [[1]] (utils/submatrix matrix 1 1 1 1)))))
    (testing "extract single column"
      (let [matrix [[1 0 1] [0 1 0] [1 0 1]]]
        (is (= [[0] [1] [0]] (utils/submatrix matrix 0 1 3 1)))))
    (testing "extract from large matrix"
      (let [matrix (vec (repeat 100 (vec (range 100))))]
        (is (= [[50 51] [50 51]] (utils/submatrix matrix 50 50 2 2)))))))

(deftest test-hamming-distance-edge-cases
  (testing "Hamming distance edge cases"
    (testing "single element matrices"
      (is (= 0 (utils/hamming-distance [[1]] [[1]])))
      (is (= 1 (utils/hamming-distance [[1]] [[0]]))))
    (testing "empty matrices"
      (is (= 0 (utils/hamming-distance [[]] [[]]))))
    (testing "large identical matrices"
      (let [large-matrix (vec (repeat 50 (vec (repeat 50 1))))]
        (is (= 0 (utils/hamming-distance large-matrix large-matrix)))))
    (testing "large completely different matrices"
      (let [matrix-ones (vec (repeat 10 (vec (repeat 10 1))))
            matrix-zeros (vec (repeat 10 (vec (repeat 10 0))))]
        (is (= 100 (utils/hamming-distance matrix-ones matrix-zeros)))))))

