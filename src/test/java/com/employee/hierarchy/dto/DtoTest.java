package com.employee.hierarchy.dto;

import com.employee.hierarchy.model.Employee;
import com.employee.hierarchy.dto.SalaryViolationType;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    @Test
    void testSalaryViolationCreation() {
        Employee emp = new Employee("1", "John", "Doe", 50000, null);
        SalaryViolation violation = new SalaryViolation(emp, 10000, "Salary too low", SalaryViolationType.UNDERPAID);

        assertEquals(emp, violation.getEmployee());
        assertEquals(10000, violation.getDeviationAmount());
        assertEquals("Salary too low", violation.getReason());
    }

    @Test
    void testReportingLineViolationCreation() {
        Employee emp = new Employee("2", "Jane", "Doe", 60000, "1");
        ReportingLineViolation violation = new ReportingLineViolation(emp, 5, 1);

        assertEquals(emp, violation.getEmployee());
        assertEquals(5, violation.getActualManagersCount());
        assertEquals(1, violation.getExcessManagersCount());
    }

    @Test
    void testAnalysisReportCreationAndImmutability() {
        Employee emp = new Employee("1", "John", "Doe", 50000, null);
        SalaryViolation salaryViolation = new SalaryViolation(emp, 10000, "Low", SalaryViolationType.UNDERPAID);
        ReportingLineViolation reportingViolation = new ReportingLineViolation(emp, 5, 1);

        AnalysisReport report = new AnalysisReport(
                Arrays.asList(salaryViolation),
                Arrays.asList(reportingViolation)
        );

        assertEquals(1, report.getSalaryViolations().size());
        assertEquals(1, report.getReportingLineViolations().size());

        // Test immutability
        assertThrows(UnsupportedOperationException.class, () -> {
            report.getSalaryViolations().add(new SalaryViolation(emp, 0, "", SalaryViolationType.UNDERPAID));
        });
        
        assertThrows(UnsupportedOperationException.class, () -> {
            report.getReportingLineViolations().add(new ReportingLineViolation(emp, 0, 0));
        });
    }
}
