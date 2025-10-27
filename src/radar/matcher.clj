(ns radar.matcher
  "Core pattern matching logic for detecting invaders in radar samples.
   Uses sliding window approach with Hamming distance for fuzzy matching."
  (:require [radar.utils :as utils]))

(defn find-matches
  "Find all positions in radar where invader appears within the mismatch threshold.
   Uses a sliding window algorithm to search for pattern matches.
   Returns a sequence of match maps with :x, :y, and :mismatches keys.
   
   Parameters:
   - radar-bits: 2D bit matrix (vector of vectors) of dimensions R × C
   - invader-bits: 2D bit matrix to search for of dimensions I × J
   - max-mismatches: maximum allowed Hamming distance
   
   Returns: sequence of {:x col :y row :mismatches n}
   
   Time Complexity: O(R × C × I × J) where:
     - (R-I+1) × (C-J+1) positions to check
     - Each position: O(I × J) for window extraction + Hamming distance
   Space Complexity: O(I × J) for temporary window storage per iteration"
  [radar-bits invader-bits max-mismatches]
  (let [invader-height (count invader-bits)
        invader-width (count (first invader-bits))
        radar-height (count radar-bits)
        radar-width (count (first radar-bits))]
    (for [row (range 0 (inc (- radar-height invader-height)))
          col (range 0 (inc (- radar-width invader-width)))
          :let [window (utils/submatrix radar-bits row col invader-height invader-width)
                mismatches (utils/hamming-distance window invader-bits)]
          :when (<= mismatches max-mismatches)]
      {:x col :y row :mismatches mismatches})))

(defn detect-invaders
  "Detect multiple invaders in a radar sample.
   Applies sliding window pattern matching for each invader independently.
   
   Parameters:
   - radar-bits: 2D bit matrix of the radar sample (R × C)
   - invaders-map: map of invader-name -> invader-bits (k invaders of size I × J)
   - max-mismatches: maximum allowed Hamming distance
   
   Returns: vector of {:invader name :matches [...]} maps
   
   Time Complexity: O(k × R × C × I × J) where k is the number of invaders
   Space Complexity: O(k × m) where m is the average number of matches per invader"
  [radar-bits invaders-map max-mismatches]
  (mapv (fn [[invader-name invader-bits]]
          {:invader invader-name
           :matches (vec (find-matches radar-bits invader-bits max-mismatches))})
        invaders-map))

