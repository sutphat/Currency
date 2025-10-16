package model; // อยู่ในแพ็กเกจ model

public class CurrencyConverter { // คลาสสำหรับแปลงค่าเงินจากสกุลหนึ่งไปอีกสกุลหนึ่ง
    private CurrencyManager currencyManager; // ตัวจัดการข้อมูลสกุลเงิน

    // -------------------- Constructor --------------------
    public CurrencyConverter(CurrencyManager currencyManager) {
        this.currencyManager = currencyManager; // กำหนด currencyManager ให้กับคลาส
    }

    // -------------------- เมธอดแปลงค่าเงิน --------------------
    // แปลงจำนวนเงินจากสกุล fromCode ไปสกุล toCode
    public double convert(String fromCode, String toCode, double amount) {
        // ดึง Currency object ของสกุลเงินต้นทาง
        Currency from = currencyManager.getCurrency(fromCode);
        // ดึง Currency object ของสกุลเงินปลายทาง
        Currency to = currencyManager.getCurrency(toCode);

        // ตรวจสอบว่ามีสกุลเงินที่ระบุอยู่หรือไม่ ถ้าไม่มีให้โยน Exception
        if (from == null || to == null) 
            throw new IllegalArgumentException("Invalid currency code");

        // แปลงจำนวนเงินเป็นฐาน (base currency) ก่อน
        double amountInBase = amount * from.getRate();

        // แปลงจาก base currency เป็นสกุลปลายทางและคืนค่า
        return amountInBase / to.getRate();
    }
}
