package com.mycompany.sistemabsensimurid.test;

import com.mycompany.sistemabsensimurid.model.*;
import java.time.LocalDate;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModelTest {

    private static void cek(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    public static void main(String[] args) throws Exception {

        Path folderUji = Files.createTempDirectory("uji-absensi");
        Path fileUji = folderUji.resolve("data_uji.dat");

        SistemAbsensi model = new SistemAbsensi(
                "Pengujian Model", fileUji.toString());

        System.out.println("=== PENGUJIAN MODEL MVC ===");

        try {

            // TC-01: Positive Testing
            Siswa siswa = model.daftarkanSiswa(
                    "Reguler", "Siswa Uji", 2517050001L,
                    10, "PBO", LocalDate.now(), "Testing");

            cek(siswa.getJumlahHadir() == 10,
                    "Jumlah hadir tidak sesuai.");

            cek(model.getJumlahSiswa() == 1,
                    "Jumlah siswa tidak sesuai.");

            System.out.println(
                    "[PASS] TC-01: Data valid berhasil ditambahkan.");

            // TC-02: Negative Testing - NPM duplikat
            try {

                model.daftarkanSiswa(
                        "Reguler", "Siswa Duplikat", 2517050001L,
                        10, "PBO", LocalDate.now(), "");

                throw new AssertionError(
                        "NPM duplikat seharusnya ditolak.");

            } catch (DataTidakValidException e) {

                cek(model.getJumlahSiswa() == 1,
                        "Data duplikat masuk.");

                System.out.println(
                        "[PASS] TC-02: NPM duplikat ditolak.");
            }

            // TC-03: Negative Testing - Rentang kehadiran
            try {

                model.daftarkanSiswa(
                        "Reguler", "Siswa Uji Dua", 2517050002L,
                        20, "PBO", LocalDate.now(), "");

                throw new AssertionError(
                        "Jumlah hadir tidak valid seharusnya ditolak.");

            } catch (DataTidakValidException e) {

                System.out.println(
                        "[PASS] TC-03: Rentang kehadiran divalidasi.");
            }

            // TC-04: Integration Testing - File I/O
            cek(model.simpanDataKeFile(),
                    "Penyimpanan gagal.");

            SistemAbsensi modelBaru = new SistemAbsensi(
                    "Pengujian Model", fileUji.toString());

            cek(modelBaru.muatDataDariFile(),
                    "Pemuatan data gagal.");

            cek(modelBaru.isNpmTerdaftar(2517050001L),
                    "Data siswa tidak ditemukan.");

            cek(modelBaru.cariSiswa(2517050001L)
                    .getJumlahHadir() == 10,
                    "Kehadiran berubah setelah dimuat.");

            System.out.println(
                    "[PASS] TC-04: Serialization dan Deserialization.");

            System.out.println("============================");
            System.out.println("HASIL: 4/4 PENGUJIAN BERHASIL");

        } finally {

            Files.deleteIfExists(fileUji);
            Files.deleteIfExists(folderUji);
        }
    }
}