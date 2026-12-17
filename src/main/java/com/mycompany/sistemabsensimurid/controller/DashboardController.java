package com.mycompany.sistemabsensimurid.controller;
import com.mycompany.sistemabsensimurid.model.*;
import com.mycompany.sistemabsensimurid.util.DialogHelper;
import com.mycompany.sistemabsensimurid.model.DataTidakDitemukanException;
import com.mycompany.sistemabsensimurid.model.DataTidakValidException;
import com.mycompany.sistemabsensimurid.model.TransaksiAbsensi;
import com.mycompany.sistemabsensimurid.model.SistemAbsensi;
import com.mycompany.sistemabsensimurid.model.Guru;
import com.mycompany.sistemabsensimurid.model.SiswaInternational;
import com.mycompany.sistemabsensimurid.model.SiswaBeasiswa;
import com.mycompany.sistemabsensimurid.model.SiswaReguler;
import com.mycompany.sistemabsensimurid.model.Siswa;
import java.time.LocalDate;
import java.util.Optional;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.control.Alert.AlertType;

public class DashboardController {

    private SistemAbsensi sistem;
    private Runnable aksiLogout;

    // Komponen FXML Data Siswa
    @FXML private ComboBox<String> jenis;
    @FXML private TextField nama;
    @FXML private TextField npm;
    @FXML private TextField hadir;
    @FXML private TextField mataKuliah;
    @FXML private DatePicker tanggalDaftar;
    @FXML private TextArea catatan;
    @FXML private CheckBox konfirmasiData;

    @FXML private Button btnTambahSiswa;
    @FXML private Button btnResetSiswa;

    @FXML private Label errorSiswa;
    @FXML private TextField pencarian;
    @FXML private ListView<Siswa> listSiswa;

    // Komponen FXML Data Guru
    @FXML private TextField kodeGuru;
    @FXML private TextField namaGuru;
    @FXML private TextArea daftarGuru;

    // Komponen FXML Transaksi
    @FXML private TextField guruAbsen;
    @FXML private TextField siswaAbsen;
    @FXML private ComboBox<String> statusAbsen;
    @FXML private TextArea logTransaksi;

    @FXML private Label statistik;
    @FXML private Label status;

    // Dipanggil otomatis oleh FXMLLoader
    @FXML
    public void initialize() {

        jenis.getItems().addAll(
                "Reguler", "Beasiswa", "Internasional");

        statusAbsen.getItems().addAll(
                "Hadir", "Izin", "Sakit", "Alpa");

        statusAbsen.setValue("Hadir");

        // Menentukan tampilan objek pada ListView
        listSiswa.setCellFactory(list -> new ListCell<Siswa>() {

            @Override
            protected void updateItem(Siswa siswa, boolean kosong) {

                super.updateItem(siswa, kosong);

                if (kosong || siswa == null) {
                    setText(null);
                } else {
                    setText(siswa.getNim()
                            + " | " + siswa.getNama()
                            + " | Hadir: "
                            + siswa.getJumlahHadir() + "/16");
                }
            }
        });
    }

    public void initData(
            SistemAbsensi sistem, Runnable aksiLogout) {

        this.sistem = sistem;
        this.aksiLogout = aksiLogout;

        refresh();
    }

    // ==========================
    // ACTION EVENT
    // ==========================

