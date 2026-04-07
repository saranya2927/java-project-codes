import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.net.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import javax.imageio.*;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.plaf.basic.*;

// ═══════════════════════════════════════════════════════════════
//  PROJECT 6 – Online Shopping Cart Simulation
//  Features: Login • Logout • Product Images • Gmail Email • JDBC
// ═══════════════════════════════════════════════════════════════
public class Online_DB {

    // ── DB credentials (instance variables — not static/final) ──
    String DB_URL  = "jdbc:mysql://localhost:3306/onlinedb";
    String DB_USER = "root";
    String DB_PASS = "Shanmukha@2006";

    // ── Gmail SMTP credentials (not static/final) ────────────────
    // Generate App Password: Google Account → Security → 2FA → App Passwords
    String SMTP_FROM     = "shannukommaraju@gmail.com";
    String SMTP_APP_PASS = "bthbixeyoixzpprr";

    // ── Palette ──────────────────────────────────────────────────
    static final Color BG_DARK    = new Color(10,  14,  26);
    static final Color BG_CARD    = new Color(18,  24,  42);
    static final Color BG_ROW_ALT = new Color(22,  30,  52);
    static final Color ACCENT     = new Color(99,  179, 237);
    static final Color ACCENT2    = new Color(154, 117, 255);
    static final Color SUCCESS    = new Color(72,  199, 142);
    static final Color DANGER     = new Color(252,  92,  92);
    static final Color WARNING    = new Color(255, 190,  50);
    static final Color TEXT_PRI   = new Color(230, 236, 255);
    static final Color TEXT_SEC   = new Color(130, 143, 175);
    static final Color BORDER     = new Color(40,   52,  80);

    // ── Product image URLs (index matches pid 1–10) ──────────────
    static final String[] PRODUCT_IMAGES = {
    "",
    "https://m.media-amazon.com/images/I/61bK6PMOC3L._SX679_.jpg",
    "https://images.samsung.com/in/smartphones/galaxy-s26-ultra/buy/kv_exclusive_group_Tablet_in.jpg?imbypass=true",
    "https://www.soundphilereview.com/wp-content/uploads/2022/11/Sony-WH1000XM5-review.jpg",
    "https://rukminim2.flixcart.com/image/1536/1536/xif0q/computer/i/4/s/inspiron-3530-thin-and-light-laptop-dell-original-imahyg9grkcfbnmm.jpeg?q=90",
    "https://m.media-amazon.com/images/I/61ni3t1ryQL._SX679_.jpg",
    "https://m.media-amazon.com/images/I/61SUj2aKoEL._SL1500_.jpg",

    "https://in.jbl.com/dw/image/v2/BFND_PRD/on/demandware.static/-/Sites-masterCatalog_Harman/default/dw4e91d6eb/1_JBL_FLIP6_HERO_BLACK_29391_x2.png?sw=140&sh=140",
    "https://rukminim2.flixcart.com/image/480/640/ksdjma80/monitor/y/j/g/ls27a700nwwxxl-27-ls27a700nwwxxl-samsung-original-imag5ym7xbchn3qu.jpeg?q=90",
    "https://m.media-amazon.com/images/I/61ZEkMXevXL._SL1080_.jpg",
    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSNz7EK2nyG69q5TdpCmKjLWk9JlpifjbcL1w&s"
};

    // ── Shared app-level state ────────────────────────────────────
    static Connection con;
    static String     loggedInEmail = null;

    // ── Singleton instance (so non-static fields are accessible) ─
    static Online_DB app;

    // ════════════════════════════════════════════════════════════
    //  MAIN
    // ════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        app = new Online_DB();   // create instance so instance fields work

        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UIManager.put("OptionPane.background",        BG_CARD);
        UIManager.put("Panel.background",             BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRI);
        UIManager.put("Button.background",            ACCENT);
        UIManager.put("Button.foreground",            BG_DARK);

