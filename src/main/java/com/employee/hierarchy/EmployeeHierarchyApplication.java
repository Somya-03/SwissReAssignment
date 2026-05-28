package com.employee.hierarchy;

import com.employee.hierarchy.analyzer.ReportingLineAnalyzer;
import com.employee.hierarchy.analyzer.SalaryAnalyzer;
import com.employee.hierarchy.builder.HierarchyBuilder;
import com.employee.hierarchy.dto.AnalysisReport;
import com.employee.hierarchy.dto.ReportingLineViolation;
import com.employee.hierarchy.dto.SalaryViolation;
import com.employee.hierarchy.exception.HierarchyValidationException;
import com.employee.hierarchy.exception.InvalidCsvFormatException;
import com.employee.hierarchy.exception.InvalidFileException;
import com.employee.hierarchy.exception.ValidationException;
import com.employee.hierarchy.mapper.EmployeeMapper;
import com.employee.hierarchy.model.Employee;
import com.employee.hierarchy.parser.CsvParser;
import com.employee.hierarchy.report.ConsoleReportPrinter;
import com.employee.hierarchy.validator.CsvStructureValidator;
import com.employee.hierarchy.validator.EmployeeRecordValidator;
import com.employee.hierarchy.validator.FileValidator;
import com.employee.hierarchy.validator.HierarchyValidator;
import org.apache.commons.csv.CSVRecord;

import java.util.List;
import java.util.Map;

/**
 * Orchestrates the full employee hierarchy analysis pipeline.
 *
 * Steps (fail-fast):
 *   1. Validate file (exists, readable, .csv, non-empty, within size limit)
 *   2. Validate CSV structure (exact headers in exact order)
 *   3. Parse CSV records
 *   4. Map records to Employee domain objects and validate each record
 *   5. Build the in-memory hierarchy
 *   6. Validate the hierarchy (CEO, cycles, orphans, disconnected nodes)
 *   7. Run salary and reporting-line analyzers
 *   8. Print the formatted report
 *
 * Separated from {@link Main} so that tests can invoke it without System.exit().
 */
public class EmployeeHierarchyApplication {

    private final FileValidator fileValidator;
    private final CsvStructureValidator structureValidator;
    private final CsvParser csvParser;
    private final EmployeeMapper employeeMapper;
    private final EmployeeRecordValidator recordValidator;
    private final HierarchyBuilder hierarchyBuilder;
    private final HierarchyValidator hierarchyValidator;
    private final SalaryAnalyzer salaryAnalyzer;
    private final ReportingLineAnalyzer reportingLineAnalyzer;
    private final ConsoleReportPrinter printer;

    public EmployeeHierarchyApplication(ConsoleReportPrinter printer) {
        this.fileValidator         = new FileValidator();
        this.structureValidator    = new CsvStructureValidator();
        this.csvParser             = new CsvParser();
        this.employeeMapper        = new EmployeeMapper();
        this.recordValidator       = new EmployeeRecordValidator();
        this.hierarchyBuilder      = new HierarchyBuilder();
        this.hierarchyValidator    = new HierarchyValidator();
        this.salaryAnalyzer        = new SalaryAnalyzer();
        this.reportingLineAnalyzer = new ReportingLineAnalyzer();
        this.printer               = printer;
    }

    /**
     * Runs the full analysis pipeline for the given CSV file path.
     * Throws specific exceptions on failure — caller decides how to handle them.
     *
     * @param filePath path to the employee CSV file
     * @return the completed AnalysisReport (salary + reporting line violations)
     */
    public AnalysisReport run(String filePath) {
        // Step 1 — File validation
        fileValidator.validate(filePath);

        // Step 2 — CSV structure validation (headers)
        structureValidator.validate(filePath);

        // Step 3 — Parse raw CSV records
        List<CSVRecord> records = csvParser.parse(filePath);

        // Step 4 — Map to domain objects and validate each record
        List<Employee> employees = employeeMapper.map(records);
        recordValidator.validate(employees);

        // Step 5 — Build hierarchy
        Map<String, Employee> employeeMap = hierarchyBuilder.build(employees);
        Employee ceo = hierarchyBuilder.findCeo(employeeMap);

        // Step 6 — Validate hierarchy integrity
        hierarchyValidator.validate(employeeMap);

        // Step 7 — Run analyzers
        List<SalaryViolation> salaryViolations = salaryAnalyzer.analyze(employeeMap);
        List<ReportingLineViolation> lineViolations = reportingLineAnalyzer.analyze(employeeMap, ceo);

        // Step 8 — Build report and print
        AnalysisReport report = new AnalysisReport(salaryViolations, lineViolations);
        printer.print(report);

        return report;
    }
}
