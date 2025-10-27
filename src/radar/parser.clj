(ns radar.parser
  "Functions for parsing ASCII radar and invader patterns into bit matrices.
   Pure functions for functional data transformation."
  (:require [clojure.string :as string]))

(defn char->bit
  "Convert a character to a bit value.
   'o' and 'O' become 1, all other characters become 0.
   
   Time Complexity: O(1)"
  [c]
  (if (or (= c \o) (= c \O)) 1 0))

(defn line->bits
  "Transform a string line into a vector of bits.
   
   Time Complexity: O(n) where n is the length of the line"
  [line]
  (mapv char->bit line))

(defn lines->matrix
  "Convert a sequence of string lines into a 2D bit matrix (vector of vectors).
   Each row is a vector of 1s and 0s.
   
   Time Complexity: O(m × n) where m is number of lines, n is average line length
   Space Complexity: O(m × n) for the resulting matrix"
  [lines]
  (mapv line->bits lines))

(defn parse-file
  "Read a file and return its contents as a bit matrix.
   Filters out empty lines.
   
   Time Complexity: O(m × n) where m is number of non-empty lines, n is average line length
   Space Complexity: O(m × n) for the resulting matrix"
  [filepath]
  (let [lines (->> (slurp filepath)
                   (string/split-lines)
                   (remove string/blank?))]
    (lines->matrix lines)))

