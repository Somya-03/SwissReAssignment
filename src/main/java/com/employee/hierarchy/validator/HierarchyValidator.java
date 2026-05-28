package com.employee.hierarchy.validator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.employee.hierarchy.exception.HierarchyValidationException;
import com.employee.hierarchy.model.Employee;

/**
 * Validates structural integrity of the built employee hierarchy.
 *
 * Checks (fail-fast order):
 *   1. Missing manager references (dangling managerId)
 *   2. Self-manager relationships
 *   3. Exactly one CEO (no managerId)
 *   4. Cycle detection via DFS recursion stack
 *   5. Disconnected hierarchy (employees not reachable from the CEO)
 */
public class HierarchyValidator {

    public void validate(Map<String, Employee> employeeMap) {
        // Step 1: Validate all manager references exist and no self-management
        validateManagerReferences(employeeMap);

        // Step 2: Exactly one CEO
        Employee ceo = findUniqueCeo(employeeMap);

        // Step 3: Cycle detection via DFS recursion stack
        detectCycles(employeeMap, ceo);

        // Step 4: All employees reachable from CEO (no disconnected subtrees)
        validateConnectedness(employeeMap, ceo);
    }

    // -------------------------------------------------------------------------
    // Step 1 — Manager reference and self-manager checks
    // -------------------------------------------------------------------------

    private void validateManagerReferences(Map<String, Employee> employeeMap) {
        for (Employee employee : employeeMap.values()) {
            String managerId = employee.getManagerId();
            if (managerId == null || managerId.isEmpty()) {
                continue; // CEO, will be validated separately
            }
            if (managerId.equals(employee.getId())) {
                throw new HierarchyValidationException(String.format(
                        "Employee '%s' (%s %s) is assigned as their own manager.",
                        employee.getId(), employee.getFirstName(), employee.getLastName()));
            }
            if (!employeeMap.containsKey(managerId)) {
                throw new HierarchyValidationException(String.format(
                        "Employee '%s' (%s %s) references a manager ID '%s' that does not exist in the file.",
                        employee.getId(), employee.getFirstName(), employee.getLastName(), managerId));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Step 2 — Exactly one CEO
    // -------------------------------------------------------------------------

    private Employee findUniqueCeo(Map<String, Employee> employeeMap) {
        List<Employee> ceos = new ArrayList<>();
        for (Employee employee : employeeMap.values()) {
            if (employee.getManagerId() == null || employee.getManagerId().isEmpty()) {
                ceos.add(employee);
            }
        }
        if (ceos.isEmpty()) {
            throw new HierarchyValidationException(
                    "No CEO found. Every employee has a manager, which means there is a cycle at the top of the hierarchy.");
        }
        if (ceos.size() > 1) {
            List<String> ceoIds = new ArrayList<>();
            for (Employee ceo : ceos) ceoIds.add(ceo.getId());
            throw new HierarchyValidationException(String.format(
                    "Multiple CEOs detected. Exactly one employee must have no manager, but found %d: %s",
                    ceos.size(), ceoIds));
        }
        return ceos.get(0);
    }

    // -------------------------------------------------------------------------
    // Step 3 — Cycle detection using DFS recursion stack
    // -------------------------------------------------------------------------

    private void detectCycles(Map<String, Employee> employeeMap, Employee ceo) {
        Set<String> visited = new HashSet<>();
        Set<String> recursionStack = new HashSet<>();
        searchHierarchy(ceo, visited, recursionStack);
    }

    private void searchHierarchy(Employee employee, Set<String> visited, Set<String> recursionStack) {
        visited.add(employee.getId());
        recursionStack.add(employee.getId());

        for (Employee subordinate : employee.getSubordinates()) {
            if (!visited.contains(subordinate.getId())) {
                searchHierarchy(subordinate, visited, recursionStack);
            } else if (recursionStack.contains(subordinate.getId())) {
                throw new HierarchyValidationException(String.format(
                        "Circular hierarchy detected: Employee '%s' (%s %s) is part of a management cycle.",
                        subordinate.getId(), subordinate.getFirstName(), subordinate.getLastName()));
            }
        }

        recursionStack.remove(employee.getId());
    }

    // -------------------------------------------------------------------------
    // Step 4 — Connectedness: all employees reachable from CEO
    // -------------------------------------------------------------------------

    private void validateConnectedness(Map<String, Employee> employeeMap, Employee ceo) {
        Set<String> reachable = new HashSet<>();
        collectReachable(ceo, reachable);

        for (Employee employee : employeeMap.values()) {
            if (!reachable.contains(employee.getId())) {
                throw new HierarchyValidationException(String.format(
                        "Employee '%s' (%s %s) is disconnected from the main hierarchy and cannot be reached from the CEO.",
                        employee.getId(), employee.getFirstName(), employee.getLastName()));
            }
        }
    }

    private void collectReachable(Employee employee, Set<String> reachable) {
        reachable.add(employee.getId());
        for (Employee subordinate : employee.getSubordinates()) {
            if (!reachable.contains(subordinate.getId())) {
                collectReachable(subordinate, reachable);
            }
        }
    }
}
