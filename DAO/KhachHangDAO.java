package com.mycompany.ifour.DAO;

import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import com.mycompany.ifour.model.KhachHang;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class KhachHangDAO {

    public void insert(KhachHang kh) {
       
        String sqlKhachHang = "INSERT INTO KhachHang (MaKH, HoTen, GioiTinh, SDT, Email) VALUES (?, ?, ?, ?, ?)";
        XJdbc.executeUpdate(sqlKhachHang, kh.getMaKH(), kh.getHoTen(), kh.getGioiTinh(), kh.getSdt(), kh.getEmail());

       
        String sqlTaiKhoan = "INSERT INTO TaiKhoanKhachHang (MaKH, Username, Password) VALUES (?, ?, ?)";
        XJdbc.executeUpdate(sqlTaiKhoan, kh.getMaKH(), kh.getMaKH(), "123");
    }

    public void update(KhachHang kh) {
        String sql = "UPDATE KhachHang SET HoTen=?, GioiTinh=?, SDT=?, Email=? WHERE MaKH=?";
        XJdbc.executeUpdate(sql, kh.getHoTen(), kh.getGioiTinh(), kh.getSdt(), kh.getEmail(), kh.getMaKH());
    }

    public void delete(String maKH) {
       
        String sqlTaiKhoan = "DELETE FROM TaiKhoanKhachHang WHERE MaKH=?";
        XJdbc.executeUpdate(sqlTaiKhoan, maKH);

        
        String sqlKhachHang = "DELETE FROM KhachHang WHERE MaKH=?";
        XJdbc.executeUpdate(sqlKhachHang, maKH);
    }

    public List<KhachHang> selectAll() {
        String sql = "SELECT * FROM KhachHang";
        return selectBySql(sql);
    }

    public List<KhachHang> searchByName(String keyword) {
        String sql = "SELECT * FROM KhachHang WHERE HoTen LIKE ?";
        return selectBySql(sql, "%" + keyword + "%");
    }

    private List<KhachHang> selectBySql(String sql, Object... args) {
        List<KhachHang> list = new ArrayList<>();
        try (ResultSet rs = XJdbc.executeQuery(sql, args)) {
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
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi đọc dữ liệu khách hàng", e);
        }
        return list;
    }

    public com.mycompany.ifour.model.KhachHang findBySdt(String sdt) {
        String sql = "select MaKH, HoTen, GioiTinh, SDT, Email FROM KhachHang where sdt = ?";
        List<com.mycompany.ifour.model.KhachHang> kh = XQuery.getBeanList(com.mycompany.ifour.model.KhachHang.class, sql, sdt);
        if (kh.isEmpty()) {

            return null;
        } else {
            return kh.get(0);
        }
    }
}
