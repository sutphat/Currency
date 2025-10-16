package view;
// ประกาศแพ็กเกจ view

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.Map;
// นำเข้าไลบรารีสำหรับ GUI, สี, วาดกราฟิก 2D, และ Map

public class CurrencyChart extends JFrame {
    // คลาสหลักสำหรับหน้าต่างกราฟอัตราแลกเปลี่ยนปัจจุบัน

    public CurrencyChart(Map<String, UserGUI.Currency> data) {
        // Constructor รับ Map ของสกุลเงิน (key=รหัส, value=Currency object)
        setTitle("Currency Exchange Rate Chart"); // ตั้งชื่อหน้าต่าง
        setSize(900, 500); // ขนาดหน้าต่าง
        setLocationRelativeTo(null); // ให้หน้าต่างอยู่ตรงกลางจอ
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // ปิดหน้าต่างนี้เฉพาะ ไม่ปิดโปรแกรมหลัก
        add(new CurrencyChartPanel(data)); // เพิ่ม panel สำหรับวาดกราฟ
    }

    static class CurrencyChartPanel extends JPanel {
        // Panel สำหรับวาดกราฟแท่ง
        private Map<String, UserGUI.Currency> data; // ข้อมูลสกุลเงิน

        public CurrencyChartPanel(Map<String, UserGUI.Currency> data) {
            this.data = data; // เก็บข้อมูล
            setPreferredSize(new Dimension(800, 450)); // กำหนดขนาดที่แนะนำสำหรับ panel
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g); // ล้างพื้นที่เก่า
            int w = getWidth(), h = getHeight(), margin = 50; 
            // w=ความกว้าง, h=ความสูง, margin=ระยะขอบรอบกราฟ
            int n = data.size(); // จำนวนสกุลเงิน
            int barWidth = (w - 2 * margin) / n; // ความกว้างแต่ละแท่ง

            // หา min-max rate จริง
            double minRate = data.values().stream().mapToDouble(UserGUI.Currency::getRate).min().orElse(0);
            double maxRate = data.values().stream().mapToDouble(UserGUI.Currency::getRate).max().orElse(1);

            int x = margin; // ตำแหน่ง X เริ่มต้น
            Graphics2D g2d = (Graphics2D) g;
            g2d.setFont(new Font("Arial", Font.BOLD, 12)); // ฟอนต์สำหรับข้อความ

            for (UserGUI.Currency c : data.values()) {
                // คำนวณความสูงแท่ง
                int barH = (int) ((c.getRate() - minRate) / (maxRate - minRate) * (h - 2 * margin));
                
                // วาดแท่งสี
                g2d.setColor(new Color(70, 130, 180)); 
                g2d.fill(new Rectangle2D.Double(x, h - margin - barH, barWidth - 10, barH));
                
                // วาดกรอบแท่ง
                g2d.setColor(Color.BLACK);
                g2d.draw(new Rectangle2D.Double(x, h - margin - barH, barWidth - 10, barH));

                // แสดงชื่อสกุลเงินใต้แท่ง
                g2d.drawString(c.getCode(), x, h - margin + 15);
                // แสดงค่า rate บนแท่ง
                g2d.drawString(String.format("%.2f", c.getRate()), x, h - margin - barH - 5);

                x += barWidth; // เลื่อนไปแท่งถัดไป
            }

            // วาดแกน X และ Y
            g2d.drawLine(margin, h - margin, w - margin, h - margin); // แกน X
            g2d.drawLine(margin, margin, margin, h - margin); // แกน Y
            g2d.drawString("Currency", w / 2, h - 10); // ชื่อแกน X
            g2d.drawString("Rate", 10, h / 2); // ชื่อแกน Y
        }
    }
}
