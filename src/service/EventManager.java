package service;

import model.DuplicateRegistrationException;
import model.Event;
import model.EventFullException;
import model.EventStatus;
import model.Participant;
import model.Registration;
import model.RegistrationStatus;

import java.time.LocalDate;
import java.util.ArrayList;

public class EventManager {
    private final ArrayList<Event> events = new ArrayList<>();
    private final ArrayList<Registration> registrations = new ArrayList<>();
    private int nextEventId = 1;
    private int nextReferenceNumber = 1001;

    public void addEvent(String name, LocalDate date, String venue, int capacity) {
        Event event = new Event(nextEventId++, name, date, venue, capacity);
        events.add(event);
    }

    public ArrayList<Event> getAllEvents() {
        return new ArrayList<>(events);
    }

    public Event getEvent(int eventId) {
        for (Event event : events) {
            if (event.getEventId() == eventId) {
                return event;
            }
        }
        return null;
    }

    public ArrayList<Event> searchEvents(String keyword) {
        ArrayList<Event> result = new ArrayList<>();
        String q = keyword == null ? "" : keyword.trim().toLowerCase();

        for (Event event : events) {
            if (q.isEmpty()
                    || event.getName().toLowerCase().contains(q)
                    || event.getVenue().toLowerCase().contains(q)) {
                result.add(event);
            }
        }
        return result;
    }

    public void updateEvent(int eventId, String name, LocalDate date, String venue, int capacity) {
        Event event = getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found!");
        }

        int registeredCount = getActiveRegistrationCount(eventId);
        if (capacity < registeredCount) {
            throw new IllegalArgumentException("Capacity cannot be lower than the current registrations!");
        }

        event.updateDetails(name, date, venue, capacity);
    }

    public void deleteEvent(int eventId) {
        Event event = getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found!");
        }

        for (Registration registration : registrations) {
            if (registration.getEvent().getEventId() == eventId) {
                throw new IllegalStateException("Cannot delete an event with registration history!");
            }
        }
        events.remove(event);
    }

    public void setEventStatus(int eventId, EventStatus status) {
        Event event = getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found!");
        }
        event.setStatus(status);
    }

    public String registerParticipant(int eventId, String name, String email, String contactNumber)
            throws EventFullException, DuplicateRegistrationException {

        Event event = getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found!");
        }

        if (!event.isOpen()) {
            throw new IllegalStateException("This event is not open for registration!");
        }

        Participant participant = new Participant(name, email, contactNumber);

        for (Registration registration : registrations) {
            if (registration.getEvent().getEventId() == eventId
                    && registration.getParticipant().getEmail().equalsIgnoreCase(participant.getEmail())
                    && registration.getStatus() != RegistrationStatus.CANCELLED) {
                throw new DuplicateRegistrationException("Participant is already registered for this event!");
            }
        }

        if (getActiveRegistrationCount(eventId) >= event.getCapacity()) {
            throw new EventFullException("This event has reached its maximum capacity!");
        }

        String reference = "TKT-" + nextReferenceNumber++;
        registrations.add(new Registration(reference, event, participant));
        return reference;
    }

    public ArrayList<Registration> getAllRegistrations() {
        return new ArrayList<>(registrations);
    }

    public ArrayList<Registration> searchRegistrations(String keyword) {
        ArrayList<Registration> result = new ArrayList<>();
        String q = keyword == null ? "" : keyword.trim().toLowerCase();

        for (Registration registration : registrations) {
            String name = registration.getParticipant().getName().toLowerCase();
            String email = registration.getParticipant().getEmail().toLowerCase();
            String reference = registration.getReferenceNumber().toLowerCase();

            if (q.isEmpty() || name.contains(q) || email.contains(q) || reference.contains(q)) {
                result.add(registration);
            }
        }
        return result;
    }

    public Registration findRegistration(String referenceNumber) {
        if (referenceNumber == null) {
            return null;
        }
        for (Registration registration : registrations) {
            if (registration.getReferenceNumber().equalsIgnoreCase(referenceNumber.trim())) {
                return registration;
            }
        }
        return null;
    }

    public void cancelRegistration(String referenceNumber) {
        Registration registration = findRegistration(referenceNumber);
        if (registration == null) {
            throw new IllegalArgumentException("Registration not found!");
        }
        registration.cancel();
    }

    public void markAttendance(String referenceNumber) {
        Registration registration = findRegistration(referenceNumber);
        if (registration == null) {
            throw new IllegalArgumentException("Registration not found!");
        }
        if (registration.getEvent().getStatus() == EventStatus.CANCELLED) {
            throw new IllegalStateException("Cannot record attendance for a cancelled event!");
        }
        registration.markAttended();
    }

    public int getActiveRegistrationCount(int eventId) {
        int count = 0;
        for (Registration registration : registrations) {
            if (registration.getEvent().getEventId() == eventId
                    && registration.getStatus() != RegistrationStatus.CANCELLED) {
                count++;
            }
        }
        return count;
    }

    public int getTotalEvents() {
        return events.size();
    }

    public int getTotalRegistrations() {
        return registrations.size();
    }

    public int getTotalActiveRegistrations() {
        int count = 0;
        for (Registration registration : registrations) {
            if (registration.getStatus() == RegistrationStatus.REGISTERED) {
                count++;
            }
        }
        return count;
    }

    public int getTotalAttendedRegistrations() {
        int count = 0;
        for (Registration registration : registrations) {
            if (registration.getStatus() == RegistrationStatus.ATTENDED) {
                count++;
            }
        }
        return count;
    }

    public int getTotalCancelledRegistrations() {
        int count = 0;
        for (Registration registration : registrations) {
            if (registration.getStatus() == RegistrationStatus.CANCELLED) {
                count++;
            }
        }
        return count;
    }

    public ArrayList<Registration> getRegistrationsForEvent(int eventId) {
        ArrayList<Registration> result = new ArrayList<>();
        for (Registration registration : registrations) {
            if (registration.getEvent().getEventId() == eventId) {
                result.add(registration);
            }
        }
        return result;
    }
}
