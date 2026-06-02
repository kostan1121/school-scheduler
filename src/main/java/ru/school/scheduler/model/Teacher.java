package ru.school.scheduler.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Teacher {
    private int id;
    private String fullName;
    private String phone;
    private String email;
    private List<Subject> subjects = new ArrayList<>();

    public Teacher() {
    }

    public Teacher(int id, String fullName, String phone, String email, List<Subject> subjects) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.subjects = new ArrayList<>(subjects);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<Subject> subjects) {
        this.subjects = new ArrayList<>(subjects);
    }

    public String getSubjectNames() {
        return subjects.stream()
                .map(Subject::getName)
                .collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return fullName;
    }
}
