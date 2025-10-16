package model; // ระบุว่าไฟล์นี้อยู่ในแพ็กเกจชื่อ model เพื่อจัดหมวดหมู่คลาสให้เป็นระเบียบ

public class Currency { // ประกาศคลาสชื่อ Currency (ใช้เก็บข้อมูลของสกุลเงิน)

    // -------------------- ตัวแปรสมาชิก (Fields) --------------------
    private String code; // รหัสสกุลเงิน เช่น USD, EUR, THB
    private String name; // ชื่อเต็มของสกุลเงิน เช่น United States Dollar
    private double rate; // อัตราแลกเปลี่ยนของสกุลเงิน

    // -------------------- Constructor --------------------
    // ใช้สำหรับสร้างวัตถุ (object) ของคลาส Currency พร้อมกำหนดค่าเริ่มต้น
    public Currency(String code, String name, double rate) {
        this.code = code; // กำหนดค่ารหัสสกุลเงินให้กับตัวแปรของคลาส
        this.name = name; // กำหนดชื่อสกุลเงิน
        this.rate = rate; // กำหนดอัตราแลกเปลี่ยน
    }

    // -------------------- Getter และ Setter ของ code --------------------
    public String getCode() { 
        return code; // ส่งค่ารหัสสกุลเงินกลับไป
    }

    public void setCode(String code) { 
        this.code = code; // เปลี่ยนค่ารหัสสกุลเงิน
    }

    // -------------------- Getter และ Setter ของ name --------------------
    public String getName() { 
        return name; // ส่งค่าชื่อสกุลเงินกลับไป
    }

    public void setName(String name) { 
        this.name = name; // เปลี่ยนค่าชื่อสกุลเงิน
    }

    // -------------------- Getter และ Setter ของ rate --------------------
    public double getRate() { 
        return rate; // ส่งค่าอัตราแลกเปลี่ยนกลับไป
    }

    public void setRate(double rate) { 
        this.rate = rate; // เปลี่ยนค่าอัตราแลกเปลี่ยน
    }

    // -------------------- เมธอดแสดงข้อความของวัตถุ --------------------
    @Override
    public String toString() {
        // คืนค่าข้อความแสดงข้อมูลสกุลเงิน เช่น "USD - United States Dollar : 36.75"
        return code + " - " + name + " : " + rate;
    }
}
