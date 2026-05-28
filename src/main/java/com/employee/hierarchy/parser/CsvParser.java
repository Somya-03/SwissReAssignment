package com.employee.hierarchy.parser;

import com.employee.hierarchy.exception.InvalidCsvFormatException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CsvParser {

    public List<CSVRecord> parse(String filePath) {
        Path path = Paths.get(filePath);
        List<CSVRecord> parsedRecords = new ArrayList<>();

        // Configure CSV format
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .build();

        // Read using explicit UTF-8 decoding
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            
            // Skip UTF-8 BOM if present
            reader.mark(1);
            if (reader.read() != 0xFEFF) {
                reader.reset();
            }

            try (CSVParser csvParser = new CSVParser(reader, format)) {
                for (CSVRecord record : csvParser) {
                    if (!record.isConsistent()) {
                        throw new InvalidCsvFormatException(String.format(
                                "Data misalignment at row %d. Expected %d columns based on the header, but found %d columns.", 
                                record.getRecordNumber(), csvParser.getHeaderMap().size(), record.size()));
                    }
                    parsedRecords.add(record);
                }
            }

        } catch (IOException | java.io.UncheckedIOException e) {
            throw new InvalidCsvFormatException("A critical error occurred while reading the CSV data (e.g. unclosed quotes): " + e.getMessage(), e);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new InvalidCsvFormatException("The CSV structure is heavily corrupted or missing headers.", e);
        }

        return parsedRecords;
    }
}
