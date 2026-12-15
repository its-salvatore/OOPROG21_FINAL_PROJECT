package ui;

import model.Event;
import model.EventStatus;
import model.Registration;
import service.EventManager;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;

public class MainFrame extends JFrame {
    private final EventManager manager = new EventManager();

    private final DefaultTableModel eventModel = new DefaultTableModel(
            new String[]{"ID", "Event Name", "Date", "Venue", "Capacity", "Registered", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel registrationModel = new DefaultTableModel(
            new String[]{"Ticket No.", "Event", "Participant", "Email", "Contact", "Date Registered", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel attendanceModel = new DefaultTableModel(
            new String[]{"Ticket No.", "Event", "Participant", "Email", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable eventTable = new JTable(eventModel);
    private final JTable registrationTable = new JTable(registrationModel);
    private final JTable attendanceTable = new JTable(attendanceModel);

    private final JTextField eventNameField = new JTextField();
    private final JTextField eventDateField = new JTextField();
    private final JTextField venueField = new JTextField();
    private final JTextField capacityField = new JTextField();
    private final JTextField eventSearchField = new JTextField();

    private final JTextField participantNameField = new JTextField();
    private final JTextField participantEmailField = new JTextField();
    private final JTextField participantContactField = new JTextField();
    private final JTextField registrationSearchField = new JTextField();

    private final JComboBox<Event> eventCombo = new JComboBox<>();
    private final JTextArea reportArea = new JTextArea();

    public MainFrame() {
        setTitle("Event Registration and Ticketing System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Events", buildEventsPanel());
        tabs.addTab("Registration", buildRegistrationPanel());
        tabs.addTab("Attendance", buildAttendancePanel());
        tabs.addTab("Reports", buildReportsPanel());

        add(tabs);
        refreshAll();
    }

    private JPanel buildEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));

        form.add(new JLabel("Event Name:"));
        form.add(eventNameField);
        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(eventDateField);
        form.add(new JLabel("Venue:"));
        form.add(venueField);
        form.add(new JLabel("Capacity:"));
        form.add(capacityField);

        JButton addButton = new JButton("Add Event");
        JButton updateButton = new JButton("Update Event");
        JButton deleteButton = new JButton("Delete Event");
        JButton closeButton = new JButton("Close Event");
        JButton reopenButton = new JButton("Reopen Event");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(closeButton);
        buttons.add(reopenButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Search Event:"), BorderLayout.WEST);
        searchPanel.add(eventSearchField, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(eventTable), BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.SOUTH);

        eventTable.setAutoCreateRowSorter(true);

        eventTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int id = getSelectedEventIdWithoutMessage();
                if (id != -1) {
                    Event event = manager.getEvent(id);
                    if (event != null) {
                        eventNameField.setText(event.getName());
                        eventDateField.setText(event.getDate().toString());
                        venueField.setText(event.getVenue());
                        capacityField.setText(String.valueOf(event.getCapacity()));
                    }
                }
            }
        });

        addButton.addActionListener(e -> addEvent());
        updateButton.addActionListener(e -> updateEvent());
        deleteButton.addActionListener(e -> deleteEvent());
        closeButton.addActionListener(e -> changeEventStatus(EventStatus.CLOSED));
        reopenButton.addActionListener(e -> changeEventStatus(EventStatus.OPEN));
        eventSearchField.addActionListener(e -> refreshEvents());

        return panel;
    }

    private void addEvent() {
        try {
            String name = eventNameField.getText();
            LocalDate date = LocalDate.parse(eventDateField.getText().trim());
            String venue = venueField.getText();
            int capacity = Integer.parseInt(capacityField.getText().trim());

            manager.addEvent(name, date, venue, capacity);
            refreshAll();
            clearEventFields();
            showSuccess("Event added successfully!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void updateEvent() {
        try {
            int id = getSelectedEventId();
            manager.updateEvent(
                    id,
                    eventNameField.getText(),
                    LocalDate.parse(eventDateField.getText().trim()),
                    venueField.getText(),
                    Integer.parseInt(capacityField.getText().trim())
            );
            refreshAll();
            clearEventFields();
            showSuccess("Event updated successfully!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteEvent() {
        try {
            int id = getSelectedEventId();
            manager.deleteEvent(id);
            refreshAll();
            clearEventFields();
            showSuccess("Event deleted successfully!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void changeEventStatus(EventStatus status) {
        try {
            int id = getSelectedEventId();
            manager.setEventStatus(id, status);
            refreshAll();
            showSuccess("Event status updated successfully!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private int getSelectedEventId() {
        int row = eventTable.getSelectedRow();
        if (row == -1) {
            throw new IllegalArgumentException("Please select an event!");
        }
        int modelRow = eventTable.convertRowIndexToModel(row);
        return (int) eventModel.getValueAt(modelRow, 0);
    }

    private int getSelectedEventIdWithoutMessage() {
        int row = eventTable.getSelectedRow();
        if (row == -1) {
            return -1;
        }
        int modelRow = eventTable.convertRowIndexToModel(row);
        return (int) eventModel.getValueAt(modelRow, 0);
    }

    private JPanel buildRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));

        form.add(new JLabel("Select Event:"));
        form.add(eventCombo);
        form.add(new JLabel("Participant Name:"));
        form.add(participantNameField);
        form.add(new JLabel("Email:"));
        form.add(participantEmailField);
        form.add(new JLabel("Contact Number:"));
        form.add(participantContactField);

        JButton registerButton = new JButton("Register Participant");
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(registerButton, BorderLayout.SOUTH);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Search Registration:"), BorderLayout.WEST);
        searchPanel.add(registrationSearchField, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(registrationTable), BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.SOUTH);

        registerButton.addActionListener(e -> registerParticipant());
        registrationSearchField.addActionListener(e -> refreshRegistrations());

        return panel;
    }

    private void registerParticipant() {
        try {
            Event event = (Event) eventCombo.getSelectedItem();
            if (event == null) {
                throw new IllegalArgumentException("Please select an event!");
            }

            String reference = manager.registerParticipant(
                    event.getEventId(),
                    participantNameField.getText(),
                    participantEmailField.getText(),
                    participantContactField.getText()
            );

            refreshAll();
            clearParticipantFields();
            showSuccess("Participant registered successfully!\nTicket Number: " + reference);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private JPanel buildAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel buttons = new JPanel(new FlowLayout());

        JButton attendButton = new JButton("Mark as Attended");
        JButton cancelButton = new JButton("Cancel Registration");

        buttons.add(attendButton);
        buttons.add(cancelButton);

        panel.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        attendanceTable.setAutoCreateRowSorter(true);

        attendButton.addActionListener(e -> markAttendance());
        cancelButton.addActionListener(e -> cancelRegistration());

        return panel;
    }

    private void markAttendance() {
        try {
            String reference = getSelectedRegistrationReference();
            manager.markAttendance(reference);
            refreshAll();
            showSuccess("Attendance recorded successfully!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void cancelRegistration() {
        try {
            String reference = getSelectedRegistrationReference();
            manager.cancelRegistration(reference);
            refreshAll();
            showSuccess("Registration cancelled successfully!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private String getSelectedRegistrationReference() {
        int row = attendanceTable.getSelectedRow();
        if (row == -1) {
            throw new IllegalArgumentException("Please select a registration!");
        }
        int modelRow = attendanceTable.convertRowIndexToModel(row);
        return (String) attendanceModel.getValueAt(modelRow, 0);
    }

    private JPanel buildReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JButton refreshButton = new JButton("Refresh Reports");

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshReports());

        return panel;
    }

    private void refreshAll() {
        refreshEvents();
        refreshRegistrations();
        refreshAttendance();
        refreshEventCombo();
        refreshReports();
    }

    private void refreshEvents() {
        eventModel.setRowCount(0);
        String keyword = eventSearchField.getText().trim();

        for (Event event : manager.searchEvents(keyword)) {
            eventModel.addRow(new Object[]{
                    event.getEventId(),
                    event.getName(),
                    event.getDate(),
                    event.getVenue(),
                    event.getCapacity(),
                    manager.getActiveRegistrationCount(event.getEventId()),
                    event.getStatus()
            });
        }
    }

    private void refreshRegistrations() {
        registrationModel.setRowCount(0);
        String keyword = registrationSearchField.getText().trim();

        for (Registration registration : manager.searchRegistrations(keyword)) {
            registrationModel.addRow(new Object[]{
                    registration.getReferenceNumber(),
                    registration.getEvent().getName(),
                    registration.getParticipant().getName(),
                    registration.getParticipant().getEmail(),
                    registration.getParticipant().getContactNumber(),
                    registration.getFormattedDate(),
                    registration.getStatus()
            });
        }
    }

    private void refreshAttendance() {
        attendanceModel.setRowCount(0);

        for (Registration registration : manager.getAllRegistrations()) {
            attendanceModel.addRow(new Object[]{
                    registration.getReferenceNumber(),
                    registration.getEvent().getName(),
                    registration.getParticipant().getName(),
                    registration.getParticipant().getEmail(),
                    registration.getStatus()
            });
        }
    }

    private void refreshEventCombo() {
        Event previouslySelected = (Event) eventCombo.getSelectedItem();
        int selectedId = previouslySelected != null ? previouslySelected.getEventId() : -1;

        eventCombo.removeAllItems();

        for (Event event : manager.getAllEvents()) {
            if (event.isOpen()) {
                eventCombo.addItem(event);
                if (event.getEventId() == selectedId) {
                    eventCombo.setSelectedItem(event);
                }
            }
        }
    }

    private void refreshReports() {
        reportArea.setText(
                "EVENT REGISTRATION REPORT\n\n" +
                        "Total Events: " + manager.getTotalEvents() + "\n" +
                        "Total Registrations: " + manager.getTotalRegistrations() + "\n" +
                        "Active Registrations: " + manager.getTotalActiveRegistrations() + "\n" +
                        "Attended Participants: " + manager.getTotalAttendedRegistrations() + "\n" +
                        "Cancelled Registrations: " + manager.getTotalCancelledRegistrations()
        );
    }

    private void clearEventFields() {
        eventNameField.setText("");
        eventDateField.setText("");
        venueField.setText("");
        capacityField.setText("");
    }

    private void clearParticipantFields() {
        participantNameField.setText("");
        participantEmailField.setText("");
        participantContactField.setText("");
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
