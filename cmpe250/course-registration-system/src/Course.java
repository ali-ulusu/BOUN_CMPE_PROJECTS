final class Course {
    final String code, department, day, startText, endText, building;
    final int capacity, minGpa, dayIndex, start, end, timeKey, node;
    final ApplicationHeap enrolled = new ApplicationHeap(false);
    final ApplicationHeap waiting = new ApplicationHeap(true);
    Course(String code, int capacity, int minGpa, String day, int dayIndex,
           String startText, String endText, int start, int end, String building, int node) {
        this.code = code; this.capacity = capacity; this.minGpa = minGpa;
        this.day = day; this.dayIndex = dayIndex; this.startText = startText;
        this.endText = endText; this.start = start; this.end = end;
        this.building = building; this.node = node; timeKey = dayIndex * 1440 + start;
        int i = 0;
        while (i < code.length() && code.charAt(i) >= 'A' && code.charAt(i) <= 'Z') i++;
        department = code.substring(0, i);
    }
}
