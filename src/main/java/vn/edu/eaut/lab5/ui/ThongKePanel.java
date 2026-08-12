package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.ThongKeBUS;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class ThongKePanel extends JPanel {
    private final ThongKeBUS bus = new ThongKeBUS();
    private JTextField txtTuNgay, txtDenNgay;
    private JLabel lblDoanhThu, lblHoaDonCaoNhat, lblSanPhamBanChay;

    public ThongKePanel() {
        setLayout(new GridLayout(4, 1, 10, 10));

        JPanel panelDoanhThu = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelDoanhThu.setBorder(BorderFactory.createTitledBorder("Thống kê doanh thu theo ngày"));

        txtTuNgay = new JTextField(LocalDate.now().minusDays(30).toString(), 10);
        txtDenNgay = new JTextField(LocalDate.now().toString(), 10);
        JButton btnThongKe = new JButton("Thống kê");
        lblDoanhThu = new JLabel("Doanh thu: 0 VNĐ");

        btnThongKe.addActionListener(e -> runThongKeWorker());

        panelDoanhThu.add(new JLabel("Từ ngày (YYYY-MM-DD):")); panelDoanhThu.add(txtTuNgay);
        panelDoanhThu.add(new JLabel("Đến ngày (YYYY-MM-DD):")); panelDoanhThu.add(txtDenNgay);
        panelDoanhThu.add(btnThongKe);
        panelDoanhThu.add(lblDoanhThu);

        JPanel panelHDCaoNhat = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelHDCaoNhat.setBorder(BorderFactory.createTitledBorder("Hóa đơn có giá trị cao nhất"));
        lblHoaDonCaoNhat = new JLabel("---");
        panelHDCaoNhat.add(lblHoaDonCaoNhat);

        JPanel panelSPBanChay = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSPBanChay.setBorder(BorderFactory.createTitledBorder("Sản phẩm bán chạy nhất"));
        lblSanPhamBanChay = new JLabel("---");
        panelSPBanChay.add(lblSanPhamBanChay);

        JButton btnTaiTatCa = new JButton("Tải thống kê nâng cao");
        btnTaiTatCa.addActionListener(e -> loadThongKeKhac());

        add(panelDoanhThu);
        add(panelHDCaoNhat);
        add(panelSPBanChay);
        add(btnTaiTatCa);
    }

    private void runThongKeWorker() {
        try {
            LocalDate tu = LocalDate.parse(txtTuNgay.getText().trim());
            LocalDate den = LocalDate.parse(txtDenNgay.getText().trim());
            new DoanhThuWorker(tu, den, bus, lblDoanhThu).execute();
        } catch (Exception e) {
            MessageUtil.showError(this, "Định dạng ngày không hợp lệ (YYYY-MM-DD)");
        }
    }

    private void loadThongKeKhac() {
        try {
            lblHoaDonCaoNhat.setText(bus.getHoaDonCaoNhat());
            lblSanPhamBanChay.setText(bus.getSanPhamBanChayNhat());
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tải thống kê: " + e.getMessage());
        }
    }
}