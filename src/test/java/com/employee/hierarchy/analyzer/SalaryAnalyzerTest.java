package com.employee.hierarchy.analyzer;

import com.employee.hierarchy.dto.SalaryViolation;
import com.employee.hierarchy.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SalaryAnalyzerTest {

    private SalaryAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new SalaryAnalyzer();
    }

    // Helper: build a minimal map and wire manager/subordinates manually
    private Map<String, Employee> buildMap(Employee... employees) {
        Map<String, Employee> map = new HashMap<>();
        for (Employee e : employees) {
            map.put(e.getId(), e);
        }
        // Wire subordinates based on managerId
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

    // -------------------------------------------------------------------------
    // Compliant manager
    // -------------------------------------------------------------------------

    @Test
    void testCompliantManager() {
        // subordinates avg salary = 50,000
        // manager earns 65,000 → 30% more (within 20%–50% band)
        Employee manager = new Employee("1", "Alice", "Smith", 65000, null);
        Employee sub1    = new Employee("2", "Bob",   "Jones", 50000, "1");
        Employee sub2    = new Employee("3", "Carol", "Lee",   50000, "1");

        Map<String, Employee> map = buildMap(manager, sub1, sub2);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertTrue(violations.isEmpty(), "Compliant manager should produce no violations");
    }

    // -------------------------------------------------------------------------
    // Underpaid manager
    // -------------------------------------------------------------------------

    @Test
    void testUnderpaidManager() {
        // subordinates avg = 60,000
        // minRequired = 60,000 * 1.20 = 72,000
        // manager earns 65,000 → underpaid by 7,000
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
        // manager earns exactly avg*1.20 — should be compliant (not a violation)
        Employee manager = new Employee("1", "Alice", "Smith", 72000, null);
        Employee sub1    = new Employee("2", "Bob",   "Jones", 60000, "1");
        Employee sub2    = new Employee("3", "Carol", "Lee",   60000, "1");

        Map<String, Employee> map = buildMap(manager, sub1, sub2);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertTrue(violations.isEmpty(), "Earning exactly the minimum should be compliant");
    }

    // -------------------------------------------------------------------------
    // Overpaid manager
    // -------------------------------------------------------------------------

    @Test
    void testOverpaidManager() {
        // subordinates avg = 50,000
        // maxAllowed = 50,000 * 1.50 = 75,000
        // manager earns 90,000 → overpaid by 15,000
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
        // manager earns exactly avg*1.50 — should be compliant
        Employee manager = new Employee("1", "Alice", "Smith", 75000, null);
        Employee sub1    = new Employee("2", "Bob",   "Jones", 50000, "1");
        Employee sub2    = new Employee("3", "Carol", "Lee",   50000, "1");

        Map<String, Employee> map = buildMap(manager, sub1, sub2);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertTrue(violations.isEmpty(), "Earning exactly the maximum should be compliant");
    }

    // -------------------------------------------------------------------------
    // Manager without subordinates (leaf node)
    // -------------------------------------------------------------------------

    @Test
    void testManagerWithoutSubordinates() {
        // A solo employee with no subordinates should not be analyzed
        Employee solo = new Employee("1", "Alice", "Smith", 50000, null);
        Map<String, Employee> map = buildMap(solo);

        List<SalaryViolation> violations = analyzer.analyze(map);
        assertTrue(violations.isEmpty(), "Leaf node should produce no violations");
    }

    // -------------------------------------------------------------------------
    // Multiple violations in one hierarchy
    // -------------------------------------------------------------------------

    @Test
    void testMultipleViolations() {
        // CEO underpaid relative to manager, manager overpaid relative to their sub
        // CEO(1, 50000) -> Manager(2, 90000) -> Sub(3, 40000)
        // CEO: avg sub salary = 90000, min required = 108000 → underpaid
        // Manager: avg sub salary = 40000, max allowed = 60000 → overpaid
        Employee ceo     = new Employee("1", "Alice", "Smith", 50000, null);
        Employee manager = new Employee("2", "Bob",   "Jones", 90000, "1");
        Employee sub     = new Employee("3", "Carol", "Lee",   40000, "2");

        Map<String, Employee> map = buildMap(ceo, manager, sub);
        List<SalaryViolation> violations = analyzer.analyze(map);

        assertEquals(2, violations.size());
    }
}
