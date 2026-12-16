package com.mycompany.sistemabsensimurid;
import java.io.File;
import java.util.Scanner;
import java.util.InputMismatchException;

public class SistemAbsensiMurid {
    public static void main(String[] args) {
    SistemAbsensi sistem = new SistemAbsensi("SMA Negeri 10");

// Deserialization saat program pertama dijalankan
if (new File("data_absensi.dat").exists()) {

    if (!sistem.muatDataDariFile()) {
        return;
    }

} else {

    // Data awal jika file belum tersedia
    try {

        sistem.tambahSiswa(new SiswaReguler(
                "Andi Pratama", 1001, 14, "Struktur Data"));

        sistem.tambahSiswa(new SiswaBeasiswa(
                "Siti Rahma", 1002, 13, "Matematika Diskrit"));

        sistem.tambahSiswa(new SiswaInternational(
                "John Smith", 1003, 10, "Elektronika Digital"));

        sistem.tambahSiswa(new SiswaBeasiswa(
                "Budi Santoso", 1004, 16, "Pemrograman Java"));

        sistem.tambahSiswa(new SiswaReguler(
                "Dewi Lestari", 1005, 9, "Basis Data"));

        sistem.tambahGuru(new Guru("G001", "Pak Budi"));
        sistem.tambahGuru(new Guru("G002", "Bu Siti"));
        sistem.tambahGuru(new Guru("G003", "Pak Andi"));

    } catch (DataTidakValidException e) {
        System.out.println(e.getMessage());
        return;
    }
}

sistem.bukaSistem();
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;
        while (isRunning) {
            try {
                System.out.println("\n=== MENU SISTEM ABSENSI MURID ===");
                System.out.println("1. Tambah data siswa (ArrayList dan HashMap)");
                System.out.println("2. Lihat daftar siswa dan status absensi");
                System.out.println("3. Cari siswa berdasarkan nama/NIM");
                System.out.println("4. Tambah siswa melalui menu HashMap");
                System.out.println("5. Cari siswa di HashMap (NIM)");
                System.out.println("6. Lihat data siswa di HashMap");
                System.out.println("7. Tambah guru");
                System.out.println("8. Lihat daftar guru");
                System.out.println("9. Cari guru");
                System.out.println("10. Transaksi absensi");
                System.out.println("11. Lihat rekap absensi");
                System.out.println("12. Baca log transaksi");
                System.out.println("13. Simpan data");
                System.out.println("14. Muat data tersimpan");
                System.out.println("0. Simpan dan keluar");
                System.out.print("Pilih menu: ");
                if (!scanner.hasNext()) break;
                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1:
                    case 4:
                        sistem.tambahSiswa(SistemAbsensi.bacaDataSiswa(scanner));
                        break;
                    case 2:
                        sistem.lihatSemuaSiswa();
                        break;
                    case 3:
                        System.out.print("1. Nama / 2. NIM: ");
                        int mode = scanner.nextInt();
                        scanner.nextLine();
                        if (mode == 1) {
                            System.out.print("Nama: ");
                            SistemAbsensi.tampilkanSiswa(sistem.cariSiswa(scanner.nextLine()));
                        } else if (mode == 2) {
                            System.out.print("NIM: ");
                            int nim = scanner.nextInt();
                            scanner.nextLine();
                            SistemAbsensi.tampilkanSiswa(sistem.cariSiswa(nim));
                        } else {
                            throw new DataTidakValidException("Pilih mode 1 atau 2.");
                        }
                        break;
                    case 5:
                        System.out.print("NIM: ");
                        int nim = scanner.nextInt();
                        scanner.nextLine();
                        SistemAbsensi.tampilkanSiswa(sistem.cariDiMap(nim));
                        break;
                    case 6:
                        sistem.tampilkanSemuaMap();
                        break;
                    case 7:
                        System.out.print("ID guru: ");
                        String id = scanner.nextLine().trim().toUpperCase();
                        System.out.print("Nama guru: ");
                        String nama = scanner.nextLine().trim();
                        sistem.tambahGuru(new Guru(id, nama));
                        break;
                    case 8:
                        sistem.lihatSemuaGuru();
                        break;
                    case 9:
                        System.out.print("ID guru: ");
                        Guru hasil = sistem.cariGuru(scanner.nextLine().trim().toUpperCase());
                        System.out.println(hasil.getIdGuru() + " - " + hasil.getNama());
                        break;
                    case 10:
                        System.out.print("ID guru: ");
                        Guru guru = sistem.cariGuru(scanner.nextLine().trim().toUpperCase());
                        System.out.print("NIM siswa: ");
                        int nimSiswa = scanner.nextInt();
                        scanner.nextLine();
                        Siswa siswa = sistem.cariSiswa(nimSiswa);
                        System.out.print("Status (Hadir/Izin/Sakit/Alpa): ");
                        String status = scanner.nextLine().trim();
                        TransaksiAbsensi.prosesAbsensi(guru, siswa, status);
                        sistem.catatAbsensi();
                        break;
                    case 11:
                        sistem.tampilkanRekap();
                        break;

                    case 12:
                        sistem.bacaLogTransaksi();
                        break;

                    case 13:
                        sistem.simpanDataKeFile();
                        break;

                    case 14:
                        System.out.print("Muat ulang? Perubahan belum disimpan akan hilang (y/n): ");

                        if (scanner.nextLine().equalsIgnoreCase("y")) {
                            sistem.muatDataDariFile();
                        }
                        break;

                    case 0:
                        if (sistem.simpanDataKeFile()) {
                            System.out.println("Terima kasih! Program selesai.");
                            isRunning = false;
                        }
                        break;
                    default:
                        throw new DataTidakValidException("Pilihan menu tidak valid.");
                }
            } catch (InputMismatchException e) {
                System.out.println("[CATCH] Input harus berupa angka bulat.");
                scanner.nextLine();
            } catch (DataTidakValidException e) {
                System.out.println("[CATCH] Data tidak valid: " + e.getMessage());
            } catch (DataTidakDitemukanException e) {
                System.out.println("[CATCH] Pencarian gagal: " + e.getMessage());
            } finally {
                System.out.println("[FINALLY] Satu proses menu selesai.");
            }
        }
        scanner.close();
    }
}
