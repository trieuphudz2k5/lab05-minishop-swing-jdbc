package vn.edu.eaut.lab5.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PaginationPanel extends JPanel {
    private int currentPage = 1;
    private final int pageSize = 10;
    private JButton btnFirst, btnPrev, btnNext, btnLast;
    private JLabel lblPageInfo;

    public PaginationPanel() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));

        btnFirst = new JButton("Đầu");
        btnPrev = new JButton("Trước");
        lblPageInfo = new JLabel("Trang 1");
        btnNext = new JButton("Sau");
        btnLast = new JButton("Cuối");

        add(btnFirst);
        add(btnPrev);
        add(lblPageInfo);
        add(btnNext);
        add(btnLast);
    }

    public void updatePageInfo(int currentPage, int totalPages) {
        this.currentPage = currentPage;
        lblPageInfo.setText("Trang " + currentPage + " / " + Math.max(1, totalPages));
        btnPrev.setEnabled(currentPage > 1);
        btnFirst.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);
        btnLast.setEnabled(currentPage < totalPages);
    }

    public int getCurrentPage() { return currentPage; }
    public int getPageSize() { return pageSize; }
}