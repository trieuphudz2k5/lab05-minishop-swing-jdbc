package vn.edu.eaut.lab5.model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class HoaDon {
    private int maHd;
    private Date ngayLap;
    private int maKh;
    private BigDecimal tongTien;
    private List<ChiTietHoaDon> chiTietList;

    public HoaDon() {}

    public HoaDon(int maHd, Date ngayLap, int maKh, BigDecimal tongTien) {
        this.maHd = maHd;
        this.ngayLap = ngayLap;
        this.maKh = maKh;
        this.tongTien = tongTien;
    }

    public int getMaHd() { return maHd; }
    public void setMaHd(int maHd) { this.maHd = maHd; }
    public Date getNgayLap() { return ngayLap; }
    public void setNgayLap(Date ngayLap) { this.ngayLap = ngayLap; }
    public int getMaKh() { return maKh; }
    public void setMaKh(int maKh) { this.maKh = maKh; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public List<ChiTietHoaDon> getChiTietList() { return chiTietList; }
    public void setChiTietList(List<ChiTietHoaDon> chiTietList) { this.chiTietList = chiTietList; }
}