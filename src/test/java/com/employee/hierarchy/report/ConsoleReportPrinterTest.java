package com.employee.hierarchy.report;

import com.employee.hierarchy.dto.AnalysisReport;
import com.employee.hierarchy.dto.ReportingLineViolation;
import com.employee.hierarchy.dto.SalaryViolation;
import com.employee.hierarchy.dto.SalaryViolationType;
import com.employee.hierarchy.model.Employee;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleReportPrinterTest {

    private ByteArrayOutputStream outContent;
    private ConsoleReportPrinter printer;

    @BeforeEach
    void setUp() {
        outContent = new ByteArrayOutputStream();
        printer = new ConsoleReportPrinter(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        outContent.reset();
    }

    @Test
    void testEmptyReport() {
        AnalysisReport emptyReport = new AnalysisReport(Collections.emptyList(), Collections.emptyList());
        printer.print(emptyReport);

        String output = outContent.toString();
        assertTrue(output.contains("===== ANALYSIS REPORT ====="));
        assertTrue(output.contains("Managers earning less:"));
        assertTrue(output.contains("Managers earning more:"));
        assertTrue(output.contains("Employees with long reporting lines:"));
        
        // Assert all sections show "None"
        int noneCount = output.split("None").length - 1;
        assertTrue(noneCount >= 3, "Expected 'None' for all three sections");
    }

    @Test
    void testPopulatedReport() {
        Employee e1 = new Employee("100", "Alice", "Smith", 50000, null);
        Employee e2 = new Employee("200", "Bob", "Jones", 200000, null);
        Employee e3 = new Employee("300", "Carol", "Lee", 60000, null);

        SalaryViolation underpaid = new SalaryViolation(e1, 10000, "Manager Alice Smith (ID: 100) is underpaid by 10000.", SalaryViolationType.UNDERPAID);
        SalaryViolation overpaid = new SalaryViolation(e2, 50000, "Manager Bob Jones (ID: 200) is overpaid by 50000.", SalaryViolationType.OVERPAID);
        ReportingLineViolation longLine = new ReportingLineViolation(e3, 6, 2);

        AnalysisReport report = new AnalysisReport(
                Arrays.asList(underpaid, overpaid),
                Collections.singletonList(longLine)
        );

        printer.print(report);
        String output = outContent.toString();

        assertTrue(output.contains("===== ANALYSIS REPORT ====="));
        assertTrue(output.contains("Managers earning less:"));
        assertTrue(output.contains("- Manager Alice Smith (ID: 100) is underpaid by 10000."));

        assertTrue(output.contains("Managers earning more:"));
        assertTrue(output.contains("- Manager Bob Jones (ID: 200) is overpaid by 50000."));

        assertTrue(output.contains("Employees with long reporting lines:"));
        assertTrue(output.contains("- Employee Carol Lee (ID: 300) has 6 managers between them and the CEO (exceeds limit by 2)."));
    }

    @Test
    void testFormattingConsistency() {
        // Ensure no exception is thrown when lists are null
        AnalysisReport report = new AnalysisReport(null, null);
        printer.print(report);
        String output = outContent.toString();
        
        assertTrue(output.contains("===== ANALYSIS REPORT ====="));
        assertTrue(output.contains("None"));
    }
}
