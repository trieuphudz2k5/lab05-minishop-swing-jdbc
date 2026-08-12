package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.KhachHangBUS;
import vn.edu.eaut.lab5.model.KhachHang;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KhachHangPanel extends JPanel {
    private final KhachHangBUS bus = new KhachHangBUS();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtMa, txtTen, txtSdt, txtDiaChi, txtTimKiem;

    public KhachHangPanel() {
        setLayout(new BorderLayout());
        initForm();
        initTable();
        loadData();
    }

    private void initForm() {
        JPanel panelTop = new JPanel(new GridLayout(3, 4, 10, 10));
        panelTop.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));

        // Cho phép điền Mã KH
        txtMa = new JTextField();
        txtMa.setEditable(true);

        txtTen = new JTextField();
        txtSdt = new JTextField();
        txtDiaChi = new JTextField();
        txtTimKiem = new JTextField();

        panelTop.add(new JLabel("Mã KH:")); panelTop.add(txtMa);
        panelTop.add(new JLabel("Tên KH:")); panelTop.add(txtTen);
        panelTop.add(new JLabel("SĐT:")); panelTop.add(txtSdt);
        panelTop.add(new JLabel("Địa chỉ:")); panelTop.add(txtDiaChi);
        panelTop.add(new JLabel("Tìm kiếm:")); panelTop.add(txtTimKiem);

        JButton btnTim = new JButton("Tìm");
        btnTim.addActionListener(e -> searchData());
        panelTop.add(btnTim);

        JPanel panelButtons = new JPanel();
        JButton btnThem = new JButton("Thêm / Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");

        btnThem.addActionListener(e -> saveKhachHang());
        btnXoa.addActionListener(e -> deleteKhachHang());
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
            new String[]{"Mã KH", "Tên KH", "SĐT", "Địa chỉ"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho phép gõ trực tiếp lên các ô của JTable
            }
        };

        table = new JTable(tableModel);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < tableModel.getRowCount()) {
                    txtMa.setText(getValueAsString(tableModel.getValueAt(row, 0)));
                    txtTen.setText(getValueAsString(tableModel.getValueAt(row, 1)));
                    txtSdt.setText(getValueAsString(tableModel.getValueAt(row, 2)));
                    txtDiaChi.setText(getValueAsString(tableModel.getValueAt(row, 3)));
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        try {
            List<KhachHang> list = bus.findAll();
            fillTable(list);
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void fillTable(List<KhachHang> list) {
        tableModel.setRowCount(0);
        for (KhachHang kh : list) {
            tableModel.addRow(new Object[]{
                kh.getMaKh(),
                kh.getTenKh(),
                kh.getSdt(),
                kh.getDiaChi()
            });
        }
    }

    private void saveKhachHang() {
        try {
            int ma = txtMa.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtMa.getText().trim());
            String ten = txtTen.getText().trim();
            String sdt = txtSdt.getText().trim();
            String diaChi = txtDiaChi.getText().trim();

            if (ten.isEmpty()) {
                MessageUtil.showError(this, "Tên khách hàng không được để trống!");
                return;
            }

            KhachHang kh = new KhachHang(ma, ten, sdt, diaChi);
            if (bus.save(kh)) {
                MessageUtil.showInfo(this, "Lưu thông tin khách hàng thành công!");
                loadData();
                clearForm();
            }
        } catch (NumberFormatException e) {
            MessageUtil.showError(this, "Mã khách hàng phải là số!");
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi: " + e.getMessage());
        }
    }

    private void deleteKhachHang() {
        if (txtMa.getText().trim().isEmpty()) {
            MessageUtil.showError(this, "Vui lòng chọn khách hàng cần xóa!");
            return;
        }
        if (MessageUtil.showConfirm(this, "Bạn có muốn xóa khách hàng này?")) {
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
        txtSdt.setText("");
        txtDiaChi.setText("");
        txtTimKiem.setText("");
        table.clearSelection();
    }

    private String getValueAsString(Object obj) {
        return obj != null ? obj.toString() : "";
    }
}