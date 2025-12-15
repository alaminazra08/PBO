import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class HalamanKalenderLapangan extends JFrame {

    private final Connection conn;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<LocalDate> cbTanggal;

    // FORMAT TANGGAL MODERN
    private final DateTimeFormatter fmtView =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final String[] JAM = {
            "06:00-07:00","07:00-08:00","08:00-09:00",
            "09:00-10:00","10:00-11:00","11:00-12:00",
            "12:00-13:00","13:00-14:00","14:00-15:00",
            "15:00-16:00","16:00-17:00","17:00-18:00",
            "18:00-19:00","19:00-20:00","20:00-21:00",
            "21:00-22:00"
    };

    public HalamanKalenderLapangan(Connection conn) {
        this.conn = conn;
        initUI();
        loadTanggal();
        loadKalender();
        setVisible(true);
    }

    // =====================================================
    // UI
    // =====================================================
    private void initUI() {
        setTitle("Kalender Lapangan");
        setSize(1200, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new Color(18, 20, 24));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        add(root);

        JLabel title = new JLabel("Kalender Lapangan");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 24));
        title.setForeground(new Color(212, 175, 55));

        cbTanggal = new JComboBox<>();
        cbTanggal.setRenderer(new DefaultListCellRenderer() {
            @Override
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

        cbTanggal.addActionListener(e -> loadKalender());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(cbTanggal, BorderLayout.EAST);

        root.add(top, BorderLayout.NORTH);

        model = new DefaultTableModel() {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        model.addColumn("Lapangan");
        for (String j : JAM) model.addColumn(j);

        table = new JTable(model);
        table.setRowHeight(34);
        table.setCellSelectionEnabled(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.setDefaultRenderer(Object.class, new KalenderRenderer());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) handleBooking();
            }
        });

        root.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // =====================================================
    // DATA TANGGAL (HARI INI → 5 TAHUN)
    // =====================================================
    private void loadTanggal() {
        cbTanggal.removeAllItems();

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusYears(5);

        while (!start.isAfter(end)) {
            cbTanggal.addItem(start);
            start = start.plusDays(1);
        }

        cbTanggal.setSelectedIndex(0);
    }

    private void loadKalender() {
        model.setRowCount(0);
        LocalDate tanggal = (LocalDate) cbTanggal.getSelectedItem();
        if (tanggal == null) return;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT nama FROM lapangan ORDER BY id")) {

            while (rs.next()) {
                String lapangan = rs.getString("nama");
                ArrayList<String> row = new ArrayList<>();
                row.add(lapangan);

                for (String jam : JAM) {
                    if (isMaintenance(lapangan, tanggal, jam))
                        row.add("MAINTENANCE");
                    else if (isBooked(lapangan, tanggal, jam))
                        row.add("BOOKED");
                    else
                        row.add("TERSEDIA");
                }
                model.addRow(row.toArray());
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // =====================================================
    // BOOKING (ASLI)
    // =====================================================
    private void handleBooking() {
        int row = table.getSelectedRow();
        int col = table.getSelectedColumn();

        if (row < 0 || col <= 0) return;

        String status = model.getValueAt(row, col).toString();
        if (!status.equals("TERSEDIA")) return;

        String lapangan = model.getValueAt(row, 0).toString();
        String jam = JAM[col - 1];
        LocalDate tanggal = (LocalDate) cbTanggal.getSelectedItem();

        JTextField txtNama = new JTextField();

        if (JOptionPane.showConfirmDialog(
                this,
                new Object[]{"Nama Customer:", txtNama},
                "Booking",
                JOptionPane.OK_CANCEL_OPTION
        ) != JOptionPane.OK_OPTION) return;

        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama wajib diisi!");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement("""
            INSERT INTO booking
            (nama, nama_member, tanggal, lapangan, jam, durasi, total_harga, status)
            VALUES (?,?,?,?,?,?,?,?)
        """)) {

            int harga = getHarga(lapangan);

            ps.setString(1, txtNama.getText());
            ps.setString(2, txtNama.getText());
            ps.setString(3, tanggal.toString()); // ❗ TETAP ASLI
            ps.setString(4, lapangan);
            ps.setString(5, jam);
            ps.setInt(6, 1);
            ps.setInt(7, harga);
            ps.setString(8, "BOOKED");

            ps.executeUpdate();
            loadKalender();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // =====================================================
    // CHECK (ASLI)
    // =====================================================
    private boolean isBooked(String lapangan, LocalDate t, String jam) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM booking WHERE tanggal=? AND lapangan=? AND jam=? AND status='BOOKED'")) {
            ps.setString(1, t.toString());
            ps.setString(2, lapangan);
            ps.setString(3, jam);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean isMaintenance(String lapangan, LocalDate t, String jam) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM maintenance_lapangan WHERE tanggal=? AND lapangan=? AND jam=?")) {
            ps.setString(1, t.toString());
            ps.setString(2, lapangan);
            ps.setString(3, jam);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private int getHarga(String lapangan) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT harga FROM lapangan WHERE nama=?")) {
            ps.setString(1, lapangan);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("harga");
        } catch (SQLException ignored) {}
        return 0;
    }

    // =====================================================
    // 🎨 RENDERER WARNA (ASLI)
    // =====================================================
    static class KalenderRenderer extends DefaultTableCellRenderer {

        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);

            setHorizontalAlignment(SwingConstants.CENTER);

            if (col == 0) {
                setBackground(new Color(35, 38, 45));
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD));
                return this;
            }

            String v = value.toString();

            switch (v) {
                case "TERSEDIA" -> {
                    setBackground(new Color(46, 125, 50));
                    setForeground(Color.WHITE);
                }
                case "MAINTENANCE" -> {
                    setBackground(new Color(183, 28, 28));
                    setForeground(Color.WHITE);
                }
                case "BOOKED" -> {
                    setBackground(new Color(80, 80, 80));
                    setForeground(Color.WHITE);
                }
            }

            if (isSelected) {
                setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
            } else {
                setBorder(null);
            }

            return this;
        }
    }
}
