import java.util.ArrayList;

final class Student {
    final String id, name, surname, department;
    final int year, gpa;
    ArrayList<Application> schedule;
    Student(String id, String name, String surname, String department, int year, int gpa) {
        this.id = id; this.name = name; this.surname = surname;
        this.department = department; this.year = year; this.gpa = gpa;
    }
    int size() { return schedule == null ? 0 : schedule.size(); }
    // Find the insertion point in the chronological active schedule.
    int position(Course course) {
        int i = 0;
        while (i < size() && schedule.get(i).course.timeKey < course.timeKey) i++;
        return i;
    }
    Application find(Course course) {
        int i = position(course);
        return i < size() && schedule.get(i).course == course ? schedule.get(i) : null;
    }
    void add(int position, Application application) {
        if (schedule == null) schedule = new ArrayList<>(2);
        schedule.add(position, application);
    }
}
