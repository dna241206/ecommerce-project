/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.KhachHang;
import com.mycompany.ifour.util.XJdbc;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TaiKhoanKhachHangDAO {
    
    public KhachHang selectByUsernamePassword(String username, String password) {
        String sql = "SELECT KhachHang.* FROM TaiKhoanKhachHang JOIN KhachHang ON TaiKhoanKhachHang.MaKH = KhachHang.MaKH WHERE TaiKhoanKhachHang.Username = ? AND TaiKhoanKhachHang.Password = ?";
        List<KhachHang> list = selectBySql(sql, username, password);
        return list.isEmpty() ? null : list.get(0);
    }

    private List<KhachHang> selectBySql(String sql, Object... args) {
        List<KhachHang> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.executeQuery(sql, args);
            while (rs.next()) {
                KhachHang kh = new KhachHang(
                    rs.getString("MaKH"),
                    rs.getString("HoTen"),
                    rs.getString("GioiTinh"),
                    rs.getString("SDT"),
                    rs.getString("Email")
                );
                list.add(kh);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi đọc dữ liệu tài khoản khách hàng", e);
        }
    }
}
