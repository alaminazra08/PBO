import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * ModernSettings.java
 *
 * TAMPILAN: Modern (Sidebar + Card)
 * FUNGSI: HANYA Mode Terang / Gelap
 * Theme TERSIMPAN via AppTheme
 * (LOGIKA TIDAK DIUBAH)
 */
public class ModernSettings extends JFrame {

    private JPanel sidebar;
    private JPanel content;

    public ModernSettings() {
        setTitle("Pengaturan Aplikasi");
        setSize(920, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        initSidebar();
        initContent();
        applyTheme();

        setVisible(true);
    }

    // ===================== SIDEBAR =====================
    private void initSidebar() {
        sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(260, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(28, 22, 28, 22));

        JLabel title = new JLabel("⚙ Pengaturan");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 26));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(32));

        JButton btnAppearance = createSidebarButton("Tampilan");
        sidebar.add(btnAppearance);

        sidebar.add(Box.createVerticalGlue());

        JButton btnClose = createSidebarButton("Tutup");
        btnClose.addActionListener(e -> dispose());
        sidebar.add(btnClose);

        add(sidebar, BorderLayout.WEST);
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        return btn;
    }

    // ===================== CONTENT =====================
    private void initContent() {
        content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(36, 36, 36, 36));

        JLabel pageTitle = new JLabel("Pengaturan Tampilan");
        pageTitle.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Atur mode terang atau gelap aplikasi");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(pageTitle);
        content.add(Box.createVerticalStrut(6));
        content.add(sub);
        content.add(Box.createVerticalStrut(28));
        content.add(createThemeCard());

        add(content, BorderLayout.CENTER);
    }

    private JPanel createThemeCard() {
        JPanel card = new JPanel(new BorderLayout(20, 20));
        card.setBorder(new EmptyBorder(22, 24, 22, 24));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel label = new JLabel("Mode Tampilan");
        label.setFont(new Font("Segoe UI Semibold", Font.BOLD, 15));

        JComboBox<String> mode = new JComboBox<>(new String[]{"Terang", "Gelap"});
        mode.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mode.setPreferredSize(new Dimension(160, 34));
        mode.setSelectedItem(AppTheme.isDarkMode() ? "Gelap" : "Terang");

        mode.addActionListener(e -> {
            boolean dark = mode.getSelectedItem().equals("Gelap");
            AppTheme.setDarkMode(dark);
            applyTheme();
            repaint();
        });

        card.add(label, BorderLayout.WEST);
        card.add(mode, BorderLayout.EAST);

        return card;
    }

    // ===================== THEME =====================
    private void applyTheme() {
        boolean dark = AppTheme.isDarkMode();

        Color bgMain = AppTheme.bgMain();
        Color bgCard = dark ? new Color(38, 40, 45) : Color.WHITE;
        Color bgSidebar = dark ? new Color(26, 28, 32) : new Color(245, 247, 250);

        getContentPane().setBackground(bgMain);
        sidebar.setBackground(bgSidebar);
        content.setBackground(bgMain);

        for (Component c : sidebar.getComponents()) {
            if (c instanceof JLabel l) {
                l.setForeground(AppTheme.textPrimary());
            }
            if (c instanceof JButton b) {
                b.setBackground(dark ? new Color(58, 60, 66) : Color.WHITE);
                b.setForeground(AppTheme.textPrimary());
            }
        }

        for (Component c : content.getComponents()) {
            if (c instanceof JLabel l) {
                l.setForeground(AppTheme.textPrimary());
            }
            if (c instanceof JPanel p) {
                p.setBackground(bgCard);
                for (Component x : p.getComponents()) {
                    if (x instanceof JLabel l) {
                        l.setForeground(AppTheme.textPrimary());
                    }
                    if (x instanceof JComboBox<?> cb) {
                        cb.setBackground(dark ? new Color(58, 60, 66) : Color.WHITE);
                        cb.setForeground(AppTheme.textPrimary());
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ModernSettings::new);
    }
}
