package com.employee.hierarchy.validator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.employee.hierarchy.exception.ValidationException;

class CsvStructureValidatorTest {

    private CsvStructureValidator validator;
    private Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        validator = new CsvStructureValidator();
        tempDir = Files.createTempDirectory("csvStructureValidatorTest");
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
    void testValidStructure() throws IOException {
        Path csvPath = tempDir.resolve("valid.csv");
        Files.writeString(csvPath, "Id,firstName,lastName,salary,managerId\n123,Joe,Doe,60000,");
        
        assertDoesNotThrow(() -> validator.validate(csvPath));
    }

    @Test
    void testMissingHeaders() throws IOException {
        Path csvPath = tempDir.resolve("missing.csv");
        Files.writeString(csvPath, "Id,firstName,lastName,salary\n123,Joe,Doe,60000"); 
        
        ValidationException exception = assertThrows(ValidationException.class, () -> validator.validate(csvPath));
        assertTrue(exception.getMessage().contains("missing required columns"));
    }

    @Test
    void testExtraHeaders() throws IOException {
        Path csvPath = tempDir.resolve("extra.csv");
        Files.writeString(csvPath, "Id,firstName,lastName,salary,managerId,extraColumn\n123,Joe,Doe,60000,,extra"); 
        
        ValidationException exception = assertThrows(ValidationException.class, () -> validator.validate(csvPath));
        assertTrue(exception.getMessage().contains("extra columns"));
    }

    @Test
    void testWrongOrder() throws IOException {
        Path csvPath = tempDir.resolve("wrong_order.csv");
        Files.writeString(csvPath, "Id,lastName,firstName,salary,managerId\n123,Doe,Joe,60000,"); 
        
        ValidationException exception = assertThrows(ValidationException.class, () -> validator.validate(csvPath));
        assertTrue(exception.getMessage().contains("Incorrect header at column 2"));
    }
}
