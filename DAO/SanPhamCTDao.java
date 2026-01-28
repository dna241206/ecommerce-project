/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.SanPham;
import com.mycompany.ifour.model.SanPhamCT;
import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Admin
 */
public class SanPhamCTDao {

    String getAllSQL = """
        SELECT 
            dbo.SanPhamChiTiet.MaSPCT, 
            dbo.SanPhamChiTiet.MaSP, 
            dbo.SanPhamChiTiet.MaMau, 
            dbo.SanPhamChiTiet.MaLD, 
            dbo.SanPhamChiTiet.MaImei, 
            dbo.SanPhamChiTiet.ImeiDayDu, 
            dbo.SanPhamChiTiet.Ram, 
            dbo.SanPhamChiTiet.BoNho, 
            dbo.MauSac.TenMau, 
            dbo.LoaiDay.ChatLieu, 
            dbo.SanPham.TenSP AS TenSP
        FROM     
            dbo.Imei 
            INNER JOIN dbo.SanPhamChiTiet ON dbo.Imei.MaImei = dbo.SanPhamChiTiet.MaImei 
            INNER JOIN dbo.LoaiDay ON dbo.SanPhamChiTiet.MaLD = dbo.LoaiDay.MaLD 
            INNER JOIN dbo.MauSac ON dbo.SanPhamChiTiet.MaMau = dbo.MauSac.MaMau 
            INNER JOIN dbo.SanPham ON dbo.SanPhamChiTiet.MaSP = dbo.SanPham.MaSP
    """;

    public SanPhamCT selectById(String maSPCT) {
        String sql = """
        SELECT 
            spct.MaSPCT, 
            spct.MaSP, 
            spct.MaMau, 
            spct.MaLD, 
            spct.MaImei, 
            spct.ImeiDayDu, 
            spct.Ram, 
            spct.BoNho,
            ms.TenMau, 
            ld.ChatLieu, 
            sp.TenSP AS TenSP
        FROM SanPhamChiTiet spct
        JOIN MauSac ms ON spct.MaMau = ms.MaMau
        JOIN LoaiDay ld ON spct.MaLD = ld.MaLD
        JOIN SanPham sp ON spct.MaSP = sp.MaSP
        JOIN Imei i ON spct.MaImei = i.MaImei
        WHERE spct.MaSPCT = ?
    """;
        List<SanPhamCT> list = selectBySql(sql, maSPCT);
        return list.isEmpty() ? null : list.get(0);
    }

    public void insert(SanPhamCT spct) {
        String sql = """
        INSERT INTO SanPhamChiTiet (MaSPCT, MaSP, MaMau, MaLD, MaImei, ImeiDayDu, Ram, BoNho)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    """;
        XJdbc.executeUpdate(sql,
                spct.getMaSPCT(),
                spct.getMaSP(),
                spct.getMaMau(),
                spct.getMaLD(),
                spct.getMaImei(),
                spct.getImeiDayDu(),
                spct.getRam(),
                spct.getBoNho()
        );
    }

    public void update(SanPhamCT spct) {
        String sql = """
        UPDATE SanPhamChiTiet 
        SET MaSP = ?, MaMau = ?, MaLD = ?, MaImei = ?, ImeiDayDu = ?, Ram = ?, BoNho = ?
        WHERE MaSPCT = ?
    """;
        XJdbc.executeUpdate(sql,
                spct.getMaSP(),
                spct.getMaMau(),
                spct.getMaLD(),
                spct.getMaImei(),
                spct.getImeiDayDu(),
                spct.getRam(),
                spct.getBoNho(),
                spct.getMaSPCT()
        );
    }

    public void delete(String maSPCT) {
        String sql = "DELETE FROM SanPhamChiTiet WHERE MaSPCT = ?";
        XJdbc.executeUpdate(sql, maSPCT);
    }

    public List<SanPhamCT> selectBySql(String sql, Object... args) {
        List<SanPhamCT> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                SanPhamCT spct = new SanPhamCT();
                spct.setMaSPCT(rs.getString("MaSPCT"));
                spct.setMaSP(rs.getString("MaSP"));
                spct.setTenSP(rs.getString("TenSP"));
                spct.setMaImei(rs.getString("MaImei"));
                spct.setImeiDayDu(rs.getString("ImeiDayDu"));
                spct.setRam(rs.getString("Ram"));
                spct.setBoNho(rs.getString("BoNho"));
                spct.setTenMau(rs.getString("TenMau"));
                spct.setChatLieu(rs.getString("ChatLieu"));
                list.add(spct);
            }
            rs.getStatement().getConnection().close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<SanPhamCT> selectByMaSP(String maSP) {
        String sql = """
            SELECT 
                spct.MaSPCT, 
                spct.MaSP, 
                spct.MaMau, 
                spct.MaLD, 
                spct.MaImei, 
                spct.ImeiDayDu, 
                spct.Ram, 
                spct.BoNho,
                ms.TenMau, 
                ld.ChatLieu, 
                sp.TenSP AS TenSP
            FROM SanPhamChiTiet spct
            JOIN MauSac ms ON spct.MaMau = ms.MaMau
            JOIN LoaiDay ld ON spct.MaLD = ld.MaLD
            JOIN SanPham sp ON spct.MaSP = sp.MaSP
            JOIN Imei i ON spct.MaImei = i.MaImei
            WHERE spct.MaSP = ?
        """;
        return selectBySql(sql, maSP);
    }

    public List<SanPhamCT> getAll() {
        return XQuery.getBeanList(SanPhamCT.class, getAllSQL);
    }

    public List<SanPham> getAll1() {
        String sql = "SELECT MaSP, TenSP, Gia, SoLuong, MoTa FROM SanPham";
        List<SanPham> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql);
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
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy danh sách sản phẩm: " + e.getMessage(), e);
        }
        return list;
    }
    
    public int countImeisByMaSP(String maSP) {
    String sql = """
        SELECT COUNT(*) FROM SanPhamChiTiet WHERE MaSP = ?
    """;
    try {
        ResultSet rs = XJdbc.query(sql, maSP);
        if (rs.next()) {
            return rs.getInt(1);
        }
        rs.getStatement().getConnection().close();
    } catch (Exception e) {
        throw new RuntimeException("Lỗi khi đếm số lượng IMEI theo MaSP: " + e.getMessage(), e);
    }
    return 0;
}

    
    

}
