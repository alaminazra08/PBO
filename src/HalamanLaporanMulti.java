import java.awt.*;
import java.sql.*;
import java.text.DecimalFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class HalamanLaporanMulti extends JFrame {

    private static String lastJenisLaporan = "Laporan Booking";
    private JTable laporanTable;
    private DefaultTableModel tableModel;
    private JButton btnGenerate, btnKembali;
    private JLabel titleLabel;
    private Connection conn;
    private DecimalFormat rupiah = new DecimalFormat("Rp #,###");

    private JTextField txtStartDate, txtEndDate;
    private JComboBox<String> cbLapangan;
    private JComboBox<String> cbJenisLaporan;

    public HalamanLaporanMulti(Connection conn) {
        this.conn = conn;

        initDatabase();

        setTitle("Laporan Sistem Badminton");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel bgPanel = new JPanel(new BorderLayout());
        bgPanel.setBorder(new EmptyBorder(18,18,18,18));
        bgPanel.setBackground(new Color(18, 20, 26));

        JPanel card = new JPanel(new BorderLayout(16,16));
        card.setBackground(new Color(28, 30, 38));
        card.setBorder(new EmptyBorder(20,20,20,20));

        titleLabel = new JLabel("LAPORAN SISTEM BADMINTON", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 26));
        titleLabel.setForeground(new Color(212, 175, 55));
        card.add(titleLabel, BorderLayout.NORTH);

        // ================= FILTER =================
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,14,8));
        filterPanel.setBackground(new Color(28, 30, 38));

        cbJenisLaporan = new JComboBox<>(new String[]{
                "Laporan Booking",
                "Laporan Member",
                "Laporan Lapangan"
        });

        cbJenisLaporan.addActionListener(e -> generateReport());

        txtStartDate = styledField(10);
        txtEndDate   = styledField(10);
        cbLapangan   = new JComboBox<>(new String[]{"Semua", "Lapangan 1", "Lapangan 2", "Lapangan 3"});

        styleCombo(cbJenisLaporan);
        styleCombo(cbLapangan);

        filterPanel.add(styledLabel("Jenis Laporan:"));
        filterPanel.add(cbJenisLaporan);
        filterPanel.add(styledLabel("Dari Tanggal:"));
        filterPanel.add(txtStartDate);
        filterPanel.add(styledLabel("Sampai Tanggal:"));
        filterPanel.add(txtEndDate);
        filterPanel.add(styledLabel("Lapangan:"));
        filterPanel.add(cbLapangan);

        card.add(filterPanel, BorderLayout.NORTH);

        // ================= TABLE =================
        tableModel = new DefaultTableModel();
        laporanTable = new JTable(tableModel);
        laporanTable.setRowHeight(34);
        laporanTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        laporanTable.setBackground(new Color(24, 26, 33));
        laporanTable.setForeground(Color.WHITE);
        laporanTable.setGridColor(new Color(45, 48, 58));
        laporanTable.setSelectionBackground(new Color(212, 175, 55));
        laporanTable.setSelectionForeground(Color.BLACK);

        JTableHeader header = laporanTable.getTableHeader();
        header.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        header.setBackground(new Color(32, 35, 42));
        header.setForeground(new Color(212, 175, 55));
        header.setPreferredSize(new Dimension(0, 40));

        JScrollPane scroll = new JScrollPane(laporanTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(24, 26, 33));
        card.add(scroll, BorderLayout.CENTER);

        // ================= BUTTON =================
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER,20,10));
        btnPanel.setBackground(new Color(28, 30, 38));

        btnGenerate = styledButton("Generate Laporan", new Color(46, 204, 113));
        btnKembali  = styledButton("Kembali", new Color(120, 144, 156));

        btnGenerate.addActionListener(e -> generateReport());
        btnKembali.addActionListener(e -> dispose());

        btnPanel.add(btnGenerate);
        btnPanel.add(btnKembali);
        card.add(btnPanel, BorderLayout.SOUTH);

        bgPanel.add(card, BorderLayout.CENTER);
        add(bgPanel);

        cbJenisLaporan.setSelectedItem(lastJenisLaporan);
        generateReport();

        setVisible(true);
    }

    // ================= STYLE UTIL (DESAIN SAJA) =================
    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JTextField styledField(int col) {
        JTextField t = new JTextField(col);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBackground(new Color(40, 43, 52));
        t.setForeground(Color.WHITE);
        t.setCaretColor(Color.WHITE);
        t.setBorder(new EmptyBorder(6,8,6,8));
        return t;
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(new Color(40, 43, 52));
        cb.setForeground(Color.WHITE);
    }

    private JButton styledButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10,20,10,20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ================= DATABASE SAFETY (ASLI) =================
    private void initDatabase() {
        try (Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS booking (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    tanggal TEXT,
                    nama_member TEXT,
                    lapangan TEXT,
                    jam INTEGER,
                    status TEXT
                )
            """);

            try {
                st.execute("ALTER TABLE booking ADD COLUMN total_harga INTEGER DEFAULT 0");
            } catch (SQLException ignored) {}

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error DB: " + e.getMessage());
        }
    }

    // ================= LOGIC LAPORAN (ASLI) =================
    private void generateReport() {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);

        String jenis = cbJenisLaporan.getSelectedItem().toString();
        lastJenisLaporan = jenis;

        switch (jenis) {
            case "Laporan Booking" -> laporanBooking();
            case "Laporan Member"  -> laporanMember();
            case "Laporan Lapangan"-> laporanLapangan();
        }
    }

    private void laporanBooking() {
        tableModel.setColumnIdentifiers(new String[]{
                "Tanggal","Nama Member","Lapangan","Jam","Total Harga","Status"
        });

        String sql = "SELECT tanggal, nama_member, lapangan, jam, total_harga, status FROM booking";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("tanggal"),
                        rs.getString("nama_member"),
                        rs.getString("lapangan"),
                        formatJamRange(rs.getInt("jam"), 1),
                        rupiah.format(rs.getInt("total_harga")),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void laporanMember() {
        tableModel.setColumnIdentifiers(new String[]{
                "Nama Member","Total Booking","Total Jam","Total Pembayaran"
        });

        String sql = """
            SELECT nama_member,
                   COUNT(*) AS total_booking,
                   SUM(durasi) AS total_jam,
                   SUM(total_harga) AS total_bayar
            FROM booking
            GROUP BY nama_member
        """;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("nama_member"),
                        rs.getInt("total_booking"),
                        rs.getInt("total_jam") + " Jam",
                        rupiah.format(rs.getInt("total_bayar"))
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void laporanLapangan() {
        tableModel.setColumnIdentifiers(new String[]{
                "Lapangan", "Jumlah Booking", "Total Jam", "Total Pendapatan"
        });

        String tglAwal = txtStartDate.getText().trim();
        String tglAkhir = txtEndDate.getText().trim();

        String sql;
        PreparedStatement ps;

        try {
            if (tglAwal.isEmpty() || tglAkhir.isEmpty()) {
                sql = """
                    SELECT lapangan, COUNT(*) AS jumlah_booking,
                           COUNT(*) AS total_jam,
                           SUM(COALESCE(total_harga, 0)) AS total_pendapatan
                    FROM booking
                    GROUP BY lapangan
                """;
                ps = conn.prepareStatement(sql);
            } else {
                sql = """
                    SELECT lapangan, COUNT(*) AS jumlah_booking,
                           COUNT(*) AS total_jam,
                           SUM(COALESCE(total_harga, 0)) AS total_pendapatan
                    FROM booking
                    WHERE tanggal BETWEEN ? AND ?
                    GROUP BY lapangan
                """;
                ps = conn.prepareStatement(sql);
                ps.setString(1, tglAwal);
                ps.setString(2, tglAkhir);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("lapangan"),
                        rs.getInt("jumlah_booking"),
                        rs.getInt("total_jam") + " Jam",
                        rupiah.format(rs.getInt("total_pendapatan"))
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private String formatJamRange(int jamMulai, int durasi) {
        int jamAkhir = jamMulai + durasi;
        return String.format("%02d:00-%02d:00", jamMulai, jamAkhir);
    }

    public static void main(String[] args) {
        Connection conn = Database.getConnection();
        SwingUtilities.invokeLater(() -> new HalamanLaporanMulti(conn));
    }
}
