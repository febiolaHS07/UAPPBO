package com.mycompany.sistemabsensimurid;
import java.io.FileWriter;
import java.io.IOException;

public class TransaksiAbsensi {
    // Association: guru dan siswa diterima dari luar.
    public static void prosesAbsensi(Guru guru, Siswa siswa, String status)
            throws DataTidakValidException {
        if (status.equalsIgnoreCase("Hadir")) {
            if (siswa.getJumlahHadir() >= Siswa.TOTAL_PERTEMUAN) {
                throw new DataTidakValidException("Jumlah hadir sudah mencapai 16.");
            }
            siswa.setJumlahHadir(siswa.getJumlahHadir() + 1);
        } else if (!status.equalsIgnoreCase("Izin")
                && !status.equalsIgnoreCase("Sakit")
                && !status.equalsIgnoreCase("Alpa")) {
            throw new DataTidakValidException("Status harus Hadir/Izin/Sakit/Alpa.");
        }
        System.out.println("\n=== TRANSAKSI ABSENSI (Association) ===");
        System.out.println("Guru   : " + guru.getNama());
        System.out.println("Siswa  : " + siswa.getNama());
        System.out.println("Status : " + status);
        System.out.println("Jumlah hadir: " + siswa.getJumlahHadir() + "/16");
        System.out.println("Absensi berhasil diproses.");
        
        try (FileWriter penulis = new FileWriter("log_transaksi.txt", true)) {

    penulis.write("Guru: " + guru.getNama()
            + " | Siswa: " + siswa.getNama()
            + " | NIM: " + siswa.getNim()
            + " | Status: " + status
            + System.lineSeparator());

    penulis.close();

    System.out.println("Log transaksi berhasil ditulis.");

} catch (IOException e) {
    System.out.println("Gagal menulis log: " + e.getMessage());
}
    }
}
