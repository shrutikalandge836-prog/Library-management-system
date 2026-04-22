package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;

/**
 * Login Screen — Smart Library Management System
 *
 * ─────────────────────────────────────────────────────────────
 *  users table:   admin/123 (Admin)  |  member/123 (Member)
 *  members table: Ravi, Priya, Arjun
 *
 *  Flow:
 *  1. Authenticate → users table
 *  2. Admin  → AdminDashboard  (full book + member management)
 *  3. Member → picker popup → MemberDashboard (browse + borrow)
 * ─────────────────────────────────────────────────────────────
 */
public class Login extends JFrame {

    // ── warm parchment + deep mahogany palette ────────────────────────────────
    private static final Color BG_TOP    = new Color(28,  15,   6);
    private static final Color BG_BOT    = new Color(55,  28,   8);
    private static final Color CARD_BG   = new Color(255, 250, 240);
    private static final Color CARD_BDR  = new Color(210, 180, 140);
    private static final Color BTN_BG    = new Color(139,  69,  19);
    private static final Color BTN_HOV   = new Color(101,  50,  12);
    private static final Color FLD_BG    = new Color(255, 248, 235);
    private static final Color FLD_BDR   = new Color(200, 160, 110);
    private static final Color LBL_DARK  = new Color( 60,  30,   8);
    private static final Color LBL_DIM   = new Color(140, 100,  60);
    private static final Color GOLD      = new Color(218, 165,  32);

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JButton        loginButton;

