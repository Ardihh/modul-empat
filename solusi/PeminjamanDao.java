import java.sql.*;
import java.util.*;

public class PeminjamanDao {
    String galatTerakhir;

    public int simpan(Peminjaman data) {
        try (Connection conn = KoneksiDb.bukaKoneksi()) {
            conn.setAutoCommit(false); // mulai transaksi
            try {
                int idBaru = sisipkanHeader(conn, data);
                sisipkanAlat(conn, idBaru, data);
                conn.commit();
                return idBaru;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            galatTerakhir = ex.getMessage();
            return -1;
        }
    }

    private static int sisipkanHeader(Connection conn, Peminjaman data) throws SQLException {
        final String kueri = "INSERT INTO peminjaman (nama_ruang, nama_peminjam, durasi_menit) VALUES (?, ?, ?)";
        try (final PreparedStatement ps = conn.prepareStatement(kueri, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, data.ruang.nama);
            ps.setString(2, data.namaPeminjam);
            ps.setInt(3, data.totalDurasiMenit());
            ps.executeUpdate();
            try (ResultSet rsKeys = ps.getGeneratedKeys()) {
                if (rsKeys.next()) {
                    int id = rsKeys.getInt(1);
                    return id;
                }
                throw new SQLException("ID peminjaman tidak dikembalikan oleh database.");
            }
        }
    }

    private void sisipkanAlat(Connection conn, int idPeminjaman, Peminjaman data) throws SQLException {
        final String kueri = "INSERT INTO peminjaman_alat (peminjaman_id, nama_alat) VALUES (?, ?)";
        try (final PreparedStatement ps = conn.prepareStatement(kueri)) {
            for (Alat alat : data.alatDipilih) {
                ps.setInt(1, idPeminjaman);
                ps.setString(2, alat.nama);
                ps.executeUpdate();
            }
        }
    }

    public List<Object[]> ambilRiwayat(String filterRuang) {
        final String kueri = "SELECT p.id, p.waktu_pinjam, p.nama_ruang, p.nama_peminjam, p.durasi_menit, "
                + "GROUP_CONCAT(a.nama_alat ORDER BY a.nama_alat SEPARATOR ', ') AS alat "
                + "FROM peminjaman p LEFT JOIN peminjaman_alat a ON a.peminjaman_id = p.id "
                + "WHERE (? = 'Semua ruang' OR p.nama_ruang = ?) "
                + "GROUP BY p.id, p.waktu_pinjam, p.nama_ruang, p.nama_peminjam, p.durasi_menit "
                + "ORDER BY p.waktu_pinjam DESC, p.id DESC";
        List<Object[]> hasil = new ArrayList<Object[]>();
        try (Connection conn = KoneksiDb.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(kueri)) {
            ps.setString(1, filterRuang);
            ps.setString(2, filterRuang);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String alat = rs.getString("alat");
                    hasil.add(new Object[] {
                        rs.getInt("id"),
                        rs.getString("waktu_pinjam"),
                        rs.getString("nama_ruang"),
                        rs.getString("nama_peminjam"),
                        alat == null ? "-" : alat,
                        rs.getInt("durasi_menit") + " menit"
                    });
                }
            }
            return hasil;
        } catch (SQLException e) {
            galatTerakhir = e.getMessage();
            return null;
        }
    }
}
