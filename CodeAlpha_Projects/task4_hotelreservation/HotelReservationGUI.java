package task4_hotelreservation;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class HotelReservationGUI extends JFrame {
    private HotelManager hotelManager;

    private JTable roomTable, reservationTable;
    private DefaultTableModel roomModel, reservationModel;
    private JComboBox<String> comboCategoryFilter;
    private JTextField txtMaxPrice;

    // Booking Form components
    private JTextField txtGuestName, txtGuestEmail, txtGuestPhone, txtCheckIn, txtCheckOut;
    private JComboBox<String> comboPaymentType;
    private JTextField txtCardNumber, txtCardHolder, txtCvv;
    private Room selectedRoomForBooking;
    private JLabel lblBookingSummary;

    public HotelReservationGUI() {
        hotelManager = new HotelManager();

        setTitle("Hotel Reservation System — CodeAlpha Task 4");
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        refreshRoomTable();
        refreshReservationTable();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(new Color(24, 28, 36));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(mainPanel);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("🏨 Hotel Room Reservation & Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(240, 245, 255));

        JLabel subTitle = new JLabel("Search Rooms | Book Suites | Payment Gateway | Booking Invoices");
        subTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subTitle.setForeground(new Color(160, 175, 200));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(titleLabel);
        titleBox.add(subTitle);

        headerPanel.add(titleBox, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Tab 1: Room Catalog & Search
        JPanel catalogTab = new JPanel(new BorderLayout(10, 10));
        catalogTab.setOpaque(false);
        catalogTab.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        filterBar.setBackground(new Color(33, 39, 50));
        filterBar.setBorder(BorderFactory.createLineBorder(new Color(55, 65, 85)));

        JLabel lblCat = new JLabel("Category:");
        lblCat.setForeground(Color.WHITE);
        lblCat.setFont(new Font("Segoe UI", Font.BOLD, 12));

        comboCategoryFilter = new JComboBox<>(new String[]{"ALL CATEGORIES", "STANDARD", "DELUXE", "SUITE", "PRESIDENTIAL"});
        comboCategoryFilter.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel lblMaxP = new JLabel("Max Price / Night ($):");
        lblMaxP.setForeground(Color.WHITE);
        lblMaxP.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtMaxPrice = new JTextField("", 6);
        txtMaxPrice.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton btnSearch = createButton("Search Rooms", new Color(41, 98, 255));
        btnSearch.addActionListener(e -> filterRooms());

        JButton btnReset = createButton("Reset Filter", new Color(75, 85, 100));
        btnReset.addActionListener(e -> {
            comboCategoryFilter.setSelectedIndex(0);
            txtMaxPrice.setText("");
            refreshRoomTable();
        });

        filterBar.add(lblCat);
        filterBar.add(comboCategoryFilter);
        filterBar.add(lblMaxP);
        filterBar.add(txtMaxPrice);
        filterBar.add(btnSearch);
        filterBar.add(btnReset);

        catalogTab.add(filterBar, BorderLayout.NORTH);

        // Room Table
        String[] roomCols = {"Room #", "Category", "Price / Night ($)", "Status", "Included Amenities"};
        roomModel = new DefaultTableModel(roomCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        roomTable = new JTable(roomModel);
        styleTable(roomTable);

        JScrollPane roomScroll = new JScrollPane(roomTable);
        roomScroll.getViewport().setBackground(new Color(28, 33, 44));
        catalogTab.add(roomScroll, BorderLayout.CENTER);

        // Book Button Bar
        JPanel bookBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 8));
        bookBar.setOpaque(false);

        JButton btnProceedBook = createButton("Proceed to Booking ➔", new Color(46, 125, 50));
        btnProceedBook.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnProceedBook.addActionListener(e -> {
            int selRow = roomTable.getSelectedRow();
            if (selRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an available room from the catalog to book.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int roomNum = (int) roomModel.getValueAt(selRow, 0);
            String status = (String) roomModel.getValueAt(selRow, 3);
            if (!status.equalsIgnoreCase("AVAILABLE")) {
                JOptionPane.showMessageDialog(this, "Room " + roomNum + " is currently occupied. Please choose an available room.", "Room Occupied", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (Room r : hotelManager.getAllRooms()) {
                if (r.getRoomNumber() == roomNum) {
                    selectedRoomForBooking = r;
                    break;
                }
            }
            tabbedPane.setSelectedIndex(1);
            updateBookingSummary();
        });

        bookBar.add(btnProceedBook);
        catalogTab.add(bookBar, BorderLayout.SOUTH);

        tabbedPane.addTab("Room Catalog & Search", catalogTab);

        // Tab 2: Make Reservation & Payment Portal
        JPanel bookingTab = createBookingTab();
        tabbedPane.addTab("Make Reservation & Pay", bookingTab);

        // Tab 3: Reservation History & Cancellation
        JPanel reservationTab = new JPanel(new BorderLayout(10, 10));
        reservationTab.setOpaque(false);
        reservationTab.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] resCols = {"Booking ID", "Guest Name", "Room #", "Category", "Check-In", "Check-Out", "Nights", "Total Cost ($)", "Payment Status"};
        reservationModel = new DefaultTableModel(resCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        reservationTable = new JTable(reservationModel);
        styleTable(reservationTable);

        JScrollPane resScroll = new JScrollPane(reservationTable);
        resScroll.getViewport().setBackground(new Color(28, 33, 44));
        reservationTab.add(resScroll, BorderLayout.CENTER);

        JPanel resBtnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        resBtnBar.setOpaque(false);

        JButton btnViewReceipt = createButton("View Receipt / Invoice", new Color(41, 98, 255));
        btnViewReceipt.addActionListener(e -> showSelectedReceipt());

        JButton btnCancelRes = createButton("Cancel Reservation", new Color(198, 40, 40));
        btnCancelRes.addActionListener(e -> cancelSelectedReservation());

        resBtnBar.add(btnViewReceipt);
        resBtnBar.add(btnCancelRes);
        reservationTab.add(resBtnBar, BorderLayout.SOUTH);

        tabbedPane.addTab("Reservation History", reservationTab);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createBookingTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel formGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        formGrid.setOpaque(false);

        // Left Guest Details Form
        JPanel guestBox = new JPanel(new GridBagLayout());
        guestBox.setBackground(new Color(32, 38, 50));
        guestBox.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(55, 65, 85)), "Guest & Stay Information",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(200, 210, 230)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtGuestName = new JTextField("Alice Smith", 15);
        txtGuestEmail = new JTextField("alice@example.com", 15);
        txtGuestPhone = new JTextField("+1 555 234 5678", 15);
        txtCheckIn = new JTextField(LocalDate.now().toString(), 15);
        txtCheckOut = new JTextField(LocalDate.now().plusDays(2).toString(), 15);

        addFormField(guestBox, gbc, 0, "Full Guest Name:", txtGuestName);
        addFormField(guestBox, gbc, 1, "Email Address:", txtGuestEmail);
        addFormField(guestBox, gbc, 2, "Phone Number:", txtGuestPhone);
        addFormField(guestBox, gbc, 3, "Check-In Date (YYYY-MM-DD):", txtCheckIn);
        addFormField(guestBox, gbc, 4, "Check-Out Date (YYYY-MM-DD):", txtCheckOut);

        formGrid.add(guestBox);

        // Right Payment & Summary Box
        JPanel rightBox = new JPanel(new BorderLayout(10, 10));
        rightBox.setOpaque(false);

        lblBookingSummary = new JLabel("<html><body style='color:#E2E8F0; font-family:Segoe UI;'><b>No room selected.</b><br>Select a room from catalog tab.</body></html>");
        lblBookingSummary.setOpaque(true);
        lblBookingSummary.setBackground(new Color(32, 38, 50));
        lblBookingSummary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(55, 65, 85)), "Booking Order Breakdown",
                        0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(200, 210, 230)),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel payBox = new JPanel(new GridBagLayout());
        payBox.setBackground(new Color(32, 38, 50));
        payBox.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(55, 65, 85)), "Simulated Payment Gateway",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(200, 210, 230)));

        comboPaymentType = new JComboBox<>(new String[]{"Credit / Debit Card", "UPI / Instant Pay"});
        txtCardHolder = new JTextField("Alice Smith", 15);
        txtCardNumber = new JTextField("4532 8912 3456 7890", 15);
        txtCvv = new JTextField("888", 5);

        comboPaymentType.addActionListener(e -> {
            if (comboPaymentType.getSelectedIndex() == 0) {
                txtCardHolder.setText("Alice Smith");
                txtCardNumber.setText("4532 8912 3456 7890");
                txtCvv.setText("888");
                txtCvv.setEnabled(true);
            } else {
                txtCardHolder.setText("Alice Smith");
                txtCardNumber.setText("alice@okaxis");
                txtCvv.setText("");
                txtCvv.setEnabled(false);
            }
        });

        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(6, 6, 6, 6);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        addFormField(payBox, gbc2, 0, "Payment Mode:", comboPaymentType);
        addFormField(payBox, gbc2, 1, "Cardholder Name / ID:", txtCardHolder);
        addFormField(payBox, gbc2, 2, "Card Number / UPI Handle:", txtCardNumber);
        addFormField(payBox, gbc2, 3, "CVV / Pin:", txtCvv);

        JButton btnConfirmPay = createButton("💳 PAY & CONFIRM RESERVATION", new Color(46, 125, 50));
        btnConfirmPay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConfirmPay.setPreferredSize(new Dimension(220, 42));
        btnConfirmPay.addActionListener(e -> processBookingAndPayment());

        gbc2.gridx = 0; gbc2.gridy = 4; gbc2.gridwidth = 2;
        payBox.add(btnConfirmPay, gbc2);

        rightBox.add(lblBookingSummary, BorderLayout.NORTH);
        rightBox.add(payBox, BorderLayout.CENTER);

        formGrid.add(rightBox);
        panel.add(formGrid, BorderLayout.CENTER);

        return panel;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(220, 230, 245));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(comp, gbc);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setBackground(new Color(30, 36, 48));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(50, 60, 80));
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setBackground(new Color(42, 50, 68));
        table.getTableHeader().setForeground(new Color(220, 230, 245));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void refreshRoomTable() {
        roomModel.setRowCount(0);
        for (Room r : hotelManager.getAllRooms()) {
            roomModel.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getCategory().getDisplayName(),
                    String.format("%.2f", r.getPricePerNight()),
                    r.isAvailable() ? "AVAILABLE" : "OCCUPIED",
                    r.getCategory().getAmenities()
            });
        }
    }

    private void filterRooms() {
        String catSelection = (String) comboCategoryFilter.getSelectedItem();
        Room.Category categoryFilter = null;
        if (catSelection != null && !catSelection.equals("ALL CATEGORIES")) {
            categoryFilter = Room.Category.valueOf(catSelection);
        }

        Double maxPrice = null;
        String priceStr = txtMaxPrice.getText().trim();
        if (!priceStr.isEmpty()) {
            try {
                maxPrice = Double.parseDouble(priceStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid max price number.", "Filter Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        List<Room> filtered = hotelManager.searchAvailableRooms(categoryFilter, maxPrice);
        roomModel.setRowCount(0);
        for (Room r : filtered) {
            roomModel.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getCategory().getDisplayName(),
                    String.format("%.2f", r.getPricePerNight()),
                    "AVAILABLE",
                    r.getCategory().getAmenities()
            });
        }
    }

    private void updateBookingSummary() {
        if (selectedRoomForBooking == null) return;
        lblBookingSummary.setText("<html><body style='color:#E2E8F0; font-family:Segoe UI;'>" +
                "<b>Selected Room:</b> Room " + selectedRoomForBooking.getRoomNumber() + " (" + selectedRoomForBooking.getCategory().getDisplayName() + ")<br>" +
                "<b>Rate per night:</b> $" + String.format("%.2f", selectedRoomForBooking.getPricePerNight()) + "<br>" +
                "<b>Amenities:</b> " + selectedRoomForBooking.getCategory().getAmenities() +
                "</body></html>");
    }

    private void processBookingAndPayment() {
        if (selectedRoomForBooking == null) {
            JOptionPane.showMessageDialog(this, "Please select a room from the catalog tab first.", "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String name = txtGuestName.getText().trim();
        String email = txtGuestEmail.getText().trim();
        String phone = txtGuestPhone.getText().trim();
        String checkInStr = txtCheckIn.getText().trim();
        String checkOutStr = txtCheckOut.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || checkInStr.isEmpty() || checkOutStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all guest details.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            LocalDate checkIn = LocalDate.parse(checkInStr);
            LocalDate checkOut = LocalDate.parse(checkOutStr);

            if (!checkOut.isAfter(checkIn)) {
                JOptionPane.showMessageDialog(this, "Check-Out date must be after Check-In date.", "Date Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Reservation reservation = hotelManager.createReservation(name, email, phone, selectedRoomForBooking, checkIn, checkOut);

            // Execute Simulated Payment
            PaymentProcessor.PaymentResult result;
            if (comboPaymentType.getSelectedIndex() == 0) {
                result = hotelManager.getPaymentProcessor().processCardPayment(
                        txtCardHolder.getText(), txtCardNumber.getText(), "12/28", txtCvv.getText(), reservation.getTotalCost());
            } else {
                result = hotelManager.getPaymentProcessor().processUpiPayment(txtCardNumber.getText(), reservation.getTotalCost());
            }

            if (!result.isSuccess()) {
                hotelManager.cancelReservation(reservation.getBookingId());
                JOptionPane.showMessageDialog(this, "Payment Failed: " + result.getMessage(), "Payment Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            reservation.markAsPaid(result.getTransactionId());
            refreshRoomTable();
            refreshReservationTable();

            // Display Receipt
            showReceiptDialog(reservation);

            // Reset
            selectedRoomForBooking = null;
            lblBookingSummary.setText("<html><body style='color:#E2E8F0;'><b>No room selected.</b><br>Select a room from catalog tab.</body></html>");

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD format.", "Date Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshReservationTable() {
        reservationModel.setRowCount(0);
        for (Reservation r : hotelManager.getAllReservations()) {
            reservationModel.addRow(new Object[]{
                    r.getBookingId(),
                    r.getGuestName(),
                    r.getRoom().getRoomNumber(),
                    r.getRoom().getCategory().getDisplayName(),
                    r.getCheckInDate(),
                    r.getCheckOutDate(),
                    r.getNights(),
                    String.format("%.2f", r.getTotalCost()),
                    r.getPaymentStatus().name()
            });
        }
    }

    private void showSelectedReceipt() {
        int selRow = reservationTable.getSelectedRow();
        if (selRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to view receipt.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = (String) reservationModel.getValueAt(selRow, 0);
        Reservation res = hotelManager.findReservationById(bookingId);
        if (res != null) {
            showReceiptDialog(res);
        }
    }

    private void cancelSelectedReservation() {
        int selRow = reservationTable.getSelectedRow();
        if (selRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to cancel.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = (String) reservationModel.getValueAt(selRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel reservation " + bookingId + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = hotelManager.cancelReservation(bookingId);
            if (ok) {
                refreshRoomTable();
                refreshReservationTable();
                JOptionPane.showMessageDialog(this, "Reservation " + bookingId + " cancelled and room released.", "Reservation Cancelled", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void showReceiptDialog(Reservation res) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("           GRAND CODEALPHA HOTEL RECEIPT           \n");
        sb.append("====================================================\n");
        sb.append("Booking ID       : ").append(res.getBookingId()).append("\n");
        sb.append("Guest Name       : ").append(res.getGuestName()).append("\n");
        sb.append("Email / Phone    : ").append(res.getGuestEmail()).append(" | ").append(res.getGuestPhone()).append("\n");
        sb.append("----------------------------------------------------\n");
        sb.append("Room Number      : Room ").append(res.getRoom().getRoomNumber()).append("\n");
        sb.append("Category         : ").append(res.getRoom().getCategory().getDisplayName()).append("\n");
        sb.append("Nightly Rate     : $").append(String.format("%.2f", res.getRoom().getPricePerNight())).append("\n");
        sb.append("Stay Period      : ").append(res.getCheckInDate()).append(" to ").append(res.getCheckOutDate()).append(" (").append(res.getNights()).append(" Nights)\n");
        sb.append("----------------------------------------------------\n");
        sb.append("TOTAL AMOUNT PAID: $").append(String.format("%.2f", res.getTotalCost())).append("\n");
        sb.append("Payment Status   : ").append(res.getPaymentStatus()).append("\n");
        sb.append("Payment Ref TxID : ").append(res.getPaymentReference()).append("\n");
        sb.append("====================================================\n");
        sb.append("       Thank you for choosing Grand CodeAlpha!       \n");

        JTextArea area = new JTextArea(sb.toString(), 18, 45);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);

        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Booking Confirmation Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HotelReservationGUI().setVisible(true);
        });
    }
}
