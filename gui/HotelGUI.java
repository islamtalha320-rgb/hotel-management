package hotelmanagementsystem.gui;

import hotelmanagementsystem.entity.Hotel;
import hotelmanagementsystem.fileio.HotelFileIO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class HotelGUI extends JFrame {

    private JTextField roomIdField;
    private JTextField guestNameField;
    private JTextField daysField;
    private JTextField roomTypeField;
    private JTextField searchField;

    private JTable table;
    private DefaultTableModel tableModel;

    public HotelGUI() {

        setTitle("Hotel Management System");

        setSize(950, 600);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(15, 15));

        // ================= LEFT PANEL =================
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new GridLayout(10, 1, 10, 10));
        leftPanel.setBorder(
                BorderFactory.createTitledBorder("Guest Information"));

        leftPanel.add(new JLabel("Room ID (5 digits):"));
        roomIdField = new JTextField();
        leftPanel.add(roomIdField);

        leftPanel.add(new JLabel("Guest Name:"));
        guestNameField = new JTextField();
        leftPanel.add(guestNameField);

        leftPanel.add(new JLabel("Days Stayed:"));
        daysField = new JTextField();
        leftPanel.add(daysField);

        leftPanel.add(new JLabel("Room Type:"));
        roomTypeField = new JTextField();
        leftPanel.add(roomTypeField);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");

        leftPanel.add(addBtn);
        leftPanel.add(updateBtn);
        leftPanel.add(deleteBtn);

        // ================= TOP PANEL =================
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(
                BorderFactory.createTitledBorder("Search Guest"));

        searchField = new JTextField();

        JButton searchBtn = new JButton("Search");

        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(searchBtn, BorderLayout.EAST);

        // ================= TABLE =================
        String[] columns = {
                "Room ID",
                "Guest Name",
                "Days",
                "Room Type"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);

        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);

        // ================= RIGHT PANEL =================
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));

        rightPanel.add(topPanel, BorderLayout.NORTH);
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        // ================= BOTTOM PANEL =================
        JPanel bottomPanel = new JPanel(new FlowLayout());

        JButton viewBtn = new JButton("View All");
        JButton clearBtn = new JButton("Clear");
        JButton exitBtn = new JButton("Exit");

        bottomPanel.add(viewBtn);
        bottomPanel.add(clearBtn);
        bottomPanel.add(exitBtn);

        // ================= MAIN LAYOUT =================
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // ================= EVENTS =================

        addBtn.addActionListener(e -> addHotel());

        updateBtn.addActionListener(e -> updateHotel());

        deleteBtn.addActionListener(e -> deleteHotel());

        searchBtn.addActionListener(e -> searchHotel());

        viewBtn.addActionListener(e -> {
            searchField.setText("");
            viewAll();
        });

        clearBtn.addActionListener(e -> clearFields());

        exitBtn.addActionListener(e -> System.exit(0));

        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (row >= 0) {

                roomIdField.setText(
                        String.valueOf(tableModel.getValueAt(row, 0)));

                guestNameField.setText(
                        String.valueOf(tableModel.getValueAt(row, 1)));

                daysField.setText(
                        String.valueOf(tableModel.getValueAt(row, 2)));

                roomTypeField.setText(
                        String.valueOf(tableModel.getValueAt(row, 3)));
            }
        });

        // Create file
        try {

            HotelFileIO.createFileIfNotExists();

        } catch (IOException ex) {

            showError(ex.getMessage());
        }

        viewAll();

        setLocationRelativeTo(null);

        setVisible(true);
    }

    // ================= VALIDATION =================

    private boolean isValidId(String id) {

        if (id.isEmpty()) {

            showError("Room ID is required!");
            return false;
        }

        if (!id.matches("\\d{5}")) {

            showError("Room ID must be exactly 5 digits!");
            return false;
        }

        return true;
    }

    private boolean isValidAllFields(
            String id,
            String guest,
            String days,
            String roomType) {

        if (guest.isEmpty()
                || days.isEmpty()
                || roomType.isEmpty()) {

            showError("All fields are required!");
            return false;
        }

        if (!isValidId(id))
            return false;

        if (guest.contains(",")
                || days.contains(",")
                || roomType.contains(",")) {

            showError("Comma not allowed!");
            return false;
        }

        try {

            Integer.parseInt(days);

        } catch (NumberFormatException ex) {

            showError("Days must be numeric!");
            return false;
        }

        return true;
    }

    // ================= ADD =================

    private void addHotel() {

        String id = roomIdField.getText().trim();
        String guest = guestNameField.getText().trim();
        String days = daysField.getText().trim();
        String roomType = roomTypeField.getText().trim();

        if (!isValidAllFields(id, guest, days, roomType))
            return;

        if (HotelFileIO.idExists(id)) {

            showError("Duplicate Room ID!");
            return;
        }

        try {

            HotelFileIO.addHotel(
                    new Hotel(id, guest, days, roomType));

            showInfo("Guest Added Successfully!");

            clearFields();

            viewAll();

        } catch (IOException ex) {

            showError(ex.getMessage());
        }
    }

    // ================= UPDATE =================

    private void updateHotel() {

        String id = roomIdField.getText().trim();
        String guest = guestNameField.getText().trim();
        String days = daysField.getText().trim();
        String roomType = roomTypeField.getText().trim();

        if (!isValidAllFields(id, guest, days, roomType))
            return;

        try {

            boolean updated =
                    HotelFileIO.updateHotel(
                            new Hotel(id, guest, days, roomType));

            if (updated) {

                showInfo("Guest Updated Successfully!");

                clearFields();

                viewAll();

            } else {

                showError("Room ID not found!");
            }

        } catch (IOException ex) {

            showError(ex.getMessage());
        }
    }

    // ================= DELETE =================

    private void deleteHotel() {

        String id = roomIdField.getText().trim();

        if (!isValidId(id))
            return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete Room ID " + id + " ?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {

            boolean deleted =
                    HotelFileIO.deleteHotel(id);

            if (deleted) {

                showInfo("Deleted Successfully!");

                clearFields();

                viewAll();

            } else {

                showError("Room ID not found!");
            }

        } catch (IOException ex) {

            showError(ex.getMessage());
        }
    }

    // ================= SEARCH =================

    private void searchHotel() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {

            showError("Enter Room ID or Guest Name!");
            return;
        }

        Object[][] results =
                HotelFileIO.searchHotels(keyword);

        tableModel.setRowCount(0);

        for (int i = 0; i < results.length; i++) {

            tableModel.addRow(results[i]);
        }

        if (results.length == 0) {

            showInfo("No Record Found!");
        }
    }

    // ================= VIEW =================

    private void viewAll() {

        Object[][] rows =
                HotelFileIO.getAllHotels();

        tableModel.setRowCount(0);

        for (int i = 0; i < rows.length; i++) {

            if (rows[i][0] != null)
                tableModel.addRow(rows[i]);
        }
    }

    // ================= CLEAR =================

    private void clearFields() {

        roomIdField.setText("");
        guestNameField.setText("");
        daysField.setText("");
        roomTypeField.setText("");
        searchField.setText("");

        table.clearSelection();
    }

    // ================= MESSAGE =================

    private void showInfo(String msg) {

        JOptionPane.showMessageDialog(
                this,
                msg,
                "Info",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {

        JOptionPane.showMessageDialog(
                this,
                msg,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}