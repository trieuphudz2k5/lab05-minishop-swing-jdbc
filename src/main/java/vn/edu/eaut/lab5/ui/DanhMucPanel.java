package vn.edu.eaut.lab5.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import vn.edu.eaut.lab5.bus.DanhMucBUS;
import vn.edu.eaut.lab5.model.DanhMuc;

public class DanhMucPanel extends JPanel {
    private JTextField txtId, txtTen;
    private JTable table;
    private DefaultTableModel tableModel;
    private DanhMucBUS danhMucBUS = new DanhMucBUS();

    public DanhMucPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form nhập liệu
        JPanel pnlForm = new JPanel(new GridLayout(2, 2, 8, 8));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin danh mục"));

        txtId = new JTextField();
        txtId.setEditable(false);
        txtTen = new JTextField();

        pnlForm.add(new JLabel(" ID:"));
        pnlForm.add(txtId);
        pnlForm.add(new JLabel(" Tên danh mục:"));
        pnlForm.add(txtTen);

        // Các nút chức năng tách riêng: Thêm, Sửa, Xóa, Làm mới
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");

        pnlBtns.add(btnThem);
        pnlBtns.add(btnSua);
        pnlBtns.add(btnXoa);
        pnlBtns.add(btnLamMoi);

        JPanel pnlTop = new JPanel(new BorderLayout(5, 5));
        pnlTop.add(pnlForm, BorderLayout.CENTER);
        pnlTop.add(pnlBtns, BorderLayout.SOUTH);

        // Bảng dữ liệu
        tableModel = new DefaultTableModel(new String[]{"ID", "Tên danh mục"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);

        add(pnlTop, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // Load dữ liệu ban đầu
        loadData();

        // Sự kiện click bảng để đưa dữ liệu lên form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtTen.setText(tableModel.getValueAt(row, 1).toString());
                }
            }
        });

        // Nút THÊM mới
        btnThem.addActionListener(e -> {
            try {
                String ten = txtTen.getText().trim();
                if (ten.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tên danh mục không được để trống!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                DanhMuc dm = new DanhMuc(ten);
                if (danhMucBUS.addDanhMuc(dm)) {
                    JOptionPane.showMessageDialog(this, "Thêm danh mục thành công!");
                    clearForm();
                    loadData();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Nút SỬA (Cập nhật)
        btnSua.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng chọn danh mục cần sửa từ bảng!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String ten = txtTen.getText().trim();
                if (ten.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tên danh mục không được để trống!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int id = Integer.parseInt(txtId.getText());
                DanhMuc dm = new DanhMuc(id, ten);
                if (danhMucBUS.updateDanhMuc(dm)) {
                    JOptionPane.showMessageDialog(this, "Cập nhật danh mục thành công!");
                    clearForm();
                    loadData();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Nút XÓA
        btnXoa.addActionListener(e -> {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn danh mục cần xóa từ bảng!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn xóa danh mục này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    int id = Integer.parseInt(txtId.getText());
                    if (danhMucBUS.deleteDanhMuc(id)) {
                        JOptionPane.showMessageDialog(this, "Xóa danh mục thành công!");
                        clearForm();
                        loadData();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Nút LÀM MỚI
        btnLamMoi.addActionListener(e -> clearForm());
    }

    public void loadData() {
        tableModel.setRowCount(0);
        try {
            List<DanhMuc> list = danhMucBUS.getAll();
            if (list != null) {
                for (DanhMuc dm : list) {
                    tableModel.addRow(new Object[]{dm.getId(), dm.getTenDanhMuc()});
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu danh mục: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTen.setText("");
        table.clearSelection();
    }
}