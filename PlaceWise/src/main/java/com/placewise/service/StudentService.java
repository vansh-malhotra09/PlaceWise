package com.placewise.service;

import com.placewise.dao.StudentDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.AuthorizationException;
import com.placewise.exception.ValidationException;
import com.placewise.model.Student;
import com.placewise.security.SessionManager;
import com.placewise.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing student profile lifecycle, profile completion metrics, and filtering.
 * Enforces role-based security so students cannot tamper with academic metrics.
 */
public class StudentService {

    private final StudentDAO studentDAO = new StudentDAO();
    private final MockDataStore mockStore = MockDataStore.getInstance();

    public Optional<Student> getStudentById(int id) {
        if (!SessionManager.getInstance().isAdmin() && SessionManager.getInstance().getCurrentStudentId() != id) {
            throw new AuthorizationException("Students can only view their own profile.");
        }
        if (DatabaseConnection.getInstance().isAvailable()) {
            return studentDAO.findById(id);
        }
        return Optional.ofNullable(mockStore.students.get(id));
    }

    public Optional<Student> getStudentByUserId(int userId) {
        if (!SessionManager.getInstance().isAdmin() && SessionManager.getInstance().getCurrentUserId() != userId) {
            throw new AuthorizationException("Students can only view their own profile.");
        }
        if (DatabaseConnection.getInstance().isAvailable()) {
            return studentDAO.findByUserId(userId);
        }
        return mockStore.students.values().stream()
                .filter(s -> s.getUserId() == userId)
                .findFirst();
    }

    /**
     * Updates profile. If invoked by a student, academic fields (CGPA, active backlogs,
     * registration number, branch, graduation year) are strictly immutable.
     */
    public boolean updateProfile(Student student) {
        if (student == null) return false;

        boolean isAdmin = SessionManager.getInstance().isAdmin();
        int currentStudentId = SessionManager.getInstance().getCurrentStudentId();

        if (!isAdmin) {
            if (currentStudentId <= 0 || student.getId() != currentStudentId) {
                throw new AuthorizationException("Unauthorized profile update attempt: session mismatch.");
            }

            Student existing = (DatabaseConnection.getInstance().isAvailable()
                    ? studentDAO.findById(student.getId()).orElse(null)
                    : mockStore.students.get(student.getId()));

            if (existing != null) {
                // Verify academic fields have not been tampered with
                boolean cgpaChanged = Math.abs(student.getCgpa() - existing.getCgpa()) > 0.001;
                boolean backlogsChanged = student.getActiveBacklogs() != existing.getActiveBacklogs();
                boolean branchChanged = !Objects.equals(student.getBranch(), existing.getBranch());
                boolean gradYearChanged = student.getGraduationYear() != existing.getGraduationYear();
                boolean regNoChanged = !Objects.equals(student.getRegistrationNumber(), existing.getRegistrationNumber());

                if (cgpaChanged || backlogsChanged || branchChanged || gradYearChanged || regNoChanged) {
                    throw new AuthorizationException("Students cannot modify academic metrics (CGPA, active backlogs, branch, graduation year, or registration number). Only administrators can modify academic records.");
                }

                validateStudentPersonalFields(student);

                // Preserve verified academic fields
                existing.setFullName(student.getFullName().trim());
                existing.setPhone(student.getPhone() != null ? student.getPhone().trim() : null);
                existing.setUniversity(student.getUniversity());
                existing.setTechnicalSkills(student.getTechnicalSkills());
                existing.setProjects(student.getProjects());
                existing.setCertifications(student.getCertifications());
                existing.calculateProfileCompletion();
                student = existing;
            } else {
                validateStudentPersonalFields(student);
            }
        } else {
            validateAdminStudentFields(student);
        }

        student.calculateProfileCompletion();

        if (DatabaseConnection.getInstance().isAvailable()) {
            return studentDAO.update(student);
        } else {
            mockStore.students.put(student.getId(), student);
            return true;
        }
    }

    /**
     * Updates student records including academic metrics. Administrator only.
     */
    public boolean adminUpdateStudent(Student student) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can update academic student records.");
        }
        if (student == null) return false;
        validateAdminStudentFields(student);
        student.calculateProfileCompletion();

        if (DatabaseConnection.getInstance().isAvailable()) {
            return studentDAO.update(student);
        } else {
            mockStore.students.put(student.getId(), student);
            return true;
        }
    }

    private void validateStudentPersonalFields(Student student) {
        ValidationUtil.requireNonBlank(student.getFullName(), "fullName", "Student full name cannot be empty.");
        if (ValidationUtil.isNonEmpty(student.getPhone()) && !ValidationUtil.isValidPhone(student.getPhone())) {
            throw new ValidationException("Phone number must be 10-15 digits (optional leading +).", "phone");
        }
    }

    private void validateAdminStudentFields(Student student) {
        validateStudentPersonalFields(student);
        ValidationUtil.requireNonBlank(student.getRegistrationNumber(), "registrationNumber", "Registration number is required.");
        ValidationUtil.requireNonBlank(student.getBranch(), "branch", "Engineering branch is required.");
        ValidationUtil.requireRange(student.getCgpa(), 0.0, 10.0, "cgpa", "CGPA must be between 0.0 and 10.0.");
        ValidationUtil.requireRange(student.getActiveBacklogs(), 0, 20, "activeBacklogs", "Active backlogs cannot be negative.");
        ValidationUtil.requireRange(student.getGraduationYear(), 2020, 2035, "graduationYear", "Graduation year must be between 2020 and 2035.");
    }

    public List<Student> getAllStudents() {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can view all registered student records.");
        }
        if (DatabaseConnection.getInstance().isAvailable()) {
            return studentDAO.findAll();
        }
        return new ArrayList<>(mockStore.students.values());
    }

    public List<Student> searchStudents(String keyword) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can search student records.");
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStudents();
        }
        String term = keyword.trim().toLowerCase();

        if (DatabaseConnection.getInstance().isAvailable()) {
            return studentDAO.search(term);
        }

        return mockStore.students.values().stream()
                .filter(s -> (s.getFullName() != null && s.getFullName().toLowerCase().contains(term)) ||
                        (s.getRegistrationNumber() != null && s.getRegistrationNumber().toLowerCase().contains(term)) ||
                        (s.getBranch() != null && s.getBranch().toLowerCase().contains(term)) ||
                        (s.getEmail() != null && s.getEmail().toLowerCase().contains(term)))
                .collect(Collectors.toList());
    }

    public List<Student> filterStudents(String branch, Double minCgpa, Integer maxBacklogs) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can filter student records.");
        }
        return getAllStudents().stream()
                .filter(s -> branch == null || branch.equalsIgnoreCase("ALL") || (s.getBranch() != null && s.getBranch().equalsIgnoreCase(branch)))
                .filter(s -> minCgpa == null || s.getCgpa() >= minCgpa)
                .filter(s -> maxBacklogs == null || s.getActiveBacklogs() <= maxBacklogs)
                .collect(Collectors.toList());
    }
}
