package com.zoo.ui;

import com.zoo.auth.LoginService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginPanel extends JFrame {

    // ── Fields ───────────────────────────────────────────────
    // Callback invoked by Main.java after a successful login
    private Runnable onLoginSuccess;

    // Stored after login so Main can retrieve them if needed
    private String loggedInUsername;
    private String loggedInRole;

    // Swing components that are referenced across methods
    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;
    private JButton        loginButton;

    public void setOnLoginSuccess(Runnable callback) {
        this.onLoginSuccess = callback;
    }

    // ── Constructor ──────────────────────────────────────────
    // STEP 1 (called from Main.java):
    //   Receives a Runnable that opens MainFrame on success,
    //   then delegates all UI construction to buildUI().
    public LoginPanel() {
        buildUI();
    }

    // ── Accessors ────────────────────────────────────────────
    // Available to Main after the login window closes
    public String getLoggedInUsername() { return loggedInUsername; }
    public String getLoggedInRole()     { return loggedInRole;     }

    // ────────────────────────────────────────────────────────
    //  STEP 2 – BUILD THE FRAME
    //  Sets window properties and assembles the three layout
    //  zones (header / centre card / footer).
    // ────────────────────────────────────────────────────────
    private void buildUI() {
        setTitle("Zoo Management System – Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Open maximised – same behaviour as MainFrame
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setIconImage(ZooTheme.createPawPrintIcon(32).getImage());

        // ── Root panel: green diagonal gradient (same as MainFrame) ──
        GradientPanel root = new GradientPanel(
                new Color(200, 230, 201),   // top-left light green
                new Color(139, 195, 74));   // bottom-right vivid green
        root.setLayout(new BorderLayout());

        // NORTH – Reuse the exact same HeaderPanel as the main app
        // so the branding is identical on the login screen
        root.add(new HeaderPanel(), BorderLayout.NORTH);

        // CENTER – White rounded card containing the login form
        root.add(buildCentreCard(), BorderLayout.CENTER);

        // SOUTH – Thin dark-green footer bar with copyright text
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(ZooTheme.PRIMARY_DEEP_GREEN);
        JLabel footerLabel = new JLabel("© Zoo Management System");
        footerLabel.setForeground(new Color(200, 230, 200));
        footerLabel.setFont(ZooTheme.BODY_FONT);
        footer.add(footerLabel);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ────────────────────────────────────────────────────────
    //  STEP 3 – BUILD THE LOGIN CARD
    //  A white rounded rectangle centred in the gradient area.
    //  Uses GridBagLayout on the outer panel so the card stays
    //  centred regardless of window size.
    // ────────────────────────────────────────────────────────
    private JPanel buildCentreCard() {

        // Outer wrapper: GridBagLayout centres the card both
        // horizontally and vertically in whatever space is available
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);   // let the gradient show through

        // ── White card with custom rounded painting ───────────
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                // Draw the rounded white background BEFORE Swing
                // renders child components on top of it
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 240)); // semi-transparent white
                g2.fill(new RoundRectangle2D.Double(
                        0, 0, getWidth(), getHeight(), 24, 24));
                g2.dispose();
                super.paintComponent(g); // let Swing paint children
            }
        };
        card.setOpaque(false);

        // BoxLayout stacks children top-to-bottom inside the card.
        // LEFT_ALIGNMENT on form rows makes fields stretch to the
        // full card width — the title/icon remain CENTER_ALIGNMENT.
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 50, 40, 50));
        card.setPreferredSize(new Dimension(440, 480));

        // ── Paw icon – centred decoratively at the top ────────
        JLabel iconLabel = new JLabel(ZooTheme.createPawPrintIcon(64));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── "Welcome Back" heading – centred ──────────────────
        JLabel title = new JLabel("Welcome Back");
        title.setFont(ZooTheme.HEADER_FONT);
        title.setForeground(ZooTheme.PRIMARY_DEEP_GREEN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Sub-heading – centred ─────────────────────────────
        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(ZooTheme.BODY_FONT);
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Username section ──────────────────────────────────
        // Both label and field use LEFT_ALIGNMENT so they sit
        // flush against the left edge of the card (not centred).
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(ZooTheme.BODY_FONT);
        userLabel.setForeground(ZooTheme.TEXT_DARK);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        styleTextField(usernameField); // LEFT_ALIGNMENT set inside

        // ── Password section ──────────────────────────────────
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(ZooTheme.BODY_FONT);
        passLabel.setForeground(ZooTheme.TEXT_DARK);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        styleTextField(passwordField); // LEFT_ALIGNMENT set inside

        // Pressing Enter in either field triggers login
        // so the user doesn't have to reach for the mouse
        KeyAdapter enterKey = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) attemptLogin();
            }
        };
        usernameField.addKeyListener(enterKey);
        passwordField.addKeyListener(enterKey);

        // ── Error label ───────────────────────────────────────
        // Starts with a blank space to reserve vertical room;
        // populated with red text by showError() on failure.
        errorLabel = new JLabel(" ");
        errorLabel.setFont(ZooTheme.BODY_FONT);
        errorLabel.setForeground(new Color(200, 30, 30));
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Login button ──────────────────────────────────────
        // Uses ZooTheme.createStyledButton() for consistent styling:
        // green background, white text, rounded border, hover effect.
        loginButton = ZooTheme.createStyledButton("Login");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.addActionListener(e -> attemptLogin());

        // ── Assemble card top-to-bottom ───────────────────────
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));
        card.add(userLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(16));
        card.add(passLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(10));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(loginButton);

        outer.add(card); // GridBagLayout centres the card automatically
        return outer;
    }

    // ────────────────────────────────────────────────────────
    //  HELPER – styleTextField
    //  Applies ZooTheme-consistent styling to both the username
    //  and password fields.
    //  • LEFT_ALIGNMENT + MAX_VALUE width → field spans full card width
    //  • Green border from ZooTheme colour palette
    // ────────────────────────────────────────────────────────
    private void styleTextField(JTextField field) {
        field.setFont(ZooTheme.BODY_FONT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT); // left-aligned, NOT centred
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ZooTheme.PRIMARY_LEAF_GREEN, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setBackground(Color.WHITE);
        field.setForeground(ZooTheme.TEXT_DARK);
        field.setCaretColor(ZooTheme.PRIMARY_DEEP_GREEN);
    }

    // ────────────────────────────────────────────────────────
    //  STEP 4 – ATTEMPT LOGIN
    //  Called when the Login button is clicked or Enter pressed.
    //
    //  Flow:
    //    a) Basic blank-field validation (fast, runs on EDT)
    //    b) Disable button + show "Signing in…" feedback
    //    c) Hand off to SwingWorker so SQL doesn't block the UI
    //    d) SwingWorker.done() runs back on EDT:
    //         SUCCESS → dispose this window → run onLoginSuccess
    //         FAILURE → show red error, re-enable button
    // ────────────────────────────────────────────────────────
    private void attemptLogin() {

        // a) Read and validate inputs – runs on the Event Dispatch Thread
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        // b) Immediate visual feedback while the check runs in the background
        loginButton.setEnabled(false);
        loginButton.setText("Signing in…");
        errorLabel.setText(" ");

        // c) Worker thread – prevents the EDT from blocking on a SQL query
        SwingWorker<LoginService.LoginResult, Void> worker = new SwingWorker<>() {

            // Runs on a worker thread (NOT the EDT)
            @Override
            protected LoginService.LoginResult doInBackground() {
                // LoginService checks SQL Server first;
                // if unavailable it falls back to in-memory credentials
                return LoginService.getInstance().authenticate(username, password);
            }

            // d) Runs back on the EDT once doInBackground() returns
            @Override
            protected void done() {
                try {
                    LoginService.LoginResult result = get(); // retrieve the result

                    if (result.isSuccess()) {
                        // ── SUCCESS PATH ──────────────────────────────
                        loggedInUsername = username;
                        loggedInRole     = result.getRole();
                        dispose();            // close this login window
                        onLoginSuccess.run(); // → new MainFrame() in Main.java

                    } else {
                        // ── FAILURE PATH ──────────────────────────────
                        showError(result.getErrorMessage()); // red message below password
                        passwordField.setText("");           // clear for retry
                        passwordField.requestFocus();
                    }

                } catch (Exception ex) {
                    showError("Unexpected error: " + ex.getMessage());
                } finally {
                    // Always restore the button, success or failure
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                }
            }
        };

        worker.execute(); // start the background thread
    }

    // ────────────────────────────────────────────────────────
    //  HELPER – showError
    //  Displays a red error message below the password field.
    // ────────────────────────────────────────────────────────
    private void showError(String message) {
        errorLabel.setText(message);
    }
}