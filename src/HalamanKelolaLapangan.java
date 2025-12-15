import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class HalamanKelolaLapangan extends JFrame {

    private JTable tableLapangan;
    private DefaultTableModel modelLapangan;
    private final Connection conn;

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private final DateTimeFormatter fmtView =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    public HalamanKelolaLapangan(Connection conn) {
        this.conn = conn;
        initUI();
        initDatabase();
        loadLapangan();
        setVisible(true);
    }

    // =====================================================
    // UI
    // =====================================================
    private void initUI() {
        setTitle("Kelola Lapangan");
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(new Color(15, 17, 22));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(28, 31, 38));
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Kelola Lapangan");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 26));
        title.setForeground(new Color(212, 175, 55));

        JLabel sub = new JLabel("Harga otomatis tampil format Rupiah");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(Color.LIGHT_GRAY);

        JPanel wrap = new JPanel(new GridLayout(2,1));
        wrap.setOpaque(false);
        wrap.add(title);
        wrap.add(sub);

        header.add(wrap, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        modelLapangan = new DefaultTableModel(
                new Object[]{"No", "ID", "Nama Lapangan", "Harga / Jam"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tableLapangan = new JTable(modelLapangan);
        tableLapangan.setRowHeight(36);
        tableLapangan.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tableLapangan.setBackground(new Color(24, 26, 33));
        tableLapangan.setForeground(Color.WHITE);
        tableLapangan.setSelectionBackground(new Color(212, 175, 55));
        tableLapangan.setSelectionForeground(Color.BLACK);

        JTableHeader th = tableLapangan.getTableHeader();
        th.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        th.setBackground(new Color(32, 35, 42));
        th.setForeground(new Color(212, 175, 55));
        th.setPreferredSize(new Dimension(0, 40));

        tableLapangan.getColumnModel().getColumn(1).setMinWidth(0);
        tableLapangan.getColumnModel().getColumn(1).setMaxWidth(0);

        JScrollPane sp = new JScrollPane(tableLapangan);
        sp.setBorder(null);
        sp.getViewport().setBackground(new Color(24, 26, 33));
        root.add(sp, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        JButton btnTambah = btn("Tambah", new Color(212,175,55));
        JButton btnMaintenance = btn("Maintenance", new Color(70,75,85));
        JButton btnHapus = btn("Hapus", new Color(170,60,60));
        JButton btnRefresh = btn("Refresh", new Color(70,75,85));
        JButton btnTutup = btn("Tutup", new Color(45,48,55));

        btnPanel.add(btnTambah);
        btnPanel.add(btnMaintenance);
        btnPanel.add(btnHapus);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnTutup);

        root.add(btnPanel, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahLapangan());
        btnMaintenance.addActionListener(e -> kelolaMaintenance());
        btnHapus.addActionListener(e -> hapusLapangan());
        btnRefresh.addActionListener(e -> loadLapangan());
        btnTutup.addActionListener(e -> dispose());
    }

    private JButton btn(String t, Color bg) {
        JButton b = new JButton(t);
        b.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        return b;
    }

    // =====================================================
    // DATABASE
    // =====================================================
    private void initDatabase() {
        try (Statement st = conn.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS lapangan (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama TEXT NOT NULL UNIQUE,
                    harga INTEGER NOT NULL
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS maintenance_lapangan (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    lapangan TEXT NOT NULL,
                    tanggal TEXT NOT NULL,
                    jam TEXT NOT NULL
                )
            """);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadLapangan() {
        modelLapangan.setRowCount(0);
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, nama, harga FROM lapangan ORDER BY id")) {

            int no = 1;
            while (rs.next()) {
                modelLapangan.addRow(new Object[]{
                        no++,
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rupiah.format(rs.getInt("harga"))
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // =====================================================
    // MAINTENANCE
    // =====================================================
    private void kelolaMaintenance() {
        int row = tableLapangan.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih lapangan dulu!");
            return;
        }

        String lapangan = modelLapangan.getValueAt(row, 2).toString();

        JDialog dialog = new JDialog(this, "Maintenance - " + lapangan, true);
        dialog.setSize(520, 420);
        dialog.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Tanggal", "Jam"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        loadMaintenance(model, lapangan);

        JButton btnTambah = new JButton("Tambah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnTutup = new JButton("Tutup");

        btnTambah.addActionListener(e -> {
            tambahMaintenance(lapangan);
            loadMaintenance(model, lapangan);
        });

        btnHapus.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) return;
            int id = (int) model.getValueAt(r, 0);
            hapusMaintenance(id);
            loadMaintenance(model, lapangan);
        });

        btnTutup.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel();
        bottom.add(btnTambah);
        bottom.add(btnHapus);
        bottom.add(btnTutup);

        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void loadMaintenance(DefaultTableModel model, String lapangan) {
        model.setRowCount(0);
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id, tanggal, jam FROM maintenance_lapangan WHERE lapangan=?")) {

            ps.setString(1, lapangan);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("tanggal"),
                        rs.getString("jam")
                });
            }

        } catch (SQLException ignored) {}
    }

    // ================================
    // 🔹 MODIFIKASI TANGGAL SAJA
    // ================================
    private void tambahMaintenance(String lapangan) {

        JComboBox<LocalDate> cbTanggal = new JComboBox<>();
        cbTanggal.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof LocalDate d) {
                    setText(d.format(fmtView));
                }
                return this;
            }
        });

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusYears(5);
        while (!start.isAfter(end)) {
            cbTanggal.addItem(start);
            start = start.plusDays(1);
        }

        JComboBox<String> jam = new JComboBox<>();
        for (int i = 6; i <= 21; i++) {
            jam.addItem(String.format("%02d:00-%02d:00", i, i + 1));
        }

        Object[] form = {
                "Tanggal:", cbTanggal,
                "Jam:", jam
        };

        if (JOptionPane.showConfirmDialog(
                this, form, "Tambah Maintenance",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO maintenance_lapangan (lapangan, tanggal, jam) VALUES (?,?,?)")) {

            ps.setString(1, lapangan);
            ps.setString(2, cbTanggal.getSelectedItem().toString()); // yyyy-MM-dd
            ps.setString(3, jam.getSelectedItem().toString());
            ps.executeUpdate();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void tambahLapangan() {
        JTextField nama = new JTextField();
        JTextField harga = new JTextField("50000");

        Object[] form = {
                "Nama Lapangan:", nama,
                "Harga / Jam:", harga
        };

        if (JOptionPane.showConfirmDialog(
                this, form, "Tambah Lapangan",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO lapangan (nama, harga) VALUES (?,?)")) {

            ps.setString(1, nama.getText());
            ps.setInt(2, Integer.parseInt(harga.getText()));
            ps.executeUpdate();
            loadLapangan();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void hapusLapangan() {
        int row = tableLapangan.getSelectedRow();
        if (row == -1) return;

        String nama = modelLapangan.getValueAt(row, 2).toString();

        try {
            PreparedStatement ps1 = conn.prepareStatement(
                    "DELETE FROM maintenance_lapangan WHERE lapangan=?");
            ps1.setString(1, nama);
            ps1.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement(
                    "DELETE FROM lapangan WHERE nama=?");
            ps2.setString(1, nama);
            ps2.executeUpdate();

            loadLapangan();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void hapusMaintenance(int id) {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM maintenance_lapangan WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
