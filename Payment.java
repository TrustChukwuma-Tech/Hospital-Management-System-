package model;

import java.math.BigDecimal;

public class Payment {
    private final String id, billId, method, date;
    private final BigDecimal amount;

    public Payment(String id, String billId, BigDecimal amount, String method, String date) {
        this.id = id;
        this.billId = billId;
        this.amount = amount;
        this.method = method;
        this.date = date;
    }

    public String getBillId() { return billId; }
    public BigDecimal getAmount() { return amount; }
    public String getDate() { return date; }

    public String toLine() { return String.join("|", id, billId, amount.toPlainString(), method, date); }

    public static Payment fromLine(String[] f) {
        return new Payment(f[0], f[1], new BigDecimal(f[2]), f[3], f[4]);
    }

    @Override
    public String toString() {
        return id + " | bill " + billId + " | " + amount.toPlainString() + " | " + method + " | " + date;
    }
}
