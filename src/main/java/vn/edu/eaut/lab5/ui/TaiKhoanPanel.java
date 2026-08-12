package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.TaiKhoanBUS;
import vn.edu.eaut.lab5.model.TaiKhoan;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TaiKhoanPanel extends JPanel {
    private final TaiKhoanBUS bus = new TaiKhoanBUS();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtTenDangNhap, txtHoTen;
    private JPasswordField txtMatKhau;
    private JComboBox<String> cbVaiTro;

    public TaiKhoanPanel() {
        setLayout(new BorderLayout());
        initForm();
        initTable();
        loadData();
    }

    private void initForm() {
        JPanel panelTop = new JPanel(new GridLayout(3, 4, 10, 10));
        panelTop.setBorder(BorderFactory.createTitledBorder("Quản lý tài khoản"));

        txtId = new JTextField();
        txtId.setEditable(false); // ID tự tăng trong DB nên khóa không cho sửa tay
        txtTenDangNhap = new JTextField();
        txtMatKhau = new JPasswordField();
        txtHoTen = new JTextField();
        cbVaiTro = new JComboBox<>(new String[]{"ADMIN", "NHANVIEN", "KETOAN"});

        panelTop.add(new JLabel("ID:")); panelTop.add(txtId);
        panelTop.add(new JLabel("Tên đăng nhập:")); panelTop.add(txtTenDangNhap);
        panelTop.add(new JLabel("Mật khẩu:")); panelTop.add(txtMatKhau);
        panelTop.add(new JLabel("Họ tên:")); panelTop.add(txtHoTen);
        panelTop.add(new JLabel("Vai trò:")); panelTop.add(cbVaiTro);

        // --- CÁC NÚT BẤM CHỨC NĂNG ---
        JPanel panelButtons = new JPanel();
        JButton btnLuu = new JButton("Lưu tài khoản");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");

        btnLuu.addActionListener(e -> saveTaiKhoan());
        btnXoa.addActionListener(e -> deleteTaiKhoan());
        btnLamMoi.addActionListener(e -> clearForm());

        panelButtons.add(btnLuu);
        panelButtons.add(btnXoa);
        panelButtons.add(btnLamMoi);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(panelTop, BorderLayout.CENTER);
        northPanel.add(panelButtons, BorderLayout.SOUTH);

        add(northPanel, BorderLayout.NORTH);
    }

    private void initTable() {
        tableModel = new DefaultTableModel(new String[]{"ID", "Tên đăng nhập", "Họ tên", "Vai trò"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < tableModel.getRowCount()) {
                    txtId.setText(getValueAsString(tableModel.getValueAt(row, 0)));
                    txtTenDangNhap.setText(getValueAsString(tableModel.getValueAt(row, 1)));
                    txtHoTen.setText(getValueAsString(tableModel.getValueAt(row, 2)));
                    cbVaiTro.setSelectedItem(getValueAsString(tableModel.getValueAt(row, 3)));
                    txtMatKhau.setText(""); // Đổi mật khẩu thì gõ mới, không thì để trống
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        try {
            List<TaiKhoan> list = bus.getAll(); 
            tableModel.setRowCount(0);
            if (list != null) {
                for (TaiKhoan tk : list) {
                    tableModel.addRow(new Object[]{
                        tk.getId(),
                        tk.getTenDangNhap(),
                        tk.getHoTen(),
                        tk.getVaiTro()
                    });
                }
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tải dữ liệu tài khoản: " + e.getMessage());
        }
    }

    // --- XỬ LÝ LƯU (THÊM / SỬA) TÀI KHOẢN ---
    private void saveTaiKhoan() {
        try {
            int id = txtId.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtId.getText().trim());
            String tenDN = txtTenDangNhap.getText().trim();
            String matKhau = new String(txtMatKhau.getPassword()).trim();
            String hoTen = txtHoTen.getText().trim();
            String vaiTro = cbVaiTro.getSelectedItem().toString();

            if (tenDN.isEmpty() || hoTen.isEmpty()) {
                MessageUtil.showError(this, "Tên đăng nhập và họ tên không được để trống!");
                return;
            }

            // Khi thêm mới (id == 0), mật khẩu bắt buộc phải nhập
            if (id == 0 && matKhau.isEmpty()) {
                MessageUtil.showError(this, "Vui lòng nhập mật khẩu cho tài khoản mới!");
                return;
            }

            TaiKhoan tk = new TaiKhoan(id, tenDN, matKhau, hoTen, vaiTro);
            if (bus.save(tk)) {
                MessageUtil.showInfo(this, "Lưu tài khoản thành công!");
                loadData();
                clearForm();
            } else {
                MessageUtil.showError(this, "Lưu thất bại! Tên đăng nhập có thể đã bị trùng.");
            }
        } catch (NumberFormatException e) {
            MessageUtil.showError(this, "ID không hợp lệ!");
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi: " + e.getMessage());
        }
    }

    // --- XỬ LÝ XÓA TÀI KHOẢN ---
    private void deleteTaiKhoan() {
        String tenDN = txtTenDangNhap.getText().trim();
        if (tenDN.isEmpty()) {
            MessageUtil.showError(this, "Vui lòng chọn tài khoản cần xóa!");
            return;
        }

        if (MessageUtil.showConfirm(this, "Bạn có chắc chắn muốn xóa tài khoản: " + tenDN + "?")) {
            try {
                if (bus.delete(tenDN)) {
                    MessageUtil.showInfo(this, "Xóa tài khoản thành công!");
                    loadData();
                    clearForm();
                } else {
                    MessageUtil.showError(this, "Xóa không thành công!");
                }
            } catch (Exception e) {
                MessageUtil.showError(this, "Lỗi khi xóa: " + e.getMessage());
            }
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTenDangNhap.setText("");
        txtMatKhau.setText("");
        txtHoTen.setText("");
        cbVaiTro.setSelectedIndex(0);
        table.clearSelection();
    }

    private String getValueAsString(Object obj) {
        return obj != null ? obj.toString() : "";
    }
}