package com.placewise.view;

import com.placewise.analytics.ChartGenerator;
import com.placewise.config.AppConfig;
import com.placewise.model.*;
import com.placewise.security.SessionManager;
import com.placewise.service.*;
import com.placewise.util.CSVExporter;
import com.placewise.util.ThemeManager;
import com.placewise.util.UIUtil;
import com.placewise.view.components.MetricCard;
import com.placewise.view.components.SidebarButton;
import com.placewise.view.components.StatusBadge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/**
 * Complete Administrator Dashboard View with 10 functional modules.
 * Features:
 * <ul>
 *   <li>Centralized theme-aware color palette</li>
 *   <li>Consistent two-column settings layouts with 24px padding</li>
 *   <li>Broadcast with line wrap and word wrap enabled</li>
 *   <li>Admin student editor for academic metrics (CGPA, backlogs, branch)</li>
 *   <li>Populated and filterable ATS Reports audit module</li>
 *   <li>Role authorization enforcement and robust input validations</li>
 * </ul>
 */
public class AdminDashboardView extends JPanel {

    private final MainFrame mainFrame;
    private final AdminService adminService = new AdminService();
    private final StudentService studentService = new StudentService();
    private final CompanyService companyService = new CompanyService();
    private final PlacementDriveService driveService = new PlacementDriveService();
    private final ATSService atsService = new ATSService();
    private final ApplicationService applicationService = new ApplicationService();
    private final NotificationService notificationService = new NotificationService();
    private final AuthService authService = new AuthService();

    private CardLayout contentCardLayout;
    private JPanel contentCardsPanel;
    private List<SidebarButton> navButtons = new ArrayList<>();

    public AdminDashboardView(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(ThemeManager.getInstance().contentBg());

        // Left Sidebar
        add(createSidebar(), BorderLayout.WEST);

        // Center Content Area
        contentCardLayout = new CardLayout();
        contentCardsPanel = new JPanel(contentCardLayout);
        contentCardsPanel.setBackground(ThemeManager.getInstance().contentBg());

        contentCardsPanel.add(createDashboardOverviewPanel(), "DASHBOARD");
        contentCardsPanel.add(createManageStudentsPanel(), "STUDENTS");
        contentCardsPanel.add(createManageCompaniesPanel(), "COMPANIES");
        contentCardsPanel.add(createPlacementDrivesPanel(), "DRIVES");
        contentCardsPanel.add(createATSConfigPanel(), "ATS_CONFIG");
        contentCardsPanel.add(createATSReportsPanel(), "ATS_REPORTS");
        contentCardsPanel.add(createApplicationsPanel(), "APPLICATIONS");
        contentCardsPanel.add(createAnalyticsReportsPanel(), "ANALYTICS");
        contentCardsPanel.add(createBroadcastPanel(), "BROADCAST");
        contentCardsPanel.add(createSettingsPanel(), "SETTINGS");

        add(contentCardsPanel, BorderLayout.CENTER);

        switchSection("DASHBOARD", 0);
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
        sidebar.add(UIUtil.createSidebarBrandPanel("Administrator Portal"), BorderLayout.NORTH);

        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] navItems = {
                "1. Dashboard",
                "2. Manage Students",
                "3. Manage Companies",
                "4. Placement Drives",
                "5. ATS Configuration",
                "6. ATS Reports",
                "7. Applications",
                "8. Reports & Analytics",
                "9. Broadcast Notice",
                "10. Settings"
        };

