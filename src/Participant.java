public class Participant extends Person {
    private String contactNo;

    public Participant(String name, String email, String contactNo) {
        super(name, email);
        setContactNo(contactNo);
    }

    public String getContactNo() {
        return contactNo;
    }
    public void setContactNo(String contactNo) {
        if(contactNo == null || !contactNo.trim().matches("[0-9+\\-]{7,15}"))
            throw new IllegalArgumentException("Contact no. must be 7-15 characters (digits, + or -).");
        this.contactNo = contactNo.trim();
    }

    @Override
    public String getRole() {
        return "Participant";
    }
}
