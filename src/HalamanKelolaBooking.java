import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class HalamanKelolaBooking extends JFrame {

    private final Connection conn;
    private JTable table;
    private DefaultTableModel model;

    public HalamanKelolaBooking(Connection conn) {
        this.conn = conn;
        initUI();
        loadData();
        setVisible(true);
    }

    // =====================================================
    // UI (DESAIN DIMODIFIKASI – FUNGSI TETAP)
    // =====================================================
    private void initUI() {
        setTitle("Kelola Booking");
        setSize(950, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(new Color(15, 17, 22));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        add(root);

        JLabel title = new JLabel("Kelola Booking");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 26));
        title.setForeground(new Color(212, 175, 55));
        root.add(title, BorderLayout.NORTH);

        // ⬇️ No = nomor urut, ID disimpan tapi tidak ditampilkan
        model = new DefaultTableModel(
                new Object[]{"No", "ID", "Nama", "Lapangan", "Tanggal", "Jam", "Status"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setBackground(new Color(24, 26, 33));
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(212, 175, 55));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(45, 48, 58));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // sembunyikan kolom ID
        table.getColumnModel().getColumn(1).setMinWidth(0);
        table.getColumnModel().getColumn(1).setMaxWidth(0);
        table.getColumnModel().getColumn(1).setWidth(0);

        // header table
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        header.setBackground(new Color(32, 35, 42));
        header.setForeground(new Color(212, 175, 55));
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        // renderer status (DESAIN SAJA)
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(24, 26, 33));
        root.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        btnPanel.setBackground(new Color(15, 17, 22));

        JButton btnEdit = btn("Edit", new Color(52, 152, 219));
        JButton btnHapus = btn("Hapus", new Color(231, 76, 60));
        JButton btnRefresh = btn("Refresh", new Color(46, 204, 113));
        JButton btnTutup = btn("Tutup", new Color(120, 144, 156));

        btnPanel.add(btnEdit);
        btnPanel.add(btnHapus);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnTutup);

        root.add(btnPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadData());
        btnHapus.addActionListener(e -> hapusBooking());
        btnEdit.addActionListener(e -> editBooking());
        btnTutup.addActionListener(e -> dispose());
    }

    // =====================================================
    // BUTTON STYLE (DESAIN SAJA)
    // =====================================================
    private JButton btn(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // =====================================================
    // RENDERER STATUS (DESAIN SAJA)
    // =====================================================
    class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            setHorizontalAlignment(SwingConstants.CENTER);

            if (!isSelected && value != null) {
                switch (value.toString()) {
                    case "BOOKED" -> {
                        setBackground(new Color(0, 102, 153));
                        setForeground(Color.WHITE);
                    }
                    case "SELESAI" -> {
                        setBackground(new Color(0, 121, 72));
                        setForeground(Color.WHITE);
                    }
                    case "CANCELLED" -> {
                        setBackground(new Color(140, 40, 40));
                        setForeground(Color.WHITE);
                    }
                    default -> {
                        setBackground(new Color(60, 63, 70));
                        setForeground(Color.WHITE);
                    }
                }
            }
            return this;
        }
    }

    // =====================================================
    // LOAD DATA (NO URUT OTOMATIS) – ASLI
    // =====================================================
    private void loadData() {
        model.setRowCount(0);

        String sql = """
            SELECT id, nama_member, lapangan, tanggal, jam, status
            FROM booking
            ORDER BY tanggal, jam
        """;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            int no = 1;
            while (rs.next()) {
                model.addRow(new Object[]{
                        no++,
                        rs.getInt("id"),
                        rs.getString("nama_member"),
                        rs.getString("lapangan"),
                        rs.getString("tanggal"),
                        rs.getString("jam"),
                        rs.getString("status")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // =====================================================
    // HAPUS – ASLI
    // =====================================================
    private void hapusBooking() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data dulu!");
            return;
        }

        int id = (int) model.getValueAt(row, 1);

        if (JOptionPane.showConfirmDialog(
                this,
                "Yakin hapus booking ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) return;

        try (PreparedStatement ps =
                     conn.prepareStatement("DELETE FROM booking WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // =====================================================
    // EDIT (STATUS SAJA – ASLI)
    // =====================================================
    private void editBooking() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data dulu!");
            return;
        }

        int id = (int) model.getValueAt(row, 1);
        String statusLama = model.getValueAt(row, 6).toString();

        String[] opsi = {"BOOKED", "SELESAI", "CANCELLED"};
        String statusBaru = (String) JOptionPane.showInputDialog(
                this,
                "Ubah Status",
                "Edit Booking",
                JOptionPane.PLAIN_MESSAGE,
                null,
                opsi,
                statusLama
        );

        if (statusBaru == null) return;

        try (PreparedStatement ps =
                     conn.prepareStatement("UPDATE booking SET status=? WHERE id=?")) {
            ps.setString(1, statusBaru);
            ps.setInt(2, id);
            ps.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
