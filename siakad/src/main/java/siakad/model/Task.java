package siakad.model;

import java.time.LocalDateTime;

public final class Task {
    private final int id;
    private final int courseClassId;
    private final String title;
    private final String description;
    private final LocalDateTime deadline;

    public Task(int id, int courseClassId, String title, String description, LocalDateTime deadline) {
        this.id = id;
        this.courseClassId = courseClassId;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
    }

    public int getId() { return id; }
    public int getCourseClassId() { return courseClassId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDeadline() { return deadline; }
}
