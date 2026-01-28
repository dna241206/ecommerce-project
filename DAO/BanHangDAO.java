/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.BanHang;
import com.mycompany.ifour.model.HoaDon;
import com.mycompany.ifour.model.HoaDonChiTiet;
import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import com.mycompany.ifour.model.KhachHang;
import com.mycompany.ifour.model.SanPhamView;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author HP
 */
public class BanHangDAO {

    public List<BanHang> getAll() {
        String sql = """
        SELECT 
            NULL AS MaSPCT, -- Không cần MaSPCT vì gộp
            SP.TenSP, 
            MS.TenMau, 
            LD.ChatLieu, 
            SP.Gia,
            COUNT(*) as soLuongTon
        FROM SanPhamChiTiet AS SPCT
        JOIN SanPham AS SP ON SPCT.MaSP = SP.MaSP 
        JOIN MauSac AS MS ON SPCT.MaMau = MS.MaMau 
        JOIN LoaiDay AS LD ON SPCT.MaLD = LD.MaLD
        JOIN Imei AS IM ON SPCT.MaImei = IM.MaImei
        WHERE IM.TrangThai = 1
        GROUP BY SP.TenSP, MS.TenMau, LD.ChatLieu, SP.Gia
        """;
        return XQuery.getBeanList(BanHang.class, sql);
    }

    public List<BanHang> timKiemSanPham(String tenSP) {
        String sql = """
                SELECT 
                    SPCT.MaSPCT, 
                    SP.TenSP, 
                    MS.TenMau, 
                    LD.ChatLieu, 
                    SP.Gia,
                    COUNT(*) as soLuongTon
                FROM SanPhamChiTiet AS SPCT
                JOIN SanPham AS SP ON SPCT.MaSP = SP.MaSP 
                JOIN MauSac AS MS ON SPCT.MaMau = MS.MaMau 
                JOIN LoaiDay AS LD ON SPCT.MaLD = LD.MaLD
                JOIN Imei AS IM ON SPCT.MaImei = IM.MaImei
                WHERE IM.TrangThai = 1 AND SP.TenSP LIKE ?
                GROUP BY SPCT.MaSPCT, SP.TenSP, MS.TenMau, LD.ChatLieu, SP.Gia
                """;
        return XQuery.getBeanList(BanHang.class, sql, "%" + tenSP + "%");
    }

    public boolean addHoaDon(HoaDon hd) {
        String sql = "INSERT INTO HoaDon (MaHD, MaKH, MaNV, NgayLap, GiaCuoiCung) VALUES (?, ?, ?, ?, ?)";
        int result = XJdbc.executeUpdate(sql, hd.getMaHD(), hd.getMaKH(), hd.getMaNV(), hd.getNgayLap(), hd.getGiaCuoiCung());
        return result > 0;
    }

