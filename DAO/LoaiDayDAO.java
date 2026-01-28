/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.DAO;

import com.mycompany.ifour.model.LoaiDay;
import com.mycompany.ifour.util.XJdbc;
import com.mycompany.ifour.util.XQuery;
import java.util.List;

/**
 *
 * @author Admin
 */
public class LoaiDayDAO {

    String getAllSQL = """
                       SELECT [MaLD]
                       ,[ChatLieu]
                       FROM [Team4_IFour].[dbo].[LoaiDay]
                       """;

    public List<LoaiDay> getAll() {
        return XQuery.getBeanList(LoaiDay.class, getAllSQL);
    }

    public List<LoaiDay> selectAll() {
        String sql = "SELECT * FROM LoaiDay";
        return XQuery.getBeanList(LoaiDay.class, sql);
    }

    public String getMaLDByChatLieu(String chatLieu) {
    String sql = "SELECT MaLD FROM LoaiDay WHERE TRIM(ChatLieu) = ?";
    return XJdbc.getValue(sql, chatLieu.trim());
}
    
    public void insert(LoaiDay ld) {
        String sql = "INSERT INTO LoaiDay (MaLD, ChatLieu) VALUES (?, ?)";
        XJdbc.executeUpdate(sql, ld.getMaLD(), ld.getChatLieu());
    }

    public void update(LoaiDay ld) {
        String sql = "UPDATE LoaiDay SET ChatLieu = ? WHERE MaLD = ?";
        XJdbc.executeUpdate(sql, ld.getChatLieu(), ld.getMaLD());
    }

    public void delete(String maLD) {
        String sql = "DELETE FROM LoaiDay WHERE MaLD = ?";
        XJdbc.executeUpdate(sql, maLD);
    }

}
