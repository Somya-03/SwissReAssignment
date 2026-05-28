package com.employee.hierarchy.validator;

import com.employee.hierarchy.builder.HierarchyBuilder;
import com.employee.hierarchy.exception.HierarchyValidationException;
import com.employee.hierarchy.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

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

    // -------------------------------------------------------------------------
    // Valid hierarchy
    // -------------------------------------------------------------------------

    @Test
    void testValidHierarchy() {
        // CEO -> Manager -> Employee
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  150000, null),
                new Employee("2", "Bob",   "Jones",   90000, "1"),
                new Employee("3", "Carol", "Lee",     60000, "2")
        );
        assertDoesNotThrow(() -> validator.validate(buildMap(employees)));
    }

    // -------------------------------------------------------------------------
    // CEO checks
    // -------------------------------------------------------------------------

    @Test
    void testNoCeo() {
        // Everyone has a manager — circular at root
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
        // Two employees without a manager
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  150000, null),
                new Employee("2", "Bob",   "Jones",   90000, null),
                new Employee("3", "Carol", "Lee",     60000, "1")
        );
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(buildMap(employees)));
        assertTrue(ex.getMessage().contains("Multiple CEOs detected"));
    }

    // -------------------------------------------------------------------------
    // Missing manager reference
    // -------------------------------------------------------------------------

    @Test
    void testMissingManagerReference() {
        // Employee 2 points to a manager ID "99" that doesn't exist
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  150000, null),
                new Employee("2", "Bob",   "Jones",   90000, "99")
        );
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(buildMap(employees)));
        assertTrue(ex.getMessage().contains("does not exist in the file"));
    }

    // -------------------------------------------------------------------------
    // Self-manager
    // -------------------------------------------------------------------------

    @Test
    void testSelfManager() {
        // Employee 2 lists themselves as their own manager
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", "Smith",  150000, null),
                new Employee("2", "Bob",   "Jones",   90000, "2")
        );
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(buildMap(employees)));
        assertTrue(ex.getMessage().contains("their own manager"));
    }

    // -------------------------------------------------------------------------
    // Cycle detection
    // -------------------------------------------------------------------------

    @Test
    void testDirectCycle() {
        // 2 -> 3 -> 2 (cycle), CEO is 1
        Employee ceo  = new Employee("1", "Alice", "Smith",  150000, null);
        Employee emp2 = new Employee("2", "Bob",   "Jones",   90000, "3");
        Employee emp3 = new Employee("3", "Carol", "Lee",     60000, "2");

        // Build map, then manually wire the cycle so HierarchyBuilder links them
        List<Employee> employees = Arrays.asList(ceo, emp2, emp3);
        Map<String, Employee> map = buildMap(employees);

        // With a cycle, the CEO validation will pass (only emp1 has no manager),
        // but the DFS should detect the cycle between emp2 and emp3
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(map));
        assertTrue(ex.getMessage().contains("Circular hierarchy") || ex.getMessage().contains("disconnected"),
                "Message was: " + ex.getMessage());
    }

    @Test
    void testThreeLevelCycle() {
        // 2->3->4->2 cycle, CEO is 1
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

    // -------------------------------------------------------------------------
    // Disconnected hierarchy
    // -------------------------------------------------------------------------

    @Test
    void testDisconnectedHierarchy() {
        // CEO is 1, but 4 and 5 form a separate isolated tree under "3" who reports to CEO
        // 4 reports to 99 (does not exist) — actually, let's make a proper disconnected case:
        // CEO(1) -> 2 -> 3
        // 4 -> 5 (neither reports up to 1; 4 has managerId that resolves to 5, and 5 resolves to 4)
        // This would be caught as a missing-CEO or cycle first.
        // Proper disconnected: 4 has managerId=null (second CEO) -> caught by multipleCeo.
        // The cleanest disconnected case: employee has a valid managerId but is orphaned
        // by pointing to a chain that leads back into itself — already covered by cycles.
        //
        // True disconnected: build the map manually to bypass HierarchyBuilder linking.
        Employee ceo  = new Employee("1", "Alice", "Smith",  150000, null);
        Employee emp2 = new Employee("2", "Bob",   "Jones",   90000, "1");
        // emp3 has managerId pointing to "1" but we'll not add emp3 to the map
        // so it will be disconnected — except for this test, let's add a floating subtree:
        // emp4 reports to emp5, emp5 reports to emp4 → they form a cycle, no CEO for them.
        // Already covered. Let's test a genuine disconnected case:
        // We add emp3 to the map but never link it to the CEO tree.
        Employee emp3 = new Employee("3", "Carol", "Lee",     60000, "1");

        // Manually build the map without linking emp3 to CEO's subordinates
        Map<String, Employee> map = new java.util.HashMap<>();
        map.put("1", ceo);
        map.put("2", emp2);
        map.put("3", emp3);

        // Manually link only CEO -> emp2 (leave emp3 disconnected from CEO's subordinate list)
        ceo.addSubordinate(emp2);
        emp2.setManager(ceo);
        // emp3 has managerId "1" but is NOT added to ceo.subordinates

        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> validator.validate(map));
        assertTrue(ex.getMessage().contains("disconnected"),
                "Message was: " + ex.getMessage());
    }
}
