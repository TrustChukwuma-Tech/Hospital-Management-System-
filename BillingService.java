package service;

import dao.BillingFileDAO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import model.*;

public class BillingService {
    private final BillingFileDAO dao;
    private final PatientService patients;

    public BillingService(BillingFileDAO dao, PatientService patients) {
        this.dao = dao;
        this.patients = patients;
    }

    public Bill createBill(String patientId, String description, String amount) {
        Bill b = new Bill(dao.nextBillId(), patients.get(patientId).getPersonId(),
                Validator.text(description, "Description"), Validator.money(amount), LocalDate.now().toString());
        dao.add(b);
        return b;
    }

    public Bill getBill(String id) {
        return dao.bills().stream().filter(b -> b.getId().equalsIgnoreCase(id.trim())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Bill not found: " + id));
    }

    public BigDecimal outstanding(String billId) {
        Bill bill = getBill(billId);
        BigDecimal paid = total(dao.payments().stream().filter(p -> p.getBillId().equals(bill.getId())).toList());
        return bill.getAmount().subtract(paid);
    }

    public Payment pay(String billId, String amount, String method) {
        Bill bill = getBill(billId);
        BigDecimal value = Validator.money(amount);
        BigDecimal due = outstanding(bill.getId());
        if (value.compareTo(due) > 0) {
            throw new IllegalArgumentException("Payment is more than the outstanding balance of " + due.toPlainString());
        }
        Payment p = new Payment(dao.nextPaymentId(), bill.getId(), value,
                Validator.text(method, "Payment method"), LocalDate.now().toString());
        dao.add(p);
        return p;
    }

    public List<Bill> allBills() { return dao.bills(); }

    public List<Bill> billsFor(String patientId) {
        String pid = patients.get(patientId).getPersonId();
        return dao.bills().stream().filter(b -> b.getPatientId().equals(pid)).toList();
    }

    public List<Payment> paymentsFor(String patientId) {
        Set<String> ids = new HashSet<>();
        for (Bill b : billsFor(patientId)) ids.add(b.getId());
        return dao.payments().stream().filter(p -> ids.contains(p.getBillId())).toList();
    }

    public List<Payment> paymentsOn(String date) {
        String day = Validator.date(date).toString();
        return dao.payments().stream().filter(p -> p.getDate().equals(day)).toList();
    }

    public List<Payment> allPayments() { return dao.payments(); }

    public static BigDecimal total(List<Payment> payments) {
        return payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
