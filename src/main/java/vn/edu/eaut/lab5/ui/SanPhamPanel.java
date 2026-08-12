package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.SanPhamBUS;
import vn.edu.eaut.lab5.model.SanPham;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;

public class SanPhamPanel extends JPanel {
    private final SanPhamBUS bus = new SanPhamBUS();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtMa, txtTen, txtDonGia, txtSoLuong, txtTimKiem;

    public SanPhamPanel() {
        setLayout(new BorderLayout());
        initForm();
        initTable();
        loadData();
    }

    private void initForm() {
        JPanel panelTop = new JPanel(new GridLayout(3, 4, 10, 10));
        panelTop.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));

        // Cho phép chỉnh sửa ô nhập mã (nếu CSDL không dùng AUTO_INCREMENT)
        // Hoặc giữ nguyên setEditable(true) nếu người dùng muốn tự điền
        txtMa = new JTextField(); 
        txtMa.setEditable(true);

        txtTen = new JTextField();
        txtDonGia = new JTextField();
        txtSoLuong = new JTextField();
        txtTimKiem = new JTextField();

        panelTop.add(new JLabel("Mã SP:")); panelTop.add(txtMa);
        panelTop.add(new JLabel("Tên SP:")); panelTop.add(txtTen);
        panelTop.add(new JLabel("Đơn giá:")); panelTop.add(txtDonGia);
        panelTop.add(new JLabel("Số lượng:")); panelTop.add(txtSoLuong);
        panelTop.add(new JLabel("Tìm kiếm:")); panelTop.add(txtTimKiem);

        JButton btnTim = new JButton("Tìm");
        btnTim.addActionListener(e -> searchData());
        panelTop.add(btnTim);

        JPanel panelButtons = new JPanel();
        JButton btnThem = new JButton("Thêm / Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");

        btnThem.addActionListener(e -> saveSanPham());
        btnXoa.addActionListener(e -> deleteSanPham());
        btnLamMoi.addActionListener(e -> clearForm());

        panelButtons.add(btnThem);
        panelButtons.add(btnXoa);
        panelButtons.add(btnLamMoi);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(panelTop, BorderLayout.CENTER);
        northPanel.add(panelButtons, BorderLayout.SOUTH);

        add(northPanel, BorderLayout.NORTH);
    }

    private void initTable() {
        tableModel = new DefaultTableModel(
            new String[]{"Mã SP", "Tên sản phẩm", "Đơn giá", "Số lượng"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho phép chỉnh sửa trực tiếp trên ô của bảng
            }
        };

        table = new JTable(tableModel);
        
        // Sự kiện khi click chọn dòng trong bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < tableModel.getRowCount()) {
                    txtMa.setText(getValueAsString(tableModel.getValueAt(row, 0)));
                    txtTen.setText(getValueAsString(tableModel.getValueAt(row, 1)));
                    txtDonGia.setText(getValueAsString(tableModel.getValueAt(row, 2)));
                    txtSoLuong.setText(getValueAsString(tableModel.getValueAt(row, 3)));
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        try {
            List<SanPham> list = bus.findAll();
            fillTable(list);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void fillTable(List<SanPham> list) {
        tableModel.setRowCount(0);
        DecimalFormat df = new DecimalFormat("#,##0.##"); // Định dạng hiển thị số tiền sạch đẹp

        for (SanPham sp : list) {
            tableModel.addRow(new Object[]{
                sp.getMaSp(), 
                sp.getTenSp(), 
                sp.getDonGia() != null ? df.format(sp.getDonGia()) : "0", 
                sp.getSoLuong()
            });
        }
    }

    private void saveSanPham() {
        try {
            int ma = txtMa.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtMa.getText().trim());
            String ten = txtTen.getText().trim();
            
            // Xóa dấu phẩy phân cách ngàn nếu có
            String donGiaStr = txtDonGia.getText().trim().replace(",", "").replace(".", "");
            BigDecimal donGia = new BigDecimal(donGiaStr);
            int soLuong = Integer.parseInt(txtSoLuong.getText().trim());

            SanPham sp = new SanPham(ma, ten, donGia, soLuong);
            if (bus.save(sp)) {
                MessageUtil.showInfo(this, "Lưu sản phẩm thành công!");
                loadData();
                clearForm();
            }
        } catch (NumberFormatException e) {
            MessageUtil.showError(this, "Đơn giá hoặc số lượng không hợp lệ!");
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi: " + e.getMessage());
        }
    }

    private void deleteSanPham() {
        if (txtMa.getText().trim().isEmpty()) {
            MessageUtil.showError(this, "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }
        if (MessageUtil.showConfirm(this, "Bạn có muốn xóa sản phẩm này?")) {
            try {
                int ma = Integer.parseInt(txtMa.getText().trim());
                if (bus.delete(ma)) {
                    MessageUtil.showInfo(this, "Xóa thành công!");
                    loadData();
                    clearForm();
                }
            } catch (Exception e) {
                MessageUtil.showError(this, "Không thể xóa: " + e.getMessage());
            }
        }
    }

    private void searchData() {
        try {
            fillTable(bus.searchByName(txtTimKiem.getText().trim()));
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tìm kiếm: " + e.getMessage());
        }
    }

    private void clearForm() {
        txtMa.setText("");
        txtTen.setText("");
        txtDonGia.setText("");
        txtSoLuong.setText("");
        txtTimKiem.setText("");
        table.clearSelection();
    }

    private String getValueAsString(Object obj) {
        return obj != null ? obj.toString() : "";
    }
}