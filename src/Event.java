import java.time.LocalDate;

public class Event {
    private final String eventID;
    private String name;
    private LocalDate date;
    private String venue;
    private int capacity;
    private EventStatus status;

    public Event(String eventID, String name, LocalDate date, String vanue, int capacity) {
        if(eventID == null || eventID.trim().isEmpty())
            throw new IllegalArgumentException("Event ID is required!");
        this.eventID = eventID.trim().toUpperCase();
        setName(name);
        setDate(date);
        setCapacity(capacity);
        this.status = EventStatus.OPEN;
    }

    public String getEventID() {
        return eventID;
    }
    public String getName() {
        return name;
    }
    public String getDate() {
        return date;
    }
    public String getVenue() {
        return venue;
    }
    public int getCapacity() {
        return capacity;
    }
    public EventStatus getStatus() {
        return status;
    }

    public void setName(String name) {
        if(name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Event Name is required!");
        this.name = name;
    }
    public void setDate(LocalDate date) {
        if(date == null)
            throw new IllegalArgumentException("Date is required!");
        this.date = date;
    }
    public void setVenue(String venue) {
        if(venue == null || venue.trim().isEmpty())
            throw new IllegalArgumentException("Venue is required!");
        this.venue = venue.trim();
    }
    public void setCapacity(int capacity) {
        if(capacity < = 0)
            throw new IllegalArgumentException("Capacity must be above 0!");
        this.capacity = capacity;
    }
    public void setStatus(EventStatus status) {
        this.status = status;
    }
    public boolean isOpen() {
        return status = EventStatus.OPEN;
    }

    @Override
    public String toString() {
        return eventID + " - " + name;
    }

}
