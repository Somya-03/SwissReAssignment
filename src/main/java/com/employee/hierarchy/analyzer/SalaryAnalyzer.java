package com.employee.hierarchy.analyzer;

import com.employee.hierarchy.dto.SalaryViolation;
import com.employee.hierarchy.dto.SalaryViolationType;
import com.employee.hierarchy.model.Employee;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Analyzes manager salaries relative to the average salary of their direct subordinates.
 *
 * Rules:
 *   - A manager must earn at least 20% MORE than the average of their direct subordinates.
 *   - A manager must NOT earn MORE than 50% more than that average.
 *
 * Returns lists of SalaryViolation DTOs. No console output. No side effects.
 */
public class SalaryAnalyzer {

    private static final double MIN_RATIO = 1.20; // manager must earn at least 20% more
    private static final double MAX_RATIO = 1.50; // manager must not earn more than 50% more

    /**
     * Analyzes all employees and returns salary violations found.
     *
     * @param employeeMap full hierarchy map
     * @return list of violations (both underpaid and overpaid managers combined)
     */
    public List<SalaryViolation> analyze(Map<String, Employee> employeeMap) {
        List<SalaryViolation> violations = new ArrayList<>();

        for (Employee employee : employeeMap.values()) {
            List<Employee> subordinates = employee.getSubordinates();
            if (subordinates.isEmpty()) {
                continue; // leaf node — no subordinates to compare against
            }

            double avgSubordinateSalary = calculateAverage(subordinates);
            double minRequired = avgSubordinateSalary * MIN_RATIO;
            double maxAllowed  = avgSubordinateSalary * MAX_RATIO;
            double managerSalary = employee.getSalary();

            if (managerSalary < minRequired) {
                double deficit = minRequired - managerSalary;
                violations.add(new SalaryViolation(employee, deficit,
                        String.format("Manager %s %s (ID: %s) is underpaid by %.2f. " +
                                "Their salary (%.2f) should be at least %.2f " +
                                "(20%% more than the average subordinate salary of %.2f).",
                                employee.getFirstName(), employee.getLastName(), employee.getId(),
                                deficit, managerSalary, minRequired, avgSubordinateSalary),
                        SalaryViolationType.UNDERPAID));
            } else if (managerSalary > maxAllowed) {
                double excess = managerSalary - maxAllowed;
                violations.add(new SalaryViolation(employee, excess,
                        String.format("Manager %s %s (ID: %s) is overpaid by %.2f. " +
                                "Their salary (%.2f) exceeds the allowed maximum of %.2f " +
                                "(50%% more than the average subordinate salary of %.2f).",
                                employee.getFirstName(), employee.getLastName(), employee.getId(),
                                excess, managerSalary, maxAllowed, avgSubordinateSalary),
                        SalaryViolationType.OVERPAID));
            }
        }

        return violations;
    }

    private double calculateAverage(List<Employee> subordinates) {
        double total = 0;
        for (Employee sub : subordinates) {
            total += sub.getSalary();
        }
        return total / subordinates.size();
    }
}
