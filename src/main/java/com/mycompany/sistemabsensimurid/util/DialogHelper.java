package com.mycompany.sistemabsensimurid.util;

import java.util.Optional;
import javafx.scene.control.*;

public class DialogHelper {

    public static void tampilkanAlert(
            Alert.AlertType tipe, String judul, String pesan) {

        Alert alert = new Alert(tipe);

        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);

        alert.showAndWait();
    }

    public static boolean konfirmasi(
            String judul, String pesan) {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION);

        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);

        Optional<ButtonType> hasil = alert.showAndWait();

        return hasil.isPresent()
                && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> inputTeks(
            String judul, String pesan) {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle(judul);
        dialog.setHeaderText(null);
        dialog.setContentText(pesan);

        return dialog.showAndWait();
    }
}