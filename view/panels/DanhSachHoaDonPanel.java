/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.ifour.view.panels;

import com.mycompany.ifour.DAO.HoaDonDAO;
import com.mycompany.ifour.model.HoaDon;
import com.mycompany.ifour.model.HoaDonChiTiet;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class DanhSachHoaDonPanel extends JPanel {

    private JTable tblHoaDon;
    private JTable tblChiTiet;
    private HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private DefaultTableModel modelHoaDon;
    private DefaultTableModel modelChiTiet;

    public DanhSachHoaDonPanel() {
        initComponents();
        loadHoaDon();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

       
        JPanel panelHoaDon = new JPanel(new BorderLayout());
        modelHoaDon = new DefaultTableModel(
            new Object[]{"Mã HĐ", "Mã KH", "Mã NV", "Mã KM", "Ngày Lập", "Giá SP", "Giá KM", "Giá Cuối", "Trạng Thái"}, 0
        );
        tblHoaDon = new JTable(modelHoaDon);
        tblHoaDon.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                loadChiTietHoaDon();
            }
        });
        panelHoaDon.add(new JScrollPane(tblHoaDon), BorderLayout.CENTER);

        
        JButton btnDelete = new JButton("Xóa Hóa Đơn");
        btnDelete.addActionListener(e -> deleteHoaDon());
        panelHoaDon.add(btnDelete, BorderLayout.SOUTH);

      
        JPanel panelChiTiet = new JPanel(new BorderLayout());
        modelChiTiet = new DefaultTableModel(
            new Object[]{"Mã HDCT", "Mã HĐ", "Mã SPCT", "Số Lượng", "Đơn Giá"}, 0
        );
        tblChiTiet = new JTable(modelChiTiet);
        panelChiTiet.add(new JScrollPane(tblChiTiet), BorderLayout.CENTER);

       
        add(panelHoaDon, BorderLayout.CENTER);
        add(panelChiTiet, BorderLayout.SOUTH);
    }

    private void loadHoaDon() {
    modelHoaDon.setRowCount(0);
    List<HoaDon> hoaDons = hoaDonDAO.selectByMaKH(null); 
    System.out.println("Số hóa đơn tìm thấy: " + hoaDons.size()); 
    for (HoaDon hd : hoaDons) {
        modelHoaDon.addRow(new Object[]{
            hd.getMaHD(),
            hd.getMaKH(),
            hd.getMaNV(),
            hd.getMaKM(),
            hd.getNgayLap(),
            hd.getGiaSP(),
            hd.getGiaKM(),
            hd.getGiaCuoiCung(),
            hd.getTrangThai()
        });
    }
}

    private void loadChiTietHoaDon() {
        int selectedRow = tblHoaDon.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maHD = (String) modelHoaDon.getValueAt(selectedRow, 0);
        modelChiTiet.setRowCount(0);
        List<HoaDonChiTiet> chiTiets = hoaDonDAO.selectChiTietByMaHD(maHD);
        for (HoaDonChiTiet hdct : chiTiets) {
            modelChiTiet.addRow(new Object[]{
                hdct.getMaHDCT(),
                hdct.getMaHD(),
                hdct.getMaSPCT(),
                hdct.getSoLuong(),
                hdct.getDonGia()
            });
        }
    }

    private void deleteHoaDon() {
        int selectedRow = tblHoaDon.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maHD = (String) modelHoaDon.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa hóa đơn " + maHD + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                hoaDonDAO.delete(maHD);
                loadHoaDon();
                modelChiTiet.setRowCount(0); 
                JOptionPane.showMessageDialog(this, "Đã xóa hóa đơn " + maHD + "!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xóa hóa đơn: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
