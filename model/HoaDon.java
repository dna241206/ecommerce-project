/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.model;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author HP
 */
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class HoaDon {

    private String MaHD;
    private String MaKH;
    private String MaNV;
    private String MaKM;
    private Date NgayLap;
    private double GiaSP;
    private double GiaKM;
    private String trangThai;
    private double GiaCuoiCung;
    private String tenKhachHang;
    private String sdtKhachHang;
    private List<HoaDonChiTiet> chiTietList = new ArrayList<>();
    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
