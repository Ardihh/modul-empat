import java.util.List;

public class Peminjaman {
    final Ruang ruang;
    final String namaPeminjam;
    final List<Alat> alatDipilih;

    public Peminjaman(Ruang ruang, String namaPeminjam, List<Alat> alatDipilih) {
        this.ruang = ruang;
        this.namaPeminjam = namaPeminjam;
        this.alatDipilih = alatDipilih;
    }

    public int totalDurasiMenit() {
        int total = ruang.durasiDasarMenit;
        for (Alat alat : alatDipilih) {
            total += alat.tambahMenit;
        }
        return total;
    }
}
