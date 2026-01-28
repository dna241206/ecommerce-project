/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.ifour.view;

import com.mycompany.ifour.DAO.HoaDonDAO;
import com.mycompany.ifour.DAO.ImeiDAO;
import com.mycompany.ifour.DAO.KhachHangDAO;
import com.mycompany.ifour.DAO.PhieuGianGiaDAO;
import com.mycompany.ifour.DAO.SanPhamCTDao;
import com.mycompany.ifour.DAO.SanPhamDAO;
import com.mycompany.ifour.model.CartItem;
import com.mycompany.ifour.model.HoaDon;
import com.mycompany.ifour.model.HoaDonChiTiet;
import com.mycompany.ifour.model.KhachHang;
import com.mycompany.ifour.model.PhieuGiamGia;
import com.mycompany.ifour.model.SanPham;
import com.mycompany.ifour.model.SanPhamCT;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.sql.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class CustomerDashboardPage extends javax.swing.JFrame {

    private KhachHang khachHang;
    private SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private SanPhamCTDao sanPhamCTDao = new SanPhamCTDao();
    private KhachHangDAO khachHangDAO = new KhachHangDAO();
    private HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private ImeiDAO imeiDAO = new ImeiDAO();
    private PhieuGianGiaDAO phieuGiamGiaDAO = new PhieuGianGiaDAO();
    private List<CartItem> cart = new ArrayList<>(); 
    private PhieuGiamGia appliedVoucher = null;

    public CustomerDashboardPage(KhachHang khachHang) {
        this.khachHang = khachHang;
        initComponents();
        setLocationRelativeTo(null);
        lblWelcome.setText("Chào mừng " + khachHang.getHoTen());
        loadProducts();
        loadOrders();
        loadProfile();
        customizeUI();
    }

    private void customizeUI() {
        getContentPane().setBackground(new Color(240, 248, 255)); 
        lblWelcome.setForeground(new Color(0, 102, 204));
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        jTabbedPane.setBackground(new Color(230, 230, 250)); 
        panelProducts.setBackground(new Color(245, 245, 220)); 
        panelCart.setBackground(new Color(245, 245, 220));
        panelOrders.setBackground(new Color(245, 245, 220));
        panelProfile.setBackground(new Color(245, 245, 220));
        btnAddToCart.setBackground(new Color(0, 204, 102));
        btnAddToCart.setForeground(Color.WHITE);
        btnPlaceOrder.setBackground(new Color(0, 204, 102));
        btnPlaceOrder.setForeground(Color.WHITE);
        btnRemoveFromCart.setBackground(new Color(255, 69, 0));
        btnRemoveFromCart.setForeground(Color.WHITE);
        btnViewOrderDetails.setBackground(new Color(0, 153, 255));
        btnViewOrderDetails.setForeground(Color.WHITE);
        btnDeleteOrder.setBackground(new Color(255, 69, 0));
        btnDeleteOrder.setForeground(Color.WHITE);
        btnUpdateProfile.setBackground(new Color(0, 153, 255));
        btnUpdateProfile.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(255, 69, 0));
        btnLogout.setForeground(Color.WHITE);
        btnApplyVoucher.setBackground(new Color(0, 153, 255));
        btnApplyVoucher.setForeground(Color.WHITE);
    }

    private void loadProducts() {
        DefaultTableModel model = (DefaultTableModel) tblProducts.getModel();
        model.setRowCount(0);
        List<SanPham> products = sanPhamDAO.getAll();
        for (SanPham sp : products) {
            model.addRow(new Object[]{
                sp.getMaSP(),
                sp.getTenSP(),
                sp.getGia(),
                sp.getSoLuong(),
                sp.getMoTa()
            });
        }
    }

    private void loadProductDetails(String maSP) {
        DefaultTableModel model = (DefaultTableModel) tblProductDetails.getModel();
        model.setRowCount(0);
        List<SanPhamCT> details = sanPhamCTDao.selectByMaSP(maSP);
        for (SanPhamCT spct : details) {
            model.addRow(new Object[]{
                spct.getMaSPCT(),
                spct.getTenSP(),
                spct.getTenMau(),
                spct.getChatLieu(),
                spct.getRam(),
                spct.getBoNho(),
                spct.getImeiDayDu()
            });
        }
    }

    private void loadOrders() {
        DefaultTableModel model = (DefaultTableModel) tblOrders.getModel();
        model.setRowCount(0);
        List<HoaDon> orders = hoaDonDAO.selectByMaKH(khachHang.getMaKH());
        for (HoaDon hd : orders) {
            model.addRow(new Object[]{
                hd.getMaHD(),
                hd.getNgayLap(),
                hd.getGiaSP(),
                hd.getGiaKM(),
                hd.getGiaCuoiCung(),
                hd.getTrangThai()
            });
        }
    }

    private void loadProfile() {
        txtHoTen.setText(khachHang.getHoTen());
        txtGioiTinh.setText(khachHang.getGioiTinh());
        txtSDT.setText(khachHang.getSdt());
        txtEmail.setText(khachHang.getEmail());
    }

    private void addToCart() {
        int selectedRow = tblProductDetails.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm chi tiết!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maSPCT = tblProductDetails.getValueAt(selectedRow, 0).toString();
        SanPhamCT spct = sanPhamCTDao.selectById(maSPCT);
        SanPham sp = sanPhamDAO.selectById(spct.getMaSP());
        
        String input = JOptionPane.showInputDialog(this, "Nhập số lượng:", "1");
        if (input == null) return;
        try {
            int soLuong = Integer.parseInt(input);
            if (soLuong <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (soLuong > sp.getSoLuong()) {
                JOptionPane.showMessageDialog(this, "Số lượng vượt quá tồn kho (" + sp.getSoLuong() + ")!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cart.add(new CartItem(spct, soLuong));
            updateCart();
            JOptionPane.showMessageDialog(this, "Đã thêm " + soLuong + " sản phẩm vào giỏ hàng!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateCart() {
    DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
    model.setRowCount(0);
    double totalPrice = 0;
    for (CartItem item : cart) {
        SanPham sp = sanPhamDAO.selectById(item.getSanPhamCT().getMaSP());
        double itemPrice = sp.getGia() * item.getSoLuong();
        totalPrice += itemPrice;
        model.addRow(new Object[]{
            item.getSanPhamCT().getMaSPCT(),
            item.getSanPhamCT().getTenSP(),
            item.getSanPhamCT().getTenMau(),
            item.getSanPhamCT().getChatLieu(),
            item.getSanPhamCT().getRam(),
            item.getSanPhamCT().getBoNho(),
            item.getSanPhamCT().getImeiDayDu(),
            item.getSoLuong(),
            itemPrice
        });
    }
    System.out.println("Cập nhật giỏ hàng với tổng tiền: " + totalPrice);
    applyDiscount(totalPrice);
}
    
    private void applyDiscount(double totalPrice) {
        if (appliedVoucher != null) {
            double discountAmount = 0;
            if (appliedVoucher.isLoaiGiam()) { 
                double percent = Double.parseDouble(appliedVoucher.getMucGiamToiDa()) / 100;
                discountAmount = totalPrice * percent;
                if (discountAmount > Double.parseDouble(appliedVoucher.getMucGiamToiDa())) {
                    discountAmount = Double.parseDouble(appliedVoucher.getMucGiamToiDa());
                }
            } else { 
                discountAmount = Double.parseDouble(appliedVoucher.getMucGiamToiDa());
                if (discountAmount > totalPrice) {
                    discountAmount = totalPrice;
                }
            }
            double finalPrice = totalPrice - discountAmount;
            lblTotalPrice.setText("Tổng tiền: " + String.format("%,.0f", totalPrice) + " VNĐ | Giảm: " + String.format("%,.0f", discountAmount) + " VNĐ | Tiền cuối: " + String.format("%,.0f", finalPrice) + " VNĐ");
        } else {
            lblTotalPrice.setText("Tổng tiền: " + String.format("%,.0f", totalPrice) + " VNĐ");
        }
    }
    
    private void applyVoucher() {
    String maKM = txtVoucherCode.getText().trim();
    System.out.println("Mã giảm giá nhập vào: " + maKM);

    if (maKM.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập mã phiếu giảm giá!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        return;
    }

    List<PhieuGiamGia> vouchers = phieuGiamGiaDAO.timKiem(maKM);
    System.out.println("Số lượng voucher tìm thấy: " + vouchers.size());

    if (vouchers.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu giảm giá!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        return;
    }

    PhieuGiamGia voucher = vouchers.get(0);
    Date currentDate = new Date(System.currentTimeMillis());
    System.out.println("Ngày hiện tại: " + currentDate);
    System.out.println("Ngày bắt đầu: " + voucher.getNgayBD() + ", Ngày kết thúc: " + voucher.getNgayKT());

    if (!voucher.isTrangThai()) {
        JOptionPane.showMessageDialog(this, "Phiếu giảm giá đã hết hiệu lực!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (currentDate.before(voucher.getNgayBD()) || currentDate.after(voucher.getNgayKT())) {
        JOptionPane.showMessageDialog(this, "Phiếu giảm giá không trong thời gian sử dụng!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        return;
    }

    double totalPrice = 0;
    for (CartItem item : cart) {
        SanPham sp = sanPhamDAO.selectById(item.getSanPhamCT().getMaSP());
        totalPrice += sp.getGia() * item.getSoLuong();
    }
    System.out.println("Tổng tiền: " + totalPrice + ", Điều kiện áp dụng: " + voucher.getDieuKienAD());

    try {
        double dieuKienAD = Double.parseDouble(voucher.getDieuKienAD());
        if (totalPrice < dieuKienAD) {
            JOptionPane.showMessageDialog(this, "Tổng tiền phải đạt ít nhất " + String.format("%,.0f", dieuKienAD) + " VNĐ để áp dụng!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        appliedVoucher = voucher;
        updateCart();
        JOptionPane.showMessageDialog(this, "Áp dụng phiếu giảm giá thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Dữ liệu phiếu giảm giá không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

    private void removeFromCart() {
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm trong giỏ hàng!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        cart.remove(selectedRow);
        updateCart();
        JOptionPane.showMessageDialog(this, "Đã xóa sản phẩm khỏi giỏ hàng!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void placeOrder() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng trống!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            
            String maHD = "HD" + System.currentTimeMillis();
            double totalPrice = 0;
            for (CartItem item : cart) {
                SanPham sp = sanPhamDAO.selectById(item.getSanPhamCT().getMaSP());
                totalPrice += sp.getGia() * item.getSoLuong();
            }

            
            HoaDon hd = new HoaDon();
            hd.setMaHD(maHD);
            hd.setMaKH(khachHang.getMaKH());
            hd.setMaNV(null); 
            hd.setNgayLap(new Date(System.currentTimeMillis()));
            hd.setGiaSP(totalPrice);
            double giaKM = 0;
            if (appliedVoucher != null) {
                if (appliedVoucher.isLoaiGiam()) {
                    double percent = Double.parseDouble(appliedVoucher.getMucGiamToiDa()) / 100;
                    giaKM = totalPrice * percent;
                    if (giaKM > Double.parseDouble(appliedVoucher.getMucGiamToiDa())) {
                        giaKM = Double.parseDouble(appliedVoucher.getMucGiamToiDa());
                    }
                } else {
                    giaKM = Double.parseDouble(appliedVoucher.getMucGiamToiDa());
                    if (giaKM > totalPrice) {
                        giaKM = totalPrice;
                    }
                }
                hd.setMaKM(appliedVoucher.getMaKM());
            }
            hd.setGiaKM(giaKM);
            double finalPrice =totalPrice - giaKM;
            hd.setGiaCuoiCung(finalPrice);
            hd.setTrangThai("Đã đặt");
            hoaDonDAO.insert(hd);

            
            for (int i = 0; i < cart.size(); i++) {
                CartItem item = cart.get(i);
                SanPhamCT spct = item.getSanPhamCT();
                SanPham sp = sanPhamDAO.selectById(spct.getMaSP());
                int newSoLuong = sp.getSoLuong() - item.getSoLuong();
                
                if (newSoLuong < 0) {
                    JOptionPane.showMessageDialog(this, "Sản phẩm " + sp.getTenSP() + " không đủ số lượng!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
               
                sp.setSoLuong(newSoLuong);
                sanPhamDAO.update(sp);
                

                imeiDAO.updateTrangThai(spct.getMaImei(), true);

                
                HoaDonChiTiet hdct = new HoaDonChiTiet();
                hdct.setMaHDCT("HDCT" + System.currentTimeMillis() + i);
                hdct.setMaHD(maHD);
                hdct.setMaSPCT(spct.getMaSPCT());
                hdct.setSoLuong(item.getSoLuong());
                double originalPricePerUnit = sp.getGia();
                double discountPerUnit = giaKM / cart.size();
                double discountedPricePerUnit = originalPricePerUnit - discountPerUnit;
                if (discountedPricePerUnit < 0) discountedPricePerUnit = 0;
                hdct.setDonGia(discountedPricePerUnit);
                hoaDonDAO.insertChiTiet(hdct);
            }

           
            cart.clear();
            appliedVoucher = null;
            updateCart();
            loadProducts();
            loadOrders();
            JOptionPane.showMessageDialog(this, "Đặt hàng thành công! Mã hóa đơn: " + maHD, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi đặt hàng: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    
    
    private void viewOrderDetails() {
        int selectedRow = tblOrders.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maHD = tblOrders.getValueAt(selectedRow, 0).toString();
        List<HoaDonChiTiet> details = hoaDonDAO.selectChiTietByMaHD(maHD);
        DefaultTableModel model = (DefaultTableModel) tblOrderDetails.getModel();
        model.setRowCount(0);
        for (HoaDonChiTiet hdct : details) {
            SanPhamCT spct = sanPhamCTDao.selectById(hdct.getMaSPCT());
            model.addRow(new Object[]{
                hdct.getMaHDCT(),
                spct.getTenSP(),
                hdct.getSoLuong(),
                hdct.getDonGia(),
                hdct.getSoLuong() * hdct.getDonGia()
            });
        }
    }

    private void deleteOrder() {
        int selectedRow = tblOrders.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maHD = tblOrders.getValueAt(selectedRow, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa hóa đơn " + maHD + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
               
                List<HoaDonChiTiet> details = hoaDonDAO.selectChiTietByMaHD(maHD);
                for (HoaDonChiTiet hdct : details) {
                    SanPhamCT spct = sanPhamCTDao.selectById(hdct.getMaSPCT());
                    SanPham sp = sanPhamDAO.selectById(spct.getMaSP());
                    sp.setSoLuong(sp.getSoLuong() + hdct.getSoLuong());
                    sanPhamDAO.update(sp);
                    imeiDAO.updateTrangThai(spct.getMaImei(), false);
                }
               
                hoaDonDAO.delete(maHD);
                loadOrders();
                JOptionPane.showMessageDialog(this, "Đã xóa hóa đơn " + maHD + "!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xóa hóa đơn: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void updateProfile() {
        khachHang.setHoTen(txtHoTen.getText().trim());
        khachHang.setGioiTinh(txtGioiTinh.getText().trim());
        khachHang.setSdt(txtSDT.getText().trim());
        khachHang.setEmail(txtEmail.getText().trim());
        try {
            khachHangDAO.update(khachHang);
            JOptionPane.showMessageDialog(this, "Cập nhật thông tin thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            lblWelcome.setText("Chào mừng " + khachHang.getHoTen());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật thông tin: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tblProducts.getModel();
        model.setRowCount(0);
        List<SanPham> products = sanPhamDAO.searchByName(keyword);
        for (SanPham sp : products) {
            model.addRow(new Object[]{
                sp.getMaSP(),
                sp.getTenSP(),
                sp.getGia(),
                sp.getSoLuong(),
                sp.getMoTa()
            });
        }
    }

    private void logout() {
        this.dispose();
        new LoginForm().setVisible(true);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        lblWelcome = new javax.swing.JLabel();
        jTabbedPane = new javax.swing.JTabbedPane();
        panelProducts = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProducts = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblProductDetails = new javax.swing.JTable();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnAddToCart = new javax.swing.JButton();
        panelCart = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblCart = new javax.swing.JTable();
        btnPlaceOrder = new javax.swing.JButton();
        btnRemoveFromCart = new javax.swing.JButton();
        lblTotalPrice = new javax.swing.JLabel();
        txtVoucherCode = new javax.swing.JTextField();
        btnApplyVoucher = new javax.swing.JButton();
        panelOrders = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblOrders = new javax.swing.JTable();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblOrderDetails = new javax.swing.JTable();
        btnViewOrderDetails = new javax.swing.JButton();
        btnDeleteOrder = new javax.swing.JButton();
        panelProfile = new javax.swing.JPanel();
        lblHoTen = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        lblGioiTinh = new javax.swing.JLabel();
        txtGioiTinh = new javax.swing.JTextField();
        lblSDT = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        btnUpdateProfile = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Customer Dashboard");
        setPreferredSize(new java.awt.Dimension(800, 600));

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 24));
        lblWelcome.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        tblProducts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Mã SP", "Tên SP", "Giá", "Số lượng", "Mô tả"}
        ));
        tblProducts.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tblProducts.getSelectedRow();
                if (row >= 0) {
                    String maSP = tblProducts.getValueAt(row, 0).toString();
                    loadProductDetails(maSP);
                }
            }
        });
        jScrollPane1.setViewportView(tblProducts);

        tblProductDetails.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Mã SPCT", "Tên SP", "Màu sắc", "Chất liệu dây", "RAM", "Bộ nhớ", "IMEI"}
        ));
        jScrollPane2.setViewportView(tblProductDetails);

        txtSearch.setText("Nhập tên sản phẩm...");
        btnSearch.setText("Tìm kiếm");
        btnSearch.addActionListener(e -> searchProducts());
        btnAddToCart.setText("Thêm vào giỏ hàng");
        btnAddToCart.setPreferredSize(new Dimension(150, 30));
        btnAddToCart.addActionListener(e -> addToCart());

        panelProducts.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 0.7;
        panelProducts.add(txtSearch, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.15;
        panelProducts.add(btnSearch, gbc);
        gbc.gridx = 3; gbc.weightx = 0.15;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        panelProducts.add(btnAddToCart, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 4; gbc.weightx = 1.0; gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 0.5;
        panelProducts.add(jScrollPane1, gbc);
        gbc.gridy = 2;
        panelProducts.add(jScrollPane2, gbc);

        jTabbedPane.addTab("Sản phẩm", panelProducts);

        tblCart.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Mã SPCT", "Tên SP", "Màu sắc", "Chất liệu dây", "RAM", "Bộ nhớ", "IMEI", "Số lượng", "Thành tiền"}
        ));
        jScrollPane3.setViewportView(tblCart);

        btnPlaceOrder.setText("Đặt hàng");
        btnPlaceOrder.addActionListener(e -> placeOrder());
        btnRemoveFromCart.setText("Xóa khỏi giỏ");
        btnRemoveFromCart.addActionListener(e -> removeFromCart());
        lblTotalPrice.setText("Tổng tiền: 0 VNĐ");
        lblTotalPrice.setFont(new java.awt.Font("Segoe UI", 1, 14));
        txtVoucherCode.setText("Nhập mã phiếu giảm giá...");
        btnApplyVoucher.setText("Áp dụng");
        btnApplyVoucher.addActionListener(e -> applyVoucher());

        panelCart.setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        panelCart.add(jScrollPane3, gbc);
        gbc.gridy = 1; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        panelCart.add(btnRemoveFromCart, gbc);
        gbc.gridx = 1;
        panelCart.add(btnPlaceOrder, gbc);
        gbc.gridx = 2;
        panelCart.add(lblTotalPrice, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelCart.add(txtVoucherCode, gbc);
        gbc.gridx = 2; gbc.gridy = 2; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        panelCart.add(btnApplyVoucher, gbc);

        jTabbedPane.addTab("Giỏ hàng", panelCart);

        tblOrders.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Mã hóa đơn", "Ngày lập", "Giá SP", "Giá khuyến mãi", "Giá cuối cùng", "Trạng thái"}
        ));
        jScrollPane4.setViewportView(tblOrders);

        tblOrderDetails.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Mã HDCT", "Tên SP", "Số lượng", "Đơn giá", "Thành tiền"}
        ));
        jScrollPane5.setViewportView(tblOrderDetails);

        btnViewOrderDetails.setText("Xem chi tiết");
        btnViewOrderDetails.addActionListener(e -> viewOrderDetails());
        btnDeleteOrder.setText("Xóa hóa đơn");
        btnDeleteOrder.addActionListener(e -> deleteOrder());

        panelOrders.setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 0.5;
        panelOrders.add(jScrollPane4, gbc);
        gbc.gridy = 1; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        panelOrders.add(btnViewOrderDetails, gbc);
        gbc.gridx = 1;
        panelOrders.add(btnDeleteOrder, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        panelOrders.add(jScrollPane5, gbc);

        jTabbedPane.addTab("Lịch sử hóa đơn", panelOrders);

        lblHoTen.setText("Họ tên:");
        lblGioiTinh.setText("Giới tính:");
        lblSDT.setText("SĐT:");
        lblEmail.setText("Email:");
        btnUpdateProfile.setText("Cập nhật thông tin");

        panelProfile.setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 0;
        panelProfile.add(lblHoTen, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelProfile.add(txtHoTen, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        panelProfile.add(lblGioiTinh, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelProfile.add(txtGioiTinh, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        panelProfile.add(lblSDT, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelProfile.add(txtSDT, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        panelProfile.add(lblEmail, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelProfile.add(txtEmail, gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        panelProfile.add(btnUpdateProfile, gbc);

        jTabbedPane.addTab("Thông tin cá nhân", panelProfile);

        btnLogout.setText("Đăng xuất");
        btnLogout.addActionListener(e -> logout());

        getContentPane().setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        getContentPane().add(lblWelcome, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        getContentPane().add(btnLogout, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        getContentPane().add(jTabbedPane, gbc);

        pack();
    }

    private javax.swing.JButton btnAddToCart;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPlaceOrder;
    private javax.swing.JButton btnRemoveFromCart;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnUpdateProfile;
    private javax.swing.JButton btnViewOrderDetails;
    private javax.swing.JButton btnDeleteOrder;
    private javax.swing.JButton btnApplyVoucher;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTabbedPane jTabbedPane;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGioiTinh;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JLabel lblTotalPrice;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JPanel panelCart;
    private javax.swing.JPanel panelOrders;
    private javax.swing.JPanel panelProducts;
    private javax.swing.JPanel panelProfile;
    private javax.swing.JTable tblCart;
    private javax.swing.JTable tblOrderDetails;
    private javax.swing.JTable tblOrders;
    private javax.swing.JTable tblProductDetails;
    private javax.swing.JTable tblProducts;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtGioiTinh;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtVoucherCode;
}
