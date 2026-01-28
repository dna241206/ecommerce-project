/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.SanPham;
import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Admin
 */
public class SanPhamDAO {

    String getAllSQL = """
                       SELECT 
                           sp.MaSP, sp.TenSP, sp.Gia, sp.SoLuong, sp.MoTa,
                           ms.TenMau AS MauSac,
                           ld.ChatLieu AS LoaiDay
                       FROM SanPham sp
                       LEFT JOIN SanPhamChiTiet spct ON sp.MaSP = spct.MaSP
                       LEFT JOIN MauSac ms ON spct.MaMau = ms.MaMau
                       LEFT JOIN LoaiDay ld ON spct.MaLD = ld.MaLD
                       """;

    public List<SanPham> getAll() {
        return XQuery.getBeanList(SanPham.class, getAllSQL);
    }

    public void insert(SanPham sp) {
        String sql = "INSERT INTO SanPham (MaSP, TenSP, Gia, SoLuong, MoTa) VALUES (?, ?, ?, ?, ?)";
        XJdbc.executeUpdate(sql, sp.getMaSP(), sp.getTenSP(), sp.getGia(), sp.getSoLuong(), sp.getMoTa());
    }

    public void update(SanPham sp) {
        String sql = "UPDATE SanPham SET TenSP=?, Gia=?, SoLuong=?, MoTa=? WHERE MaSP=?";
        XJdbc.executeUpdate(sql, sp.getTenSP(), sp.getGia(), sp.getSoLuong(), sp.getMoTa(), sp.getMaSP());
    }

    public void delete(String maSP) {
        String sql = "DELETE FROM SanPham WHERE MaSP=?";
        XJdbc.executeUpdate(sql, maSP);
    }

    public List<SanPham> selectAll() {
        String sql = "SELECT * FROM SanPham";
        return selectBySql(sql);
    }

    public List<SanPham> searchByName(String keyword) {
        String sql = """
        SELECT 
                    sp.MaSP, sp.TenSP, sp.Gia, sp.SoLuong, sp.MoTa
                FROM SanPham sp
                LEFT JOIN SanPhamChiTiet spct ON sp.MaSP = spct.MaSP
                WHERE sp.TenSP LIKE ?
    """;
        return XQuery.getBeanList(SanPham.class, sql, "%" + keyword + "%");
    }

    private List<SanPham> selectBySql(String sql, Object... args) {
        List<SanPham> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.executeQuery(sql, args);
            while (rs.next()) {
                SanPham sp = new SanPham();
                sp.setMaSP(rs.getString("MaSP"));
                sp.setTenSP(rs.getString("TenSP"));
                sp.setGia(rs.getDouble("Gia"));
                sp.setSoLuong(rs.getInt("SoLuong"));
                sp.setMoTa(rs.getString("MoTa"));
                list.add(sp);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public SanPham selectById(String maSP) {
        String sql = "SELECT * FROM SanPham WHERE MaSP = ?";
        List<SanPham> list = selectBySql(sql, maSP);
        return list.isEmpty() ? null : list.get(0);
    }
    
    public void updateSoLuong(String maSP, int soLuong) {
        String sql = "UPDATE SanPham SET SoLuong = ? WHERE MaSP = ?";
        XJdbc.executeUpdate(sql, soLuong, maSP);
    }

}
