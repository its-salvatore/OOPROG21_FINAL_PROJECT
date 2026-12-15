package model;

public abstract class Person {
    protected String name;
    protected String email;

    public Person(String name, String email) {
        setName(name);
        setEmail(email);
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank!");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Provided email is invalid. Please enter a valid email address!");
        }
        this.email = email.trim().toLowerCase();
    }

    public abstract String getRole();
}
