package com.placewise.util;

import com.opencsv.CSVWriter;
import com.placewise.exception.AuthorizationException;
import com.placewise.model.Student;
import com.placewise.security.SessionManager;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Utility class for exporting data to CSV files using OpenCSV.
 * Enforces administrator authorization before export.
 */
public final class CSVExporter {

    private CSVExporter() {
        // Utility class - prevent instantiation
    }

    /**
     * Exports a list of students to a CSV file. Requires administrator privileges.
     *
     * @param students the list of students to export
     * @param file     the target CSV file
     * @throws IOException if writing to the file fails
     */
    public static void exportStudents(List<Student> students, File file) throws IOException {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can export student data to CSV.");
        }
        try (CSVWriter writer = new CSVWriter(new FileWriter(file))) {
            // Header row
            String[] header = {"ID", "Name", "Email", "Phone", "Department", "CGPA",
                    "Backlogs", "Skills", "Status", "Graduation Year"};
            writer.writeNext(header);

            // Data rows
            for (Student student : students) {
                String[] row = {
                        String.valueOf(student.getId()),
                        student.getName() != null ? student.getName() : "",
                        student.getEmail() != null ? student.getEmail() : "",
                        student.getPhone() != null ? student.getPhone() : "",
                        student.getDepartment() != null ? student.getDepartment() : "",
                        String.valueOf(student.getCgpa()),
                        String.valueOf(student.getBacklogs()),
                        student.getSkills() != null ? student.getSkills() : "",
                        student.getStatus() != null ? student.getStatus() : "",
                        String.valueOf(student.getGraduationYear())
                };
                writer.writeNext(row);
            }
        }
    }

    /**
     * Exports generic data rows to a CSV file with a given header.
     *
     * @param header the header row
     * @param rows   the data rows
     * @param file   the target CSV file
     * @throws IOException if writing to the file fails
     */
    public static void exportData(String[] header, List<String[]> rows, File file) throws IOException {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can export system data to CSV.");
        }
        try (CSVWriter writer = new CSVWriter(new FileWriter(file))) {
            writer.writeNext(header);
            for (String[] row : rows) {
                writer.writeNext(row);
            }
        }
    }

    /**
     * Shows a file chooser dialog for saving a CSV file and returns the selected file.
     *
     * @param parent          the parent component for the dialog
     * @param suggestedName   the suggested file name (e.g., "students_export")
     * @return the selected file, or null if the user cancelled
     */
    public static File showSaveDialog(Component parent, String suggestedName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export to CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        fileChooser.setSelectedFile(new File(suggestedName + ".csv"));

        int result = fileChooser.showSaveDialog(parent);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            // Ensure .csv extension
            if (!selectedFile.getName().toLowerCase().endsWith(".csv")) {
                selectedFile = new File(selectedFile.getAbsolutePath() + ".csv");
            }
            return selectedFile;
        }
        return null;
    }

    /**
     * Convenience method: shows file chooser, exports students, and shows result dialog.
     *
     * @param parent   the parent component
     * @param students the list of students to export
     */
    public static void exportStudentsWithDialog(Component parent, List<Student> students) {
        File file = showSaveDialog(parent, "students_export");
        if (file == null) return;

        try {
            exportStudents(students, file);
            UIUtil.showSuccess(parent, "Exported " + students.size() + " students to:\n"
                    + file.getAbsolutePath(), "Export Successful");
        } catch (IOException e) {
            UIUtil.showError(parent, "Failed to export: " + e.getMessage(), "Export Error");
        }
    }

    /**
     * Convenience method: shows file chooser, exports generic data, and shows result dialog.
     *
     * @param parent       the parent component
     * @param header       the header row
     * @param rows         the data rows
     * @param fileName     the suggested file name
     * @param entityName   the name of the exported entity for dialog messages
     */
    public static void exportDataWithDialog(Component parent, String[] header,
                                            List<String[]> rows, String fileName,
                                            String entityName) {
        File file = showSaveDialog(parent, fileName);
        if (file == null) return;

        try {
            exportData(header, rows, file);
            UIUtil.showSuccess(parent, "Exported " + rows.size() + " " + entityName + " to:\n"
                    + file.getAbsolutePath(), "Export Successful");
        } catch (IOException e) {
            UIUtil.showError(parent, "Failed to export: " + e.getMessage(), "Export Error");
        }
    }
}
