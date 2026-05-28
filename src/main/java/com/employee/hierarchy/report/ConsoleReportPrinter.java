package com.employee.hierarchy.report;

import com.employee.hierarchy.dto.AnalysisReport;
import com.employee.hierarchy.dto.ReportingLineViolation;
import com.employee.hierarchy.dto.SalaryViolation;
import com.employee.hierarchy.dto.SalaryViolationType;

import java.io.PrintStream;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Prints the analysis report to the console.
 * Formats the data into readable sections and handles empty lists gracefully.
 */
public class ConsoleReportPrinter {

    private final PrintStream out;

    public ConsoleReportPrinter() {
        this.out = System.out;
    }

    public ConsoleReportPrinter(PrintStream out) {
        this.out = out;
    }

    public void print(AnalysisReport report) {
        out.println("===== ANALYSIS REPORT =====");
        out.println();

        List<SalaryViolation> underpaid = report.getSalaryViolations().stream()
                .filter(v -> v.getType() == SalaryViolationType.UNDERPAID)
                .collect(Collectors.toList());

        List<SalaryViolation> overpaid = report.getSalaryViolations().stream()
                .filter(v -> v.getType() == SalaryViolationType.OVERPAID)
                .collect(Collectors.toList());

        out.println("Managers earning less:");
        if (underpaid.isEmpty()) {
            out.println("  None");
        } else {
            for (SalaryViolation v : underpaid) {
                out.println("  - " + v.getReason());
            }
        }
        out.println();

        out.println("Managers earning more:");
        if (overpaid.isEmpty()) {
            out.println("  None");
        } else {
            for (SalaryViolation v : overpaid) {
                out.println("  - " + v.getReason());
            }
        }
        out.println();

        out.println("Employees with long reporting lines:");
        if (report.getReportingLineViolations().isEmpty()) {
            out.println("  None");
        } else {
            for (ReportingLineViolation v : report.getReportingLineViolations()) {
                out.println(String.format("  - Employee %s %s (ID: %s) has %d managers between them and the CEO (exceeds limit by %d).",
                        v.getEmployee().getFirstName(), v.getEmployee().getLastName(), v.getEmployee().getId(),
                        v.getActualManagersCount(), v.getExcessManagersCount()));
            }
        }
    }
}
