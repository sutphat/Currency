package view;
// ประกาศแพ็กเกจ view

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.time.format.DateTimeFormatter;
// นำเข้าไลบรารีสำหรับ GUI, สี, การจัดการ list, และจัดรูปแบบวันที่

public class CurrencyHistoryChart extends JFrame {
    // คลาสหลักสำหรับหน้าต่างกราฟประวัติการแลกเปลี่ยนสกุลเงิน

    public CurrencyHistoryChart(UserGUI.ExchangeHistory history, String currencyCode) {
        // Constructor รับประวัติการแลกเปลี่ยน และรหัสสกุลเงิน
        setTitle("Currency History Chart - " + currencyCode); // ตั้งชื่อหน้าต่าง
        setSize(900, 500); // กำหนดขนาดหน้าต่าง
        setLocationRelativeTo(null); // ให้หน้าต่างอยู่ตรงกลางจอ
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // ปิดหน้าต่างนี้เฉพาะ ไม่ปิดโปรแกรมหลัก
        add(new CurrencyHistoryChartPanel(history, currencyCode)); 
        // เพิ่ม panel ที่วาดกราฟลงในหน้าต่าง
    }

    static class CurrencyHistoryChartPanel extends JPanel {
        // Panel สำหรับวาดกราฟประวัติ
        private List<UserGUI.HistoryRecord> records; // รายการประวัติที่เกี่ยวข้องกับสกุลเงิน
        private DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd HH:mm"); 
        // Formatter สำหรับแสดงเวลาในแกน X

        public CurrencyHistoryChartPanel(UserGUI.ExchangeHistory history, String code) {
            // Constructor รับประวัติและรหัสสกุลเงิน
            records = history.getAllRecords().stream()
                    .filter(r -> r.getFromCurrency().equals(code) || r.getToCurrency().equals(code))
                    // เลือกเฉพาะประวัติที่เกี่ยวข้องกับสกุลเงินที่เลือก
                    .toList();
            setPreferredSize(new Dimension(800, 450)); 
            // ขนาดที่แนะนำสำหรับ panel
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g; 
            // ใช้ Graphics2D สำหรับวาดเส้นและรูปร่าง
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); 
            // เปิดโหมด Anti-aliasing ให้เส้นนุ่ม

            int w = getWidth(), h = getHeight(), margin = 60; 
            // w = ความกว้าง, h = ความสูง, margin = ระยะขอบรอบกราฟ

            if (records.isEmpty()) {
                g2.drawString("No data for this currency", 50, 50);
                // ถ้าไม่มีข้อมูล ให้แสดงข้อความ
                return;
            }

            double min = records.stream().mapToDouble(UserGUI.HistoryRecord::getResult).min().orElse(0);
            double max = records.stream().mapToDouble(UserGUI.HistoryRecord::getResult).max().orElse(1);
            // หาค่าต่ำสุดและสูงสุดของผลลัพธ์เพื่อใช้ปรับสเกลแกน Y

            // ---------- Grid lines ----------
            g2.setColor(new Color(220, 220, 220)); 
            int grids = 5; // จำนวนเส้น grid
            for (int i = 0; i <= grids; i++) {
                int y = margin + i * (h - 2 * margin) / grids; // คำนวณตำแหน่ง Y ของ grid
                g2.drawLine(margin, y, w - margin, y); // วาดเส้น grid

                double val = max - i * (max - min) / grids; // ค่าตัวเลขบนแกน Y
                g2.setColor(Color.BLACK);
                g2.drawString(String.format("%.2f", val), 5, y + 5); // แสดงตัวเลขแกน Y
                g2.setColor(new Color(220, 220, 220)); 
            }

            // ---------- Axes ----------
            g2.setColor(Color.BLACK); g2.setStroke(new BasicStroke(2));
            g2.drawLine(margin, h - margin, w - margin, h - margin); // แกน X
            g2.drawLine(margin, margin, margin, h - margin); // แกน Y
            g2.drawString("Time", w / 2, h - 10); // ชื่อแกน X
            g2.drawString("Rate", 10, h / 2); // ชื่อแกน Y

            int n = records.size();
            int prevX = margin;
            int prevY = h - margin - (int) ((records.get(0).getResult() - min) / (max - min) * (h - 2 * margin));
            // ค่าเริ่มต้นสำหรับวาดเส้น

            double prevVal = records.get(0).getResult(); // ค่าผลลัพธ์ก่อนหน้า

            for (int i = 0; i < n; i++) {
                UserGUI.HistoryRecord r = records.get(i);
                double val = r.getResult(); 
                int x = margin + i * (w - 2 * margin) / (n - 1); 
                int y = h - margin - (int) ((val - min) / (max - min) * (h - 2 * margin)); 
                // คำนวณตำแหน่งจุด

                if (i > 0) {
                    Color lineColor = (val >= prevVal) ? Color.GREEN : Color.RED; 
                    // ถ้าค่ามากขึ้นเป็นสีเขียว น้อยลงเป็นสีแดง
                    g2.setColor(lineColor);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawLine(prevX, prevY, x, y); // วาดเส้นเชื่อมจุด
                }

                g2.setColor(new Color(30, 144, 255)); // สีจุด
                g2.fillOval(x - 5, y - 5, 10, 10); // วาดจุด
                g2.setColor(Color.BLACK);
                g2.drawString(String.format("%.2f", val), x - 15, y - 10); 
                // แสดงค่าตรงจุด

                if (i % Math.max(1, n / 8) == 0)
                    g2.drawString(r.getTimestamp().format(fmt), x - 25, h - margin + 20); 
                    // แสดงเวลาบนแกน X ทุก n/8 จุด

                prevX = x; prevY = y; prevVal = val; 
                // อัพเดตค่าก่อนหน้า
            }
        }
    }
}
