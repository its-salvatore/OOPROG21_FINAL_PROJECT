package model;

import java.time.LocalDate;

public class Event {
    private int eventId;
    private String name;
    private LocalDate date;
    private String venue;
    private int capacity;
    private EventStatus status;

    public Event(int eventId, String name, LocalDate date, String venue, int capacity) {
        this.eventId = eventId;
        setName(name);
        setDate(date);
        setVenue(venue);
        setCapacity(capacity);
        this.status = EventStatus.OPEN;
    }

    public int getEventId() {
        return eventId;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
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
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Event name cannot be blank. Please provide a descriptive event title.");
        }
        this.name = name.trim();
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Event date is required. Please enter a valid date in YYYY-MM-DD format.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Event date (" + date + ") cannot be in the past. Choose today (" + LocalDate.now() + ") or a future date."
            );
        }
        this.date = date;
    }

    public void setVenue(String venue) {
        if (venue == null || venue.trim().isEmpty()) {
            throw new IllegalArgumentException("Venue cannot be blank. Please specify where the event will take place.");
        }
        this.venue = venue.trim();
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Event capacity must be at least 1 (received: " + capacity + ")."
            );
        }
        this.capacity = capacity;
    }

    public void setStatus(EventStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Event status cannot be null.");
        }
        this.status = status;
    }

    public boolean isOpen() {
        return status == EventStatus.OPEN;
    }

    public void updateDetails(String name, LocalDate date, String venue, int capacity) {
        setName(name);
        setDate(date);
        setVenue(venue);
        setCapacity(capacity);
    }

    @Override
    public String toString() {
        return "#" + eventId + " - " + name + " (" + date + " @ " + venue + ")";
    }
}
