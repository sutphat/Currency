package model;

import java.time.LocalDateTime;          // สำหรับเก็บวันที่และเวลา
import java.time.format.DateTimeFormatter; // สำหรับจัดรูปแบบวันที่เวลา

public class HistoryRecord { // คลาสเก็บข้อมูลการแลกเปลี่ยนเงินแต่ละครั้ง

    public String fromCurrency; // สกุลเงินต้นทาง
    private String toCurrency;  // สกุลเงินปลายทาง
    private double amount;      // จำนวนเงินต้นทาง
    private double result;      // จำนวนเงินหลังแลกเปลี่ยน
    public LocalDateTime timestamp; // เวลาที่ทำการแลกเปลี่ยน

    // -------------------- Constructor --------------------
    public HistoryRecord(String fromCurrency, String toCurrency, double amount, double result) {
        this.fromCurrency = fromCurrency; // กำหนดสกุลต้นทาง
        this.toCurrency = toCurrency;     // กำหนดสกุลปลายทาง
        this.amount = amount;             // กำหนดจำนวนเงินต้นทาง
        this.result = result;             // กำหนดจำนวนเงินหลังแลกเปลี่ยน
        this.timestamp = LocalDateTime.now(); // บันทึกเวลาปัจจุบัน
    }

    // -------------------- แปลงเป็น CSV --------------------
    public String toCSV() {
        // แปลงเป็นสตริงรูปแบบ CSV: from,to,amount,result,timestamp
        return String.format("%s,%s,%.2f,%.2f,%s", fromCurrency, toCurrency, amount, result, timestamp);
    }

    // -------------------- สร้าง HistoryRecord จาก CSV --------------------
    public static HistoryRecord fromCSV(String line) {
        String[] parts = line.split(","); // แยกข้อมูลโดยเครื่องหมาย comma
        if (parts.length != 5) return null; // ถ้าไม่ครบ 5 ช่อง คืนค่า null
        // สร้าง HistoryRecord โดยแปลงค่า amount และ result เป็น double
        HistoryRecord hr = new HistoryRecord(parts[0], parts[1], Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
        hr.timestamp = LocalDateTime.parse(parts[4]); // แปลง timestamp จากสตริงเป็น LocalDateTime
        return hr;
    }

    // -------------------- แสดงผล HistoryRecord แบบสวยงาม --------------------
    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // รูปแบบเวลา
        // แสดงผลตัวอย่าง: [2025-10-16 10:30:45] 100.00 USD → 3675.00 THB
        return String.format("[%s] %.2f %s → %.2f %s", timestamp.format(fmt), amount, fromCurrency, result, toCurrency);
    }
}
