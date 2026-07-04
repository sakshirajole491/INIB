package com.gradebook;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Generates textual reports for students and class summaries.
 */
public class ReportGenerator {

    /**
     * Generate individual report for a student into the given directory.
     * Returns the path to the generated file.
     */
    public static Path generateIndividualReport(Student s, File outputDir) throws IOException {
        if (!outputDir.exists())
            outputDir.mkdirs();
        String fileName = String.format("report_%s_%s.txt", s.getId(), timestamp());
        File out = new File(outputDir, fileName);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(out))) {
            bw.write("Student Report Card\n");
            bw.write("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "\n\n");
            bw.write(String.format("ID: %s\n", s.getId()));
            bw.write(String.format("Name: %s\n\n", s.getName()));
            bw.write(String.format("Java: %d\n", s.getJavaMarks()));
            bw.write(String.format("Python: %d\n", s.getPythonMarks()));
            bw.write(String.format("DBMS: %d\n", s.getDbmsMarks()));
            bw.write(String.format("OS: %d\n", s.getOsMarks()));
            bw.write(String.format("CN: %d\n\n", s.getCnMarks()));
            bw.write(String.format("Total: %d\n", s.getTotal()));
            bw.write(String.format("Average: %.2f\n", s.getAverage()));
            bw.write(String.format("Percentage: %.2f\n", s.getPercentage()));
            bw.write(String.format("Grade: %s\n", s.getGrade()));
        }
        return out.toPath();
    }

    private static String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}
