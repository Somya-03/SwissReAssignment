package com.employee.hierarchy.builder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.employee.hierarchy.model.Employee;

/**
 * Builds the in-memory employee hierarchy from a flat list of validated employees.
 * Runs in O(n) time with two passes:
 *   1. Index all employees by ID.
 *   2. Link each employee to their manager and register them as a subordinate.
 *
 * No validation is performed here. Assumes all employees are already record-validated.
 */
public class HierarchyBuilder {

    /**
     * Builds an ID-indexed employee map with manager/subordinate relationships fully linked.
     *
     * @param employees flat list of validated Employee objects
     * @return map of employeeId -> Employee, with hierarchy relationships wired in
     */
    public Map<String, Employee> build(List<Employee> employees) {
        // Pass 1: index all employees by ID — O(n)
        Map<String, Employee> employeeMap = new HashMap<>();
        for (Employee employee : employees) {
            employeeMap.put(employee.getId(), employee);
        }

        // Pass 2: link managers and subordinates — O(n)
        for (Employee employee : employees) {
            String managerId = employee.getManagerId();
            if (managerId != null && !managerId.isEmpty()) {
                Employee manager = employeeMap.get(managerId);
                if (manager != null) {
                    employee.setManager(manager);
                    manager.addSubordinate(employee);
                }
                // If manager is not found, HierarchyValidator will catch it later
            }
        }

        return employeeMap;
    }

    /**
     * Finds the CEO — the single employee with no managerId.
     * Returns null if none is found (will be caught by HierarchyValidator).
     */
    public Employee findCeo(Map<String, Employee> employeeMap) {
        Employee ceo = null;
        for (Employee employee : employeeMap.values()) {
            if (employee.getManagerId() == null || employee.getManagerId().isEmpty()) {
                ceo = employee;
                break;
            }
        }
        return ceo;
    }
}