    public Login() {
        setTitle("Smart Library Management System");
        setSize(450, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // gradient background
        JPanel bg = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,BG_TOP,0,getHeight(),BG_BOT));
                g2.fillRect(0,0,getWidth(),getHeight());
                // decorative top line
                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(30,0,30,getHeight());
                g2.drawLine(getWidth()-30,0,getWidth()-30,getHeight());
            }
        };
        bg.setLayout(new GridBagLayout());
        bg.setBorder(new EmptyBorder(28,44,28,44));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx=0; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;

        // ── brand header ──────────────────────────────────────────────────────
        JLabel ico = new JLabel("📚", SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji",Font.PLAIN,54));
        gbc.gridy=0; gbc.insets=new Insets(0,0,2,0);
        bg.add(ico,gbc);

        JLabel h1 = new JLabel("Smart Library CMS", SwingConstants.CENTER);
        h1.setFont(new Font("Georgia",Font.BOLD,22));
        h1.setForeground(new Color(255,235,180));
        gbc.gridy=1; gbc.insets=new Insets(0,0,2,0);
        bg.add(h1,gbc);

        JLabel h2 = new JLabel("Book Management System", SwingConstants.CENTER);
        h2.setFont(new Font("Segoe UI",Font.ITALIC,12));
        h2.setForeground(new Color(200,170,120));
        gbc.gridy=2; gbc.insets=new Insets(0,0,22,0);
        bg.add(h2,gbc);

        // ── login card ────────────────────────────────────────────────────────
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BDR,1,true),
            new EmptyBorder(28,28,28,28)));

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx=0; fc.fill=GridBagConstraints.HORIZONTAL; fc.weightx=1;

        // credential hint
        JLabel hint = new JLabel("<html><center>Admin: <b>admin / 123</b> &nbsp;|&nbsp; Member: <b>member / 123</b></center></html>");
        hint.setFont(new Font("Segoe UI",Font.PLAIN,11));
        hint.setForeground(LBL_DIM);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        fc.gridy=0; fc.insets=new Insets(0,0,18,0);
        card.add(hint,fc);

        // username
        fc.gridy=1; fc.insets=new Insets(0,0,4,0);
        card.add(mkLabel("Username"),fc);
        usernameField = mkField();
        fc.gridy=2; fc.insets=new Insets(0,0,14,0);
        card.add(usernameField,fc);

        // password
        fc.gridy=3; fc.insets=new Insets(0,0,4,0);
        card.add(mkLabel("Password"),fc);
        passwordField = new JPasswordField();
        styleInput(passwordField);
        fc.gridy=4; fc.insets=new Insets(0,0,24,0);
        card.add(passwordField,fc);

        // login button
        loginButton = new JButton("ENTER THE LIBRARY");
        loginButton.setFont(new Font("Georgia",Font.BOLD,14));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(BTN_BG);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setOpaque(true);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(360,44));
        loginButton.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){loginButton.setBackground(BTN_HOV);}
            public void mouseExited (MouseEvent e){loginButton.setBackground(BTN_BG); }
        });
        loginButton.addActionListener(e -> doLogin());
        fc.gridy=5; fc.insets=new Insets(0,0,0,0);
        card.add(loginButton,fc);

        gbc.gridy=3; gbc.insets=new Insets(0,0,0,0);
        bg.add(card,gbc);

        // footer
        JLabel foot = new JLabel("© 2026 Smart Library CMS", SwingConstants.CENTER);
        foot.setFont(new Font("Segoe UI",Font.PLAIN,10));
        foot.setForeground(new Color(130,100,60));
        gbc.gridy=4; gbc.insets=new Insets(14,0,0,0);
        bg.add(foot,gbc);

        add(bg);
        getRootPane().setDefaultButton(loginButton);
        setVisible(true);
    }

    // ── LOGIN LOGIC ───────────────────────────────────────────────────────────
    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty()||password.isEmpty()) {
            err("Please enter both username and password.");
            return;
        }
        loginButton.setEnabled(false);
        loginButton.setText("Connecting…");

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, role FROM users WHERE username=? AND password=?");
            ps.setString(1,username); ps.setString(2,password);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                err("Invalid credentials.\n\nAdmin  → admin / 123\nMember → member / 123");
                resetBtn(); return;
            }

            String role = rs.getString("role");
            dispose();

            if ("Admin".equalsIgnoreCase(role)) {
                new AdminDashboard("Admin");

            } else if ("Member".equalsIgnoreCase(role)) {
                pickMemberAndOpen(conn);
            }

        } catch (SQLException ex) {
            err("DB Error:\n" + ex.getMessage()
                + "\n\nCheck DBConnection.java → PASSWORD field.");
            resetBtn();
        }
    }

    /** Shows a member picker — because one 'member' account covers all members */
    private void pickMemberAndOpen(Connection conn) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, name, email FROM members ORDER BY id");
            ResultSet rs = ps.executeQuery();

            List<Integer> ids   = new ArrayList<>();
            List<String>  names = new ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("id"));
                names.add(rs.getString("name") + "  [" + rs.getString("email") + "]");
            }
            if (ids.isEmpty()) { err("No members found. Run library_setup.sql first."); new Login(); return; }

            String[] opts   = names.toArray(new String[0]);
            String   choice = (String) JOptionPane.showInputDialog(
                null, "Select your member profile:",
                "Member Login", JOptionPane.QUESTION_MESSAGE,
                null, opts, opts[0]);

            if (choice==null) { new Login(); return; }

            int    idx      = names.indexOf(choice);
            int    memberId = ids.get(idx);
            String mName    = choice.split("  \\[")[0];
            new MemberDashboard(mName, memberId);

        } catch (SQLException ex) {
            err("Error loading members: " + ex.getMessage());
            new Login();
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private JLabel mkLabel(String t) {
        JLabel l=new JLabel(t);
        l.setFont(new Font("Segoe UI",Font.BOLD,12));
        l.setForeground(LBL_DARK);
        return l;
    }
    private JTextField mkField() {
        JTextField f=new JTextField();
        styleInput(f); return f;
    }
    private void styleInput(JComponent c) {
        c.setFont(new Font("Segoe UI",Font.PLAIN,13));
        c.setForeground(LBL_DARK);
        c.setBackground(FLD_BG);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FLD_BDR,1),
            new EmptyBorder(8,12,8,12)));
        c.setPreferredSize(new Dimension(360,40));
    }
    private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
    private void resetBtn(){loginButton.setEnabled(true);loginButton.setText("ENTER THE LIBRARY");}

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(Login::new);
    }
}
