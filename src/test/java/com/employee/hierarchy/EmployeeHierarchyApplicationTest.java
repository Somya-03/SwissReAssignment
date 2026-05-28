package com.employee.hierarchy;

import com.employee.hierarchy.dto.AnalysisReport;
import com.employee.hierarchy.exception.HierarchyValidationException;
import com.employee.hierarchy.exception.InvalidFileException;
import com.employee.hierarchy.exception.ValidationException;
import com.employee.hierarchy.report.ConsoleReportPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end integration tests for the full analysis pipeline.
 * Exercises the complete 8-step flow using real CSV files from
 * src/test/resources/integration/ and src/test/resources/mock/.
 */
class EmployeeHierarchyApplicationTest {

    private ByteArrayOutputStream capturedOutput;
    private EmployeeHierarchyApplication app;

    @BeforeEach
    void setUp() {
        capturedOutput = new ByteArrayOutputStream();
        app = new EmployeeHierarchyApplication(new ConsoleReportPrinter(new PrintStream(capturedOutput)));
    }

    /** Windows-safe path resolver for src/test/resources/integration/. */
    private String integrationPath(String filename) throws URISyntaxException {
        URL resource = getClass().getClassLoader().getResource("integrationmocks/" + filename);
        assertNotNull(resource, "Integration resource not found: " + filename);
        return Path.of(resource.toURI()).toString();
    }

    /** Windows-safe path resolver for src/test/resources/mock/. */
    private String mockPath(String filename) throws URISyntaxException {
        URL resource = getClass().getClassLoader().getResource("integrationmocks/" + filename);
        assertNotNull(resource, "Mock resource not found: " + filename);
        return Path.of(resource.toURI()).toString();
    }

    // -------------------------------------------------------------------------
    // Happy path — valid, clean hierarchy
    // -------------------------------------------------------------------------

    @Test
    void testValidCleanHierarchy_reportPrinted() throws URISyntaxException {
        AnalysisReport report = app.run(integrationPath("valid_clean.csv"));

        assertNotNull(report);
        String output = capturedOutput.toString();
        assertTrue(output.contains("===== ANALYSIS REPORT ====="));
        assertTrue(output.contains("Managers earning less:"));
        assertTrue(output.contains("Managers earning more:"));
        assertTrue(output.contains("Employees with long reporting lines:"));
    }

    @Test
    void testValidCleanHierarchy_returnsReport() throws URISyntaxException {
        AnalysisReport report = app.run(integrationPath("valid_clean.csv"));
        assertNotNull(report);
        // valid_clean has 5 employees; reporting lines all ≤ 4 deep
        assertTrue(report.getReportingLineViolations().isEmpty());
    }

    // -------------------------------------------------------------------------
    // Salary violations
    // -------------------------------------------------------------------------

    @Test
    void testSalaryUnderpaid_violationDetected() throws URISyntaxException {
        // CEO(30k) -> Bob(80k): CEO must earn ≥ 80k*1.2=96k → underpaid
        AnalysisReport report = app.run(integrationPath("salary_underpaid.csv"));
        assertEquals(1, report.getSalaryViolations().size());
        assertTrue(report.getSalaryViolations().get(0).getReason().contains("underpaid"));

        String output = capturedOutput.toString();
        assertTrue(output.contains("Managers earning less:"));
    }

    @Test
    void testSalaryOverpaid_violationDetected() throws URISyntaxException {
        // CEO(500k) -> Bob(50k), Carol(50k): avg=50k, max=75k → CEO overpaid by 425k
        AnalysisReport report = app.run(integrationPath("salary_overpaid.csv"));
        assertEquals(1, report.getSalaryViolations().size());
        assertTrue(report.getSalaryViolations().get(0).getReason().contains("overpaid"));

        String output = capturedOutput.toString();
        assertTrue(output.contains("Managers earning more:"));
    }

    // -------------------------------------------------------------------------
    // Reporting line violations
    // -------------------------------------------------------------------------

    @Test
    void testLongReportingLine_violationDetected() throws URISyntaxException {
        // Chain: Alice(CEO)→Bob→Carol→Dave→Eve→Frank→Grace
        // Grace has 5 managers between her and CEO (Bob,Carol,Dave,Eve,Frank) — VIOLATION
        AnalysisReport report = app.run(integrationPath("long_reporting_line.csv"));
        assertEquals(1, report.getReportingLineViolations().size());
        assertEquals(1, report.getReportingLineViolations().get(0).getExcessManagersCount());
        assertEquals(5, report.getReportingLineViolations().get(0).getActualManagersCount());

        String output = capturedOutput.toString();
        assertTrue(output.contains("Grace"));
    }

    // -------------------------------------------------------------------------
    // Multiple violations in one file
    // -------------------------------------------------------------------------

    @Test
    void testMultipleViolations_allDetected() throws URISyntaxException {
        AnalysisReport report = app.run(integrationPath("multiple_violations.csv"));
        assertFalse(report.getSalaryViolations().isEmpty(),
                "Expected salary violations");
        assertFalse(report.getReportingLineViolations().isEmpty(),
                "Expected reporting line violations");
    }

    // -------------------------------------------------------------------------
    // Fail-fast — record validation
    // -------------------------------------------------------------------------

    @Test
    void testDuplicateId_failsFast() throws URISyntaxException {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> app.run(integrationPath("duplicate_id.csv")));
        assertTrue(ex.getMessage().contains("Duplicate record found"));
    }

    // -------------------------------------------------------------------------
    // Fail-fast — hierarchy validation
    // -------------------------------------------------------------------------

    @Test
    void testMissingManager_failsFast() throws URISyntaxException {
        HierarchyValidationException ex = assertThrows(HierarchyValidationException.class,
                () -> app.run(integrationPath("missing_manager.csv")));
        assertTrue(ex.getMessage().contains("does not exist in the file"));
    }

    // -------------------------------------------------------------------------
    // Fail-fast — file validation
    // -------------------------------------------------------------------------

    @Test
    void testNonExistentFile_failsFast() {
        InvalidFileException ex = assertThrows(InvalidFileException.class,
                () -> app.run("non_existent_file.csv"));
        String msg = ex.getMessage().toLowerCase();
        assertTrue(msg.contains("does not exist") || msg.contains("not found"));
    }

    @Test
    void testWrongExtension_failsFast() throws URISyntaxException {
        InvalidFileException ex = assertThrows(InvalidFileException.class,
                () -> app.run(mockPath("test.txt")));
        assertTrue(ex.getMessage().contains(".csv"));
    }

    // -------------------------------------------------------------------------
    // Fail-fast — empty body
    // -------------------------------------------------------------------------

    @Test
    void testEmptyBody_failsFast() throws URISyntaxException {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> app.run(mockPath("emptybody.csv")));
        assertTrue(ex.getMessage().contains("no employee records to analyze"));
    }
}
