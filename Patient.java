package model;

public class Patient extends Person {
    private final String gender;
    private final String dateOfBirth;
    private String address;

    public Patient(String id, String name, String gender, String dob, String phone, String address) {
        super(id, name, phone);
        this.gender = gender;
        this.dateOfBirth = dob;
        this.address = address;
    }

    public String getGender() { return gender; }
    public String getDateOfBirth() { return dateOfBirth; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String displayDetails() {
        return getPersonId() + " | " + getFullName() + " | " + gender + " | born " + dateOfBirth
                + " | " + getPhoneNumber() + " | " + address;
    }

    public String toLine() {
        return String.join("|", getPersonId(), getFullName(), gender, dateOfBirth, getPhoneNumber(), address);
    }

    public static Patient fromLine(String[] f) {
        return new Patient(f[0], f[1], f[2], f[3], f[4], f[5]);
    }
}
