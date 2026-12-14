package com.placewise.view;

import com.placewise.config.AppConfig;
import com.placewise.exception.AuthenticationException;
import com.placewise.exception.ValidationException;
import com.placewise.model.Role;
import com.placewise.model.User;
import com.placewise.service.AuthService;
import com.placewise.util.ThemeManager;
import com.placewise.util.UIUtil;
import com.placewise.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.Arrays;

/**
 * Modern SaaS-styled Login and Student Registration screen.
 * Features:
 * <ul>
 *   <li>One-click theme toggle (Light / Dark)</li>
 *   <li>Student Demo / Admin Demo buttons directly below Sign In (when AppConfig.DEMO_MODE is true)</li>
 *   <li>Password visibility toggle and char[] memory zeroing</li>
 *   <li>Live password strength indicator and password confirmation</li>
 *   <li>Clean layout without floating forms or emoji rendering glitches</li>
 * </ul>
 */
public class LoginView extends JPanel {

    private final MainFrame mainFrame;
    private final AuthService authService = new AuthService();

    // Login Form Fields
    private JTextField loginEmailField;
    private JPasswordField loginPasswordField;
    private JCheckBox showPasswordCheck;

    // Registration Form Fields
    private JTextField regNameField;
    private JTextField regEmailField;
    private JPasswordField regPasswordField;
    private JPasswordField regConfirmPasswordField;
    private JLabel passwordStrengthLabel;
    private JProgressBar passwordStrengthBar;
    private JTextField regNumberField;
    private JComboBox<String> regBranchCombo;
    private JSpinner regGradYearSpinner;
    private JSpinner regCgpaSpinner;

    private CardLayout formCardLayout;
    private JPanel formCardsPanel;

    public LoginView(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(ThemeManager.getInstance().contentBg());

        // Top Header Bar with Theme Toggle & Help
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        topBar.setBackground(ThemeManager.getInstance().contentBg());

        JButton helpBtn = new JButton("About / Help");
        helpBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        helpBtn.setFocusPainted(false);
        helpBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        helpBtn.addActionListener(e -> UIUtil.showAboutDialog(this));
        topBar.add(helpBtn);

        JButton themeBtn = ThemeManager.getInstance().buildToggleButton();
        topBar.add(themeBtn);

        add(topBar, BorderLayout.NORTH);

        // Two-column layout: Left Hero Banner, Right Form Panel
        JPanel mainContainer = new JPanel(new GridLayout(1, 2));
        mainContainer.setOpaque(false);
        mainContainer.add(createLeftHeroPanel());
        mainContainer.add(createRightFormPanel());

        add(mainContainer, BorderLayout.CENTER);
    }

