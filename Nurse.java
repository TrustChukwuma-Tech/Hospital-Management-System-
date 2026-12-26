package model;

import java.math.BigDecimal;

public class Nurse extends Staff {
    public Nurse(String id, String name, String phone, String department, BigDecimal salary) {
        super(id, name, phone, department, salary);
    }

    @Override // Polymorphism
    public String displayDetails() {
        return "Nurse " + super.displayDetails();
    }

    @Override
    public String toLine() {
        return String.join("|", getStaffId(), getFullName(), getPhoneNumber(), getDepartment(),
                getSalary().toPlainString());
    }

    public static Nurse fromLine(String[] f) {
        return new Nurse(f[0], f[1], f[2], f[3], new BigDecimal(f[4]));
    }
}
