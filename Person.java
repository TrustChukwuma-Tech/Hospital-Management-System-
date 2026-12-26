package model;

/** Abstraction: common details shared by patients and staff. */
public abstract class Person {
    private final String personId;
    private String fullName;
    private String phoneNumber;

    protected Person(String personId, String fullName, String phoneNumber) {
        this.personId = personId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }

    public String getPersonId() { return personId; }
    public String getFullName() { return fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public abstract String displayDetails();
}
