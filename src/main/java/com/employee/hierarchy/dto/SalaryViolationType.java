package com.employee.hierarchy.dto;

/**
 * Categorizes a salary violation as either underpaid or overpaid.
 * Used by ConsoleReportPrinter to route violations to the correct report section
 * without inspecting human-readable message strings.
 */
public enum SalaryViolationType {
    UNDERPAID,
    OVERPAID
}
