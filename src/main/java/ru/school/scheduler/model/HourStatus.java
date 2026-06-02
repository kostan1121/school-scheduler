package ru.school.scheduler.model;

public class HourStatus {
    private final int subjectId;
    private final String subjectName;
    private final int plannedHours;
    private final int requiredHours;

    public HourStatus(int subjectId, String subjectName, int plannedHours, int requiredHours) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.plannedHours = plannedHours;
        this.requiredHours = requiredHours;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public int getPlannedHours() {
        return plannedHours;
    }

    public int getRequiredHours() {
        return requiredHours;
    }

    public String getStatusText() {
        if (plannedHours == requiredHours) {
            return "норма";
        }
        if (plannedHours < requiredHours) {
            return "не хватает " + (requiredHours - plannedHours);
        }
        return "переработка " + (plannedHours - requiredHours);
    }
}
