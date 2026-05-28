package com.employee.hierarchy.analyzer;

import com.employee.hierarchy.dto.ReportingLineViolation;
import com.employee.hierarchy.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReportingLineAnalyzerTest {

    private ReportingLineAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new ReportingLineAnalyzer();
    }

    /**
     * Builds a linear chain of `links` employees below the CEO.
     *
     * buildChain(1) → CEO → Emp1        (0 managers between Emp1 and CEO)
     * buildChain(5) → CEO → E1→E2→E3→E4→E5  (4 managers between E5 and CEO)
     * buildChain(6) → CEO → ...→E6      (5 managers between E6 and CEO)
     */
    private Employee buildChain(int links) {
        Employee ceo = new Employee("0", "CEO", "Root", 200000, null);
        Employee current = ceo;
        for (int i = 1; i <= links; i++) {
            Employee next = new Employee(String.valueOf(i), "Emp" + i, "Last", 50000, current.getId());
            next.setManager(current);
            current.addSubordinate(next);
            current = next;
        }
        return ceo;
    }

    private Map<String, Employee> toMap(Employee ceo) {
        Map<String, Employee> map = new HashMap<>();
        collectAll(ceo, map);
        return map;
    }

    private void collectAll(Employee e, Map<String, Employee> map) {
        map.put(e.getId(), e);
        for (Employee sub : e.getSubordinates()) {
            collectAll(sub, map);
        }
    }

    // -------------------------------------------------------------------------
    // CEO handling
    // -------------------------------------------------------------------------

    @Test
    void testCeoAloneProducesNoViolation() {
        Employee ceo = new Employee("0", "Alice", "Smith", 200000, null);
        List<ReportingLineViolation> violations = analyzer.analyze(toMap(ceo), ceo);
        assertTrue(violations.isEmpty(), "CEO alone should produce no violations");
    }

    // -------------------------------------------------------------------------
    // Valid reporting depth (at or below 4 managers between)
    // -------------------------------------------------------------------------

    @Test
    void testZeroManagersBetween_compliant() {
        // CEO → Emp1: 0 managers between Emp1 and CEO
        Employee ceo = buildChain(1);
        assertTrue(analyzer.analyze(toMap(ceo), ceo).isEmpty());
    }

    @Test
    void testOneManagerBetween_compliant() {
        // CEO → M1 → Emp: 1 manager between Emp and CEO
        Employee ceo = buildChain(2);
        assertTrue(analyzer.analyze(toMap(ceo), ceo).isEmpty());
    }

    @Test
    void testFourManagersBetween_compliant() {
        // CEO → M1 → M2 → M3 → M4 → Emp: exactly 4 managers between — at the limit, compliant
        Employee ceo = buildChain(5);
        List<ReportingLineViolation> violations = analyzer.analyze(toMap(ceo), ceo);
        assertTrue(violations.isEmpty(),
                "Exactly 4 managers between is the limit — should NOT be a violation");
    }

    // -------------------------------------------------------------------------
    // Violations (more than 4 managers between)
    // -------------------------------------------------------------------------

    @Test
    void testFiveManagersBetween_firstViolation() {
        // CEO → M1 → M2 → M3 → M4 → M5 → Emp: 5 managers between — exceeded by 1
        Employee ceo = buildChain(6);
        List<ReportingLineViolation> violations = analyzer.analyze(toMap(ceo), ceo);

        assertEquals(1, violations.size());
        ReportingLineViolation v = violations.get(0);
        assertEquals(5, v.getActualManagersCount(),  "5 managers between");
        assertEquals(1, v.getExcessManagersCount(),  "exceeded by 1");
        assertEquals("6", v.getEmployee().getId());
    }

    @Test
    void testSixManagersBetween_exceededByTwo() {
        // CEO → M1 → ... → M6 → Emp: 6 managers between — exceeded by 2
        Employee ceo = buildChain(7);
        List<ReportingLineViolation> violations = analyzer.analyze(toMap(ceo), ceo);

        // Employees at link-6 (5 between) and link-7 (6 between) both violate
        assertEquals(2, violations.size());

        ReportingLineViolation deepest = violations.stream()
                .filter(v -> v.getActualManagersCount() == 6)
                .findFirst()
                .orElseThrow();
        assertEquals(2, deepest.getExcessManagersCount());
    }

    @Test
    void testMultipleBranchesOnlyDeepOneViolates() {
        // CEO has two branches:
        //   Branch A: CEO → A1 → A2 (1 manager between A2)  — compliant
        //   Branch B: CEO → B1 → B2 → B3 → B4 → B5 → B6 (5 managers between B6) — VIOLATION
        Employee ceo = new Employee("0", "CEO", "Root", 200000, null);
        Employee a1  = new Employee("A1", "Ana",  "Smith", 70000, "0");
        Employee a2  = new Employee("A2", "Ana2", "Smith", 60000, "A1");

        Employee b1  = new Employee("B1", "B1", "B", 70000, "0");
        Employee b2  = new Employee("B2", "B2", "B", 65000, "B1");
        Employee b3  = new Employee("B3", "B3", "B", 60000, "B2");
        Employee b4  = new Employee("B4", "B4", "B", 55000, "B3");
        Employee b5  = new Employee("B5", "B5", "B", 50000, "B4");
        Employee b6  = new Employee("B6", "B6", "B", 45000, "B5");  // 5 managers between B6 and CEO

        a1.setManager(ceo); ceo.addSubordinate(a1);
        a2.setManager(a1);  a1.addSubordinate(a2);

        b1.setManager(ceo); ceo.addSubordinate(b1);
        b2.setManager(b1);  b1.addSubordinate(b2);
        b3.setManager(b2);  b2.addSubordinate(b3);
        b4.setManager(b3);  b3.addSubordinate(b4);
        b5.setManager(b4);  b4.addSubordinate(b5);
        b6.setManager(b5);  b5.addSubordinate(b6);

        List<ReportingLineViolation> violations = analyzer.analyze(toMap(ceo), ceo);

        assertEquals(1, violations.size(), "Only B6 (5 managers between) should violate");
        assertEquals("B6", violations.get(0).getEmployee().getId());
        assertEquals(5, violations.get(0).getActualManagersCount());
        assertEquals(1, violations.get(0).getExcessManagersCount());
    }
}
