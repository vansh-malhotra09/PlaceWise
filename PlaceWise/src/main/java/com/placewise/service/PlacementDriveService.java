package com.placewise.service;

import com.placewise.dao.PlacementDriveDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.AuthorizationException;
import com.placewise.exception.ValidationException;
import com.placewise.model.PlacementDrive;
import com.placewise.security.SessionManager;
import com.placewise.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing placement drives, job openings, criteria, and multi-parameter filters.
 */
public class PlacementDriveService {

    private final PlacementDriveDAO driveDAO = new PlacementDriveDAO();
    private final MockDataStore mockStore = MockDataStore.getInstance();

    public List<PlacementDrive> getAllDrives() {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return driveDAO.findAll();
        }
        return new ArrayList<>(mockStore.drives.values());
    }

    public List<PlacementDrive> getActiveDrives() {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return driveDAO.findActive();
        }
        return mockStore.drives.values().stream()
                .filter(PlacementDrive::isActive)
                .collect(Collectors.toList());
    }

    public Optional<PlacementDrive> getDriveById(int id) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return driveDAO.findById(id);
        }
        return Optional.ofNullable(mockStore.drives.get(id));
    }

    public int saveDrive(PlacementDrive drive) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can create or update placement drives.");
        }
        if (drive == null) {
            throw new ValidationException("Placement drive cannot be null.", "drive");
        }
        ValidationUtil.requireNonBlank(drive.getJobRole(), "jobRole", "Job role cannot be blank.");
        if (drive.getPackageLpa() <= 0.0 || drive.getPackageLpa() > 500.0) {
            throw new ValidationException("Package (LPA) must be greater than 0.", "packageLpa");
        }
        ValidationUtil.requireRange(drive.getMinCgpa(), 0.0, 10.0, "minCgpa", "Minimum CGPA must be between 0.0 and 10.0.");
        ValidationUtil.requireRange(drive.getMaxBacklogs(), 0, 20, "maxBacklogs", "Maximum backlogs cannot be negative.");
        ValidationUtil.requireNonBlank(drive.getEligibleBranches(), "eligibleBranches", "At least one eligible branch must be specified.");
        ValidationUtil.requireRange(drive.getAtsMinScore(), 0, 100, "atsMinScore", "Minimum ATS score must be between 0 and 100.");

        if (DatabaseConnection.getInstance().isAvailable()) {
            if (drive.getId() > 0) {
                driveDAO.update(drive);
                return drive.getId();
            } else {
                return driveDAO.create(drive);
            }
        } else {
            if (drive.getId() <= 0) {
                drive.setId(mockStore.nextDriveId());
            }
            mockStore.drives.put(drive.getId(), drive);
            return drive.getId();
        }
    }

    public List<PlacementDrive> filterDrives(String searchKeyword, String branch, Double minPackageLpa, Double maxCgpaAllowed) {
        return getActiveDrives().stream()
                .filter(d -> {
                    if (searchKeyword == null || searchKeyword.trim().isEmpty()) return true;
                    String kw = searchKeyword.trim().toLowerCase();
                    boolean roleMatch = d.getJobRole() != null && d.getJobRole().toLowerCase().contains(kw);
                    boolean compMatch = d.getCompanyName() != null && d.getCompanyName().toLowerCase().contains(kw);
                    boolean locMatch = d.getJobLocation() != null && d.getJobLocation().toLowerCase().contains(kw);
                    return roleMatch || compMatch || locMatch;
                })
                .filter(d -> {
                    if (branch == null || branch.equalsIgnoreCase("ALL") || branch.trim().isEmpty()) return true;
                    if (d.getEligibleBranches() == null) return true;
                    String[] branches = d.getEligibleBranches().split(",");
                    return Arrays.stream(branches)
                            .map(String::trim)
                            .anyMatch(b -> b.equalsIgnoreCase("ALL") || b.equalsIgnoreCase(branch.trim()));
                })
                .filter(d -> {
                    if (minPackageLpa == null || minPackageLpa <= 0) return true;
                    return d.getPackageLpa() >= minPackageLpa;
                })
                .filter(d -> {
                    if (maxCgpaAllowed == null) return true;
                    return d.getMinCgpa() <= maxCgpaAllowed;
                })
                .collect(Collectors.toList());
    }
}