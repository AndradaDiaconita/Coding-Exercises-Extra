(ns a3comp348.app
  (:require [db])
  (:require [menu]))

;; load data and check if the loaded data is not empty
(defn load-data [filename]
  (let [data (db/load-data filename)]
    (if (seq data) data (throw (ex-info (str "Failed to load data from " filename) {})))))

;; load data from 3 txt files and start the menu by passing the loaded data
(defn -main []
  (let [students (load-data "studs.txt")
        courses (load-data "courses.txt")
        grades (load-data "grades.txt")]
    (menu/start-menu students courses grades)))
