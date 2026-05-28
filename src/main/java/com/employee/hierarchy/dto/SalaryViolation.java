package com.employee.hierarchy.dto;

import com.employee.hierarchy.model.Employee;

public class SalaryViolation {
    private final Employee employee;
    private final double deviationAmount;
    private final String reason;
    private final SalaryViolationType type;

    public SalaryViolation(Employee employee, double deviationAmount, String reason, SalaryViolationType type) {
        this.employee = employee;
        this.deviationAmount = deviationAmount;
        this.reason = reason;
        this.type = type;
    }

    public Employee getEmployee() {
        return employee;
    }

    public double getDeviationAmount() {
        return deviationAmount;
    }

    public String getReason() {
        return reason;
    }

    public SalaryViolationType getType() {
        return type;
    }
}
