package com.placewise.view;

import com.placewise.analytics.ChartGenerator;
import com.placewise.ats.EligibilityChecker;
import com.placewise.config.AppConfig;
import com.placewise.model.*;
import com.placewise.security.SessionManager;
import com.placewise.service.*;
import com.placewise.util.DateUtil;
import com.placewise.util.FileUtil;
import com.placewise.util.ThemeManager;
import com.placewise.util.UIUtil;
import com.placewise.view.components.CircularScoreIndicator;
import com.placewise.view.components.MetricCard;
import com.placewise.view.components.SidebarButton;
import com.placewise.view.components.StatusBadge;
import org.jfree.chart.ChartPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/**
 * Complete Student Dashboard View with 10 functional navigation sections.
 * Clean layout, theme-aware palette, read-only academic fields, and robust error handling.
 */
public class StudentDashboardView extends JPanel {

    private final MainFrame mainFrame;
    private final StudentService studentService = new StudentService();
    private final PlacementDriveService driveService = new PlacementDriveService();
    private final ResumeService resumeService = new ResumeService();
    private final ATSService atsService = new ATSService();
    private final EligibilityService eligibilityService = new EligibilityService();
    private final ApplicationService applicationService = new ApplicationService();
    private final NotificationService notificationService = new NotificationService();
    private final AuthService authService = new AuthService();

    private CardLayout contentCardLayout;
    private JPanel contentCardsPanel;
    private List<SidebarButton> navButtons = new ArrayList<>();

    // Header labels
    private JLabel studentNameLabel;
    private JLabel studentSubLabel;

    // Dynamic containers for live refresh
    private JPanel coachChecklistContainer;
    private JPanel coachRightCard;
    private JPanel notificationsListContainer;
    private DefaultTableModel applicationsTableModel;

    public StudentDashboardView(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(ThemeManager.getInstance().contentBg());

        // Left Navigation Sidebar
        add(createSidebar(), BorderLayout.WEST);

        // Center Content Area
        contentCardLayout = new CardLayout();
        contentCardsPanel = new JPanel(contentCardLayout);
        contentCardsPanel.setBackground(ThemeManager.getInstance().contentBg());

        // Build all 10 content pages
        contentCardsPanel.add(createOverviewPanel(), "OVERVIEW");
        contentCardsPanel.add(createProfilePanel(), "PROFILE");
        contentCardsPanel.add(createResumeUploadPanel(), "RESUME_UPLOAD");
        contentCardsPanel.add(createATSAnalyzerPanel(), "ATS_ANALYZER");
        contentCardsPanel.add(createResumeCoachPanel(), "RESUME_COACH");
        contentCardsPanel.add(createExploreCompaniesPanel(), "EXPLORE_COMPANIES");
        contentCardsPanel.add(createEligibleCompaniesPanel(), "ELIGIBLE_COMPANIES");
        contentCardsPanel.add(createMyApplicationsPanel(), "APPLICATIONS");
        contentCardsPanel.add(createNotificationsPanel(), "NOTIFICATIONS");
        contentCardsPanel.add(createSettingsPanel(), "SETTINGS");

        add(contentCardsPanel, BorderLayout.CENTER);

        // Default to Overview
        switchSection("OVERVIEW", 0);
    }

    private Student getStudent() {
        Student s = SessionManager.getInstance().getCurrentStudent();
        if (s == null) {
            s = new Student();
            s.setId(1);
            s.setFullName("Aman Sharma");
            s.setBranch("CSE");
            s.setCgpa(8.85);
            s.setGraduationYear(AppConfig.CURRENT_GRAD_YEAR);
            s.setActiveBacklogs(0);
        }
        return s;
    }

