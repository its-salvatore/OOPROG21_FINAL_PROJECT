import java.time.LocalDate;

public class Registration {
    private final String referenceNo;
    private final Event event;
    private final Participant participant;
    private RegistrationStatus status;
    private final LocalDate dateRegistered;

    public Registration(String referenceNo, Event event, Participant participant) {
        this.referenceNo = referenceNo;
        this.event = event;
        this.participant = participant;
        this.status = RegistrationStatus.REGISTERED;
        this.dateRegistered = LocalDate.now();
    }

    public String getReferenceNo() {
        return referenceNo;
    }
    public Event getEvent() {
        return event;
    }
    public Participant getParticipant() {
        return participant;
    }
    public RegistrationStatus getStatus() {
        return status;
    }
    public LocalDate getDateRegistered() {
        return dateRegistered;
    }

    public void markAttended() {
        if(status != RegistrationStatus.REGISTERED)
            throw new IllegalArgumentException("Only a registered ticket can be marked as attended (current: " + status + ").");
        status = RegistrationStatus.CANCELLED;
    }

    public boolean isActive() {
        return status != RegistrationStatus.CANCELLED;
    }
}
