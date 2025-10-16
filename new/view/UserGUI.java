package view; 
// ประกาศแพ็กเกจ view ซึ่งใช้จัดกลุ่มไฟล์ Java ที่เกี่ยวข้องกับ GUI

import javax.swing.*; 
import java.awt.*; 
import java.awt.event.*; 
import java.util.List; 
// นำเข้าไลบรารีสำหรับ GUI, สี, event, และการจัดการ list

public class UserGUI { 
    // คลาสหลักสำหรับ GUI ของโปรแกรมแลกเปลี่ยนเงิน

    // ---------- Currency ---------- 
    static class Currency { 
        // คลาสย่อยเพื่อเก็บข้อมูลสกุลเงิน
        private String code; // รหัสสกุลเงิน เช่น USD, EUR
        private double rate; // อัตราแลกเปลี่ยนกับ THB
        public Currency(String code, double rate) { this.code=code; this.rate=rate; }
        // Constructor กำหนดค่า code และ rate
        public String getCode() { return code; } 
        // Getter สำหรับ code
        public double getRate() { return rate; } 
        // Getter สำหรับ rate
    }

    static class CurrencyManager { 
        // คลาสสำหรับจัดการสกุลเงินหลายตัว
        java.util.Map<String,Currency> currencies = new java.util.HashMap<>();
        // ใช้ HashMap เก็บสกุลเงิน (key=รหัส, value=Currency object)