    private void handleLogout() {
        authService.logout();
        mainFrame.showLogin();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 720));
        sidebar.setBackground(ThemeManager.getInstance().sidebarBg());

        // Brand Header with PlaceWise Logo Emblem
        sidebar.add(UIUtil.createSidebarBrandPanel("Student Portal"), BorderLayout.NORTH);

        // Navigation Items
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] navItems = {
                "1. Overview",
                "2. My Profile",
                "3. Resume Upload",
                "4. ATS Analyzer",
                "5. Resume Coach",
                "6. Explore Companies",
                "7. Eligible Companies",
                "8. My Applications",
                "9. Notifications",
                "10. Settings"
        };

        String[] cardKeys = {
                "OVERVIEW", "PROFILE", "RESUME_UPLOAD", "ATS_ANALYZER",
                "RESUME_COACH", "EXPLORE_COMPANIES", "ELIGIBLE_COMPANIES",
                "APPLICATIONS", "NOTIFICATIONS", "SETTINGS"
        };

        for (int i = 0; i < navItems.length; i++) {
            final int index = i;
            final String key = cardKeys[i];
            SidebarButton btn = new SidebarButton(navItems[i]);
            btn.setMaximumSize(new Dimension(220, 38));
            btn.addActionListener(e -> switchSection(key, index));
            navButtons.add(btn);
            navList.add(btn);
            navList.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        // Prominent 11th navigation item for instant account switching/logout
        navList.add(Box.createRigidArea(new Dimension(0, 6)));
        navList.add(UIUtil.createSidebarLogoutNavButton(this::handleLogout));

        JScrollPane scrollNav = new JScrollPane(navList);
        scrollNav.setOpaque(false);
        scrollNav.getViewport().setOpaque(false);
        scrollNav.setBorder(null);
        sidebar.add(scrollNav, BorderLayout.CENTER);

        // Bottom User, Theme Toggle & Logout Panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(8, 15, 12, 15));

        studentNameLabel = new JLabel(getStudent().getFullName());
        studentNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        studentNameLabel.setForeground(Color.WHITE);

        studentSubLabel = new JLabel(getStudent().getBranch() + " • CGPA: " + getStudent().getCgpa());
        studentSubLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        studentSubLabel.setForeground(ThemeManager.getInstance().sidebarTextMuted());

        bottomPanel.add(studentNameLabel);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 2)));
        bottomPanel.add(studentSubLabel);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // Side-by-side action row (Theme + Logout) so it never gets clipped vertically
        bottomPanel.add(UIUtil.createSidebarActionRow(this::handleLogout));

        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private void switchSection(String cardKey, int index) {
        if ("ELIGIBLE_COMPANIES".equals(cardKey)) {
            Student s = getStudent();
            boolean canAccess = eligibilityService.canAccessEligibleCompaniesPage(s);
            if (!canAccess) {
                UIUtil.showWarning(this,
                        "Access Restricted: You must achieve an ATS score equal to or above the borderline (70/100)\n" +
                        "on at least one drive before unlocking Eligible Companies.", "Eligibility Restriction");
                return;
            }
        }

        contentCardLayout.show(contentCardsPanel, cardKey);
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).setActive(i == index);
        }

        // Live dynamic refresh of data when switching sections
        if ("RESUME_COACH".equals(cardKey)) {
            refreshResumeCoach();
        } else if ("NOTIFICATIONS".equals(cardKey)) {
            refreshNotifications();
        } else if ("APPLICATIONS".equals(cardKey)) {
            refreshMyApplicationsTable();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 1: OVERVIEW
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header (no emoji to prevent empty-box rendering bugs)
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        Student s = getStudent();

        JLabel welcome = new JLabel("Welcome back, " + s.getFullName());
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcome.setForeground(ThemeManager.getInstance().textPrimary());
        header.add(welcome, BorderLayout.NORTH);

        JLabel sub = new JLabel("Here is your placement status, drive eligibility, and resume screening summary.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(ThemeManager.getInstance().textSecondary());
        header.add(sub, BorderLayout.SOUTH);

        // Top-right quick switch account button
        JPanel topBtnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        topBtnWrap.setOpaque(false);
        topBtnWrap.add(UIUtil.createSwitchAccountButton(this::handleLogout));
        header.add(topBtnWrap, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        // Center: Metric Cards + Upcoming Drives + Recent ATS
        JPanel centerPanel = new JPanel(new BorderLayout(15, 20));
        centerPanel.setOpaque(false);

        // KPI Metric Cards row
        int totalDrives = driveService.getActiveDrives().size();
        int eligibleDrives = eligibilityService.getEligibleDrives(s).size();
        List<ATSResult> atsHistory = atsService.getStudentHistory(s.getId());
        int latestScore = atsHistory.isEmpty() ? 0 : atsHistory.get(0).getOverallScore();
        int totalApps = applicationService.getStudentApplications(s.getId()).size();
        int completion = s.calculateProfileCompletion();

        JPanel metricsGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        metricsGrid.setOpaque(false);
        metricsGrid.add(new MetricCard("Active Drives", String.valueOf(totalDrives), "Open for applications", new Color(59, 130, 246)));
        metricsGrid.add(new MetricCard("Eligible Companies", String.valueOf(eligibleDrives), "Criteria satisfied", new Color(34, 197, 94)));
        metricsGrid.add(new MetricCard("Latest ATS Match", latestScore > 0 ? (latestScore + "/100") : "N/A", "Resume screening score", new Color(99, 102, 241)));
        metricsGrid.add(new MetricCard("My Applications", String.valueOf(totalApps), "Total submitted", new Color(249, 115, 22)));

        centerPanel.add(metricsGrid, BorderLayout.NORTH);

        // Middle split: Upcoming Drives Table (Left) + Profile Status (Right)
        JPanel split = new JPanel(new GridLayout(1, 2, 20, 0));
        split.setOpaque(false);

        // Upcoming Drives
        JPanel drivesCard = UIUtil.createCardPanel();
        drivesCard.setLayout(new BorderLayout(10, 10));
        JLabel dtTitle = new JLabel("Upcoming Placement Drives");
        dtTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        dtTitle.setForeground(ThemeManager.getInstance().textPrimary());
        drivesCard.add(dtTitle, BorderLayout.NORTH);

        String[] cols = {"Company", "Role", "Package", "Min CGPA"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (PlacementDrive d : driveService.getActiveDrives()) {
            model.addRow(new Object[]{d.getCompanyName(), d.getJobRole(), d.getPackageLpa() + " LPA", d.getMinCgpa()});
        }
        JTable table = new JTable(model);
        UIUtil.styleTable(table);
        drivesCard.add(new JScrollPane(table), BorderLayout.CENTER);

        split.add(drivesCard);

        // Profile Readiness & Active Resume
        JPanel actCard = UIUtil.createCardPanel();
        actCard.setLayout(new BorderLayout(10, 15));

        JLabel actTitle = new JLabel("Profile Readiness & Resume Status");
        actTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        actTitle.setForeground(ThemeManager.getInstance().textPrimary());
        actCard.add(actTitle, BorderLayout.NORTH);

        JPanel actBody = new JPanel();
        actBody.setLayout(new BoxLayout(actBody, BoxLayout.Y_AXIS));
        actBody.setOpaque(false);

        JLabel compLabel = new JLabel("Profile Completion: " + completion + "%");
        compLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        compLabel.setForeground(ThemeManager.getInstance().textPrimary());
        actBody.add(compLabel);

        JProgressBar pbar = new JProgressBar(0, 100);
        pbar.setValue(completion);
        pbar.setForeground(ThemeManager.getInstance().successGreen());
        pbar.setPreferredSize(new Dimension(300, 14));
        actBody.add(Box.createRigidArea(new Dimension(0, 8)));
        actBody.add(pbar);

        actBody.add(Box.createRigidArea(new Dimension(0, 18)));

        Optional<Resume> curResume = resumeService.getCurrentResume(s.getId());
        JLabel resInfo = new JLabel("Active Resume: " + (curResume.isPresent()
                ? curResume.get().getFileName() + " (v" + curResume.get().getVersion() + ")"
                : "No resume uploaded yet"));
        resInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        resInfo.setForeground(ThemeManager.getInstance().textSecondary());
        actBody.add(resInfo);

        actBody.add(Box.createRigidArea(new Dimension(0, 16)));

        JButton quickUpload = UIUtil.createPrimaryButton("Upload / Replace Resume");
        quickUpload.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quickUpload.addActionListener(e -> switchSection("RESUME_UPLOAD", 2));
        actBody.add(quickUpload);

        actCard.add(actBody, BorderLayout.CENTER);
        split.add(actCard);

        centerPanel.add(split, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 2: MY PROFILE (Read-only Academic Fields, Avatar with Initials)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Student Profile Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        Student s = getStudent();

        JPanel formCard = UIUtil.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 12, 8, 12);

        // Avatar placeholder with student initials
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(59, 130, 246));
                g2.fillOval(4, 4, 60, 60);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                String initials = getInitials(s.getFullName());
                FontMetrics fm = g2.getFontMetrics();
                int tx = 4 + (60 - fm.stringWidth(initials)) / 2;
                int ty = 4 + (60 / 2) + (fm.getAscent() / 3);
                g2.drawString(initials, tx, ty);
            }
        };
        avatarPanel.setPreferredSize(new Dimension(70, 70));
        avatarPanel.setOpaque(false);

        g.gridx = 0; g.gridy = 0; g.gridwidth = 1;
        formCard.add(avatarPanel, g);

        JPanel infoHeader = new JPanel(new GridLayout(2, 1, 0, 4));
        infoHeader.setOpaque(false);
        JLabel nameHead = new JLabel(s.getFullName());
        nameHead.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameHead.setForeground(ThemeManager.getInstance().textPrimary());
        JLabel roleHead = new JLabel("Candidate ID #" + s.getId() + " • " + s.getEmail());
        roleHead.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleHead.setForeground(ThemeManager.getInstance().textSecondary());
        infoHeader.add(nameHead);
        infoHeader.add(roleHead);

        g.gridx = 1; g.gridy = 0; g.gridwidth = 3;
        formCard.add(infoHeader, g);
        g.gridwidth = 1;

        // Editable contact & bio fields
        JTextField nameF = new JTextField(s.getFullName(), 15);
        JTextField phoneF = new JTextField(s.getPhone() != null ? s.getPhone() : "", 15);
        JTextField univF = new JTextField(s.getUniversity() != null ? s.getUniversity() : "Chitkara University", 15);

        // READ-ONLY Academic Fields (students cannot self-modify CGPA/backlogs)
        JTextField regF = new JTextField(s.getRegistrationNumber(), 15);
        regF.setEditable(false);
        regF.setToolTipText("Registration number is locked and managed by university administration.");

        JTextField branchF = new JTextField(s.getBranch() != null ? s.getBranch() : "CSE", 15);
        branchF.setEditable(false);
        branchF.setToolTipText("Branch is locked and managed by university administration.");

        JTextField gradF = new JTextField(String.valueOf(s.getGraduationYear() > 0 ? s.getGraduationYear() : AppConfig.CURRENT_GRAD_YEAR), 15);
        gradF.setEditable(false);
        gradF.setToolTipText("Graduation year is locked and managed by university administration.");

        JTextField cgpaF = new JTextField(String.valueOf(s.getCgpa()), 15);
        cgpaF.setEditable(false);
        cgpaF.setToolTipText("CGPA is verified and locked to prevent self-elevation.");

        JTextField backF = new JTextField(String.valueOf(s.getActiveBacklogs()), 15);
        backF.setEditable(false);
        backF.setToolTipText("Backlogs are verified by examination records and locked.");

        JTextArea skillsA = new JTextArea(s.getTechnicalSkills() != null ? s.getTechnicalSkills() : "", 3, 20);
        skillsA.setLineWrap(true);
        skillsA.setWrapStyleWord(true);

        JTextArea projA = new JTextArea(s.getProjects() != null ? s.getProjects() : "", 3, 20);
        projA.setLineWrap(true);
        projA.setWrapStyleWord(true);

        JTextArea certA = new JTextArea(s.getCertifications() != null ? s.getCertifications() : "", 2, 20);
        certA.setLineWrap(true);
        certA.setWrapStyleWord(true);

        // Row 1
        g.gridx = 0; g.gridy = 1; formCard.add(new JLabel("Full Name:"), g);
        g.gridx = 1; formCard.add(nameF, g);
        g.gridx = 2; formCard.add(new JLabel("Registration No (Locked):"), g);
        g.gridx = 3; formCard.add(regF, g);

        // Row 2
        g.gridx = 0; g.gridy = 2; formCard.add(new JLabel("Phone:"), g);
        g.gridx = 1; formCard.add(phoneF, g);
        g.gridx = 2; formCard.add(new JLabel("University:"), g);
        g.gridx = 3; formCard.add(univF, g);

        // Row 3 (Academic Records - Locked)
        g.gridx = 0; g.gridy = 3; formCard.add(new JLabel("Branch (Locked):"), g);
        g.gridx = 1; formCard.add(branchF, g);
        g.gridx = 2; formCard.add(new JLabel("Graduation Year (Locked):"), g);
        g.gridx = 3; formCard.add(gradF, g);

        // Row 4
        g.gridx = 0; g.gridy = 4; formCard.add(new JLabel("Verified CGPA (Locked):"), g);
        g.gridx = 1; formCard.add(cgpaF, g);
        g.gridx = 2; formCard.add(new JLabel("Active Backlogs (Locked):"), g);
        g.gridx = 3; formCard.add(backF, g);

        // Row 5: Skills
        g.gridx = 0; g.gridy = 5; formCard.add(new JLabel("Technical Skills:"), g);
        g.gridx = 1; g.gridwidth = 3; formCard.add(new JScrollPane(skillsA), g);
        g.gridwidth = 1;

        // Row 6: Projects
        g.gridx = 0; g.gridy = 6; formCard.add(new JLabel("Key Projects:"), g);
        g.gridx = 1; g.gridwidth = 3; formCard.add(new JScrollPane(projA), g);
        g.gridwidth = 1;

        // Row 7: Certifications
        g.gridx = 0; g.gridy = 7; formCard.add(new JLabel("Certifications:"), g);
        g.gridx = 1; g.gridwidth = 3; formCard.add(new JScrollPane(certA), g);
        g.gridwidth = 1;

        // Save Button: Right-aligned under the form, normal height
        g.gridx = 2; g.gridy = 8; g.gridwidth = 2;
        g.anchor = GridBagConstraints.EAST;
        JButton saveBtn = UIUtil.createPrimaryButton("Save Profile Modifications");
        saveBtn.setPreferredSize(new Dimension(220, 38));
        saveBtn.addActionListener(e -> {
            // Validate & save using a defensive copy so live session state stays clean on validation error
            Student draft = new Student(s);
            draft.setFullName(nameF.getText().trim());
            draft.setPhone(phoneF.getText().trim());
            draft.setUniversity(univF.getText().trim());
            draft.setTechnicalSkills(skillsA.getText().trim());
            draft.setProjects(projA.getText().trim());
            draft.setCertifications(certA.getText().trim());

            try {
                boolean ok = studentService.updateProfile(draft);
                if (ok) {
                    s.setFullName(draft.getFullName());
                    s.setPhone(draft.getPhone());
                    s.setUniversity(draft.getUniversity());
                    s.setTechnicalSkills(draft.getTechnicalSkills());
                    s.setProjects(draft.getProjects());
                    s.setCertifications(draft.getCertifications());
                    s.calculateProfileCompletion();
                    studentNameLabel.setText(s.getFullName());
                    studentSubLabel.setText(s.getBranch() + " • CGPA: " + s.getCgpa());
                    UIUtil.showToast(this, "Profile updated successfully!", false);
                } else {
                    UIUtil.showError(this, "Failed to update profile.", "Update Error");
                }
            } catch (Exception ex) {
                UIUtil.showError(this, ex.getMessage(), "Profile Validation Error");
            }
        });
        formCard.add(saveBtn, g);

        panel.add(new JScrollPane(formCard), BorderLayout.CENTER);
        return panel;
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "ST";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 3: RESUME UPLOAD (SwingWorker Progress & Info Display)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createResumeUploadPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Resume Upload & Parsing Engine (Apache PDFBox / Apache POI)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);

        // Upload Action Area
        JPanel dropCard = UIUtil.createCardPanel();
        dropCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);

        JButton chooseBtn = UIUtil.createPrimaryButton("Select PDF / DOCX Resume");
        chooseBtn.setPreferredSize(new Dimension(220, 38));

        JLabel fileChosenLabel = new JLabel("No file selected yet");
        fileChosenLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        fileChosenLabel.setForeground(ThemeManager.getInstance().textSecondary());

        JLabel fileDetailsLabel = new JLabel("Format: PDF or Word (.docx) • Maximum size: 10 MB");
        fileDetailsLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        fileDetailsLabel.setForeground(ThemeManager.getInstance().textSecondary());

        JButton uploadBtn = UIUtil.createSuccessButton("Upload & Extract Text");
        uploadBtn.setPreferredSize(new Dimension(200, 38));

        JProgressBar parseProgressBar = new JProgressBar();
        parseProgressBar.setIndeterminate(true);
        parseProgressBar.setVisible(false);
        parseProgressBar.setPreferredSize(new Dimension(300, 8));

        final File[] selectedFile = new File[1];
        chooseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int res = chooser.showOpenDialog(this);
            if (res == JFileChooser.APPROVE_OPTION) {
                selectedFile[0] = chooser.getSelectedFile();
                String ext = selectedFile[0].getName().toLowerCase();
                String typeStr = ext.endsWith(".pdf") ? "PDF Document" : (ext.endsWith(".docx") ? "Word Document" : "Unknown");
                fileChosenLabel.setText("File: " + selectedFile[0].getName() + " (" + FileUtil.getHumanReadableFileSize(selectedFile[0].length()) + ")");
                fileDetailsLabel.setText("Detected Type: " + typeStr + " • Ready for parsing");
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; dropCard.add(chooseBtn, gbc);
        gbc.gridx = 1; dropCard.add(fileChosenLabel, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dropCard.add(uploadBtn, gbc);
        gbc.gridx = 1; dropCard.add(fileDetailsLabel, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; dropCard.add(parseProgressBar, gbc);
        gbc.gridwidth = 1;

        centerPanel.add(dropCard, BorderLayout.NORTH);

        // Preview Area
        JPanel previewCard = UIUtil.createCardPanel();
        previewCard.setLayout(new BorderLayout(10, 10));
        JLabel prevLabel = new JLabel("Extracted Text Preview:");
        prevLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        prevLabel.setForeground(ThemeManager.getInstance().textPrimary());
        previewCard.add(prevLabel, BorderLayout.NORTH);

        JTextArea previewArea = new JTextArea(12, 50);
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewCard.add(new JScrollPane(previewArea), BorderLayout.CENTER);

        uploadBtn.addActionListener(e -> {
            if (selectedFile[0] == null) {
                UIUtil.showWarning(this, "Please select a resume file first.", "No File Selected");
                return;
            }

            uploadBtn.setEnabled(false);
            chooseBtn.setEnabled(false);
            uploadBtn.setText("Extracting Text...");
            parseProgressBar.setVisible(true);

            SwingWorker<Resume, Void> worker = new SwingWorker<>() {
                @Override
                protected Resume doInBackground() throws Exception {
                    return resumeService.uploadAndExtract(selectedFile[0], getStudent().getId());
                }

                @Override
                protected void done() {
                    uploadBtn.setEnabled(true);
                    chooseBtn.setEnabled(true);
                    uploadBtn.setText("Upload & Extract Text");
                    parseProgressBar.setVisible(false);

                    try {
                        Resume r = get();
                        previewArea.setText(r.getExtractedText());
                        int wordCount = r.getExtractedText().split("\\s+").length;
                        String parserName = (r.getFileType() == Resume.FileType.PDF) ? "Apache PDFBox" : "Apache POI";
                        UIUtil.showSuccess(StudentDashboardView.this,
                                "Resume parsed successfully!\n" +
                                "• File: " + r.getFileName() + "\n" +
                                "• Extracted: " + wordCount + " words via " + parserName + "\n" +
                                "• Version: v" + r.getVersion(),
                                "Parsing Complete");
                    } catch (Exception ex) {
                        UIUtil.showError(StudentDashboardView.this, "Extraction failed: " + ex.getMessage(), "Extraction Error");
                    }
                }
            };
            worker.execute();
        });

        centerPanel.add(previewCard, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 4: ATS ANALYZER
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createATSAnalyzerPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("ATS Resume Analyzer & Eligibility Screening");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        // Target Drive selection bar
        JPanel selectBar = UIUtil.createCardPanel();
        selectBar.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));

        selectBar.add(new JLabel("Select Target Drive:"));
        JComboBox<PlacementDrive> driveCombo = new JComboBox<>();
        for (PlacementDrive d : driveService.getActiveDrives()) {
            driveCombo.addItem(d);
        }
        driveCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof PlacementDrive d) {
                    setText(d.getCompanyName() + " - " + d.getJobRole() + " (" + d.getPackageLpa() + " LPA)");
                }
                return this;
            }
        });
        selectBar.add(driveCombo);

        JButton analyzeBtn = UIUtil.createPrimaryButton("Run ATS Analysis");
        selectBar.add(analyzeBtn);

        // Result Display Card
        JPanel resultCard = UIUtil.createCardPanel();
        resultCard.setLayout(new BorderLayout(20, 20));

        CircularScoreIndicator gauge = new CircularScoreIndicator(0, 70);
        StatusBadge statusBadge = new StatusBadge("NOT ANALYZED");
        JLabel reasonsLabel = new JLabel("Select a placement drive and run ATS screening to view breakdown.");
        reasonsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        reasonsLabel.setForeground(ThemeManager.getInstance().textSecondary());

        JPanel gaugePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        gaugePanel.setOpaque(false);
        gaugePanel.add(gauge);

        // Breakdown Table
        String[] bCols = {"Pillar Category", "Weight", "Score Achieved", "Status"};
        DefaultTableModel bModel = new DefaultTableModel(bCols, 0);
        JTable bTable = new JTable(bModel);
        UIUtil.styleTable(bTable);

        // Keywords Chips Area
        JTextArea matchedArea = new JTextArea(3, 40);
        matchedArea.setEditable(false);
        matchedArea.setLineWrap(true);
        matchedArea.setWrapStyleWord(true);
        matchedArea.setForeground(ThemeManager.getInstance().successText());

        JTextArea missingArea = new JTextArea(3, 40);
        missingArea.setEditable(false);
        missingArea.setLineWrap(true);
        missingArea.setWrapStyleWord(true);
        missingArea.setForeground(ThemeManager.getInstance().dangerText());

        JPanel chipsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        chipsPanel.setOpaque(false);

        JPanel mPanel = new JPanel(new BorderLayout(5, 5));
        mPanel.setOpaque(false);
        mPanel.add(new JLabel("Matched Keywords & Skills:"), BorderLayout.NORTH);
        mPanel.add(new JScrollPane(matchedArea), BorderLayout.CENTER);
        chipsPanel.add(mPanel);

        JPanel missPanel = new JPanel(new BorderLayout(5, 5));
        missPanel.setOpaque(false);
        missPanel.add(new JLabel("Missing Keywords (Required by Company):"), BorderLayout.NORTH);
        missPanel.add(new JScrollPane(missingArea), BorderLayout.CENTER);
        chipsPanel.add(missPanel);

        JPanel detailsPanel = new JPanel(new BorderLayout(15, 15));
        detailsPanel.setOpaque(false);
        detailsPanel.add(new JScrollPane(bTable), BorderLayout.NORTH);
        detailsPanel.add(chipsPanel, BorderLayout.CENTER);

        JPanel topResult = new JPanel(new BorderLayout(15, 10));
        topResult.setOpaque(false);
        topResult.add(gaugePanel, BorderLayout.WEST);

        JPanel rightInfo = new JPanel();
        rightInfo.setLayout(new BoxLayout(rightInfo, BoxLayout.Y_AXIS));
        rightInfo.setOpaque(false);
        rightInfo.add(statusBadge);
        rightInfo.add(Box.createRigidArea(new Dimension(0, 8)));
        rightInfo.add(reasonsLabel);
        topResult.add(rightInfo, BorderLayout.CENTER);

        resultCard.add(topResult, BorderLayout.NORTH);
        resultCard.add(detailsPanel, BorderLayout.CENTER);

        analyzeBtn.addActionListener(e -> {
            PlacementDrive target = (PlacementDrive) driveCombo.getSelectedItem();
            if (target == null) return;

            Optional<Resume> curOpt = resumeService.getCurrentResume(getStudent().getId());
            if (curOpt.isEmpty()) {
                UIUtil.showWarning(this, "Please upload a resume first under 'Resume Upload' before running ATS screening.", "No Resume");
                return;
            }

            analyzeBtn.setEnabled(false);
            analyzeBtn.setText("Analyzing...");

            SwingWorker<ATSResult, Void> worker = new SwingWorker<>() {
                @Override
                protected ATSResult doInBackground() throws Exception {
                    return atsService.analyze(curOpt.get(), target, getStudent().getId());
                }

                @Override
                protected void done() {
                    analyzeBtn.setEnabled(true);
                    analyzeBtn.setText("Run ATS Analysis");
                    try {
                        ATSResult ar = get();
                        gauge.setScore(ar.getOverallScore());
                        gauge.setBorderline(ar.getBorderlineUsed());

                        EligibilityChecker.EligibilityEvaluation eval = eligibilityService.evaluateDrive(getStudent(), target);
                        if (eval.isEligible()) {
                            statusBadge.setStatus("ELIGIBLE (Passed ATS & Academic)");
                        } else {
                            statusBadge.setStatus("NOT ELIGIBLE");
                        }
                        reasonsLabel.setText(eval.getSummaryReasons());

                        bModel.setRowCount(0);
                        bModel.addRow(new Object[]{"Technical Skills", "35%", ar.getSkillsScore() + "%", (ar.getSkillsScore() >= 60 ? "[Pass] Strong" : "[Deficit] Missing")});
                        bModel.addRow(new Object[]{"Required Keywords", "25%", ar.getKeywordsScore() + "%", (ar.getKeywordsScore() >= 60 ? "[Pass] Strong" : "[Deficit] Missing")});
                        bModel.addRow(new Object[]{"Relevant Projects", "15%", ar.getProjectsScore() + "%", (ar.getProjectsScore() >= 50 ? "[Pass] Good" : "Needs Detail")});
                        bModel.addRow(new Object[]{"Education Requirements", "10%", ar.getEducationScore() + "%", (ar.getEducationScore() >= 70 ? "[Pass] Met" : "Verify")});
                        bModel.addRow(new Object[]{"Certifications", "5%", ar.getCertificationsScore() + "%", (ar.getCertificationsScore() >= 30 ? "[Pass] Good" : "Recommended")});
                        bModel.addRow(new Object[]{"Resume Completeness", "10%", ar.getCompletenessScore() + "%", "[Pass] Verified"});

                        matchedArea.setText(String.join(", ", ar.getMatchedKeywords()));
                        missingArea.setText(String.join(", ", ar.getMissingKeywords()));
                        UIUtil.showToast(StudentDashboardView.this, "ATS Score: " + ar.getOverallScore() + "/100", false);

                    } catch (Exception ex) {
                        UIUtil.showError(StudentDashboardView.this, "ATS Analysis Error: " + ex.getMessage(), "Error");
                    }
                }
            };
            worker.execute();
        });

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setOpaque(false);
        content.add(selectBar, BorderLayout.NORTH);
        content.add(new JScrollPane(resultCard), BorderLayout.CENTER);

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 5: RESUME COACH
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createResumeCoachPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("PlaceWise Resume Coach & Improvement Advisor");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        JPanel mainGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        mainGrid.setOpaque(false);

        // Left: Personalized Suggestions Checklist Card
        JPanel suggCard = UIUtil.createCardPanel();
        suggCard.setLayout(new BorderLayout(10, 10));

        JLabel suggTitle = new JLabel("Actionable Resume Improvement Checklist:");
        suggTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        suggTitle.setForeground(ThemeManager.getInstance().textPrimary());
        suggCard.add(suggTitle, BorderLayout.NORTH);

        coachChecklistContainer = new JPanel();
        coachChecklistContainer.setLayout(new BoxLayout(coachChecklistContainer, BoxLayout.Y_AXIS));
        coachChecklistContainer.setOpaque(false);

        populateResumeCoachChecklist(coachChecklistContainer);

        JScrollPane scrollPane = new JScrollPane(coachChecklistContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        suggCard.add(scrollPane, BorderLayout.CENTER);

        mainGrid.add(suggCard);

        // Right: Score Comparison Chart & Upload Action Card
        coachRightCard = UIUtil.createCardPanel();
        coachRightCard.setLayout(new BorderLayout(15, 15));
        populateCoachChart(coachRightCard);

        mainGrid.add(coachRightCard);
        panel.add(mainGrid, BorderLayout.CENTER);
        return panel;
    }

    private void populateResumeCoachChecklist(JPanel container) {
        container.removeAll();

        List<ResumeSuggestion> suggestions = atsService.getStudentSuggestions(getStudent().getId());

        // If suggestions are still empty, try generating them dynamically from latest drive and active resume
        if (suggestions.isEmpty()) {
            List<ATSResult> history = atsService.getStudentHistory(getStudent().getId());
            if (!history.isEmpty()) {
                ATSResult latest = history.get(0);
                Resume resume = resumeService.getCurrentResume(getStudent().getId()).orElse(null);
                PlacementDrive drive = driveService.getDriveById(latest.getDriveId()).orElse(null);
                if (resume != null && drive != null) {
                    com.placewise.ats.ResumeCoach coach = new com.placewise.ats.ResumeCoach();
                    suggestions = coach.generateSuggestions(resume.getExtractedText(), drive, latest, getStudent().getId());
                    if (suggestions != null) {
                        for (ResumeSuggestion s : suggestions) {
                            s.setAtsResultId(latest.getId());
                            MockDataStore.getInstance().suggestions.put(MockDataStore.getInstance().nextSuggId(), s);
                        }
                    }
                }
            }
        }

        if (suggestions != null && !suggestions.isEmpty()) {
            long completedCount = suggestions.stream().filter(ResumeSuggestion::isCompleted).count();

            // Progress Header
            JPanel progPanel = new JPanel(new BorderLayout(8, 4));
            progPanel.setOpaque(false);
            progPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

            JLabel progLbl = new JLabel("Progress: " + completedCount + " of " + suggestions.size() + " completed");
            progLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            progLbl.setForeground(ThemeManager.getInstance().successGreen());
            progPanel.add(progLbl, BorderLayout.WEST);

            JProgressBar pBar = new JProgressBar(0, suggestions.size());
            pBar.setValue((int) completedCount);
            pBar.setPreferredSize(new Dimension(130, 8));
            pBar.setForeground(ThemeManager.getInstance().successGreen());
            progPanel.add(pBar, BorderLayout.EAST);

            container.add(progPanel);

            for (ResumeSuggestion s : suggestions) {
                JPanel itemCard = new JPanel(new BorderLayout(8, 6)) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.getInstance().contentBg());
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                        g2.setColor(s.isCompleted() ? ThemeManager.getInstance().successGreen() : ThemeManager.getInstance().cardBorder());
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                        g2.dispose();
                    }
                };
                itemCard.setOpaque(false);
                itemCard.setBorder(new EmptyBorder(8, 10, 8, 10));

                // Top: Priority and Category tags
                JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
                metaRow.setOpaque(false);

                Color pColor = s.getPriority() == ResumeSuggestion.Priority.HIGH ? ThemeManager.getInstance().dangerRed()
                        : (s.getPriority() == ResumeSuggestion.Priority.MEDIUM ? ThemeManager.getInstance().warningAmber() : ThemeManager.getInstance().textSecondary());
                Color pBg = ThemeManager.getInstance().badgeTint(pColor);

                JLabel pBadge = new JLabel(" " + s.getPriority().name() + " ");
                pBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
                pBadge.setForeground(pColor);
                pBadge.setBackground(pBg);
                pBadge.setOpaque(true);
                metaRow.add(pBadge);

                JLabel cBadge = new JLabel(" " + s.getCategory().name() + " ");
                cBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
                cBadge.setForeground(ThemeManager.getInstance().accentBlue());
                cBadge.setBackground(ThemeManager.getInstance().badgeTint(ThemeManager.getInstance().accentBlue()));
                cBadge.setOpaque(true);
                metaRow.add(cBadge);

                itemCard.add(metaRow, BorderLayout.NORTH);

                // Checkbox with suggestion text (word-wrapped HTML)
                JCheckBox cb = new JCheckBox("<html><body style='width: 320px; font-family: Segoe UI; font-size: 11pt; color: " +
                        (ThemeManager.getInstance().isDarkMode() ? "#F1F5F9" : "#1E293B") + ";'>" +
                        s.getSuggestion() + "</body></html>");
                cb.setOpaque(false);
                cb.setSelected(s.isCompleted());
                cb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                cb.setForeground(ThemeManager.getInstance().textPrimary());
                cb.addItemListener(e -> {
                    atsService.markSuggestionCompleted(s.getId(), cb.isSelected());
                    populateResumeCoachChecklist(container);
                    UIUtil.showToast(this, cb.isSelected() ? "Recommendation completed!" : "Recommendation marked pending.", false);
                });
                itemCard.add(cb, BorderLayout.CENTER);

                container.add(itemCard);
                container.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        } else {
            JPanel emptyBox = new JPanel();
            emptyBox.setLayout(new BoxLayout(emptyBox, BoxLayout.Y_AXIS));
            emptyBox.setOpaque(false);
            emptyBox.setBorder(new EmptyBorder(30, 15, 30, 15));

            JLabel emptyTitle = new JLabel("No Suggestions Yet");
            emptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
            emptyTitle.setForeground(ThemeManager.getInstance().textPrimary());
            emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel emptySub = new JLabel("<html><center style='width: 280px; color: " +
                    (ThemeManager.getInstance().isDarkMode() ? "#94A3B8" : "#64748B") + ";'>" +
                    "Run an ATS analysis against any placement drive to unlock personalized recommendations from the PlaceWise Resume Coach." +
                    "</center></html>");
            emptySub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            emptySub.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton runAtsBtn = UIUtil.createPrimaryButton("Run ATS Analysis Now");
            runAtsBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            runAtsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            runAtsBtn.addActionListener(e -> switchSection("ATS_ANALYZER", 3));

            emptyBox.add(emptyTitle);
            emptyBox.add(Box.createRigidArea(new Dimension(0, 8)));
            emptyBox.add(emptySub);
            emptyBox.add(Box.createRigidArea(new Dimension(0, 16)));
            emptyBox.add(runAtsBtn);

            container.add(emptyBox);
        }

        container.revalidate();
        container.repaint();
    }

    private void populateCoachChart(JPanel rightCard) {
        rightCard.removeAll();
        List<ATSResult> history = atsService.getStudentHistory(getStudent().getId());
        int oldScore = 65;
        int newScore = 78;
        String roleName = "Software Engineer";

        if (history.size() >= 2) {
            oldScore = history.get(1).getOverallScore();
            newScore = history.get(0).getOverallScore();
            if (history.get(0).getJobRole() != null) {
                roleName = history.get(0).getJobRole();
            }
        } else if (!history.isEmpty()) {
            newScore = history.get(0).getOverallScore();
            oldScore = Math.max(50, newScore - 11);
            if (history.get(0).getJobRole() != null) {
                roleName = history.get(0).getJobRole();
            }
        }

        ChartPanel chartPanel = ChartGenerator.createScoreComparisonChart(oldScore, newScore, roleName);
        rightCard.add(chartPanel, BorderLayout.CENTER);

        JButton uploadImprovedBtn = UIUtil.createSuccessButton("Upload Improved Resume & Re-Analyze");
        uploadImprovedBtn.addActionListener(e -> switchSection("RESUME_UPLOAD", 2));
        rightCard.add(uploadImprovedBtn, BorderLayout.SOUTH);

        rightCard.revalidate();
        rightCard.repaint();
    }

    private void refreshResumeCoach() {
        if (coachChecklistContainer != null) {
            populateResumeCoachChecklist(coachChecklistContainer);
        }
        if (coachRightCard != null) {
            populateCoachChart(coachRightCard);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 6: EXPLORE COMPANIES
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createExploreCompaniesPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Explore Partner Companies & Placement Drives");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        // Search and Filters Bar
        JPanel filterBar = UIUtil.createCardPanel();
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));

        JTextField searchField = new JTextField(15);
        filterBar.add(new JLabel("Search:"));
        filterBar.add(searchField);

        JComboBox<String> branchFilter = new JComboBox<>(new String[]{"ALL", "CSE", "IT", "ECE", "ME", "EE"});
        filterBar.add(new JLabel("Branch:"));
        filterBar.add(branchFilter);

        JComboBox<String> pkgFilter = new JComboBox<>(new String[]{"All Packages", "6+ LPA", "10+ LPA", "20+ LPA"});
        filterBar.add(new JLabel("Min CTC:"));
        filterBar.add(pkgFilter);

        JButton applyFilterBtn = UIUtil.createPrimaryButton("Apply Filters");
        filterBar.add(applyFilterBtn);

        // Grid of Companies
        JPanel grid = new JPanel(new GridLayout(0, 3, 15, 15));
        grid.setOpaque(false);

        Runnable refreshGrid = () -> {
            grid.removeAll();
            String kw = searchField.getText().trim();
            String branch = (String) branchFilter.getSelectedItem();
            Double minPkg = null;
            if (pkgFilter.getSelectedIndex() == 1) minPkg = 6.0;
            if (pkgFilter.getSelectedIndex() == 2) minPkg = 10.0;
            if (pkgFilter.getSelectedIndex() == 3) minPkg = 20.0;

            List<PlacementDrive> list = driveService.filterDrives(kw, branch, minPkg, null);
            for (PlacementDrive d : list) {
                grid.add(createDriveCard(d, false));
            }
            grid.revalidate();
            grid.repaint();
        };

        applyFilterBtn.addActionListener(e -> refreshGrid.run());
        refreshGrid.run();

        JPanel centerPanel = new JPanel(new BorderLayout(10, 15));
        centerPanel.setOpaque(false);
        centerPanel.add(filterBar, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(grid), BorderLayout.CENTER);

        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 7: ELIGIBLE COMPANIES
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createEligibleCompaniesPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Eligible Companies (ATS & Academic Criteria Satisfied)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().successText());
        panel.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 3, 15, 15));
        grid.setOpaque(false);

        List<PlacementDrive> eligibleList = eligibilityService.getEligibleDrives(getStudent());
        if (eligibleList.isEmpty()) {
            JPanel empty = new JPanel(new FlowLayout(FlowLayout.CENTER));
            empty.setOpaque(false);
            JLabel msg = new JLabel("<html><center><h3>No eligible companies unlocked yet.</h3>" +
                    "Run ATS screening on a target drive and ensure your ATS score meets the required borderline.</center></html>");
            msg.setForeground(ThemeManager.getInstance().textSecondary());
            empty.add(msg);
            panel.add(empty, BorderLayout.CENTER);
        } else {
            for (PlacementDrive d : eligibleList) {
                grid.add(createDriveCard(d, true));
            }
            panel.add(new JScrollPane(grid), BorderLayout.CENTER);
        }

        return panel;
    }

    private JPanel createDriveCard(PlacementDrive d, boolean isEligibleTab) {
        JPanel card = UIUtil.createCardPanel();
        card.setLayout(new BorderLayout(10, 10));

        // Top: Company name + Role
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel cName = new JLabel(d.getCompanyName());
        cName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cName.setForeground(ThemeManager.getInstance().textPrimary());
        top.add(cName, BorderLayout.NORTH);

        JLabel role = new JLabel(d.getJobRole());
        role.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        role.setForeground(ThemeManager.getInstance().accentBlue());
        top.add(role, BorderLayout.SOUTH);

        card.add(top, BorderLayout.NORTH);

        // Body: Criteria (clean labels without emoji boxes)
        JPanel body = new JPanel(new GridLayout(4, 1, 4, 4));
        body.setOpaque(false);
        body.add(new JLabel("Package: " + d.getPackageLpa() + " LPA"));
        body.add(new JLabel("Location: " + d.getJobLocation()));
        body.add(new JLabel("Min CGPA: " + d.getMinCgpa() + " | Max Backlogs: " + d.getMaxBacklogs()));
        body.add(new JLabel("ATS Borderline: " + d.getAtsMinScore() + "/100"));
        card.add(body, BorderLayout.CENTER);

        // Bottom Action Button
        if (isEligibleTab) {
            JButton applyBtn = UIUtil.createSuccessButton("Apply Now");
            applyBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            applyBtn.addActionListener(e -> {
                boolean confirm = UIUtil.showConfirm(this,
                        "Are you sure you want to apply for " + d.getJobRole() + " at " + d.getCompanyName() + "?",
                        "Confirm Application");
                if (!confirm) return;

                try {
                    applicationService.apply(getStudent(), d, 0);
                    UIUtil.showSuccess(this, "Application successfully submitted for " + d.getCompanyName() + " (" + d.getJobRole() + ")!", "Application Submitted");
                    switchSection("APPLICATIONS", 7);
                } catch (Exception ex) {
                    UIUtil.showError(this, ex.getMessage(), "Cannot Apply");
                }
            });
            card.add(applyBtn, BorderLayout.SOUTH);
        } else {
            JButton viewBtn = new JButton("View Details / Analyze");
            viewBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            viewBtn.setFocusPainted(false);
            viewBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            viewBtn.addActionListener(e -> {
                UIUtil.showSuccess(this, "Company: " + d.getCompanyName() + "\nRole: " + d.getJobRole() +
                        "\nPackage: " + d.getPackageLpa() + " LPA\nLocation: " + d.getJobLocation() +
                        "\nEligible Branches: " + d.getEligibleBranches() +
                        "\nDescription:\n" + d.getJobDescription(), d.getCompanyName() + " Placement Drive");
            });
            card.add(viewBtn, BorderLayout.SOUTH);
        }

        return card;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 8: MY APPLICATIONS
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createMyApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("My Placement Applications Tracking");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"App ID", "Company", "Job Role", "Package", "Applied Date", "ATS Match", "Status", "Interview / Remarks"};
        applicationsTableModel = new DefaultTableModel(cols, 0);
        refreshMyApplicationsTable();

        JTable table = new JTable(applicationsTableModel);
        UIUtil.styleTable(table);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshMyApplicationsTable() {
        if (applicationsTableModel == null) return;
        applicationsTableModel.setRowCount(0);
        List<Application> apps = applicationService.getStudentApplications(getStudent().getId());
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy");
        for (Application a : apps) {
            int score = a.getAtsScore();
            if (score <= 0) {
                score = atsService.getLatestResult(a.getStudentId(), a.getDriveId())
                        .map(ATSResult::getOverallScore)
                        .orElse(0);
            }
            applicationsTableModel.addRow(new Object[]{
                    "#" + a.getId(),
                    a.getCompanyName(),
                    a.getJobRole(),
                    a.getPackageLpa() + " LPA",
                    a.getAppliedAt() != null ? a.getAppliedAt().format(dtf) : "Recent",
                    score > 0 ? score + "/100" : "N/A",
                    a.getStatus() != null ? a.getStatus().name() : "APPLIED",
                    a.getRemarks() != null ? a.getRemarks() : "Under review"
            });
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 9: NOTIFICATIONS
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createNotificationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Notifications & Application Alerts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        top.add(title, BorderLayout.WEST);

        JButton markAll = UIUtil.createPrimaryButton("Mark All as Read");
        markAll.setFont(new Font("Segoe UI", Font.BOLD, 12));
        markAll.addActionListener(e -> {
            notificationService.markAllAsRead(getStudent().getUserId());
            loadNotificationsList(notificationsListContainer);
            UIUtil.showToast(this, "All notifications marked as read.", false);
        });
        top.add(markAll, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        notificationsListContainer = new JPanel();
        notificationsListContainer.setLayout(new BoxLayout(notificationsListContainer, BoxLayout.Y_AXIS));
        notificationsListContainer.setOpaque(false);

        loadNotificationsList(notificationsListContainer);

        JScrollPane scrollPane = new JScrollPane(notificationsListContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void loadNotificationsList(JPanel listPanel) {
        listPanel.removeAll();
        List<Notification> list = notificationService.getUserNotifications(getStudent().getUserId());

        if (list.isEmpty()) {
            JPanel emptyCard = UIUtil.createCardPanel();
            emptyCard.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 25));
            JLabel emptyLbl = new JLabel("No notifications or alerts yet. You're all caught up!");
            emptyLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            emptyLbl.setForeground(ThemeManager.getInstance().textSecondary());
            emptyCard.add(emptyLbl);
            listPanel.add(emptyCard);
        } else {
            for (Notification n : list) {
                JPanel card = new JPanel(new BorderLayout(12, 6)) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.getInstance().cardBg());
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                        if (!n.isRead()) {
                            g2.setColor(ThemeManager.getInstance().accentBlue());
                            g2.setStroke(new BasicStroke(1.5f));
                        } else {
                            g2.setColor(ThemeManager.getInstance().cardBorder());
                            g2.setStroke(new BasicStroke(1f));
                        }
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                        g2.dispose();
                    }
                };
                card.setOpaque(false);
                card.setBorder(new EmptyBorder(14, 18, 14, 18));

                // Header Row: Title + Type Badge + Date
                JPanel cardHeader = new JPanel(new BorderLayout(8, 0));
                cardHeader.setOpaque(false);

                JLabel nTitle = new JLabel((n.isRead() ? "" : "• ") + n.getTitle());
                nTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
                nTitle.setForeground(n.isRead() ? ThemeManager.getInstance().textPrimary() : ThemeManager.getInstance().accentPrimaryDark());
                cardHeader.add(nTitle, BorderLayout.WEST);

                JPanel metaRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                metaRight.setOpaque(false);

                if (n.getType() != null) {
                    JLabel typeBadge = new JLabel(" " + n.getType().name().replace('_', ' ') + " ");
                    typeBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    typeBadge.setForeground(ThemeManager.getInstance().accentBlue());
                    typeBadge.setBackground(ThemeManager.getInstance().badgeTint(ThemeManager.getInstance().accentBlue()));
                    typeBadge.setOpaque(true);
                    typeBadge.setBorder(new EmptyBorder(2, 6, 2, 6));
                    metaRight.add(typeBadge);
                }

                if (n.getCreatedAt() != null) {
                    JLabel dateLbl = new JLabel(DateUtil.formatDisplay(n.getCreatedAt()));
                    dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                    dateLbl.setForeground(ThemeManager.getInstance().textSecondary());
                    metaRight.add(dateLbl);
                }

                cardHeader.add(metaRight, BorderLayout.EAST);
                card.add(cardHeader, BorderLayout.NORTH);

                // Message Text: wrapped, generous line height, clear typography
                JLabel nMsg = new JLabel("<html><body style='width: 720px; font-family: Segoe UI; font-size: 11pt; color: " +
                        (ThemeManager.getInstance().isDarkMode() ? "#CBD5E1" : "#334155") + ";'>" +
                        n.getMessage() + "</body></html>");
                nMsg.setBorder(new EmptyBorder(6, 0, 0, 0));
                card.add(nMsg, BorderLayout.CENTER);

                listPanel.add(card);
                listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private void refreshNotifications() {
        if (notificationsListContainer != null) {
            loadNotificationsList(notificationsListContainer);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SECTION 10: SETTINGS (Two-column, 24px padding, Change Password Dialog)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Account Settings & Preferences");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        JPanel card = UIUtil.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 14, 10, 14);

        // Two-column layout
        g.gridx = 0; g.gridy = 0;
        JLabel uLbl = new JLabel("Logged in as:");
        uLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(uLbl, g);

        g.gridx = 1;
        JLabel uVal = new JLabel(getStudent().getFullName() + " (" + getStudent().getEmail() + ")");
        uVal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(uVal, g);

        g.gridx = 0; g.gridy = 1;
        JLabel iLbl = new JLabel("Institution:");
        iLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(iLbl, g);

        g.gridx = 1;
        JLabel iVal = new JLabel("Chitkara University, Punjab, India");
        iVal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(iVal, g);

        g.gridx = 0; g.gridy = 2;
        JLabel sLbl = new JLabel("System Version:");
        sLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(sLbl, g);

        g.gridx = 1;
        JLabel sVal = new JLabel(AppConfig.APP_NAME + " v" + AppConfig.APP_VERSION + " (Java 17+, FlatLaf 3.4.1)");
        sVal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(sVal, g);

        g.gridx = 0; g.gridy = 3;
        JLabel tLbl = new JLabel("Appearance Theme:");
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(tLbl, g);

        g.gridx = 1;
        JButton themeBtn = ThemeManager.getInstance().buildToggleButton();
        themeBtn.setPreferredSize(new Dimension(140, 34));
        card.add(themeBtn, g);

        g.gridx = 0; g.gridy = 4;
        JLabel pLbl = new JLabel("Account Security:");
        pLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(pLbl, g);

        g.gridx = 1;
        JButton changePassBtn = new JButton("Change Password");
        changePassBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        changePassBtn.setPreferredSize(new Dimension(160, 36));
        changePassBtn.setFocusPainted(false);
        changePassBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        changePassBtn.addActionListener(e -> showChangePasswordDialog());
        card.add(changePassBtn, g);

        g.gridx = 0; g.gridy = 5;
        JLabel lLbl = new JLabel("Account Session:");
        lLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(lLbl, g);

        g.gridx = 1;
        JButton settingsLogoutBtn = new JButton("Log Out & Switch Account");
        settingsLogoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        settingsLogoutBtn.setForeground(ThemeManager.getInstance().dangerRed());
        settingsLogoutBtn.setPreferredSize(new Dimension(200, 36));
        settingsLogoutBtn.setFocusPainted(false);
        settingsLogoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        settingsLogoutBtn.addActionListener(e -> handleLogout());
        card.add(settingsLogoutBtn, g);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH); // Top-aligned card, not floating

        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private void showChangePasswordDialog() {
        JPasswordField curPassF = new JPasswordField(15);
        JPasswordField newPassF = new JPasswordField(15);
        JPasswordField confPassF = new JPasswordField(15);

        Object[] form = {
                "Current Password:", curPassF,
                "New Password (min 8 chars, letter + digit):", newPassF,
                "Confirm New Password:", confPassF
        };

        int res = JOptionPane.showConfirmDialog(this, form, "Change Account Password", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            char[] c1 = curPassF.getPassword();
            char[] c2 = newPassF.getPassword();
            char[] c3 = confPassF.getPassword();
            String oldPass = new String(c1);
            String newPass = new String(c2);
            String confPass = new String(c3);
            Arrays.fill(c1, '\0');
            Arrays.fill(c2, '\0');
            Arrays.fill(c3, '\0');

            if (!newPass.equals(confPass)) {
                UIUtil.showError(this, "New password and confirmation do not match.", "Password Mismatch");
                return;
            }

            try {
                authService.changePassword(oldPass, newPass);
                UIUtil.showSuccess(this, "Password updated successfully!", "Security Updated");
            } catch (Exception ex) {
                UIUtil.showError(this, ex.getMessage(), "Change Password Failed");
            }
        }
    }
}
