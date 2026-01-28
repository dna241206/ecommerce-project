/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.MauSac;
import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import java.util.List;

/**
 *
 * @author Admin
 */
public class MauSacDao {

    String getAllSQL = """
                       SELECT [MaMau]
                            ,[TenMau]
                        FROM [Team4_IFour].[dbo].[MauSac]
                       """;

    public List<MauSac> getAll() {
        return XQuery.getBeanList(MauSac.class, getAllSQL);
    }

    public List<MauSac> selectAll() {
        String sql = "SELECT * FROM MauSac";
        return XQuery.getBeanList(MauSac.class, sql);
    }

    public String getMaMauByTenMau(String tenMau) {
    String sql = "SELECT MaMau FROM MauSac WHERE TRIM(TenMau) = ?";
    return XJdbc.getValue(sql, tenMau.trim());
}
    
    public void insert(MauSac ms) {
        String sql = "INSERT INTO MauSac (MaMau, TenMau) VALUES (?, ?)";
        XJdbc.executeUpdate(sql, ms.getMaMau(), ms.getTenMau());
    }

    public void update(MauSac ms) {
        String sql = "UPDATE MauSac SET TenMau = ? WHERE MaMau = ?";
        XJdbc.executeUpdate(sql, ms.getTenMau(), ms.getMaMau());
    }

    public void delete(String maMau) {
        String sql = "DELETE FROM MauSac WHERE MaMau = ?";
        XJdbc.executeUpdate(sql, maMau);
    }

}
