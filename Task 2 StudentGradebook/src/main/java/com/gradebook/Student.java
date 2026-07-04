package com.gradebook;

/**
 * Represents a student with marks in multiple subjects and computed results.
 */
public class Student {
    private String id;
    private String name;
    private int javaMarks;
    private int pythonMarks;
    private int dbmsMarks;
    private int osMarks;
    private int cnMarks;

    // Computed fields
    private int total;
    private double average;
    private double percentage;
    private String grade;

    public Student(String id, String name, int javaMarks, int pythonMarks, int dbmsMarks, int osMarks, int cnMarks) {
        this.id = id;
        this.name = name;
        this.javaMarks = javaMarks;
        this.pythonMarks = pythonMarks;
        this.dbmsMarks = dbmsMarks;
        this.osMarks = osMarks;
        this.cnMarks = cnMarks;
        recalculate();
    }

    /**
     * Recalculate total, average, percentage and grade using GradeCalculator.
     */
    public void recalculate() {
        this.total = GradeCalculator.calculateTotal(javaMarks, pythonMarks, dbmsMarks, osMarks, cnMarks);
        this.average = GradeCalculator.calculateAverage(total, 5);
        this.percentage = GradeCalculator.calculatePercentage(total, 5);
        this.grade = GradeCalculator.determineGrade(percentage);
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getJavaMarks() {
        return javaMarks;
    }

    public void setJavaMarks(int javaMarks) {
        this.javaMarks = javaMarks;
        recalculate();
    }

    public int getPythonMarks() {
        return pythonMarks;
    }

    public void setPythonMarks(int pythonMarks) {
        this.pythonMarks = pythonMarks;
        recalculate();
    }

    public int getDbmsMarks() {
        return dbmsMarks;
    }

    public void setDbmsMarks(int dbmsMarks) {
        this.dbmsMarks = dbmsMarks;
        recalculate();
    }

    public int getOsMarks() {
        return osMarks;
    }

    public void setOsMarks(int osMarks) {
        this.osMarks = osMarks;
        recalculate();
    }

    public int getCnMarks() {
        return cnMarks;
    }

    public void setCnMarks(int cnMarks) {
        this.cnMarks = cnMarks;
        recalculate();
    }

    public int getTotal() {
        return total;
    }

    public double getAverage() {
        return average;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getGrade() {
        return grade;
    }
}
