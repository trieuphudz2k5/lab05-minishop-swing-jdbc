package vn.edu.eaut.lab5.dal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import vn.edu.eaut.lab5.config.DBHelper;
import vn.edu.eaut.lab5.model.TaiKhoan;

public class TaiKhoanDAL {

    public List<TaiKhoan> getAll() throws SQLException {
        List<TaiKhoan> list = new ArrayList<>();
        String sql = "SELECT * FROM taikhoan";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = 0;
                try { id = rs.getInt("id"); } catch (SQLException ignored) {}

                list.add(new TaiKhoan(
                    id,
                    rs.getString("ten_dang_nhap"),
                    rs.getString("mat_khau"),
                    rs.getString("ho_ten"),
                    rs.getString("vai_tro")
                ));
            }
        }
        return list;
    }

    public TaiKhoan checkLogin(String user, String pass) throws SQLException {
        String sql = "SELECT * FROM taikhoan WHERE ten_dang_nhap = ? AND mat_khau = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = 0;
                    try { id = rs.getInt("id"); } catch (SQLException ignored) {}

                    return new TaiKhoan(
                        id,
                        rs.getString("ten_dang_nhap"),
                        rs.getString("mat_khau"),
                        rs.getString("ho_ten"),
                        rs.getString("vai_tro")
                    );
                }
            }
        }
        return null;
    }

    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM taikhoan WHERE ten_dang_nhap = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean save(TaiKhoan tk) throws SQLException {
        if (tk == null || tk.getTenDangNhap() == null || tk.getTenDangNhap().trim().isEmpty()) {
            return false;
        }

        if (tk.getId() > 0 || existsByUsername(tk.getTenDangNhap())) {
            return update(tk);
        } else {
            return insert(tk);
        }
    }

    public boolean insert(TaiKhoan tk) throws SQLException {
        String sql = "INSERT INTO taikhoan (ten_dang_nhap, mat_khau, ho_ten, vai_tro) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getTenDangNhap());
            ps.setString(2, tk.getMatKhau());
            ps.setString(3, tk.getHoTen());
            ps.setString(4, tk.getVaiTro());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(TaiKhoan tk) throws SQLException {
        boolean hasNewPassword = tk.getMatKhau() != null && !tk.getMatKhau().trim().isEmpty();
        
        StringBuilder sql = new StringBuilder("UPDATE taikhoan SET ho_ten = ?, vai_tro = ?");
        if (hasNewPassword) {
            sql.append(", mat_khau = ?");
        }
        
        if (tk.getId() > 0) {
            sql.append(" WHERE id = ?");
        } else {
            sql.append(" WHERE ten_dang_nhap = ?");
        }

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            int index = 1;
            ps.setString(index++, tk.getHoTen());
            ps.setString(index++, tk.getVaiTro());
            
            if (hasNewPassword) {
                ps.setString(index++, tk.getMatKhau());
            }
            
            if (tk.getId() > 0) {
                ps.setInt(index, tk.getId());
            } else {
                ps.setString(index, tk.getTenDangNhap());
            }

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String username) throws SQLException {
        String sql = "DELETE FROM taikhoan WHERE ten_dang_nhap = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        }
    }
}