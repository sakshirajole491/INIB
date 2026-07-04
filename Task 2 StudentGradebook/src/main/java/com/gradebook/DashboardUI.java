package com.gradebook;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;

/**
 * DashboardUI constructs the Swing-based dashboard and wires actions to the
 * StudentManager.
 */
public class DashboardUI extends JFrame {
    private final StudentManager manager;

    private JTextField idField, nameField, javaField, pythonField, dbmsField, osField, cnField, searchField;
    private JButton addBtn, updateBtn, deleteBtn, generateBtn, clearBtn, sortBtn;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel, topperLabel, totalLabel;

    public DashboardUI(StudentManager manager) {
        this.manager = manager;
        initUI();
    }

    /**
     * Initialize UI components and layout.
     */
    private void initUI() {
        setTitle("Student Gradebook Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.setBackground(new Color(245, 247, 250));

        // Top panel with search and buttons
        JPanel top = new JPanel(new BorderLayout(8, 8));
        searchField = new JTextField();
        JButton searchBtn = new JButton("Search");
        JPanel searchPanel = new JPanel(new BorderLayout(4, 4));
        searchPanel.add(new JLabel("Search (ID or Name):"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.EAST);
        top.add(searchPanel, BorderLayout.CENTER);

        root.add(top, BorderLayout.NORTH);

        // Center split pane: left form, right table
        JSplitPane split = new JSplitPane();
        split.setResizeWeight(0.33);

        // Left form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(250, 250, 252));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int y = 0;
        form.add(new JLabel("Student ID:"), gbcWith(gbc, 0, y));
        idField = new JTextField();
        form.add(idField, gbcWith(gbc, 1, y++));
        form.add(new JLabel("Name:"), gbcWith(gbc, 0, y));
        nameField = new JTextField();
        form.add(nameField, gbcWith(gbc, 1, y++));
        form.add(new JLabel("Java:"), gbcWith(gbc, 0, y));
        javaField = new JTextField();
        form.add(javaField, gbcWith(gbc, 1, y++));
        form.add(new JLabel("Python:"), gbcWith(gbc, 0, y));
        pythonField = new JTextField();
        form.add(pythonField, gbcWith(gbc, 1, y++));
        form.add(new JLabel("DBMS:"), gbcWith(gbc, 0, y));
        dbmsField = new JTextField();
        form.add(dbmsField, gbcWith(gbc, 1, y++));
        form.add(new JLabel("OS:"), gbcWith(gbc, 0, y));
        osField = new JTextField();
        form.add(osField, gbcWith(gbc, 1, y++));
        form.add(new JLabel("CN:"), gbcWith(gbc, 0, y));
        cnField = new JTextField();
        form.add(cnField, gbcWith(gbc, 1, y++));

        addBtn = new JButton("Add");
        updateBtn = new JButton("Update");
        deleteBtn = new JButton("Delete");
        generateBtn = new JButton("Generate Report");
        clearBtn = new JButton("Clear");
        sortBtn = new JButton("Sort by %");

        JPanel btns = new JPanel(new GridLayout(3, 2, 6, 6));
        btns.add(addBtn);
        btns.add(updateBtn);
        btns.add(deleteBtn);
        btns.add(generateBtn);
        btns.add(clearBtn);
        btns.add(sortBtn);
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(btns, gbc);

        split.setLeftComponent(new JScrollPane(form));

        // Right table
        String[] cols = { "ID", "Name", "Java", "Python", "DBMS", "OS", "CN", "Total", "Average", "%", "Grade" };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        split.setRightComponent(new JScrollPane(table));

        root.add(split, BorderLayout.CENTER);

        // Bottom summary
        JPanel bottom = new JPanel(new GridLayout(1, 3));
        summaryLabel = new JLabel("Class Average: 0.00");
        topperLabel = new JLabel("Topper: -");
        totalLabel = new JLabel("Total Students: 0");
        bottom.add(summaryLabel);
        bottom.add(topperLabel);
        bottom.add(totalLabel);
        root.add(bottom, BorderLayout.SOUTH);

        add(root);

        // Hook actions
        addBtn.addActionListener(this::onAdd);
        updateBtn.addActionListener(this::onUpdate);
        deleteBtn.addActionListener(this::onDelete);
        clearBtn.addActionListener(e -> clearForm());
        generateBtn.addActionListener(this::onGenerateReport);
        sortBtn.addActionListener(e -> {
            manager.sortedByPercentageDesc().forEach(s -> {
            });
            refreshTable(manager.sortedByPercentageDesc());
        });
        searchBtn.addActionListener(e -> onSearch());

        refreshTable(manager.getAllStudents());
    }

    private GridBagConstraints gbcWith(GridBagConstraints gbc, int x, int y) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = gbc.insets;
        g.fill = gbc.fill;
        g.gridx = x;
        g.gridy = y;
        g.weightx = (x == 0 ? 0.0 : 1.0);
        g.gridwidth = 1;
        return g;
    }

    /**
     * Refresh the JTable from a list of students.
     */
    private void refreshTable(List<Student> list) {
        tableModel.setRowCount(0);
        for (Student s : list) {
            tableModel.addRow(new Object[] {
                    s.getId(), s.getName(), s.getJavaMarks(), s.getPythonMarks(), s.getDbmsMarks(), s.getOsMarks(),
                    s.getCnMarks(),
                    s.getTotal(), String.format("%.2f", s.getAverage()), String.format("%.2f", s.getPercentage()),
                    s.getGrade()
            });
        }
        updateSummary();
    }

    /**
     * Update summary labels: class average, topper and total count.
     */
    private void updateSummary() {
        summaryLabel.setText(String.format("Class Average: %.2f", manager.classAverage()));
        totalLabel.setText("Total Students: " + manager.totalStudents());
        manager.getTopper().ifPresentOrElse(
                s -> topperLabel
                        .setText("Topper: " + s.getName() + " (" + String.format("%.2f", s.getPercentage()) + "%)"),
                () -> topperLabel.setText("Topper: -"));
    }

    /**
     * Clear input form.
     */
    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        javaField.setText("");
        pythonField.setText("");
        dbmsField.setText("");
        osField.setText("");
        cnField.setText("");
    }

