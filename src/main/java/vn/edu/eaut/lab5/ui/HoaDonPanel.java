package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.HoaDonBUS;
import vn.edu.eaut.lab5.bus.KhachHangBUS;
import vn.edu.eaut.lab5.bus.SanPhamBUS;
import vn.edu.eaut.lab5.model.ChiTietHoaDon;
import vn.edu.eaut.lab5.model.KhachHang;
import vn.edu.eaut.lab5.model.SanPham;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class HoaDonPanel extends JPanel {
    private final KhachHangBUS khachHangBUS = new KhachHangBUS();
    private final SanPhamBUS sanPhamBUS = new SanPhamBUS();
    private final HoaDonBUS hoaDonBUS = new HoaDonBUS();

    private JComboBox<KhachHang> cboKhachHang;
    private JComboBox<SanPham> cboSanPham;
    private JTextField txtSoLuong;
    private JTextField txtTimKiem; // Thanh tìm kiếm sản phẩm nhanh
    private JLabel lblTongTien;
    private JTable tblChiTiet;
    private DefaultTableModel tableModel;

    private final List<ChiTietHoaDon> chiTietList = new ArrayList<>();
    private List<SanPham> fullSanPhamList = new ArrayList<>(); // Danh sách gốc phục vụ tìm kiếm

    public HoaDonPanel() {
        setLayout(new BorderLayout());
        initUI();
        reloadCombobox();
    }

    private void initUI() {
        JPanel panelTop = new JPanel(new GridLayout(4, 2, 10, 10));
        panelTop.setBorder(BorderFactory.createTitledBorder("Lập hóa đơn & Tìm kiếm"));

        cboKhachHang = new JComboBox<>();
        cboSanPham = new JComboBox<>();
        txtSoLuong = new JTextField("1");
        txtTimKiem = new JTextField();

        // Sự kiện gõ tìm kiếm lọc sản phẩm trong ComboBox
        txtTimKiem.addActionListener(e -> locSanPham(txtTimKiem.getText().trim()));

        JButton btnTimKiem = new JButton("Tìm sản phẩm");
        btnTimKiem.addActionListener(e -> locSanPham(txtTimKiem.getText().trim()));

        JPanel pnlTimKiem = new JPanel(new BorderLayout(5, 0));
        pnlTimKiem.add(txtTimKiem, BorderLayout.CENTER);
        pnlTimKiem.add(btnTimKiem, BorderLayout.EAST);

        panelTop.add(new JLabel("Chọn Khách hàng:")); panelTop.add(cboKhachHang);
        panelTop.add(new JLabel("Tìm/Lọc Sản phẩm:")); panelTop.add(pnlTimKiem);
        panelTop.add(new JLabel("Chọn Sản phẩm:")); panelTop.add(cboSanPham);
        panelTop.add(new JLabel("Số lượng bán:")); panelTop.add(txtSoLuong);

        JPanel panelAction = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnThemSP = new JButton("Thêm vào hóa đơn");
        JButton btnXoaSp = new JButton("Xóa sản phẩm");
        JButton btnLamMoiHD = new JButton("Làm mới");
        JButton btnLuuHD = new JButton("Lưu Hóa Đơn");
        
        lblTongTien = new JLabel("Tổng tiền: 0 VNĐ");
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 14));

        // Đăng ký sự kiện các nút
        btnThemSP.addActionListener(e -> addSanPham());
        
        // Sự kiện xóa sản phẩm đã chọn khỏi bảng tạm
        btnXoaSp.addActionListener(e -> {
            int selectedRow = tblChiTiet.getSelectedRow();
            if (selectedRow < 0) {
                MessageUtil.showError(this, "Vui lòng chọn sản phẩm cần xóa trong bảng!");
                return;
            }
            chiTietList.remove(selectedRow);
            updateTableAndTotal();
            MessageUtil.showInfo(this, "Đã xóa sản phẩm khỏi hóa đơn tạm!");
        });

        // Sự kiện làm mới form
        btnLamMoiHD.addActionListener(e -> {
            chiTietList.clear();
            updateTableAndTotal();
            txtSoLuong.setText("1");
            txtTimKiem.setText("");
            reloadCombobox();
        });

        btnLuuHD.addActionListener(e -> saveHoaDon());

        panelAction.add(btnThemSP);
        panelAction.add(btnXoaSp);
        panelAction.add(btnLamMoiHD);
        panelAction.add(btnLuuHD);
        panelAction.add(lblTongTien);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(panelTop, BorderLayout.CENTER);
        northPanel.add(panelAction, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblChiTiet = new JTable(tableModel);

        add(northPanel, BorderLayout.NORTH);
        add(new JScrollPane(tblChiTiet), BorderLayout.CENTER);
    }

    public void reloadCombobox() {
        try {
            cboKhachHang.removeAllItems();
            for (KhachHang kh : khachHangBUS.findAll()) {
                cboKhachHang.addItem(kh);
            }
            
            fullSanPhamList = sanPhamBUS.findAll();
            hienThiComBoSanPham(fullSanPhamList);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tải dữ liệu danh sách chọn: " + e.getMessage());
        }
    }

    private void hienThiComBoSanPham(List<SanPham> list) {
        cboSanPham.removeAllItems();
        for (SanPham sp : list) {
            cboSanPham.addItem(sp);
        }
    }

    private void locSanPham(String keyword) {
        if (keyword.isEmpty()) {
            hienThiComBoSanPham(fullSanPhamList);
            return;
        }
        List<SanPham> filteredList = new ArrayList<>();
        for (SanPham sp : fullSanPhamList) {
            if (sp.getTenSp().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(sp);
            }
        }
        hienThiComBoSanPham(filteredList);
    }

    private void addSanPham() {
        SanPham sp = (SanPham) cboSanPham.getSelectedItem();
        if (sp == null) {
            MessageUtil.showError(this, "Vui lòng chọn sản phẩm!");
            return;
        }

        try {
            int soLuong = Integer.parseInt(txtSoLuong.getText().trim());
            if (soLuong <= 0) {
                MessageUtil.showError(this, "Số lượng phải lớn hơn 0");
                return;
            }
            if (soLuong > sp.getSoLuong()) {
                MessageUtil.showError(this, "Số lượng trong kho không đủ (Hiện còn: " + sp.getSoLuong() + ")");
                return;
            }

            // Kiểm tra xem sản phẩm đã có trong danh sách tạm chưa, nếu có thì cộng dồn số lượng
            boolean exists = false;
            for (ChiTietHoaDon ct : chiTietList) {
                if (ct.getMaSp() == sp.getMaSp()) {
                    int tongMoi = ct.getSoLuong() + soLuong;
                    if (tongMoi > sp.getSoLuong()) {
                        MessageUtil.showError(this, "Tổng số lượng vượt quá tồn kho!");
                        return;
                    }
                    ct.setSoLuong(tongMoi);
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                ChiTietHoaDon ct = new ChiTietHoaDon(sp.getMaSp(), sp.getTenSp(), soLuong, sp.getDonGia());
                chiTietList.add(ct);
            }

            updateTableAndTotal();
        } catch (NumberFormatException e) {
            MessageUtil.showError(this, "Số lượng phải là số nguyên");
        }
    }

    private void updateTableAndTotal() {
        tableModel.setRowCount(0);
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon ct : chiTietList) {
            tableModel.addRow(new Object[]{ct.getMaSp(), ct.getTenSp(), ct.getSoLuong(), ct.getDonGia(), ct.getThanhTien()});
            tong = tong.add(ct.getThanhTien());
        }
        lblTongTien.setText("Tổng tiền: " + tong + " VNĐ");
    }

    private void saveHoaDon() {
        KhachHang kh = (KhachHang) cboKhachHang.getSelectedItem();
        if (kh == null) {
            MessageUtil.showError(this, "Vui lòng chọn khách hàng");
            return;
        }
        if (chiTietList.isEmpty()) {
            MessageUtil.showError(this, "Hóa đơn chưa có sản phẩm nào!");
            return;
        }

        try {
            int maHd = hoaDonBUS.taoHoaDon(kh.getMaKh(), chiTietList);
            MessageUtil.showInfo(this, "Tạo thành công hóa đơn mã: " + maHd);
            chiTietList.clear();
            updateTableAndTotal();
            reloadCombobox();
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi lưu hóa đơn: " + e.getMessage());
        }
    }
}