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
            throw new IllegalArgumentException("Ticket reference number cannot be blank.");
        }
        if (event == null || participant == null) {
            throw new IllegalArgumentException("Both an event and a participant are required to create a registration.");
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
        if (status == RegistrationStatus.ATTENDED) {
            throw new IllegalStateException("Ticket '" + referenceNumber + "' is already marked as ATTENDED.");
        }
        if (status == RegistrationStatus.CANCELLED) {
            throw new IllegalStateException("Cannot mark ticket '" + referenceNumber + "' as attended because it was CANCELLED.");
        }
        status = RegistrationStatus.ATTENDED;
    }

    public void cancel() {
        if (status == RegistrationStatus.CANCELLED) {
            throw new IllegalStateException("Ticket '" + referenceNumber + "' is already CANCELLED.");
        }
        if (status == RegistrationStatus.ATTENDED) {
            throw new IllegalStateException("Cannot cancel ticket '" + referenceNumber + "' because attendance has already been recorded.");
        }
        status = RegistrationStatus.CANCELLED;
    }

    public String getFormattedDate() {
        return dateRegistered.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override
    public String toString() {
        return referenceNumber + " - " + participant.getName() + " [" + status + "]";
    }
}