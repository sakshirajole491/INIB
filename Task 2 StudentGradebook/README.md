Student Gradebook Management System
=================================

Project: Java Swing desktop application for managing student marks, calculating grades, and generating reports.

Structure (save files under the project folder `StudentGradebook`):
- src/main/java/com/gradebook/Main.java
- src/main/java/com/gradebook/Student.java
- src/main/java/com/gradebook/GradeCalculator.java
- src/main/java/com/gradebook/StudentManager.java
- src/main/java/com/gradebook/ReportGenerator.java
- src/main/java/com/gradebook/DashboardUI.java
- pom.xml

How to run in IntelliJ IDEA:
1. Open IntelliJ → Open and select the `StudentGradebook` folder.
2. Import as Maven project if prompted.
3. Run `com.gradebook.Main`.

Exported reports are written to `~/StudentReports` by default.

UI Mockup Description (screenshots expected):
- Dashboard window with a left-side form for inputting `Student ID`, `Name`, and marks fields (Java, Python, DBMS, OS, CN).
- Action buttons below the form: `Add`, `Update`, `Delete`, `Generate Report`, `Clear`, `Sort by %`.
- Right-side: a `JTable` listing students columns: ID, Name, Java, Python, DBMS, OS, CN, Total, Average, %, Grade.
- Top: a search box to filter students by ID or name.
- Bottom: three summary labels showing `Class Average`, `Topper`, and `Total Students`.
