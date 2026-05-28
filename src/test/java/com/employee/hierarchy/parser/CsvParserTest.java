package com.employee.hierarchy.parser;

import com.employee.hierarchy.exception.InvalidCsvFormatException;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvParserTest {

    private CsvParser parser;
    private Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        parser = new CsvParser();
        tempDir = Files.createTempDirectory("csvParserTest");
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.walk(tempDir)
             .sorted((a, b) -> b.compareTo(a))
             .forEach(p -> {
                 try { Files.delete(p); } catch (IOException ignored) {}
             });
    }

    @Test
    void testParseValidCsv() throws IOException {
        Path csvPath = tempDir.resolve("valid.csv");
        Files.writeString(csvPath, "Id,firstName,lastName,salary,managerId\n" +
                                   "123,Joe,Doe,60000,\n" +
                                   "124,Jane,Smith,50000,123\n");
                                   
        List<CSVRecord> records = parser.parse(csvPath.toString());
        
        assertEquals(2, records.size());
        assertEquals("Joe", records.get(0).get("firstName"));
        assertEquals("Jane", records.get(1).get("firstName"));
    }

    @Test
    void testMalformedQuotes() throws IOException {
        Path csvPath = tempDir.resolve("malformed_quotes.csv");
        // An unclosed quote inside a field usually throws an IOException in Apache Commons CSV
        Files.writeString(csvPath, "Id,name\n123,\"Joe Doe");
        
        InvalidCsvFormatException ex = assertThrows(InvalidCsvFormatException.class, () -> parser.parse(csvPath.toString()));
        assertTrue(ex.getMessage().contains("A critical error occurred while reading the CSV data"), "Message: " + ex.getMessage());
    }

    @Test
    void testBrokenDelimiters() throws IOException {
        Path csvPath = tempDir.resolve("broken_delimiters.csv");
        // 3 headers, but 4 values in second row
        Files.writeString(csvPath, "Id,name,salary\n123,Joe Doe,60000\n124,Jane,Smith,50000,EXTRA"); 
        
        InvalidCsvFormatException ex = assertThrows(InvalidCsvFormatException.class, () -> parser.parse(csvPath.toString()));
        assertTrue(ex.getMessage().contains("Data misalignment at row"), "Message: " + ex.getMessage());
    }

    @Test
    void testUtf8Handling() throws IOException {
        Path csvPath = tempDir.resolve("utf8.csv");
        String utf8Content = "Id,firstName\n123,Jöe®\n124,Jāne";
        Files.writeString(csvPath, utf8Content, StandardCharsets.UTF_8);
        
        List<CSVRecord> records = parser.parse(csvPath.toString());
        assertEquals(2, records.size());
        assertEquals("Jöe®", records.get(0).get("firstName"));
        assertEquals("Jāne", records.get(1).get("firstName"));
    }
}
