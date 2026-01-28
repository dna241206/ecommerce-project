/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.BanHang;
import com.mycompany.ifour.model.HoaDon;
import com.mycompany.ifour.util.XJdbc;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

/**
 *
 * @author HP
 */
public class HoaDonChoDAO {

   public String createHoaDon(String tenNguoiNhan, String sdt, String tinhTrang, double tongTien, List<BanHang> banHangList) {
        String maHD = "HDCHO" + System.currentTimeMillis(); 
        String sqlHD = "INSERT INTO hoadoncho (MaHD, TenNguoiNhan, SDT, TinhTrang, TongTien, NgayTao) VALUES (?, ?, ?, ?, ?, GETDATE())";
        String sqlCTHD = "INSERT INTO ChiTietHoaDonCho (MaHD, TenSp, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = XJdbc.openConnection();
             PreparedStatement pstmtHD = conn.prepareStatement(sqlHD);
             PreparedStatement pstmtCTHD = conn.prepareStatement(sqlCTHD)) {

            pstmtHD.setString(1, maHD);
            pstmtHD.setString(2, tenNguoiNhan);
            pstmtHD.setString(3, sdt);
            pstmtHD.setString(4, tinhTrang);
            pstmtHD.setDouble(5, tongTien);
            pstmtHD.executeUpdate();

            for (BanHang gh : banHangList) {
                pstmtCTHD.setString(1, maHD);
                pstmtCTHD.setString(2, gh.getTenSp());
                pstmtCTHD.setInt(3, gh.getSoLuongTon());
                pstmtCTHD.setDouble(4, gh.getGia());
                pstmtCTHD.setDouble(5, gh.getThanhTien());
                pstmtCTHD.executeUpdate();
            }

            return maHD;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi tạo hóa đơn chờ: " + e.getMessage());
        }
    }
}
