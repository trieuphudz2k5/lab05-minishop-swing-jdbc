package vn.edu.eaut.lab5.dal;

import vn.edu.eaut.lab5.config.DBHelper;
import vn.edu.eaut.lab5.model.ChiTietHoaDon;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class HoaDonDAL {
    public int insertHoaDon(int maKh, List<ChiTietHoaDon> chiTietList) throws SQLException {
        String sqlHoaDon = "INSERT INTO hoa_don(ngay_lap, ma_kh, tong_tien) VALUES (?, ?, ?)";
        String sqlChiTiet = "INSERT INTO chi_tiet_hoa_don(ma_hd, ma_sp, so_luong, don_gia, thanh_tien) VALUES (?, ?, ?, ?, ?)";
        String sqlCapNhatKho = "UPDATE san_pham SET so_luong = so_luong - ? WHERE ma_sp = ?";

        Connection conn = null;
        try {
            conn = DBHelper.getConnection();
            conn.setAutoCommit(false);

            BigDecimal tongTien = tinhTongTien(chiTietList);
            int maHd;

            try (PreparedStatement ps = conn.prepareStatement(sqlHoaDon, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ps.setInt(2, maKh);
                ps.setBigDecimal(3, tongTien);
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        maHd = rs.getInt(1);
                    } else {
                        throw new SQLException("Khong lay duoc ma hoa don");
                    }
                }
            }

            try (PreparedStatement psCt = conn.prepareStatement(sqlChiTiet);
                 PreparedStatement psKho = conn.prepareStatement(sqlCapNhatKho)) {
                for (ChiTietHoaDon ct : chiTietList) {
                    psCt.setInt(1, maHd);
                    psCt.setInt(2, ct.getMaSp());
                    psCt.setInt(3, ct.getSoLuong());
                    psCt.setBigDecimal(4, ct.getDonGia());
                    psCt.setBigDecimal(5, ct.getThanhTien());
                    psCt.addBatch();

                    psKho.setInt(1, ct.getSoLuong());
                    psKho.setInt(2, ct.getMaSp());
                    psKho.addBatch();
                }
                psCt.executeBatch();
                psKho.executeBatch();
            }

            conn.commit();
            return maHd;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    private BigDecimal tinhTongTien(List<ChiTietHoaDon> list) {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon ct : list) {
            tong = tong.add(ct.getThanhTien());
        }
        return tong;
    }
}