package dao;

import java.util.List;
import model.*;

public class BillingFileDAO {
    private final FileHandler files;

    public BillingFileDAO(FileHandler files) { this.files = files; }

    public List<Bill> bills() { return files.load("bills.txt", 5, Bill::fromLine); }
    public List<Payment> payments() { return files.load("payments.txt", 5, Payment::fromLine); }
    public String nextBillId() { return files.nextId("bills.txt", "BIL"); }
    public String nextPaymentId() { return files.nextId("payments.txt", "PAY"); }
    public void add(Bill b) { files.append("bills.txt", b.toLine()); }
    public void add(Payment p) { files.append("payments.txt", p.toLine()); }
}
