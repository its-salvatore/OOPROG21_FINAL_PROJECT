package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Registration {
    private String referenceNumber;
    private Event event;
    private Participant participant;
    private LocalDateTime dateRegistered;
    private RegistrationStatus status;

    public Registration(String referenceNumber, Event event, Participant participant) {
        if (referenceNumber == null || referenceNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Reference number cannot be blank!");
        }
        if (event == null || participant == null) {
            throw new IllegalArgumentException("Event and participant cannot be null!");
        }

        this.referenceNumber = referenceNumber.trim();
        this.event = event;
        this.participant = participant;
        this.dateRegistered = LocalDateTime.now();
        this.status = RegistrationStatus.REGISTERED;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public Event getEvent() {
        return event;
    }

    public Participant getParticipant() {
        return participant;
    }

    public LocalDateTime getDateRegistered() {
        return dateRegistered;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public void markAttended() {
        if (status != RegistrationStatus.REGISTERED) {
            throw new IllegalStateException("Only registered participants can be marked as attended!");
        }
        status = RegistrationStatus.ATTENDED;
    }

    public void cancel() {
        if (status != RegistrationStatus.REGISTERED) {
            throw new IllegalStateException("Only active registrations can be cancelled!");
        }
        status = RegistrationStatus.CANCELLED;
    }

    public String getFormattedDate() {
        return dateRegistered.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override
    public String toString() {
        return referenceNumber + " - " + participant.getName() + " - " + status;
    }
}
