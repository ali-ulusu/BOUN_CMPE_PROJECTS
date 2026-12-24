import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 * CMPE250 Project 2 - Course Registration System
 *
 * Starter code. Reading the input, splitting each line into words and writing the
 * output are already done for you. Your job is to fill in the TODO parts; you are
 * free to add any number of new classes and to change this file as you like.
 *
 * Usage:
 *   Phase 1: java -cp src Main 1 <input_file> <output_file>
 *   Phase 2: java -cp src Main 2 <graph_file> <input_file> <output_file>
 *
 * Reminder: java.util.ArrayList is the only class you may use from java.util.
 */
public class Main {
    private static final StringHashTable<Student> students = new StringHashTable<>();
    private static final StringHashTable<Course> courses = new StringHashTable<>();
    private static final ArrayList<Student> studentList = new ArrayList<>();
    private static final ArrayList<Course> courseList = new ArrayList<>();
    private static CampusGraph campus;
    private static long sequence;

    private static int hundredths(String gpa) {
        int dot = gpa.indexOf('.');
        return Integer.parseInt(gpa.substring(0, dot)) * 100 + Integer.parseInt(gpa.substring(dot + 1));
    }
    private static int minutes(String time) {
        return Integer.parseInt(time.substring(0, 2)) * 60 + Integer.parseInt(time.substring(3));
    }
    private static int dayIndex(String day) {
        switch (day) {
            case "Mon": return 0;
            case "Tue": return 1;
            case "Wed": return 2;
            case "Thu": return 3;
            default: return 4;
        }
    }


    // All specified commands use at most eight words. Reuse the token array;
    // the starter split remains the fallback for longer unknown commands.
    private static final String[] words = new String[8];
    private static boolean separator(char c) {
        return c == ' ' || (c >= '\t' && c <= '\r');
    }
    private static String[] splitWords(String line) {
        int length = line.length(), count = 0, i = 0;
        while (i < length) {
            while (i < length && separator(line.charAt(i))) i++;
            if (i == length) break;
            if (count == words.length) {
                String[] p = line.split("\\s+");
                return p;
            }
            int start = i++;
            while (i < length && !separator(line.charAt(i))) i++;
            words[count++] = line.substring(start, i);
        }
        // Clear unused entries; each token is consumed before the next line.
        for (int j = count; j < words.length; j++) words[j] = null;
        return words;
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Usage: java Main 1 <input> <output>  |  java Main 2 <graph> <input> <output>");
            return;
        }

        int phase = Integer.parseInt(args[0]);
        String inputFile;
        String outputFile;

        if (phase == 2) {
            String graphFile = args[1];
            inputFile = args[2];
            outputFile = args[3];
            readGraph(graphFile);
        } else {
            inputFile = args[1];
            outputFile = args[2];
        }

        BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile));

        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = splitWords(line);

            String result;
            switch (p[0]) {
                case "AddStudent":            // AddStudent <ID> <Name> <Surname> <Department> <Year> <GPA>
                    result = addStudent(p[1], p[2], p[3], p[4], p[5], p[6]);
                    break;
                case "AddCourse":             // AddCourse <Code> <Capacity> <MinGPA> <Day> <Start> <End> <Building>
                    result = addCourse(p[1], p[2], p[3], p[4], p[5], p[6], p[7]);
                    break;
                case "Apply":                 // Apply <StudentID> <CourseCode>
                    result = apply(p[1], p[2]);
                    break;
                case "Drop":                  // Drop <StudentID> <CourseCode>
                    result = drop(p[1], p[2]);
                    break;
                case "GetRegistrationStatus": // GetRegistrationStatus <StudentID> <CourseCode>
                    result = getRegistrationStatus(p[1], p[2]);
                    break;
                case "GetStudent":            // GetStudent <StudentID>
                    result = getStudent(p[1]);
                    break;
                case "GetCourse":             // GetCourse <CourseCode>
                    result = getCourse(p[1]);
                    break;
                case "CourseOccupancy":       // CourseOccupancy
                    result = courseOccupancy();
                    break;
                case "StudentRegistration":   // StudentRegistration
                    result = studentRegistration();
                    break;
                case "Route":                 // Route <NodeA> <NodeB>
                    result = route(phase, p[1], p[2]);
                    break;
                default:
                    result = "ERROR";
            }

            // A result may span several lines; separate them with '\n' inside the string.
            writer.write(result);
            writer.write('\n');
        }

        reader.close();
        writer.close();
    }

    // ------------------------------------------------------------------ Phase 2 input

    /** Reads the campus map. Every line of the file is "<NodeA> <NodeB> <Minutes>". */
    static void readGraph(String graphFile) throws IOException {
        campus = new CampusGraph();
        BufferedReader reader = new BufferedReader(new FileReader(graphFile));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = splitWords(line);
            String nodeA = p[0];
            String nodeB = p[1];
            int minutes = Integer.parseInt(p[2]);
            campus.addPath(nodeA, nodeB, minutes);
        }
        reader.close();
        campus.finish();
    }

    // ------------------------------------------------------------------ commands
    // Each method returns exactly the text that must be printed for the command
    // (see the description for the formats). All arguments are given as they appear
    // in the input; convert them (numbers, GPA, times) as you need.

    static String addStudent(String id, String name, String surname, String department, String year, String gpa) {
        if (students.get(id) != null) return "Student " + id + " already exists.";
        Student student = new Student(id, name, surname, department, Integer.parseInt(year), hundredths(gpa));
        students.insert(id, student); studentList.add(student);
        return "Student " + name + " " + surname + " (" + id + ") added.";
    }

    static String addCourse(String code, String capacity, String minGpa, String day, String start, String end,
                            String building) {
        if (courses.get(code) != null) return "Course " + code + " already exists.";
        Course course = new Course(code, Integer.parseInt(capacity), hundredths(minGpa), day, dayIndex(day),
                start, end, minutes(start), minutes(end), building, campus == null ? -1 : campus.node(building));
        courses.insert(code, course); courseList.add(course);
        return "Course " + code + " added.";
    }

    static String apply(String studentId, String courseCode) {
        Student student = students.get(studentId);
        Course course = courses.get(courseCode);
        if (student == null || course == null) return "ERROR";
        int pos = student.position(course);
        Course previous = pos > 0 ? student.schedule.get(pos - 1).course : null;
        Course next = pos < student.size() ? student.schedule.get(pos).course : null;
        String rejection = studentId + " rejected from " + courseCode + ": ";
        if (next == course) return rejection + "already applied.";
        if (student.gpa < course.minGpa) return rejection + "insufficient GPA.";
        if (previous != null && previous.dayIndex != course.dayIndex) previous = null;
        if (next != null && next.dayIndex != course.dayIndex) next = null;
        if (previous != null && previous.end > course.start)
            return rejection + "time conflict with " + previous.code + ".";
        if (next != null && course.end > next.start)
            return rejection + "time conflict with " + next.code + ".";
        if (campus != null && ((previous != null && campus.distance(previous.node, course.node) > course.start - previous.end)
                || (next != null && campus.distance(course.node, next.node) > next.start - course.end)))
            return rejection + "cannot reach on time.";
        Application application = new Application(student, course, sequence++);
        student.add(pos, application);
        if (course.enrolled.size() < course.capacity) {
            application.enrolled = true; course.enrolled.insert(application);
            return studentId + " enrolled in " + courseCode + ".";
        }
        if (Application.compare(application, course.enrolled.peek()) < 0) {
            Application demoted = course.enrolled.removeRoot();
            demoted.enrolled = false; course.waiting.insert(demoted);
            application.enrolled = true; course.enrolled.insert(application);
            return studentId + " enrolled in " + courseCode + ", " + demoted.student.id + " moved to waiting list.";
        }
        course.waiting.insert(application);
        return studentId + " added to waiting list of " + courseCode + ".";
    }

    static String drop(String studentId, String courseCode) {
        Student student = students.get(studentId);
        Course course = courses.get(courseCode);
        if (student == null || course == null) return "ERROR";
        int pos = student.position(course);
        if (pos == student.size() || student.schedule.get(pos).course != course)
            return studentId + " is not registered or waiting for " + courseCode + ".";
        Application application = student.schedule.remove(pos);
        if (!application.enrolled) {
            course.waiting.removeAt(application.heapIndex);
            return studentId + " removed from waiting list of " + courseCode + ".";
        }
        course.enrolled.removeAt(application.heapIndex);
        if (course.waiting.size() == 0) return studentId + " dropped " + courseCode + ".";
        Application promoted = course.waiting.removeRoot();
        promoted.enrolled = true; course.enrolled.insert(promoted);
        return studentId + " dropped " + courseCode + ", " + promoted.student.id + " promoted from waiting list.";
    }

    static String getRegistrationStatus(String studentId, String courseCode) {
        Course course = courses.get(courseCode);
        if (course == null) return "ERROR";
        Student student = students.get(studentId);
        Application a = student == null ? null : student.find(course);
        if (a == null) return studentId + " has no application for " + courseCode + ".";
        return studentId + (a.enrolled ? " is enrolled in " : " is on the waiting list of ") + courseCode + ".";
    }

    static String getStudent(String studentId) {
        Student student = students.get(studentId);
        if (student == null) return "ERROR";
        StringBuilder out = new StringBuilder("Schedule of ").append(studentId).append(" (")
                .append(student.name).append(' ').append(student.surname).append("):");
        if (student.size() == 0) return out.append(" empty.").toString();
        for (int i = 0; i < student.size(); i++) {
            Application a = student.schedule.get(i); Course c = a.course;
            out.append("\n- ").append(c.code).append(" (").append(c.day).append(' ')
                .append(c.startText).append('-').append(c.endText).append(", ").append(c.building)
                .append("): ").append(a.status());
        }
        return out.toString();
    }

    static String getCourse(String courseCode) {
        Course course = courses.get(courseCode);
        if (course == null) return "ERROR";
        StringBuilder out = new StringBuilder("Roster for ").append(courseCode).append(" (")
                .append(course.enrolled.size()).append('/').append(course.capacity).append("):\nEnrolled: ");
        appendRoster(out, course.enrolled);
        out.append("\nWaiting: "); appendRoster(out, course.waiting);
        return out.toString();
    }

    static String courseOccupancy() {
        Course[] ordered = courseList.toArray(new Course[courseList.size()]);
        MergeSort.sort(ordered, (a,b) -> {
            long left = (long)a.enrolled.size() * b.capacity;
            long right = (long)b.enrolled.size() * a.capacity;
            return left == right ? a.code.compareTo(b.code) : Long.compare(right, left);
        });
        StringBuilder out = new StringBuilder("Course occupancy:");
        for (Course c : ordered) out.append("\n- ").append(c.code).append(": ").append(c.enrolled.size())
                .append('/').append(c.capacity).append(" (waiting: ").append(c.waiting.size()).append(')');
        return out.toString();
    }

    static String studentRegistration() {
        Student[] ordered = studentList.toArray(new Student[studentList.size()]);
        MergeSort.sort(ordered, (a,b) -> a.id.compareTo(b.id));
        StringBuilder out = new StringBuilder("Student registrations:");
        for (Student student : ordered) {
            out.append("\n- ").append(student.id).append(": ");
            if (student.size() == 0) out.append("none");
            for (int i = 0; i < student.size(); i++) {
                if (i > 0) out.append(", ");
                Application a = student.schedule.get(i);
                out.append(a.course.code).append(" (").append(a.status()).append(')');
            }
        }
        return out.toString();
    }

    static String route(int phase, String nodeA, String nodeB) {
        if (phase == 1) {
            return "ERROR";
        }
        int d = campus.distance(campus.node(nodeA), campus.node(nodeB));
        if (d == CampusGraph.INF) return "Cannot reach " + nodeB + " from " + nodeA + ".";
        return "Shortest walk from " + nodeA + " to " + nodeB + " is " + d + " minutes.";
    }
    /** Sort a snapshot; never disturb the heap's internal order. */
    private static void appendRoster(StringBuilder out, ApplicationHeap heap) {
        Application[] ordered = heap.snapshot();
        MergeSort.sort(ordered, Application::compare);
        if (ordered.length == 0) out.append("none");
        for (int i = 0; i < ordered.length; i++) {
            if (i > 0) out.append(", ");
            Application a = ordered[i];
            out.append(a.student.id).append(" (").append(a.score).append(')');
        }
    }
}