    private JPanel createLeftHeroPanel() {
        JPanel hero = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                int w = getWidth();
                int h = getHeight();

                // Deep Midnight Navy to Slate Gradient
                GradientPaint gp = new GradientPaint(0, 0, new Color(11, 17, 32), w, h, new Color(30, 41, 59));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Subtle glowing atmospheric background circles
                g2.setColor(new Color(59, 130, 246, 18));
                g2.fillOval(-60, -60, 280, 280);

                g2.setColor(new Color(124, 58, 237, 14));
                g2.fillOval(w - 200, h - 240, 320, 320);

                // Subtle diagonal grid accent lines
                g2.setColor(new Color(255, 255, 255, 6));
                g2.setStroke(new BasicStroke(1.0f));
                for (int x = -h; x < w; x += 60) {
                    g2.drawLine(x, 0, x + h, h);
                }
            }
        };
        hero.setLayout(new GridBagLayout());
        hero.setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 16, 0);

        // ── 1. Brand Logo & Title Row ─────────────────────────────────────────────
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        brandRow.setOpaque(false);

        JLabel logoBadge = com.placewise.view.components.PlaceWiseLogo.createBadge(64);
        brandRow.add(logoBadge);

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        nameRow.setOpaque(false);

        JLabel placePart = new JLabel("Place");
        placePart.setFont(new Font("Segoe UI", Font.BOLD, 36));
        placePart.setForeground(Color.WHITE);

        JLabel wisePart = new JLabel("Wise");
        wisePart.setFont(new Font("Segoe UI", Font.BOLD, 36));
        wisePart.setForeground(new Color(56, 189, 248)); // Vibrant Sky Blue

        nameRow.add(placePart);
        nameRow.add(wisePart);
        titleBlock.add(nameRow);

        JLabel subBrand = new JLabel("Campus Placement & ATS Screening Ecosystem");
        subBrand.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subBrand.setForeground(new Color(148, 163, 184));
        titleBlock.add(subBrand);

        brandRow.add(titleBlock);
        hero.add(brandRow, gbc);

        // ── 2. Tagline Badge Chip ────────────────────────────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 18, 0);

        JPanel taglineChip = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(59, 130, 246, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(59, 130, 246, 90));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                super.paintComponent(g);
            }
        };
        taglineChip.setOpaque(false);
        JLabel tagLabel = new JLabel("Your Skills  •  Your Eligibility  •  Your Career");
        tagLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tagLabel.setForeground(new Color(147, 197, 253));
        taglineChip.add(tagLabel);
        hero.add(taglineChip, gbc);

        // ── 3. Mission Description ───────────────────────────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 18, 0);

        JLabel descHeader = new JLabel("<html><body style='width:340px; color:#E2E8F0; line-height:1.4;'>" +
                "Empowering university students with deterministic, multi-pillar ATS resume analysis " +
                "and automated, transparent drive eligibility verification." +
                "</body></html>");
        descHeader.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        hero.add(descHeader, gbc);

        // ── 4. Feature List Cards (Glassmorphism look) ───────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 20, 0);

        JPanel featuresContainer = new JPanel();
        featuresContainer.setLayout(new BoxLayout(featuresContainer, BoxLayout.Y_AXIS));
        featuresContainer.setOpaque(false);

        String[] features = {
                "Multi-Pillar ATS Resume Scoring (Skills, Keywords, Projects)",
                "Automated Academic & Borderline Eligibility Engine",
                "Personalized Resume Coach & Actionable Tips",
                "Real-Time Application Lifecycle Tracking",
                "Comprehensive University Placement Analytics & KPIs"
        };

        for (String feat : features) {
            JPanel featRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            featRow.setOpaque(false);

            // Small glowing checkmark badge
            JLabel checkBadge = new JLabel(" \u2713 ") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(37, 99, 235, 180));
                    g2.fillOval(1, 1, getWidth() - 2, getHeight() - 2);
                    super.paintComponent(g);
                }
            };
            checkBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
            checkBadge.setForeground(Color.WHITE);
            checkBadge.setPreferredSize(new Dimension(18, 18));
            checkBadge.setHorizontalAlignment(SwingConstants.CENTER);
            featRow.add(checkBadge);

            JLabel featText = new JLabel(feat);
            featText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            featText.setForeground(new Color(203, 213, 225));
            featRow.add(featText);

            featuresContainer.add(featRow);
        }
        hero.add(featuresContainer, gbc);

        // ── 5. University Footer Badge ───────────────────────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(10, 0, 0, 0);

        JPanel univBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(255, 255, 255, 24));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                super.paintComponent(g);
            }
        };
        univBadge.setOpaque(false);

        JLabel univIcon = new JLabel("\uD83C\uDF93");
        univIcon.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        univBadge.add(univIcon);

        JLabel univText = new JLabel("Chitkara University  |  Programming in Java Evaluation");
        univText.setFont(new Font("Segoe UI", Font.BOLD, 11));
        univText.setForeground(new Color(148, 163, 184));
        univBadge.add(univText);

        hero.add(univBadge, gbc);

        return hero;
    }

    private JPanel createRightFormPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(ThemeManager.getInstance().cardBg());
        container.setBorder(BorderFactory.createEmptyBorder(20, 50, 30, 50));

        // Card Panel for switching between Login and Register
        formCardLayout = new CardLayout();
        formCardsPanel = new JPanel(formCardLayout);
        formCardsPanel.setOpaque(false);

        formCardsPanel.add(createLoginForm(), "LOGIN");
        formCardsPanel.add(createRegisterForm(), "REGISTER");

        container.add(formCardsPanel, BorderLayout.CENTER);
        return container;
    }

    private JPanel createLoginForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);

        // Mini Brand Badge on top of form
        JPanel miniBadgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        miniBadgeWrap.setOpaque(false);
        miniBadgeWrap.add(com.placewise.view.components.PlaceWiseLogo.createBadge(42));
        panel.add(miniBadgeWrap, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 2, 0);
        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Sign in to your PlaceWise account to continue");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(ThemeManager.getInstance().textSecondary());
        panel.add(sub, gbc);

        // Email field
        gbc.gridy++;
        gbc.insets = new Insets(18, 0, 4, 0);
        JLabel emailLbl = new JLabel("Email Address");
        emailLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLbl.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(emailLbl, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        loginEmailField = new JTextField(AppConfig.DEMO_MODE ? "aman.sharma@chitkara.edu.in" : "", 25);
        loginEmailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginEmailField.setPreferredSize(new Dimension(320, 38));
        loginEmailField.putClientProperty("JTextField.placeholderText", "e.g. name@chitkara.edu.in");
        panel.add(loginEmailField, gbc);

        // Password field
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passLbl.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(passLbl, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        loginPasswordField = new JPasswordField(AppConfig.DEMO_MODE ? "student123" : "", 25);
        loginPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginPasswordField.setPreferredSize(new Dimension(320, 38));
        loginPasswordField.putClientProperty("JTextField.placeholderText", "Enter your password");
        panel.add(loginPasswordField, gbc);

        // Password visibility toggle
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 0);
        showPasswordCheck = new JCheckBox("Show password");
        showPasswordCheck.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPasswordCheck.setOpaque(false);
        showPasswordCheck.setForeground(ThemeManager.getInstance().textSecondary());
        showPasswordCheck.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                loginPasswordField.setEchoChar((char) 0);
            } else {
                loginPasswordField.setEchoChar('\u2022');
            }
        });
        panel.add(showPasswordCheck, gbc);

        // Sign In Button
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JButton loginBtn = UIUtil.createStyledButton("Sign In", ThemeManager.getInstance().accentPrimaryDark(), Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setPreferredSize(new Dimension(320, 42));
        loginBtn.addActionListener(e -> handleLogin());
        panel.add(loginBtn, gbc);

        // Demo Credentials quick-fill buttons directly below Sign In (when DEMO_MODE is on)
        if (AppConfig.DEMO_MODE) {
            gbc.gridy++;
            gbc.insets = new Insets(4, 0, 10, 0);
            JPanel demoButtonsPanel = new JPanel(new GridLayout(1, 2, 8, 0));
            demoButtonsPanel.setOpaque(false);

            JButton studentDemoBtn = new JButton("Student Demo");
            studentDemoBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
            studentDemoBtn.setFocusPainted(false);
            studentDemoBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            studentDemoBtn.addActionListener(e -> {
                loginEmailField.setText("aman.sharma@chitkara.edu.in");
                loginPasswordField.setText("student123");
            });
            demoButtonsPanel.add(studentDemoBtn);

            JButton adminDemoBtn = new JButton("Admin Demo");
            adminDemoBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
            adminDemoBtn.setFocusPainted(false);
            adminDemoBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            adminDemoBtn.addActionListener(e -> {
                loginEmailField.setText("admin@placewise.com");
                loginPasswordField.setText("admin123");
            });
            demoButtonsPanel.add(adminDemoBtn);

            panel.add(demoButtonsPanel, gbc);
        }

        // Switch to Register
        gbc.gridy++;
        gbc.insets = new Insets(6, 0, 0, 0);
        JPanel switchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        switchPanel.setOpaque(false);
        JLabel switchLabel = new JLabel("New student? ");
        switchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        switchLabel.setForeground(ThemeManager.getInstance().textSecondary());
        JButton toRegBtn = new JButton("Create an account");
        toRegBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        toRegBtn.setForeground(ThemeManager.getInstance().accentBlue());
        toRegBtn.setBorderPainted(false);
        toRegBtn.setContentAreaFilled(false);
        toRegBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toRegBtn.addActionListener(e -> formCardLayout.show(formCardsPanel, "REGISTER"));
        switchPanel.add(switchLabel);
        switchPanel.add(toRegBtn);
        panel.add(switchPanel, gbc);

        return panel;
    }

    private JPanel createRegisterForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(4, 0, 2, 0);

        JLabel title = new JLabel("Student Registration");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ThemeManager.getInstance().textPrimary());
        panel.add(title, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Create your profile to access placement drives and ATS screening");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(ThemeManager.getInstance().textSecondary());
        panel.add(sub, gbc);

        // Full Name
        gbc.gridy++;
        gbc.insets = new Insets(8, 0, 2, 0);
        JLabel nameLbl = new JLabel("Full Name");
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        panel.add(nameLbl, gbc);
        gbc.gridy++;
        regNameField = new JTextField(20);
        regNameField.setPreferredSize(new Dimension(300, 32));
        panel.add(regNameField, gbc);

        // University Email
        gbc.gridy++;
        JLabel emailLbl = new JLabel("University Email");
        emailLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        panel.add(emailLbl, gbc);
        gbc.gridy++;
        regEmailField = new JTextField(20);
        regEmailField.setPreferredSize(new Dimension(300, 32));
        panel.add(regEmailField, gbc);

        // Password & Strength
        gbc.gridy++;
        JLabel passLbl = new JLabel("Password (min 8 chars, letter + digit)");
        passLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        panel.add(passLbl, gbc);
        gbc.gridy++;
        regPasswordField = new JPasswordField(20);
        regPasswordField.setPreferredSize(new Dimension(300, 32));
        panel.add(regPasswordField, gbc);

        // Password Strength bar
        gbc.gridy++;
        JPanel strengthPanel = new JPanel(new BorderLayout(6, 0));
        strengthPanel.setOpaque(false);
        passwordStrengthBar = new JProgressBar(0, 100);
        passwordStrengthBar.setPreferredSize(new Dimension(200, 6));
        passwordStrengthLabel = new JLabel("Strength: -");
        passwordStrengthLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        passwordStrengthLabel.setForeground(ThemeManager.getInstance().textSecondary());
        strengthPanel.add(passwordStrengthBar, BorderLayout.CENTER);
        strengthPanel.add(passwordStrengthLabel, BorderLayout.EAST);
        panel.add(strengthPanel, gbc);

        regPasswordField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateStrength(); }
            @Override public void removeUpdate(DocumentEvent e) { updateStrength(); }
            @Override public void changedUpdate(DocumentEvent e) { updateStrength(); }
        });

        // Confirm Password
        gbc.gridy++;
        JLabel confLbl = new JLabel("Confirm Password");
        confLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        panel.add(confLbl, gbc);
        gbc.gridy++;
        regConfirmPasswordField = new JPasswordField(20);
        regConfirmPasswordField.setPreferredSize(new Dimension(300, 32));
        panel.add(regConfirmPasswordField, gbc);

        // Registration Number
        gbc.gridy++;
        JLabel regLbl = new JLabel("Registration Number (e.g. 2210990099)");
        regLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        panel.add(regLbl, gbc);
        gbc.gridy++;
        regNumberField = new JTextField(20);
        regNumberField.setPreferredSize(new Dimension(300, 32));
        panel.add(regNumberField, gbc);

        // Branch, Grad Year, CGPA row
        gbc.gridy++;
        JPanel rowPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        rowPanel.setOpaque(false);

        JPanel branchP = new JPanel(new BorderLayout());
        branchP.setOpaque(false);
        JLabel brLbl = new JLabel("Branch");
        brLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        branchP.add(brLbl, BorderLayout.NORTH);
        regBranchCombo = new JComboBox<>(new String[]{"CSE", "IT", "ECE", "ME", "EE", "Civil"});
        branchP.add(regBranchCombo, BorderLayout.CENTER);
        rowPanel.add(branchP);

        JPanel gradP = new JPanel(new BorderLayout());
        gradP.setOpaque(false);
        JLabel grLbl = new JLabel("Grad Year");
        grLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        gradP.add(grLbl, BorderLayout.NORTH);
        regGradYearSpinner = new JSpinner(new SpinnerNumberModel(AppConfig.CURRENT_GRAD_YEAR, 2020, 2030, 1));
        regGradYearSpinner.setEditor(new JSpinner.NumberEditor(regGradYearSpinner, "#"));
        gradP.add(regGradYearSpinner, BorderLayout.CENTER);
        rowPanel.add(gradP);

        JPanel cgpaP = new JPanel(new BorderLayout());
        cgpaP.setOpaque(false);
        JLabel cgpaLbl = new JLabel("CGPA");
        cgpaLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        cgpaP.add(cgpaLbl, BorderLayout.NORTH);
        regCgpaSpinner = new JSpinner(new SpinnerNumberModel(8.0, 0.0, 10.0, 0.1));
        cgpaP.add(regCgpaSpinner, BorderLayout.CENTER);
        rowPanel.add(cgpaP);

        panel.add(rowPanel, gbc);

        // Register Button
        gbc.gridy++;
        gbc.insets = new Insets(12, 0, 6, 0);
        JButton registerBtn = UIUtil.createSuccessButton("Register & Sign In");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerBtn.setPreferredSize(new Dimension(300, 38));
        registerBtn.addActionListener(e -> handleRegister());
        panel.add(registerBtn, gbc);

        // Back to Login
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JButton backBtn = new JButton("<- Back to Sign In");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        backBtn.setForeground(ThemeManager.getInstance().textSecondary());
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> showLoginForm());
        panel.add(backBtn, gbc);

        return panel;
    }

    private void updateStrength() {
        char[] pass = regPasswordField.getPassword();
        int score = calculatePasswordStrength(pass);
        Arrays.fill(pass, '\0');

        passwordStrengthBar.setValue(score);
        if (score < 40) {
            passwordStrengthBar.setForeground(ThemeManager.getInstance().dangerRed());
            passwordStrengthLabel.setText("Strength: Weak");
        } else if (score < 75) {
            passwordStrengthBar.setForeground(ThemeManager.getInstance().warningOrange());
            passwordStrengthLabel.setText("Strength: Medium");
        } else {
            passwordStrengthBar.setForeground(ThemeManager.getInstance().successGreen());
            passwordStrengthLabel.setText("Strength: Strong");
        }
    }

    private int calculatePasswordStrength(char[] pass) {
        if (pass == null || pass.length == 0) return 0;
        int score = 0;
        if (pass.length >= 8) score += 30;
        if (pass.length >= 12) score += 20;

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : pass) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }

        if (hasLower && hasUpper) score += 20;
        if (hasDigit) score += 20;
        if (hasSpecial) score += 10;
        return Math.min(score, 100);
    }

    private void showLoginForm() {
        formCardLayout.show(formCardsPanel, "LOGIN");
    }

    private void handleLogin() {
        String email = loginEmailField.getText().trim();
        char[] passChars = loginPasswordField.getPassword();
        String pass = new String(passChars);
        Arrays.fill(passChars, '\0'); // Clear memory immediately

        try {
            User user = authService.login(email, pass);
            UIUtil.showToast(this, "Signed in as " + user.getEmail(), false);
            if (user.getRole() == Role.ADMIN) {
                mainFrame.showAdminDashboard();
            } else {
                mainFrame.showStudentDashboard();
            }
        } catch (AuthenticationException | ValidationException e) {
            UIUtil.showError(this, e.getMessage(), "Authentication Error");
        } catch (Exception e) {
            UIUtil.showError(this, "An unexpected error occurred during login: " + e.getMessage(), "System Error");
        }
    }

    private void handleRegister() {
        String name = regNameField.getText().trim();
        String email = regEmailField.getText().trim();
        char[] p1 = regPasswordField.getPassword();
        char[] p2 = regConfirmPasswordField.getPassword();
        String pass = new String(p1);
        String confirmPass = new String(p2);
        Arrays.fill(p1, '\0');
        Arrays.fill(p2, '\0');

        String regNo = regNumberField.getText().trim();
        String branch = (String) regBranchCombo.getSelectedItem();
        int gradYear = (Integer) regGradYearSpinner.getValue();
        double cgpa = (Double) regCgpaSpinner.getValue();

        if (!pass.equals(confirmPass)) {
            UIUtil.showError(this, "Passwords do not match. Please re-enter your password.", "Validation Failed");
            return;
        }

        try {
            // Always registers as STUDENT role
            User user = authService.registerStudent(name, email, pass, regNo, branch, gradYear, cgpa);
            UIUtil.showSuccess(this, "Account created successfully! Logging you in...", "Registration Complete");
            authService.login(email, pass);
            mainFrame.showStudentDashboard();
        } catch (ValidationException e) {
            UIUtil.showError(this, e.getMessage(), "Validation Failed");
        } catch (Exception e) {
            UIUtil.showError(this, "Registration failed: " + e.getMessage(), "Registration Error");
        }
    }
}