    @FXML
    private void handleAksiSiswa(ActionEvent event) {

        // Menggunakan parameter getSource()
        if (event.getSource() == btnTambahSiswa) {

            tambahSiswa();

        } else if (event.getSource() == btnResetSiswa) {

            resetForm();

            status.setText("Form berhasil dikosongkan.");
        }
    }
    private boolean validasiFormSiswa() {

    bersihkanError();

    if (jenis.getValue() == null) {
        tolak(jenis, "Jenis siswa wajib dipilih.");
        return false;
    }

    if (nama.getText().trim().length() < 3) {
        tolak(nama, "Nama minimal 3 karakter.");
        return false;
    }

    if (!npm.getText().trim().matches("[1-9][0-9]{9}")) {
        tolak(npm, "NPM harus 10 digit angka.");
        return false;
    }

    if (hadir.getText().trim().isEmpty()) {
        tolak(hadir, "Jumlah hadir wajib diisi.");
        return false;
    }

    if (mataKuliah.getText().trim().isEmpty()) {
        tolak(mataKuliah, "Mata kuliah wajib diisi.");
        return false;
    }

    if (tanggalDaftar.getValue() == null) {
        tolak(tanggalDaftar, "Tanggal wajib dipilih.");
        return false;
    }

    if (!konfirmasiData.isSelected()) {
        tolak(konfirmasiData,
                "Centang konfirmasi kebenaran data.");
        return false;
    }

    return true;
}

private void tambahSiswa() {

    if (!validasiFormSiswa()) {
        return;
    }

    try {

        long nomorNpm = Long.parseLong(
                npm.getText().trim());

        int jumlah = Integer.parseInt(
                hadir.getText().trim());

        // Mengirim data ke Model
        Siswa siswa = sistem.daftarkanSiswa(
                jenis.getValue(),
                nama.getText().trim(),
                nomorNpm,
                jumlah,
                mataKuliah.getText().trim(),
                tanggalDaftar.getValue(),
                catatan.getText().trim());

        resetForm();
        pencarian.clear();
        refresh();

        status.setText(
                "Siswa berhasil ditambahkan: "
                + siswa.getNama());

        DialogHelper.tampilkanAlert(
                AlertType.INFORMATION,
                "Berhasil",
                "Data siswa berhasil ditambahkan.");

    } catch (NumberFormatException e) {

        hadir.setStyle("-fx-border-color: red;");

        errorSiswa.setText(
                "Jumlah hadir harus berupa angka.");

        DialogHelper.tampilkanAlert(
                AlertType.ERROR,
                "Kesalahan Input",
                "Jumlah hadir harus berupa angka bulat.");

    } catch (DataTidakValidException e) {

        errorSiswa.setText(e.getMessage());

        status.setText("Validasi gagal.");

        DialogHelper.tampilkanAlert(
                AlertType.WARNING,
                "Data Tidak Valid",
                e.getMessage());

    } catch (Exception e) {

        DialogHelper.tampilkanAlert(
                AlertType.ERROR,
                "Kesalahan Sistem",
                "Terjadi kesalahan: " + e.getMessage());

        e.printStackTrace();
    }
}
    // ==========================
    // KEY EVENT
    // ==========================

    @FXML
    private void handleEnter(KeyEvent event) {

        if (event.getCode() == KeyCode.ENTER) {

            event.consume();
            tambahSiswa();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {

        muatDaftarSiswa();

        status.setText(
                "Pencarian: " + pencarian.getText());
    }

    // ==========================
    // MOUSE EVENT
    // ==========================

    @FXML
    private void handleKlikSiswa(MouseEvent event) {

        if (event.getButton() == MouseButton.PRIMARY
                && event.getClickCount() == 2) {

            Siswa siswa = listSiswa
                    .getSelectionModel()
                    .getSelectedItem();

            if (siswa != null) {

                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Detail Siswa",
                        siswa.getDetailTeks());
            }
        }
    }
    @FXML
private void handleHapusSiswa() {

    Siswa siswa = listSiswa.getSelectionModel()
            .getSelectedItem();

    if (siswa == null) {
        DialogHelper.tampilkanAlert(
                AlertType.WARNING,
                "Peringatan",
                "Pilih siswa yang ingin dihapus.");
        return;
    }

    if (DialogHelper.konfirmasi(
            "Konfirmasi Hapus",
            "Hapus siswa " + siswa.getNama() + "?")) {

        try {
            sistem.hapusSiswa(siswa.getNim());

            refresh();

            status.setText("Siswa berhasil dihapus.");

            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Berhasil",
                    "Data siswa berhasil dihapus.");

        } catch (DataTidakDitemukanException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal",
                    e.getMessage());
        }
    }
}

    // ==========================
    // TEXT INPUT DIALOG
    // ==========================

    @FXML
    private void handleCariDialog(ActionEvent event) {

        Optional<String> hasil = DialogHelper.inputTeks(
                "Pencarian Siswa",
                "Masukkan NPM siswa:");

        hasil.ifPresent(teks -> {

            try {

                long nomor = Long.parseLong(teks.trim());

                Siswa siswa = sistem.cariSiswa(nomor);

                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Data Ditemukan",
                        siswa.getDetailTeks());

            } catch (NumberFormatException e) {

                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "NPM Tidak Valid",
                        "NPM harus berupa angka.");

            } catch (DataTidakDitemukanException e) {

                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Tidak Ditemukan",
                        e.getMessage());
            }
        });
    }

    // ==========================
    // DATA GURU
    // ==========================

    @FXML
    private void handleTambahGuru(ActionEvent event) {

        String kode = kodeGuru.getText()
                .trim().toUpperCase();

        String n = namaGuru.getText().trim();

        kodeGuru.setStyle("");
        namaGuru.setStyle("");

        if (kode.isEmpty() || n.length() < 3) {

            if (kode.isEmpty()) {
                kodeGuru.setStyle("-fx-border-color: red;");
            }

            if (n.length() < 3) {
                namaGuru.setStyle("-fx-border-color: red;");
            }

            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Guru",
                    "Kode wajib diisi dan nama minimal 3 karakter.");

            return;
        }

        try {

            sistem.tambahGuru(new Guru(kode, n));

            kodeGuru.clear();
            namaGuru.clear();

            refresh();

            status.setText("Guru berhasil ditambahkan.");

            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Berhasil",
                    "Data guru berhasil ditambahkan.");

        } catch (DataTidakValidException e) {

            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Data Guru Tidak Valid",
                    e.getMessage());
        }
    }

    // ==========================
    // TRANSAKSI ABSENSI
    // ==========================

    @FXML
