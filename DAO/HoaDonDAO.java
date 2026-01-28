/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.HoaDon;
import com.mycompany.ifour.model.HoaDonChiTiet;
import com.mycompany.ifour.util.XJdbc;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    public List<HoaDon> selectByMaKH(String maKH) {
        String sql = maKH == null ? "SELECT * FROM HoaDon" : "SELECT * FROM HoaDon WHERE MaKH = ?";
        List<HoaDon> list = new ArrayList<>();
        try {
            ResultSet rs = maKH == null ? XJdbc.executeQuery(sql) : XJdbc.executeQuery(sql, maKH);
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHD(rs.getString("MaHD"));
                hd.setMaKH(rs.getString("MaKH"));
                hd.setMaNV(rs.getString("MaNV"));
                hd.setMaKM(rs.getString("MaKM"));
                hd.setNgayLap(rs.getDate("NgayLap"));
                hd.setGiaSP(rs.getDouble("GiaSP"));
                hd.setGiaKM(rs.getDouble("GiaKM"));
                hd.setGiaCuoiCung(rs.getDouble("GiaCuoiCung"));
                hd.setTrangThai(rs.getString("TrangThai"));
                list.add(hd);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy danh sách hóa đơn: " + e.getMessage(), e);
        }
    }
    
    public List<HoaDonChiTiet> selectChiTietByMaHD(String maHD) {
        String sql = "SELECT * FROM HoaDonChiTiet WHERE MaHD = ?";
        List<HoaDonChiTiet> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.executeQuery(sql, maHD);
            while (rs.next()) {
                HoaDonChiTiet hdct = new HoaDonChiTiet();
                hdct.setMaHDCT(rs.getString("MaHDCT"));
                hdct.setMaHD(rs.getString("MaHD"));
                hdct.setMaSPCT(rs.getString("MaSPCT"));
                hdct.setSoLuong(rs.getInt("SoLuong"));
                hdct.setDonGia(rs.getDouble("DonGia"));
                list.add(hdct);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy chi tiết hóa đơn: " + e.getMessage(), e);
        }
    }
    
    public void insert(HoaDon hd) {
        String sql = "INSERT INTO HoaDon (MaHD, MaKH, MaNV, MaKM, NgayLap, GiaSP, GiaKM, GiaCuoiCung, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        XJdbc.executeUpdate(sql, 
            hd.getMaHD(),
            hd.getMaKH(),
            hd.getMaNV(),
            hd.getMaKM(),
            hd.getNgayLap(),
            hd.getGiaSP(),
            hd.getGiaKM(),
            hd.getGiaCuoiCung(),
            hd.getTrangThai()
        );
    }

    public void insertChiTiet(HoaDonChiTiet hdct) {
        String sql = "INSERT INTO HoaDonChiTiet (MaHDCT, MaHD, MaSPCT, SoLuong, DonGia) VALUES (?, ?, ?, ?, ?)";
        XJdbc.executeUpdate(sql,
            hdct.getMaHDCT(),
            hdct.getMaHD(),
            hdct.getMaSPCT(),
            hdct.getSoLuong(),
            hdct.getDonGia()
        );
    }

    public void delete(String maHD) {
        String sqlChiTiet = "DELETE FROM HoaDonChiTiet WHERE MaHD = ?";
        String sqlHoaDon = "DELETE FROM HoaDon WHERE MaHD = ?";
        XJdbc.executeUpdate(sqlChiTiet, maHD);
        XJdbc.executeUpdate(sqlHoaDon, maHD);
    }
}
