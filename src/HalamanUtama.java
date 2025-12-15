import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import javax.swing.*;

/**
 * HalamanUtama - Dashboard Owner Badminton
 * Premium Dark Mode + Animasi Shuttlecock
 * (FUNGSI TETAP, HANYA MENAMBAHKAN ANIMASI)
 */
public class HalamanUtama extends JFrame {

    private Connection conn;

    public HalamanUtama(Connection conn) {
        this.conn = conn;
        initComponents();
    }

    public HalamanUtama() {
        this.conn = Database.getConnection();
        initComponents();
    }

    private void initComponents() {
        setTitle("Dashboard Owner Badminton");
        setSize(980, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(920, 600));
        setLayout(new BorderLayout());

        getContentPane().setBackground(new Color(18, 20, 24));

        add(createHeaderPanel(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);

        JLabel title = new JLabel("Dashboard Owner Badminton");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        title.setForeground(new Color(240, 230, 200));
        titleBlock.add(title, BorderLayout.NORTH);

        JLabel subtitle = new JLabel(
                "<html><span style='color:#B0B6C0;'>Kelola seluruh aktivitas lapangan dengan mudah dan cepat</span></html>");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        titleBlock.add(subtitle, BorderLayout.CENTER);

        content.add(titleBlock, BorderLayout.NORTH);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 4, 20, 20));

        cardsGrid.setOpaque(false);
        cardsGrid.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        cardsGrid.add(createCard("Kelola Lapangan", new Color(212, 175, 55), this::iconLapangan,
                () -> SwingUtilities.invokeLater(() -> new HalamanKelolaLapangan(conn))));
        cardsGrid.add(createCard("Kelola Member", new Color(212, 175, 55), this::iconMember,
                () -> SwingUtilities.invokeLater(() -> new HalamanKelolaMember(conn))));
        cardsGrid.add(createCard("Kelola Booking", new Color(212, 175, 55), this::iconBooking,
                () -> SwingUtilities.invokeLater(() -> new HalamanKelolaBooking(conn))));
        cardsGrid.add(createCard("Laporan", new Color(212, 175, 55), this::iconLaporan,
                () -> SwingUtilities.invokeLater(() -> new HalamanLaporanMulti(conn))));
        cardsGrid.add(createCard("Pengaturan", new Color(212, 175, 55), this::iconSettings,
                () -> SwingUtilities.invokeLater(() -> new ModernSettings())));
        cardsGrid.add(createCard("Pesanan Hari Ini", new Color(212, 175, 55), this::iconBooking,
                () -> SwingUtilities.invokeLater(() -> new HalamanPesananHariIni(conn))));


        cardsGrid.add(createCard("Logout", new Color(212, 175, 55), this::iconLogout, () -> {
            int confirm = JOptionPane.showConfirmDialog(
                    HalamanUtama.this,
                    "Apakah Anda yakin ingin logout?",
                    "Konfirmasi Logout",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
                SwingUtilities.invokeLater(HalamanLogin::new);
            }
        }));

