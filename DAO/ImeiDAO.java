/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.Imei;
import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Admin
 */
public class ImeiDAO {

    String getAllSQL = """
                       SELECT [MaImei]
                             ,[TAC]
                             ,[SN]
                             ,[CD]
                             ,[ImeiDayDu]
                             ,[TrangThai]
                         FROM [Team4_IF].[dbo].[Imei]
                       """;

    public List<Imei> getAll() {
        return XQuery.getBeanList(Imei.class, getAllSQL);
    }

    public Imei getByImeiDayDu(String imeiDayDu) {
        String sql = """
                SELECT * FROM Imei 
                WHERE ImeiDayDu = ? AND TrangThai = 1
                AND MaImei NOT IN (SELECT MaImei FROM ImeiDaBan)
                """;
        return XQuery.getSingleBean(Imei.class, sql, imeiDayDu);
    }

    public void insert(Imei imei) {
        String sql = """
        INSERT INTO Imei (MaImei, TAC, SN, CD, ImeiDayDu, TrangThai)
        VALUES (?, ?, ?, ?, ?, ?)
    """;
        XJdbc.executeUpdate(sql,
                imei.getMaImei(),
                imei.getTAC(),
                imei.getSN(),
                imei.getCD(),
                imei.getImeiDayDu(),
                imei.isTrangThai()
        );
    }

    public void update(Imei imei) {
        String sql = """
        UPDATE Imei 
        SET TAC = ?, SN = ?, CD = ?, ImeiDayDu = ?, TrangThai = ?
        WHERE MaImei = ?
    """;
        XJdbc.executeUpdate(sql,
                imei.getTAC(),
                imei.getSN(),
                imei.getCD(),
                imei.getImeiDayDu(),
                imei.isTrangThai(),
                imei.getMaImei()
        );
    }
    
    public void delete(String maImei) {
        String sql = "DELETE FROM Imei WHERE MaImei = ?";
        XJdbc.executeUpdate(sql, maImei);
    }

    public Imei selectById(String maImei) {
        String sql = "SELECT * FROM Imei WHERE MaImei = ?";
        List<Imei> list = selectBySql(sql, maImei);
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Imei> selectBySql(String sql, Object... args) {
        List<Imei> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                Imei imei = new Imei();
                imei.setMaImei(rs.getString("MaImei"));
                imei.setTAC(rs.getString("TAC"));
                imei.setSN(rs.getString("SN"));
                imei.setCD(rs.getString("CD"));
                imei.setImeiDayDu(rs.getString("ImeiDayDu"));
                imei.setTrangThai(rs.getBoolean("TrangThai"));
                list.add(imei);
            }
            rs.getStatement().getConnection().close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return list;
    }
    
    public void updateTrangThai(String maImei, boolean trangThai) {
        String sql = "UPDATE Imei SET TrangThai = ? WHERE MaImei = ?";
        XJdbc.executeUpdate(sql, trangThai, maImei);
    }
    
    

}