        public void loadRatesFromFile(String filename) { 
            // อ่านอัตราแลกเปลี่ยนจากไฟล์ CSV
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(filename))) {
                String line;
                while ((line=br.readLine())!=null){
                    String[] parts=line.split(",");
                    if(parts.length==2){
                        String code=parts[0].trim();
                        double rate=Double.parseDouble(parts[1].trim());
                        currencies.put(code,new Currency(code,rate));
                    }
                }
            } catch(Exception e){ System.err.println("Error loading rates: "+e.getMessage()); }
        }

        public Currency getCurrency(String code){ return currencies.get(code); }
        // ดึง Currency object ตามรหัส
        public java.util.Collection<Currency> getAllCurrencies(){ return currencies.values(); }
        // ดึงค่า Currency ทั้งหมด
    }

    static class CurrencyConverter { 
        // คลาสสำหรับแปลงค่าเงิน
        private CurrencyManager manager; 
        public CurrencyConverter(CurrencyManager m){ this.manager=m; }

        public double convert(String fromCode,String toCode,double amount){ 
            // แปลงจากสกุลเงินหนึ่งไปอีกสกุล
            Currency from=manager.getCurrency(fromCode);
            Currency to=manager.getCurrency(toCode);
            if(from==null || to==null) throw new IllegalArgumentException("Invalid currency code");

            double thbAmount=amount*from.getRate(); 
            // แปลงเป็น THB ก่อน
            return thbAmount/to.getRate(); 
            // แปลงจาก THB ไปสกุลเป้าหมาย
        }
    }

    static class HistoryRecord { 
        // คลาสเก็บประวัติการแลกเปลี่ยน
        private String fromCurrency,toCurrency;
        private double amount,result;
        private java.time.LocalDateTime timestamp;

        public HistoryRecord(String from,String to,double amount,double result){
            this.fromCurrency=from; this.toCurrency=to;
            this.amount=amount; this.result=result;
            this.timestamp=java.time.LocalDateTime.now(); 
            // กำหนดเวลาปัจจุบัน
        }

        public String toCSV(){ 
            // แปลงข้อมูลเป็น CSV
            return String.format("%s,%s,%.2f,%.2f,%s",fromCurrency,toCurrency,amount,result,timestamp.toString());
        }

        public String getFromCurrency(){ return fromCurrency; }
        public String getToCurrency(){ return toCurrency; }
        public double getResult(){ return result; }
        public java.time.LocalDateTime getTimestamp(){ return timestamp; }

        public String toString(){ 
            // แสดงข้อความประวัติแบบสวย
            java.time.format.DateTimeFormatter fmt=java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return "["+timestamp.format(fmt)+"] "+String.format("%.2f %s → %.2f %s",amount,fromCurrency,result,toCurrency);
        }

        public static HistoryRecord fromCSV(String line){ 
            // อ่านจาก CSV กลับเป็น HistoryRecord
            String[] parts=line.split(",");
            if(parts.length!=5) return null;
            HistoryRecord r=new HistoryRecord(parts[0],parts[1],Double.parseDouble(parts[2]),Double.parseDouble(parts[3]));
            r.timestamp=java.time.LocalDateTime.parse(parts[4]);
            return r;
        }
    }

    static class ExchangeHistory { 
        // คลาสจัดเก็บประวัติหลายรายการ
        private java.util.List<HistoryRecord> records=new java.util.ArrayList<>();
        public void addRecord(HistoryRecord r){ records.add(r); }
        public java.util.List<HistoryRecord> getAllRecords(){ return records; }

        public void saveToFile(String filename){ 
            // บันทึกประวัติลงไฟล์ CSV
            try(java.io.BufferedWriter writer=new java.io.BufferedWriter(new java.io.FileWriter(filename))){
                for(HistoryRecord r:records){ writer.write(r.toCSV()); writer.newLine(); }
            }catch(Exception e){ System.err.println("Error saving history: "+e.getMessage()); }
        }

        public void loadFromFile(String filename){ 
            // โหลดประวัติจากไฟล์ CSV
            records.clear();
            try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.FileReader(filename))){
                String line;
                while((line=reader.readLine())!=null){
                    HistoryRecord r=HistoryRecord.fromCSV(line);
                    if(r!=null) records.add(r);
                }
            }catch(Exception e){ System.out.println("No existing history found."); }
        }
    }

    static class SplitColorPanel extends JPanel { 
        // JPanel ที่แบ่งสีซ้าย-ขวา
        private Color leftColor,rightColor;
        public SplitColorPanel(Color left,Color right){ this.leftColor=left; this.rightColor=right; setLayout(null); }
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            int w=getWidth(), h=getHeight(), lw=(int)(w*0.3); 
            // แบ่ง panel 30% สำหรับสีซ้าย
            g.setColor(leftColor); g.fillRect(0,0,lw,h);
            g.setColor(rightColor); g.fillRect(lw,0,w-lw,h);

            Graphics2D g2d=(Graphics2D)g;
            g2d.setColor(Color.BLACK); g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(lw,0,lw,h); // เส้นแบ่งสี
        }
    }

    // ---------------- Main GUI ----------------
    public static void main(String[] args){
        CurrencyManager manager=new CurrencyManager();
        manager.loadRatesFromFile("rates.csv"); 
        // โหลดอัตราแลกเปลี่ยนจากไฟล์ CSV

        CurrencyConverter converter=new CurrencyConverter(manager);
        ExchangeHistory history=new ExchangeHistory();
        history.loadFromFile("history.csv"); 
        // โหลดประวัติการแลกเปลี่ยน

        JFrame f=new JFrame("--- Exchange Money ---");
        f.setSize(620,430); f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); f.setLocationRelativeTo(null); 
        // สร้างหน้าต่าง GUI

        JPanel p=new SplitColorPanel((Color.PINK),new Color(153,204,255));
        p.setBounds(0,0,620,430); 
        // panel หลัก พร้อมสีซ้าย-ขวา

        JLabel l1=new JLabel("Currency Money");
        l1.setFont(new Font("Comic Sans MS",Font.BOLD,25));
        l1.setBounds(300,15,200,50); 
        // Label หัวข้อ

        JTextField af=new JTextField();
        af.setBounds(250,92,150,35);
        af.addKeyListener(new KeyAdapter(){ 
            public void keyTyped(KeyEvent e){
                if(!Character.isDigit(e.getKeyChar()) && e.getKeyChar()!='.') e.consume(); 
                // ใส่ได้เฉพาะตัวเลขและจุด
            }
        });

        String[] codes=manager.getAllCurrencies().stream().map(Currency::getCode).toArray(String[]::new);
        JComboBox<String> currency1=new JComboBox<>(codes); 
        currency1.setBounds(440,93,100,35);
        JComboBox<String> currency2=new JComboBox<>(codes); 
        currency2.setBounds(440,163,100,35);
        // Combobox เลือกสกุลเงิน

        JButton b1=new JButton("Convert"); 
        b1.setFont(new Font("Comic Sans MS",Font.BOLD,15)); 
        b1.setBounds(280,250,100,35);

        JLabel rl=new JLabel("Result"); 
        rl.setFont(new Font("Comic Sans MS",Font.BOLD,20)); 
        rl.setBounds(292,163,300,30);
        // ปุ่ม Convert และ Label แสดงผล

        JButton bClear = new JButton("Clear");
        bClear.setFont(new Font("Comic Sans MS", Font.BOLD, 15));
        bClear.setBounds(410, 250, 100, 35); // วางข้างปุ่ม Convert
        p.add(bClear); // เพิ่มปุ่มลง panel

        JLabel l4=new JLabel("History"); l4.setFont(new Font("Comic Sans MS",Font.BOLD,20)); l4.setBounds(60,15,200,50);
        JButton b2=new JButton("Show"); b2.setFont(new Font("Comic Sans MS",Font.BOLD,15)); b2.setBounds(54,65,85,30);
        // ปุ่มแสดงประวัติ

        JLabel l5=new JLabel("Exchange rate"); l5.setFont(new Font("Comic Sans MS",Font.BOLD,19)); l5.setBounds(30,130,200,50);
        JButton b3=new JButton("Show"); b3.setFont(new Font("Comic Sans MS",Font.BOLD,15)); b3.setBounds(54,180,85,30);
        // ปุ่มแสดงกราฟอัตราแลกเปลี่ยน

        JLabel l6=new JLabel("History Chart"); l6.setFont(new Font("Comic Sans MS",Font.BOLD,19)); l6.setBounds(30,250,200,50);
        JButton b4=new JButton("Show"); b4.setFont(new Font("Comic Sans MS",Font.BOLD,15)); b4.setBounds(54,300,85,30);
        // ปุ่มแสดงกราฟประวัติ

        // เพิ่ม component ลง panel
        p.add(l1); p.add(af); p.add(currency1); p.add(currency2); p.add(b1); p.add(rl);
        p.add(l4); p.add(b2); p.add(l5); p.add(b3); p.add(l6); p.add(b4);

        f.add(p); f.setLayout(null); f.setVisible(true);

        // ---------------- Actions ----------------
        b1.addActionListener(e->{
            String from=(String)currency1.getSelectedItem();
            String to=(String)currency2.getSelectedItem();
            String amountStr=af.getText();
            if(amountStr.isEmpty()){ JOptionPane.showMessageDialog(f,"Please enter an amount"); return; }
            try{
                double amount=Double.parseDouble(amountStr);
                if(amount<=0){ JOptionPane.showMessageDialog(f,"Amount must be positive"); return; }
                double result=converter.convert(from,to,amount);
                rl.setText(String.format("%.2f", result));

                HistoryRecord record=new HistoryRecord(from,to,amount,result);
                history.addRecord(record); history.saveToFile("history.csv");
            } catch(Exception ex){ JOptionPane.showMessageDialog(f,ex.getMessage()); }
        });
        bClear.addActionListener(e -> {
    af.setText("");       // ล้างช่องกรอกจำนวนเงิน
    rl.setText("");       // ล้าง Label แสดงผล
    currency1.setSelectedIndex(0); // รีเซ็ต ComboBox ตัวแรก
    currency2.setSelectedIndex(0); // รีเซ็ต ComboBox ตัวสอง
});
        // Action ของปุ่ม Convert

        b2.addActionListener(e->{
            List<HistoryRecord> records=history.getAllRecords();
            if(records.isEmpty()){ JOptionPane.showMessageDialog(f,"No history available"); return; }
            StringBuilder sb=new StringBuilder();
            for(HistoryRecord r:records) sb.append(r.toString()).append("\n");
            JTextArea ta=new JTextArea(sb.toString()); ta.setEditable(false);
            JScrollPane scroll=new JScrollPane(ta); scroll.setPreferredSize(new Dimension(400,300));
            JOptionPane.showMessageDialog(f,scroll,"Exchange History",JOptionPane.INFORMATION_MESSAGE);
        });
        // Action ของปุ่ม Show History

        b3.addActionListener(e->{
            new CurrencyChart(manager.currencies).setVisible(true);
        });
        // Action ของปุ่ม Show Exchange Rate Chart

        b4.addActionListener(e->{
            String code=(String)JOptionPane.showInputDialog(f,"Select currency:","Currency Selection",
                    JOptionPane.PLAIN_MESSAGE,null,codes,codes[0]);
            if(code!=null){
                new CurrencyHistoryChart(history,code).setVisible(true);
            }
        });
        // Action ของปุ่ม Show History Chart
    }
}
