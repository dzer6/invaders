(ns radar.utils
  "Utility functions for matrix operations.
   Pure functions for matrix manipulation and comparison.")

(defn submatrix
  "Extract a submatrix from matrix starting at position (row, col)
   with specified height and width.
   Returns a vector of vectors representing the window.
   
   Time Complexity: O(h × w) where h = height, w = width of submatrix
   Space Complexity: O(h × w) for the new submatrix"
  [matrix row col height width]
  (mapv (fn [r]
          (subvec (get matrix r) col (+ col width)))
        (range row (+ row height))))

(defn hamming-distance
  "Calculate the Hamming distance between two matrices.
   Returns the count of positions where the two matrices differ.
   Assumes matrices are the same dimensions.
   
   Time Complexity: O(h × w) where h × w is the total number of elements
   Space Complexity: O(h × w) for flattened temporary sequences"
  [matrix1 matrix2]
  (let [flat1 (flatten matrix1)
        flat2 (flatten matrix2)]
    (reduce + (map #(if (= %1 %2) 0 1) flat1 flat2))))

