package model;

public class Participant extends Person {
    private static final String CONTACT_REGEX = "^(\\d{11}|\\d{4}-\\d{3}-\\d{4})$";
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
            throw new IllegalArgumentException(
                    "Contact number is required. Enter 11 digits in either 09171234567 or 0917-123-4567 format."
            );
        }

        String trimmed = contactNumber.trim();
        if (!trimmed.matches(CONTACT_REGEX)) {
            throw new IllegalArgumentException(
                    "Invalid contact number '" + trimmed + "'. Please enter exactly 11 digits in xxxx-xxx-xxxx or xxxxxxxxxxx format."
            );
        }

        this.contactNumber = trimmed;
    }

    @Override
    public String getRole() {
        return "Participant";
    }

    @Override
    public String toString() {
        return name + " (" + email + " | " + contactNumber + ")";
    }
}
