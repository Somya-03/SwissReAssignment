package com.employee.hierarchy.builder;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.employee.hierarchy.model.Employee;

class HierarchyBuilderTest {

    private HierarchyBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new HierarchyBuilder();
    }
    private List<Employee> sampleEmployees() {
        Employee ceo     = new Employee("100", "Alice", "Smith", 150000, null);
        Employee manager = new Employee("200", "Bob",   "Jones",  90000, "100");
        Employee emp1    = new Employee("300", "Carol", "Lee",    60000, "200");
        Employee emp2    = new Employee("400", "Dave",  "Park",   55000, "200");
        return Arrays.asList(ceo, manager, emp1, emp2);
    }

    @Test
    void testAllEmployeesIndexed() {
        Map<String, Employee> map = builder.build(sampleEmployees());
        assertEquals(4, map.size());
        assertTrue(map.containsKey("100"));
        assertTrue(map.containsKey("200"));
        assertTrue(map.containsKey("300"));
        assertTrue(map.containsKey("400"));
    }

    @Test
    void testManagerLinking() {
        Map<String, Employee> map = builder.build(sampleEmployees());

        Employee manager = map.get("200");
        assertNotNull(manager.getManager(), "Bob should have a manager linked");
        assertEquals("100", manager.getManager().getId());

        Employee emp1 = map.get("300");
        assertNotNull(emp1.getManager(), "Carol should have a manager linked");
        assertEquals("200", emp1.getManager().getId());
    }

    @Test
    void testSubordinatePopulation() {
        Map<String, Employee> map = builder.build(sampleEmployees());

        Employee ceo = map.get("100");
        assertEquals(1, ceo.getSubordinates().size());
        assertEquals("200", ceo.getSubordinates().get(0).getId());

        Employee manager = map.get("200");
        assertEquals(2, manager.getSubordinates().size());
    }

    @Test
    void testCeoDetection() {
        Map<String, Employee> map = builder.build(sampleEmployees());
        Employee ceo = builder.findCeo(map);

        assertNotNull(ceo, "CEO must be detected");
        assertEquals("100", ceo.getId());
        assertNull(ceo.getManager(), "CEO must have no manager");
    }

    @Test
    void testCeoHasNoManager() {
        Map<String, Employee> map = builder.build(sampleEmployees());
        Employee ceo = map.get("100");
        assertNull(ceo.getManager());
        assertNull(ceo.getManagerId());
    }

    @Test
    void testUnknownManagerIdIsIgnored() {
        Employee orphan = new Employee("999", "Eve", "Grey", 50000, "NONEXISTENT");
        List<Employee> employees = Arrays.asList(orphan);

        assertDoesNotThrow(() -> {
            Map<String, Employee> map = builder.build(employees);
            Employee e = map.get("999");
            assertNull(e.getManager()); // manager not linked, no crash
        });
    }
}
