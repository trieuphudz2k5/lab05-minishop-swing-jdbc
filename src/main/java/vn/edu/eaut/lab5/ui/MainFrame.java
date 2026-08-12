package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.model.TaiKhoan;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private TaiKhoan taiKhoan;

    public MainFrame() {
        this(null);
    }

    public MainFrame(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;

        String vaiTro = (taiKhoan != null && taiKhoan.getVaiTro() != null) 
                        ? taiKhoan.getVaiTro().toUpperCase() : "ADMIN";
        String tenHienThi = (taiKhoan != null) ? taiKhoan.getHoTen() : "Quản trị viên";

        setTitle("Hệ thống quản lý bán hàng MiniShop - [" + tenHienThi + " | " + vaiTro + "]");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Thanh Header hiển thị thông tin người dùng & nút Đăng xuất
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JLabel lblUser = new JLabel("Xin chào: " + tenHienThi + " (" + vaiTro + ")");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 13));

        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true); 
        });

        topBar.add(lblUser, BorderLayout.WEST);
        topBar.add(btnDangXuat, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Khởi tạo các Panel chức năng
        JTabbedPane tabbedPane = new JTabbedPane();

        SanPhamPanel sanPhamPanel = new SanPhamPanel();
        DanhMucPanel danhMucPanel = new DanhMucPanel(); 
        KhachHangPanel khachHangPanel = new KhachHangPanel();
        HoaDonPanel hoaDonPanel = new HoaDonPanel();
        ThongKePanel thongKePanel = new ThongKePanel();
        TaiKhoanPanel taiKhoanPanel = new TaiKhoanPanel();

        // Phân quyền hiển thị Tab theo vai trò
        switch (vaiTro) {
            case "ADMIN":
                tabbedPane.addTab("Sản phẩm", sanPhamPanel);
                tabbedPane.addTab("Danh mục", danhMucPanel);
                tabbedPane.addTab("Khách hàng", khachHangPanel);
                tabbedPane.addTab("Hóa đơn", hoaDonPanel);
                tabbedPane.addTab("Thống kê", thongKePanel);
                tabbedPane.addTab("Tài khoản", taiKhoanPanel);
                break;

            case "NHANVIEN":
                tabbedPane.addTab("Sản phẩm", sanPhamPanel);
                tabbedPane.addTab("Danh mục", danhMucPanel);
                tabbedPane.addTab("Khách hàng", khachHangPanel);
                tabbedPane.addTab("Hóa đơn", hoaDonPanel);
                break;

            case "KETOAN":
                tabbedPane.addTab("Hóa đơn", hoaDonPanel);
                tabbedPane.addTab("Thống kê", thongKePanel);
                break;

            default:
                tabbedPane.addTab("Sản phẩm", sanPhamPanel);
                tabbedPane.addTab("Danh mục", danhMucPanel);
                tabbedPane.addTab("Khách hàng", khachHangPanel);
                tabbedPane.addTab("Hóa đơn", hoaDonPanel);
                tabbedPane.addTab("Thống kê", thongKePanel);
                tabbedPane.addTab("Tài khoản", taiKhoanPanel);
                break;
        }

        // Xử lý sự kiện làm mới dữ liệu khi chuyển Tab
        tabbedPane.addChangeListener(e -> {
            Component selectedComponent = tabbedPane.getSelectedComponent();
            if (selectedComponent == sanPhamPanel) {
                sanPhamPanel.loadData();
            } else if (selectedComponent == danhMucPanel) {
                danhMucPanel.loadData(); 
            } else if (selectedComponent == khachHangPanel) {
                khachHangPanel.loadData();
            } else if (selectedComponent == hoaDonPanel) {
                hoaDonPanel.reloadCombobox();
            } else if (selectedComponent == taiKhoanPanel) {
                taiKhoanPanel.loadData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }
}