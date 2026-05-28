package com.employee.hierarchy;

import com.employee.hierarchy.exception.HierarchyValidationException;
import com.employee.hierarchy.exception.InvalidCsvFormatException;
import com.employee.hierarchy.exception.InvalidFileException;
import com.employee.hierarchy.exception.ValidationException;
import com.employee.hierarchy.report.ConsoleReportPrinter;

/**
 * Application entry point.
 * Delegates all orchestration to {@link EmployeeHierarchyApplication}.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java -jar target/app.jar <path-to-csv>");
            System.exit(1);
        }

        String filePath = args[0];
        System.out.println("Starting Employee Hierarchy Analysis...");
        System.out.println("File to analyze: " + filePath);

        EmployeeHierarchyApplication app = new EmployeeHierarchyApplication(new ConsoleReportPrinter());
        try {
            System.out.println();
            app.run(filePath);
        } catch (InvalidFileException e) {
            System.err.println("File Validation Error: " + e.getMessage());
            System.exit(1);
        } catch (ValidationException e) {
            System.err.println("Validation Error: " + e.getMessage());
            System.exit(1);
        } catch (InvalidCsvFormatException e) {
            System.err.println("CSV Parsing Error: " + e.getMessage());
            System.exit(1);
        } catch (HierarchyValidationException e) {
            System.err.println("Hierarchy Validation Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
