(ns menu
  (:require
   [db]
   [app]))

(defn display-menu []
  (println "*** SIS Menu ***")
  (println "------------------")
  (println "1. Display Courses")
  (println "2. Display Students")
  (println "3. Display Grades")
  (println "4. Display Student Record")
  (println "5. Calculate GPA")
  (println "6. Course Average")
  (println "7. Exit"))

(defn read-option []
  (println "Enter an option?")
  (-> (read-line) (Integer/parseInt)))

(defn handle-option [option students courses grades]
  (cond (= option 1) (db/displayTheCourses courses)
        (= option 2) (db/displayTheStudents students)
        (= option 3) (db/displayTheGrades grades)
        (= option 4) (do (println "Enter student ID: ")
                         (let [student-id (read-line)]
                           (db/displayTheStudentRecord student-id students courses grades)))
        (= option 5) (do (println "Enter student ID: ")
                         (let [student-id (read-line)]
                           (db/displayTheGPA grades students courses student-id)))
        (= option 6) (do (println "Enter course ID: ")
                         (let [course-id (read-line)]
                           (db/displayTheCourseAverage grades courses course-id)))
        (= option 7) :exit
        :else (println "Invalid option.")))

;; read user's choice, if it's 7, then exit
(defn start-menu [students courses grades]
  (loop []
    (display-menu)
    (let [option (read-option)]
      (if (= option 7)
        (println "Exiting...")
        (do
          (handle-option option students courses grades)
          (recur))))))