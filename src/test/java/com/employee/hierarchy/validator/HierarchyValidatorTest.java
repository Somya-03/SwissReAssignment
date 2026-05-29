package com.employee.hierarchy.validator;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.employee.hierarchy.builder.HierarchyBuilder;
import com.employee.hierarchy.exception.HierarchyValidationException;
import com.employee.hierarchy.model.Employee;

class HierarchyValidatorTest {

    private HierarchyValidator validator;
    private HierarchyBuilder builder;

    @BeforeEach
    void setUp() {
        validator = new HierarchyValidator();
        builder = new HierarchyBuilder();
    }

    private Map<String, Employee> buildMap(List<Employee> employees) {
        return builder.build(employees);
    }

    @Test
    void testValidHierarchy() {
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  150000, null),
                new Employee("2", "Bob",   "Jones",   90000, "1"),
                new Employee("3", "Carol", "Lee",     60000, "2")
        );
        assertDoesNotThrow(() -> validator.validate(buildMap(employees)));
    }

    @Test
    void testNoCeo() {
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  100000, "2"),
                new Employee("2", "Bob",   "Jones",   90000, "1")
        );
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(buildMap(employees)));
        assertTrue(ex.getMessage().contains("No CEO found"));
    }

    @Test
    void testMultipleCeos() {
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  150000, null),
                new Employee("2", "Bob",   "Jones",   90000, null),
                new Employee("3", "Carol", "Lee",     60000, "1")
        );
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(buildMap(employees)));
        assertTrue(ex.getMessage().contains("Multiple CEOs detected"));
    }

    @Test
    void testMissingManagerReference() {
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  150000, null),
                new Employee("2", "Bob",   "Jones",   90000, "99")
        );
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(buildMap(employees)));
        assertTrue(ex.getMessage().contains("does not exist in the file"));
    }

    @Test
    void testSelfManager() {
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  150000, null),
                new Employee("2", "Bob",   "Jones",   90000, "2")
        );
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(buildMap(employees)));
        assertTrue(ex.getMessage().contains("their own manager"));
    }

    @Test
    void testDirectCycle() {
        Employee ceo  = new Employee("1", "Alice", "Smith",  150000, null);
        Employee emp2 = new Employee("2", "Bob",   "Jones",   90000, "3");
        Employee emp3 = new Employee("3", "Carol", "Lee",     60000, "2");
        List<Employee> employees = Arrays.asList(ceo, emp2, emp3);
        Map<String, Employee> map = buildMap(employees);
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(map));
        assertTrue(ex.getMessage().contains("Circular hierarchy") || ex.getMessage().contains("disconnected"),
                "Message was: " + ex.getMessage());
    }

    @Test
    void testThreeLevelCycle() {
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice",  "Smith",   150000, null),
                new Employee("2", "Bob",    "Jones",    90000, "4"),
                new Employee("3", "Carol",  "Lee",      70000, "2"),
                new Employee("4", "Dave",   "Park",     60000, "3")
        );
        Map<String, Employee> map = buildMap(employees);

        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(map));
        assertTrue(ex.getMessage().contains("Circular hierarchy") || ex.getMessage().contains("disconnected"),
                "Message was: " + ex.getMessage());
    }

    @Test
    void testDisconnectedHierarchy() {
        Employee ceo  = new Employee("1", "Alice", "Smith",  150000, null);
        Employee emp2 = new Employee("2", "Bob",   "Jones",   90000, "1");
        Employee emp3 = new Employee("3", "Carol", "Lee",     60000, "1");
        Map<String, Employee> map = new java.util.HashMap<>();
        map.put("1", ceo);
        map.put("2", emp2);
        map.put("3", emp3);
        ceo.addSubordinate(emp2);
        emp2.setManager(ceo);

        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(map));
        assertTrue(ex.getMessage().contains("disconnected"),
                "Message was: " + ex.getMessage());
    }
}
