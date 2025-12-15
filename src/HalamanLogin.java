import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class HalamanLogin extends JFrame {

    private JButton loginButton;

    // ===============================
    // ANIMASI SHUTTLECOCK (ASLI)
    // ===============================
    private int posY = 0;
    private boolean turun = true;
    private Timer animTimer;
    private Image shuttlecock;

    // ===============================
    // LOADING ANIMATION (ASLI)
    // ===============================
    private JPanel loadingPanel;
    private float alpha = 0f;
    private int offsetY = 30;
    private int progress = 0;

    public HalamanLogin() {

        setTitle("Badminton App - Login");
        setSize(820, 600);
        setMinimumSize(new Dimension(700, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // =============================================================
        // BACKGROUND IMAGE (ASLI)
        // =============================================================
        JPanel background = new JPanel() {
            Image bg;
            {
                try {
                    bg = new ImageIcon(getClass().getResource("/assets/gambar1.jpg")).getImage();
                } catch (Exception e) {
                    System.out.println("❌ BACKGROUND NOT FOUND");
                }
            }

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bg != null) {
                    g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        background.setLayout(new GridBagLayout());

        // =============================================================
        // FROSTED GLASS CARD (ASLI)
        // =============================================================
        PremiumCard card = new PremiumCard(28);
        card.setPreferredSize(new Dimension(470, 430));
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(38, 38, 38, 38));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(14, 14, 14, 14);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // =============================================================
        // PANEL ANIMASI SHUTTLECOCK (ASLI)
        // =============================================================
        JPanel animPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (shuttlecock != null) {
                    g.drawImage(shuttlecock, 60, posY, 80, 80, this);
                }
            }
        };
        animPanel.setOpaque(false);
        animPanel.setPreferredSize(new Dimension(120, 100));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        card.add(animPanel, gbc);

        animTimer = new Timer(25, e -> {
            if (turun) {
                posY += 2;
                if (posY >= 40) turun = false;
            } else {
                posY -= 2;
                if (posY <= 0) turun = true;
            }
            animPanel.repaint();
        });
        animTimer.start();

        // =============================================================
        // TITLE (ASLI)
        // =============================================================
        JLabel title = new JLabel("Welcome to Badminton Arena");
        title.setFont(new Font("Poppins", Font.BOLD, 26));
        title.setForeground(new Color(15, 23, 42));

        gbc.gridy = 2;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        // =============================================================
        // USERNAME FIELD (ANIMASI BARU)
        // =============================================================
        gbc.gridy = 3;
        ModernInputField usernameInput =
                new ModernInputField("Username", "👤", false);
        card.add(usernameInput, gbc);

        // =============================================================
        // PASSWORD FIELD (ANIMASI BARU)
        // =============================================================
        gbc.gridy = 4;
        ModernInputField passwordInput =
                new ModernInputField("Password", "🔒", true);
        card.add(passwordInput, gbc);

        // =============================================================
        // LOGIN BUTTON (ASLI)
        // =============================================================
        gbc.gridy = 5;
        loginButton = premiumButton("LOGIN");
        loginButton.addActionListener(e -> {
            String username = usernameInput.getText().trim();
            String password = passwordInput.getText();

            if (loginUser(username, password)) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose();
                new HalamanUtama();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!");
            }
        });
        card.add(loginButton, gbc);

        background.add(card);

        // =============================================================
        // LOADING SCREEN (ASLI)
        // =============================================================
        loadingPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(10, 15, 30),
                        0, getHeight(), new Color(25, 55, 110));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                float safeAlpha = Math.max(0f, Math.min(alpha, 1f));
                g2.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER, safeAlpha));

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Poppins", Font.BOLD, 36));
                String t = "BADMINTON ARENA";
                int x = (getWidth() - g2.getFontMetrics().stringWidth(t)) / 2;
                int y = getHeight() / 2 - offsetY;
                g2.drawString(t, x, y);

                g2.setFont(new Font("Poppins", Font.PLAIN, 16));
                g2.drawString("Premium Sports Application",
                        (getWidth() - g2.getFontMetrics().stringWidth("Premium Sports Application")) / 2,
                        y + 30);

                g2.setColor(new Color(255, 255, 255, 150));
                g2.fillRoundRect(getWidth() / 2 - 150,
                        getHeight() / 2 + 60,
                        progress, 6, 10, 10);
            }
        };

        Timer anim = new Timer(30, e -> {
            if (alpha < 1f) alpha += 0.03f;
            if (offsetY > 0) offsetY -= 1;
            if (progress < 300) progress += 4;
            loadingPanel.repaint();
        });
        anim.start();

        setContentPane(loadingPanel);
        setVisible(true);

        Timer delay = new Timer(2400, e -> {
            anim.stop();
            setContentPane(background);
            revalidate();
            repaint();
        });
        delay.setRepeats(false);
        delay.start();

        createUsersTableIfNotExists();
    }

    // =============================================================
    // MODERN INPUT FIELD (ANIMASI BARU – TANPA UBAH FUNGSI)
    // =============================================================
    class ModernInputField extends JPanel {

        private JTextField field;
        private String hint;
        private float anim = 0f;
        private boolean focused = false;
        private Timer timer;

        public ModernInputField(String hint, String icon, boolean password) {
            this.hint = hint;
            setLayout(new BorderLayout(10, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 14, 10, 14));

            JLabel iconLbl = new JLabel(icon);
            iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
            iconLbl.setForeground(new Color(100, 116, 139));
            add(iconLbl, BorderLayout.WEST);

            field = password ? new JPasswordField() : new JTextField();
            field.setOpaque(false);
            field.setBorder(null);
            field.setFont(new Font("Poppins", Font.PLAIN, 15));
            field.setCaretColor(Color.BLACK);

            field.addFocusListener(new java.awt.event.FocusAdapter() {
                public void focusGained(java.awt.event.FocusEvent e) {
                    focused = true;
                }
                public void focusLost(java.awt.event.FocusEvent e) {
                    focused = false;
                }
            });

            timer = new Timer(16, e -> {
                if (focused && anim < 1f) anim += 0.08f;
                if (!focused && anim > 0f) anim -= 0.08f;
                anim = Math.max(0f, Math.min(anim, 1f));
                repaint();
            });
            timer.start();

            add(field, BorderLayout.CENTER);
        }

        public String getText() {
            return field instanceof JPasswordField
                    ? new String(((JPasswordField) field).getPassword())
                    : field.getText();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(255, 255, 255, 220));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

            Color start = new Color(203, 213, 225);
            Color end = new Color(0, 149, 230);

            int r = (int) (start.getRed() + (end.getRed() - start.getRed()) * anim);
            int gC = (int) (start.getGreen() + (end.getGreen() - start.getGreen()) * anim);
            int b = (int) (start.getBlue() + (end.getBlue() - start.getBlue()) * anim);

            g2.setColor(new Color(r, gC, b));
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 16, 16);

            if (getText().isEmpty() && !focused) {
                g2.setColor(new Color(148, 163, 184));
                g2.setFont(new Font("Poppins", Font.PLAIN, 13));
                g2.drawString(hint, 44, getHeight() / 2 + 5);
            }
        }
    }

    // ================== COMPONENTS ASLI ==================
    class PremiumCard extends JPanel {
        private int radius;
        public PremiumCard(int radius) {
            this.radius = radius;
            setOpaque(false);
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 16, radius, radius);
            g2.setColor(new Color(255, 255, 255, 195));
            g2.fillRoundRect(0, 0, getWidth() - 16, getHeight() - 16, radius, radius);
        }
    }

    private JButton premiumButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Poppins", Font.BOLD, 17));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(0, 149, 230));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ================== DATABASE ASLI ==================
    private boolean loginUser(String username, String password) {
        try {
            Connection conn = Database.getConnection();
            String q = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement pst = conn.prepareStatement(q);
            pst.setString(1, username);
            pst.setString(2, password);
            return pst.executeQuery().next();
        } catch (Exception e) {
            return false;
        }
    }

    private void createUsersTableIfNotExists() {
        try {
            Connection conn = Database.getConnection();
            conn.createStatement().execute(
                    "CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, password TEXT)");
        } catch (Exception ignored) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HalamanLogin::new);
    }
}
