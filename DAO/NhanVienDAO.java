package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.NhanVien;
import com.mycompany.ifour.util.XJdbc;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {

    final String SELECT_BY_KEYWORD = "SELECT * FROM NhanVien WHERE TenNV LIKE ?";
    
    public void insert(NhanVien nv) {
       
        String sqlNhanVien = "INSERT INTO NhanVien (MaNV, TenNV, SDT, NgaySinh, GioiTinh, ChucVu) VALUES (?, ?, ?, ?, ?, ?)";
        XJdbc.executeUpdate(sqlNhanVien,
                nv.getMaNV(),
                nv.getTenNV(),
                nv.getSdt(),
                nv.getNgaySinh(),
                nv.getGioiTinh(),
                nv.getChucVu());

       
        String sqlTaiKhoan = "INSERT INTO TaiKhoan (MaNV, Username, Password) VALUES (?, ?, ?)";
        XJdbc.executeUpdate(sqlTaiKhoan, nv.getMaNV(), nv.getMaNV(), "123");
    }

    public void update(NhanVien nv) {
        String sql = "UPDATE NhanVien SET TenNV=?, SDT=?, NgaySinh=?, GioiTinh=?, ChucVu=? WHERE MaNV=?";
        XJdbc.executeUpdate(sql,
                nv.getTenNV(),
                nv.getSdt(),
                nv.getNgaySinh(),
                nv.getGioiTinh(),
                nv.getChucVu(),
                nv.getMaNV());
    }

    public void delete(String maNV) {
        
        String sqlTaiKhoan = "DELETE FROM TaiKhoan WHERE MaNV=?";
        XJdbc.executeUpdate(sqlTaiKhoan, maNV);

       
        String sqlNhanVien = "DELETE FROM NhanVien WHERE MaNV=?";
        XJdbc.executeUpdate(sqlNhanVien, maNV);
    }

    public List<NhanVien> selectAll() {
        String sql = "SELECT * FROM NhanVien";
        return selectBySql(sql);
    }

    public List<NhanVien> searchByName(String keyword) {
        String sql = "SELECT * FROM NhanVien WHERE TenNV LIKE ?";
        return selectBySql(sql, "%" + keyword + "%");
    }

    private List<NhanVien> selectBySql(String sql, Object... args) {
        List<NhanVien> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.executeQuery(sql, args);
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNV(rs.getString("MaNV"));
                nv.setTenNV(rs.getString("TenNV"));
                nv.setSdt(rs.getString("SDT"));
                nv.setNgaySinh(rs.getString("NgaySinh")); 
                nv.setGioiTinh(rs.getString("GioiTinh"));
                nv.setChucVu(rs.getString("ChucVu"));
                list.add(nv);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    
    
    public List<NhanVien> selectByKeyword(String keyword) {
        return selectBySql(SELECT_BY_KEYWORD, "%" + keyword + "%");
    }
    
}
