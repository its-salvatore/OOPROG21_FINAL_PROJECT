package ui;

import model.Event;
import model.EventStatus;
import model.Registration;
import service.EventManager;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MainFrame extends JFrame {
    private final EventManager manager = new EventManager();

    private final DefaultTableModel eventModel = new DefaultTableModel(
            new String[]{"ID", "Event Name", "Date", "Venue", "Capacity", "Registered", "Spots Left", "Status"}, 0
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
    private final JLabel selectedEventCapacityLabel = new JLabel("Select an open event to view live slot availability.");
    private final JTextArea reportArea = new JTextArea();

    public MainFrame() {
        setTitle("Event Registration and Ticketing System");
        setSize(1180, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 13f));
        tabs.addTab("Events", buildEventsPanel());
        tabs.addTab("Registration", buildRegistrationPanel());
        tabs.addTab("Attendance", buildAttendancePanel());
        tabs.addTab("Reports", buildReportsPanel());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        configureComboRenderer();
        refreshAll();
    }

    private void configureComboRenderer() {
        eventCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Event event) {
                    int active = manager.getActiveRegistrationCount(event.getEventId());
                    int remaining = manager.getRemainingCapacity(event.getEventId());
                    setText(String.format(
                            "#%d - %s (%s @ %s) | %d/%d registered (%d spots left)",
                            event.getEventId(),
                            event.getName(),
                            event.getDate(),
                            event.getVenue(),
                            active,
                            event.getCapacity(),
                            remaining
                    ));
                }
                return this;
            }
        });

        eventCombo.addActionListener(e -> updateSelectedEventCapacityLabel());
    }

    private void updateSelectedEventCapacityLabel() {
        Object item = eventCombo.getSelectedItem();
        if (item instanceof Event event) {
            int active = manager.getActiveRegistrationCount(event.getEventId());
            int remaining = manager.getRemainingCapacity(event.getEventId());
            selectedEventCapacityLabel.setText(
                    "Live Capacity for '" + event.getName() + "': "
                            + active + " / " + event.getCapacity() + " registered  •  "
                            + remaining + " spot(s) remaining"
            );
        } else {
            selectedEventCapacityLabel.setText("No open events available for registration.");
        }
    }

    private JPanel buildEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBorder(BorderFactory.createTitledBorder("Event Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(formCard, gbc, 0, "Event Name:", eventNameField);
        addFormRow(formCard, gbc, 1, "Date (YYYY-MM-DD):", eventDateField);
        addFormRow(formCard, gbc, 2, "Venue:", venueField);
        addFormRow(formCard, gbc, 3, "Max Capacity:", capacityField);

        JButton addButton = new JButton("Add Event");
        JButton updateButton = new JButton("Update Event");
        JButton deleteButton = new JButton("Delete Event");
        JButton closeButton = new JButton("Close Event");
        JButton reopenButton = new JButton("Reopen Event");
        JButton clearButton = new JButton("Clear Fields");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(closeButton);
        buttons.add(reopenButton);
        buttons.add(clearButton);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(formCard, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel tableCard = new JPanel(new BorderLayout(6, 6));
        tableCard.setBorder(BorderFactory.createTitledBorder("Events & Real-Time Capacity"));
        eventTable.setRowHeight(24);
        eventTable.setAutoCreateRowSorter(true);
        tableCard.add(new JScrollPane(eventTable), BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 5));
        searchPanel.setBorder(new EmptyBorder(4, 0, 0, 0));
        searchPanel.add(new JLabel("Search (ID, Name, Venue, Status):"), BorderLayout.WEST);
        searchPanel.add(eventSearchField, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.SOUTH);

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
        clearButton.addActionListener(e -> {
            eventTable.clearSelection();
            clearEventFields();
        });

        attachSearchListener(eventSearchField, this::refreshEvents);

        return panel;
    }

    private LocalDate parseEventDateInput(String rawDate) {
        String trimmed = rawDate == null ? "" : rawDate.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Event date is required. Please enter a date in YYYY-MM-DD format.");
        }
        try {
            return LocalDate.parse(trimmed);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Invalid date '" + trimmed + "'. Please use YYYY-MM-DD format (e.g., 2027-02-14)."
            );
        }
    }

    private int parseCapacityInput(String rawCapacity) {
        String trimmed = rawCapacity == null ? "" : rawCapacity.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Capacity is required. Please enter a whole number greater than 0.");
        }
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Invalid capacity '" + trimmed + "'. Please enter a valid whole number (e.g., 50)."
            );
        }
    }

    private void addEvent() {
        try {
            String name = eventNameField.getText();
            LocalDate date = parseEventDateInput(eventDateField.getText());
            String venue = venueField.getText();
            int capacity = parseCapacityInput(capacityField.getText());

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
                    parseEventDateInput(eventDateField.getText()),
                    venueField.getText(),
                    parseCapacityInput(capacityField.getText())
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
            showSuccess("Event status updated to " + status + "!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private int getSelectedEventId() {
        int row = eventTable.getSelectedRow();
        if (row == -1) {
            throw new IllegalArgumentException("Please select an event from the table first.");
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
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBorder(BorderFactory.createTitledBorder("Participant Registration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(formCard, gbc, 0, "Select Open Event:", eventCombo);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formCard.add(new JLabel("Availability:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        selectedEventCapacityLabel.setFont(selectedEventCapacityLabel.getFont().deriveFont(Font.BOLD));
        formCard.add(selectedEventCapacityLabel, gbc);

        addFormRow(formCard, gbc, 2, "Participant Name:", participantNameField);
        addFormRow(formCard, gbc, 3, "Email Address:", participantEmailField);
        addFormRow(formCard, gbc, 4, "Contact (11 digits: xxxx-xxx-xxxx or xxxxxxxxxxx):", participantContactField);

        JButton registerButton = new JButton("Register Participant");
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionPanel.add(registerButton);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(formCard, BorderLayout.CENTER);
        top.add(actionPanel, BorderLayout.SOUTH);

        JPanel tableCard = new JPanel(new BorderLayout(6, 6));
        tableCard.setBorder(BorderFactory.createTitledBorder("Registered Tickets"));
        registrationTable.setRowHeight(24);
        registrationTable.setAutoCreateRowSorter(true);
        tableCard.add(new JScrollPane(registrationTable), BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 5));
        searchPanel.setBorder(new EmptyBorder(4, 0, 0, 0));
        searchPanel.add(new JLabel("Search (Ticket, Name, Email, Contact, Event):"), BorderLayout.WEST);
        searchPanel.add(registrationSearchField, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.SOUTH);

        registerButton.addActionListener(e -> registerParticipant());
        attachSearchListener(registrationSearchField, this::refreshRegistrations);

        return panel;
    }

    private void registerParticipant() {
        try {
            Event event = (Event) eventCombo.getSelectedItem();
            if (event == null) {
                throw new IllegalArgumentException("Please select an open event before registering a participant.");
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
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel tableCard = new JPanel(new BorderLayout(6, 6));
        tableCard.setBorder(BorderFactory.createTitledBorder("Attendance & Ticket Status"));
        attendanceTable.setRowHeight(24);
        attendanceTable.setAutoCreateRowSorter(true);
        tableCard.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);

        JButton attendButton = new JButton("Mark as Attended");
        JButton cancelButton = new JButton("Cancel Registration");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(attendButton);
        buttons.add(cancelButton);

        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        attendButton.addActionListener(e -> markAttendance());
        cancelButton.addActionListener(e -> cancelRegistration());

        return panel;
    }

    private void markAttendance() {
        try {
            String reference = getSelectedRegistrationReference();
            manager.markAttendance(reference);
            refreshAll();
            showSuccess("Attendance recorded for ticket " + reference + "!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void cancelRegistration() {
        try {
            String reference = getSelectedRegistrationReference();
            manager.cancelRegistration(reference);
            refreshAll();
            showSuccess("Registration cancelled for ticket " + reference + "!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private String getSelectedRegistrationReference() {
        int row = attendanceTable.getSelectedRow();
        if (row == -1) {
            throw new IllegalArgumentException("Please select a registration row first.");
        }
        int modelRow = attendanceTable.convertRowIndexToModel(row);
        return (String) attendanceModel.getValueAt(modelRow, 0);
    }

    private JPanel buildReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel reportCard = new JPanel(new BorderLayout(6, 6));
        reportCard.setBorder(BorderFactory.createTitledBorder("System Summary Report"));

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        reportArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        reportCard.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Reports");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(refreshButton);

        panel.add(reportCard, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshReports());

        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void attachSearchListener(JTextField field, Runnable onUpdate) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onUpdate.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onUpdate.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onUpdate.run();
            }
        });
    }

    private void refreshAll() {
        refreshEvents();
        refreshRegistrations();
        refreshAttendance();
        refreshEventCombo();
        refreshReports();
    }

    private void refreshEvents() {
        int selectedId = getSelectedEventIdWithoutMessage();
        eventModel.setRowCount(0);
        String keyword = eventSearchField.getText().trim();

        for (Event event : manager.searchEvents(keyword)) {
            int active = manager.getActiveRegistrationCount(event.getEventId());
            int remaining = manager.getRemainingCapacity(event.getEventId());
            eventModel.addRow(new Object[]{
                    event.getEventId(),
                    event.getName(),
                    event.getDate(),
                    event.getVenue(),
                    event.getCapacity(),
                    active,
                    remaining,
                    event.getStatus()
            });
        }

        if (selectedId != -1) {
            for (int i = 0; i < eventModel.getRowCount(); i++) {
                if ((int) eventModel.getValueAt(i, 0) == selectedId) {
                    int viewRow = eventTable.convertRowIndexToView(i);
                    if (viewRow != -1) {
                        eventTable.setRowSelectionInterval(viewRow, viewRow);
                    }
                    break;
                }
            }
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

        if (eventCombo.getSelectedItem() == null && eventCombo.getItemCount() > 0) {
            eventCombo.setSelectedIndex(0);
        }

        eventCombo.repaint();
        updateSelectedEventCapacityLabel();
    }

    private void refreshReports() {
        StringBuilder sb = new StringBuilder();
        sb.append("EVENT REGISTRATION & CAPACITY REPORT\n");
        sb.append("====================================\n\n");
        sb.append("Total Events:          ").append(manager.getTotalEvents()).append("\n");
        sb.append("Total Registrations:   ").append(manager.getTotalRegistrations()).append("\n");
        sb.append("Active Registrations:  ").append(manager.getTotalActiveRegistrations()).append("\n");
        sb.append("Attended Participants: ").append(manager.getTotalAttendedRegistrations()).append("\n");
        sb.append("Cancelled Tickets:     ").append(manager.getTotalCancelledRegistrations()).append("\n\n");
        sb.append("PER-EVENT CAPACITY BREAKDOWN\n");
        sb.append("----------------------------\n");

        for (Event event : manager.getAllEvents()) {
            int active = manager.getActiveRegistrationCount(event.getEventId());
            int remaining = manager.getRemainingCapacity(event.getEventId());
            sb.append(String.format(
                    "#%d %-25s | %2d/%-2d used (%2d left) | %s%n",
                    event.getEventId(),
                    event.getName(),
                    active,
                    event.getCapacity(),
                    remaining,
                    event.getStatus()
            ));
        }

        reportArea.setText(sb.toString());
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
