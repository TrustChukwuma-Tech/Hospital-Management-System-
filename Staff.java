package model;

import java.math.BigDecimal;

/** Inheritance: Doctor and Nurse extend this class. */
public abstract class Staff extends Person {
    private final String department;
    private final BigDecimal salary;

    protected Staff(String id, String name, String phone, String department, BigDecimal salary) {
        super(id, name, phone);
        this.department = department;
        this.salary = salary;
    }

    public String getStaffId() { return getPersonId(); }
    public String getDepartment() { return department; }
    public BigDecimal getSalary() { return salary; }

    @Override
    public String displayDetails() {
        return getStaffId() + " | " + getFullName() + " | " + department + " | " + getPhoneNumber();
    }

    public abstract String toLine();
}
