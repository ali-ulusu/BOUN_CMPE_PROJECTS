final class Application {
    final Student student;
    final Course course;
    final int score;
    final long sequence;
    boolean enrolled;
    int heapIndex = -1;
    Application(Student student, Course course, long sequence) {
        this.student = student; this.course = course; this.sequence = sequence;
        score = (student.department.equals(course.department) ? 325 : 0)
                + 125 * student.year + student.gpa;
    }
    // Negative means a is stronger and must appear earlier in a roster
    static int compare(Application a, Application b) {
        if (a.score != b.score) return Integer.compare(b.score, a.score);
        return Long.compare(a.sequence, b.sequence);
    }
    String status() { return enrolled ? "ENROLLED" : "WAITING"; }
}
