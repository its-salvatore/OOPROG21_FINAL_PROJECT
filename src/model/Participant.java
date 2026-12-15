package model;

public class Participant extends Person {
    private String contactNumber;

    public Participant(String name, String email, String contactNumber) {
        super(name, email);
        setContactNumber(contactNumber);
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact number cannot be blank!");
        }
        this.contactNumber = contactNumber.trim();
    }

    @Override
    public String getRole() {
        return "Participant";
    }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
