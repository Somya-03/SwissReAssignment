package com.employee.hierarchy.validator;

import com.employee.hierarchy.exception.InvalidFileException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileValidatorTest {

    private FileValidator validator;
    private Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        validator = new FileValidator();
        tempDir = Files.createTempDirectory("fileValidatorTest");
    }

    @AfterEach
    void tearDown() throws IOException {
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a))
                 .forEach(p -> {
                     try {
                         Files.delete(p);
                     } catch (IOException ignored) {}
                 });
        }
    }

    @Test
    void testMissingFile() {
        Path missingFile = tempDir.resolve("missing.csv");
        
        InvalidFileException exception = assertThrows(InvalidFileException.class, () -> 
            validator.validate(missingFile.toString())
        );
        assertTrue(exception.getMessage().contains("File does not exist"));
    }

    @Test
    void testWrongExtension() throws IOException {
        Path txtFile = tempDir.resolve("test.txt");
        Files.createFile(txtFile);
        
        InvalidFileException exception = assertThrows(InvalidFileException.class, () -> 
            validator.validate(txtFile.toString())
        );
        assertTrue(exception.getMessage().contains("must have a .csv extension"));
    }

    @Test
    void testEmptyFile() throws IOException {
        Path emptyCsv = tempDir.resolve("empty.csv");
        Files.createFile(emptyCsv);
        
        InvalidFileException exception = assertThrows(InvalidFileException.class, () -> 
            validator.validate(emptyCsv.toString())
        );
        assertTrue(exception.getMessage().contains("File is empty"));
    }

    @Test
    void testFileSizeExceedsLimit() throws IOException {
        Path largeCsv = tempDir.resolve("large.csv");
        Files.writeString(largeCsv, "dummy data");
        
        // Validator with 5 bytes limit
        FileValidator strictValidator = new FileValidator(5);
        
        InvalidFileException exception = assertThrows(InvalidFileException.class, () -> 
            strictValidator.validate(largeCsv.toString())
        );
        assertTrue(exception.getMessage().contains("exceeds the maximum allowed limit"));
    }

    @Test
    void testUnreadableFile() throws IOException {
        Path unreadableCsv = tempDir.resolve("unreadable.csv");
        Files.writeString(unreadableCsv, "content");
        
        // Attempt to make file unreadable. 
        // This may not work on Windows depending on user privileges, so we use Assumptions.
        Assumptions.assumeTrue(unreadableCsv.toFile().setReadable(false, false) && !Files.isReadable(unreadableCsv),
            "OS does not support making file unreadable in this test environment");
        
        InvalidFileException exception = assertThrows(InvalidFileException.class, () -> 
            validator.validate(unreadableCsv.toString())
        );
        assertTrue(exception.getMessage().contains("File is not readable"));
    }

    @Test
    void testValidFile() throws IOException {
        Path validCsv = tempDir.resolve("valid.csv");
        Files.writeString(validCsv, "id,firstName,lastName,salary,managerId\n1,Joe,Doe,60000,");
        
        assertDoesNotThrow(() -> validator.validate(validCsv.toString()));
    }
}
