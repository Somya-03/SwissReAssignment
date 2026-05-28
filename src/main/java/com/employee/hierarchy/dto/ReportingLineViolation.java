package com.employee.hierarchy.dto;

import com.employee.hierarchy.model.Employee;

public class ReportingLineViolation {
    private final Employee employee;
    private final int actualManagersCount;
    private final int excessManagersCount;

    public ReportingLineViolation(Employee employee, int actualManagersCount, int excessManagersCount) {
        this.employee = employee;
        this.actualManagersCount = actualManagersCount;
        this.excessManagersCount = excessManagersCount;
    }

    public Employee getEmployee() {
        return employee;
    }

    public int getActualManagersCount() {
        return actualManagersCount;
    }

    public int getExcessManagersCount() {
        return excessManagersCount;
    }
}
