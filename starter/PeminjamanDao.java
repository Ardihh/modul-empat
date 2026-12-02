/*
 * Akses peminjaman melalui JDBC.
 */
import java.sql.Connection; // koneksi transaksi
import java.sql.PreparedStatement; // kueri parameter
import java.sql.ResultSet; // data hasil
import java.sql.SQLException; // kegagalan JDBC
import java.sql.Statement; // key ID
import java.util.ArrayList; // wadah baris
import java.util.List; // tipe daftar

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
        final String kueri = ""
                + "SELECT h.id, h.waktu_pinjam, h.nama_ruang, h.nama_peminjam, h.durasi_menit, "
                + "GROUP_CONCAT(DISTINCT b.nama_alat SEPARATOR ' | ') AS alat "
                + "FROM peminjaman h "
                + "LEFT OUTER JOIN peminjaman_alat b ON b.peminjaman_id = h.id "
                + "WHERE (h.nama_ruang = ? OR ? = 'Semua ruang') "
                + "GROUP BY h.id, h.waktu_pinjam, h.nama_ruang, h.nama_peminjam, h.durasi_menit "
                + "ORDER BY h.waktu_pinjam DESC";
        List<Object[]> hasil = new ArrayList<Object[]>();
        try (Connection conn = KoneksiDb.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(kueri)) {
            ps.setString(1, filterRuang);
            ps.setString(2, filterRuang);
            ResultSet lembar = ps.executeQuery();
            try (lembar) {
                for (; lembar.next(); ) {
                    String namaAlatGabung = lembar.getString("alat");
                    if (namaAlatGabung == null) {
                        namaAlatGabung = "Tidak ada";
                    }
                    hasil.add(new Object[]{
                        lembar.getInt(1),
                        lembar.getString(2),
                        lembar.getString(3),
                        lembar.getString(4),
                        lembar.getInt(5) + " menit",
                        namaAlatGabung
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
