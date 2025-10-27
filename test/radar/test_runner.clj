(ns radar.test-runner
  (:require [clojure.test :refer [run-tests]]
            [radar.parser-test]
            [radar.utils-test]
            [radar.matcher-test]
            [radar.core-test]))

(defn -main []
  (let [summary (run-tests 'radar.parser-test
                           'radar.utils-test
                           'radar.matcher-test
                           'radar.core-test)]
    (System/exit (if (and (zero? (:fail summary))
                          (zero? (:error summary)))
                   0
                   1))))

