/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.model;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author Dell 7530
 */

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class PhieuGiamGia {
    private String maKM;
    private String tenKM;
    private boolean loaiGiam;       
    private String mucGiamToiDa;
    private String dieuKienAD;
    private Date ngayBD;
    private Date ngayKT;
    private boolean trangThai;
    
    

}
