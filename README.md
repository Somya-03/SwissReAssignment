# Employee Hierarchy Analyzer

This project is a console-based Java application designed to analyze an organizational hierarchy from a CSV file. It parses employee data, constructs an in-memory hierarchy tree, and runs analytical checks to identify salary discrepancies and excessively long reporting lines.

The application is built using **Java 17** and **Maven**, following a simple, layered design with clear separation of concerns — no frameworks, no dependency injection.

## 💡 Assumptions & Constraints

*   **No Frameworks Used**: The project requirement didn't specify to use any framework like Spring Boot, which is why this has been built purely using Java SE.

## 🚀 Features

*   **CSV Parsing**: Reads employee data using Apache Commons CSV, column consistency checks, and rejection of malformed rows.
*   **Fail-Fast Validation**: Strict validation at multiple stages (file, header structure, individual records, and hierarchy) with descriptive error messages. The pipeline stops immediately on the first failure.
*   **Cycle Detection**: Detects circular reporting structures using DFS traversal and rejects the input with a descriptive error.
*   **Business Rules Enforcement**:
    *   **Salary Bounds**: Managers must earn at least 20% more than the average salary of their direct subordinates, and no more than 50% than the average salary of their direct subordinates.
    *   **Reporting Depth**: Employees cannot have more than 4 managers between themselves and the CEO.
*   **Comprehensive Testing**: Includes unit tests and full end-to-end integration tests.

## 🏗️ Architecture Pipeline

The application follows a strict 9-step pipeline orchestrated by `EmployeeHierarchyApplication`:

1.  **File Validation**: Ensures the file exists, is readable, has a `.csv` extension, is non-empty, and does not exceed 500 KB (to accommodate max 1000 employees).
2.  **CSV Structure Validation**: Enforces exact header matches (`Id,firstName,lastName,salary,managerId`) — correct column names, correct count, correct order. The file is intentionally read at this step before full parsing, so that a header error causes an immediate, clear failure without loading all rows.
3.  **CSV Parsing**: Opens the file a second time and converts all rows into raw CSV records, rejecting any row with a mismatched column count.
4.  **Domain Mapping**: Converts raw CSV records into `Employee` domain objects, including salary type parsing.
5.  **Employee Record Validation**: Validates each employee's fields — ID uniqueness, name format (letters, hyphens, apostrophes only), salary bounds (positive, ≤ 10,000,000), and rejection of leading/trailing whitespace.
6.  **Hierarchy Building**: Constructs the in-memory organization tree (`Map<String, Employee>`) by linking managers and subordinates in O(n) time.
7.  **Hierarchy Validation**: Validates structural integrity — exactly one CEO, no self-managers, no missing manager references, no cycles, and no disconnected sub-trees.
8.  **Analysis**: Runs `SalaryAnalyzer` and `ReportingLineAnalyzer` to compute business rule violations.
9.  **Report Generation**: Outputs a formatted report to the console using `ConsoleReportPrinter`.

## 🛠️ Prerequisites

*   **Java 17** or higher
*   **Maven 3.6+**

## 📦 Building the Project

To compile the application, run all tests, and package it into a self-contained executable JAR:

```bash
mvn clean package
```

This will produce the executable artifact at `target/app.jar`.

## 🏃‍♂️ Running the Application

Run the compiled JAR file, passing the path to your CSV file as the first argument:

```bash
java -jar target/app.jar src/test/resources/integrationmocks/valid_clean.csv
```

### Expected Output Format

```text
Starting Employee Hierarchy Analysis...
File to analyze: src/test/resources/integrationmocks/valid_clean.csv

===== ANALYSIS REPORT =====

Managers earning less:
  None

Managers earning more:
  None

Employees with long reporting lines:
  None
```

## 🧪 Testing Strategy

The project contains a comprehensive automated test suite:
*   **Unit Tests**: Individual components (`CsvParser`, `EmployeeRecordValidator`, `HierarchyValidator`, `SalaryAnalyzer`, `ReportingLineAnalyzer`, etc.) are tested in isolation.
*   **Integration Tests**: `EmployeeHierarchyApplicationTest` runs the complete 9-step pipeline against dedicated CSV files, covering salary violations, reporting line violations, duplicate IDs, missing manager references, invalid file types, and empty inputs.

## 📁 Directory Structure

*   `src/main/java/com/employee/hierarchy`
    *   `analyzer/`: Business logic (`SalaryAnalyzer`, `ReportingLineAnalyzer`).
    *   `builder/`: Constructs the in-memory hierarchy tree.
    *   `dto/`: Data Transfer Objects (`AnalysisReport`, `SalaryViolation`, `SalaryViolationType`, `ReportingLineViolation`).
    *   `exception/`: Custom unchecked exceptions for fail-fast error handling.
    *   `mapper/`: Maps CSV records to domain objects.
    *   `model/`: Core domain entity (`Employee`).
    *   `parser/`: Reads and parses raw CSV data.
    *   `report/`: Formats and prints the analysis report to the console.
    *   `validator/`: Validation components (`FileValidator`, `CsvStructureValidator`, `EmployeeRecordValidator`, `HierarchyValidator`).
    *   `Main.java`: Application entry point.
*   `src/test/resources/`
    *   `integrationmocks/`: CSV files for both unit-level and end-to-end pipeline tests.
