package model; // ระบุว่าไฟล์นี้อยู่ในแพ็กเกจ model (ใช้จัดกลุ่มคลาสที่เกี่ยวข้องกับข้อมูล)

import java.io.*;     // ใช้สำหรับอ่าน/เขียนไฟล์ (FileReader, BufferedReader, etc.)
import java.util.*;   // ใช้สำหรับโครงสร้างข้อมูล เช่น Map, HashMap, Set, TreeSet

public class CurrencyManager { // คลาสสำหรับจัดการข้อมูลสกุลเงิน (โหลด, เก็บ, แปลง, บันทึก)
    
    private Map<String, Double> rates = new HashMap<>(); // เก็บข้อมูลเรทของสกุลเงิน เช่น {"USD": 36.75, "EUR": 39.80}
    private String filename; // ชื่อไฟล์ที่ใช้บันทึกและโหลดเรทค่าเงิน

    // -------------------- Constructor --------------------
    public CurrencyManager(String filename) {
        this.filename = filename; // เก็บชื่อไฟล์ไว้ในตัวแปร
        loadRatesFromFile();      // โหลดข้อมูลเรทจากไฟล์ทันทีเมื่อสร้างอ็อบเจ็กต์
    }

    // -------------------- โหลดเรทจากไฟล์ --------------------
    public void loadRatesFromFile() {
        rates.clear(); // เคลียร์ข้อมูลเดิมออกก่อนโหลดใหม่
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) { 
            // ใช้ try-with-resources เพื่อให้ไฟล์ปิดอัตโนมัติหลังใช้งาน
            String line;
            while ((line = br.readLine()) != null) { // อ่านทีละบรรทัดจนหมดไฟล์
                String[] parts = line.split(",");    // แยกข้อมูลโดยใช้เครื่องหมายจุลภาค (CSV)
                if (parts.length == 2) {             // ถ้ามีข้อมูลครบ 2 ช่อง (รหัส, เรท)
                    String currency = parts[0].trim();              // ตัดช่องว่างแล้วเก็บรหัสสกุลเงิน
                    double rate = Double.parseDouble(parts[1].trim()); // แปลงเรทจากข้อความเป็นตัวเลข
                    rates.put(currency, rate);                       // เก็บใน map
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading rates: " + e.getMessage()); // แจ้งข้อผิดพลาดหากโหลดไม่ได้
        }
    }

    // -------------------- เพิ่มหรือแก้ไขเรทของสกุลเงิน --------------------
    public void setRate(String currency, double rate) {
        rates.put(currency.toUpperCase(), rate); // บันทึกเรทโดยแปลงชื่อสกุลเงินให้เป็นตัวพิมพ์ใหญ่เสมอ
    }

    // -------------------- บันทึกเรททั้งหมดกลับไปที่ไฟล์ --------------------
    public void saveRatesToFile() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (Map.Entry<String, Double> entry : rates.entrySet()) { // วนทุกคู่ข้อมูลใน map
                bw.write(entry.getKey() + "," + entry.getValue());    // เขียนเป็น "รหัส,เรท"
                bw.newLine();                                         // ขึ้นบรรทัดใหม่
            }
        }
    }

    // -------------------- เมธอดแปลงค่าเงิน --------------------
    public double convert(String fromCurrency, String toCurrency, double amount) {
        fromCurrency = fromCurrency.toUpperCase(); // แปลงชื่อให้เป็นตัวพิมพ์ใหญ่
        toCurrency = toCurrency.toUpperCase();

        // ตรวจสอบว่ามีทั้งสกุลต้นทางและปลายทางอยู่ในข้อมูลหรือไม่
        if (!rates.containsKey(fromCurrency) || !rates.containsKey(toCurrency)) {
            throw new IllegalArgumentException("Unknown currency"); // ถ้าไม่พบให้โยนข้อผิดพลาด
        }

        double fromRate = rates.get(fromCurrency); // ดึงเรทของสกุลต้นทาง
        double toRate = rates.get(toCurrency);     // ดึงเรทของสกุลปลายทาง

        // แปลงค่าด้วยสูตร: amount * (เรทปลายทาง / เรทต้นทาง)
        return amount * (toRate / fromRate);
    }

    // -------------------- ดึงรายชื่อสกุลเงินทั้งหมด --------------------
    public Set<String> getCurrencies() {
        return new TreeSet<>(rates.keySet()); // คืนค่าชุดของรหัสสกุลเงินแบบเรียงลำดับ (TreeSet)
    }

    // -------------------- ดึงค่าเรทของสกุลเงิน --------------------
    public Double getRate(String currency) {
        return rates.get(currency.toUpperCase()); // คืนค่าเรทของสกุลเงินที่ระบุ
    }

    // -------------------- เมธอดนี้ยังไม่ได้ทำงาน (ต้องปรับปรุงทีหลัง) --------------------
    public Currency getCurrency(String fromCode) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCurrency'");
        // ตอนนี้ยังไม่มีการคืนค่า Currency จริง ๆ (ต้องเขียนเพิ่มในอนาคต)
    }
}
