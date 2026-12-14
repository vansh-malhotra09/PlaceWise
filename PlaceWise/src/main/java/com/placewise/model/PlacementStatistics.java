package com.placewise.model;

/**
 * Data-transfer object that aggregates placement statistics for dashboard display.
 * This is NOT a database entity — it is populated from aggregate queries.
 */
public class PlacementStatistics {

    private int totalStudents;
    private int totalCompanies;
    private int activeDrives;
    private int totalApplications;
    private int eligibleStudents;
    private int studentsPlaced;
    private double placementPercentage;
    private double averagePackage;
    private double highestPackage;
    private double averageAtsScore;

    // ── Constructors ──────────────────────────────────────────────────

    public PlacementStatistics() {
    }

    public PlacementStatistics(int totalStudents, int totalCompanies, int activeDrives,
                               int totalApplications, int eligibleStudents, int studentsPlaced,
                               double placementPercentage, double averagePackage,
                               double highestPackage, double averageAtsScore) {
        this.totalStudents = totalStudents;
        this.totalCompanies = totalCompanies;
        this.activeDrives = activeDrives;
        this.totalApplications = totalApplications;
        this.eligibleStudents = eligibleStudents;
        this.studentsPlaced = studentsPlaced;
        this.placementPercentage = placementPercentage;
        this.averagePackage = averagePackage;
        this.highestPackage = highestPackage;
        this.averageAtsScore = averageAtsScore;
    }

    // ── Getters & Setters ─────────────────────────────────────────────

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public int getTotalCompanies() {
        return totalCompanies;
    }

    public void setTotalCompanies(int totalCompanies) {
        this.totalCompanies = totalCompanies;
    }

    public int getActiveDrives() {
        return activeDrives;
    }

    public void setActiveDrives(int activeDrives) {
        this.activeDrives = activeDrives;
    }

    public int getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(int totalApplications) {
        this.totalApplications = totalApplications;
    }

    public int getEligibleStudents() {
        return eligibleStudents;
    }

    public void setEligibleStudents(int eligibleStudents) {
        this.eligibleStudents = eligibleStudents;
    }

    public int getStudentsPlaced() {
        return studentsPlaced;
    }

    public void setStudentsPlaced(int studentsPlaced) {
        this.studentsPlaced = studentsPlaced;
    }

    public double getPlacementPercentage() {
        return placementPercentage;
    }

    public void setPlacementPercentage(double placementPercentage) {
        this.placementPercentage = placementPercentage;
    }

    public double getAveragePackage() {
        return averagePackage;
    }

    public void setAveragePackage(double averagePackage) {
        this.averagePackage = averagePackage;
    }

    public double getHighestPackage() {
        return highestPackage;
    }

    public void setHighestPackage(double highestPackage) {
        this.highestPackage = highestPackage;
    }

    public double getAverageAtsScore() {
        return averageAtsScore;
    }

    public void setAverageAtsScore(double averageAtsScore) {
        this.averageAtsScore = averageAtsScore;
    }

    // ── Object Overrides ──────────────────────────────────────────────

    @Override
    public String toString() {
        return "PlacementStatistics{" +
                "totalStudents=" + totalStudents +
                ", totalCompanies=" + totalCompanies +
                ", activeDrives=" + activeDrives +
                ", totalApplications=" + totalApplications +
                ", studentsPlaced=" + studentsPlaced +
                ", placementPercentage=" + String.format("%.1f", placementPercentage) + "%" +
                ", averagePackage=" + String.format("%.2f", averagePackage) + " LPA" +
                ", highestPackage=" + String.format("%.2f", highestPackage) + " LPA" +
                ", averageAtsScore=" + String.format("%.1f", averageAtsScore) +
                '}';
    }
}
