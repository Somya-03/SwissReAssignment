package com.employee.hierarchy.validator;

import com.employee.hierarchy.exception.InvalidFileException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileValidator {

    // Default max size 10MB
    private static final long DEFAULT_MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024;
    private final long maxFileSizeBytes;

    public FileValidator() {
        this(DEFAULT_MAX_FILE_SIZE_BYTES);
    }

    public FileValidator(long maxFileSizeBytes) {
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    public void validate(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new InvalidFileException("File path cannot be null or empty");
        }

        Path path = Paths.get(filePath);

        validateExists(path);
        validateExtension(path);
        validateReadable(path);
        validateNotEmpty(path);
        validateFileSize(path);
    }

    private void validateExists(Path path) {
        if (!Files.exists(path)) {
            throw new InvalidFileException("File does not exist: " + path.toAbsolutePath());
        }
        if (!Files.isRegularFile(path)) {
            throw new InvalidFileException("Path is not a regular file: " + path.toAbsolutePath());
        }
    }

    private void validateExtension(Path path) {
        String fileName = path.getFileName().toString();
        if (!fileName.toLowerCase().endsWith(".csv")) {
            throw new InvalidFileException("File must have a .csv extension: " + fileName);
        }
    }

    private void validateReadable(Path path) {
        if (!Files.isReadable(path)) {
            throw new InvalidFileException("File is not readable: " + path.toAbsolutePath());
        }
    }

    private void validateNotEmpty(Path path) {
        try {
            if (Files.size(path) == 0) {
                throw new InvalidFileException("File is empty: " + path.toAbsolutePath());
            }
        } catch (IOException e) {
            throw new InvalidFileException("Could not determine file size: " + path.toAbsolutePath(), e);
        }
    }

    private void validateFileSize(Path path) {
        try {
            long size = Files.size(path);
            if (size > maxFileSizeBytes) {
                throw new InvalidFileException(String.format("File size (%d bytes) exceeds the maximum allowed limit of %d bytes.", size, maxFileSizeBytes));
            }
        } catch (IOException e) {
            throw new InvalidFileException("Could not determine file size: " + path.toAbsolutePath(), e);
        }
    }
}
