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
            throw new IllegalArgumentException("Full name cannot be blank. Please enter the participant's name.");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email address cannot be blank. Please enter a valid email (e.g., name@example.com).");
        }
        String normalized = email.trim().toLowerCase();
        if (!normalized.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException(
                    "Invalid email address '" + email.trim() + "'. Please use a valid format like name@example.com."
            );
        }
        this.email = normalized;
    }

    public abstract String getRole();
}
