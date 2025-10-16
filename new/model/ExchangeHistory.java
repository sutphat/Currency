package model; // คลาสนี้อยู่ในแพ็กเกจ model

import java.io.*;     // สำหรับอ่าน/เขียนไฟล์
import java.util.*;   // สำหรับ List, ArrayList

public class ExchangeHistory { // คลาสสำหรับเก็บประวัติการแลกเปลี่ยนเงิน
    private List<HistoryRecord> records = new ArrayList<>(); 
    // เก็บรายการประวัติทั้งหมดในรูปแบบ List ของ HistoryRecord

    // -------------------- เพิ่มประวัติ --------------------
    public void addRecord(HistoryRecord record) { 
        records.add(record); // เพิ่ม record ใหม่ไปยัง list
    }

    // -------------------- ดึงประวัติทั้งหมด --------------------
    public List<HistoryRecord> getAllRecords() { 
        return records; // คืนค่า list ของประวัติทั้งหมด
    }

    // -------------------- บันทึกประวัติลงไฟล์ --------------------
    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) { 
            // ใช้ PrintWriter + FileWriter สำหรับเขียนไฟล์
            for (HistoryRecord r : records) writer.println(r.toCSV()); 
            // แปลงแต่ละ record เป็น CSV แล้วเขียนบรรทัดละ record
        } catch (IOException e) {
            e.printStackTrace(); // แสดงข้อผิดพลาดถ้าเขียนไฟล์ไม่สำเร็จ
        }
    }

    // -------------------- โหลดประวัติจากไฟล์ --------------------
    public void loadFromFile(String filename) {
        records.clear(); // เคลียร์ข้อมูลเก่าก่อน
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) { 
            String line;
            while ((line = reader.readLine()) != null) { // อ่านไฟล์ทีละบรรทัด
                HistoryRecord r = HistoryRecord.fromCSV(line); // แปลงบรรทัดเป็น HistoryRecord
                if (r != null) records.add(r); // ถ้าแปลงสำเร็จเพิ่มลง list
            }
        } catch (IOException ignored) {} // ถ้าเกิดข้อผิดพลาดไม่ต้องทำอะไร
    }
}
