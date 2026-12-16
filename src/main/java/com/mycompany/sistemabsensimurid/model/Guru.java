/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemabsensimurid.model;
import java.io.Serializable;
/**
 *
 * @author Febiola
 */
public class Guru implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idGuru;
    private String nama;

    public Guru(String idGuru, String nama) {
        this.idGuru = idGuru;
        this.nama = nama;
    }

    public String getIdGuru() {
        return idGuru;
    }

    public String getNama() {
        return nama;
    }
}