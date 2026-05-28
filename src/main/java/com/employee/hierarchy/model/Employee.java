package com.employee.hierarchy.model;

import java.util.ArrayList;
import java.util.List;

public class Employee {
    private String id;
    private String firstName;
    private String lastName;
    private double salary;
    private String managerId;
    private Employee manager;
    
    // Safely initialized subordinates list
    private final List<Employee> subordinates = new ArrayList<>();

    public Employee() {
    }

    public Employee(String id, String firstName, String lastName, double salary, String managerId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
        this.managerId = managerId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public String getManagerId() {
        return managerId;
    }

    public void setManagerId(String managerId) {
        this.managerId = managerId;
    }

    public Employee getManager() {
        return manager;
    }

    public void setManager(Employee manager) {
        this.manager = manager;
    }

    public List<Employee> getSubordinates() {
        // Return a defensive copy to protect the internal list
        return new ArrayList<>(subordinates);
    }

    public void addSubordinate(Employee employee) {
        if (employee != null) {
            this.subordinates.add(employee);
        }
    }
}
