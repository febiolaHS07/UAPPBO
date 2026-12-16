package com.mycompany.sistemabsensimurid;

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
    }
}