        SwingUtilities.invokeLater(() -> {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection(app.DB_URL, app.DB_USER, app.DB_PASS);
                new LoginWindow();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "<html><b>Database connection failed!</b><br>" + e.getMessage() + "</html>",
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    // ════════════════════════════════════════════════════════════
    //  LOGIN WINDOW
    // ════════════════════════════════════════════════════════════
    static class LoginWindow extends JFrame {

        JTextField     emailField;
        JPasswordField passField;
        JLabel         statusLbl;
        JLabel         passHintLbl;

        LoginWindow() {
            super("ShopVerse — Login");
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setSize(480, 580);
            setLocationRelativeTo(null);
            setResizable(false);

            JPanel root = new GradientPanel();
            root.setLayout(new GridBagLayout());
            setContentPane(root);
            root.add(buildCard());
            setVisible(true);
        }

        JPanel buildCard() {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(BG_CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(36, 44, 36, 44)));
            card.setPreferredSize(new Dimension(390, 500));

            // Logo
            card.add(centeredLbl("🛍️  ShopVerse", new Font("Segoe UI Emoji", Font.BOLD, 28), ACCENT));
            card.add(Box.createVerticalStrut(4));
            card.add(centeredLbl("Sign in to your account", new Font("Segoe UI", Font.PLAIN, 14), TEXT_SEC));
            card.add(Box.createVerticalStrut(24));
            card.add(thinDivider());
            card.add(Box.createVerticalStrut(20));

            // Email field
            card.add(fieldLbl("📧  Email Address  (@gmail.com only)"));
            card.add(Box.createVerticalStrut(5));
            emailField = placeholderField("yourname@gmail.com");
            card.add(emailField);
            card.add(Box.createVerticalStrut(16));

            // Password field — NO length restriction, user sets their own
            card.add(fieldLbl("🔒  Password"));
            card.add(Box.createVerticalStrut(5));
            passField = new JPasswordField();
            styleComp(passField);
            card.add(passField);
            card.add(Box.createVerticalStrut(4));

            // Live hint: only shows character count, no enforcement
            passHintLbl = new JLabel("  Enter your password");
            passHintLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            passHintLbl.setForeground(TEXT_SEC);
            passHintLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(passHintLbl);
            card.add(Box.createVerticalStrut(20));

            // Live counter — informational only, never blocks
            passField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateHint(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateHint(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { updateHint(); }
                void updateHint() {
                    int len = passField.getPassword().length;
                    if (len == 0) {
                        passHintLbl.setText("  Enter your password");
                        passHintLbl.setForeground(TEXT_SEC);
                    } else if (len < 6) {
                        passHintLbl.setText("  " + len + " characters — too short (min 6)");
                        passHintLbl.setForeground(WARNING);
                    } else {
                        passHintLbl.setText("  " + len + " characters  ✓");
                        passHintLbl.setForeground(SUCCESS);
                    }
                }
            });

            // Buttons
            JButton loginBtn = bigBtn("  Login  →", ACCENT);
            JButton regBtn   = bigBtn("  Create Account", ACCENT2);
            loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            regBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(loginBtn);
            card.add(Box.createVerticalStrut(10));
            card.add(regBtn);
            card.add(Box.createVerticalStrut(14));

            statusLbl = new JLabel(" ");
            statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            statusLbl.setForeground(DANGER);
            statusLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(statusLbl);

            loginBtn.addActionListener(e  -> doLogin());
            regBtn.addActionListener(e    -> doRegister());
            passField.addActionListener(e -> doLogin());
            emailField.addActionListener(e -> passField.requestFocus());
            return card;
        }

        // ── Login Logic ─────────────────────────────────────────
        void doLogin() {
            String email = emailField.getText().trim();
            String pass  = new String(passField.getPassword());

            // Validate @gmail.com
            if (!email.matches("^[A-Za-z0-9+_.-]+@gmail\\.com$")) {
                status("❌  Email must end with @gmail.com", DANGER); return;
            }
            // Only check that password is not empty
            if (pass.isEmpty()) {
                status("❌  Password cannot be empty", DANGER); return;
            }
            // Minimum 6 characters — informational only
            if (pass.length() < 6) {
                status("❌  Password must be at least 6 characters", DANGER); return;
            }

            try {
                PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM Users WHERE email=? AND password=?");
                ps.setString(1, email); ps.setString(2, pass);
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) { status("❌  Invalid email or password", DANGER); return; }
                String name = rs.getString("name");
                loggedInEmail = email;

                // Log login time
                PreparedStatement logPs = con.prepareStatement(
                    "INSERT INTO LoginLog(email, login_time) VALUES(?, NOW())");
                logPs.setString(1, email); logPs.executeUpdate();

                // Always send email — shows result in status bar
                status("⏳  Sending login notification…", ACCENT);
                int passLen = pass.length();
                new Thread(() -> {
                    boolean sent = sendLoginEmail(email, name, passLen);
                    SwingUtilities.invokeLater(() -> {
                        if (sent)
                            status("✅  Login notification sent to " + email, SUCCESS);
                        else
                            status("⚠  Logged in — email failed (check SMTP config)", WARNING);
                    });
                }).start();

                Timer t = new Timer(1500, ev -> { dispose(); new MainWindow(name, email); });
                t.setRepeats(false); t.start();

            } catch (Exception ex) { status("❌  " + ex.getMessage(), DANGER); }
        }

        // ── Register Logic ──────────────────────────────────────
        void doRegister() {
            JPanel form = new JPanel(new GridLayout(4, 2, 8, 12));
            form.setBackground(BG_CARD);

            JTextField     tfName  = darkField(14);
            JTextField     tfEmail = darkField(14);
            JPasswordField tfPass  = new JPasswordField(14); styleComp(tfPass);
            JLabel         hintLbl = new JLabel("  Enter your password");
            hintLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            hintLbl.setForeground(TEXT_SEC);

            // Live counter in register — informational, no enforcement
            tfPass.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e)  { upd(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e)  { upd(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { upd(); }
                void upd() {
                    int l = tfPass.getPassword().length;
                    if (l == 0)      { hintLbl.setText("  Enter your password");      hintLbl.setForeground(TEXT_SEC); }
                    else if (l < 6)  { hintLbl.setText("  " + l + " chars (min 6)"); hintLbl.setForeground(WARNING);  }
                    else             { hintLbl.setText("  " + l + " characters  ✓"); hintLbl.setForeground(SUCCESS);  }
                }
            });

            form.add(fieldLbl("Full Name:"));          form.add(tfName);
            form.add(fieldLbl("Gmail (@gmail.com):")); form.add(tfEmail);
            form.add(fieldLbl("Password:"));           form.add(tfPass);
            form.add(new JLabel(""));                  form.add(hintLbl);

            if (JOptionPane.showConfirmDialog(this, form, "Create Account",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                    != JOptionPane.OK_OPTION) return;

            String name  = tfName.getText().trim();
            String email = tfEmail.getText().trim();
            String pass  = new String(tfPass.getPassword());

            // Validations
            if (!email.matches("^[A-Za-z0-9+_.-]+@gmail\\.com$")) {
                showError("Email must end with @gmail.com"); return;
            }
            if (name.isEmpty()) {
                showError("Name cannot be empty."); return;
            }
            if (pass.isEmpty()) {
                showError("Password cannot be empty."); return;
            }
            if (pass.length() < 6) {
                showError("Password must be at least 6 characters."); return;
            }

            try {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Users(name, email, password) VALUES(?,?,?)");
                ps.setString(1, name); ps.setString(2, email); ps.setString(3, pass);
                ps.executeUpdate();
                status("✅  Account created! You can now login.", SUCCESS);
            } catch (SQLIntegrityConstraintViolationException ex) {
                showError("This email is already registered.");
            } catch (Exception ex) {
                showError("Registration failed: " + ex.getMessage());
            }
        }

        void status(String msg, Color color) {
            statusLbl.setText(msg); statusLbl.setForeground(color);
        }

        JTextField placeholderField(String ph) {
            JTextField tf = new JTextField(); styleComp(tf);
            tf.setText(ph); tf.setForeground(TEXT_SEC);
            tf.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    if (tf.getText().equals(ph)) { tf.setText(""); tf.setForeground(TEXT_PRI); }
                }
                public void focusLost(FocusEvent e) {
                    if (tf.getText().isEmpty()) { tf.setText(ph); tf.setForeground(TEXT_SEC); }
                }
            });
            return tf;
        }

        void styleComp(JComponent c) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            c.setPreferredSize(new Dimension(280, 42));
            c.setBackground(BG_ROW_ALT); c.setForeground(TEXT_PRI);
            Font f = new Font("Segoe UI", Font.PLAIN, 14);
            if (c instanceof JTextField)    { ((JTextField)c).setFont(f);    ((JTextField)c).setCaretColor(ACCENT); }
            if (c instanceof JPasswordField){ ((JPasswordField)c).setFont(f); ((JPasswordField)c).setCaretColor(ACCENT); }
            c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        }

        JLabel centeredLbl(String t, Font f, Color c) {
            JLabel l = new JLabel(t, SwingConstants.CENTER);
            l.setFont(f); l.setForeground(c); l.setAlignmentX(Component.CENTER_ALIGNMENT); return l;
        }
        JLabel fieldLbl(String t) {
            JLabel l = new JLabel(t);
            l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            l.setForeground(TEXT_SEC); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l;
        }
        JSeparator thinDivider() {
            JSeparator s = new JSeparator(); s.setForeground(BORDER);
            s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1)); return s;
        }
    }

    // ════════════════════════════════════════════════════════════
    //  EMAIL SENDER — Jakarta Mail via Gmail SMTP TLS
    //  Always attempts to send — shows pass length in email info
    // ════════════════════════════════════════════════════════════
    static boolean sendLoginEmail(String toEmail, String userName, int passLen) {
        Properties props = new Properties();
        props.put("mail.smtp.host",            "smtp.gmail.com");
        props.put("mail.smtp.port",            "587");
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");

        // Use instance fields via app singleton
        String smtpFrom = app.SMTP_FROM;
        String smtpPass = app.SMTP_APP_PASS;

       Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
    protected jakarta.mail.PasswordAuthentication getPasswordAuthentication() {
        return new jakarta.mail.PasswordAuthentication(smtpFrom, smtpPass);
    }
});

        try {
            String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy  hh:mm a"));

            // Password info row — shows char count, never shown the actual password
            String passInfo = "<span style='color:#e6ecff'>" + passLen + " characters</span>";

            String html =
                "<div style='font-family:Segoe UI,Arial,sans-serif;background:#0a0e1a;" +
                "padding:36px;border-radius:14px;max-width:540px;margin:auto'>" +
                "  <h2 style='color:#63b3ed;margin:0 0 4px;font-size:24px'>🛍️ ShopVerse</h2>" +
                "  <p style='color:#8290af;margin:0 0 28px;font-size:13px'>Online Shopping Cart — JDBC Project</p>" +
                "  <div style='background:#12182a;border-radius:10px;padding:28px;border:1px solid #283450'>" +
                "    <h3 style='color:#48c78e;margin:0 0 14px;font-size:20px'>✅ Login Successful</h3>" +
                "    <p style='color:#e6ecff;margin:0 0 8px;font-size:15px'>Hi <b>" + userName + "</b>,</p>" +
                "    <p style='color:#cdd5e0;margin:0 0 20px'>You have successfully signed in to your ShopVerse account.</p>" +
                "    <table style='width:100%;border-collapse:collapse;font-size:14px'>" +
                "      <tr><td style='color:#8290af;padding:7px 0;width:140px'>Account</td>" +
                "          <td style='color:#e6ecff;padding:7px 0'>" + toEmail + "</td></tr>" +
                "      <tr><td style='color:#8290af;padding:7px 0'>Login Time</td>" +
                "          <td style='color:#e6ecff;padding:7px 0'>" + time + "</td></tr>" +
                "      <tr><td style='color:#8290af;padding:7px 0'>Password Length</td>" +
                "          <td style='padding:7px 0'>" + passInfo + "</td></tr>" +
                "    </table>" +
                "    <div style='margin-top:20px;padding:12px 16px;background:#1e1030;" +
                "border-left:3px solid #fc5c5c;border-radius:4px'>" +
                "      <p style='color:#fc5c5c;margin:0;font-size:13px'>" +
                "⚠ If this wasn't you, please change your password immediately.</p>" +
                "    </div>" +
                "  </div>" +
                "  <p style='color:#283450;font-size:12px;margin-top:22px;text-align:center'>" +
                "ShopVerse • Do not reply to this email</p>" +
                "</div>";

            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(smtpFrom, "ShopVerse"));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            msg.setSubject("✅ Login Successful — ShopVerse");
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(html, "text/html; charset=utf-8");
            Multipart mp = new MimeMultipart();
            mp.addBodyPart(htmlPart);
            msg.setContent(mp);
            Transport.send(msg);
            return true;
        } catch (Exception e) {
            System.err.println("[Email Error] " + e.getMessage());
            return false;
        }
    }

    // ════════════════════════════════════════════════════════════
    //  MAIN WINDOW
    // ════════════════════════════════════════════════════════════
    static class MainWindow extends JFrame {
        String userName, userEmail;

        MainWindow(String name, String email) {
            super("🛒  ShopVerse — Online Shopping Cart");
            this.userName = name; this.userEmail = email;
            setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
            addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) { doLogout(); }
            });
            setSize(1100, 720);
            setLocationRelativeTo(null);
            setBackground(BG_DARK);

            JPanel root = new JPanel(new BorderLayout());
            root.setBackground(BG_DARK);
            setContentPane(root);
            root.add(buildHeader(),    BorderLayout.NORTH);
            root.add(buildTabs(),      BorderLayout.CENTER);
            root.add(buildStatusBar(), BorderLayout.SOUTH);
            setVisible(true);
        }

        JPanel buildHeader() {
            JPanel h = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setPaint(new GradientPaint(
                        0, 0, new Color(20,30,60), getWidth(), 0, new Color(35,20,65)));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            h.setOpaque(false);
            h.setPreferredSize(new Dimension(0, 68));
            h.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));

            JLabel logo = new JLabel("  🛍️  ShopVerse");
            logo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
            logo.setForeground(TEXT_PRI);
            h.add(logo, BorderLayout.WEST);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
            right.setOpaque(false);
            JLabel userLbl = new JLabel("👤  " + userName + "   (" + userEmail + ")");
            userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            userLbl.setForeground(TEXT_SEC);
            right.add(userLbl);
            JButton logoutBtn = fancyBtn("⏏  Logout", DANGER);
            logoutBtn.addActionListener(e -> doLogout());
            right.add(logoutBtn);
            h.add(right, BorderLayout.EAST);
            return h;
        }

        void doLogout() {
            if (JOptionPane.showConfirmDialog(this,
                    "<html>Are you sure you want to <b>logout</b>?</html>",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                PreparedStatement ps = con.prepareStatement(
                    "UPDATE LoginLog SET logout_time=NOW() " +
                    "WHERE email=? AND logout_time IS NULL ORDER BY login_time DESC LIMIT 1");
                ps.setString(1, loggedInEmail); ps.executeUpdate();
            } catch (Exception ignored) {}
            loggedInEmail = null;
            dispose();
            new LoginWindow();
        }

        JTabbedPane buildTabs() {
            JTabbedPane tp = new JTabbedPane(JTabbedPane.TOP);
            tp.setBackground(BG_DARK); tp.setForeground(TEXT_PRI);
            tp.setFont(new Font("Segoe UI", Font.BOLD, 14));
            tp.addTab("📦  Products", new ProductPanel());
            tp.addTab("🛒  Cart",     new CartPanel());
            tp.addTab("🧾  Bill",     new BillPanel());
            tp.setUI(new BasicTabbedPaneUI() {
                @Override protected void installDefaults() {
                    super.installDefaults();
                    highlight = lightHighlight = shadow = darkShadow = focus = BG_DARK;
                }
                @Override protected void paintTabBackground(Graphics g, int tp2,
                        int idx, int x, int y, int w, int h, boolean sel) {
                    Graphics2D g2 = (Graphics2D) g;
                    if (sel) g2.setPaint(new GradientPaint(x,y,ACCENT2,x,y+h,ACCENT));
                    else g2.setColor(BG_CARD);
                    g2.fillRoundRect(x+2, y+2, w-4, h+4, 10, 10);
                }
                @Override protected void paintTabBorder(Graphics g, int tp2, int idx,
                        int x, int y, int w, int h, boolean sel) {}
                @Override protected void paintContentBorder(Graphics g, int tp2, int selIdx) {
                    g.setColor(BORDER);
                    g.drawLine(0, tabAreaInsets.top+maxTabHeight,
                               getWidth(), tabAreaInsets.top+maxTabHeight);
                }
            });
            return tp;
        }

        JPanel buildStatusBar() {
            JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
            bar.setBackground(BG_CARD);
            bar.setBorder(new MatteBorder(1, 0, 0, 0, BORDER));
            JLabel dot = new JLabel("●  Connected to MySQL — onlinedb");
            dot.setFont(new Font("Segoe UI", Font.PLAIN, 12)); dot.setForeground(SUCCESS);
            bar.add(dot);
            JLabel sep = new JLabel("|"); sep.setForeground(BORDER); bar.add(sep);
            JLabel sess = new JLabel("Session: " + userEmail);
            sess.setFont(new Font("Segoe UI", Font.PLAIN, 12)); sess.setForeground(TEXT_SEC);
            bar.add(sess);
            return bar;
        }
    }

    // ════════════════════════════════════════════════════════════
    //  PRODUCT PANEL — image cards
    // ════════════════════════════════════════════════════════════
    static class ProductPanel extends JPanel {

        JPanel    cardGrid;
        JTextField tfPid, tfQty;

        ProductPanel() {
            setLayout(new BorderLayout()); setBackground(BG_DARK);

            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
            toolbar.setBackground(BG_DARK);
            JLabel title = new JLabel("Available Products");
            title.setFont(new Font("Segoe UI", Font.BOLD, 18)); title.setForeground(ACCENT);
            toolbar.add(title);
            JButton refresh = fancyBtn("↻ Refresh", ACCENT2);
            refresh.addActionListener(e -> loadCards()); toolbar.add(refresh);
            add(toolbar, BorderLayout.NORTH);

            cardGrid = new JPanel(new GridLayout(0, 3, 14, 14));
            cardGrid.setBackground(BG_DARK);
            cardGrid.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            JScrollPane sp = new JScrollPane(cardGrid);
            sp.setBorder(BorderFactory.createEmptyBorder());
            sp.getViewport().setBackground(BG_DARK);
            sp.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
                @Override protected void configureScrollBarColors() { thumbColor=ACCENT2; trackColor=BG_DARK; }
            });
            add(sp, BorderLayout.CENTER);
            add(buildAddBar(), BorderLayout.SOUTH);
            loadCards();
        }

        JPanel buildAddBar() {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            p.setBackground(BG_CARD); p.setBorder(new MatteBorder(1,0,0,0,BORDER));
            p.add(label("Product ID:")); tfPid = darkField(6); p.add(tfPid);
            p.add(label("Quantity:"));   tfQty = darkField(5); p.add(tfQty);
            JButton btn = fancyBtn("+ Add to Cart", SUCCESS);
            btn.addActionListener(e -> {
                try {
                    addToCart(Integer.parseInt(tfPid.getText().trim()),
                              Integer.parseInt(tfQty.getText().trim()));
                    tfPid.setText(""); tfQty.setText("");
                } catch (NumberFormatException ex) { showError("Enter valid numbers.");
                } catch (Exception ex) { showError(ex.getMessage()); }
            });
            p.add(btn); return p;
        }

        void loadCards() {
            cardGrid.removeAll();
            try {
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM Product ORDER BY pid");
                while (rs.next()) {
                    int    pid   = rs.getInt("pid");
                    String pname = rs.getString("pname");
                    double price = rs.getDouble("price");
                    int    stock = rs.getInt("stock");
                    cardGrid.add(buildProductCard(pid, pname, price, stock));
                }
            } catch (Exception ex) { showError(ex.getMessage()); }
            cardGrid.revalidate(); cardGrid.repaint();
        }

        JPanel buildProductCard(int pid, String pname, double price, int stock) {
            JPanel card = new JPanel(new BorderLayout(0, 0));
            card.setBackground(BG_CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(0, 0, 10, 0)));

            // Image label
            JLabel imgLbl = new JLabel("", SwingConstants.CENTER);
            imgLbl.setPreferredSize(new Dimension(0, 160));
            imgLbl.setBackground(BG_ROW_ALT); imgLbl.setOpaque(true);
            imgLbl.setText("⏳ Loading…");
            imgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            imgLbl.setForeground(TEXT_SEC);
            card.add(imgLbl, BorderLayout.NORTH);

            new Thread(() -> {
                ImageIcon icon = loadImage(pid);
                SwingUtilities.invokeLater(() -> {
                    if (icon != null) { imgLbl.setIcon(icon); imgLbl.setText(""); }
                    else              { imgLbl.setText("🖼 No Image"); imgLbl.setForeground(TEXT_SEC); }
                });
            }).start();

            // Info
            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setBackground(BG_CARD);
            info.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));

            JLabel idLbl = new JLabel("ID: " + pid);
            idLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            idLbl.setForeground(ACCENT2); idLbl.setAlignmentX(LEFT_ALIGNMENT);

            JLabel nameLbl = new JLabel("<html><b>" + wrapText(pname, 22) + "</b></html>");
            nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            nameLbl.setForeground(TEXT_PRI); nameLbl.setAlignmentX(LEFT_ALIGNMENT);

            JLabel priceLbl = new JLabel("₹ " + String.format("%,.2f", price));
            priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            priceLbl.setForeground(SUCCESS); priceLbl.setAlignmentX(LEFT_ALIGNMENT);

            Color  stockColor = stock > 10 ? SUCCESS : stock > 0 ? WARNING : DANGER;
            String stockTxt   = stock > 0  ? "Stock: " + stock : "Out of Stock";
            JLabel stockLbl   = new JLabel(stockTxt);
            stockLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            stockLbl.setForeground(stockColor); stockLbl.setAlignmentX(LEFT_ALIGNMENT);

            JButton addBtn = fancyBtn("+ Add to Cart", stock > 0 ? ACCENT : TEXT_SEC);
            addBtn.setEnabled(stock > 0);
            addBtn.setAlignmentX(LEFT_ALIGNMENT);
            addBtn.addActionListener(e -> {
                tfPid.setText(String.valueOf(pid));
                tfQty.setText("1");
                tfQty.requestFocus();
            });

            info.add(idLbl);
            info.add(Box.createVerticalStrut(4));
            info.add(nameLbl);
            info.add(Box.createVerticalStrut(6));
            info.add(priceLbl);
            info.add(Box.createVerticalStrut(4));
            info.add(stockLbl);
            info.add(Box.createVerticalStrut(8));
            info.add(addBtn);
            card.add(info, BorderLayout.CENTER);
            return card;
        }

        ImageIcon loadImage(int pid) {
            if (pid < 1 || pid >= PRODUCT_IMAGES.length) return null;
            String url = PRODUCT_IMAGES[pid];
            if (url == null || url.isEmpty()) return null;
            try {
                URL u = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) u.openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                conn.setConnectTimeout(5000); conn.setReadTimeout(5000);
                BufferedImage img = ImageIO.read(conn.getInputStream());
                if (img == null) return null;
                Image scaled = img.getScaledInstance(240, 155, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            } catch (Exception e) { return null; }
        }

        void addToCart(int pid, int qty) throws Exception {
            PreparedStatement chk = con.prepareStatement("SELECT stock FROM Product WHERE pid=?");
            chk.setInt(1, pid); ResultSet rs = chk.executeQuery();
            if (!rs.next()) { showError("Product ID " + pid + " not found!"); return; }
            int stock = rs.getInt("stock");
            if (qty > stock) { showError("Only " + stock + " units in stock!"); return; }

            PreparedStatement ex = con.prepareStatement("SELECT quantity FROM Cart WHERE pid=?");
            ex.setInt(1, pid); ResultSet er = ex.executeQuery();
            if (er.next()) {
                PreparedStatement u = con.prepareStatement("UPDATE Cart SET quantity=? WHERE pid=?");
                u.setInt(1, er.getInt("quantity")+qty); u.setInt(2, pid); u.executeUpdate();
            } else {
                PreparedStatement i = con.prepareStatement("INSERT INTO Cart(pid,quantity) VALUES(?,?)");
                i.setInt(1, pid); i.setInt(2, qty); i.executeUpdate();
            }
            PreparedStatement d = con.prepareStatement("UPDATE Product SET stock=stock-? WHERE pid=?");
            d.setInt(1, qty); d.setInt(2, pid); d.executeUpdate();
            showSuccess("✅  " + qty + " unit(s) of product #" + pid + " added to cart!");
            loadCards();
        }

        String wrapText(String s, int w) {
            if (s.length() <= w) return s;
            int idx = s.lastIndexOf(' ', w);
            return idx > 0 ? s.substring(0, idx) + "<br>" + s.substring(idx+1) : s;
        }
    }

    // ════════════════════════════════════════════════════════════
    //  CART PANEL
    // ════════════════════════════════════════════════════════════
    static class CartPanel extends JPanel {
        DefaultTableModel model;
        JLabel totalLbl;

        CartPanel() {
            setLayout(new BorderLayout()); setBackground(BG_DARK);
            JPanel tb = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
            tb.setBackground(BG_DARK);
            JLabel title = new JLabel("Your Shopping Cart");
            title.setFont(new Font("Segoe UI", Font.BOLD, 18)); title.setForeground(ACCENT); tb.add(title);
            JButton r  = fancyBtn("↻ Refresh", ACCENT2); r.addActionListener(e  -> load());   tb.add(r);
            JButton rm = fancyBtn("✕ Remove",  DANGER);  rm.addActionListener(e -> remove()); tb.add(rm);
            JButton cl = fancyBtn("🗑 Clear",   DANGER);  cl.addActionListener(e -> clear());  tb.add(cl);
            add(tb, BorderLayout.NORTH);

            model = new DefaultTableModel(
                new String[]{"Cart ID","PID","Product","Unit Price (₹)","Qty","Subtotal (₹)"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            add(styledScroll(styledTable(model)), BorderLayout.CENTER);

            JPanel sum = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
            sum.setBackground(BG_CARD); sum.setBorder(new MatteBorder(1,0,0,0, BORDER));
            totalLbl = new JLabel("Total: ₹ 0.00");
            totalLbl.setFont(new Font("Segoe UI", Font.BOLD, 16)); totalLbl.setForeground(SUCCESS);
            sum.add(totalLbl); add(sum, BorderLayout.SOUTH);

            model.addTableModelListener(e -> {
                double t = 0;
                for (int i = 0; i < model.getRowCount(); i++)
                    try { t += Double.parseDouble(model.getValueAt(i,5).toString()); } catch (Exception ig) {}
                totalLbl.setText(String.format("Total: ₹ %.2f", t));
            });
            load();
        }

        void load() {
            model.setRowCount(0);
            try {
                ResultSet rs = con.createStatement().executeQuery(
                    "SELECT c.cart_id,c.pid,p.pname,p.price,c.quantity,(p.price*c.quantity) AS sub " +
                    "FROM Cart c JOIN Product p ON c.pid=p.pid");
                while (rs.next()) model.addRow(new Object[]{
                    rs.getInt("cart_id"), rs.getInt("pid"), rs.getString("pname"),
                    String.format("%.2f", rs.getDouble("price")), rs.getInt("quantity"),
                    String.format("%.2f", rs.getDouble("sub"))});
            } catch (Exception ex) { showError(ex.getMessage()); }
        }

        void remove() {
            String s = JOptionPane.showInputDialog(this, "Enter Cart ID to remove:");
            if (s == null || s.trim().isEmpty()) return;
            try {
                int id = Integer.parseInt(s.trim());
                PreparedStatement g = con.prepareStatement("SELECT pid,quantity FROM Cart WHERE cart_id=?");
                g.setInt(1, id); ResultSet rs = g.executeQuery();
                if (rs.next()) {
                    PreparedStatement u = con.prepareStatement("UPDATE Product SET stock=stock+? WHERE pid=?");
                    u.setInt(1, rs.getInt("quantity")); u.setInt(2, rs.getInt("pid")); u.executeUpdate();
                }
                con.prepareStatement("DELETE FROM Cart WHERE cart_id=" + id).executeUpdate();
                load(); showSuccess("Item removed.");
            } catch (Exception ex) { showError(ex.getMessage()); }
        }

        void clear() {
            if (JOptionPane.showConfirmDialog(this, "Clear cart and restore stock?",
                    "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                ResultSet rs = con.createStatement().executeQuery("SELECT pid,quantity FROM Cart");
                while (rs.next()) {
                    PreparedStatement u = con.prepareStatement("UPDATE Product SET stock=stock+? WHERE pid=?");
                    u.setInt(1, rs.getInt("quantity")); u.setInt(2, rs.getInt("pid")); u.executeUpdate();
                }
                con.createStatement().executeUpdate("DELETE FROM Cart");
                load(); showSuccess("Cart cleared!");
            } catch (Exception ex) { showError(ex.getMessage()); }
        }
    }

    // ════════════════════════════════════════════════════════════
    //  BILL PANEL
    // ════════════════════════════════════════════════════════════
    static class BillPanel extends JPanel {
        JTextArea billArea;

        BillPanel() {
            setLayout(new BorderLayout()); setBackground(BG_DARK);
            JPanel tb = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
            tb.setBackground(BG_DARK);
            JLabel title = new JLabel("Generate Bill");
            title.setFont(new Font("Segoe UI", Font.BOLD, 18)); title.setForeground(ACCENT); tb.add(title);
            tb.add(label("Coupon:"));
            JTextField cf = darkField(10);
            cf.setToolTipText("SAVE10=10%  SAVE20=20%  FLAT50=₹50 flat");
            tb.add(cf);
            JButton g = fancyBtn("🧾 Generate Bill",  SUCCESS);
            JButton s = fancyBtn("💾 Save to Orders", ACCENT2);
            tb.add(g); tb.add(s); add(tb, BorderLayout.NORTH);

            billArea = new JTextArea();
            billArea.setFont(new Font("Courier New", Font.PLAIN, 14));
            billArea.setBackground(BG_CARD); billArea.setForeground(TEXT_PRI);
            billArea.setEditable(false);
            billArea.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
            JScrollPane sp = new JScrollPane(billArea);
            sp.setBorder(BorderFactory.createLineBorder(BORDER));
            sp.getViewport().setBackground(BG_CARD);
            add(sp, BorderLayout.CENTER);

            g.addActionListener(e -> gen(cf.getText().trim()));
            s.addActionListener(e -> save());
        }

        void gen(String coupon) {
            billArea.setText("");
            StringBuilder sb = new StringBuilder();
            double sub = 0, disc = 0, flat = 0;
            sb.append("╔══════════════════════════════════════════════════╗\n");
            sb.append("║          S H O P V E R S E  —  INVOICE          ║\n");
            sb.append("╠══════════════════════════════════════════════════╣\n");
            sb.append(String.format("%-30s %10s %8s\n","  Product","Unit Price","Qty  Subtotal"));
            sb.append("╠══════════════════════════════════════════════════╣\n");
            try {
                ResultSet rs = con.createStatement().executeQuery(
                    "SELECT p.pname,p.price,c.quantity,(p.price*c.quantity) AS s " +
                    "FROM Cart c JOIN Product p ON c.pid=p.pid");
                boolean empty = true;
                while (rs.next()) {
                    empty = false; double sv = rs.getDouble("s"); sub += sv;
                    sb.append(String.format("  %-27s  ₹%8.2f  %3d  ₹%9.2f\n",
                        truncate(rs.getString("pname"),27), rs.getDouble("price"),
                        rs.getInt("quantity"), sv));
                }
                if (empty) { billArea.setText("  ⚠  Cart is empty!"); return; }
            } catch (Exception ex) { showError(ex.getMessage()); return; }

            sb.append("╠══════════════════════════════════════════════════╣\n");
            sb.append(String.format("  %-40s ₹%9.2f\n","Sub-total:", sub));
            switch (coupon.toUpperCase()) {
                case "SAVE10": disc = sub*0.10;
                    sb.append(String.format("  %-40s -₹%8.2f\n","Coupon SAVE10 (10% off):", disc)); break;
                case "SAVE20": disc = sub*0.20;
                    sb.append(String.format("  %-40s -₹%8.2f\n","Coupon SAVE20 (20% off):", disc)); break;
                case "FLAT50": flat = 50;
                    sb.append(String.format("  %-40s -₹%8.2f\n","Coupon FLAT50 (₹50 flat):", flat)); break;
                default:
                    if (!coupon.isEmpty()) sb.append("  ⚠ Invalid coupon — no discount.\n");
            }
            double gst = sub*0.18, total = sub - disc - flat + gst;
            sb.append(String.format("  %-40s  ₹%9.2f\n","GST (18%):", gst));
            sb.append("╠══════════════════════════════════════════════════╣\n");
            sb.append(String.format("  %-40s  ₹%9.2f\n","TOTAL PAYABLE:", total));
            sb.append("╚══════════════════════════════════════════════════╝\n");
            sb.append("\n     Thank you for shopping with ShopVerse! 🛍️\n");
            billArea.setText(sb.toString());
        }

        void save() {
            if (billArea.getText().isEmpty()) { showError("Generate a bill first!"); return; }
            try {
                ResultSet rs = con.createStatement().executeQuery(
                    "SELECT SUM(p.price*c.quantity) AS t FROM Cart c JOIN Product p ON c.pid=p.pid");
                double total = rs.next() ? rs.getDouble("t") : 0;
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Orders(order_date,total_amount) VALUES(NOW(),?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setDouble(1, total); ps.executeUpdate();
                ResultSet k = ps.getGeneratedKeys(); int oid = k.next() ? k.getInt(1) : -1;
                ResultSet items = con.createStatement().executeQuery(
                    "SELECT pid,quantity,(SELECT price FROM Product WHERE pid=c.pid) AS price FROM Cart c");
                PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO OrderItems(order_id,pid,quantity,unit_price) VALUES(?,?,?,?)");
                while (items.next()) {
                    ins.setInt(1, oid); ins.setInt(2, items.getInt("pid"));
                    ins.setInt(3, items.getInt("quantity")); ins.setDouble(4, items.getDouble("price"));
                    ins.executeUpdate();
                }
                con.createStatement().executeUpdate("DELETE FROM Cart");
                showSuccess("✅  Order #" + oid + " saved!  Total: ₹" + String.format("%.2f", total));
            } catch (Exception ex) { showError(ex.getMessage()); }
        }
    }

    // ════════════════════════════════════════════════════════════
    //  GRADIENT PANEL
    // ════════════════════════════════════════════════════════════
    static class GradientPanel extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(
                0, 0, new Color(10,14,26), getWidth(), getHeight(), new Color(30,15,55)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(99,179,237, 18)); g2.fillOval(-80,-80, 300, 300);
            g2.setColor(new Color(154,117,255,14)); g2.fillOval(getWidth()-180, getHeight()-180, 320, 320);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  SHARED UI HELPERS
    // ════════════════════════════════════════════════════════════
    static JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(isRowSelected(row) ? new Color(60,80,140) :
                                (row%2==0 ? BG_CARD : BG_ROW_ALT));
                c.setForeground(TEXT_PRI); return c;
            }
        };
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14)); t.setRowHeight(32);
        t.setShowGrid(false); t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(BG_CARD); t.setForeground(TEXT_PRI);
        t.setSelectionBackground(new Color(60,80,140)); t.setSelectionForeground(Color.WHITE);
        t.setBorder(BorderFactory.createEmptyBorder());
        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(25,35,65)); h.setForeground(ACCENT);
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));
        h.setBorder(new MatteBorder(0,0,2,0, ACCENT)); h.setReorderingAllowed(false);
        DefaultTableCellRenderer c = new DefaultTableCellRenderer();
        c.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < model.getColumnCount(); i++)
            t.getColumnModel().getColumn(i).setCellRenderer(c);
        return t;
    }

    static JScrollPane styledScroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { thumbColor=ACCENT2; trackColor=BG_CARD; }
        });
        return sp;
    }

    static JButton fancyBtn(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? color.darker() :
                          getModel().isRollover() ? color.brighter() : color;
                g2.setPaint(new GradientPaint(0,0,c.brighter(),0,getHeight(),c.darker()));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13)); btn.setForeground(BG_DARK);
        btn.setOpaque(false); btn.setContentAreaFilled(false); btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7,16,7,16));
        return btn;
    }

    static JButton bigBtn(String text, Color color) {
        JButton btn = fancyBtn(text, color);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setPreferredSize(new Dimension(280, 44));
        btn.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));
        return btn;
    }

    static JTextField darkField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(BG_ROW_ALT); tf.setForeground(TEXT_PRI); tf.setCaretColor(ACCENT);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14)); l.setForeground(TEXT_SEC); return l;
    }

    static String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max-1) + "…" : s;
    }

    static void showError(String msg) {
        JOptionPane.showMessageDialog(null, "<html><b>" + msg + "</b></html>",
            "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void showSuccess(String msg) {
        JOptionPane.showMessageDialog(null, "<html>" + msg + "</html>",
            "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}