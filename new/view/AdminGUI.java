package view;

import javax.swing.*;       // สำหรับ GUI component เช่น JFrame, JButton
import javax.swing.table.*; // สำหรับ JTable, DefaultTableModel
import java.awt.*;          // สำหรับ Layout manager
import java.io.*;           // สำหรับอ่าน/เขียนไฟล์

public class AdminGUI extends JFrame { // GUI สำหรับผู้ดูแลระบบเพื่อจัดการอัตราแลกเปลี่ยน
    private JTable table;                 // ตารางแสดงข้อมูลสกุลเงินและเรท
    private DefaultTableModel tableModel; // Model ของตาราง ใช้เก็บข้อมูลและแก้ไข
    private String filename = "rates.csv";// ไฟล์ CSV สำหรับเก็บอัตราแลกเปลี่ยน

    // -------------------- Constructor --------------------
    public AdminGUI() {
        setTitle("Admin - Manage Exchange Rates"); // ชื่อหน้าต่าง
        setSize(400, 400);                          // ขนาดหน้าต่าง
        setLocationRelativeTo(null);                // ให้หน้าต่างแสดงตรงกลางหน้าจอ
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // ปิดหน้าต่างไม่ออกโปรแกรม

        // -------------------- สร้างตารางพร้อม Model --------------------
        tableModel = new DefaultTableModel(new Object[]{"Currency", "Rate"}, 0) {
            // กำหนดให้คอลัมน์ Rate แก้ไขได้ แต่คอลัมน์ Currency ไม่สามารถแก้ไขได้
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1; // แก้ไขได้เฉพาะคอลัมน์ Rate
            }
        };

        table = new JTable(tableModel);             // สร้าง JTable
        JScrollPane scrollPane = new JScrollPane(table); // เพิ่ม scroll ให้ตาราง

        // โหลดข้อมูลจากไฟล์ rates.csv
        loadRatesFromFile();

        // -------------------- ปุ่มบันทึก --------------------
        JButton saveButton = new JButton("Save Rates");
        saveButton.addActionListener(e -> {
            if (saveRatesToFile()) { // บันทึกไฟล์
                JOptionPane.showMessageDialog(this, "Saved successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Error saving file.");
            }
        });

        // -------------------- จัด Layout --------------------
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER); // ตารางอยู่ตรงกลาง
        add(saveButton, BorderLayout.SOUTH);   // ปุ่มอยู่ด้านล่าง
    }

    // -------------------- โหลดอัตราแลกเปลี่ยนจากไฟล์ --------------------
    private void loadRatesFromFile() {
        tableModel.setRowCount(0); // เคลียร์ข้อมูลเก่า
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(","); // แยกค่าโดย comma
                if (parts.length == 2) {
                    String currency = parts[0].trim(); // รหัสสกุลเงิน
                    String rate = parts[1].trim();     // เรท
                    tableModel.addRow(new Object[]{currency, rate}); // เพิ่มแถวในตาราง
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading rates file: " + e.getMessage());
        }
    }

    // -------------------- บันทึกอัตราแลกเปลี่ยนกลับไฟล์ --------------------
    private boolean saveRatesToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String currency = tableModel.getValueAt(i, 0).toString();
                String rateStr = tableModel.getValueAt(i, 1).toString();
                // ตรวจสอบว่า rate เป็นตัวเลข
                double rate = Double.parseDouble(rateStr);
                pw.println(currency + "," + rate); // เขียนลงไฟล์
            }
            return true; // บันทึกสำเร็จ
        } catch (IOException | NumberFormatException e) {
            return false; // ถ้าเกิดข้อผิดพลาด
        }
    }

    // -------------------- main สำหรับทดสอบ --------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdminGUI().setVisible(true); // เปิด GUI
        });
    }
}