        String[] cardKeys = {
                "DASHBOARD", "STUDENTS", "COMPANIES", "DRIVES",
                "ATS_CONFIG", "ATS_REPORTS", "APPLICATIONS",
                "ANALYTICS", "BROADCAST", "SETTINGS"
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
        bottomPanel.setBorder(new EmptyBorder(12, 15, 18, 15));

        JLabel adminLabel = new JLabel("Placement Officer");
        adminLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        adminLabel.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Chitkara University");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(ThemeManager.getInstance().sidebarTextMuted());

        bottomPanel.add(adminLabel);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 2)));
        bottomPanel.add(sub);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // Side-by-side action row (Theme + Logout)
        bottomPanel.add(UIUtil.createSidebarActionRow(this::handleLogout));

        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private void switchSection(String cardKey, int index) {
        contentCardLayout.show(contentCardsPanel, cardKey);
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).setActive(i == index);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 1: DASHBOARD OVERVIEW
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createDashboardOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("University Placement Overview & KPIs");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        headerPanel.add(title, BorderLayout.WEST);

        headerPanel.add(UIUtil.createSwitchAccountButton(this::handleLogout), BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        PlacementStatistics stats = adminService.getDashboardStatistics();

        // 8 Metric Cards Grid (2 rows x 4 cols)
        JPanel grid = new JPanel(new GridLayout(2, 4, 15, 15));
        grid.setOpaque(false);

        grid.add(new MetricCard("Registered Students", String.valueOf(stats.getTotalStudents()), "Active candidates", new Color(59, 130, 246)));
        grid.add(new MetricCard("Partner Companies", String.valueOf(stats.getTotalCompanies()), "Corporate network", new Color(99, 102, 241)));
        grid.add(new MetricCard("Active Drives", String.valueOf(stats.getActiveDrives()), "Currently hiring", new Color(16, 185, 129)));
        grid.add(new MetricCard("Total Applications", String.valueOf(stats.getTotalApplications()), "Across all drives", new Color(249, 115, 22)));

        grid.add(new MetricCard("Students Placed", String.valueOf(stats.getStudentsPlaced()), stats.getPlacementPercentage() + "% conversion", new Color(34, 197, 94)));
        grid.add(new MetricCard("Average Package", stats.getAveragePackage() + " LPA", "Median tier 1 CTC", new Color(14, 165, 233)));
        grid.add(new MetricCard("Highest Package", stats.getHighestPackage() + " LPA", "Google India offer", new Color(234, 179, 8)));
        grid.add(new MetricCard("Avg ATS Match", stats.getAverageAtsScore() + "/100", "Screening threshold: 70", new Color(236, 72, 153)));

        // Charts Row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsRow.setOpaque(false);
        chartsRow.add(ChartGenerator.createBranchPlacementsChart(adminService.getPlacementsByBranch()));
        chartsRow.add(ChartGenerator.createApplicationStatusChart(adminService.getApplicationsByStatus()));

        JPanel centerPanel = new JPanel(new BorderLayout(15, 20));
        centerPanel.setOpaque(false);
        centerPanel.add(grid, BorderLayout.NORTH);
        centerPanel.add(chartsRow, BorderLayout.CENTER);

        panel.add(new JScrollPane(centerPanel), BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 2: MANAGE STUDENTS (With Admin Student Editor Dialog)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createManageStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);
        JLabel title = new JLabel("Student Profiles & Eligibility Governance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        top.add(title, BorderLayout.WEST);

        // Actions: Search, Edit Student, Export CSV
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JTextField searchF = new JTextField(14);
        actions.add(new JLabel("Search:"));
        actions.add(searchF);

        JButton editStudentBtn = UIUtil.createPrimaryButton("Edit Student Academic Record");
        editStudentBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        actions.add(editStudentBtn);

        JButton exportBtn = UIUtil.createSuccessButton("Export to CSV");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        actions.add(exportBtn);

        top.add(actions, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Reg No", "Branch", "Grad Year", "CGPA", "Backlogs", "Email", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        Runnable refresh = () -> {
            model.setRowCount(0);
            List<Student> list = studentService.searchStudents(searchF.getText().trim());
            for (Student s : list) {
                model.addRow(new Object[]{
                        s.getId(), s.getFullName(), s.getRegistrationNumber(),
                        s.getBranch(), s.getGraduationYear(), s.getCgpa(),
                        s.getActiveBacklogs(), s.getEmail(), s.getStatus()
                });
            }
        };

        searchF.addActionListener(e -> refresh.run());
        refresh.run();

        // Edit Student Dialog (Admin-only capability to change CGPA, backlogs, branch)
        editStudentBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            String defaultId = selectedRow >= 0 ? String.valueOf(model.getValueAt(selectedRow, 0)) : "";
            String idStr = JOptionPane.showInputDialog(this, "Enter Student ID to edit academic records:", defaultId);
            if (idStr == null || idStr.trim().isEmpty()) return;

            try {
                int sId = Integer.parseInt(idStr.trim());
                Student existing = studentService.getStudentById(sId).orElse(null);
                if (existing == null) {
                    UIUtil.showError(this, "Student #" + sId + " not found.", "Not Found");
                    return;
                }

                JTextField nameF = new JTextField(existing.getFullName(), 15);
                JTextField regF = new JTextField(existing.getRegistrationNumber(), 15);
                JComboBox<String> branchC = new JComboBox<>(new String[]{"CSE", "IT", "ECE", "ME", "EE", "Civil"});
                if (existing.getBranch() != null) branchC.setSelectedItem(existing.getBranch());
                JSpinner gradS = new JSpinner(new SpinnerNumberModel(existing.getGraduationYear() > 0 ? existing.getGraduationYear() : AppConfig.CURRENT_GRAD_YEAR, 2020, 2030, 1));
                gradS.setEditor(new JSpinner.NumberEditor(gradS, "#"));
                JSpinner cgpaS = new JSpinner(new SpinnerNumberModel(existing.getCgpa(), 0.0, 10.0, 0.05));
                JSpinner backS = new JSpinner(new SpinnerNumberModel(existing.getActiveBacklogs(), 0, 10, 1));

                Object[] form = {
                        "Full Name:", nameF,
                        "Registration Number:", regF,
                        "Branch:", branchC,
                        "Graduation Year:", gradS,
                        "Verified CGPA (0.0 - 10.0):", cgpaS,
                        "Active Backlogs:", backS
                };

                int opt = JOptionPane.showConfirmDialog(this, form, "Admin Edit: Student #" + existing.getId() + " (" + existing.getFullName() + ")", JOptionPane.OK_CANCEL_OPTION);
                if (opt == JOptionPane.OK_OPTION) {
                    // Build defensive copy so existing data stays untouched if validation fails
                    Student copy = new Student(existing);
                    copy.setFullName(nameF.getText().trim());
                    copy.setRegistrationNumber(regF.getText().trim());
                    copy.setBranch((String) branchC.getSelectedItem());
                    copy.setGraduationYear((Integer) gradS.getValue());
                    copy.setCgpa((Double) cgpaS.getValue());
                    copy.setActiveBacklogs((Integer) backS.getValue());

                    studentService.adminUpdateStudent(copy);
                    refresh.run();
                    UIUtil.showToast(this, "Student #" + copy.getId() + " records updated!", false);
                }
            } catch (NumberFormatException nfe) {
                UIUtil.showError(this, "Please enter a valid numeric Student ID.", "Invalid Input");
            } catch (Exception ex) {
                UIUtil.showError(this, ex.getMessage(), "Validation / Update Error");
            }
        });

        exportBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("PlaceWise_Students_" + AppConfig.CURRENT_GRAD_YEAR + ".csv"));
            int res = chooser.showSaveDialog(this);
            if (res == JFileChooser.APPROVE_OPTION) {
                File targetFile = chooser.getSelectedFile();
                exportBtn.setEnabled(false);
                SwingWorker<Integer, Void> worker = new SwingWorker<>() {
                    @Override
                    protected Integer doInBackground() throws Exception {
                        List<Student> students = studentService.getAllStudents();
                        CSVExporter.exportStudents(students, targetFile);
                        return students.size();
                    }

                    @Override
                    protected void done() {
                        exportBtn.setEnabled(true);
                        try {
                            int count = get();
                            UIUtil.showToast(AdminDashboardView.this, "Exported " + count + " student records to CSV!", false);
                        } catch (Exception ex) {
                            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                            UIUtil.showError(AdminDashboardView.this, "Export failed: " + cause.getMessage(), "Export Error");
                        }
                    }
                };
                worker.execute();
            }
        });

        UIUtil.styleTable(table);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 3: MANAGE COMPANIES
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createManageCompaniesPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Partner Companies & Corporate Network");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        top.add(title, BorderLayout.WEST);

        JButton addBtn = UIUtil.createPrimaryButton("+ Add New Company");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        top.add(addBtn, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Company Name", "Industry", "Headquarters", "Website", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (Company c : companyService.getAllCompanies()) {
                model.addRow(new Object[]{c.getId(), c.getName(), c.getIndustry(), c.getHeadquarters(), c.getWebsite(), c.isActive() ? "Active" : "Inactive"});
            }
        };
        refresh.run();

        addBtn.addActionListener(e -> {
            JTextField nameF = new JTextField();
            JTextField indF = new JTextField();
            JTextField hqF = new JTextField();
            JTextField webF = new JTextField();

            Object[] fields = {
                    "Company Name:", nameF,
                    "Industry:", indF,
                    "Headquarters:", hqF,
                    "Website:", webF
            };

            int opt = JOptionPane.showConfirmDialog(this, fields, "Add Partner Company", JOptionPane.OK_CANCEL_OPTION);
            if (opt == JOptionPane.OK_OPTION) {
                try {
                    Company c = new Company(nameF.getText().trim(), indF.getText().trim(), webF.getText().trim(), hqF.getText().trim());
                    companyService.saveCompany(c);
                    refresh.run();
                    UIUtil.showToast(this, "Company added successfully!", false);
                } catch (Exception ex) {
                    UIUtil.showError(this, ex.getMessage(), "Validation Error");
                }
            }
        });

        JTable table = new JTable(model);
        UIUtil.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 4: PLACEMENT DRIVES (With 2026 Grad Year & Validations)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createPlacementDrivesPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Placement Drives & Eligibility Criteria");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        top.add(title, BorderLayout.WEST);

        JButton addDriveBtn = UIUtil.createPrimaryButton("+ Create Placement Drive");
        addDriveBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        top.add(addDriveBtn, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Company", "Job Role", "CTC (LPA)", "Min CGPA", "Max Backlogs", "Branches", "ATS Min", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (PlacementDrive d : driveService.getAllDrives()) {
                model.addRow(new Object[]{
                        d.getId(), d.getCompanyName(), d.getJobRole(),
                        d.getPackageLpa() + " LPA", d.getMinCgpa(),
                        d.getMaxBacklogs(), d.getEligibleBranches(),
                        d.getAtsMinScore() + "/100", d.isActive() ? "ACTIVE" : "CLOSED"
                });
            }
        };
        refresh.run();

        addDriveBtn.addActionListener(e -> {
            JComboBox<Company> compCombo = new JComboBox<>();
            for (Company c : companyService.getActiveCompanies()) compCombo.addItem(c);
            compCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object val, int idx, boolean isSel, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, val, idx, isSel, cellHasFocus);
                    if (val instanceof Company c) setText(c.getName());
                    return this;
                }
            });

            JTextField roleF = new JTextField();
            JTextField pkgF = new JTextField("14.0");
            JTextField locF = new JTextField("Bengaluru, Karnataka");
            JTextField cgpaF = new JTextField("7.5");
            JTextField backF = new JTextField("0");
            JTextField branchF = new JTextField("CSE, IT");
            JTextField atsMinF = new JTextField("70");
            JTextField skillsF = new JTextField("Java, Spring Boot, SQL, REST API, Git");

            Object[] fields = {
                    "Company:", compCombo,
                    "Job Role:", roleF,
                    "Package (LPA):", pkgF,
                    "Location:", locF,
                    "Min CGPA (0.0 - 10.0):", cgpaF,
                    "Max Backlogs Allowed:", backF,
                    "Eligible Branches (comma separated):", branchF,
                    "ATS Minimum Score (0 - 100):", atsMinF,
                    "Required Skills (comma separated):", skillsF
            };

            int res = JOptionPane.showConfirmDialog(this, fields, "Create Placement Drive (Grad Year 2026)", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                try {
                    Company selComp = (Company) compCombo.getSelectedItem();
                    PlacementDrive d = new PlacementDrive();
                    if (selComp != null) {
                        d.setCompanyId(selComp.getId());
                        d.setCompanyName(selComp.getName());
                    }
                    d.setJobRole(roleF.getText().trim());
                    d.setJobDescription("Full-time engineering position. Mandatory stack: " + skillsF.getText().trim());
                    d.setPackageLpa(Double.parseDouble(pkgF.getText().trim()));
                    d.setJobLocation(locF.getText().trim());
                    d.setMinCgpa(Double.parseDouble(cgpaF.getText().trim()));
                    d.setMaxBacklogs(Integer.parseInt(backF.getText().trim()));
                    d.setEligibleBranches(branchF.getText().trim());
                    d.setGraduationYear(AppConfig.CURRENT_GRAD_YEAR); // 2026
                    d.setAtsMinScore(Integer.parseInt(atsMinF.getText().trim()));
                    d.setActive(true);
                    d.setStatus(DriveStatus.UPCOMING);
                    d.setApplicationDeadline(LocalDateTime.now().plusDays(45)); // Future deadline

                    String[] skArray = skillsF.getText().split(",");
                    List<String> skList = new ArrayList<>();
                    for (String sk : skArray) if (!sk.trim().isEmpty()) skList.add(sk.trim());
                    d.setRequiredSkills(skList);
                    d.setRequiredKeywords(skList);

                    driveService.saveDrive(d);
                    refresh.run();
                    UIUtil.showSuccess(this, "Placement drive created for " + d.getCompanyName() + " (" + d.getJobRole() + ")!", "Drive Created");
                } catch (NumberFormatException nfe) {
                    UIUtil.showError(this, "Please enter valid numeric values for package, CGPA, backlogs, and ATS score.", "Validation Error");
                } catch (Exception ex) {
                    UIUtil.showError(this, ex.getMessage(), "Error Creating Drive");
                }
            }
        });

        JTable table = new JTable(model);
        UIUtil.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 5: ATS CONFIGURATION (Two-column, 24px padding, Top-aligned)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createATSConfigPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("ATS Resume Scoring Engine Configuration");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        JPanel card = UIUtil.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 14, 10, 14);

        int curBorderline = atsService.getConfiguredBorderline();
        JSpinner borderSpinner = new JSpinner(new SpinnerNumberModel(curBorderline, 40, 95, 5));
        borderSpinner.setEditor(new JSpinner.NumberEditor(borderSpinner, "#"));
        borderSpinner.setPreferredSize(new Dimension(100, 32));

        g.gridx = 0; g.gridy = 0;
        JLabel bLbl = new JLabel("Global ATS Borderline Score (Default: 70/100):");
        bLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(bLbl, g);
        g.gridx = 1;
        card.add(borderSpinner, g);

        g.gridx = 0; g.gridy = 1;
        card.add(new JLabel("1. Technical Skills Matching Weight:"), g);
        g.gridx = 1; card.add(new JLabel("35% (Core Tech Stack)"), g);

        g.gridx = 0; g.gridy = 2;
        card.add(new JLabel("2. Required Keywords Weight:"), g);
        g.gridx = 1; card.add(new JLabel("25% (Terminology & Concepts)"), g);

        g.gridx = 0; g.gridy = 3;
        card.add(new JLabel("3. Relevant Projects Weight:"), g);
        g.gridx = 1; card.add(new JLabel("15% (Action Verbs & Impact)"), g);

        g.gridx = 0; g.gridy = 4;
        card.add(new JLabel("4. Education Requirements Weight:"), g);
        g.gridx = 1; card.add(new JLabel("10% (Degree, Branch, CGPA)"), g);

        g.gridx = 0; g.gridy = 5;
        card.add(new JLabel("5. Certifications Weight:"), g);
        g.gridx = 1; card.add(new JLabel("5% (Industry Credentials)"), g);

        g.gridx = 0; g.gridy = 6;
        card.add(new JLabel("6. Resume Completeness Weight:"), g);
        g.gridx = 1; card.add(new JLabel("10% (Layout, Length, Contact)"), g);

        g.gridx = 1; g.gridy = 7;
        g.anchor = GridBagConstraints.EAST;
        JButton saveBtn = UIUtil.createPrimaryButton("Save Configuration");
        saveBtn.setPreferredSize(new Dimension(180, 36));
        saveBtn.addActionListener(e -> {
            int newBorder = (Integer) borderSpinner.getValue();
            atsService.setConfiguredBorderline(newBorder);
            UIUtil.showToast(this, "Global ATS Borderline set to: " + newBorder + "/100", false);
        });
        card.add(saveBtn, g);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH); // Top-aligned card

        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 6: ATS REPORTS (Populated from ATS Results with Search & Filter)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createATSReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("ATS Resume Analysis Audit & Historical Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        top.add(title, BorderLayout.WEST);

        // Search and Filter controls
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterBar.setOpaque(false);

        JTextField searchF = new JTextField(14);
        filterBar.add(new JLabel("Search:"));
        filterBar.add(searchF);

        JComboBox<String> resultFilter = new JComboBox<>(new String[]{"All Results", "PASSED Only", "FAILED Only"});
        filterBar.add(new JLabel("Result:"));
        filterBar.add(resultFilter);

        JButton filterBtn = new JButton("Filter");
        filterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        filterBar.add(filterBtn);

        top.add(filterBar, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Analysis ID", "Student Name", "Target Company", "Job Role", "Overall Score", "Borderline", "Result"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        // Execute Stream-based ATS aggregation off the EDT via SwingWorker
        Runnable refresh = () -> {
            final String kw = searchF.getText().trim();
            final String resFilter = (String) resultFilter.getSelectedItem();
            filterBtn.setEnabled(false);

            SwingWorker<List<AdminService.ATSReportRow>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<AdminService.ATSReportRow> doInBackground() {
                    return adminService.getATSReportRows(kw, resFilter);
                }

                @Override
                protected void done() {
                    filterBtn.setEnabled(true);
                    try {
                        model.setRowCount(0);
                        for (AdminService.ATSReportRow row : get()) {
                            model.addRow(new Object[]{
                                    "#" + row.analysisId(),
                                    row.studentName(),
                                    row.companyName(),
                                    row.jobRole(),
                                    row.overallScore() + " / 100",
                                    row.borderlineUsed() + " / 100",
                                    row.eligible() ? "PASSED" : "FAILED"
                            });
                        }
                    } catch (Exception ex) {
                        UIUtil.showError(AdminDashboardView.this, "Failed to load ATS report: " + ex.getMessage(), "Report Error");
                    }
                }
            };
            worker.execute();
        };

        filterBtn.addActionListener(e -> refresh.run());
        searchF.addActionListener(e -> refresh.run());
        resultFilter.addActionListener(e -> refresh.run());
        refresh.run();

        JTable table = new JTable(model);
        UIUtil.styleTable(table);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 7: APPLICATION MANAGEMENT
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Application Lifecycle & Decision Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        top.add(title, BorderLayout.WEST);

        JButton updateBtn = UIUtil.createPrimaryButton("Update Selected Application Status");
        updateBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        top.add(updateBtn, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"App ID", "Student Name", "Company", "Job Role", "Status", "Applied Date", "Remarks"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (Application a : applicationService.getAllApplications()) {
                model.addRow(new Object[]{
                        a.getId(), a.getStudentName(), a.getCompanyName(),
                        a.getJobRole(), a.getStatus(),
                        a.getAppliedAt() != null ? a.getAppliedAt().toLocalDate() : "Recent",
                        a.getRemarks()
                });
            }
        };
        refresh.run();

        updateBtn.addActionListener(e -> {
            int selRow = table.getSelectedRow();
            String defaultAppId = selRow >= 0 ? String.valueOf(model.getValueAt(selRow, 0)) : "";
            String idStr = JOptionPane.showInputDialog(this, "Enter Application ID to update:", defaultAppId);
            if (idStr == null || idStr.trim().isEmpty()) return;

            try {
                int appId = Integer.parseInt(idStr.trim().replace("#", ""));
                JComboBox<Application.ApplicationStatus> statusCombo = new JComboBox<>(Application.ApplicationStatus.values());
                JTextField remF = new JTextField("Candidate shortlisted for technical round 2.");

                Object[] form = {
                        "New Status:", statusCombo,
                        "Remarks / Feedback:", remF
                };

                int res = JOptionPane.showConfirmDialog(this, form, "Update Application #" + appId, JOptionPane.OK_CANCEL_OPTION);
                if (res == JOptionPane.OK_OPTION) {
                    Application.ApplicationStatus sel = (Application.ApplicationStatus) statusCombo.getSelectedItem();
                    // Pass 0 so ApplicationService resolves the actual applicant's userId dynamically
                    applicationService.updateStatus(appId, sel, remF.getText().trim(), 0);
                    refresh.run();
                    UIUtil.showToast(this, "Application #" + appId + " updated to " + sel.name() + "!", false);
                }
            } catch (NumberFormatException nfe) {
                UIUtil.showError(this, "Please enter a valid numeric Application ID.", "Invalid Input");
            } catch (Exception ex) {
                UIUtil.showError(this, ex.getMessage(), "Update Error");
            }
        });

        UIUtil.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 8: REPORTS & ANALYTICS
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createAnalyticsReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Chitkara University Placement Analytics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);

        grid.add(ChartGenerator.createBranchPlacementsChart(adminService.getPlacementsByBranch()));
        grid.add(ChartGenerator.createApplicationStatusChart(adminService.getApplicationsByStatus()));
        grid.add(ChartGenerator.createSalaryDistributionChart(adminService.getSalaryDistribution()));
        grid.add(ChartGenerator.createScoreComparisonChart(64, 88, "University Average ATS Progress"));

        panel.add(new JScrollPane(grid), BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 9: BROADCAST NOTICE (Line Wrap & Word Wrap Enabled, Working Broadcast)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createBroadcastPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Broadcast Placement Announcements & Notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        JPanel card = UIUtil.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 14, 10, 14);

        JTextField tF = new JTextField("Campus Placement Drive: Google India (28.5 LPA)", 32);

        // Word-wrap and line-wrap enabled so words like "Dec 15" are never split ("D ec 15" bug fixed)
        JTextArea mF = new JTextArea("All eligible CSE and IT candidates with CGPA >= 8.0 and zero backlogs are invited to complete ATS resume verification by Dec 15, 2026.", 5, 32);
        mF.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mF.setLineWrap(true);
        mF.setWrapStyleWord(true);

        g.gridx = 0; g.gridy = 0;
        JLabel aLbl = new JLabel("Announcement Title:");
        aLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(aLbl, g);

        g.gridx = 1;
        card.add(tF, g);

        g.gridx = 0; g.gridy = 1;
        JLabel mLbl = new JLabel("Announcement Body:");
        mLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(mLbl, g);

        g.gridx = 1;
        card.add(new JScrollPane(mF), g);

        g.gridx = 1; g.gridy = 2;
        g.anchor = GridBagConstraints.EAST;
        JButton sendBtn = UIUtil.createPrimaryButton("Broadcast to All Registered Students");
        sendBtn.setPreferredSize(new Dimension(280, 38));

        sendBtn.addActionListener(e -> {
            try {
                int sent = notificationService.broadcast(tF.getText(), mF.getText(), Notification.NotificationType.DRIVE_ANNOUNCEMENT);
                UIUtil.showToast(this, "Broadcast sent to " + sent + " student portals!", false);
            } catch (Exception ex) {
                UIUtil.showError(this, ex.getMessage(), "Broadcast Error");
            }
        });
        card.add(sendBtn, g);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH); // Top-aligned card, not floating

        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // MODULE 10: SETTINGS (Two-column, 24px padding, Top-aligned)
    // ─────────────────────────────────────────────────────────────────────────────
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getInstance().contentBg());
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("System Configuration & Administration Preferences");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, BorderLayout.NORTH);

        JPanel card = UIUtil.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 14, 10, 14);

        g.gridx = 0; g.gridy = 0;
        JLabel aLbl = new JLabel("Admin Operator:");
        aLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(aLbl, g);

        g.gridx = 1;
        JLabel aVal = new JLabel("Placement Officer (admin@placewise.com)");
        aVal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(aVal, g);

        g.gridx = 0; g.gridy = 1;
        JLabel iLbl = new JLabel("Institution:");
        iLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(iLbl, g);

        g.gridx = 1;
        JLabel iVal = new JLabel("Chitkara University, Punjab, India");
        iVal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(iVal, g);

        g.gridx = 0; g.gridy = 2;
        JLabel vLbl = new JLabel("PlaceWise Build:");
        vLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(vLbl, g);

        g.gridx = 1;
        JLabel vVal = new JLabel(AppConfig.APP_NAME + " v" + AppConfig.APP_VERSION + " (Java 17, FlatLaf 3.4.1, MySQL 8)");
        vVal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(vVal, g);

        g.gridx = 0; g.gridy = 3;
        JLabel tLbl = new JLabel("Appearance Theme:");
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(tLbl, g);

        g.gridx = 1;
        JButton themeBtn = ThemeManager.getInstance().buildToggleButton();
        themeBtn.setPreferredSize(new Dimension(140, 34));
        card.add(themeBtn, g);

        g.gridx = 0; g.gridy = 4;
        JLabel hLbl = new JLabel("Help & Evaluation Info:");
        hLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(hLbl, g);

        g.gridx = 1;
        JButton helpBtn = new JButton("View System & Demo Credentials");
        helpBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        helpBtn.setPreferredSize(new Dimension(240, 36));
        helpBtn.setFocusPainted(false);
        helpBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        helpBtn.addActionListener(e -> UIUtil.showAboutDialog(this));
        card.add(helpBtn, g);

        g.gridx = 0; g.gridy = 5;
        JLabel ssnLbl = new JLabel("Account Session:");
        ssnLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(ssnLbl, g);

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
}
