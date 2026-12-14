import model.*;
import java.util.ArrayList;
import java.util.Comparator;

public class EventManager {
    private final ArrayList<Event> events = new ArrayList<>();
    private final ArrayList<Registration> registrations = new ArrayList<>();
    private int nextRegNumber = 1;

    public void addEvent(Event event) {
        if (findEvent(event.getEventId()) != null)
            throw new IllegalArgumentException("Event ID " + event.getEventId() + " already exists.");
        events.add(event);
    }

    public Event findEvent(String id) {
        for (Event e : events)
            if (e.getEventId().equalsIgnoreCase(id.trim())) return e;
        return null;
    }

    public void updateEvent(String id, String name, java.time.LocalDate date, String venue,
                            int capacity, EventStatus status) {
        Event e = findEvent(id);
        if (e == null) throw new IllegalArgumentException("Event not found.");
        if (capacity < countActive(e))
            throw new IllegalArgumentException("Capacity cannot be lower than the " + countActive(e)
                    + " active registration(s).");
        e.setName(name);
        e.setDate(date);
        e.setVenue(venue);
        e.setCapacity(capacity);
        e.setStatus(status);
    }

    public void deleteEvent(String id) {
        Event e = findEvent(id);
        if (e == null) throw new IllegalArgumentException("Event not found.");
        for (Registration r : registrations)
            if (r.getEvent() == e)
                throw new IllegalStateException("This event already has registrations. "
                        + "Set its status to CANCELLED instead of deleting it.");
        events.remove(e);
    }

    public ArrayList<Event> searchEvents(String keyword) {
        ArrayList<Event> result = new ArrayList<>();
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Event e : events) {
            if (k.isEmpty() || e.getEventId().toLowerCase().contains(k)
                    || e.getName().toLowerCase().contains(k) || e.getVenue().toLowerCase().contains(k))
                result.add(e);
        }
        result.sort(Comparator.comparing(Event::getDate));
        return result;
    }

    public Registration registerParticipant(Event event, Participant p)
            throws EventFullException, DuplicateRegistrationException {
        if (event == null) throw new IllegalArgumentException("Please select an event.");
        if (!event.isOpen())
            throw new IllegalStateException("Registration is closed (event is " + event.getStatus() + ").");
        for (Registration r : registrations)
            if (r.getEvent() == event && r.isActive() && r.getParticipant().getEmail().equals(p.getEmail()))
                throw new DuplicateRegistrationException(p.getEmail() + " is already registered for this event.");
        if (countActive(event) >= event.getCapacity())
            throw new EventFullException(event.getName() + " is already full (" + event.getCapacity() + " slots).");

        Registration reg = new Registration(String.format("REG-%04d", nextRegNumber++), event, p);
        registrations.add(reg);
        return reg;
    }

    public Registration findRegistration(String refNo) {
        for (Registration r : registrations)
            if (r.getReferenceNo().equalsIgnoreCase(refNo.trim())) return r;
        return null;
    }

    public void cancelRegistration(String refNo) {
        getOrThrow(refNo).cancel();
    }

    public void markAttendance(String refNo) {
        getOrThrow(refNo).markAttended();
    }

    private Registration getOrThrow(String refNo) {
        Registration r = findRegistration(refNo);
        if (r == null) throw new IllegalArgumentException("Reference number not found.");
        return r;
    }

    public int countActive(Event event) {
        int count = 0;
        for (Registration r : registrations)
            if (r.getEvent() == event && r.isActive()) count++;
        return count;
    }

    public int countByStatus(Event event, RegistrationStatus status) {
        int count = 0;
        for (Registration r : registrations)
            if (r.getEvent() == event && r.getStatus() == status) count++;
        return count;
    }

    public int getRemainingSlots(Event event) {
        return event.getCapacity() - countActive(event);
    }

    public ArrayList<Registration> getRegistrations(Event event, boolean attendedOnly) {
        ArrayList<Registration> list = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getEvent() != event) continue;
            if (attendedOnly && r.getStatus() != RegistrationStatus.ATTENDED) continue;
            list.add(r);
        }
        return list;
    }

    public String getSummary(Event e) {
        int attended = countByStatus(e, RegistrationStatus.ATTENDED);
        int active = countActive(e);
        StringBuilder sb = new StringBuilder();
        sb.append("EVENT SUMMARY\n=============\n");
        sb.append("Event      : ").append(e.getEventId()).append(" - ").append(e.getName()).append('\n');
        sb.append("Date/Venue : ").append(e.getDate()).append(" @ ").append(e.getVenue()).append('\n');
        sb.append("Status     : ").append(e.getStatus()).append('\n');
        sb.append("Capacity   : ").append(e.getCapacity()).append('\n');
        sb.append("Registered : ").append(countByStatus(e, RegistrationStatus.REGISTERED)).append('\n');
        sb.append("Attended   : ").append(attended).append('\n');
        sb.append("Cancelled  : ").append(countByStatus(e, RegistrationStatus.CANCELLED)).append('\n');
        sb.append("Slots left : ").append(getRemainingSlots(e)).append('\n');
        double rate = active == 0 ? 0 : attended * 100.0 / active;
        sb.append(String.format("Attendance : %.1f%% of active registrations%n", rate));
        return sb.toString();
    }

    public String getOverallReport() {
        StringBuilder sb = new StringBuilder("ALL EVENTS\n==========\n");
        for (Event e : searchEvents(""))
            sb.append(String.format("%-8s %-28s %s  %d/%d filled  [%s]%n", e.getEventId(), e.getName(),
                    e.getDate(), countActive(e), e.getCapacity(), e.getStatus()));
        return sb.toString();
    }
}
