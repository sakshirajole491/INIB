package com.gradebook;

/**
 * Provides static helper methods to calculate totals, averages, percentages and
 * grades.
 */
public class GradeCalculator {

    /**
     * Calculate the total marks across subjects.
     */
    public static int calculateTotal(int... marks) {
        int sum = 0;
        for (int m : marks)
            sum += m;
        return sum;
    }

    /**
     * Calculate average given sum and count.
     */
    public static double calculateAverage(int total, int count) {
        if (count == 0)
            return 0;
        return (double) total / count;
    }

    /**
     * Convert total to percentage assuming each subject is out of 100.
     */
    public static double calculatePercentage(int total, int subjectCount) {
        if (subjectCount == 0)
            return 0;
        return ((double) total / (subjectCount * 100)) * 100.0;
    }

    /**
     * Determine grade based on percentage using the specified rules.
     */
    public static String determineGrade(double percentage) {
        if (percentage >= 90)
            return "A+";
        if (percentage >= 80)
            return "A";
        if (percentage >= 70)
            return "B";
        if (percentage >= 60)
            return "C";
        if (percentage >= 50)
            return "D";
        return "Fail";
    }
}
