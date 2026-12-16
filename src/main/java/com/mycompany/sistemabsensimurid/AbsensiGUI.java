package com.mycompany.sistemabsensimurid;

import java.io.File;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AbsensiGUI extends Application {

    private SistemAbsensi sistem;
    private Stage stage;

    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label statistik;
    private Label status;
    private TextArea daftarSiswa;
    private TextField pencarian;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;
        sistem = new SistemAbsensi("Sistem Absensi Murid");

        // Muat data yang sebelumnya diinput pengguna
        if (new File("data_absensi.dat").exists()) {
            if (!sistem.muatDataDariFile()) {
                new Alert(Alert.AlertType.ERROR,
                        "Data gagal dimuat.").showAndWait();

                Platform.exit();
                return;
            }
        }

        sceneLogin = buatLogin();
        sceneDashboard = buatDashboard();

        tampilkanLogin();

        // Menyimpan data saat aplikasi ditutup
        stage.setOnCloseRequest(event -> {
            if (!sistem.simpanDataKeFile()) {
                event.consume();

                new Alert(Alert.AlertType.ERROR,
                        "Data gagal disimpan.").showAndWait();
            }
        });

        stage.show();
    }

    // ==========================
    // SCENE 1: HALAMAN LOGIN
    // ==========================

    private Scene buatLogin() {

        Label judul = new Label("SISTEM ABSENSI MURID");

        judul.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;");

        Label info = new Label("Silakan login terlebih dahulu");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button btnLogin = new Button("Masuk");
        Button btnReset = new Button("Reset");

        Label pesan = new Label("Login: admin / 1234");

        // Layout GridPane
        GridPane form = new GridPane();

        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);

        form.add(new Label("Username"), 0, 0);
        form.add(username, 1, 0);

        form.add(new Label("Password"), 0, 1);
        form.add(password, 1, 1);

        // Layout HBox
        HBox tombol = new HBox(10, btnLogin, btnReset);
        tombol.setAlignment(Pos.CENTER);

        // Layout VBox
        VBox root = new VBox(15, judul, info,
                form, tombol, pesan);

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        root.setStyle("-fx-background-color: #edf2f7;");

        Scene scene = new Scene(root, 450, 320);

        // ActionEvent Login
        Runnable login = () -> {

            if (username.getText().trim().equals("admin")
                    && password.getText().equals("1234")) {

                tampilkanDashboard();

                status.setText("Berhasil login.");

                username.clear();
                password.clear();

            } else {

                pesan.setText("Username atau password salah.");
            }
        };

        btnLogin.setOnAction(event -> login.run());
        password.setOnAction(event -> login.run());

        btnReset.setOnAction(event -> {
            username.clear();
            password.clear();
            pesan.setText("Form dikosongkan.");
        });

        // MouseEvent
        btnLogin.setOnMouseEntered(event -> {
            btnLogin.setStyle("-fx-background-color: lightblue;");
        });

        btnLogin.setOnMouseExited(event -> {
            btnLogin.setStyle("");
        });

        // KeyEvent
        scene.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ESCAPE) {

                username.clear();
                password.clear();

                pesan.setText("Form direset dengan ESC.");
            }
        });

        return scene;
    }

    // ==========================
    // SCENE 2: DASHBOARD
    // ==========================

    private Scene buatDashboard() {

        // Layout BorderPane
        BorderPane root = new BorderPane();

        // HEADER
        Label judul = new Label("SISTEM ABSENSI MURID");

        judul.setStyle(
                "-fx-font-size: 18px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: white;");

        Button btnLogout = new Button("Logout");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10, judul, spacer, btnLogout);

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12));
        header.setStyle("-fx-background-color: #315b83;");

        root.setTop(header);

        // SIDEBAR DAN FORM GURU
        statistik = new Label();

        TextField kodeGuru = new TextField();
        kodeGuru.setPromptText("Kode guru");

        TextField namaGuru = new TextField();
        namaGuru.setPromptText("Nama guru");

        Button btnTambahGuru = new Button("Tambah Guru");
        Button btnLihatGuru = new Button("Lihat Guru");
        Button btnSimpan = new Button("Simpan Data");
        Button btnMuat = new Button("Muat Data");
        Button btnLog = new Button("Baca Log");
        Button btnRefresh = new Button("Refresh");

        VBox sidebar = new VBox(
                10,
                new Label("INFORMASI"),
                statistik,
                new Separator(),
                new Label("Tambah Data Guru"),
                kodeGuru,
                namaGuru,
                btnTambahGuru,
                btnLihatGuru,
                new Separator(),
                btnSimpan,
                btnMuat,
                btnLog,
                btnRefresh
        );

        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: #e4eaf0;");

        root.setLeft(sidebar);

        // FORM SISWA
        ComboBox<String> jenis = new ComboBox<>();

        jenis.getItems().addAll(
                "Reguler", "Beasiswa", "Internasional");

        jenis.setValue("Reguler");

        TextField nama = new TextField();
        nama.setPromptText("Nama siswa");

        TextField npm = new TextField();
        npm.setPromptText("NIM / NPM");

        TextField hadir = new TextField();
        hadir.setPromptText("Jumlah hadir 0-16");

        TextField mataKuliah = new TextField();
        mataKuliah.setPromptText("Nama mata kuliah");

        Button btnTambahSiswa = new Button("Tambah Siswa");

        GridPane form = new GridPane();

        form.setHgap(10);
        form.setVgap(8);

        form.add(new Label("Jenis siswa"), 0, 0);
        form.add(jenis, 1, 0);

        form.add(new Label("Nama"), 0, 1);
        form.add(nama, 1, 1);

        form.add(new Label("NIM / NPM"), 0, 2);
        form.add(npm, 1, 2);

        form.add(new Label("Jumlah hadir"), 0, 3);
        form.add(hadir, 1, 3);

        form.add(new Label("Mata kuliah"), 0, 4);
        form.add(mataKuliah, 1, 4);

        form.add(btnTambahSiswa, 1, 5);

        // FORM TRANSAKSI ABSENSI
        TextField guruAbsen = new TextField();
        guruAbsen.setPromptText("Kode guru");

        TextField siswaAbsen = new TextField();
        siswaAbsen.setPromptText("NIM / NPM");

        ComboBox<String> pilihanStatus = new ComboBox<>();

        pilihanStatus.getItems().addAll(
                "Hadir", "Izin", "Sakit", "Alpa");

        pilihanStatus.setValue("Hadir");

        Button btnAbsen = new Button("Proses Absensi");

        HBox formAbsen = new HBox(
                8, guruAbsen, siswaAbsen,
                pilihanStatus, btnAbsen);

        // PENCARIAN DAN DAFTAR SISWA
        pencarian = new TextField();
        pencarian.setPromptText("Cari nama atau NPM...");

        daftarSiswa = new TextArea();
        daftarSiswa.setEditable(false);
        daftarSiswa.setWrapText(true);

        VBox.setVgrow(daftarSiswa, Priority.ALWAYS);

        VBox konten = new VBox(
                10,
                new Label("Tambah Data Siswa"),
                form,
                new Separator(),
                new Label("Transaksi Absensi"),
                formAbsen,
                new Separator(),
                new Label("Daftar Siswa"),
                pencarian,
                daftarSiswa
        );

        konten.setPadding(new Insets(15));

        root.setCenter(konten);

        // STATUS BAR
        status = new Label("Status: Siap digunakan.");

        HBox footer = new HBox(status);
        footer.setPadding(new Insets(10));
        footer.setStyle("-fx-background-color: #dce8de;");

        root.setBottom(footer);

        // ==========================
        // ACTION EVENT
        // ==========================

        // Menambahkan guru dari input pengguna
        btnTambahGuru.setOnAction(event -> {

            try {

                String kode = kodeGuru.getText()
                        .trim().toUpperCase();

                String namaG = namaGuru.getText().trim();

                if (kode.isEmpty() || namaG.isEmpty()) {
                    throw new DataTidakValidException(
                            "Kode dan nama guru wajib diisi.");
                }

                Guru guru = new Guru(kode, namaG);

                sistem.tambahGuru(guru);

                kodeGuru.clear();
                namaGuru.clear();

                refresh();

                status.setText(
                        "Guru berhasil ditambahkan: " + namaG);

            } catch (DataTidakValidException e) {
                status.setText(e.getMessage());
            }
        });

        // Menampilkan guru
        btnLihatGuru.setOnAction(event -> {
            tampilkanDialog(
                    "Daftar Guru",
                    sistem.getSemuaGuruTeks());
        });

        // Menambahkan siswa dari input pengguna
        btnTambahSiswa.setOnAction(event -> {

            try {

                String n = nama.getText().trim();

                long nomor = Long.parseLong(
                        npm.getText().trim());

                int jumlah = Integer.parseInt(
                        hadir.getText().trim());

                String mk = mataKuliah.getText().trim();

                if (n.isEmpty() || mk.isEmpty()
                        || nomor <= 0
                        || jumlah < 0
                        || jumlah > 16) {

                    throw new DataTidakValidException(
                            "Data siswa tidak valid.");
                }

                Siswa siswa;

                if (jenis.getValue().equals("Reguler")) {

                    siswa = new SiswaReguler(
                            n, nomor, jumlah, mk);

                } else if (jenis.getValue().equals("Beasiswa")) {

                    siswa = new SiswaBeasiswa(
                            n, nomor, jumlah, mk);

                } else {

                    siswa = new SiswaInternational(
                            n, nomor, jumlah, mk);
                }

                sistem.tambahSiswa(siswa);

                nama.clear();
                npm.clear();
                hadir.clear();
                mataKuliah.clear();
                pencarian.clear();

                refresh();

                status.setText(
                        "Siswa berhasil ditambahkan: " + n);

            } catch (NumberFormatException e) {

                status.setText(
                        "NPM dan jumlah hadir harus angka.");

            } catch (DataTidakValidException e) {

                status.setText(e.getMessage());
            }
        });

        // Transaksi absensi
        btnAbsen.setOnAction(event -> {

            try {

                Guru guru = sistem.cariGuru(
                        guruAbsen.getText().trim().toUpperCase());

                Siswa siswa = sistem.cariSiswa(
                        Long.parseLong(siswaAbsen.getText().trim()));

                TransaksiAbsensi.prosesAbsensi(
                        guru, siswa, pilihanStatus.getValue());

                sistem.catatAbsensi();

                pencarian.clear();
                refresh();

                status.setText(
                        "Absensi berhasil: " + siswa.getNama());

            } catch (NumberFormatException e) {

                status.setText("NPM harus berupa angka.");

            } catch (DataTidakDitemukanException
                    | DataTidakValidException e) {

                status.setText(e.getMessage());
            }
        });

        // Serialization
        btnSimpan.setOnAction(event -> {

            if (sistem.simpanDataKeFile()) {
                status.setText("Data berhasil disimpan.");
            } else {
                status.setText("Gagal menyimpan data.");
            }
        });

        // Deserialization
        btnMuat.setOnAction(event -> {

            Alert konfirmasi = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "Muat ulang data tersimpan?",
                    ButtonType.YES, ButtonType.NO);

            if (konfirmasi.showAndWait()
                    .orElse(ButtonType.NO) == ButtonType.YES) {

                if (sistem.muatDataDariFile()) {

                    pencarian.clear();
                    refresh();

                    status.setText("Data berhasil dimuat.");

                } else {

                    status.setText("Data gagal dimuat.");
                }
            }
        });

        // Membaca file log
        btnLog.setOnAction(event -> {
            tampilkanDialog(
                    "Riwayat Transaksi",
                    sistem.getLogTransaksiTeks());
        });

        btnRefresh.setOnAction(event -> {

            pencarian.clear();
            refresh();

            status.setText("Daftar siswa diperbarui.");
        });

        btnLogout.setOnAction(event -> {

            if (sistem.simpanDataKeFile()) {
                tampilkanLogin();
            } else {
                status.setText("Gagal menyimpan data.");
            }
        });

        // ==========================
        // KEY EVENT: LIVE SEARCH
        // ==========================

        pencarian.setOnKeyReleased(event -> {

            daftarSiswa.setText(
                    sistem.cariSiswaLiveTeks(pencarian.getText()));

            status.setText(
                    "Pencarian: " + pencarian.getText());
        });

        // ==========================
        // MOUSE EVENT
        // ==========================

        btnTambahSiswa.setOnMouseEntered(event -> {

            btnTambahSiswa.setStyle(
                    "-fx-background-color: lightblue;");
        });

        btnTambahSiswa.setOnMouseExited(event -> {
            btnTambahSiswa.setStyle("");
        });

        // Double-click untuk refresh daftar
        daftarSiswa.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2) {

                pencarian.clear();
                refresh();

                status.setText(
                        "Double-click: Daftar siswa diperbarui.");
            }
        });

        return new Scene(root, 1050, 740);
    }

    // Integrasi GUI dengan model
    private void refresh() {

        daftarSiswa.setText(
                sistem.cariSiswaLiveTeks(pencarian.getText()));

        statistik.setText(
                "Total siswa: " + sistem.getJumlahSiswa()
                + "\nTotal guru: " + sistem.getJumlahGuru()
                + "\nTransaksi: " + sistem.getJumlahTransaksi());
    }

    private void tampilkanDialog(String judul, String isi) {

        TextArea teks = new TextArea(isi);
        teks.setEditable(false);
        teks.setWrapText(true);

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);

        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.getDialogPane().setContent(teks);

        dialog.showAndWait();
    }

    // Menampilkan Scene Login
    private void tampilkanLogin() {

        stage.setTitle("Sistem Absensi - Login");
        stage.setMinWidth(420);
        stage.setMinHeight(320);
        stage.setScene(sceneLogin);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    // Menampilkan Scene Dashboard
    private void tampilkanDashboard() {

        stage.setTitle("Sistem Absensi - Dashboard");
        stage.setScene(sceneDashboard);
        stage.setResizable(true);
        stage.setMinWidth(950);
        stage.setMinHeight(680);
        stage.sizeToScene();
        stage.centerOnScreen();

        pencarian.clear();
        refresh();
    }

    public static void main(String[] args) {
        launch(args);
    }
}