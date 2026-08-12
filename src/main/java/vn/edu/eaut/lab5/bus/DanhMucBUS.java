package vn.edu.eaut.lab5.bus;

import java.util.List;
import vn.edu.eaut.lab5.dal.DanhMucDAL;
import vn.edu.eaut.lab5.model.DanhMuc;

public class DanhMucBUS {
    private DanhMucDAL danhMucDAL = new DanhMucDAL();

    public List<DanhMuc> getAll() throws Exception {
        return danhMucDAL.getAll();
    }

    // Thêm danh mục mới (Có kiểm tra tên rỗng và trùng lặp)
    public boolean addDanhMuc(DanhMuc dm) throws Exception {
        if (dm == null || dm.getTenDanhMuc() == null || dm.getTenDanhMuc().trim().isEmpty()) {
            throw new Exception("Tên danh mục không được để trống!");
        }
        if (danhMucDAL.existsByName(dm.getTenDanhMuc().trim())) {
            throw new Exception("Tên danh mục này đã tồn tại!");
        }
        return danhMucDAL.insert(dm);
    }

    // Cập nhật danh mục
    public boolean updateDanhMuc(DanhMuc dm) throws Exception {
        if (dm == null || dm.getTenDanhMuc() == null || dm.getTenDanhMuc().trim().isEmpty()) {
            throw new Exception("Tên danh mục không được để trống!");
        }
        return danhMucDAL.update(dm);
    }

    // Xóa danh mục (Ràng buộc: Không cho xóa nếu có sản phẩm thuộc danh mục)
    public boolean deleteDanhMuc(int id) throws Exception {
        if (danhMucDAL.hasProducts(id)) {
            throw new Exception("Không thể xóa danh mục này vì đang chứa sản phẩm!");
        }
        return danhMucDAL.delete(id);
    }
}