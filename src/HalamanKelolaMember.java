import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class HalamanKelolaMember extends JFrame {

    private JTable memberTable;
    private DefaultTableModel tableModel;
    private JButton btnTambah, btnEdit, btnHapus, btnKembali;
    private Connection conn;

    public HalamanKelolaMember(Connection conn) {
        this.conn = conn;

        setTitle("Kelola Member Badminton");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // ======== MAIN PANEL (DARK MODERN) ========
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(new Color(15, 17, 22));
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Kelola Member", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 26));
        title.setForeground(new Color(212, 175, 55));
        main.add(title, BorderLayout.NORTH);

        // ======== TABLE ========
        String[] col = {"ID", "Nama", "Email", "Telepon", "Status"};
        tableModel = new DefaultTableModel(col, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        memberTable = new JTable(tableModel);
        memberTable.setRowHeight(36);
        memberTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        memberTable.setBackground(new Color(24, 26, 33));
        memberTable.setForeground(Color.WHITE);
        memberTable.setSelectionBackground(new Color(212, 175, 55));
        memberTable.setSelectionForeground(Color.BLACK);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberTable.getTableHeader().setReorderingAllowed(false);
        memberTable.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());

        JTableHeader th = memberTable.getTableHeader();
        th.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        th.setBackground(new Color(32, 35, 42));
        th.setForeground(new Color(212, 175, 55));
        th.setPreferredSize(new Dimension(0, 40));

        JScrollPane scroll = new JScrollPane(memberTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(24, 26, 33));
        main.add(scroll, BorderLayout.CENTER);

        // ======== BUTTON PANEL ========
        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        panelBtn.setBackground(new Color(15, 17, 22));

        btnTambah = createModernBtn("Tambah Member", new Color(46, 204, 113));
        btnEdit   = createModernBtn("Edit Member", new Color(52, 152, 219));
        btnHapus  = createModernBtn("Hapus Member", new Color(231, 76, 60));
        btnKembali= createModernBtn("Kembali", new Color(120, 144, 156));

        panelBtn.add(btnTambah);
        panelBtn.add(btnEdit);
        panelBtn.add(btnHapus);
        panelBtn.add(btnKembali);

        main.add(panelBtn, BorderLayout.SOUTH);
        add(main);

        // ======== DATABASE INIT ========
        createTableIfNotExists();
        loadMemberFromDB();

        // ======== ACTION LISTENERS ========
        btnTambah.addActionListener(e -> openDialog(null));
        btnEdit.addActionListener(e -> editSelectedMember());
        btnHapus.addActionListener(e -> deleteSelectedMember());
        btnKembali.addActionListener(e -> dispose());

        setVisible(true);
    }

    // ======== MODERN BUTTON (DESAIN SAJA) ========
    private JButton createModernBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ======== STATUS RENDERER (DESAIN SAJA) ========
    class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);

            if (!isSelected) {
                if ("Aktif".equalsIgnoreCase(value.toString())) {
                    setBackground(new Color(0, 90, 60));
                    setForeground(Color.WHITE);
                } else {
                    setBackground(new Color(120, 40, 40));
                    setForeground(Color.WHITE);
                }
            }
            return this;
        }
    }

    // ==================== SEMUA LOGIC DI BAWAH INI ASLI ====================

    private void createTableIfNotExists(){
        try(Statement st = conn.createStatement()){
            st.execute("""
                CREATE TABLE IF NOT EXISTS member(
                id INTEGER PRIMARY KEY,
                nama TEXT NOT NULL,
                email TEXT NOT NULL,
                telp TEXT NOT NULL,
                status TEXT NOT NULL)
            """);
        } catch(SQLException e){ showMessage("Error create table: "+e.getMessage(), JOptionPane.ERROR_MESSAGE); }
    }

    private void loadMemberFromDB(){
        tableModel.setRowCount(0);
        try(PreparedStatement ps = conn.prepareStatement("SELECT * FROM member ORDER BY id");
            ResultSet rs = ps.executeQuery()){
            while(rs.next()){
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("email"),
                        rs.getString("telp"),
                        rs.getString("status")
                });
            }
        } catch(SQLException e){ showMessage("Gagal load data: "+e.getMessage(), JOptionPane.ERROR_MESSAGE); }
    }

    private int getNextId(){
        try(Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT MAX(id) AS maxId FROM member")){
            if(rs.next()) return rs.getInt("maxId")+1;
        } catch(SQLException e){ e.printStackTrace(); }
        return 1;
    }

    private void saveMemberToDB(Integer id,String nama,String email,String telp,String status){
        try{
            if(id==null){
                int nextId = getNextId();
                PreparedStatement ps = conn.prepareStatement("INSERT INTO member(id,nama,email,telp,status) VALUES(?,?,?,?,?)");
                ps.setInt(1,nextId); ps.setString(2,nama);
                ps.setString(3,email); ps.setString(4,telp); ps.setString(5,status);
                ps.executeUpdate();
                showMessage("Member berhasil ditambahkan!", JOptionPane.INFORMATION_MESSAGE);
            } else {
                PreparedStatement ps = conn.prepareStatement("UPDATE member SET nama=?,email=?,telp=?,status=? WHERE id=?");
                ps.setString(1,nama); ps.setString(2,email); ps.setString(3,telp); ps.setString(4,status);
                ps.setInt(5,id);
                ps.executeUpdate();
                showMessage("Member berhasil diperbarui!", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch(SQLException e){ showMessage("Gagal simpan: "+e.getMessage(), JOptionPane.ERROR_MESSAGE); }
    }

    private void deleteSelectedMember(){
        int row = memberTable.getSelectedRow();
        if(row==-1){ showMessage("Pilih data dulu!", JOptionPane.WARNING_MESSAGE); return; }
        int modelRow = memberTable.convertRowIndexToModel(row);
        int idToDelete = (int)tableModel.getValueAt(modelRow,0);

        if(!confirm("Yakin ingin menghapus member ini?")) return;

        try{
            List<Object[]> data = new ArrayList<>();
            try(PreparedStatement ps = conn.prepareStatement("SELECT * FROM member ORDER BY id");
                ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    data.add(new Object[]{
                        rs.getInt("id"), rs.getString("nama"),
                        rs.getString("email"), rs.getString("telp"),
                        rs.getString("status")
                    });
                }
            }

            data.removeIf(d -> (Integer)d[0] == idToDelete);
            conn.createStatement().execute("DELETE FROM member;");

            try(PreparedStatement psInsert = conn.prepareStatement("INSERT INTO member(id,nama,email,telp,status) VALUES(?,?,?,?,?)")){
                int newId = 1;
                for(Object[] d : data){
                    psInsert.setInt(1,newId++);
                    psInsert.setString(2,(String)d[1]);
                    psInsert.setString(3,(String)d[2]);
                    psInsert.setString(4,(String)d[3]);
                    psInsert.setString(5,(String)d[4]);
                    psInsert.executeUpdate();
                }
            }

            showMessage("Member berhasil dihapus dan ID disusun ulang!", JOptionPane.INFORMATION_MESSAGE);
            loadMemberFromDB();

        } catch(SQLException e){ showMessage("Gagal hapus: "+e.getMessage(), JOptionPane.ERROR_MESSAGE); }
    }

    private void editSelectedMember(){
        int row = memberTable.getSelectedRow();
        if(row==-1){ showMessage("Pilih data dulu!", JOptionPane.INFORMATION_MESSAGE); return; }
        Object[] data = new Object[5];
        int modelRow = memberTable.convertRowIndexToModel(row);
        for(int i=0;i<5;i++) data[i] = tableModel.getValueAt(modelRow,i);
        openDialog(data);
    }

    private void openDialog(Object[] data){
        JDialog d = new JDialog(this,true);
        d.setTitle(data==null?"Tambah Member":"Edit Member");
        d.setLayout(null);
        d.setSize(450, 320);
        d.setResizable(false);
        d.getContentPane().setBackground(new Color(28, 31, 38));
        d.setLocationRelativeTo(this);

        JLabel lblNama = new JLabel("Nama:");
        lblNama.setBounds(30, 30, 100, 25);
        lblNama.setForeground(Color.WHITE);
        JTextField txtNama = new JTextField();
        txtNama.setBounds(140, 30, 250, 30);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(30, 75, 100, 25);
        lblEmail.setForeground(Color.WHITE);
        JTextField txtEmail = new JTextField();
        txtEmail.setBounds(140, 75, 250, 30);

        JLabel lblTelp = new JLabel("Telepon:");
        lblTelp.setBounds(30, 120, 100, 25);
        lblTelp.setForeground(Color.WHITE);
        JTextField txtTelp = new JTextField();
        txtTelp.setBounds(140, 120, 250, 30);

        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setBounds(30, 165, 100, 25);
        lblStatus.setForeground(Color.WHITE);
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Aktif","Non-Aktif"});
        cbStatus.setBounds(140, 165, 250, 30);

        JButton btnSimpan = createModernBtn("Simpan", new Color(46, 204, 113));
        btnSimpan.setBounds(100, 220, 110, 40);
        JButton btnBatal = createModernBtn("Batal", new Color(120, 144, 156));
        btnBatal.setBounds(240, 220, 110, 40);

        if(data!=null){
            txtNama.setText(data[1].toString());
            txtEmail.setText(data[2].toString());
            txtTelp.setText(data[3].toString());
            cbStatus.setSelectedItem(data[4]);
        }

        d.add(lblNama); d.add(txtNama);
        d.add(lblEmail); d.add(txtEmail);
        d.add(lblTelp); d.add(txtTelp);
        d.add(lblStatus); d.add(cbStatus);
        d.add(btnSimpan); d.add(btnBatal);

        btnSimpan.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            String email = txtEmail.getText().trim();
            String telp = txtTelp.getText().trim();
            String status = cbStatus.getSelectedItem().toString();

            if(nama.isEmpty() || email.isEmpty() || telp.isEmpty()){
                showMessage("Semua data wajib diisi!", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if(!Pattern.matches("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,6}$", email)){
                showMessage("Format email tidak valid!", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if(!telp.matches("\\d+")){
                showMessage("Nomor telepon hanya boleh angka!", JOptionPane.WARNING_MESSAGE);
                return;
            }

            saveMemberToDB(data==null?null:(int)data[0], nama, email, telp, status);
            loadMemberFromDB();
            d.dispose();
        });

        btnBatal.addActionListener(e -> d.dispose());
        d.setVisible(true);
    }

    private void showMessage(String msg, int type){
        JOptionPane.showMessageDialog(this,msg,"Info",type);
    }
    private boolean confirm(String msg){
        return JOptionPane.showConfirmDialog(this,msg,"Konfirmasi",JOptionPane.YES_NO_OPTION)==0;
    }
}
