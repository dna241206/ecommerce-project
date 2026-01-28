/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.ifour.view;

import com.mycompany.ifour.DAO.HoaDonDAO;
import com.mycompany.ifour.DAO.ImeiDAO;
import com.mycompany.ifour.DAO.SanPhamCTDao;
import com.mycompany.ifour.DAO.SanPhamDAO;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class GuestDashboardPage extends javax.swing.JFrame {

    private SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private SanPhamCTDao sanPhamCTDao = new SanPhamCTDao();
    private HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private ImeiDAO imeiDAO = new ImeiDAO();
    private ArrayList<Object[]> cart = new ArrayList<>(); 

    public GuestDashboardPage() {
        initComponents();
        setLocationRelativeTo(null);
        lblWelcome.setText("Chào mừng khách vãng lai!");
        loadProducts();
        customizeUI();
    }

    private void customizeUI() {
        getContentPane().setBackground(new Color(240, 248, 255));
        lblWelcome.setForeground(new Color(0, 102, 204));
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        jTabbedPane.setBackground(new Color(230, 230, 250));
        panelProducts.setBackground(new Color(245, 245, 220));
        panelCart.setBackground(new Color(245, 245, 220));
        btnAddToCart.setBackground(new Color(0, 204, 102));
        btnAddToCart.setForeground(Color.WHITE);
        btnPlaceOrder.setBackground(new Color(0, 204, 102));
        btnPlaceOrder.setForeground(Color.WHITE);
        btnRemoveFromCart.setBackground(new Color(255, 69, 0));
        btnRemoveFromCart.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(255, 69, 0));
        btnLogout.setForeground(Color.WHITE);
        btnLogin.setBackground(new Color(0, 255, 255));
        btnLogin.setForeground(Color.WHITE);
        btnLogout.setVisible(false);
    }

    private void loadProducts() {
        DefaultTableModel model = (DefaultTableModel) tblProducts.getModel();
        model.setRowCount(0);
        var products = sanPhamDAO.getAll();
        for (var sp : products) {
            model.addRow(new Object[]{sp.getMaSP(), sp.getTenSP(), sp.getGia(), sp.getSoLuong(), sp.getMoTa()});
        }
    }

    private void loadProductDetails(String maSP) {
        DefaultTableModel model = (DefaultTableModel) tblProductDetails.getModel();
        model.setRowCount(0);
        var details = sanPhamCTDao.selectByMaSP(maSP);
        for (var spct : details) {
            model.addRow(new Object[]{spct.getMaSPCT(), spct.getTenSP(), spct.getTenMau(), spct.getChatLieu(), spct.getRam(), spct.getBoNho(), spct.getImeiDayDu()});
        }
    }

    private void addToCart() {
        int selectedRow = tblProductDetails.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm chi tiết!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maSPCT = tblProductDetails.getValueAt(selectedRow, 0).toString();
        var spct = sanPhamCTDao.selectById(maSPCT);
        var sp = sanPhamDAO.selectById(spct.getMaSP());
        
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
            cart.add(new Object[]{maSPCT, soLuong});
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
        for (var item : cart) {
            String maSPCT = (String) item[0];
            int soLuong = (int) item[1];
            var spct = sanPhamCTDao.selectById(maSPCT);
            var sp = sanPhamDAO.selectById(spct.getMaSP());
            double itemPrice = sp.getGia() * soLuong;
            totalPrice += itemPrice;
            model.addRow(new Object[]{maSPCT, spct.getTenSP(), spct.getTenMau(), spct.getChatLieu(), spct.getRam(), spct.getBoNho(), spct.getImeiDayDu(), soLuong, itemPrice});
        }
        lblTotalPrice.setText("Tổng tiền: " + String.format("%,.0f", totalPrice) + " VNĐ");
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
        JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập để đặt hàng!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        this.dispose();
        new LoginForm().setVisible(true);
    }

    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tblProducts.getModel();
        model.setRowCount(0);
        var products = sanPhamDAO.searchByName(keyword);
        for (var sp : products) {
            model.addRow(new Object[]{sp.getMaSP(), sp.getTenSP(), sp.getGia(), sp.getSoLuong(), sp.getMoTa()});
        }
    }

    private void logout() {
        this.dispose();
        new GuestDashboardPage().setVisible(true); 
    }
    
    private void login() {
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
        btnLogout = new javax.swing.JButton();
        btnLogin = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Guest Dashboard");
        setPreferredSize(new java.awt.Dimension(800, 600));

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 24));
        lblWelcome.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        tblProducts.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][] {},
            new String[] {"Mã SP", "Tên SP", "Giá", "Số lượng", "Mô tả"}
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
            new Object[][] {},
            new String[] {"Mã SPCT", "Tên SP", "Màu sắc", "Chất liệu dây", "RAM", "Bộ nhớ", "IMEI"}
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
        panelProducts.add(jScrollPane1, gbc);
        gbc.gridy = 2;
        panelProducts.add(jScrollPane2, gbc);

        jTabbedPane.addTab("Sản phẩm", panelProducts);

        tblCart.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][] {},
            new String[] {"Mã SPCT", "Tên SP", "Màu sắc", "Chất liệu dây", "RAM", "Bộ nhớ", "IMEI", "Số lượng", "Thành tiền"}
        ));
        jScrollPane3.setViewportView(tblCart);

        btnPlaceOrder.setText("Đặt hàng");
        btnPlaceOrder.addActionListener(e -> placeOrder());
        btnRemoveFromCart.setText("Xóa khỏi giỏ");
        btnRemoveFromCart.addActionListener(e -> removeFromCart());
        lblTotalPrice.setText("Tổng tiền: 0 VNĐ");
        lblTotalPrice.setFont(new java.awt.Font("Segoe UI", 1, 14));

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

        jTabbedPane.addTab("Giỏ hàng", panelCart);

        btnLogout.setText("Đăng xuất");
        btnLogout.addActionListener(e -> logout());
        btnLogin.setText("Đăng nhập");
        btnLogin.addActionListener(e -> login());
        getContentPane().setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        getContentPane().add(lblWelcome, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        getContentPane().add(btnLogin, gbc);
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        getContentPane().add(btnLogout, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        getContentPane().add(jTabbedPane, gbc);
        

        pack();
    }

    private javax.swing.JButton btnAddToCart;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPlaceOrder;
    private javax.swing.JButton btnRemoveFromCart;
    private javax.swing.JButton btnSearch;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane;
    private javax.swing.JLabel lblTotalPrice;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JPanel panelCart;
    private javax.swing.JPanel panelProducts;
    private javax.swing.JTable tblCart;
    private javax.swing.JTable tblProductDetails;
    private javax.swing.JTable tblProducts;
    private javax.swing.JTextField txtSearch;
}