        content.add(cardsGrid, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        applyDarkMode();

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                applyDarkMode();
            }
        });

        setVisible(true);
    }

    // ---------------- HEADER + ANIMASI SHUTTLECOCK ----------------
    private JComponent createHeaderPanel() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = getWidth(), h = getHeight();
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, new Color(14, 16, 20), w, 0, new Color(28, 28, 32));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(212, 175, 55, 40));
                g2.fillRoundRect(20, h - 28, w - 40, 10, 20, 20);

                g2.dispose();
            }
        };

        header.setPreferredSize(new Dimension(0, 120));
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        header.setOpaque(false);

        // LEFT SIDE: LOGO + BRAND + ANIMATION
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 18));
        left.setOpaque(false);

        // LOGO CIRCLE
        JPanel logoCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(0, 0, 0, 80));
                g2.fillOval(6, 8, getWidth() - 12, getHeight() - 12);

                g2.setColor(new Color(30, 30, 34));
                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(212, 175, 55));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(3, 3, getWidth() - 6, getHeight() - 6);

                g2.setColor(new Color(212, 175, 55));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(12, getHeight() / 2 + 2, getWidth() - 14, 12);
                g2.drawOval(getWidth() - 34, 8, 20, 20);

                g2.dispose();
            }
        };
        logoCircle.setPreferredSize(new Dimension(78, 78));
        logoCircle.setOpaque(false);

        // BRAND TEXT
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));

        JLabel appName = new JLabel("BADMINTON OWNER");
        appName.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
        appName.setForeground(new Color(245, 240, 220));

        JLabel appTag = new JLabel("Dashboard Management");
        appTag.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appTag.setForeground(new Color(190, 190, 180));

        brand.add(appName);
        brand.add(Box.createVerticalStrut(4));
        brand.add(appTag);

        // ⭐ ANIMASI SHUTTLECOCK
        ShuttlecockAnimation anim = new ShuttlecockAnimation();
        anim.setPreferredSize(new Dimension(120, 80));
        anim.setOpaque(false);

        left.add(logoCircle);
        left.add(brand);
        left.add(anim);  // ← ANIMASI DITEMPEL DI SINI

        header.add(left, BorderLayout.WEST);

        // RIGHT SIDE: PROFILE
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        right.setOpaque(false);

        JLabel welcome = new JLabel("Selamat Datang, Owner");
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcome.setForeground(new Color(220, 215, 190));

        JPanel profile = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(255, 255, 255, 80));
                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(40, 40, 44));
                g2.fillOval(6, 6, getWidth() - 12, getHeight() - 12);

                g2.setColor(new Color(212, 175, 55));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(6, 6, getWidth() - 12, getHeight() - 12);

                g2.setColor(new Color(245, 240, 220));
                g2.setFont(new Font("Segoe UI Semibold", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String initials = "O";
                int w = fm.stringWidth(initials);
                int h = fm.getAscent();
                g2.drawString(initials, (getWidth() - w) / 2, (getHeight() + h) / 2 - 2);

                g2.dispose();
            }
        };
        profile.setPreferredSize(new Dimension(44, 44));
        profile.setOpaque(false);

        right.add(welcome);
        right.add(profile);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    // ---------------- CARD CREATOR (TIDAK DIUBAH) ----------------
    private JPanel createCard(final String label, final Color accent, final IconPainter painter, final Runnable action) {
        CardPanel card = new CardPanel(accent);
        card.setLayout(null);
        card.setPreferredSize(new Dimension(260, 140));

        JPanel iconArea = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                painter.paint(g2, accent);
                g2.dispose();
            }
        };

        iconArea.setOpaque(false);
        iconArea.setBounds(16, 12, 228, 56);
        card.add(iconArea);

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI Semibold", Font.BOLD, 16));
        lbl.setForeground(new Color(230, 224, 200));
        lbl.setBounds(12, 74, 236, 36);
        card.add(lbl);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setHover(true);
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setHover(false);
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });

        return card;
    }

    // ---------------- CardPanel (dark with gold accent + glow on hover) ----------------
    private static class CardPanel extends JPanel {
        private boolean hover = false;
        private final Color accent;

        CardPanel(Color accent) {
            this.accent = accent;
            setOpaque(false);
        }

        void setHover(boolean v) {
            this.hover = v;
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // soft drop shadow (painted behind)
            g2.setColor(new Color(0, 0, 0, hover ? 90 : 60));
            g2.fillRoundRect(6, 10, Math.max(0, w - 12), Math.max(0, h - 12), 18, 18);

            // card body (dark)
            g2.setColor(new Color(26, 28, 32, hover ? 255 : 240));
            g2.fill(new RoundRectangle2D.Double(0, 0, Math.max(0, w - 0), Math.max(0, h - 0), 18, 18));

            // thin inner border (gold tinted)
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(new Color(212, 175, 55, hover ? 180 : 120));
            g2.draw(new RoundRectangle2D.Double(1.5, 1.5, w - 3, h - 3, 18, 18));

            // gold accent bar
            int barW = 80;
            g2.setColor(accent);
            g2.fillRoundRect(12, 10, barW, 8, 6, 6);

            // subtle glow on hover
            if (hover) {
                g2.setColor(new Color(212, 175, 55, 40));
                g2.fillRoundRect(8, 6, w - 16, h - 12, 18, 18);
            }

            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public Insets getInsets() {
            return new Insets(10, 10, 10, 10);
        }
    }

    // ---------------- IconPainter (icons drawn in gold stroke) ----------------
    private interface IconPainter {
        void paint(Graphics2D g2, Color c);
    }

    private void iconLapangan(Graphics2D g2, Color c) {
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(c);
        g2.drawRoundRect(26, 8, 180, 40, 12, 12);
        g2.drawLine(116, 8, 116, 48);
        // small shimmering dots
        g2.fillOval(36, 16, 4, 4);
        g2.fillOval(62, 16, 4, 4);
    }

    private void iconMember(Graphics2D g2, Color c) {
        g2.setColor(c);
        g2.fillOval(90, 6, 44, 44);
        g2.setColor(new Color(255,255,255,60));
        g2.fillOval(102, 18, 12, 12); // highlight
        g2.setColor(c);
        g2.fillRoundRect(70, 46, 104, 18, 18, 18);
    }

    private void iconBooking(Graphics2D g2, Color c) {
        g2.setColor(c);
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(44, 6, 140, 42, 12, 12);
        g2.fillOval(150, 18, 8, 8);
        g2.fillOval(132, 18, 8, 8);
        // tiny clock hand (booking)
        g2.setColor(new Color(255,255,255,90));
        g2.drawLine(140, 14, 146, 22);
    }

    private void iconLaporan(Graphics2D g2, Color c) {
        g2.setColor(c);
        g2.fillRect(62, 18, 12, 24);
        g2.fillRect(92, 12, 12, 30);
        g2.fillRect(122, 6, 12, 36);
        // vertical gold bars with slight highlight
        g2.setColor(new Color(255,255,255,40));
        g2.fillRect(62, 18, 12, 4);
    }

    private void iconSettings(Graphics2D g2, Color c) {
        g2.setColor(c);
        g2.fillOval(72, 14, 20, 20);
        g2.fillOval(120, 14, 20, 20);
        g2.fillRect(96, 10, 10, 32);
        g2.setColor(new Color(255, 255, 255, 120));
        g2.fillOval(96, 18, 12, 12);
    }

    private void iconLogout(Graphics2D g2, Color c) {
        g2.setColor(c);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(60, 8, 120, 40, 12, 12);
        g2.drawLine(136, 18, 164, 28);
        g2.drawLine(136, 38, 164, 28);
        // small arrow head
        g2.fillOval(158, 26, 6, 6);
    }

    // ---------------- ANIMASI SHUTTLECOCK ----------------
    class ShuttlecockAnimation extends JPanel {
        int x = 0;
        int y = 20;
        int dx = 2;

        public ShuttlecockAnimation() {
            Timer timer = new Timer(25, e -> {
                // guard width==0 at startup
                int w = Math.max(1, getWidth());
                x += dx;
                if (x > w - 40 || x < 0) dx *= -1;
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // draw a simple shuttlecock-like shape
            // body
            g2.setColor(new Color(255, 255, 255));
            g2.fillOval(x, y, 18, 18);

            // tail feathers (stylized)
            g2.setColor(new Color(212, 175, 55));
            int[] xs = { x + 4, x + 22, x + 22, x + 4 };
            int[] ys = { y + 6, y + 0, y + 24, y + 18 };
            g2.fillPolygon(xs, ys, 4);

            // outline
            g2.setColor(new Color(255, 255, 255, 180));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawOval(x, y, 18, 18);
        }
    }

    // ---------------- MODE DARK (TIDAK DIUBAH) ----------------
    private void applyDarkMode() {
        Container root = getContentPane();
        root.setBackground(new Color(18, 20, 24));
        applyDarkRecursive(root);
        repaint();
        SwingUtilities.updateComponentTreeUI(this);
    }

    private void applyDarkRecursive(Component comp) {
        if (comp instanceof JPanel) comp.setBackground(new Color(18, 20, 24));
        if (comp instanceof JLabel) comp.setForeground(new Color(230, 225, 200));
        if (comp instanceof JButton) {
            ((JButton) comp).setBackground(new Color(40, 42, 46));
            ((JButton) comp).setForeground(new Color(230, 225, 200));
        }
        if (comp instanceof Container)
            for (Component c : ((Container) comp).getComponents())
                applyDarkRecursive(c);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HalamanUtama::new);
    }
}


