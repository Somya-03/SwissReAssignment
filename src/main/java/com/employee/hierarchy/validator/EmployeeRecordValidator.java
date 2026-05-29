package com.employee.hierarchy.validator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import com.employee.hierarchy.exception.ValidationException;
import com.employee.hierarchy.model.Employee;

public class EmployeeRecordValidator {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s\\-']+$");
    private static final Pattern CONTROL_CHAR_PATTERN = Pattern.compile("[\\p{Cntrl}]");
    private static final double MAX_SALARY = 10000000.0;
    private static final int MAX_LENGTH = 15;
    private static final int MAX_EMPLOYEES = 1000;

    public void validate(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            throw new ValidationException("The CSV file contains no employee records to analyze.");
        }

        if (employees.size() > MAX_EMPLOYEES) {
            throw new ValidationException(String.format(
                    "The CSV file contains %d employee records, which exceeds the maximum allowed limit of %d employees.",
                    employees.size(), MAX_EMPLOYEES));
        }

        Set<String> seenIds = new HashSet<>();

        for (Employee employee : employees) {
            validateSingle(employee, seenIds);
        }
    }

    private void validateSingle(Employee employee, Set<String> seenIds) {
        // ID Validation
        String id = employee.getId();
        if (id == null || id.isEmpty()) {
            throw new ValidationException("A row is missing the mandatory 'Id' field.");
        }
        requireNoPadding(id, "Employee ID", id);

        if (CONTROL_CHAR_PATTERN.matcher(id).find()) {
            throw new ValidationException(String.format("The Employee ID '%s' contains hidden or unprintable control characters.", id));
        }
        if (id.length() > MAX_LENGTH) {
            throw new ValidationException(String.format("The Employee ID '%s' is too long (exceeds the 15 character limit).", id));
        }
        if (!seenIds.add(id)) {
            throw new ValidationException(String.format("Duplicate record found: The Employee ID '%s' is already taken by another employee in the file.", id));
        }

        // firstName Validation
        String firstName = employee.getFirstName();
        if (firstName == null || firstName.isEmpty()) {
            throw new ValidationException(String.format("Employee %s is missing the mandatory 'firstName' field.", id));
        }
        requireNoPadding(firstName, "first name", id);
        validateName(firstName, "First name", id);

        // lastName Validation
        String lastName = employee.getLastName();
        if (lastName != null && !lastName.isEmpty()) {
            requireNoPadding(lastName, "last name", id);
            validateName(lastName, "Last name", id);
        }

        // salary Validation
        double salary = employee.getSalary();
        if (salary <= 0) {
            throw new ValidationException(String.format("Employee %s has an invalid salary (%.0f). Salary must be a positive number greater than zero.", id, salary));
        }
        if (salary > MAX_SALARY) {
            throw new ValidationException(String.format("Employee %s has a salary (%.0f) that exceeds the maximum allowed limit of %,.0f.", id, salary, MAX_SALARY));
        }

        // managerId Validation
        String managerId = employee.getManagerId();
        if (managerId != null && !managerId.isEmpty()) {
            requireNoPadding(managerId, "manager ID", id);
            if (CONTROL_CHAR_PATTERN.matcher(managerId).find()) {
                throw new ValidationException(String.format("The Manager ID assigned to employee %s contains hidden or unprintable control characters.", id));
            }
            if (managerId.length() > MAX_LENGTH) {
                throw new ValidationException(String.format("The Manager ID assigned to employee %s is too long (exceeds the 15 character limit).", id));
            }
        }
    }

    private void requireNoPadding(String value, String fieldName, String id) {
        if (value != null && !value.equals(value.trim())) {
            throw new ValidationException(String.format("Employee %s has unexpected leading or trailing whitespaces in their %s.", id, fieldName));
        }
    }

    private void validateName(String name, String fieldName, String id) {
        if (CONTROL_CHAR_PATTERN.matcher(name).find()) {
            throw new ValidationException(String.format("Employee %s has invalid hidden or control characters in their %s.", id, fieldName));
        }
        if (name.length() > MAX_LENGTH) {
            throw new ValidationException(String.format("Employee %s has a %s that is too long (maximum 15 characters allowed).", id, fieldName));
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new ValidationException(String.format("Employee %s has an invalid %s ('%s'). Names can only contain letters, spaces, hyphens, and apostrophes.", id, fieldName, name));
        }
    }
}
