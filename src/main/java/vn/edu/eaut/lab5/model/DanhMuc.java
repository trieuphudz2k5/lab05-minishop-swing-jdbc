package vn.edu.eaut.lab5.model;

public class DanhMuc {
    private int id;
    private String tenDanhMuc;

    public DanhMuc() {}

    // Constructor dùng khi thêm mới (DB tự sinh ID)
    public DanhMuc(String tenDanhMuc) {
        this.tenDanhMuc = tenDanhMuc;
    }

    // Constructor đầy đủ
    public DanhMuc(int id, String tenDanhMuc) {
        this.id = id;
        this.tenDanhMuc = tenDanhMuc;
    }

    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }

    public String getTenDanhMuc() { 
        return tenDanhMuc; 
    }
    
    public void setTenDanhMuc(String tenDanhMuc) { 
        this.tenDanhMuc = tenDanhMuc; 
    }

    // Giúp JComboBox hiển thị tên danh mục trực tiếp thay vì chuỗi hash code
    @Override
    public String toString() {
        return tenDanhMuc;
    }
}