package com.employee.hierarchy.analyzer;

import com.employee.hierarchy.dto.ReportingLineViolation;
import com.employee.hierarchy.model.Employee;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Analyzes the reporting depth of each employee relative to the CEO.
 *
 * Rule: An employee must not have MORE THAN 4 managers between them and the CEO.
 *   "Between" means on the path from the employee up to (but NOT including) the CEO.
 *
 * Examples:
 *   CEO → Emp                                → 0 managers between → compliant
 *   CEO → M1 → Emp                           → 1 manager between  → compliant
 *   CEO → M1 → M2 → M3 → M4 → Emp           → 4 managers between → compliant (exactly at limit)
 *   CEO → M1 → M2 → M3 → M4 → M5 → Emp     → 5 managers between → VIOLATION (exceeded by 1)
 *
 * Depth tracking (CEO = depth 0):
 *   managersBetween = depth - 1
 *   Violation condition: managersBetween > 4  →  depth > 5
 *
 * No console output. Returns DTOs only.
 */
public class ReportingLineAnalyzer {

    private static final int MAX_MANAGERS_BETWEEN = 4;

    /**
     * Walks the full hierarchy starting from the CEO and collects violations
     * for any employee with more than 4 managers between them and the CEO.
     *
     * @param employeeMap full hierarchy map (kept for API symmetry)
     * @param ceo         the root of the hierarchy
     * @return list of ReportingLineViolation DTOs, empty if all lines are compliant
     */
    public List<ReportingLineViolation> analyze(Map<String, Employee> employeeMap, Employee ceo) {
        List<ReportingLineViolation> violations = new ArrayList<>();
        traverse(ceo, 0, violations);
        return violations;
    }

    /**
     * Recursively traverses the hierarchy tree depth-first.
     *
     * @param employee   current node being evaluated
     * @param depth      number of levels below the CEO (CEO = 0)
     * @param violations accumulator for violations
     */
    private void traverse(Employee employee, int depth, List<ReportingLineViolation> violations) {
        // Managers *between* this employee and the CEO = depth - 1
        // (CEO at depth 0 is not "between", the employee themselves is not counted)
        int managersBetween = depth - 1;

        if (managersBetween > MAX_MANAGERS_BETWEEN) {
            int excess = managersBetween - MAX_MANAGERS_BETWEEN;
            violations.add(new ReportingLineViolation(employee, managersBetween, excess));
        }

        for (Employee subordinate : employee.getSubordinates()) {
            traverse(subordinate, depth + 1, violations);
        }
    }
}
