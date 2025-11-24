package com.Lamicons.AuthAmsService.util;

import com.Lamicons.AuthAmsService.dto.response.CsvUploadResponse.StudentCreationResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for CSV file parsing and validation.
 * Handles CSV upload for student onboarding.
 */
@Component
@Slf4j
public class CsvParserUtil {

    private static final String[] EXPECTED_HEADERS = {
        "Serial Number", "Student Name", "University ID", "Email"
    };

    /**
     * CSV record representation for student data.
     */
    public record CsvStudentRecord(
            Integer serialNumber,
            String name,
            String universityId,
            String email,
            List<String> validationErrors
    ) {
        public boolean isValid() {
            return validationErrors.isEmpty();
        }
    }

    /**
     * Parse CSV file and extract student records.
     */
    public List<CsvStudentRecord> parseCsvFile(MultipartFile file) throws IOException {
        List<CsvStudentRecord> records = new ArrayList<>();
        
        if (file.isEmpty()) {
            throw new IllegalArgumentException("CSV file is empty");
        }

        if (!isValidCsvFile(file)) {
            throw new IllegalArgumentException("Invalid file format. Please upload a CSV file.");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalArgumentException("CSV file is empty or has no headers");
            }

            List<String> headers = parseCSVLine(headerLine);
            validateHeaders(headers);

            String line;
            int lineNumber = 2; // Start from line 2 (after header)
            while ((line = reader.readLine()) != null && records.size() < 1000) {
                if (line.trim().isEmpty()) {
                    continue; // Skip empty lines
                }
                
                List<String> values = parseCSVLine(line);
                CsvStudentRecord studentRecord = parseRecord(values, lineNumber);
                records.add(studentRecord);
                lineNumber++;
            }
            
            if (records.size() >= 1000) {
                log.warn("CSV file contains more than 1000 records. Processing first 1000 only.");
            }
        }

        log.info("Parsed {} records from CSV file", records.size());
        return records;
    }

    /**
     * Simple CSV line parser that handles quoted fields.
     */
    private List<String> parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ',' && !inQuotes) {
                fields.add(field.toString().trim());
                field = new StringBuilder();
            } else {
                field.append(ch);
            }
        }
        
        fields.add(field.toString().trim());
        return fields;
    }

    /**
     * Validate CSV file format.
     */
    private boolean isValidCsvFile(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return filename != null && filename.toLowerCase().endsWith(".csv");
    }

    /**
     * Validate CSV headers.
     */
    private void validateHeaders(List<String> headers) {
        for (String expectedHeader : EXPECTED_HEADERS) {
            boolean found = headers.stream()
                    .anyMatch(h -> h.trim().equalsIgnoreCase(expectedHeader));
            if (!found) {
                throw new IllegalArgumentException(
                    "Missing required header: " + expectedHeader + 
                    ". Expected headers: " + String.join(", ", EXPECTED_HEADERS)
                );
            }
        }
    }

    /**
     * Parse individual CSV record and validate.
     */
    private CsvStudentRecord parseRecord(List<String> values, int lineNumber) {
        List<String> validationErrors = new ArrayList<>();
        
        if (values.size() < 4) {
            validationErrors.add("Insufficient columns in line " + lineNumber);
            return new CsvStudentRecord(null, null, null, null, validationErrors);
        }

        // Parse serial number
        Integer serialNumber = null;
        String serialStr = values.get(0);
        if (serialStr == null || serialStr.trim().isEmpty()) {
            validationErrors.add("Serial Number is required");
        } else {
            try {
                serialNumber = Integer.parseInt(serialStr.trim());
                if (serialNumber <= 0) {
                    validationErrors.add("Serial Number must be positive");
                }
            } catch (NumberFormatException e) {
                validationErrors.add("Serial Number must be a valid number");
            }
        }

        // Parse and validate name
        String name = values.get(1);
        if (name == null || name.trim().isEmpty()) {
            validationErrors.add("Student Name is required");
        } else {
            name = name.trim();
            if (name.length() > 100) {
                validationErrors.add("Student Name should not exceed 100 characters");
            }
        }

        // Parse and validate university ID
        String universityId = values.get(2);
        if (universityId == null || universityId.trim().isEmpty()) {
            validationErrors.add("University ID is required");
        } else {
            universityId = universityId.trim();
            if (universityId.length() > 50) {
                validationErrors.add("University ID should not exceed 50 characters");
            }
        }

        // Parse and validate email
        String email = values.get(3);
        if (email == null || email.trim().isEmpty()) {
            validationErrors.add("Email is required");
        } else {
            email = email.trim().toLowerCase();
            if (!isValidEmail(email)) {
                validationErrors.add("Email format is invalid");
            }
            if (email.length() > 100) {
                validationErrors.add("Email should not exceed 100 characters");
            }
        }

        return new CsvStudentRecord(serialNumber, name, universityId, email, validationErrors);
    }

    /**
     * Simple email validation.
     */
    private boolean isValidEmail(String email) {
        return email != null && 
               email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Convert CSV records to creation results format.
     */
    public List<StudentCreationResult> convertToResults(List<CsvStudentRecord> records) {
        return records.stream()
                .map(record -> new StudentCreationResult(
                    record.serialNumber() != null ? record.serialNumber() : 0,
                    record.name(),
                    record.universityId(),
                    record.email(),
                    record.isValid(),
                    record.isValid() ? null : String.join("; ", record.validationErrors())
                ))
                .toList();
    }
}