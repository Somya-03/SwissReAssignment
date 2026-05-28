package com.employee.hierarchy.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AnalysisReport {
    private final List<SalaryViolation> salaryViolations;
    private final List<ReportingLineViolation> reportingLineViolations;

    public AnalysisReport(List<SalaryViolation> salaryViolations, List<ReportingLineViolation> reportingLineViolations) {
        this.salaryViolations = salaryViolations != null ? new ArrayList<>(salaryViolations) : new ArrayList<>();
        this.reportingLineViolations = reportingLineViolations != null ? new ArrayList<>(reportingLineViolations) : new ArrayList<>();
    }

    public List<SalaryViolation> getSalaryViolations() {
        return Collections.unmodifiableList(salaryViolations);
    }

    public List<ReportingLineViolation> getReportingLineViolations() {
        return Collections.unmodifiableList(reportingLineViolations);
    }
}
