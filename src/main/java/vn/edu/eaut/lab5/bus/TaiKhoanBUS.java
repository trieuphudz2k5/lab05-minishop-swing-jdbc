package vn.edu.eaut.lab5.bus;

import java.util.List;
import vn.edu.eaut.lab5.dal.TaiKhoanDAL;
import vn.edu.eaut.lab5.model.TaiKhoan;

public class TaiKhoanBUS {
    private TaiKhoanDAL taiKhoanDAL = new TaiKhoanDAL();

    public List<TaiKhoan> getAll() throws Exception {
        return taiKhoanDAL.getAll();
    }

    public TaiKhoan login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return null;
        }
        try {
            return taiKhoanDAL.checkLogin(username, password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Bổ sung phương thức lưu (thêm mới hoặc cập nhật)
    public boolean save(TaiKhoan tk) throws Exception {
        if (tk == null || tk.getTenDangNhap() == null || tk.getTenDangNhap().trim().isEmpty()) {
            return false;
        }
        return taiKhoanDAL.save(tk);
    }

    // Bổ sung phương thức xóa theo tên đăng nhập
    public boolean delete(String username) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return taiKhoanDAL.delete(username);
    }
}