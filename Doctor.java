package model;

import java.math.BigDecimal;

public class Doctor extends Staff {
    private final String specialization;

    public Doctor(String id, String name, String phone, String department, BigDecimal salary, String specialization) {
        super(id, name, phone, department, salary);
        this.specialization = specialization;
    }

    public String getSpecialization() { return specialization; }

    @Override // Polymorphism
    public String displayDetails() {
        return "Dr. " + super.displayDetails() + " | " + specialization;
    }

    @Override
    public String toLine() {
        return String.join("|", getStaffId(), getFullName(), getPhoneNumber(), getDepartment(),
                getSalary().toPlainString(), specialization);
    }

    public static Doctor fromLine(String[] f) {
        return new Doctor(f[0], f[1], f[2], f[3], new BigDecimal(f[4]), f[5]);
    }
}
