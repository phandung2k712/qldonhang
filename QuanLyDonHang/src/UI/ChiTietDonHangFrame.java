
package UI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class ChiTietDonHangFrame extends javax.swing.JFrame {

    
    
    
    public ChiTietDonHangFrame() {
        initComponents();
        initCustomEvents();
        
    }

    private void initCustomEvents() {
        // Đặt giá trị nhỏ nhất cho số lượng và thuế là 0
        spnSoLuong.setModel(new SpinnerNumberModel(1, 0, 100000, 1));
        spnThue.setModel(new SpinnerNumberModel(0, 0, 100, 1));

        // Chỉ cho phép nhập/sửa các ô tính toán cần thiết, khóa các ô kết quả tự động
        txtTongDonGia.setEditable(false);
        txtThanhTien.setEditable(false);
        txtTienThoiLai.setEditable(false);
        txtThanhTien.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTienThoiLai.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTongDonGia.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

       btnThemDon.addActionListener(evt -> themHangVaoBang());

       btnLuu.addActionListener(evt -> luuDonHangVaHangHoa());

       btnSua.addActionListener(evt -> suaHangTrongBang());

       btnXoa.addActionListener(evt -> xoaHangTrongBang());

       tblHangHoa.getSelectionModel().addListSelectionListener(e -> {
       if (!e.getValueIsAdjusting()) {
        hienThiHangDuocChon();
        
        
    }
});
       
       
       
       
       // Tự động tính lại tiền khi thay đổi Giảm giá, Thuế, Tạm thu hoặc Tiền khách đưa
        KeyAdapter recalcOnKey = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                tinhToanTien();
            }
        };
        txtGiamGia.addKeyListener(recalcOnKey);
        txtTamThu.addKeyListener(recalcOnKey);
        txtTienKhachDua.addKeyListener(recalcOnKey);

        spnThue.addChangeListener(e -> tinhToanTien());
    }

    
    
    private void themHangVaoBang() {
        String maHang = txtMaSoHang.getText().trim();
        String tenKhach = txtTenKhachHang.getText().trim();
        String sdt = txtSDT.getText().trim();
        String gioThue = String.valueOf(cmbGioThueHang.getSelectedItem());
        String ngayThue = txtNgayThueHang.getText().trim();
        String gioTra = String.valueOf(cmbGioTraHang.getSelectedItem());
        String ngayTra = txtNgayTraHang.getText().trim();
        String donGiaStr = txtDonGiaHang.getText().trim().replace(",", "");
        int soLuong = (Integer) spnSoLuong.getValue();

        if (maHang.isEmpty() || donGiaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã số hàng và Đơn giá!");
            return;
        }

        double donGia;
        try {
            donGia = Double.parseDouble(donGiaStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Đơn giá phải là số hợp lệ!");
            return;
        }

        if (soLuong <= 0 || donGia < 0) {
            JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0 và đơn giá không được âm!");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) tblHangHoa.getModel();
        String thoiGianThue = gioThue + "h " + ngayThue;
        String thoiGianTra = gioTra + "h " + ngayTra;

        // Khớp 8 cột hiện có trên tblHangHoa:
        // "Mã hàng", "Tên đơn hàng", "SL", "Đơn giá", "Tên khách hàng", "SĐT", "Ngày thuê", "Ngày trả"
        model.addRow(new Object[]{
            maHang,
            maHang, // Có thể đổi thành tên hàng hóa riêng nếu bạn có thêm ô Tên hàng
            soLuong,
            formatTien(donGia),
            tenKhach,
            sdt,
            thoiGianThue,
            thoiGianTra
        });

        capNhatTongTienHang();
        xoaTrangFormNhapHang();
    }
    
    
    
    private void suaHangTrongBang() {
    int row = tblHangHoa.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn hàng hóa cần sửa!");
        return;
    }

    String maHang = txtMaSoHang.getText().trim();
    String donGiaStr = txtDonGiaHang.getText().trim().replace(",", "");
    int soLuong = (Integer) spnSoLuong.getValue();

    if (maHang.isEmpty() || donGiaStr.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ mã hàng và đơn giá!");
        return;
    }

    double donGia;

    try {
        donGia = Double.parseDouble(donGiaStr);
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Đơn giá phải là số hợp lệ!");
        return;
    }

    if (soLuong <= 0 || donGia < 0) {
        JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0 và đơn giá không được âm!");
        return;
    }

    String tenKhach = txtTenKhachHang.getText().trim();
    String sdt = txtSDT.getText().trim();

    String gioThue = String.valueOf(cmbGioThueHang.getSelectedItem());
    String ngayThue = txtNgayThueHang.getText().trim();

    String gioTra = String.valueOf(cmbGioTraHang.getSelectedItem());
    String ngayTra = txtNgayTraHang.getText().trim();

    DefaultTableModel model = (DefaultTableModel) tblHangHoa.getModel();

    model.setValueAt(maHang, row, 0);
    model.setValueAt(maHang, row, 1);
    model.setValueAt(soLuong, row, 2);
    model.setValueAt(formatTien(donGia), row, 3);
    model.setValueAt(tenKhach, row, 4);
    model.setValueAt(sdt, row, 5);
    model.setValueAt(gioThue + "h " + ngayThue, row, 6);
    model.setValueAt(gioTra + "h " + ngayTra, row, 7);

    capNhatTongTienHang();
    xoaTrangFormNhapHang();

    tblHangHoa.clearSelection();

    JOptionPane.showMessageDialog(this, "Sửa thông tin hàng hóa thành công!");
}
    
    
    
    private void xoaHangTrongBang() {
    int row = tblHangHoa.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn hàng hóa cần xóa!");
        return;
    }

    int chon = JOptionPane.showConfirmDialog(
        this,
        "Bạn có chắc chắn muốn xóa hàng hóa này không?",
        "Xác nhận xóa",
        JOptionPane.YES_NO_OPTION
    );

    if (chon == JOptionPane.YES_OPTION) {
        DefaultTableModel model = (DefaultTableModel) tblHangHoa.getModel();

        model.removeRow(row);

        capNhatTongTienHang();
        xoaTrangFormNhapHang();

        JOptionPane.showMessageDialog(this, "Xóa hàng hóa thành công!");
    }
}
    
    
    
    
    
    
    
    private void hienThiHangDuocChon() {
    int row = tblHangHoa.getSelectedRow();

    if (row == -1) {
        return;
    }

    DefaultTableModel model = (DefaultTableModel) tblHangHoa.getModel();

    txtMaSoHang.setText(model.getValueAt(row, 0).toString());

    spnSoLuong.setValue(
        parseIntSafe(model.getValueAt(row, 2).toString())
    );

    txtDonGiaHang.setText(model.getValueAt(row, 3).toString());

    String thoiGianThue = model.getValueAt(row, 6).toString();
    String thoiGianTra = model.getValueAt(row, 7).toString();

    String[] thue = thoiGianThue.split("h ", 2);
    String[] tra = thoiGianTra.split("h ", 2);

    if (thue.length == 2) {
        cmbGioThueHang.setSelectedItem(thue[0]);
        txtNgayThueHang.setText(thue[1]);
    }

    if (tra.length == 2) {
        cmbGioTraHang.setSelectedItem(tra[0]);
        txtNgayTraHang.setText(tra[1]);
    }
}
    
    
    

    private void capNhatTongTienHang() {
        DefaultTableModel model = (DefaultTableModel) tblHangHoa.getModel();
        double tongTienHang = 0;

        for (int i = 0; i < model.getRowCount(); i++) {
            Object slObj = model.getValueAt(i, 2);
            Object donGiaObj = model.getValueAt(i, 3);
            if (slObj != null && donGiaObj != null) {
                int sl = parseIntSafe(slObj.toString());
                double dg = parseDoubleSafe(donGiaObj.toString());
                tongTienHang += sl * dg;
            }
        }

        txtTongDonGia.setText(formatTien(tongTienHang));
        tinhToanTien();
    }

    private void tinhToanTien() {
        double tongTienHang = parseDoubleSafe(txtTongDonGia.getText());
        double giamGia = parseDoubleSafe(txtGiamGia.getText());
        int thuePhanTram = (Integer) spnThue.getValue();
        double tamThu = parseDoubleSafe(txtTamThu.getText());
        double tienKhachDua = parseDoubleSafe(txtTienKhachDua.getText());

        double sauGiam = Math.max(0, tongTienHang - giamGia);
        double tienThue = sauGiam * thuePhanTram / 100.0;
        double thanhTien = sauGiam + tienThue;

        // Số tiền khách còn cần thanh toán thêm sau khi trừ Tạm thu
        double canThanhToan = Math.max(0, thanhTien - tamThu);
        double tienThoiLai = tienKhachDua - canThanhToan;

        txtThanhTien.setText(formatTien(thanhTien));
        txtTienThoiLai.setText(formatTien(tienThoiLai));
    }

    private void xoaTrangFormNhapHang() {
        txtMaSoHang.setText("");
        txtDonGiaHang.setText("");
        spnSoLuong.setValue(1);
        txtMaSoHang.requestFocus();
    }

    private double parseDoubleSafe(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(text.trim().replace(",", "").replace(" ", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int parseIntSafe(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(text.trim().replace(",", "").replace(" ", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatTien(double amount) {
        if (amount == (long) amount) {
            return String.valueOf((long) amount);
        }
        return String.format("%.0f", amount);
        
        
      
       
    }
    private void luuDonHangVaHangHoa() {
        String tenKhach = txtTenKhachHang.getText().trim();
        String sdt = txtSDT.getText().trim();
        String diaChi = txtDiaChi.getText().trim();
        String tenDonHang = txtTenDonHang.getText().trim();
        String maHang = txtMaHang.getText().trim();

        if (tenKhach.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên khách hàng!");
            txtTenKhachHang.requestFocus();
            return;
        }
        if (tenDonHang.isEmpty() || maHang.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên đơn hàng và Mã hàng!");
    return;
}

        DefaultTableModel model = (DefaultTableModel) tblHangHoa.getModel();
        boolean coDongHopLe = false;
        for (int i = 0; i < model.getRowCount(); i++) {
            Object maObj = model.getValueAt(i, 0);
            if (maObj != null && !maObj.toString().trim().isEmpty()) {
                coDongHopLe = true;
                break;
            }
        }

        if (!coDongHopLe) {
            JOptionPane.showMessageDialog(this, "Chưa có hàng hóa nào trong bảng để lưu!");
            return;
        }

        double tongDonGia = parseDoubleSafe(txtTongDonGia.getText());
        double giamGia = parseDoubleSafe(txtGiamGia.getText());
        int thuePhanTram = (Integer) spnThue.getValue();
        double thanhTien = parseDoubleSafe(txtThanhTien.getText());
        double tamThu = parseDoubleSafe(txtTamThu.getText());
        double tienKhachDua = parseDoubleSafe(txtTienKhachDua.getText());
        double tienThoiLai = parseDoubleSafe(txtTienThoiLai.getText());

        String sqlDonHang = "INSERT INTO don_hang ("
        + "ten_khach_hang, sdt, dia_chi, ten_don_hang, ma_hang, "
        + "tong_don_gia, giam_gia, thue_phan_tram, thanh_tien, tam_thu, tien_khach_dua, tien_thoi_lai"
        + ") OUTPUT INSERTED.id VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";


        String sqlChiTiet = "INSERT INTO chi_tiet_hang_hoa ("
                + "don_hang_id, ma_hang, ten_don_hang, so_luong, don_gia, "
                + "ten_khach_hang, sdt, ngay_thue, ngay_tra"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int donHangId = -1;
            try (PreparedStatement psDon = conn.prepareStatement(sqlDonHang)) {
                psDon.setString(1, tenKhach);
                psDon.setString(2, sdt);
                psDon.setString(3, diaChi);
                psDon.setString(4, tenDonHang); 
                psDon.setString(5, maHang);
                psDon.setDouble(6, tongDonGia);
                psDon.setDouble(7, giamGia);
                psDon.setInt(8, thuePhanTram);
                psDon.setDouble(9, thanhTien);
                psDon.setDouble(10, tamThu);
                psDon.setDouble(11, tienKhachDua);
                psDon.setDouble(12, tienThoiLai);
                
                try (ResultSet rs = psDon.executeQuery()) {
                    if (rs.next()) {
                        donHangId = rs.getInt(1);
                    }
                }
            }

            if (donHangId <= 0) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Không lấy được mã đơn hàng vừa tạo!");
                return;
            }

            try (PreparedStatement psCT = conn.prepareStatement(sqlChiTiet)) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    Object maObj = model.getValueAt(i, 0);
                    if (maObj == null || maObj.toString().trim().isEmpty()) {
                        continue;
                    }

                    String maHangDong = maObj.toString().trim();

                    String tenDonHangDong = model.getValueAt(i, 1) != null
                            ? model.getValueAt(i, 1).toString().trim() : "";

                    int sl = model.getValueAt(i, 2) != null
                            ? parseIntSafe(model.getValueAt(i, 2).toString()) : 0;

                    double donGia = model.getValueAt(i, 3) != null
                            ? parseDoubleSafe(model.getValueAt(i, 3).toString()) : 0;

                    String tenKhachDong = model.getValueAt(i, 4) != null
                            ? model.getValueAt(i, 4).toString().trim() : tenKhach;

                    String sdtDong = model.getValueAt(i, 5) != null
                            ? model.getValueAt(i, 5).toString().trim() : sdt;

                    String ngayThueDong = model.getValueAt(i, 6) != null
                            ? model.getValueAt(i, 6).toString().trim() : "";

                    String ngayTraDong = model.getValueAt(i, 7) != null
                            ? model.getValueAt(i, 7).toString().trim() : "";
                    psCT.setInt(1, donHangId);
                    psCT.setString(2, maHang);
                    psCT.setString(3, tenDonHang);
                    psCT.setInt(4, sl);
                    psCT.setDouble(5, donGia);
                    psCT.setString(6, tenKhachDong);
                    psCT.setString(7, sdtDong);
                    psCT.setString(8, ngayThueDong);
                    psCT.setString(9, ngayTraDong);
                    psCT.addBatch();
                }
                psCT.executeBatch();
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Đã lưu thành công đơn hàng #" + donHangId + "!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi lưu SQL Server: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnLuu = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtTenKhachHang = new javax.swing.JTextField();
        txtSDT = new javax.swing.JTextField();
        txtDiaChi = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtTenDonHang = new javax.swing.JTextField();
        txtMaHang = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        txtMaSoHang = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        cmbGioThueHang = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        txtNgayThueHang = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        cmbGioTraHang = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        txtNgayTraHang = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        txtDonGiaHang = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        spnSoLuong = new javax.swing.JSpinner();
        btnThemDon = new javax.swing.JButton();
        jLabel18 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHangHoa = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        txtTongDonGia = new javax.swing.JTextField();
        txtGiamGia = new javax.swing.JTextField();
        txtThanhTien = new javax.swing.JTextField();
        spnThue = new javax.swing.JSpinner();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        txtTamThu = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        txtTienKhachDua = new javax.swing.JTextField();
        txtTienThoiLai = new javax.swing.JTextField();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnLuu.setText("Lưu");

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });

        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });

        jLabel1.setForeground(new java.awt.Color(0, 0, 204));
        jLabel1.setText("Thông tin khách hàng");

        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel2.setText("Tên khách hàng");

        jLabel3.setText("SĐT");

        jLabel4.setText("Địa chỉ");

        txtDiaChi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDiaChiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtDiaChi, javax.swing.GroupLayout.DEFAULT_SIZE, 273, Short.MAX_VALUE)
                    .addComponent(txtSDT)
                    .addComponent(txtTenKhachHang))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTenKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtSDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel6.setText("Tên đơn hàng");

        jLabel7.setText("Mã hàng");

        txtMaHang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaHangActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtMaHang, javax.swing.GroupLayout.DEFAULT_SIZE, 123, Short.MAX_VALUE)
                    .addComponent(txtTenDonHang))
                .addContainerGap(41, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtTenDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtMaHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        jLabel5.setForeground(new java.awt.Color(0, 0, 204));
        jLabel5.setText("Thông tin đơn hàng");

        jLabel8.setForeground(new java.awt.Color(0, 0, 204));
        jLabel8.setText("Thêm hàng");

        jPanel3.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel9.setText("Mã số hàng");

        jLabel10.setText("Ngày thuê");

        cmbGioThueHang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24" }));

        jLabel11.setText("giờ");

        jLabel12.setText("ngày");

        jLabel13.setText("Ngày trả");

        cmbGioTraHang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24" }));

        jLabel14.setText("giờ");

        jLabel15.setText("ngày");

        jLabel16.setText("Đơn giá");

        jLabel17.setText("Số lượng");

        btnThemDon.setText("Thêm đơn");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtMaSoHang, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(cmbGioTraHang, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel15))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(cmbGioThueHang, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(9, 9, 9)
                                .addComponent(jLabel12)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNgayThueHang)
                            .addComponent(txtNgayTraHang, javax.swing.GroupLayout.DEFAULT_SIZE, 89, Short.MAX_VALUE))))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addComponent(btnThemDon))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(19, 19, 19)
                                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jLabel17)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(spnSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtDonGiaHang, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtMaSoHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16)
                    .addComponent(txtDonGiaHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(cmbGioThueHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(txtNgayThueHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel17)
                    .addComponent(spnSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel13)
                        .addComponent(cmbGioTraHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel14)
                        .addComponent(txtNgayTraHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnThemDon))
                    .addComponent(jLabel15))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        jLabel18.setForeground(new java.awt.Color(0, 0, 204));
        jLabel18.setText("Tình trạng hàng hóa");

        tblHangHoa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã hàng", "Tên đơn hàng", "SL", "Đơn giá", "Tên khách hàng", "SĐT", "Ngày thuê", "Ngày trả"
            }
        ));
        tblHangHoa.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        jScrollPane1.setViewportView(tblHangHoa);

        jPanel4.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel19.setText("Đơn giá");

        jLabel20.setText("Giảm giá");

        jLabel21.setText("Thuế");

        jLabel22.setText("Thành tiền");

        jLabel23.setText("VNĐ");

        jLabel24.setText("VNĐ");

        jLabel25.setText("%");

        jLabel26.setText("VNĐ");

        jLabel27.setText("Tạm thu");

        jLabel28.setText("VNĐ");

        jLabel29.setText("Tiền Khách đưa");

        jLabel30.setText("Tiền thối lại");

        jLabel31.setText("VNĐ");

        jLabel32.setText("VNĐ");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, 52, Short.MAX_VALUE)
                                .addComponent(jLabel20)
                                .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTongDonGia, javax.swing.GroupLayout.DEFAULT_SIZE, 124, Short.MAX_VALUE)
                            .addComponent(txtGiamGia)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(spnThue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(txtThanhTien)
                            .addComponent(txtTamThu)))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel30, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTienKhachDua)
                            .addComponent(txtTienThoiLai))))
                .addGap(12, 12, 12)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(txtTongDonGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel23))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(txtGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel24))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel21)
                    .addComponent(spnThue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel25))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel22)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtThanhTien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel26)))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel27)
                    .addComponent(txtTamThu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel28))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel29)
                    .addComponent(txtTienKhachDua, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel31))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel30)
                    .addComponent(txtTienThoiLai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel32))
                .addContainerGap(26, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(17, 17, 17)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel18)))
                                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(57, 57, 57))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 517, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)))
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addContainerGap()
                                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(btnLuu)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(btnXoa)))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createSequentialGroup()
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(btnSua))
                                .addGroup(layout.createSequentialGroup()
                                    .addGap(302, 302, 302)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(83, 83, 83))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLuu)
                    .addComponent(btnXoa)
                    .addComponent(btnSua))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 176, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
       suaHangTrongBang();
    }//GEN-LAST:event_btnSuaActionPerformed

    private void txtMaHangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaHangActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaHangActionPerformed

    private void txtDiaChiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDiaChiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDiaChiActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnXoaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ChiTietDonHangFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ChiTietDonHangFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ChiTietDonHangFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ChiTietDonHangFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ChiTietDonHangFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLuu;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThemDon;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cmbGioThueHang;
    private javax.swing.JComboBox<String> cmbGioTraHang;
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
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JSpinner spnSoLuong;
    private javax.swing.JSpinner spnThue;
    private javax.swing.JTable tblHangHoa;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtDonGiaHang;
    private javax.swing.JTextField txtGiamGia;
    private javax.swing.JTextField txtMaHang;
    private javax.swing.JTextField txtMaSoHang;
    private javax.swing.JTextField txtNgayThueHang;
    private javax.swing.JTextField txtNgayTraHang;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtTamThu;
    private javax.swing.JTextField txtTenDonHang;
    private javax.swing.JTextField txtTenKhachHang;
    private javax.swing.JTextField txtThanhTien;
    private javax.swing.JTextField txtTienKhachDua;
    private javax.swing.JTextField txtTienThoiLai;
    private javax.swing.JTextField txtTongDonGia;
    // End of variables declaration//GEN-END:variables
}
