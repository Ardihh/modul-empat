import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PesananDAO {
    String pesanError;

    int simpan(Pesanan pesanan) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id = simpanPesanan(conn, pesanan);
                simpanOpsi(conn, id, pesanan);
                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return -1;
        }
    }

    private int simpanPesanan(Connection conn, Pesanan pesanan) throws SQLException {
        String sql = "INSERT INTO pesanan (layanan, hosting_1_tahun, total_harga) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, pesanan.layanan.nama);
            stmt.setBoolean(2, pesanan.pakaiHosting());
            stmt.setInt(3, pesanan.total());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("ID pesanan tidak tersedia.");
            }
        }
    }

    private static void simpanOpsi(Connection conn, int id, Pesanan pesanan) throws SQLException {
        String sql = "INSERT INTO pesanan_opsi (pesanan_id, nama_opsi, harga) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Opsi opsi : pesanan.opsi) {
                stmt.setInt(1, id);
                stmt.setString(2, opsi.nama);
                stmt.setInt(3, opsi.harga);
                stmt.executeUpdate();
            }
        }
    }

    List<Object[]> daftarPesanan() {
        String sql = "SELECT p.id, p.waktu_pesan, p.layanan, p.total_harga, "
                + "GROUP_CONCAT(o.nama_opsi ORDER BY o.nama_opsi SEPARATOR ', ') AS opsi "
                + "FROM pesanan p LEFT JOIN pesanan_opsi o ON o.pesanan_id = p.id "
                + "GROUP BY p.id, p.waktu_pesan, p.layanan, p.total_harga "
                + "ORDER BY p.waktu_pesan DESC, p.id DESC";
        List<Object[]> daftar = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String opsi = rs.getString("opsi");
                daftar.add(new Object[]{rs.getInt("id"), rs.getString("waktu_pesan"),
                        rs.getString("layanan"), opsi == null ? "—" : opsi,
                        Pesanan.rupiah(rs.getInt("total_harga"))});
            }
            return daftar;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }
}
