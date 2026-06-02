package ru.school.scheduler.model;

public class Subject {
    private int id;
    private String name;
    private int requiredHours;

    public Subject() {
    }

    public Subject(int id, String name, int requiredHours) {
        this.id = id;
        this.name = name;
        this.requiredHours = requiredHours;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getRequiredHours() {
        return requiredHours;
    }

    public void setRequiredHours(int requiredHours) {
        this.requiredHours = requiredHours;
    }

    @Override
    public String toString() {
        return name;
    }
}
