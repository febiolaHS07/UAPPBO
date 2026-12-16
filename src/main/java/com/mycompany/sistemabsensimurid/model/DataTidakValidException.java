package com.mycompany.sistemabsensimurid.model;

public class DataTidakValidException extends Exception {

    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}