    public boolean addHoaDonChiTiet(HoaDonChiTiet hdct) {
        String sql = "INSERT INTO HoaDonChiTiet (MaHDCT, MaHD, MaSPCT, SoLuong, DonGia) VALUES (?, ?, ?, ?, ?)";
        int result = XJdbc.executeUpdate(sql, hdct.getMaHDCT(), hdct.getMaHD(), hdct.getMaSPCT(), hdct.getSoLuong(), hdct.getDonGia());
        return result > 0;
    }

//    public boolean updateImeiStatus(String maSPCT) {
//        String sql = "UPDATE Imei SET TrangThai = 0 WHERE MaImei = (SELECT MaImei FROM SanPhamChiTiet WHERE MaSPCT = ?)";
//        int result = XJdbc.executeUpdate(sql, maSPCT);
//        return result > 0;
//    }
    public int getSoLuongTon(String tenSP, String tenMau, String chatLieu) {
        String sql = """
                   SELECT COUNT(IM.MaImei) FROM SanPhamChiTiet SPCT
                   JOIN SanPham SP ON SPCT.MaSP = SP.MaSP
                   JOIN MauSac MS ON SPCT.MaMau = MS.MaMau
                   JOIN LoaiDay LD ON SPCT.MaLD = LD.MaLD
                   JOIN Imei IM ON SPCT.MaImei = IM.MaImei
                   WHERE SP.TenSP = ? AND MS.TenMau = ? AND LD.ChatLieu = ? AND IM.TrangThai = 1
                   """;
        try {
            
            Integer soLuong = XJdbc.getValue(sql, tenSP, tenMau, chatLieu);
            return (soLuong != null) ? soLuong : 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public String getMaSPCTByIMEI(String imei) {
        String sql = "SELECT MaSPCT FROM Imei WHERE IMEI = ?";
        try (Connection con = XJdbc.openConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, imei);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("MaSPCT");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<String> getAvailableMaSPCT(String tenSP, String tenMau, String chatLieu, int soLuongCanLay) {
        String sql = """
                   SELECT TOP (?) SPCT.MaSPCT 
                   FROM SanPhamChiTiet SPCT
                   JOIN SanPham SP ON SPCT.MaSP = SP.MaSP
                   JOIN MauSac MS ON SPCT.MaMau = MS.MaMau
                   JOIN LoaiDay LD ON SPCT.MaLD = LD.MaLD
                   JOIN Imei IM ON SPCT.MaImei = IM.MaImei
                   WHERE SP.TenSP = ? AND MS.TenMau = ? AND LD.ChatLieu = ? AND IM.TrangThai = 1
                   """;
        List<String> listMaSPCT = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.executeQuery(sql, soLuongCanLay, tenSP, tenMau, chatLieu);
            while (rs.next()) {
                listMaSPCT.add(rs.getString("MaSPCT"));
            }
            rs.getStatement().getConnection().close();
            return listMaSPCT;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getImeiByMaSPCT(String maSPCT) {
        String sql = "SELECT ImeiDayDu FROM Imei WHERE MaImei = (SELECT MaImei FROM SanPhamChiTiet WHERE MaSPCT = ?)";
        try {
            return XJdbc.getValue(sql, maSPCT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<String> getAvailableImeis(String maSPCT) throws SQLException {
        List<String> imeiList = new ArrayList<>();
        String sql = "SELECT imei FROM ImeiTable WHERE maSPCT = ? AND status = 0";
        try (Connection conn = XJdbc.openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSPCT);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    imeiList.add(rs.getString("imei"));
                }
            }
        }
        return imeiList;
    }

   
    public boolean updateImeiStatus(String maSPCT) { 
        
        String maImei = getMaImeiByMaSPCT(maSPCT);
        if (maImei == null) {
            System.out.println("Không tìm thấy MaImei cho MaSPCT: " + maSPCT);
            return false;
        }

       
        String sql = "UPDATE Imei SET TrangThai = 0 WHERE MaImei = ?"; // 0 có nghĩa là đã bán/sử dụng
        try (Connection conn = XJdbc.openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maImei);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getMaImeiByMaSPCT(String maSPCT) {
        String sql = "SELECT MaImei FROM SanPhamChiTiet WHERE MaSPCT = ?";
        try {
            return XJdbc.getValue(sql, maSPCT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<String> getAvailableImeisForProduct(String tenSP, String mauSac, String chatLieu, int soLuongCan) {
        String sql = """
        SELECT TOP (?) IM.ImeiDayDu
        FROM SanPhamChiTiet SPCT
        JOIN SanPham SP ON SPCT.MaSP = SP.MaSP
        JOIN MauSac MS ON SPCT.MaMau = MS.MaMau
        JOIN LoaiDay LD ON SPCT.MaLD = LD.MaLD
        JOIN Imei IM ON SPCT.MaImei = IM.MaImei
        WHERE SP.TenSP = ? AND MS.TenMau = ? AND LD.ChatLieu = ? AND IM.TrangThai = 1
        """;
        try {
            ResultSet rs = XJdbc.executeQuery(sql, soLuongCan, tenSP, mauSac, chatLieu);
            List<String> imeiList = new ArrayList<>();
            while (rs.next()) {
                imeiList.add(rs.getString("ImeiDayDu"));
            }
            return imeiList;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getImeiDayDuByMaSPCT(String maSPCT) {
        String sql = "SELECT IM.ImeiDayDu FROM SanPhamChiTiet SPCT JOIN Imei IM ON SPCT.MaImei = IM.MaImei WHERE SPCT.MaSPCT = ?";
        return XJdbc.getValue(sql, maSPCT);
    }

    public boolean updateImeiStatusByMaSPCT(String maSPCT, int trangThai) {
        String sql = "UPDATE Imei SET TrangThai = ? WHERE MaImei IN (SELECT MaImei FROM SanPhamChiTiet WHERE MaSPCT = ?)";
        try {
            int rowsAffected = XJdbc.executeUpdate(sql, trangThai, maSPCT);
            return rowsAffected > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveHoaDon(HoaDon hd) {
        String maHD = hd.getMaHD();
        // Xóa hóa đơn cũ nếu tồn tại
        deleteHoaDon(maHD);

        String sqlHD = "INSERT INTO HoaDon (MaHD, MaKH, MaNV, NgayLap, GiaCuoiCung) VALUES (?, ?, ?, ?, ?)";
        String sqlHDCT = "INSERT INTO HoaDonChiTiet (MaHDCT, MaHD, MaSPCT, SoLuong, DonGia) VALUES (?, ?, ?, ?, ?)";

        try {
            int rowsAffected = XJdbc.executeUpdate(sqlHD, hd.getMaHD(), hd.getMaKH(), hd.getMaNV(), hd.getNgayLap(), hd.getGiaCuoiCung());
            if (rowsAffected > 0) {
                if (hd.getChiTietList() != null && !hd.getChiTietList().isEmpty()) {
                    int chiTietCount = 1; 
                    for (HoaDonChiTiet hdct : hd.getChiTietList()) {
                        String maHDCT = "HDCT" + System.currentTimeMillis() + "_" + chiTietCount++; 
                        XJdbc.executeUpdate(sqlHDCT, maHDCT, hd.getMaHD(), hdct.getMaSPCT(), hdct.getSoLuong(), hdct.getDonGia());
                    }
                } else {
                    System.out.println("Không có chi tiết hóa đơn để insert cho MaHD: " + maHD);
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteHoaDon(String maHD) {
        String sqlHDCT = "DELETE FROM HoaDonChiTiet WHERE MaHD = ?";
        String sqlHD = "DELETE FROM HoaDon WHERE MaHD = ?";
        try {
            XJdbc.executeUpdate(sqlHDCT, maHD);
            int rowsAffected = XJdbc.executeUpdate(sqlHD, maHD);
            return rowsAffected > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<HoaDonChiTiet> getHoaDonChiTietByHoaDon(String maHD) {
        List<HoaDonChiTiet> chiTietList = new ArrayList<>();
        String sql = "SELECT MaHDCT, MaHD, MaSPCT, SoLuong, DonGia FROM HoaDonChiTiet WHERE MaHD = ?";
        try (Connection conn = XJdbc.openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HoaDonChiTiet ct = new HoaDonChiTiet();
                    ct.setMaHDCT(rs.getString("MaHDCT"));
                    ct.setMaHD(rs.getString("MaHD"));
                    ct.setMaSPCT(rs.getString("MaSPCT"));
                    ct.setSoLuong(rs.getInt("SoLuong"));
                    ct.setDonGia(rs.getDouble("DonGia"));
                    chiTietList.add(ct);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            
        }
        return chiTietList;
    }

    public BanHang getSanPhamInfoFromMaSPCT(String maSPCT) {
        String sql = """
            SELECT 
                SPCT.MaSPCT, 
                SP.TenSP, 
                MS.TenMau, 
                LD.ChatLieu, 
                SP.Gia
            FROM SanPhamChiTiet AS SPCT
            JOIN SanPham AS SP ON SPCT.MaSP = SP.MaSP 
            JOIN MauSac AS MS ON SPCT.MaMau = MS.MaMau 
            JOIN LoaiDay AS LD ON SPCT.MaLD = LD.MaLD
            WHERE SPCT.MaSPCT = ?
            """;
        try {
            ResultSet rs = XJdbc.executeQuery(sql, maSPCT);
            if (rs.next()) {
                BanHang spInfo = new BanHang();
                spInfo.setMaSPCT(rs.getString("MaSPCT"));
                spInfo.setTenSp(rs.getString("TenSP"));
                spInfo.setTenMau(rs.getString("TenMau"));
                spInfo.setChatLieu(rs.getString("ChatLieu"));
                spInfo.setGia(rs.getDouble("Gia"));
                
                return spInfo;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getMaSPCTByImei(String imei) {
        String sql = "SELECT MaSPCT FROM SanPhamChiTiet WHERE MaImei = (SELECT MaImei FROM Imei WHERE ImeiDayDu = ?)";
        return XJdbc.getValue(sql, imei);
    }
    
    public boolean saveHoaDonCho(HoaDon hd) {
    String sqlHD = "INSERT INTO HoaDonCho (MaHD, MaKH, MaNV, NgayLap, GiaCuoiCung, TrangThai, TenKhachHang, SdtKhachHang) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    String sqlHDCT = "INSERT INTO HoaDonChiTietCho (MaHDCT, MaHD, MaSPCT, SoLuong, DonGia) VALUES (?, ?, ?, ?, ?)";
    try (Connection conn = XJdbc.openConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement psHD = conn.prepareStatement(sqlHD)) {
            psHD.setString(1, hd.getMaHD());
            psHD.setString(2, hd.getMaKH());
            psHD.setString(3, hd.getMaNV());
            psHD.setDate(4, new java.sql.Date(hd.getNgayLap().getTime()));
            psHD.setDouble(5, hd.getGiaCuoiCung());
            psHD.setString(6, hd.getTrangThai());
            psHD.setString(7, hd.getTenKhachHang());
            psHD.setString(8, hd.getSdtKhachHang());

            int rowsAffected = psHD.executeUpdate();
            if (rowsAffected > 0 && hd.getChiTietList() != null) {
                int chiTietCount = 1;
                try (PreparedStatement psHDCT = conn.prepareStatement(sqlHDCT)) {
                    for (HoaDonChiTiet hdct : hd.getChiTietList()) {
                        String maHDCT = "HDCTCHO" + System.currentTimeMillis() + "_" + chiTietCount++;
                        psHDCT.setString(1, maHDCT);
                        psHDCT.setString(2, hd.getMaHD());
                        psHDCT.setString(3, hdct.getMaSPCT());
                        psHDCT.setInt(4, hdct.getSoLuong());
                        psHDCT.setDouble(5, hdct.getDonGia());
                        psHD.setString(6, hd.getTrangThai().trim());
                        System.out.println("TrangThai trước khi lưu: " + hd.getTrangThai());
                        psHDCT.addBatch();
                    }
                    psHDCT.executeBatch();
                }
                conn.commit();
                return true;
            }
            conn.rollback();
            return false;
        }
    } catch (SQLException e) {
        System.out.println("Lỗi SQL khi lưu hóa đơn chờ: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}

public boolean updateHoaDonCho(HoaDon hd) {
    String sqlHD = "UPDATE HoaDonCho SET MaKH = ?, MaNV = ?, NgayLap = ?, GiaCuoiCung = ?, TrangThai = ?, TenKhachHang = ?, SdtKhachHang = ? WHERE MaHD = ?";
    String sqlDeleteHDCT = "DELETE FROM HoaDonChiTietCho WHERE MaHD = ?";
    String sqlHDCT = "INSERT INTO HoaDonChiTietCho (MaHDCT, MaHD, MaSPCT, SoLuong, DonGia) VALUES (?, ?, ?, ?, ?)";
    try (Connection conn = XJdbc.openConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement psHD = conn.prepareStatement(sqlHD)) {
            psHD.setString(1, hd.getMaKH());
            psHD.setString(2, hd.getMaNV());
            psHD.setDate(3, new java.sql.Date(hd.getNgayLap().getTime()));
            psHD.setDouble(4, hd.getGiaCuoiCung());
            psHD.setString(5, hd.getTrangThai());
            psHD.setString(6, hd.getTenKhachHang());
            psHD.setString(7, hd.getSdtKhachHang());
            psHD.setString(8, hd.getMaHD());

            int rowsAffected = psHD.executeUpdate();
            if (rowsAffected > 0) {
                try (PreparedStatement psDelete = conn.prepareStatement(sqlDeleteHDCT)) {
                    psDelete.setString(1, hd.getMaHD());
                    psDelete.executeUpdate();
                }

                if (hd.getChiTietList() != null) {
                    int chiTietCount = 1;
                    try (PreparedStatement psHDCT = conn.prepareStatement(sqlHDCT)) {
                        for (HoaDonChiTiet hdct : hd.getChiTietList()) {
                            String maHDCT = "HDCTCHO" + System.currentTimeMillis() + "_" + chiTietCount++;
                            psHDCT.setString(1, maHDCT);
                            psHDCT.setString(2, hd.getMaHD());
                            psHDCT.setString(3, hdct.getMaSPCT());
                            psHDCT.setInt(4, hdct.getSoLuong());
                            psHDCT.setDouble(5, hdct.getDonGia());
                            psHDCT.addBatch();
                        }
                        psHDCT.executeBatch();
                    }
                }
                conn.commit();
                return true;
            }
            conn.rollback();
            return false;
        }
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

public boolean deleteHoaDonCho(String maHD) {
    String sqlHDCT = "DELETE FROM HoaDonChiTietCho WHERE MaHD = ?";
    String sqlHD = "DELETE FROM HoaDonCho WHERE MaHD = ?";
    try (Connection conn = XJdbc.openConnection()) {
        conn.setAutoCommit(false);
        try (PreparedStatement ps1 = conn.prepareStatement(sqlHDCT)) {
            ps1.setString(1, maHD);
            ps1.executeUpdate();
        }
        int rowsAffected;
        try (PreparedStatement ps2 = conn.prepareStatement(sqlHD)) {
            ps2.setString(1, maHD);
            rowsAffected = ps2.executeUpdate();
        }
        conn.commit();
        return rowsAffected > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}


    public List<HoaDon> getAllHoaDonCho() {
    List<HoaDon> hoaDonChoList = new ArrayList<>();
    String sql = "SELECT MaHD, MaKH, MaNV, NgayLap, GiaCuoiCung, TrangThai, TenKhachHang, SdtKhachHang FROM [Team4_IFour].[dbo].[HoaDonCho] WHERE TRIM(TrangThai) = 'Ch? thanh toán'";
    try (Connection conn = XJdbc.openConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            HoaDon hd = new HoaDon();
            hd.setMaHD(rs.getString("MaHD"));
            hd.setMaKH(rs.getString("MaKH"));
            hd.setMaNV(rs.getString("MaNV"));
            hd.setNgayLap(rs.getDate("NgayLap"));
            hd.setGiaCuoiCung(rs.getDouble("GiaCuoiCung"));
            hd.setTrangThai(rs.getString("TrangThai"));
            hd.setTenKhachHang(rs.getString("TenKhachHang"));
            hd.setSdtKhachHang(rs.getString("SdtKhachHang"));
            hd.setChiTietList(getHoaDonChiTietChoByHoaDon(conn, hd.getMaHD())); // Truyền kết nối
            hoaDonChoList.add(hd);
            System.out.println("Lấy hóa đơn: MaHD=" + hd.getMaHD() + ", TrangThai=" + hd.getTrangThai());
        }
        System.out.println("Số lượng hóa đơn chờ: " + hoaDonChoList.size());
    } catch (SQLException e) {
        System.out.println("Lỗi khi lấy danh sách hóa đơn chờ: " + e.getMessage());
        e.printStackTrace();
    }
    return hoaDonChoList;
}
    
    private List<HoaDonChiTiet> getHoaDonChiTietChoByHoaDon(Connection conn, String maHD) {
    List<HoaDonChiTiet> chiTietList = new ArrayList<>();
    String sql = "SELECT MaHDCT, MaHD, MaSPCT, SoLuong, DonGia FROM HoaDonChiTietCho WHERE MaHD = ?";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, maHD);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HoaDonChiTiet ct = new HoaDonChiTiet();
                ct.setMaHDCT(rs.getString("MaHDCT"));
                ct.setMaHD(rs.getString("MaHD"));
                ct.setMaSPCT(rs.getString("MaSPCT"));
                ct.setSoLuong(rs.getInt("SoLuong"));
                ct.setDonGia(rs.getDouble("DonGia"));
                chiTietList.add(ct);
            }
        }
    } catch (SQLException e) {
        System.out.println("Lỗi khi lấy chi tiết hóa đơn cho MaHD=" + maHD + ": " + e.getMessage());
        e.printStackTrace();
    }
    return chiTietList;
}
    
    
}
