import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static Connection conn;

    public static Connection getConnection() {
        if (conn == null) {
            try {
                Class.forName("org.sqlite.JDBC");
                conn = DriverManager.getConnection("jdbc:sqlite:data_badminton.db");
                System.out.println("Database terhubung");

                initDatabase();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return conn;
    }

    // =========================================================
    // INIT DATABASE (TANPA MERUSAK FUNGSI LAIN)
    // =========================================================
    private static void initDatabase() {
        try (Statement st = conn.createStatement()) {

            // ================= TABLE LAPANGAN
            st.execute("""
                CREATE TABLE IF NOT EXISTS lapangan (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama TEXT NOT NULL UNIQUE,
                    harga INTEGER NOT NULL DEFAULT 50000,
                    status TEXT NOT NULL DEFAULT 'Tersedia'
                )
            """);

            // ================= TABLE BOOKING
            st.execute("""
                CREATE TABLE IF NOT EXISTS booking (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama_member TEXT NOT NULL,
                    lapangan TEXT NOT NULL,
                    tanggal TEXT NOT NULL,
                    jam TEXT NOT NULL,
                    durasi INTEGER NOT NULL DEFAULT 1,
                    status TEXT NOT NULL,
                    total_harga INTEGER NOT NULL DEFAULT 0
                )
            """);

            // 🔥 TAMBAHAN INTI (FIX ERROR "no such column: nama")
            ensureNamaColumnExists();

            // 🔥 AUTO FIX BOOKING (SCHEMA LAMA)
            rebuildBookingTableIfBroken();

            // ================= FIX MAINTENANCE
            rebuildMaintenanceTableIfBroken();

            System.out.println("Database siap & konsisten");

        } catch (SQLException e) {
            System.out.println("Init database gagal: " + e.getMessage());
        }
    }

    // =========================================================
    // 🔥 TAMBAHAN SAJA (TANPA UBAH FUNGSI LAIN)
    // MENAMBAHKAN KOLOM `nama` JIKA BELUM ADA
    // =========================================================
    private static void ensureNamaColumnExists() {
        try (Statement st = conn.createStatement()) {

            boolean hasNama = false;
            ResultSet rs = st.executeQuery("PRAGMA table_info(booking)");
            while (rs.next()) {
                if ("nama".equalsIgnoreCase(rs.getString("name"))) {
                    hasNama = true;
                    break;
                }
            }

            if (!hasNama) {
                st.execute("ALTER TABLE booking ADD COLUMN nama TEXT");
                System.out.println("Kolom 'nama' ditambahkan ke booking (compat mode)");
            }

        } catch (SQLException e) {
            System.out.println("Gagal tambah kolom nama: " + e.getMessage());
        }
    }

    // =========================================================
    // 🔥 AUTO FIX BOOKING TABLE (ASLI)
    // =========================================================
    private static void rebuildBookingTableIfBroken() {
        try (Statement st = conn.createStatement()) {

            boolean hasLapanganColumn = false;

            ResultSet rs = st.executeQuery("PRAGMA table_info(booking)");
            while (rs.next()) {
                String colName = rs.getString("name");
                if ("lapangan".equalsIgnoreCase(colName)) {
                    hasLapanganColumn = true;
                    break;
                }
            }

            if (!hasLapanganColumn) {
                System.out.println("Schema booking lama terdeteksi → rebuild booking");

                st.execute("DROP TABLE IF EXISTS booking");

                st.execute("""
                    CREATE TABLE booking (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nama_member TEXT NOT NULL,
                        lapangan TEXT NOT NULL,
                        tanggal TEXT NOT NULL,
                        jam TEXT NOT NULL,
                        durasi INTEGER NOT NULL DEFAULT 1,
                        status TEXT NOT NULL,
                        total_harga INTEGER NOT NULL DEFAULT 0
                    )
                """);

                System.out.println("booking berhasil diperbaiki");
            }

        } catch (SQLException e) {
            System.out.println("Gagal rebuild booking: " + e.getMessage());
        }
    }

    // =========================================================
    // 🔥 AUTO FIX MAINTENANCE TABLE
    // =========================================================
    private static void rebuildMaintenanceTableIfBroken() {
        try (Statement st = conn.createStatement()) {

            boolean hasOldColumn = false;

            ResultSet rs = st.executeQuery("PRAGMA table_info(maintenance_lapangan)");
            while (rs.next()) {
                String colName = rs.getString("name");
                if ("lapangan_id".equalsIgnoreCase(colName)) {
                    hasOldColumn = true;
                    break;
                }
            }

            if (hasOldColumn) {
                System.out.println("Schema lama maintenance terdeteksi → rebuild");

                st.execute("DROP TABLE IF EXISTS maintenance_lapangan");

                st.execute("""
                    CREATE TABLE maintenance_lapangan (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        lapangan TEXT,
                        tanggal TEXT,
                        jam TEXT
                    )
                """);

                System.out.println("maintenance_lapangan berhasil diperbaiki");
            } else {
                st.execute("""
                    CREATE TABLE IF NOT EXISTS maintenance_lapangan (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        lapangan TEXT,
                        tanggal TEXT,
                        jam TEXT
                    )
                """);
            }

        } catch (SQLException e) {
            System.out.println("Gagal rebuild maintenance: " + e.getMessage());
        }
    }

    // =========================================================
    // TEST KONEKSI
    // =========================================================
    public static void main(String[] args) {
        Connection c = getConnection();
        if (c != null) {
            System.out.println("Test koneksi berhasil");
        }
    }
}
