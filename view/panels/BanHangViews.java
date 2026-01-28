/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/*
 * Click nbfs://SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.ifour.view.panels;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import com.mycompany.ifour.DAO.BanHangDAO;
import com.mycompany.ifour.DAO.KhachHangDAO;
import com.mycompany.ifour.model.BanHang;
import com.mycompany.ifour.model.HoaDon;
import com.mycompany.ifour.model.HoaDonChiTiet;
import com.mycompany.ifour.model.KhachHang;
import com.mycompany.ifour.view.DanhSachImei;
import com.mycompany.ifour.view.ImeiJDialog;

/**
 *
 * @author HP
 */
public class BanHangViews extends javax.swing.JPanel {

    private List<HoaDon> danhSachHoaDonCho;
    private HoaDon hoaDonHienTai;
    private String maHoaDonHienTai;
    private DefaultTableModel hdmd;
    private String maKhachHangHienTai;
    private String tenNhanVien;
    private String tenKhachHangDaChon;
    private String sdtKhachHangDaChon;
    private final BanHangDAO bhrepo = new BanHangDAO();
    private final KhachHangDAO khRepo = new KhachHangDAO();
    private List<BanHang> listSanPham;
    

    /**
     * Creates new form BanHangViews
     */
    public BanHangViews() {
        initComponents();
        setupHoaDonChoTable();
        this.listSanPham = bhrepo.getAll();
        this.danhSachHoaDonCho = bhrepo.getAllHoaDonCho();
        this.hoaDonHienTai = null;
        this.maHoaDonHienTai = null;
        this.hdmd = (DefaultTableModel) tblHoaDon.getModel();
        setupBanHangTable();
        setupHoaDonTable();
        setupHoaDonChoTableListener();
        fillToTable(this.listSanPham);
        fillHoaDonChoTable(this.danhSachHoaDonCho);
        setDefaultKhachHang();
        tblHoaDonCho.getTableHeader().setVisible(true);
        tblHoaDonCho.setVisible(true);

        this.tenNhanVien = "Nguyễn Ngọc Thinh";
        lblTenNv.setText(this.tenNhanVien);
        lblMaHoaDon.setText("Mã Hóa Đơn: ");
        txtTienKhachDua.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                calculateTienThua();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                calculateTienThua();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                calculateTienThua();
            }
        });
    }

    private void calculateTienThua() {
        try {
            String tienCanTraStr = lblKhachCanTra.getText().replace(" VNĐ", "").replace(",", "").trim();
            double thanhTien = Double.parseDouble(tienCanTraStr);
            String tienKhachDuaStr = txtTienKhachDua.getText().trim();
            double tienKhachDua = tienKhachDuaStr.isEmpty() ? 0 : Double.parseDouble(tienKhachDuaStr);
            double tienThua = tienKhachDua - thanhTien;
            DecimalFormat df = new DecimalFormat("###,###,###");
            lblTienThua.setText(tienThua < 0 ? "0 VNĐ" : df.format(tienThua) + " VNĐ");
        } catch (NumberFormatException e) {
            lblTienThua.setText("0 VNĐ");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tính toán tiền thừa: " + e.getMessage());
            lblTienThua.setText("Lỗi");
        }
    }

    private void loadSanPhamVaoGioHang(HoaDon hd) {
        DefaultTableModel gioHang_md = (DefaultTableModel) tblHoaDon.getModel();
        gioHang_md.setRowCount(0);
        List<HoaDonChiTiet> chiTietList = hd.getChiTietList();
        if (chiTietList == null || chiTietList.isEmpty()) {
            return;
        }

        int stt = 1;
        for (HoaDonChiTiet ct : chiTietList) {
            BanHang sanPhamInfo = bhrepo.getSanPhamInfoFromMaSPCT(ct.getMaSPCT());
            if (sanPhamInfo == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin sản phẩm cho MaSPCT: " + ct.getMaSPCT());
                continue;
            }

            String tenSP = sanPhamInfo.getTenSp();
            String mauSac = sanPhamInfo.getTenMau();
            String loaiDay = sanPhamInfo.getChatLieu();
            double donGia = ct.getDonGia();
            int soLuong = ct.getSoLuong();
            double thanhTien = soLuong * donGia;
            String imeiDisplay = soLuong == 1 ? bhrepo.getImeiByMaSPCT(ct.getMaSPCT()) : "Nhiều IMEI";
            if (imeiDisplay == null) imeiDisplay = "";

            Object[] rowData = {
                List.of(ct.getMaSPCT()),
                stt++,
                tenSP,
                mauSac,
                loaiDay,
                soLuong,
                donGia,
                imeiDisplay,
                thanhTien
            };
            gioHang_md.addRow(rowData);
        }
        updateTongTien();
    }

    private void setDefaultKhachHang() {
        this.maKhachHangHienTai = "KH00";
        this.tenKhachHangDaChon = "Khách vãng lai";
        this.sdtKhachHangDaChon = "";
        lblTenKhachHang.setText("Tên Khách Hàng: Khách vãng lai");
        txtsdtKhachHang.setText("");
    }

    public void fillToTable(List<BanHang> danhSach) {
        DefaultTableModel dtm = (DefaultTableModel) tblBanHang.getModel();
        dtm.setRowCount(0);
        int stt = 1;
        for (BanHang bh : danhSach) {
            int soLuongTon = bh.getSoLuongTon() > 0 ? bh.getSoLuongTon() : 0; // Hiển thị 0 nếu hết hàng
            dtm.addRow(new Object[]{
                stt++,
                bh.getTenSp(),
                bh.getTenMau(),
                bh.getChatLieu(),
                bh.getGia(),
                soLuongTon
            });
        }
    }
    
    private void setupHoaDonChoTable() {
    tblHoaDonCho.setModel(new DefaultTableModel(
        new Object[][]{},
        new String[]{"Mã Hóa Đơn", "STT", "Tên Nhân Viên", "Tên Khách Hàng", "SĐT Khách Hàng", "Giá Cuối Cùng", "Trạng Thái", "Ngày Lập"}
    ) {
        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false; 
        }
    });
    if (tblHoaDonCho.getColumnModel().getColumnCount() > 0) {
        tblHoaDonCho.getColumnModel().getColumn(0).setPreferredWidth(100); 
        tblHoaDonCho.getColumnModel().getColumn(1).setPreferredWidth(50);  
        tblHoaDonCho.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblHoaDonCho.getColumnModel().getColumn(3).setPreferredWidth(150); 
        tblHoaDonCho.getColumnModel().getColumn(4).setPreferredWidth(100); 
        tblHoaDonCho.getColumnModel().getColumn(5).setPreferredWidth(100); 
        tblHoaDonCho.getColumnModel().getColumn(6).setPreferredWidth(100); 
        tblHoaDonCho.getColumnModel().getColumn(7).setPreferredWidth(120); 
        for (int i = 0; i < tblHoaDonCho.getColumnModel().getColumnCount(); i++) {
            tblHoaDonCho.getColumnModel().getColumn(i).setResizable(false);
        }
    }
}

    private void setupHoaDonChoTableListener() {
        tblHoaDonCho.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblHoaDonCho.getSelectedRow();
                if (selectedRow != -1) {
                    maHoaDonHienTai = tblHoaDonCho.getValueAt(selectedRow, 0).toString();
                    lblMaHoaDon.setText("Mã Hóa Đơn: " + maHoaDonHienTai);
                    for (HoaDon hd : danhSachHoaDonCho) {
                        if (hd.getMaHD().equals(maHoaDonHienTai)) {
                            hoaDonHienTai = hd;
                            maKhachHangHienTai = hd.getMaKH();
                            tenKhachHangDaChon = hd.getTenKhachHang();
                            sdtKhachHangDaChon = hd.getSdtKhachHang();
                            lblTenKhachHang.setText("Tên Khách Hàng: " + tenKhachHangDaChon);
                            txtsdtKhachHang.setText(sdtKhachHangDaChon);
                            loadSanPhamVaoGioHang(hd);
                            break;
                        }
                    }
                } else {
                    maHoaDonHienTai = null;
                    hoaDonHienTai = null;
                    lblMaHoaDon.setText("Mã Hóa Đơn: ");
                    setDefaultKhachHang();
                    ((DefaultTableModel) tblHoaDon.getModel()).setRowCount(0);
                    updateTongTien();
                }
            }
        });
    }

    private void setupBanHangTable() {
        tblBanHang.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"STT", "Tên sản phẩm", "Màu sắc", "Loại dây", "Đơn giá", "Số Lượng Tồn"}
        ) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        if (tblBanHang.getColumnModel().getColumnCount() > 0) {
            tblBanHang.getColumnModel().getColumn(0).setPreferredWidth(50);
            tblBanHang.getColumnModel().getColumn(0).setMaxWidth(70);
            tblBanHang.getColumnModel().getColumn(0).setMinWidth(40);
            tblBanHang.getColumnModel().getColumn(0).setResizable(false);
            for (int i = 1; i < tblBanHang.getColumnModel().getColumnCount(); i++) {
                tblBanHang.getColumnModel().getColumn(i).setResizable(false);
            }
        }
    }

    private void setupHoaDonTable() {
        tblHoaDon.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"MaSPCTList", "STT", "Tên sản phẩm", "Màu Sắc", "Loại Dây", "Số Lượng", "Đơn Giá", "Số Imei", "Thành Tiền"}
        ) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        hdmd = (DefaultTableModel) tblHoaDon.getModel();
        if (tblHoaDon.getColumnModel().getColumnCount() > 0) {
            tblHoaDon.getColumnModel().getColumn(0).setMinWidth(0);
            tblHoaDon.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblHoaDon.getColumnModel().getColumn(0).setMaxWidth(0);
            tblHoaDon.getColumnModel().getColumn(1).setPreferredWidth(50);
            tblHoaDon.getColumnModel().getColumn(7).setMinWidth(0);
            tblHoaDon.getColumnModel().getColumn(7).setPreferredWidth(0);
            tblHoaDon.getColumnModel().getColumn(7).setMaxWidth(0);
            for (int i = 1; i < tblHoaDon.getColumnModel().getColumnCount(); i++) {
                tblHoaDon.getColumnModel().getColumn(i).setResizable(false);
            }
        }
    }

    private void fillHoaDonChoTable(List<HoaDon> list) {
    DefaultTableModel model = (DefaultTableModel) tblHoaDonCho.getModel();
    model.setRowCount(0);
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    int stt = 1;
    for (HoaDon hd : list) {
        String tenNV = lblTenNv.getText();
        if (tenNV == null || tenNV.isEmpty()) {
            tenNV = "Nguyễn Ngọc Thinh";
        }
        String maHD = hd.getMaHD() != null ? hd.getMaHD() : "N/A";
        String tenKH = hd.getTenKhachHang() != null ? hd.getTenKhachHang() : "N/A";
        String sdtKH = hd.getSdtKhachHang() != null ? hd.getSdtKhachHang() : "N/A";
        double giaCuoiCung = hd.getGiaCuoiCung() != 0 ? hd.getGiaCuoiCung() : 0;
        String trangThai = hd.getTrangThai() != null ? hd.getTrangThai() : "N/A";
        Date ngayLap = hd.getNgayLap() != null ? hd.getNgayLap() : new Date();

        model.addRow(new Object[]{
            maHD,
            stt++,
            tenNV,
            tenKH,
            sdtKH,
            giaCuoiCung,
            trangThai,
            sdf.format(ngayLap)
        });
        System.out.println("Đã thêm hóa đơn: MaHD=" + maHD + ", TrangThai=" + trangThai);
    }
    tblHoaDonCho.revalidate(); 
    tblHoaDonCho.repaint();   
    System.out.println("Số lượng hàng trong bảng: " + model.getRowCount());
}

    public void updateTongTien() {
        double tong = 0;
        DefaultTableModel gioHang_md = (DefaultTableModel) tblHoaDon.getModel();
        for (int i = 0; i < gioHang_md.getRowCount(); i++) {
            tong += (double) gioHang_md.getValueAt(i, 8);
        }
        DecimalFormat df = new DecimalFormat("###,###,###");
        lblTongTien.setText(df.format(tong) + " VNĐ");
        lblKhachCanTra.setText(df.format(tong) + " VNĐ");
        calculateTienThua();
    }

    private void btnThemHoaDonActionPerformed(java.awt.event.ActionEvent evt) {
        if (hoaDonHienTai == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng tạo hóa đơn trước khi thêm sản phẩm!");
            return;
        }

        int selectedRow = tblBanHang.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm từ bảng bán hàng!");
            return;
        }

        BanHang sanPham = listSanPham.get(selectedRow);
        String tenSP = sanPham.getTenSp();
        String mauSac = sanPham.getTenMau();
        String chatLieu = sanPham.getChatLieu();
        double gia = sanPham.getGia();
        int soLuongTon = sanPham.getSoLuongTon();

       
        if (soLuongTon <= 0) {
            JOptionPane.showMessageDialog(this, "Sản phẩm đã hết hàng!");
            return;
        }

       
        String soLuongStr = JOptionPane.showInputDialog(this, "Nhập số lượng mua (tối đa " + soLuongTon + "):");
        if (soLuongStr == null || soLuongStr.trim().isEmpty()) {
            return;
        }
        int soLuongMua;
        try {
            soLuongMua = Integer.parseInt(soLuongStr);
            if (soLuongMua <= 0 || soLuongMua > soLuongTon) {
                JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số lượng hợp lệ!");
            return;
        }

        
        List<String> availableImeis = bhrepo.getAvailableImeisForProduct(tenSP, mauSac, chatLieu, soLuongMua);
        if (availableImeis == null || availableImeis.size() < soLuongMua) {
            JOptionPane.showMessageDialog(this, "Không đủ IMEI khả dụng!");
            return;
        }

       
        ImeiJDialog imeiDialog = new ImeiJDialog(null, true, availableImeis, soLuongMua);
        imeiDialog.setVisible(true);
        List<String> selectedImeis = imeiDialog.getDaChonImeiList();
        if (selectedImeis == null || selectedImeis.size() != soLuongMua) {
            JOptionPane.showMessageDialog(this, "Chưa chọn đủ IMEI!");
            return;
        }

       
        List<String> newMaSPCTList = new ArrayList<>();
        for (String imei : selectedImeis) {
            String maSPCT = bhrepo.getMaSPCTByImei(imei);
            newMaSPCTList.add(maSPCT);

            HoaDonChiTiet hdct = new HoaDonChiTiet();
            hdct.setMaHD(hoaDonHienTai.getMaHD());
            hdct.setMaSPCT(maSPCT);
            hdct.setSoLuong(1);
            hdct.setDonGia(gia);
            hoaDonHienTai.getChiTietList().add(hdct);
        }

       
        DefaultTableModel gioHang_md = (DefaultTableModel) tblHoaDon.getModel();
        String dinhDanh = tenSP + "-" + mauSac + "-" + chatLieu;
        int dongCanCapNhat = -1;
        int soLuongHienTai = 0;
        List<String> existingMaSPCTList = new ArrayList<>();
        for (int i = 0; i < gioHang_md.getRowCount(); i++) {
            String tenSPInRow = gioHang_md.getValueAt(i, 2).toString();
            String mauSacInRow = gioHang_md.getValueAt(i, 3).toString();
            String chatLieuInRow = gioHang_md.getValueAt(i, 4).toString();
            String dinhDanhInRow = tenSPInRow + "-" + mauSacInRow + "-" + chatLieuInRow;
            if (dinhDanh.equals(dinhDanhInRow)) {
                dongCanCapNhat = i;
                soLuongHienTai = (int) gioHang_md.getValueAt(i, 5);
                existingMaSPCTList = (List<String>) gioHang_md.getValueAt(i, 0);
                break;
            }
        }

        int soLuongMoi = soLuongHienTai + soLuongMua;
        double thanhTienMoi = soLuongMoi * gia;
        if (dongCanCapNhat != -1) {
            existingMaSPCTList.addAll(newMaSPCTList);
            gioHang_md.setValueAt(existingMaSPCTList, dongCanCapNhat, 0);
            gioHang_md.setValueAt(soLuongMoi, dongCanCapNhat, 5);
            gioHang_md.setValueAt(soLuongMoi > 1 ? "Nhiều IMEI" : bhrepo.getImeiByMaSPCT(newMaSPCTList.get(0)), dongCanCapNhat, 7);
            gioHang_md.setValueAt(thanhTienMoi, dongCanCapNhat, 8);
        } else {
            Object[] rowData = {
                newMaSPCTList,
                gioHang_md.getRowCount() + 1,
                tenSP,
                mauSac,
                chatLieu,
                soLuongMua,
                gia,
                soLuongMua > 1 ? "Nhiều IMEI" : bhrepo.getImeiByMaSPCT(newMaSPCTList.get(0)),
                thanhTienMoi
            };
            gioHang_md.addRow(rowData);
        }

        
        updateTongTien();
        hoaDonHienTai.setGiaCuoiCung(Double.parseDouble(lblKhachCanTra.getText().replace(" VNĐ", "").replace(",", "")));
        bhrepo.updateHoaDonCho(hoaDonHienTai); 
        fillHoaDonChoTable(danhSachHoaDonCho);
    }

    private void btnXoaKhoiHoaDonActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = tblHoaDon.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm để xóa!");
            return;
        }

        hoaDonHienTai.getChiTietList().remove(selectedRow);
        DefaultTableModel gioHang_md = (DefaultTableModel) tblHoaDon.getModel();
        gioHang_md.removeRow(selectedRow);

        updateTongTien();
        hoaDonHienTai.setGiaCuoiCung(Double.parseDouble(lblKhachCanTra.getText().replace(" VNĐ", "").replace(",", "")));
        bhrepo.updateHoaDonCho(hoaDonHienTai);
        fillHoaDonChoTable(danhSachHoaDonCho);
    }

    private void btnTimKhachHangActionPerformed(java.awt.event.ActionEvent evt) {
        String sdt = txtsdtKhachHang.getText().trim();
        if (sdt.isEmpty()) {
            setDefaultKhachHang();
            return;
        }

        KhachHang khachhang = khRepo.findBySdt(sdt);
        if (khachhang != null) {
            maKhachHangHienTai = khachhang.getMaKH();
            tenKhachHangDaChon = khachhang.getHoTen();
            sdtKhachHangDaChon = sdt;
            lblTenKhachHang.setText("Tên Khách Hàng: " + tenKhachHangDaChon);
            if (hoaDonHienTai != null) {
                hoaDonHienTai.setMaKH(maKhachHangHienTai);
                hoaDonHienTai.setTenKhachHang(tenKhachHangDaChon);
                hoaDonHienTai.setSdtKhachHang(sdtKhachHangDaChon);
                bhrepo.updateHoaDonCho(hoaDonHienTai);
                fillHoaDonChoTable(danhSachHoaDonCho);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Không tìm thấy khách hàng với số điện thoại này!");
            setDefaultKhachHang();
        }
    }

    private void btnThanhToanActionPerformed(java.awt.event.ActionEvent evt) {
        if (hoaDonHienTai == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng tạo hoặc chọn hóa đơn trước!");
            return;
        }

        if (hoaDonHienTai.getChiTietList().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hóa đơn không có sản phẩm!");
            return;
        }

        String tienCanTraStr = lblKhachCanTra.getText().replace(" VNĐ", "").replace(",", "").trim();
        double giaCuoiCung;
        try {
            giaCuoiCung = Double.parseDouble(tienCanTraStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Tổng tiền không hợp lệ!");
            return;
        }

        String tienKhachDuaStr = txtTienKhachDua.getText().trim();
        double tienKhachDua;
        try {
            tienKhachDua = tienKhachDuaStr.isEmpty() ? 0 : Double.parseDouble(tienKhachDuaStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền khách đưa hợp lệ!");
            return;
        }

        if (tienKhachDua < giaCuoiCung) {
            JOptionPane.showMessageDialog(this, "Tiền khách đưa không đủ!");
            return;
        }

        hoaDonHienTai.setMaKH(maKhachHangHienTai != null ? maKhachHangHienTai : "KH00");
        hoaDonHienTai.setMaNV("NV01");
        hoaDonHienTai.setNgayLap(new java.sql.Date(new Date().getTime()));
        hoaDonHienTai.setGiaSP(giaCuoiCung);
        hoaDonHienTai.setGiaKM(0.0);
        hoaDonHienTai.setGiaCuoiCung(giaCuoiCung);
        hoaDonHienTai.setTrangThai("Đã thanh toán");

        if (bhrepo.saveHoaDon(hoaDonHienTai)) {
            for (HoaDonChiTiet hdct : hoaDonHienTai.getChiTietList()) {
                bhrepo.updateImeiStatusByMaSPCT(hdct.getMaSPCT(), 0);
            }

            danhSachHoaDonCho.remove(hoaDonHienTai);
            fillHoaDonChoTable(danhSachHoaDonCho);
            DefaultTableModel gioHang_md = (DefaultTableModel) tblHoaDon.getModel();
            gioHang_md.setRowCount(0);
            hoaDonHienTai = null;
            maHoaDonHienTai = null;
            lblMaHoaDon.setText("Mã Hóa Đơn: ");
            setDefaultKhachHang();
            lblTongTien.setText("0 VNĐ");
            lblKhachCanTra.setText("0 VNĐ");
            txtTienKhachDua.setText("");
            lblTienThua.setText("0 VNĐ");

            JOptionPane.showMessageDialog(this, "Thanh toán thành công!");
        } else {
            JOptionPane.showMessageDialog(this, "Lưu hóa đơn thất bại!");
        }
    }

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {
        String tenCanTim = txtTimKiem.getText().trim();
        if (tenCanTim.isEmpty()) {
            fillToTable(listSanPham);
            return;
        }

        List<BanHang> ketQua = bhrepo.timKiemSanPham(tenCanTim);
        fillToTable(ketQua);
        if (ketQua.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm nào với tên: " + tenCanTim);
        }
    }

    private void btnHienThiTatCaActionPerformed(java.awt.event.ActionEvent evt) {
        this.listSanPham = bhrepo.getAll();
        fillToTable(this.listSanPham);
        txtTimKiem.setText("");
    }

    private void tblHoaDonMouseClicked(java.awt.event.MouseEvent evt) {
        if (evt.getClickCount() == 2) {
            int row = tblHoaDon.rowAtPoint(evt.getPoint());
            if (row >= 0) {
                List<String> maSPCTList = (List<String>) tblHoaDon.getValueAt(row, 0);
                if (maSPCTList != null && !maSPCTList.isEmpty()) {
                    List<String> imeiList = new ArrayList<>();
                    for (String maSPCT : maSPCTList) {
                        String imei = bhrepo.getImeiByMaSPCT(maSPCT);
                        if (imei != null) {
                            imeiList.add(imei);
                        }
                    }
                    DanhSachImei dialog = new DanhSachImei(null, true, imeiList);
                    dialog.setVisible(true);
                }
            }
        }
    }

    private void tblBanHangMouseClicked(java.awt.event.MouseEvent evt) {
        
    }

    private void btnTaoHoaDonActionPerformed(java.awt.event.ActionEvent evt) {
        String maHD = "HDCHO" + System.currentTimeMillis();
        HoaDon newHoaDon = new HoaDon();
        newHoaDon.setMaHD(maHD);
        newHoaDon.setMaKH(maKhachHangHienTai != null ? maKhachHangHienTai : "KH00");
        newHoaDon.setTenKhachHang(tenKhachHangDaChon != null ? tenKhachHangDaChon : "Khách vãng lai");
        newHoaDon.setSdtKhachHang(sdtKhachHangDaChon != null ? sdtKhachHangDaChon : "");
        newHoaDon.setMaNV("NV01");
        newHoaDon.setNgayLap(new java.sql.Date(new Date().getTime()));
        newHoaDon.setGiaSP(0.0);
        newHoaDon.setGiaKM(0.0);
        newHoaDon.setGiaCuoiCung(0.0);
        newHoaDon.setTrangThai("Ch? thanh toán");
        newHoaDon.setChiTietList(new ArrayList<>());

        if (bhrepo.saveHoaDonCho(newHoaDon)) {
            danhSachHoaDonCho.add(newHoaDon);
            fillHoaDonChoTable(danhSachHoaDonCho);
            tblHoaDonCho.revalidate();
            tblHoaDonCho.repaint();
            hoaDonHienTai = newHoaDon;
            maHoaDonHienTai = maHD;
            lblMaHoaDon.setText("Mã Hóa Đơn: " + maHD);
            lblTenKhachHang.setText("Tên Khách Hàng: " + newHoaDon.getTenKhachHang());
            txtsdtKhachHang.setText(newHoaDon.getSdtKhachHang());
            DefaultTableModel gioHang_md = (DefaultTableModel) tblHoaDon.getModel();
            gioHang_md.setRowCount(0);
            updateTongTien();
            JOptionPane.showMessageDialog(this, "Đã tạo hóa đơn chờ mới. Mã hóa đơn: " + maHD);
        } else {
            JOptionPane.showMessageDialog(this, "Tạo hóa đơn chờ thất bại!");
        }
    }

    private void tblHoaDonChoMouseClicked(java.awt.event.MouseEvent evt) {
        if (evt.getClickCount() == 1) {
            int selectedRow = tblHoaDonCho.getSelectedRow();
            if (selectedRow != -1) {
                String maHDSelected = tblHoaDonCho.getValueAt(selectedRow, 0).toString();
                for (HoaDon hd : danhSachHoaDonCho) {
                    if (hd.getMaHD().equals(maHDSelected)) {
                        hoaDonHienTai = hd;
                        maHoaDonHienTai = maHDSelected;
                        maKhachHangHienTai = hd.getMaKH();
                        tenKhachHangDaChon = hd.getTenKhachHang();
                        sdtKhachHangDaChon = hd.getSdtKhachHang();
                        lblMaHoaDon.setText("Mã Hóa Đơn: " + maHDSelected);
                        lblTenKhachHang.setText("Tên Khách Hàng: " + tenKhachHangDaChon);
                        txtsdtKhachHang.setText(sdtKhachHangDaChon);
                        loadSanPhamVaoGioHang(hd);
                        updateTongTien();
                        break;
                    }
                }
            }
        }
    }

    private void btnTaoHoaDon1ActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = tblHoaDonCho.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn để xóa!");
            return;
        }

        String maHD = tblHoaDonCho.getValueAt(selectedRow, 0).toString();
        if (bhrepo.deleteHoaDonCho(maHD)) {
            danhSachHoaDonCho.removeIf(hd -> hd.getMaHD().equals(maHD));
            fillHoaDonChoTable(danhSachHoaDonCho);
            if (maHoaDonHienTai != null && maHoaDonHienTai.equals(maHD)) {
                hoaDonHienTai = null;
                maHoaDonHienTai = null;
                lblMaHoaDon.setText("Mã Hóa Đơn: ");
                setDefaultKhachHang();
                DefaultTableModel gioHang_md = (DefaultTableModel) tblHoaDon.getModel();
                gioHang_md.setRowCount(0);
                updateTongTien();
            }
            JOptionPane.showMessageDialog(this, "Xóa hóa đơn chờ thành công!");
        } else {
            JOptionPane.showMessageDialog(this, "Xóa hóa đơn chờ thất bại!");
        }
    }

    private void initComponents() {
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblBanHang = new javax.swing.JTable();
        btnThemHoaDon = new javax.swing.JButton();
        txtTimKiem = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();
        btnHienThiTatCa = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblHoaDon = new javax.swing.JTable();
        btnXoaKhoiHoaDon = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        txtsdtKhachHang = new javax.swing.JTextField();
        btnTimKhachHang = new javax.swing.JButton();
        lblTenKhachHang = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblHoaDonCho = new javax.swing.JTable();
        btnTaoHoaDon = new javax.swing.JButton();
        btnTaoHoaDon1 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblTongTien = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblGiamGia = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblKhachCanTra = new javax.swing.JLabel();
        btnThanhToan = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        lblTienThua = new javax.swing.JLabel();
        txtTienKhachDua = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        lblTenNv = new javax.swing.JLabel();
        lblMaHoaDon = new javax.swing.JLabel();

        setMinimumSize(new java.awt.Dimension(600, 500));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36));
        jLabel1.setText("Bán Hàng");

        lblMaHoaDon.setText("Mã Hóa Đơn: ");

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách sản phẩm", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Semibold", 0, 18)));
        tblBanHang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBanHangMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblBanHang);

        btnThemHoaDon.setText("Thêm vào hóa đơn");
        btnThemHoaDon.addActionListener(evt -> btnThemHoaDonActionPerformed(evt));

        btnTimKiem.setText("Tìm Kiếm");
        btnTimKiem.addActionListener(evt -> btnTimKiemActionPerformed(evt));

        btnHienThiTatCa.setText("Hiển Thị Tất Cả");
        btnHienThiTatCa.addActionListener(evt -> btnHienThiTatCaActionPerformed(evt));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1067, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnHienThiTatCa, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnThemHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap(12, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(txtTimKiem)
                                                .addComponent(btnThemHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(btnTimKiem, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                                        .addComponent(btnHienThiTatCa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(53, 53, 53))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Giỏ hàng", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Semibold", 0, 18)));
        tblHoaDon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHoaDonMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblHoaDon);

        btnXoaKhoiHoaDon.setText("Xóa sản phẩm");
        btnXoaKhoiHoaDon.addActionListener(evt -> btnXoaKhoiHoaDonActionPerformed(evt));

        jLabel5.setText("SĐT Khách Hàng");
        btnTimKhachHang.setText("Tìm Khách Hàng");
        btnTimKhachHang.addActionListener(evt -> btnTimKhachHangActionPerformed(evt));
        lblTenKhachHang.setText("Tên Khách Hàng: Khách vãng lai");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txtsdtKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(18, 18, 18)
                                                .addComponent(btnTimKhachHang)
                                                .addGap(18, 18, 18)
                                                .addComponent(lblTenKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                .addContainerGap()
                                                .addComponent(jScrollPane2)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnXoaKhoiHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18))
        );
        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(0, 11, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblTenKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(txtsdtKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(btnTimKhachHang)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnXoaKhoiHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Hóa Đơn", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18)));
        tblHoaDonCho.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHoaDonChoMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblHoaDonCho);

        btnTaoHoaDon.setText("Tạo Hóa Đơn");
        btnTaoHoaDon.addActionListener(evt -> btnTaoHoaDonActionPerformed(evt));

        btnTaoHoaDon1.setText("Xóa Hóa Đơn");
        btnTaoHoaDon1.addActionListener(evt -> btnTaoHoaDon1ActionPerformed(evt));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
                jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(btnTaoHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnTaoHoaDon1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 658, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
                jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(17, 17, 17)
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(btnTaoHoaDon, javax.swing.GroupLayout.DEFAULT_SIZE, 52, Short.MAX_VALUE)
                                        .addComponent(btnTaoHoaDon1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addContainerGap())
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin thanh toán", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18)));
        jLabel2.setText("Tổng Tiền:");
        lblTongTien.setText("0 VNĐ");
        jLabel3.setText("Giảm Giá:");
        lblGiamGia.setText("0 VNĐ");
        jLabel4.setText("Thành Tiền");
        lblKhachCanTra.setText("0 VNĐ");
        btnThanhToan.setText("Thanh Toán");
        btnThanhToan.addActionListener(evt -> btnThanhToanActionPerformed(evt));
        jLabel6.setText("Tiền Khách đưa");
        jLabel7.setText("Tiền Thừa");
        lblTienThua.setText("0 VNĐ");
        jLabel9.setText("Tên NV");
        lblTenNv.setText("Nguyễn Ngọc Thinh");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
                jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 82, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel4Layout.createSequentialGroup()
                                                .addComponent(lblTienThua, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(btnThanhToan, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel4Layout.createSequentialGroup()
                                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(lblGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(lblTongTien, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(lblKhachCanTra, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(txtTienKhachDua, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(lblTenNv, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGap(0, 41, Short.MAX_VALUE))))
        );
        jPanel4Layout.setVerticalGroup(
                jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblTenNv, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblTongTien, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblKhachCanTra, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(jPanel4Layout.createSequentialGroup()
                                                .addGap(2, 2, 2)
                                                .addComponent(txtTienKhachDua, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblTienThua, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnThanhToan, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                                .addContainerGap()
                                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(18, 18, 18)
                                                .addComponent(lblMaHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap())
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblMaHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }

    // Variables declaration
    private javax.swing.JButton btnHienThiTatCa;
    private javax.swing.JButton btnTaoHoaDon;
    private javax.swing.JButton btnTaoHoaDon1;
    private javax.swing.JButton btnThanhToan;
    private javax.swing.JButton btnThemHoaDon;
    private javax.swing.JButton btnTimKhachHang;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoaKhoiHoaDon;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblGiamGia;
    private javax.swing.JLabel lblKhachCanTra;
    private javax.swing.JLabel lblMaHoaDon;
    private javax.swing.JLabel lblTenKhachHang;
    private javax.swing.JLabel lblTenNv;
    private javax.swing.JLabel lblTienThua;
    private javax.swing.JLabel lblTongTien;
    private javax.swing.JTable tblBanHang;
    private javax.swing.JTable tblHoaDon;
    private javax.swing.JTable tblHoaDonCho;
    private javax.swing.JTextField txtTienKhachDua;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JTextField txtsdtKhachHang;
}