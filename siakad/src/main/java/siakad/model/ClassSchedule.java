package siakad.model;

import java.util.Objects;

public class ClassSchedule {
    private int courseClassId;
    private int timeSlotId;

    public ClassSchedule() { }

    public ClassSchedule(int courseClassId, int timeSlotId) {
        this.courseClassId = courseClassId;
        this.timeSlotId = timeSlotId;
    }

    public int getCourseClassId() { return courseClassId; }
    public void setCourseClassId(int courseClassId) { this.courseClassId = courseClassId; }
    public int getTimeSlotId() { return timeSlotId; }
    public void setTimeSlotId(int timeSlotId) { this.timeSlotId = timeSlotId; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ClassSchedule that)) return false;
        return courseClassId == that.courseClassId && timeSlotId == that.timeSlotId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseClassId, timeSlotId);
    }
}
