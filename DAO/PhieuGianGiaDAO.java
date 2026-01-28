/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.PhieuGiamGia;
import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author Dell 7530
 */
public class PhieuGianGiaDAO {

    String getAllSQL = """
                        SELECT [MaKM],[TenKM],[LoaiGiam],[MucGiamToiDa],[DieuKienAD],
                               [NgayBD],[NgayKT],[TrangThai]
                        FROM PhieuGiamGia
                        """;

    public List<PhieuGiamGia> getAll() {
        return XQuery.getBeanList(PhieuGiamGia.class, getAllSQL);
    }

    public boolean addKhuyenMai(PhieuGiamGia km) {
        String sql = "INSERT INTO PhieuGiamGia (MaKM, TenKM, loaiGiam, mucGiamToiDa, dieuKienAD, ngayBD, ngayKT, trangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            int result = XJdbc.executeUpdate(sql,
                    km.getMaKM(),
                    km.getTenKM(),
                    km.isLoaiGiam(),
                    km.getMucGiamToiDa(),
                    km.getDieuKienAD(),
                    new java.sql.Date(km.getNgayBD().getTime()),
                    new java.sql.Date(km.getNgayKT().getTime()),
                    km.isTrangThai()
            );
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi thêm khuyến mãi: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteKhuyenMai(String maKM) {
        String sql = "DELETE FROM PhieuGiamGia WHERE MaKM = ?";
        int result = XJdbc.executeUpdate(sql, maKM);
        return result > 0;
    }

    public boolean updateKhuyenMai(PhieuGiamGia km) {
        String sql = "UPDATE PhieuGiamGia SET TenKM = ?, loaiGiam = ?, mucGiamToiDa = ?, dieuKienAD = ?, ngayBD = ?, ngayKT = ?, trangThai = ? WHERE MaKM = ?";
        int result = XJdbc.executeUpdate(sql,
                km.getTenKM(),
                km.isLoaiGiam(),
                km.getMucGiamToiDa(),
                km.getDieuKienAD(),
                km.getNgayBD(),
                km.getNgayKT(),
                km.isTrangThai(),
                km.getMaKM()
        );
        return result > 0;
    }

    public List<PhieuGiamGia> timKiem(String keyword) {
        List<PhieuGiamGia> list = new ArrayList<>();
        String sql = "SELECT * FROM PhieuGiamGia WHERE MaKM LIKE ? OR TenKM LIKE ?";
        try (
                Connection con = XJdbc.openConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                PhieuGiamGia km = new PhieuGiamGia();
                km.setMaKM(rs.getString("MaKM"));
                km.setTenKM(rs.getString("TenKM"));
                km.setLoaiGiam(rs.getBoolean("LoaiGiam"));
                km.setMucGiamToiDa(rs.getString("MucGiamToiDa"));
                km.setDieuKienAD(rs.getString("DieuKienAD"));
                km.setNgayBD(rs.getDate("NgayBD"));
                km.setNgayKT(rs.getDate("NgayKT"));
                km.setTrangThai(rs.getBoolean("TrangThai"));
                list.add(km);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

}
