/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ifour.model;

import com.mycompany.ifour.DAO.BanHangDAO;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author HP
 */
public class HoaDonCho {

    private static BanHangDAO bhDAO = new BanHangDAO();

    public static void processAddToHoaDon(JTable tblBanHang, JTable tblHoaDon, int selectedRow, List<BanHang> listSanPham) {
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Chọn 1 sản phẩm để thêm vào hóa đơn");
            return;
        }

        BanHang sanPhamDuocChon = listSanPham.get(selectedRow);
        String tenSP = sanPhamDuocChon.getTenSp();
        String mauSac = sanPhamDuocChon.getTenMau();
        String loaiDay = sanPhamDuocChon.getChatLieu();
        double donGia = sanPhamDuocChon.getGia();
        String dinhDanh = tenSP + "-" + mauSac + "-" + loaiDay;

        int soLuongTon = bhDAO.getSoLuongTon(tenSP, mauSac, loaiDay);
        if (soLuongTon <= 0) {
            JOptionPane.showMessageDialog(null, "Sản phẩm này hiện đã hết hàng");
            return;
        }

        String soLuongMuaStr = JOptionPane.showInputDialog(null, "Nhập số lượng:", "1");
        if (soLuongMuaStr == null) {
            return;
        }

        int soLuongMua;
        try {
            soLuongMua = Integer.parseInt(soLuongMuaStr);
            if (soLuongMua <= 0) {
                JOptionPane.showMessageDialog(null, "Số lượng phải lớn hơn 0");
                return;
            }
            if (soLuongMua > soLuongTon) {
                JOptionPane.showMessageDialog(null, "Số lượng mua vượt quá tồn kho, (Chỉ còn " + soLuongTon + " sản phẩm)");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập số hợp lệ");
            return;
        }

        DefaultTableModel hdmd = (DefaultTableModel) tblHoaDon.getModel();
        boolean daCoTrongGio = false;
        int dongCanCapNhat = -1;
        for (int i = 0; i < hdmd.getRowCount(); i++) {
            // Kiểm tra dựa trên Tên sản phẩm, Màu sắc, Loại dây (cột 2, 3, 4)
            String tenSPInRow = hdmd.getValueAt(i, 2) != null ? hdmd.getValueAt(i, 2).toString() : "";
            String mauSacInRow = hdmd.getValueAt(i, 3) != null ? hdmd.getValueAt(i, 3).toString() : "";
            String loaiDayInRow = hdmd.getValueAt(i, 4) != null ? hdmd.getValueAt(i, 4).toString() : "";
            String dinhDanhInRow = tenSPInRow + "-" + mauSacInRow + "-" + loaiDayInRow;

            if (dinhDanh.equals(dinhDanhInRow)) {
                daCoTrongGio = true;
                dongCanCapNhat = i;
                break;
            }
        }

        if (daCoTrongGio) {
            int soLuongHienTai = (int) hdmd.getValueAt(dongCanCapNhat, 5); // Cột Số Lượng
            int soLuongMoi = soLuongHienTai + soLuongMua;
            if (soLuongMoi > soLuongTon) {
                JOptionPane.showMessageDialog(null, "Tổng số lượng trong giỏ (" + soLuongMoi + ") vượt quá tồn kho (" + soLuongTon + ")");
                return;
            }
            hdmd.setValueAt(soLuongMoi, dongCanCapNhat, 5); // Cập nhật Số Lượng
            hdmd.setValueAt(soLuongMoi * donGia, dongCanCapNhat, 8); // Cập nhật Thành Tiền
        } else {
            // Thêm row mới với 9 cột
            Object[] rowData = {
                new ArrayList<String>(), // MaSPCTList (rỗng ban đầu)
                hdmd.getRowCount() + 1, // STT
                tenSP, // Tên sản phẩm
                mauSac, // Màu Sắc
                loaiDay, // Loại Dây
                soLuongMua, // Số Lượng
                donGia, // Đơn Giá
                "", // Số Imei (rỗng, sẽ cập nhật sau)
                soLuongMua * donGia // Thành Tiền
            };
            hdmd.addRow(rowData);
        }

        JOptionPane.showMessageDialog(null, "Đã thêm sản phẩm vào hóa đơn");
    }
}
