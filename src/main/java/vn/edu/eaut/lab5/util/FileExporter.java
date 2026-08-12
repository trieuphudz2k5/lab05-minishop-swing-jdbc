package vn.edu.eaut.lab5.util;

import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class FileExporter {

    public static boolean exportTableToCSV(JTable table, String defaultFileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu file CSV");
        fileChooser.setSelectedFile(new File(defaultFileName + ".csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getAbsolutePath().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }

            try (OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(fileToSave), StandardCharsets.UTF_8);
                 BufferedWriter writer = new BufferedWriter(osw)) {

                // Ghi UTF-8 BOM để Excel hiển thị đúng tiếng Việt
                osw.write('\ufeff');

                TableModel model = table.getModel();
                int colCount = model.getColumnCount();
                int rowCount = model.getRowCount();

                // Ghi header
                for (int i = 0; i < colCount; i++) {
                    writer.write(model.getColumnName(i));
                    if (i < colCount - 1) writer.write(",");
                }
                writer.newLine();

                // Ghi các hàng dữ liệu
                for (int i = 0; i < rowCount; i++) {
                    for (int j = 0; j < colCount; j++) {
                        Object val = model.getValueAt(i, j);
                        String strVal = (val == null) ? "" : val.toString().replace(",", ";");
                        writer.write(strVal);
                        if (j < colCount - 1) writer.write(",");
                    }
                    writer.newLine();
                }

                writer.flush();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}