private void handleAbsensi(ActionEvent event) {

    String kode = guruAbsen.getText()
            .trim().toUpperCase();

    String nomor = siswaAbsen.getText().trim();

    if (kode.isEmpty() || nomor.isEmpty()
            || statusAbsen.getValue() == null) {

        DialogHelper.tampilkanAlert(
                AlertType.WARNING,
                "Data Belum Lengkap",
                "Lengkapi seluruh input absensi.");

        return;
    }

    try {

        String hasil = sistem.prosesTransaksi(
                kode,
                Long.parseLong(nomor),
                statusAbsen.getValue());

        refresh();

        status.setText("Absensi berhasil diproses.");

        DialogHelper.tampilkanAlert(
                AlertType.INFORMATION,
                "Absensi Berhasil",
                hasil);

    } catch (NumberFormatException e) {

        DialogHelper.tampilkanAlert(
                AlertType.ERROR,
                "Kesalahan Input",
                "NPM harus berupa angka.");

    } catch (DataTidakDitemukanException
            | DataTidakValidException e) {

        DialogHelper.tampilkanAlert(
                AlertType.ERROR,
                "Transaksi Gagal",
                e.getMessage());
    }
}
    // ==========================
    // FILE I/O DAN PENYIMPANAN
    // ==========================

    @FXML
    private void handleRefreshLog(ActionEvent event) {

        logTransaksi.setText(
                sistem.getLogTransaksiTeks());

        status.setText("Log transaksi diperbarui.");
    }

    @FXML
    private void handleSimpan(ActionEvent event) {

        if (sistem.simpanDataKeFile()) {

            status.setText("Data berhasil disimpan.");

            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Penyimpanan Berhasil",
                    "Data tersimpan pada data_absensi.dat.");

        } else {

            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Penyimpanan Gagal",
                    "Data gagal disimpan.");
        }
    }

    @FXML
    private void handleMuat(ActionEvent event) {

        boolean setuju = DialogHelper.konfirmasi(
                "Muat Data",
                "Perubahan yang belum disimpan akan hilang. Lanjutkan?");

        if (setuju) {

            if (sistem.muatDataDariFile()) {

                pencarian.clear();
                refresh();

                status.setText("Data berhasil dimuat.");

            } else {

                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Gagal Memuat",
                        "File data tidak tersedia atau tidak dapat dibaca.");
            }
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {

        boolean setuju = DialogHelper.konfirmasi(
                "Konfirmasi Logout",
                "Simpan data dan kembali ke halaman login?");

        if (setuju) {

            if (sistem.simpanDataKeFile()) {

                aksiLogout.run();

            } else {

                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Gagal Logout",
                        "Data gagal disimpan.");
            }
        }
    }

    // ==========================
    // METHOD BANTUAN
    // ==========================

    private void tolak(Control komponen, String pesan) {

        komponen.setStyle("-fx-border-color: red;");

        errorSiswa.setText(pesan);

        status.setText("Validasi gagal.");

        DialogHelper.tampilkanAlert(
                AlertType.WARNING,
                "Validasi Gagal",
                pesan);

        komponen.requestFocus();
    }

    private void bersihkanError() {

        errorSiswa.setText("");

        jenis.setStyle("");
        nama.setStyle("");
        npm.setStyle("");
        hadir.setStyle("");
        mataKuliah.setStyle("");
        tanggalDaftar.setStyle("");
        konfirmasiData.setStyle("");
    }

    private void resetForm() {

        jenis.getSelectionModel().clearSelection();

        nama.clear();
        npm.clear();
        hadir.clear();
        mataKuliah.clear();

        tanggalDaftar.setValue(null);

        catatan.clear();

        konfirmasiData.setSelected(false);

        bersihkanError();
    }

    private void muatDaftarSiswa() {

        String kunci = pencarian.getText()
                .trim().toLowerCase();

        listSiswa.getItems().clear();

        for (Siswa siswa : sistem.getDaftarSiswaGUI()) {

            if (siswa.getNama().toLowerCase().contains(kunci)
                    || String.valueOf(siswa.getNim())
                            .contains(kunci)) {

                listSiswa.getItems().add(siswa);
            }
        }
    }

    private void refresh() {

        muatDaftarSiswa();

        daftarGuru.setText(
                sistem.getSemuaGuruTeks());

        logTransaksi.setText(
                sistem.getLogTransaksiTeks());

        statistik.setText(
                "Total siswa: " + sistem.getJumlahSiswa()
                + " | Total guru: " + sistem.getJumlahGuru()
                + " | Transaksi: " + sistem.getJumlahTransaksi());
    }
}