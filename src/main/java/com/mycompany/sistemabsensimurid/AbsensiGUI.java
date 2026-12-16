package com.mycompany.sistemabsensimurid;

import com.mycompany.sistemabsensimurid.model.*;
import com.mycompany.sistemabsensimurid.controller.DashboardController;
import com.mycompany.sistemabsensimurid.util.DialogHelper;
import java.io.File;
import java.io.IOException;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;

public class AbsensiGUI extends Application {

    private Stage stage;
    private Scene sceneLogin;

    private SistemAbsensi sistem;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        sistem = new SistemAbsensi(
                "Sistem Absensi Murid");

        // Memuat data lama
        if (sistem.adaFileData()) {

            if (!sistem.muatDataDariFile()) {

                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Gagal Memuat Data",
                        "File penyimpanan tidak dapat dibaca.");

                Platform.exit();
                return;
            }
        }

        sceneLogin = buatLogin();

        tampilkanLogin();

        // WindowEvent dan konfirmasi penutupan
        stage.setOnCloseRequest(event -> {

            boolean setuju = DialogHelper.konfirmasi(
                    "Konfirmasi Keluar",
                    "Simpan data dan tutup aplikasi?");

            if (!setuju) {

                event.consume();

            } else if (!sistem.simpanDataKeFile()) {

                event.consume();

                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Gagal Menyimpan",
                        "Data belum berhasil disimpan.");
            }
        });

        stage.show();
    }

    // SCENE LOGIN
    private Scene buatLogin() {

        Label judul = new Label(
                "SISTEM ABSENSI MURID");

        judul.setStyle(
                "-fx-font-size: 22px;"
                + "-fx-font-weight: bold;");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button btnLogin = new Button("Masuk");
        Button btnReset = new Button("Reset");

        Label pesan = new Label("Login: admin / 1234");

        GridPane form = new GridPane();

        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);

        form.add(new Label("Username"), 0, 0);
        form.add(username, 1, 0);

        form.add(new Label("Password"), 0, 1);
        form.add(password, 1, 1);

        HBox tombol = new HBox(
                10, btnLogin, btnReset);

        tombol.setAlignment(Pos.CENTER);

        VBox root = new VBox(
                15, judul, form, tombol, pesan);

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        root.setStyle("-fx-background-color: #edf2f7;");

        Scene scene = new Scene(root, 450, 320);

        Runnable reset = () -> {

            username.clear();
            password.clear();

            username.setStyle("");
            password.setStyle("");

            pesan.setText("Form dikosongkan.");
        };

        Runnable login = () -> {

            username.setStyle("");
            password.setStyle("");

            String user = username.getText().trim();
            String pass = password.getText();

            // Validasi kolom kosong
            if (user.isEmpty() || pass.isEmpty()) {

                if (user.isEmpty()) {
                    username.setStyle("-fx-border-color: red;");
                }

                if (pass.isEmpty()) {
                    password.setStyle("-fx-border-color: red;");
                }

                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Login Gagal",
                        "Username dan password wajib diisi.");

                return;
            }

            if (user.equals("admin")
                    && pass.equals("1234")) {

                if (tampilkanDashboard()) {
                    reset.run();
                }

            } else {

                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Login Gagal",
                        "Username atau password salah.");
            }
        };

        btnLogin.setOnAction(event -> login.run());

        password.setOnAction(event -> login.run());

        btnReset.setOnAction(event -> reset.run());

        btnLogin.setOnMouseEntered(event -> {

            btnLogin.setStyle(
                    "-fx-background-color: lightblue;");
        });

        btnLogin.setOnMouseExited(event -> {

            btnLogin.setStyle("");
        });

        scene.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ESCAPE) {

                reset.run();
                event.consume();
            }
        });

        return scene;
    }

    private void tampilkanLogin() {

        stage.setTitle("Sistem Absensi - Login");

        stage.setMinWidth(420);
        stage.setMinHeight(320);

        stage.setScene(sceneLogin);

        stage.sizeToScene();
        stage.setResizable(false);
        stage.centerOnScreen();
    }

    // MEMUAT DASHBOARD FXML
    private boolean tampilkanDashboard() {

        try {

            FXMLLoader loader = new FXMLLoader(
            getClass().getResource(
            "/com/mycompany/sistemabsensimurid/view/DashboardView.fxml"));

            Parent root = loader.load();

            DashboardController controller =
                    loader.getController();

            controller.initData(
                    sistem, this::tampilkanLogin);

            Scene dashboard = new Scene(root);

            stage.setTitle(
                    "Sistem Absensi Murid - Dashboard");

            stage.setScene(dashboard);
            stage.setResizable(true);

            stage.setMinWidth(850);
            stage.setMinHeight(600);

            stage.sizeToScene();
            stage.centerOnScreen();

            return true;

        } catch (IOException | RuntimeException e) {

            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "FXML Gagal Dimuat",
                    "Periksa file DashboardView.fxml dan Controller.");

            e.printStackTrace();

            return false;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}