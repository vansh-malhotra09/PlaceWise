package com.placewise.service;

import com.placewise.ats.ATSScoringEngine;
import com.placewise.ats.ResumeCoach;
import com.placewise.dao.ATSResultDAO;
import com.placewise.dao.AdminSettingsDAO;
import com.placewise.dao.ResumeSuggestionDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.ATSAnalysisException;
import com.placewise.exception.AuthorizationException;
import com.placewise.model.*;
import com.placewise.security.SessionManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service orchestrating ATS resume scoring, keyword extraction, suggestion generation,
 * and historical score progress tracking.
 */
public class ATSService {

    private final ATSScoringEngine scoringEngine = new ATSScoringEngine();
    private final ResumeCoach resumeCoach = new ResumeCoach();
    private final ATSResultDAO atsResultDAO = new ATSResultDAO();
    private final ResumeSuggestionDAO suggestionDAO = new ResumeSuggestionDAO();
    private final AdminSettingsDAO settingsDAO = new AdminSettingsDAO();
    private final MockDataStore mockStore = MockDataStore.getInstance();

    public int getConfiguredBorderline() {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return settingsDAO.getIntValue("ats.default.borderline", 70);
        }
        return Integer.parseInt(mockStore.adminSettings.getOrDefault("ats.default.borderline", "70"));
    }

    public void setConfiguredBorderline(int borderline) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can configure ATS thresholds.");
        }
        if (DatabaseConnection.getInstance().isAvailable()) {
            settingsDAO.updateValue("ats.default.borderline", String.valueOf(borderline), 1);
        } else {
            mockStore.adminSettings.put("ats.default.borderline", String.valueOf(borderline));
        }
    }

    public ATSResult analyze(Resume resume, PlacementDrive drive, int studentId) throws ATSAnalysisException {
        if (resume == null || resume.getExtractedText() == null) {
            throw new ATSAnalysisException("Cannot perform ATS analysis: Resume text is missing.");
        }
        if (drive == null) {
            throw new ATSAnalysisException("Cannot perform ATS analysis: Target placement drive is unspecified.");
        }

        // Determine effective borderline: drive specific or global
        int borderline = drive.getAtsMinScore() > 0 ? drive.getAtsMinScore() : getConfiguredBorderline();

        // 1. Run ATS Scoring Engine
        ATSResult result = scoringEngine.analyzeResume(resume.getExtractedText(), drive, studentId, resume.getId(), borderline);

        // 2. Persist Result
        if (DatabaseConnection.getInstance().isAvailable()) {
            int atsId = atsResultDAO.create(result);
            result.setId(atsId);

            // Save breakdowns
            List<ATSScoreBreakdown> breakdowns = scoringEngine.generateBreakdowns(result);
            atsResultDAO.saveBreakdowns(atsId, breakdowns);

            // Generate and save suggestions
            List<ResumeSuggestion> suggestions = resumeCoach.generateSuggestions(resume.getExtractedText(), drive, result, studentId);
            suggestionDAO.createBatch(atsId, studentId, suggestions);
        } else {
            int atsId = mockStore.nextAtsId();
            result.setId(atsId);
            mockStore.atsResults.put(atsId, result);

            // Save in-memory suggestions
            List<ResumeSuggestion> suggestions = resumeCoach.generateSuggestions(resume.getExtractedText(), drive, result, studentId);
            for (ResumeSuggestion s : suggestions) {
                int sId = mockStore.nextSuggId();
                s.setId(sId);
                mockStore.suggestions.put(sId, s);
            }
        }

        return result;
    }

    public Optional<ATSResult> getLatestResult(int studentId, int driveId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return atsResultDAO.findLatestByStudentAndDrive(studentId, driveId);
        }
        return mockStore.atsResults.values().stream()
                .filter(ar -> ar.getStudentId() == studentId && ar.getDriveId() == driveId)
                .sorted((a, b) -> Integer.compare(b.getId(), a.getId()))
                .findFirst();
    }

    public List<ATSResult> getStudentHistory(int studentId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return atsResultDAO.findByStudent(studentId);
        }
        return mockStore.atsResults.values().stream()
                .filter(ar -> ar.getStudentId() == studentId)
                .sorted((a, b) -> b.getAnalyzedAt().compareTo(a.getAnalyzedAt()))
                .collect(Collectors.toList());
    }

    public List<ResumeSuggestion> getSuggestions(int atsResultId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return suggestionDAO.findByATSResult(atsResultId);
        }
        return mockStore.suggestions.values().stream()
                .filter(s -> s.getAtsResultId() == atsResultId)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves resume recommendations for a student across their ATS screening history,
     * prioritizing the most recent screening that produced suggestions.
     */
    public List<ResumeSuggestion> getStudentSuggestions(int studentId) {
        List<ATSResult> history = getStudentHistory(studentId);
        if (history.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        for (ATSResult ar : history) {
            List<ResumeSuggestion> list = getSuggestions(ar.getId());
            if (list != null && !list.isEmpty()) {
                return list;
            }
        }
        return java.util.Collections.emptyList();
    }

    public void markSuggestionCompleted(int suggestionId, boolean completed) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            suggestionDAO.markCompleted(suggestionId, completed);
        } else {
            ResumeSuggestion s = mockStore.suggestions.get(suggestionId);
            if (s != null) {
                s.setCompleted(completed);
                s.setCompletedAt(completed ? LocalDateTime.now() : null);
            }
        }
    }
}
