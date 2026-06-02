package ru.school.scheduler.model;

public class Classroom {
    private int id;
    private String number;
    private int capacity;
    private String specification;

    public Classroom() {
    }

    public Classroom(int id, String number, int capacity, String specification) {
        this.id = id;
        this.number = number;
        this.capacity = capacity;
        this.specification = specification;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getSpecification() {
        return specification;
    }

    public void setSpecification(String specification) {
        this.specification = specification;
    }

    @Override
    public String toString() {
        return number;
    }
}
