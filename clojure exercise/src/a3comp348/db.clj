(ns a3comp348.db
  (:require [clj.string :as str]))

(def grades-map
  {"A+" 4.3 "A" 4 "A-" 3.7
   "B+" 3.3 "B" 3 "B-" 2.7
   "C+" 2.3 "C" 2 "C-" 1.7
   "D+" 1.3 "D" 1 "D-" 0.7
   "F" 0})

;; read file, split the string into lines, split each line into a list of values
(defn load-data [filename]
  (->> (slurp filename)
       (str/split-lines)
       (map #(str/split % #"\|"))))


(defn loadTheStudents []
  (load-data "studs.txt"))

(defn loadTheCourses []
  (load-data "courses.txt"))

(defn loadTheGrades []
  (load-data "grades.txt"))


(defn getStudentByID [students student-id]
  (first (filter #(= student-id (first %)) students)))

(defn getCourseByID [courses course-id]
  (first (filter #(= course-id (first %)) courses)))

(defn getCreditByCourseID [courses course-id]
  (->> courses
       (filter #(= course-id (nth % 0))) ; Filters courses by ID
       (map #(nth % 3)) ; Extracts credit of the course
       first
       (Integer/parseInt))) ; Converts credit to an integer

(defn getGradePoints [grade]
  (get grades-map grade 0))


(defn displayTheCourses [courses]
  (doseq [course courses]
    (println (apply str (interpose " | " course)))))

(defn displayTheStudents [students]
  (doseq [student students]
    (println (apply str (interpose " | " student)))))

(defn displayTheGrades [grades]
  (doseq [grade grades]
    (println (apply str (interpose " | " grade)))))

(defn getCoursesByStudent [grades courses student-id]
  (->> grades
       (filter #(= student-id (first %))) ; Filters grades by the student ID
       (map #(let [[_ course-id _ _] %] ; Extracts course ID from each grade
               (getCourseByID courses course-id)))))

(defn displayTheStudentRecord [student-id students courses grades]
  (let [student (getStudentByID students student-id)
        student-name (second student)
        student-courses (getCoursesByStudent grades courses student-id)]
    (println (str "[" student-id " \"" student-name "\"]"))
    (doseq [course student-courses]
      (println (apply str (interpose " | " course))))))

;; filter grades by student ID, get grade points for each grade, credit for each course, calculate total credit, weighted grade => weighted average

(defn calculateTheGPA [grades courses student-id]
  (let [student-grades (filter #(= student-id (nth % 0)) grades)
        grade-points (map #(getGradePoints (nth % 3)) student-grades)
        credits (map #(getCreditByCourseID courses (str (nth % 1))) student-grades)
        total-credits (reduce + credits)
        weighted-grades (map #(* %1 %2) grade-points credits)
        weighted-average (/ (reduce + weighted-grades) total-credits)]
    weighted-average))

(defn displayTheGPA [grades students courses student-id]
  (let [student (->> students
                     (filter #(= student-id (nth % 0)))
                     (first))
        student-name (nth student 1)
        gpa (calculateTheGPA grades courses student-id)]
    (println (str student-name))
    (println (str "GPA: " gpa))))


(defn calculateTheCourseAverage [grades _ course-id]
  (let [course-grades (filter #(= course-id (nth % 1)) grades)
        grade-points (map #(getGradePoints (nth % 3)) course-grades)
        average (if (empty? grade-points)
                  0
                  (/ (reduce + grade-points) (count grade-points)))]
    average))

(defn displayTheCourseAverage [grades courses course-id]
  (let [course (->> courses
                    (filter #(= course-id (nth % 0)))
                    (first))
        course-number (str (nth course 1) " " (nth course 2))
        course-grades (->> grades
                           (filter #(= course-id (nth % 1))))
        semesters (distinct (map #(nth % 2) course-grades))
        course-average (calculateTheCourseAverage grades courses course-id)]
    (println (str "[" course-number "]"))
    (doseq [semester semesters]
      (println (str "[" semester "]")))
    (println (str "Average: " course-average))))