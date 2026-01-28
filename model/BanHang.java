/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.model;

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
public class BanHang {
    private String MaSPCT;
    private String TenSp;
    private String TenMau;
    private String ChatLieu;
    private Double Gia;
    private Integer soLuongTon;
    public double getThanhTien() {
    return this.soLuongTon* this.Gia; 
}
}