    /**
     * Event: Add new student with validation.
     */
    private void onAdd(ActionEvent e) {
        try {
            Student s = buildStudentFromForm();
            manager.addStudent(s);
            refreshTable(manager.getAllStudents());
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Event: Update selected student.
     */
    private void onUpdate(ActionEvent e) {
        try {
            Student s = buildStudentFromForm();
            manager.updateStudent(s);
            refreshTable(manager.getAllStudents());
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Event: Delete selected student by ID field.
     */
    private void onDelete(ActionEvent e) {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Student ID to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean removed = manager.deleteStudent(id);
        if (!removed)
            JOptionPane.showMessageDialog(this, "Student ID not found", "Info", JOptionPane.INFORMATION_MESSAGE);
        refreshTable(manager.getAllStudents());
        clearForm();
    }

    /**
     * Event: Generate report for selected student.
     */
    private void onGenerateReport(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student in the table to generate report.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        manager.getAllStudents().stream().filter(s -> s.getId().equals(id)).findFirst().ifPresent(s -> {
            try {
                File outDir = new File(System.getProperty("user.home"), "StudentReports");
                ReportGenerator.generateIndividualReport(s, outDir);
                JOptionPane.showMessageDialog(this, "Report exported to " + outDir.getAbsolutePath(), "Exported",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to generate report: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /**
     * Event: perform search using searchField and update table.
     */
    private void onSearch() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) {
            refreshTable(manager.getAllStudents());
            return;
        }
        refreshTable(manager.search(q));
    }

    /**
     * Build a Student object from the form fields with validation.
     */
    private Student buildStudentFromForm() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        if (id.isEmpty())
            throw new IllegalArgumentException("Student ID is required");
        if (name.isEmpty())
            throw new IllegalArgumentException("Student name is required");

        int java = parseMark(javaField.getText().trim(), "Java");
        int py = parseMark(pythonField.getText().trim(), "Python");
        int db = parseMark(dbmsField.getText().trim(), "DBMS");
        int os = parseMark(osField.getText().trim(), "OS");
        int cn = parseMark(cnField.getText().trim(), "CN");

        return new Student(id, name, java, py, db, os, cn);
    }

    private int parseMark(String text, String subject) {
        if (text.isEmpty())
            throw new IllegalArgumentException(subject + " marks are required");
        int v;
        try {
            v = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(subject + " must be an integer");
        }
        if (v < 0 || v > 100)
            throw new IllegalArgumentException(subject + " must be between 0 and 100");
        return v;
    }
}
