package com.employee.hierarchy.validator;

import com.employee.hierarchy.exception.ValidationException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public class CsvStructureValidator {

    private static final List<String> EXPECTED_HEADERS = Arrays.asList(
            "Id", "firstName", "lastName", "salary", "managerId"
    );

    public void validate(String filePath) {
        Path path = Paths.get(filePath);

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            
            // Skip UTF-8 BOM if present so it doesn't pollute the first header
            reader.mark(1);
            if (reader.read() != 0xFEFF) {
                reader.reset();
            }

            try (CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setHeader().build())) {
                List<String> actualHeaders = csvParser.getHeaderNames();

                if (actualHeaders == null || actualHeaders.isEmpty()) {
                    throw new ValidationException("The CSV file appears to be completely empty or is missing the header row.");
                }

                if (actualHeaders.size() < EXPECTED_HEADERS.size()) {
                    throw new ValidationException(String.format(
                            "The CSV file is missing required columns. Expected exactly 5 headers: %s, but found only %d headers: %s.",
                            EXPECTED_HEADERS, actualHeaders.size(), actualHeaders));
                }

                if (actualHeaders.size() > EXPECTED_HEADERS.size()) {
                    throw new ValidationException(String.format(
                            "The CSV file has extra columns. Expected exactly 5 headers: %s, but found %d headers: %s.",
                            EXPECTED_HEADERS, actualHeaders.size(), actualHeaders));
                }

                for (int i = 0; i < EXPECTED_HEADERS.size(); i++) {
                    String expected = EXPECTED_HEADERS.get(i);
                    String actual = actualHeaders.get(i);
                    
                    if (!expected.equals(actual)) {
                        if (expected.equals(actual.trim())) {
                            throw new ValidationException(String.format("Header '%s' at column %d contains unexpected leading or trailing spaces.", actual, i + 1));
                        }
                        if (expected.equalsIgnoreCase(actual.trim())) {
                            throw new ValidationException(String.format("Header at column %d has incorrect casing. Expected exactly '%s' but found '%s'.", i + 1, expected, actual));
                        }
                        throw new ValidationException(String.format("Incorrect header at column %d. Expected exactly '%s' but found '%s'.", i + 1, expected, actual));
                    }
                }
            }
        } catch (IOException e) {
            throw new ValidationException("Failed to read CSV file structure: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("The CSV header format is malformed or contains duplicate columns.", e);
        }
    }
}
