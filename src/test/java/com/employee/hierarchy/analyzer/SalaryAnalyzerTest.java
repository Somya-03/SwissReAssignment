package com.employee.hierarchy.analyzer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.employee.hierarchy.dto.SalaryViolation;
import com.employee.hierarchy.model.Employee;

class SalaryAnalyzerTest {

    private SalaryAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new SalaryAnalyzer();
    }
    private Map<String, Employee> buildMap(Employee... employees) {
        Map<String, Employee> map = new HashMap<>();
        for (Employee e : employees) {
            map.put(e.getId(), e);
        }
        for (Employee e : employees) {
            if (e.getManagerId() != null && !e.getManagerId().isEmpty()) {
                Employee manager = map.get(e.getManagerId());
                if (manager != null) {
                    e.setManager(manager);
                    manager.addSubordinate(e);
                }
            }
        }
        return map;
    }

    @Test
    void testCompliantManager() {
        Employee manager = new Employee("1", "Alice", "Smith", 65000, null);
        Employee sub1    = new Employee("2", "Bob",   "Jones", 50000, "1");
        Employee sub2    = new Employee("3", "Carol", "Lee",   50000, "1");

        Map<String, Employee> map = buildMap(manager, sub1, sub2);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertTrue(violations.isEmpty(), "Compliant manager should produce no violations");
    }

    @Test
    void testUnderpaidManager() {
        Employee manager = new Employee("1", "Alice", "Smith", 65000, null);
        Employee sub1    = new Employee("2", "Bob",   "Jones", 60000, "1");
        Employee sub2    = new Employee("3", "Carol", "Lee",   60000, "1");

        Map<String, Employee> map = buildMap(manager, sub1, sub2);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertEquals(1, violations.size());
        SalaryViolation v = violations.get(0);
        assertEquals("1", v.getEmployee().getId());
        assertEquals(7000.0, v.getDeviationAmount(), 0.01);
        assertTrue(v.getReason().contains("underpaid"));
    }

    @Test
    void testUnderpaidManagerExactBoundary() {
        Employee manager = new Employee("1", "Alice", "Smith", 72000, null);
        Employee sub1    = new Employee("2", "Bob",   "Jones", 60000, "1");
        Employee sub2    = new Employee("3", "Carol", "Lee",   60000, "1");

        Map<String, Employee> map = buildMap(manager, sub1, sub2);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertTrue(violations.isEmpty(), "Earning exactly the minimum should be compliant");
    }

    @Test
    void testOverpaidManager() {
        Employee manager = new Employee("1", "Alice", "Smith", 90000, null);
        Employee sub1    = new Employee("2", "Bob",   "Jones", 50000, "1");
        Employee sub2    = new Employee("3", "Carol", "Lee",   50000, "1");

        Map<String, Employee> map = buildMap(manager, sub1, sub2);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertEquals(1, violations.size());
        SalaryViolation v = violations.get(0);
        assertEquals("1", v.getEmployee().getId());
        assertEquals(15000.0, v.getDeviationAmount(), 0.01);
        assertTrue(v.getReason().contains("overpaid"));
    }

    @Test
    void testOverpaidManagerExactBoundary() {
        Employee manager = new Employee("1", "Alice", "Smith", 75000, null);
        Employee sub1    = new Employee("2", "Bob",   "Jones", 50000, "1");
        Employee sub2    = new Employee("3", "Carol", "Lee",   50000, "1");

        Map<String, Employee> map = buildMap(manager, sub1, sub2);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertTrue(violations.isEmpty(), "Earning exactly the maximum should be compliant");
    }

    @Test
    void testManagerWithoutSubordinates() {
        Employee solo = new Employee("1", "Alice", "Smith", 50000, null);
        Map<String, Employee> map = buildMap(solo);

        List<SalaryViolation> violations = analyzer.analyze(map);
        assertTrue(violations.isEmpty(), "Leaf node should produce no violations");
    }

    @Test
    void testMultipleViolations() {
        Employee ceo     = new Employee("1", "Alice", "Smith", 50000, null);
        Employee manager = new Employee("2", "Bob",   "Jones", 90000, "1");
        Employee sub     = new Employee("3", "Carol", "Lee",   40000, "2");

        Map<String, Employee> map = buildMap(ceo, manager, sub);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertEquals(2, violations.size());
    }
}
