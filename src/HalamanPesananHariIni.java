import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class HalamanPesananHariIni extends JFrame {

    private Connection conn;

    // data dari kalender
    private String lapangan;
    private String jam;
    private Date tanggal;

    // UI
    private JTextField txtNama;
    private JLabel lblLapangan, lblTanggal, lblJam, lblHarga;

    // =====================
    // CONSTRUCTOR DARI MENU (AMAN)
    // =====================
    public HalamanPesananHariIni(Connection conn) {
        this.conn = conn;
        showRedirectUI();
    }

    // =====================
    // CONSTRUCTOR DARI KALENDER (UTAMA)
    // =====================
    public HalamanPesananHariIni(
            Connection conn,
            String lapangan,
            String jam,
            Date tanggal
    ) {
        this.conn = conn;
        this.lapangan = lapangan;
        this.jam = jam;
        this.tanggal = tanggal;

        initUI();
        loadHarga();
        setVisible(true);
    }

    // =====================
    // UI JIKA SALAH AKSES
    // =====================
    private void showRedirectUI() {
        setTitle("Pesanan Hari Ini");
        setSize(420, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
        p.setBackground(new Color(18, 20, 24));
        add(p);

        JLabel info = new JLabel(
                "<html><center>" +
                "Pesanan hanya dapat dibuat melalui<br>" +
                "<b>Kalender Lapangan</b>" +
                "</center></html>",
                SwingConstants.CENTER
        );
        info.setForeground(Color.WHITE);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(info, BorderLayout.CENTER);

        JButton btn = new JButton("Buka Kalender Lapangan");
        btn.setBackground(new Color(212, 175, 55));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> {
            dispose();
            new HalamanKalenderLapangan(conn);
        });

        p.add(btn, BorderLayout.SOUTH);
        setVisible(true);
    }

    // =====================
    // UI KONFIRMASI
    // =====================
    private void initUI() {
        setTitle("Konfirmasi Pesanan");
        setSize(480, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(18, 20, 24));
        main.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(main);

        JLabel title = new JLabel("Konfirmasi Pesanan");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 24));
        title.setForeground(new Color(212, 175, 55));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        main.add(title, BorderLayout.NORTH);

        JPanel card = new JPanel(new GridLayout(0, 1, 12, 12));
        card.setBackground(new Color(26, 28, 32));
        card.setBorder(new EmptyBorder(20, 25, 20, 25));
        main.add(card, BorderLayout.CENTER);

        card.add(label("Nama Customer"));
        txtNama = textField();
        card.add(txtNama);

        card.add(label("Lapangan"));
        lblLapangan = valueLabel(lapangan);
        card.add(lblLapangan);

        card.add(label("Tanggal"));
        lblTanggal = valueLabel(tanggal.toString());
        card.add(lblTanggal);

        card.add(label("Jam"));
        lblJam = valueLabel(jam);
        card.add(lblJam);

        card.add(label("Harga"));
        lblHarga = valueLabel("Rp 0");
        card.add(lblHarga);

        JButton btnSimpan = button("Simpan Pesanan");
        btnSimpan.addActionListener(e -> simpanPesanan());

        JButton btnBatal = button("Batal");
        btnBatal.setBackground(new Color(120, 120, 120));
        btnBatal.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnSimpan);
        btnPanel.add(btnBatal);

        main.add(btnPanel, BorderLayout.SOUTH);
    }

    // =====================
    // LOAD HARGA
    // =====================
    private void loadHarga() {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT harga FROM lapangan WHERE nama=?")) {

            ps.setString(1, lapangan);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                lblHarga.setText("Rp " + rs.getInt("harga"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // =====================
    // SIMPAN
    // =====================
    private void simpanPesanan() {

        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama customer wajib diisi!");
            return;
        }

        int harga = Integer.parseInt(lblHarga.getText().replaceAll("\\D+", ""));

        try (PreparedStatement ps = conn.prepareStatement("""
            INSERT INTO booking
            (nama, nama_member, tanggal, lapangan, jam, durasi, total_harga, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """)) {

            ps.setString(1, txtNama.getText());
            ps.setString(2, txtNama.getText()); // FIX NOT NULL
            ps.setString(3, tanggal.toString());
            ps.setString(4, lapangan);
            ps.setString(5, jam);
            ps.setInt(6, 1);
            ps.setInt(7, harga);
            ps.setString(8, "BOOKED");

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Pesanan berhasil disimpan!");
            dispose();
            new HalamanKelolaBooking(conn);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // =====================
    // UI UTIL
    // =====================
    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(new Color(190, 190, 180));
        return l;
    }

    private JLabel valueLabel(String v) {
        JLabel l = new JLabel(v);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    private JTextField textField() {
        JTextField tf = new JTextField();
        tf.setBackground(new Color(40, 42, 46));
        tf.setForeground(Color.WHITE);
        tf.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return tf;
    }

    private JButton button(String t) {
        JButton b = new JButton(t);
        b.setBackground(new Color(212, 175, 55));
        b.setFocusPainted(false);
        return b;
    }
}
