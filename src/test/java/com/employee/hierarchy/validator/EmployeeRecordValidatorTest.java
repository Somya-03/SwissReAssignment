package com.employee.hierarchy.validator;

import com.employee.hierarchy.exception.ValidationException;
import com.employee.hierarchy.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeRecordValidatorTest {

    private EmployeeRecordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new EmployeeRecordValidator();
    }

    @Test
    void testValidEmployee() {
        Employee emp = new Employee("123", "Joe", "Doe", 60000, "124");
        assertDoesNotThrow(() -> validator.validate(Collections.singletonList(emp)));
    }

    @Test
    void testRejectsWhitespaces() {
        Employee emp = new Employee(" 123 ", "Joe", "Doe", 60000, "124");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp)));
        assertTrue(ex.getMessage().contains("leading or trailing whitespaces"));
        
        Employee emp2 = new Employee("123", " Joe ", "Doe", 60000, "124");
        ValidationException ex2 = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp2)));
        assertTrue(ex2.getMessage().contains("leading or trailing whitespaces"));
    }

    @Test
    void testEmptyList() {
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(Collections.emptyList()));
        assertTrue(ex.getMessage().contains("no employee records to analyze"));
    }

    @Test
    void testMissingId() {
        Employee emp = new Employee(null, "Joe", "Doe", 60000, "124");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp)));
        assertTrue(ex.getMessage().contains("missing the mandatory 'Id' field"));
    }

    @Test
    void testIdMaxLength() {
        Employee emp = new Employee("1234567890123456", "Joe", "Doe", 60000, null);
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp)));
        assertTrue(ex.getMessage().contains("too long (exceeds the 15 character limit)"));
    }

    @Test
    void testDuplicateId() {
        Employee emp1 = new Employee("123", "Joe", "Doe", 60000, null);
        Employee emp2 = new Employee("123", "Jane", "Smith", 70000, "123");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(Arrays.asList(emp1, emp2)));
        assertTrue(ex.getMessage().contains("Duplicate record found"));
    }

    @Test
    void testMissingFirstName() {
        Employee emp = new Employee("123", "", "Doe", 60000, null);
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp)));
        assertTrue(ex.getMessage().contains("missing the mandatory 'firstName' field"));
    }

    @Test
    void testNameRegexAndMaxLength() {
        Employee emp1 = new Employee("123", "Joe123", "Doe", 60000, null); 
        ValidationException ex1 = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp1)));
        assertTrue(ex1.getMessage().contains("invalid First name"));

        Employee emp2 = new Employee("124", "Joe-Ann O'Connor", null, 60000, null); 
        ValidationException ex2 = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp2)));
        assertTrue(ex2.getMessage().contains("too long (maximum 15 characters allowed)"));
        
        Employee emp3 = new Employee("125", "Joe-Ann O'Neill", null, 60000, null); 
        assertDoesNotThrow(() -> validator.validate(Collections.singletonList(emp3)));
    }

    @Test
    void testOptionalLastName() {
        Employee emp = new Employee("123", "Joe", null, 60000, null);
        assertDoesNotThrow(() -> validator.validate(Collections.singletonList(emp)));
        
        Employee emp2 = new Employee("124", "Joe", "", 60000, null);
        assertDoesNotThrow(() -> validator.validate(Collections.singletonList(emp2)));
    }

    @Test
    void testSalaryValidation() {
        Employee emp1 = new Employee("123", "Joe", "Doe", 0, null);
        ValidationException ex1 = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp1)));
        assertTrue(ex1.getMessage().contains("invalid salary"));

        Employee emp2 = new Employee("124", "Joe", "Doe", -500, null);
        ValidationException ex2 = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp2)));
        assertTrue(ex2.getMessage().contains("invalid salary"));

        Employee emp3 = new Employee("125", "Joe", "Doe", 10000001, null);
        ValidationException ex3 = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp3)));
        assertTrue(ex3.getMessage().contains("exceeds the maximum allowed limit"));
    }

    @Test
    void testControlCharacters() {
        Employee emp = new Employee("12\u00073", "Joe", "Doe", 60000, null);
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(Collections.singletonList(emp)));
        assertTrue(ex.getMessage().contains("hidden or unprintable control characters"));
    }
    @Test
    void testExactly1000Employees_passes() {
        List<Employee> employees = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            employees.add(new Employee(String.valueOf(i), "Employee", "Smith", 50000, i == 1 ? null : "1"));
        }
        assertDoesNotThrow(() -> validator.validate(employees));
    }

    @Test
    void test1001Employees_throwsValidationException() {
        List<Employee> employees = new ArrayList<>();
        for (int i = 1; i <= 1001; i++) {
            employees.add(new Employee(String.valueOf(i), "Employee", "Smith", 50000, i == 1 ? null : "1"));
        }
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(employees));
        assertTrue(ex.getMessage().contains("1001"),
                "Error message should include the actual count (1001)");
        assertTrue(ex.getMessage().contains("1000"),
                "Error message should mention the maximum limit (1000)");
        assertTrue(ex.getMessage().contains("exceeds the maximum allowed limit"),
                "Error message should describe that the limit has been exceeded");
    }
}

