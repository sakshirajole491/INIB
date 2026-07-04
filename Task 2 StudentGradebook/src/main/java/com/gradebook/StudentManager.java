package com.gradebook;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages the collection of students in-memory using an ArrayList.
 */
public class StudentManager {
    private final List<Student> students = new ArrayList<>();

    /**
     * Add a student, preventing duplicate IDs.
     * 
     * @throws IllegalArgumentException on duplicate ID
     */
    public void addStudent(Student s) {
        if (existsById(s.getId()))
            throw new IllegalArgumentException("Duplicate Student ID");
        students.add(s);
    }

    /**
     * Update student by ID. If not found, throws IllegalArgumentException.
     */
    public void updateStudent(Student s) {
        Optional<Student> opt = students.stream().filter(x -> x.getId().equals(s.getId())).findFirst();
        if (!opt.isPresent())
            throw new IllegalArgumentException("Student not found");
        Student existing = opt.get();
        existing.setName(s.getName());
        existing.setJavaMarks(s.getJavaMarks());
        existing.setPythonMarks(s.getPythonMarks());
        existing.setDbmsMarks(s.getDbmsMarks());
        existing.setOsMarks(s.getOsMarks());
        existing.setCnMarks(s.getCnMarks());
    }

    /**
     * Delete student by ID. Returns true if removed.
     */
    public boolean deleteStudent(String id) {
        return students.removeIf(s -> s.getId().equals(id));
    }

    /**
     * Search students by ID (exact) or name (contains, case-insensitive).
     */
    public List<Student> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return students.stream()
                .filter(s -> s.getId().equalsIgnoreCase(q) || s.getName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    /**
     * Return all students.
     */
    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    private boolean existsById(String id) {
        return students.stream().anyMatch(s -> s.getId().equals(id));
    }

    /**
     * Sort students by percentage descending.
     */
    public List<Student> sortedByPercentageDesc() {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::getPercentage).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get the top performer (highest percentage) if present.
     */
    public Optional<Student> getTopper() {
        return students.stream().max(Comparator.comparingDouble(Student::getPercentage));
    }

    /**
     * Compute class average percentage.
     */
    public double classAverage() {
        if (students.isEmpty())
            return 0.0;
        return students.stream().mapToDouble(Student::getPercentage).average().orElse(0.0);
    }

    /**
     * Return pass/fail summary as [passed, failed].
     */
    public int[] passFailSummary() {
        int passed = (int) students.stream().filter(s -> !s.getGrade().equalsIgnoreCase("Fail")).count();
        int failed = students.size() - passed;
        return new int[] { passed, failed };
    }

    /**
     * Total number of students.
     */
    public int totalStudents() {
        return students.size();
    }
}
