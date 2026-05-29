package com.employee.hierarchy.model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class EmployeeTest {

    @Test
    void testObjectInitialization() {
        Employee emp = new Employee("123", "Joe", "Doe", 60000, "124");
        
        assertEquals("123", emp.getId());
        assertEquals("Joe", emp.getFirstName());
        assertEquals("Doe", emp.getLastName());
        assertEquals(60000, emp.getSalary());
        assertEquals("124", emp.getManagerId());
        
        assertNotNull(emp.getSubordinates());
        assertTrue(emp.getSubordinates().isEmpty());
    }

    @Test
    void testSubordinateLinking() {
        Employee manager = new Employee("1", "Manager", "One", 100000, null);
        Employee subordinate1 = new Employee("2", "Sub", "One", 50000, "1");
        Employee subordinate2 = new Employee("3", "Sub", "Two", 50000, "1");

        manager.addSubordinate(subordinate1);
        manager.addSubordinate(subordinate2);

        List<Employee> subordinates = manager.getSubordinates();
        assertEquals(2, subordinates.size());
        assertTrue(subordinates.contains(subordinate1));
        assertTrue(subordinates.contains(subordinate2));
    }

    @Test
    void testSafeSubordinatesInitializationAndModification() {
        Employee emp = new Employee();
        assertNotNull(emp.getSubordinates());
        
        Employee sub = new Employee();
        emp.addSubordinate(sub);
        assertEquals(1, emp.getSubordinates().size());
        emp.getSubordinates().clear();
        assertEquals(1, emp.getSubordinates().size(), "Internal subordinates list should be safe from external modification");
    }
}
