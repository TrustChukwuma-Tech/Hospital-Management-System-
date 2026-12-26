package model;

import java.math.BigDecimal;

public class Bill {
    private final String id, patientId, description, date;
    private final BigDecimal amount;

    public Bill(String id, String patientId, String description, BigDecimal amount, String date) {
        this.id = id;
        this.patientId = patientId;
        this.description = description;
        this.amount = amount;
        this.date = date;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public BigDecimal getAmount() { return amount; }

    public String toLine() { return String.join("|", id, patientId, description, amount.toPlainString(), date); }

    public static Bill fromLine(String[] f) {
        return new Bill(f[0], f[1], f[2], new BigDecimal(f[3]), f[4]);
    }

    @Override
    public String toString() {
        return id + " | " + patientId + " | " + description + " | " + amount.toPlainString() + " | " + date;
    }
}
