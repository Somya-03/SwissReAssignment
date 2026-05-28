package com.employee.hierarchy.mapper;

import com.employee.hierarchy.exception.ValidationException;
import com.employee.hierarchy.model.Employee;
import org.apache.commons.csv.CSVRecord;

import java.util.ArrayList;
import java.util.List;

public class EmployeeMapper {

    public List<Employee> map(List<CSVRecord> records) {
        List<Employee> employees = new ArrayList<>();
        
        for (CSVRecord record : records) {
            String id = record.get("Id");
            String firstName = record.get("firstName");
            String lastName = record.get("lastName");
            String salaryStr = record.get("salary");
            String managerId = record.get("managerId");

            double salary = 0;
            if (salaryStr != null && !salaryStr.trim().isEmpty()) {
                try {
                    salary = Double.parseDouble(salaryStr.trim());
                } catch (NumberFormatException e) {
                    throw new ValidationException(String.format("Employee %s has an invalid non-numeric salary: '%s'", id, salaryStr));
                }
            } else {
                 throw new ValidationException(String.format("A row (ID: %s) is missing the mandatory 'salary' field.", id));
            }

            employees.add(new Employee(id, firstName, lastName, salary, managerId));
        }
        
        return employees;
    }
}
