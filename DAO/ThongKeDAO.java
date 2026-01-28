/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.DoanhThuThongKe;
import com.mycompany.ifour.model.MatHangThongKe;
import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author FPT
 */


import com.mycompany.ifour.util.XJdbc;
import java.sql.ResultSet;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class ThongKeDAO {

    public List<DoanhThuThongKe> getDoanhThuTheoNgay() {
        String sql = "SELECT CONVERT(date, NgayLap) as NgayLap, COUNT(*) as SoHoaDon, SUM(GiaCuoiCung) as TongDoanhThu " +
                     "FROM HoaDon " +
                     "GROUP BY CONVERT(date, NgayLap)";
        List<DoanhThuThongKe> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.executeQuery(sql);
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            while (rs.next()) {
                DoanhThuThongKe dttk = new DoanhThuThongKe();
                dttk.setNgayLap(dateFormat.format(rs.getDate("NgayLap")));
                dttk.setSoHoaDon(rs.getInt("SoHoaDon"));
                dttk.setTongDoanhThu(rs.getDouble("TongDoanhThu"));
                list.add(dttk);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy doanh thu theo ngày: " + e.getMessage(), e);
        }
    }

    public List<MatHangThongKe> getThongKeMatHang() {
        String sql = "SELECT sp.MaSP, sp.TenSP, SUM(hdct.SoLuong) as SoLuongBan, SUM(hdct.SoLuong * hdct.DonGia) as TongDoanhThu " +
                     "FROM HoaDonChiTiet hdct " +
                     "JOIN SanPhamChiTiet spct ON hdct.MaSPCT = spct.MaSPCT " +
                     "JOIN SanPham sp ON spct.MaSP = sp.MaSP " +
                     "GROUP BY sp.MaSP, sp.TenSP";
        List<MatHangThongKe> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.executeQuery(sql);
            while (rs.next()) {
                MatHangThongKe mhtk = new MatHangThongKe();
                mhtk.setMaSP(rs.getString("MaSP"));
                mhtk.setTenSP(rs.getString("TenSP"));
                mhtk.setSoLuongBan(rs.getInt("SoLuongBan"));
                mhtk.setTongDoanhThu(rs.getDouble("TongDoanhThu"));
                list.add(mhtk);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy thống kê mặt hàng: " + e.getMessage(), e);
        }
    }

    public double getTongDoanhThuNgay() {
        String sql = "SELECT SUM(GiaCuoiCung) as TongDoanhThu FROM HoaDon WHERE CONVERT(date, NgayLap) = ?";
        Date currentDate = new Date(System.currentTimeMillis()); 
        try {
            ResultSet rs = XJdbc.executeQuery(sql, currentDate);
            if (rs.next()) {
                double tongDoanhThu = rs.getDouble("TongDoanhThu");
                rs.getStatement().getConnection().close();
                return tongDoanhThu;
            }
            rs.getStatement().getConnection().close();
            return 0.0;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy tổng doanh thu ngày: " + e.getMessage(), e);
        }
    }

    public double getTongDoanhThuThang() {
        String sql = "SELECT SUM(GiaCuoiCung) as TongDoanhThu FROM HoaDon WHERE MONTH(NgayLap) = ? AND YEAR(NgayLap) = ?";
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int currentMonth = cal.get(java.util.Calendar.MONTH) + 1; 
        int currentYear = cal.get(java.util.Calendar.YEAR); 
        try {
            ResultSet rs = XJdbc.executeQuery(sql, currentMonth, currentYear);
            if (rs.next()) {
                double tongDoanhThu = rs.getDouble("TongDoanhThu");
                rs.getStatement().getConnection().close();
                return tongDoanhThu;
            }
            rs.getStatement().getConnection().close();
            return 0.0;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy tổng doanh thu tháng: " + e.getMessage(), e);
        }
    }

    public double getTongDoanhThuNam() {
        String sql = "SELECT SUM(GiaCuoiCung) as TongDoanhThu FROM HoaDon WHERE YEAR(NgayLap) = ?";
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR); 
        try {
            ResultSet rs = XJdbc.executeQuery(sql, currentYear);
            if (rs.next()) {
                double tongDoanhThu = rs.getDouble("TongDoanhThu");
                rs.getStatement().getConnection().close();
                return tongDoanhThu;
            }
            rs.getStatement().getConnection().close();
            return 0.0;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy tổng doanh thu năm: " + e.getMessage(), e);
        }
    }
}
