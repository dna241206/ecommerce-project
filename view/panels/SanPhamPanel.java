/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.ifour.view.panels;

import com.mycompany.ifour.DAO.ImeiDAO;
import com.mycompany.ifour.DAO.LoaiDayDAO;
import com.mycompany.ifour.DAO.MauSacDao;
import com.mycompany.ifour.DAO.SanPhamCTDao;
import com.mycompany.ifour.DAO.SanPhamDAO;
import com.mycompany.ifour.model.Imei;
import com.mycompany.ifour.model.LoaiDay;
import com.mycompany.ifour.model.MauSac;
import com.mycompany.ifour.model.SanPham;
import com.mycompany.ifour.model.SanPhamCT;
import com.mycompany.ifour.view.DashboardPage;
import java.awt.CardLayout;
import java.awt.Container;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Admin
 */
public class SanPhamPanel extends javax.swing.JPanel {

    SanPhamDAO spd = new SanPhamDAO();
    MauSacDao msd = new MauSacDao();
    LoaiDayDAO ldd = new LoaiDayDAO();
    SanPhamCTDao spctd = new SanPhamCTDao();
    ImeiDAO imd = new ImeiDAO();
    private List<SanPham> listSanPham;
    private DashboardPage dashboard;

    /**
     * Creates new form SanPhamPanel
     */
    public SanPhamPanel() {
        initComponents();

        String[] columnCT = {"MaSPCT", "Tên Sản Phẩm", "Màu Sắc", "Loại Dây", "MaImei", "Imei Đầy Đủ", "Ram", "Bộ Nhớ"};
        DefaultTableModel modelCT = new DefaultTableModel(columnCT, 0);
        tblSanPhamCT.setModel(modelCT);

        fillDataTable(spd.getAll());
        try {
            listSanPham = spd.getAll();
            if (listSanPham == null) {
                listSanPham = new ArrayList<>();
                JOptionPane.showMessageDialog(this, "Không thể tải danh sách sản phẩm!");
            }
            fillComboboxMauSac(msd.getAll());
            fillComboLoaiDay(ldd.getAll());
            fillTableSanPhamCT(spctd.getAll());
            fillComboboxMauSac(msd.selectAll());
            fillComboLoaiDay(ldd.selectAll());
            fillComboTenSP(spd.getAll());
            fillTableThuocTinh();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi khởi tạo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void fillDataTable(List<SanPham> danhSach) {
        DefaultTableModel dtm = (DefaultTableModel) tblSanPham.getModel();
        dtm.setRowCount(0);
        for (SanPham spr : danhSach) {
            dtm.addRow(new Object[]{
                spr.getMaSP(),
                spr.getTenSP(),
                spr.getGia(),
                spr.getSoLuong(),
                spr.getMoTa(),
            });
        }
    }

    public void fillComboboxMauSac(List<MauSac> danhSach) {
        DefaultComboBoxModel dcbm = (DefaultComboBoxModel) cboMauSac.getModel();
        dcbm.removeAllElements();
        for (MauSac ms : danhSach) {
            dcbm.addElement(ms.getTenMau());
        }
    }

    public void fillComboLoaiDay(List<LoaiDay> danhSach) {
        DefaultComboBoxModel dcbm = (DefaultComboBoxModel) cboLoaiDay.getModel();
        dcbm.removeAllElements();
        for (LoaiDay ld : danhSach) {
            dcbm.addElement(ld.getChatLieu());
        }
    }

    private void loadTable2() {
        String[] columnNames = {"Mã SP", "Tên SP", "Giá", "Số lượng", "Mô tả"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        tblSanPham.setModel(model);

        List<SanPham> list = spd.getAll();
        for (SanPham sp : list) {
            model.addRow(new Object[]{
                sp.getMaSP(),
                sp.getTenSP(),
                sp.getGia(),
                sp.getSoLuong(),
                sp.getMoTa()
            });
        }
    }

    private void loadTableTheoTuKhoa(String keyword) {
        DefaultTableModel model = (DefaultTableModel) tblSanPham.getModel();
        model.setRowCount(0);

        List<SanPham> list = spd.searchByName(keyword);
        for (SanPham sp : list) {
            model.addRow(new Object[]{
                sp.getMaSP(),
                sp.getTenSP(),
                sp.getGia(),
                sp.getSoLuong(),
                sp.getMoTa()
            });
        }
    }

    private SanPham getForm() {
        try {
            String maSP = txtMaSP.getText().trim();
            String tenSP = txtTenSP.getText().trim();
            double gia = Double.parseDouble(txtGia.getText().trim());
            String moTa = txtMoTa.getText().trim();

            if (maSP.isBlank() || tenSP.isBlank()) {
                JOptionPane.showMessageDialog(this, "Không được để trống Mã SP hoặc Tên SP!");
                return null;
            }

            return new SanPham(maSP, tenSP, gia, 0, moTa);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi nhập liệu: " + e.getMessage());
            return null;
        }
    }

    private void clearForm() {
        txtMaSP.setText("");
        txtTenSP.setText("");
        txtGia.setText("");
        txtMoTa.setText("");
        txtMaSP.requestFocus();
    }

    public void fillTableSanPhamCT(List<SanPhamCT> danhSach) {
        DefaultTableModel dtm = (DefaultTableModel) tblSanPhamCT.getModel();
        dtm.setRowCount(0);
        for (SanPhamCT spct : danhSach) {
            dtm.addRow(new Object[]{
                spct.getMaSPCT() != null ? spct.getMaSPCT() : "",
                spct.getTenSP() != null ? spct.getTenSP() : "",
                spct.getTenMau() != null ? spct.getTenMau() : "",
                spct.getChatLieu() != null ? spct.getChatLieu() : "",
                spct.getMaImei() != null ? spct.getMaImei() : "",
                spct.getImeiDayDu() != null ? spct.getImeiDayDu() : "",
                spct.getRam() != null ? spct.getRam() : "",
                spct.getBoNho() != null ? spct.getBoNho() : ""
            });
        }
    }

    public void fillComboTenSP(List<SanPham> danhSach) {
        DefaultComboBoxModel dcbm = (DefaultComboBoxModel) cboTenSP.getModel();
        dcbm.removeAllElements();
        for (SanPham sp : danhSach) {
            dcbm.addElement(sp.getTenSP());
        }
    }

    private void clearFormSanPhamCT() {
        txtMaSPCT.setText("");
        cboTenSP.setSelectedIndex(-1);
        cboMauSac.setSelectedIndex(-1);
        cboLoaiDay.setSelectedIndex(-1);
        txtMaImei.setText("");
        txtRam.setText("");
        txtBoNho.setText("");
        txtImei.setText("");
        txtMaSPCT.requestFocus();
    }

    private String getTableValue(javax.swing.JTable table, int row, int column) {
        Object value = table.getValueAt(row, column);
        return value != null ? value.toString() : "";
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        pnlContentTab1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtMaSP = new javax.swing.JTextField();
        txtTenSP = new javax.swing.JTextField();
        txtGia = new javax.swing.JTextField();
        txtMoTa = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSanPham = new javax.swing.JTable();
        txtTimKiem = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();
        btnHienThi = new javax.swing.JButton();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        pnlContentTab2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        txtMaSPCT = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        btnInsert = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        txtBoNho = new javax.swing.JTextField();
        txtRam = new javax.swing.JTextField();
        cboMauSac = new javax.swing.JComboBox<>();
        cboLoaiDay = new javax.swing.JComboBox<>();
        txtMaImei = new javax.swing.JTextField();
        cboTenSP = new javax.swing.JComboBox<>();
        jLabel21 = new javax.swing.JLabel();
        txtImei = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btnTimkiem = new javax.swing.JButton();
        txtTimkiem = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblSanPhamCT = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jPanel7 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        jTabbedPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTabbedPane1MouseClicked(evt);
            }
        });

        pnlContentTab1.setMinimumSize(new java.awt.Dimension(600, 500));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel1.setText("Quản Lý Sản Phẩm");

        jLabel2.setText("Mã sản phẩm");

        jLabel3.setText("Tên sản phẩm");

        jLabel4.setText("Giá");

        jLabel6.setText("Mô tả");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel9.setText("Thông Tin Sản Phẩm");

        tblSanPham.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã sản phẩm", "Tên Sản Phẩm", "Giá", "Số Lượng", "Mô tả"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblSanPham.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSanPhamMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSanPham);

        btnTimKiem.setText("Tìm kiếm sản phẩm");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });

        btnHienThi.setText("Hiển thị");
        btnHienThi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHienThiActionPerformed(evt);
            }
        });

        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });

        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });

        btnXoa.setText("Xoá");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jScrollPane1)
                .addContainerGap())
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(241, 241, 241)
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 137, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTimKiem)
                        .addGap(18, 18, 18)
                        .addComponent(btnHienThi, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)))
                .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnThem)
                .addGap(18, 18, 18)
                .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnXoa)
                .addGap(58, 58, 58))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel9)
                .addGap(12, 12, 12)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTimKiem)
                    .addComponent(btnHienThi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem)
                    .addComponent(btnSua)
                    .addComponent(btnXoa))
                .addContainerGap(11, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(244, 244, 244)
                        .addComponent(jLabel1))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTenSP, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtMoTa, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtGia, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtMaSP, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtMaSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtTenSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtMoTa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlContentTab1Layout = new javax.swing.GroupLayout(pnlContentTab1);
        pnlContentTab1.setLayout(pnlContentTab1Layout);
        pnlContentTab1Layout.setHorizontalGroup(
            pnlContentTab1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlContentTab1Layout.setVerticalGroup(
            pnlContentTab1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContentTab1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Thông tin sản phẩm", pnlContentTab1);

        pnlContentTab2.setMinimumSize(new java.awt.Dimension(600, 500));

        jLabel10.setText("Sản phẩm: ");

        jLabel12.setText("Màu sắc:");

        jLabel13.setText("Mã sản phẩm chi tiết:");

        jLabel14.setText("Mã loại dây:");

        jLabel15.setText("Imei");

        btnInsert.setText("Thêm");
        btnInsert.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInsertActionPerformed(evt);
            }
        });

        btnUpdate.setText("Sửa");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

        btnDelete.setText("Xoá");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        jLabel16.setText("Bộ nhớ");

        jLabel20.setText("Ram");

        cboMauSac.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cboLoaiDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cboTenSP.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboTenSP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTenSPActionPerformed(evt);
            }
        });

        jLabel21.setText("Mã Imei:");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel11.setText("Thông tin chi tiết");

        btnTimkiem.setText("Tìm kiếm");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10))
                        .addGap(44, 44, 44)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtMaSPCT, javax.swing.GroupLayout.DEFAULT_SIZE, 119, Short.MAX_VALUE)
                            .addComponent(cboTenSP, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cboMauSac, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnInsert)
                            .addComponent(cboLoaiDay, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(80, 80, 80)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtRam, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtBoNho, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtMaImei, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtImei, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnUpdate)
                        .addGap(44, 44, 44)
                        .addComponent(btnDelete)))
                .addContainerGap(182, Short.MAX_VALUE))
        );

        jPanel1Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btnDelete, btnInsert, btnUpdate});

        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMaSPCT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBoNho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboTenSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboMauSac, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMaImei, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboLoaiDay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtImei, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnInsert)
                    .addComponent(btnDelete)
                    .addComponent(btnUpdate))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        jPanel1Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {btnDelete, btnInsert, btnUpdate});

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(438, Short.MAX_VALUE)
                .addComponent(btnTimkiem)
                .addGap(40, 40, 40)
                .addComponent(txtTimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(60, 60, 60))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTimkiem)
                    .addComponent(txtTimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(192, Short.MAX_VALUE))
        );

        tblSanPhamCT.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã sản phẩm chi tiết", "Sản Phẩm", "Màu sắc", "Loại dây", "Mã Imei", "Imei", "Ram", "Bộ nhớ"
            }
        ));
        tblSanPhamCT.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSanPhamCTMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblSanPhamCT);

        javax.swing.GroupLayout pnlContentTab2Layout = new javax.swing.GroupLayout(pnlContentTab2);
        pnlContentTab2.setLayout(pnlContentTab2Layout);
        pnlContentTab2Layout.setHorizontalGroup(
            pnlContentTab2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContentTab2Layout.createSequentialGroup()
                .addGroup(pnlContentTab2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlContentTab2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlContentTab2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlContentTab2Layout.createSequentialGroup()
                                .addComponent(jLabel11)
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(pnlContentTab2Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlContentTab2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 747, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlContentTab2Layout.setVerticalGroup(
            pnlContentTab2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContentTab2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Sản Phẩm Chi Tiết", pnlContentTab2);

        jPanel5.setMinimumSize(new java.awt.Dimension(600, 500));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel17.setText("Thuộc tính sản phẩm");

        jLabel18.setText("Tên thuộc tính");

        jButton1.setText("Thêm");

        jButton2.setText("Sửa");

        jButton3.setText("Xoá");

        jRadioButton1.setText("Màu sắc");

        jRadioButton2.setText("Chất liệu");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel17)
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addGap(18, 18, 18)
                        .addComponent(jButton2)
                        .addGap(18, 18, 18)
                        .addComponent(jButton3))
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 169, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jRadioButton2)
                    .addComponent(jRadioButton1))
                .addGap(65, 65, 65))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jLabel17)
                .addGap(24, 24, 24)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jRadioButton1))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jRadioButton2))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel19.setText("Thông tin thuộc tính");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Màu sắc", "Chất liệu"
            }
        ));
        jScrollPane3.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel19)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane3))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addComponent(jLabel19)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 274, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 13, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(112, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Thuộc tính sản phẩm", jPanel5);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 759, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );
        
        javax.swing.ButtonGroup buttonGroup = new javax.swing.ButtonGroup();
    buttonGroup.add(jRadioButton1);
    buttonGroup.add(jRadioButton2);
    
    jButton1.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            jButton1ActionPerformed(evt);
        }
    });
    jButton2.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            jButton2ActionPerformed(evt);
        }
    });
    jButton3.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            jButton3ActionPerformed(evt);
        }
    });
    jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            jTable1MouseClicked(evt);
        }
    });
    }

    private void jTabbedPane1MouseClicked(java.awt.event.MouseEvent evt) {  
        if (jTabbedPane1.getSelectedIndex() == 2) { 
        fillTableThuocTinh();
    }
    }

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {                                       
        String maSP = txtMaSP.getText().trim();
        if (maSP.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã sản phẩm cần xoá!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xoá sản phẩm này không?", "Xác nhận xoá", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                spd.delete(maSP);
                JOptionPane.showMessageDialog(this, "Xoá thành công!");
                loadTable2();
                clearForm();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xoá: " + e.getMessage());
            }
        }
    }

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {                                       
        SanPham spObj = getForm();
        if (spObj != null) {
            try {
                spd.update(spObj);
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                loadTable2();
                clearForm();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật: " + e.getMessage());
            }
        }
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {                                        
        SanPham spObj = getForm();
        if (spObj != null) {
            spd.insert(spObj);
            JOptionPane.showMessageDialog(this, "Thêm thành công");
            loadTable2();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại");
        }
    }

    private void btnHienThiActionPerformed(java.awt.event.ActionEvent evt) {                                           
        this.listSanPham = spd.getAll();
        fillDataTable(this.listSanPham);
    }

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {                                           
        String keyword = txtTimKiem.getText().trim();
        if (keyword.isBlank()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên sản phẩm cần tìm!");
            return;
        }
        try {
            keyword = keyword.replace("%", "\\%").replace("_", "\\_");
            List<SanPham> list = spd.searchByName(keyword);
            DefaultTableModel model = (DefaultTableModel) tblSanPham.getModel();
            model.setRowCount(0);
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm nào với từ khóa: " + keyword);
                return;
            }
            for (SanPham sp : list) {
                model.addRow(new Object[]{
                    sp.getMaSP(),
                    sp.getTenSP(),
                    sp.getGia(),
                    sp.getSoLuong(),
                    sp.getMoTa()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm sản phẩm: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void tblSanPhamMouseClicked(java.awt.event.MouseEvent evt) {                                        
        int row = tblSanPham.getSelectedRow();
        if (row != -1) {
            Object oMaSP = tblSanPham.getValueAt(row, 0);
            Object oTenSP = tblSanPham.getValueAt(row, 1);
            Object oGia = tblSanPham.getValueAt(row, 2);
            Object oMoTa = tblSanPham.getValueAt(row, 4);

            txtMaSP.setText(oMaSP == null ? "" : oMaSP.toString());
            txtTenSP.setText(oTenSP == null ? "" : oTenSP.toString());
            txtGia.setText(oGia == null ? "" : oGia.toString());
            txtMoTa.setText(oMoTa == null ? "" : oMoTa.toString());

            if (evt.getClickCount() == 2) {
                String maSP = oMaSP.toString();
                try {
                    List<SanPhamCT> listCT = spctd.selectByMaSP(maSP);
                    DefaultTableModel model = (DefaultTableModel) tblSanPhamCT.getModel();
                    model.setRowCount(0);
                    for (SanPhamCT spct : listCT) {
                        model.addRow(new Object[]{
                            spct.getMaSPCT(),
                            spct.getTenSP(),
                            spct.getTenMau(),
                            spct.getChatLieu(),
                            spct.getMaImei(),
                            spct.getImeiDayDu(),
                            spct.getRam(),
                            spct.getBoNho()
                        });
                    }
                    cboTenSP.setSelectedItem(oTenSP.toString());
                    jTabbedPane1.setSelectedIndex(1);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Lỗi khi tải chi tiết sản phẩm: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    private void btnInsertActionPerformed(java.awt.event.ActionEvent evt) {                                          
    try {
        String maSPCT = txtMaSPCT.getText().trim();
        String selectedTenSP = (String) cboTenSP.getSelectedItem();
        String selectedTenMau = (String) cboMauSac.getSelectedItem();
        String selectedChatLieu = (String) cboLoaiDay.getSelectedItem();
        String maImei = txtImei.getText().trim();
        String imeiDayDu = txtMaImei.getText().trim();
        String ram = txtRam.getText().trim();
        String boNho = txtBoNho.getText().trim();

        if (maSPCT.isEmpty() || selectedTenSP == null || selectedTenMau == null
                || selectedChatLieu == null || maImei.isEmpty() || imeiDayDu.isEmpty()
                || ram.isEmpty() || boNho.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!");
            return;
        }

        String maSP = null;
        List<SanPham> listSP = spd.getAll();
        for (SanPham sp : listSP) {
            if (sp.getTenSP().equals(selectedTenSP)) {
                maSP = sp.getMaSP();
                break;
            }
        }
        if (maSP == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm tương ứng!");
            return;
        }

        String maMau = null;
        List<MauSac> listMau = msd.getAll();
        for (MauSac ms : listMau) {
            if (ms.getTenMau().equals(selectedTenMau)) {
                maMau = ms.getMaMau();
                break;
            }
        }
        if (maMau == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy màu sắc tương ứng!");
            return;
        }

        String maLD = null;
        List<LoaiDay> listLD = ldd.getAll();
        for (LoaiDay ld : listLD) {
            if (ld.getChatLieu().equals(selectedChatLieu)) {
                maLD = ld.getMaLD();
                break;
            }
        }
        if (maLD == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy loại dây tương ứng!");
            return;
        }

        SanPhamCT existingSpct = spctd.selectById(maSPCT);
        if (existingSpct != null) {
            JOptionPane.showMessageDialog(this, "Mã SPCT đã tồn tại! Vui lòng sử dụng chức năng sửa để cập nhật.");
            return;
        }

        
        Imei existingImei = imd.selectById(maImei);
        if (existingImei != null) {
            JOptionPane.showMessageDialog(this, "Mã IMEI đã tồn tại! Vui lòng nhập mã khác.");
            return;
        }

        
        if (imd.getByImeiDayDu(imeiDayDu) != null) {
            JOptionPane.showMessageDialog(this, "IMEI đầy đủ đã tồn tại!");
            return;
        }

        String tac = imeiDayDu.length() >= 8 ? imeiDayDu.substring(0, 8) : "00000000";
        String sn = imeiDayDu.length() >= 14 ? imeiDayDu.substring(8, 14) : "000000";
        String cd = imeiDayDu.length() >= 15 ? imeiDayDu.substring(14, 15) : "0";
        Imei imei = new Imei(maImei, tac, sn, cd, imeiDayDu, true);
        imd.insert(imei);

        SanPhamCT spct = new SanPhamCT(maSPCT, maSP, maMau, maLD, maImei, imeiDayDu, ram, boNho,
                selectedTenSP, selectedTenMau, selectedChatLieu);
        spctd.insert(spct);

        SanPham sp = spd.selectById(maSP);
        if (sp != null) {
            int currentQuantity = spctd.countImeisByMaSP(maSP);
            sp.setSoLuong(currentQuantity);
            spd.update(sp);
        }

        fillTableSanPhamCT(spctd.getAll());
        fillDataTable(spd.getAll());
        clearFormSanPhamCT();
        JOptionPane.showMessageDialog(this, "Thêm chi tiết sản phẩm thành công!");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi thêm chi tiết sản phẩm: " + e.getMessage());
        e.printStackTrace();
    }
}
    
    
private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
    try {
        String tenThuocTinh = jTextField1.getText().trim();
        if (tenThuocTinh.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên thuộc tính!");
            return;
        }

        if (jRadioButton1.isSelected()) {
            // Kiểm tra TenMau đã tồn tại
            for (MauSac ms : msd.getAll()) {
                if (ms.getTenMau().trim().equalsIgnoreCase(tenThuocTinh)) {
                    JOptionPane.showMessageDialog(this, "Màu sắc đã tồn tại!");
                    return;
                }
            }
            String timestamp = String.valueOf(System.currentTimeMillis());
            String maMau = "M" + timestamp.substring(timestamp.length() - 8);
            MauSac ms = new MauSac(maMau, tenThuocTinh);
            msd.insert(ms);
            JOptionPane.showMessageDialog(this, "Thêm màu sắc thành công!");
        } else if (jRadioButton2.isSelected()) {
            // Kiểm tra ChatLieu đã tồn tại
            for (LoaiDay ld : ldd.getAll()) {
                if (ld.getChatLieu().trim().equalsIgnoreCase(tenThuocTinh)) {
                    JOptionPane.showMessageDialog(this, "Chất liệu đã tồn tại!");
                    return;
                }
            }
            String timestamp = String.valueOf(System.currentTimeMillis());
            String maLD = "LD" + timestamp.substring(timestamp.length() - 8);
            LoaiDay ld = new LoaiDay(maLD, tenThuocTinh);
            ldd.insert(ld);
            JOptionPane.showMessageDialog(this, "Thêm loại dây thành công!");
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn loại thuộc tính (Màu sắc hoặc Chất liệu)!");
            return;
        }

        fillTableThuocTinh();
        fillComboboxMauSac(msd.getAll());
        fillComboLoaiDay(ldd.getAll());
        jTextField1.setText("");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi thêm thuộc tính: " + e.getMessage());
        e.printStackTrace();
    }
}


private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
    try {
        String tenThuocTinh = jTextField1.getText().trim();
        if (tenThuocTinh.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên thuộc tính!");
            return;
        }

        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một thuộc tính từ bảng!");
            return;
        }

        String tenMau = getTableValue(jTable1, selectedRow, 1);
        String chatLieu = getTableValue(jTable1, selectedRow, 2);

        if (jRadioButton1.isSelected() && !tenMau.isEmpty()) {
            String maMau = msd.getMaMauByTenMau(tenMau);
            if (maMau != null) {
                MauSac ms = new MauSac(maMau, tenThuocTinh);
                msd.update(ms);
                JOptionPane.showMessageDialog(this, "Cập nhật màu sắc thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy mã màu!");
            }
        } else if (jRadioButton2.isSelected() && !chatLieu.isEmpty()) {
            String maLD = ldd.getMaLDByChatLieu(chatLieu);
            if (maLD != null) {
                LoaiDay ld = new LoaiDay(maLD, tenThuocTinh);
                ldd.update(ld);
                JOptionPane.showMessageDialog(this, "Cập nhật loại dây thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy mã loại dây!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn loại thuộc tính phù hợp với dòng đã chọn!");
            return;
        }

        fillTableThuocTinh();
        fillComboboxMauSac(msd.getAll());
        fillComboLoaiDay(ldd.getAll());
        jTextField1.setText("");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi sửa thuộc tính: " + e.getMessage());
        e.printStackTrace();
    }
}

// Xử lý nút Xóa
private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
    try {
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một thuộc tính từ bảng!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa thuộc tính này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String tenMau = getTableValue(jTable1, selectedRow, 1);
        String chatLieu = getTableValue(jTable1, selectedRow, 2);

        if (!tenMau.isEmpty()) {
            String maMau = msd.getMaMauByTenMau(tenMau);
            if (maMau != null) {
                boolean isMauUsed = spctd.selectBySql("SELECT * FROM SanPhamChiTiet WHERE MaMau = ?", maMau).size() > 0;
                if (isMauUsed) {
                    JOptionPane.showMessageDialog(this, "Màu sắc đang được sử dụng, không thể xóa!");
                    return;
                }
                msd.delete(maMau);
                JOptionPane.showMessageDialog(this, "Xóa màu sắc thành công!");
            }
        } else if (!chatLieu.isEmpty()) {
            String maLD = ldd.getMaLDByChatLieu(chatLieu);
            if (maLD != null) {
                boolean isLoaiDayUsed = spctd.selectBySql("SELECT * FROM SanPhamChiTiet WHERE MaLD = ?", maLD).size() > 0;
                if (isLoaiDayUsed) {
                    JOptionPane.showMessageDialog(this, "Loại dây đang được sử dụng, không thể xóa!");
                    return;
                }
                ldd.delete(maLD);
                JOptionPane.showMessageDialog(this, "Xóa loại dây thành công!");
            }
        }

        fillTableThuocTinh();
        fillComboboxMauSac(msd.getAll());
        fillComboLoaiDay(ldd.getAll());
        jTextField1.setText("");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi xóa thuộc tính: " + e.getMessage());
        e.printStackTrace();
    }
}

// Xử lý click vào bảng
private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {
    try {
        int row = jTable1.getSelectedRow();
        if (row >= 0) {
            String tenMau = getTableValue(jTable1, row, 1);
            String chatLieu = getTableValue(jTable1, row, 2);
            if (!tenMau.isEmpty()) {
                jTextField1.setText(tenMau);
                jRadioButton1.setSelected(true);
                jRadioButton2.setSelected(false);
            } else if (!chatLieu.isEmpty()) {
                jTextField1.setText(chatLieu);
                jRadioButton2.setSelected(true);
                jRadioButton1.setSelected(false);
            }
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi chọn dòng: " + e.getMessage());
        e.printStackTrace();
    }
}


    
    private void fillTableThuocTinh() {
    DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
    model.setRowCount(0); // Xóa dữ liệu cũ

    try {
        List<MauSac> listMauSac = msd.getAll();
        List<LoaiDay> listLoaiDay = ldd.getAll();
        int stt = 1;

        // Thêm dữ liệu màu sắc
        for (MauSac ms : listMauSac) {
            model.addRow(new Object[]{stt++, ms.getTenMau(), ""});
        }

        // Thêm dữ liệu loại dây
        for (LoaiDay ld : listLoaiDay) {
            model.addRow(new Object[]{stt++, "", ld.getChatLieu()});
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu thuộc tính: " + e.getMessage());
        e.printStackTrace();
    }
}

    private void tblSanPhamCTMouseClicked(java.awt.event.MouseEvent evt) {                                          
        int row = tblSanPhamCT.getSelectedRow();
        if (row >= 0 && tblSanPhamCT.getRowCount() > 0) {
            try {
                String maSPCT = getTableValue(tblSanPhamCT, row, 0);
                String sanPham = getTableValue(tblSanPhamCT, row, 1);
                String mauSac = getTableValue(tblSanPhamCT, row, 2);
                String loaiDay = getTableValue(tblSanPhamCT, row, 3);
                String maImei = getTableValue(tblSanPhamCT, row, 4);
                String imeiDayDu = getTableValue(tblSanPhamCT, row, 5);
                String ram = getTableValue(tblSanPhamCT, row, 6);
                String boNho = getTableValue(tblSanPhamCT, row, 7);

                txtMaSPCT.setText(maSPCT);
                cboTenSP.setSelectedItem(sanPham);
                cboMauSac.setSelectedItem(mauSac);
                cboLoaiDay.setSelectedItem(loaiDay);
                txtMaImei.setText(imeiDayDu);
                txtRam.setText(ram);
                txtBoNho.setText(boNho);
                txtImei.setText(maImei);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi lấy dữ liệu từ bảng: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {                                          
        try {
            String maSPCT = txtMaSPCT.getText().trim();
            String selectedTenSP = (String) cboTenSP.getSelectedItem();
            String selectedTenMau = (String) cboMauSac.getSelectedItem();
            String selectedChatLieu = (String) cboLoaiDay.getSelectedItem();
            String maImei = txtImei.getText().trim();
            String imeiDayDu = txtMaImei.getText().trim();
            String ram = txtRam.getText().trim();
            String boNho = txtBoNho.getText().trim();

            if (maSPCT.isEmpty() || selectedTenSP == null || selectedTenMau == null
                    || selectedChatLieu == null || maImei.isEmpty() || imeiDayDu.isEmpty()
                    || ram.isEmpty() || boNho.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!");
                return;
            }

            SanPhamCT existingSpct = spctd.selectById(maSPCT);
            if (existingSpct == null) {
                JOptionPane.showMessageDialog(this, "Mã SPCT không tồn tại!");
                return;
            }

            Imei existingImei = imd.getByImeiDayDu(imeiDayDu);
            if (existingImei != null && !existingImei.getMaImei().equals(maImei)) {
                JOptionPane.showMessageDialog(this, "IMEI đã tồn tại!");
                return;
            }

            String maSP = null;
            List<SanPham> listSP = spd.getAll();
            for (SanPham sp : listSP) {
                if (sp.getTenSP().equals(selectedTenSP)) {
                    maSP = sp.getMaSP();
                    break;
                }
            }
            if (maSP == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm tương ứng!");
                return;
            }

            String maMau = null;
            List<MauSac> listMau = msd.getAll();
            for (MauSac ms : listMau) {
                if (ms.getTenMau().equals(selectedTenMau)) {
                    maMau = ms.getMaMau();
                    break;
                }
            }
            if (maMau == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy màu sắc tương ứng!");
                return;
            }

            String maLD = null;
            List<LoaiDay> listLD = ldd.getAll();
            for (LoaiDay ld : listLD) {
                if (ld.getChatLieu().equals(selectedChatLieu)) {
                    maLD = ld.getMaLD();
                    break;
                }
            }
            if (maLD == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy loại dây tương ứng!");
                return;
            }
            
            existingImei = imd.getByImeiDayDu(imeiDayDu);
            String oldMaImei = existingSpct.getMaImei(); 
            
            if (existingImei != null && !existingImei.getMaImei().equals(oldMaImei)) {
                JOptionPane.showMessageDialog(this, "IMEI đã được sử dụng bởi một sản phẩm chi tiết khác!");
                return;
            }

            Imei imei = imd.selectById(maImei);
            if (imei == null) {
                String tac = imeiDayDu.length() >= 8 ? imeiDayDu.substring(0, 8) : "00000000";
                String sn = imeiDayDu.length() >= 14 ? imeiDayDu.substring(8, 14) : "000000";
                String cd = imeiDayDu.length() >= 15 ? imeiDayDu.substring(14, 15) : "0";
                imei = new Imei(maImei, tac, sn, cd, imeiDayDu, true);
                imd.insert(imei);
            } else if (!imei.getImeiDayDu().equals(imeiDayDu)) {
                String tac = imeiDayDu.length() >= 8 ? imeiDayDu.substring(0, 8) : "00000000";
                String sn = imeiDayDu.length() >= 14 ? imeiDayDu.substring(8, 14) : "000000";
                String cd = imeiDayDu.length() >= 15 ? imeiDayDu.substring(14, 15) : "0";
                imei.setTAC(tac);
                imei.setSN(sn);
                imei.setCD(cd);
                imei.setImeiDayDu(imeiDayDu);
                imei.setTrangThai(true);
                imd.update(imei);
            }

            SanPhamCT spct = new SanPhamCT(maSPCT, maSP, maMau, maLD, maImei, imeiDayDu, ram, boNho,
                    selectedTenSP, selectedTenMau, selectedChatLieu);
            spctd.update(spct);

            SanPham sp = spd.selectById(maSP);
            if (sp != null) {
                int currentQuantity = spctd.countImeisByMaSP(maSP);
                sp.setSoLuong(currentQuantity);
                spd.update(sp);
            }
            
            if (!existingSpct.getMaSP().equals(maSP)) {
                SanPham oldSp = spd.selectById(existingSpct.getMaSP());
                if (oldSp != null) {
                    int oldQuantity = spctd.countImeisByMaSP(existingSpct.getMaSP());
                    oldSp.setSoLuong(oldQuantity);
                    spd.update(oldSp);
                }
            }
            
            if (!oldMaImei.equals(maImei)) {
                boolean isImeiUsed = spctd.selectBySql("SELECT * FROM SanPhamChiTiet WHERE MaImei = ?", oldMaImei).size() > 0;
                if (!isImeiUsed) {
                    imd.delete(oldMaImei);
                }
            }

            fillTableSanPhamCT(spctd.getAll());
            fillDataTable(spd.getAll());
            clearFormSanPhamCT();
            JOptionPane.showMessageDialog(this, "Cập nhật chi tiết sản phẩm thành công!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật chi tiết sản phẩm: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {                                          
    try {
        String maSPCT = txtMaSPCT.getText().trim();
        if (maSPCT.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã sản phẩm chi tiết cần xoá!");
            return;
        }

        SanPhamCT existingSpct = spctd.selectById(maSPCT);
        if (existingSpct == null) {
            JOptionPane.showMessageDialog(this, "Mã SPCT không tồn tại!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xoá sản phẩm chi tiết này không?", "Xác nhận xoá", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String maImei = existingSpct.getMaImei();
            String maSP = existingSpct.getMaSP();

            // Xóa SanPhamChiTiet
            spctd.delete(maSPCT);

            // Kiểm tra và xóa Imei nếu không còn được sử dụng
            boolean isImeiUsed = spctd.selectBySql("SELECT * FROM SanPhamChiTiet WHERE MaImei = ?", maImei).size() > 0;
            if (!isImeiUsed) {
                imd.delete(maImei);
            }

            // Cập nhật số lượng trong SanPham
            SanPham sp = spd.selectById(maSP);
            if (sp != null) {
                int currentQuantity = spctd.countImeisByMaSP(maSP);
                sp.setSoLuong(currentQuantity);
                spd.update(sp);
            }

            fillTableSanPhamCT(spctd.getAll());
            fillDataTable(spd.getAll());
            clearFormSanPhamCT();
            JOptionPane.showMessageDialog(this, "Xoá chi tiết sản phẩm thành công!");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi xoá chi tiết sản phẩm: " + e.getMessage());
        e.printStackTrace();
    }
}

    private void cboTenSPActionPerformed(java.awt.event.ActionEvent evt) {                                         
        String selectedTenSP = (String) cboTenSP.getSelectedItem();
        if (selectedTenSP != null) {
            try {
                String maSP = null;
                List<SanPham> listSanPham = spd.getAll();
                for (SanPham sp : listSanPham) {
                    if (sp.getTenSP().equals(selectedTenSP)) {
                        maSP = sp.getMaSP();
                        break;
                    }
                }

                if (maSP != null) {
                    List<SanPhamCT> listCT = spctd.selectByMaSP(maSP);
                    DefaultTableModel model = (DefaultTableModel) tblSanPhamCT.getModel();
                    model.setRowCount(0);

                    for (SanPhamCT spct : listCT) {
                        model.addRow(new Object[]{
                            spct.getMaSPCT() != null ? spct.getMaSPCT() : "",
                            spct.getTenSP() != null ? spct.getTenSP() : "",
                            spct.getTenMau() != null ? spct.getTenMau() : "",
                            spct.getChatLieu() != null ? spct.getChatLieu() : "",
                            spct.getMaImei() != null ? spct.getMaImei() : "",
                            spct.getImeiDayDu() != null ? spct.getImeiDayDu() : "",
                            spct.getRam() != null ? spct.getRam() : "",
                            spct.getBoNho() != null ? spct.getBoNho() : ""
                        });
                    }

                    if (listCT.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Không có chi tiết sản phẩm nào cho " + selectedTenSP);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm!");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi tải chi tiết sản phẩm: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Variables declaration - do not modify                     
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnHienThi;
    private javax.swing.JButton btnInsert;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnTimkiem;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboLoaiDay;
    private javax.swing.JComboBox<String> cboMauSac;
    private javax.swing.JComboBox<String> cboTenSP;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JPanel pnlContentTab1;
    private javax.swing.JPanel pnlContentTab2;
    private javax.swing.JTable tblSanPham;
    private javax.swing.JTable tblSanPhamCT;
    private javax.swing.JTextField txtBoNho;
    private javax.swing.JTextField txtGia;
    private javax.swing.JTextField txtImei;
    private javax.swing.JTextField txtMaImei;
    private javax.swing.JTextField txtMaSP;
    private javax.swing.JTextField txtMaSPCT;
private javax.swing.JTextField txtTenSP;
    private javax.swing.JTextField txtMoTa;
    private javax.swing.JTextField txtRam;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JTextField txtTimkiem;
    // End of variables declaration                   
}