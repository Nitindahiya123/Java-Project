import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.time.*;
import java.time.format.DateTimeFormatter;

// Main Application Class
public class CarRentalSystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginFrame();
        });
    }
}

// Car Model
class Car {
    private String id;
    private String brand;
    private String model;
    private String type;
    private double pricePerDay;
    private boolean available;
    
    public Car(String id, String brand, String model, String type, double pricePerDay) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.type = type;
        this.pricePerDay = pricePerDay;
        this.available = true;
    }
    
    public String getId() { return id; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getType() { return type; }
    public double getPricePerDay() { return pricePerDay; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    
    @Override
    public String toString() {
        return brand + " " + model + " (" + type + ")";
    }
}

// Booking Model
class Booking {
    private String bookingId;
    private String customerId;
    private String customerName;
    private Car car;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalCost;
    private boolean active;
    
    public Booking(String bookingId, String customerId, String customerName, Car car, 
                   LocalDate startDate, LocalDate endDate) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.car = car;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = true;
        calculateTotalCost();
    }
    
    private void calculateTotalCost() {
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        this.totalCost = days * car.getPricePerDay();
    }
    
    public String getBookingId() { return bookingId; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public Car getCar() { return car; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public double getTotalCost() { return totalCost; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

// Data Manager
class DataManager {
    private static DataManager instance;
    private List<Car> cars;
    private List<Booking> bookings;
    private Map<String, String> users; // username -> password
    private int bookingCounter = 1;
    
    private DataManager() {
        cars = new ArrayList<>();
        bookings = new ArrayList<>();
        users = new HashMap<>();
        initializeData();
    }
    
    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }
    
    private void initializeData() {
        // Add default users
        users.put("admin", "admin123");
        users.put("user", "user123");
        
        // Add sample cars
        cars.add(new Car("C001", "Toyota", "Camry", "Sedan", 50.0));
        cars.add(new Car("C002", "Honda", "Civic", "Sedan", 45.0));
        cars.add(new Car("C003", "Ford", "Explorer", "SUV", 75.0));
        cars.add(new Car("C004", "Jeep", "Wrangler", "SUV", 80.0));
        cars.add(new Car("C005", "BMW", "3 Series", "Luxury", 120.0));
        cars.add(new Car("C006", "Mercedes", "C-Class", "Luxury", 130.0));
        cars.add(new Car("C007", "Tesla", "Model 3", "Electric", 100.0));
        cars.add(new Car("C008", "Nissan", "Leaf", "Electric", 60.0));
    }
    
    public boolean authenticate(String username, String password) {
        return users.containsKey(username) && users.get(username).equals(password);
    }
    
    public List<Car> getAllCars() { return new ArrayList<>(cars); }
    public List<Car> getAvailableCars() {
        List<Car> available = new ArrayList<>();
        for (Car car : cars) {
            if (car.isAvailable()) {
                available.add(car);
            }
        }
        return available;
    }
    
    public List<Booking> getAllBookings() { return new ArrayList<>(bookings); }
    public List<Booking> getActiveBookings() {
        List<Booking> active = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.isActive()) {
                active.add(booking);
            }
        }
        return active;
    }
    
    public String createBooking(String customerId, String customerName, Car car, 
                               LocalDate startDate, LocalDate endDate) {
        String bookingId = "B" + String.format("%04d", bookingCounter++);
        Booking booking = new Booking(bookingId, customerId, customerName, car, startDate, endDate);
        bookings.add(booking);
        car.setAvailable(false);
        return bookingId;
    }
    
    public boolean returnCar(String bookingId) {
        for (Booking booking : bookings) {
            if (booking.getBookingId().equals(bookingId) && booking.isActive()) {
                booking.setActive(false);
                booking.getCar().setAvailable(true);
                return true;
            }
        }
        return false;
    }
    
    public void addCar(Car car) {
        cars.add(car);
    }
}

// Login Frame
class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    public LoginFrame() {
        setTitle("Car Rental System - Login");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("Car Rental System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(41, 128, 185));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        usernameField = new JTextField(15);
        mainPanel.add(usernameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        passwordField = new JPasswordField(15);
        mainPanel.add(passwordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(50, 205, 50));
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(e -> login());
        mainPanel.add(loginButton, gbc);
        
        gbc.gridy = 4;
        JLabel infoLabel = new JLabel("<html><center>Default Login:<br>Username: user | Password: user123</center></html>");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        mainPanel.add(infoLabel, gbc);
        
        add(mainPanel);
        setVisible(true);
        
        passwordField.addActionListener(e -> login());
    }
    
    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (DataManager.getInstance().authenticate(username, password)) {
            dispose();
            new MainFrame(username);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password", 
                                        "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// Main Application Frame
class MainFrame extends JFrame {
    private String username;
    private JTabbedPane tabbedPane;
    
    public MainFrame(String username) {
        this.username = username;
        setTitle("Car Rental System - Welcome " + username);
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Browse Cars", new BrowseCarsPanel());
        tabbedPane.addTab("My Bookings", new BookingsPanel());
        tabbedPane.addTab("Return Car", new ReturnCarPanel());
        
        if (username.equals("admin")) {
            tabbedPane.addTab("Admin Panel", new AdminPanel());
        }
        
        add(tabbedPane);
        setVisible(true);
    }
}

// Browse Cars Panel
class BrowseCarsPanel extends JPanel {
    private JTable carsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> typeFilter;
    
    public BrowseCarsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top panel with filters
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Filter by Type:"));
        typeFilter = new JComboBox<>(new String[]{"All", "Sedan", "SUV", "Luxury", "Electric"});
        typeFilter.addActionListener(e -> filterCars());
        topPanel.add(typeFilter);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadCars());
        topPanel.add(refreshButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Brand", "Model", "Type", "Price/Day", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        carsTable = new JTable(tableModel);
        carsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        carsTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(carsTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel with booking button
        JPanel bottomPanel = new JPanel();
        JButton bookButton = new JButton("Book Selected Car");
        bookButton.setBackground(new Color(46, 204, 113));
        bookButton.setForeground(Color.BLACK);
        bookButton.addActionListener(e -> bookCar());
        bottomPanel.add(bookButton);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        loadCars();
    }
    
    private void loadCars() {
        tableModel.setRowCount(0);
        for (Car car : DataManager.getInstance().getAllCars()) {
            tableModel.addRow(new Object[]{
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getType(),
                String.format("$%.2f", car.getPricePerDay()),
                car.isAvailable() ? "Available" : "Rented"
            });
        }
    }
    
    private void filterCars() {
        String selectedType = (String) typeFilter.getSelectedItem();
        tableModel.setRowCount(0);
        
        for (Car car : DataManager.getInstance().getAllCars()) {
            if (selectedType.equals("All") || car.getType().equals(selectedType)) {
                tableModel.addRow(new Object[]{
                    car.getId(),
                    car.getBrand(),
                    car.getModel(),
                    car.getType(),
                    String.format("$%.2f", car.getPricePerDay()),
                    car.isAvailable() ? "Available" : "Rented"
                });
            }
        }
    }
    
    private void bookCar() {
        int selectedRow = carsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a car to book");
            return;
        }
        
        String carId = (String) tableModel.getValueAt(selectedRow, 0);
        Car selectedCar = null;
        
        for (Car car : DataManager.getInstance().getAllCars()) {
            if (car.getId().equals(carId)) {
                selectedCar = car;
                break;
            }
        }
        
        if (selectedCar == null || !selectedCar.isAvailable()) {
            JOptionPane.showMessageDialog(this, "This car is not available");
            return;
        }
        
        new BookingDialog(this, selectedCar);
        loadCars();
    }
}

// Booking Dialog
class BookingDialog extends JDialog {
    private Car car;
    
    public BookingDialog(JPanel parent, Car car) {
        super(SwingUtilities.getWindowAncestor(parent), "Book Car", Dialog.ModalityType.APPLICATION_MODAL);
        this.car = car;
        
        setSize(400, 350);
        setLocationRelativeTo(parent);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Booking: " + car.toString());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Customer ID:"), gbc);
        gbc.gridx = 1;
        JTextField customerIdField = new JTextField(15);
        panel.add(customerIdField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Customer Name:"), gbc);
        gbc.gridx = 1;
        JTextField customerNameField = new JTextField(15);
        panel.add(customerNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        JTextField startDateField = new JTextField(15);
        startDateField.setText(LocalDate.now().toString());
        panel.add(startDateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        JTextField endDateField = new JTextField(15);
        endDateField.setText(LocalDate.now().plusDays(1).toString());
        panel.add(endDateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Price per Day:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(String.format("$%.2f", car.getPricePerDay())), gbc);
        
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton confirmButton = new JButton("Confirm Booking");
        confirmButton.setBackground(new Color(46, 204, 113));
        confirmButton.setForeground(Color.BLACK);
        confirmButton.addActionListener(e -> {
            try {
                String customerId = customerIdField.getText().trim();
                String customerName = customerNameField.getText().trim();
                LocalDate startDate = LocalDate.parse(startDateField.getText().trim());
                LocalDate endDate = LocalDate.parse(endDateField.getText().trim());
                
                if (customerId.isEmpty() || customerName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all fields");
                    return;
                }
                
                if (endDate.isBefore(startDate) || endDate.equals(startDate)) {
                    JOptionPane.showMessageDialog(this, "End date must be after start date");
                    return;
                }
                
                String bookingId = DataManager.getInstance().createBooking(
                    customerId, customerName, car, startDate, endDate);
                
                long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
                double total = days * car.getPricePerDay();
                
                JOptionPane.showMessageDialog(this, 
                    String.format("Booking successful!\nBooking ID: %s\nTotal Cost: $%.2f", 
                                bookingId, total),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        });
        panel.add(confirmButton, gbc);
        
        add(panel);
        setVisible(true);
    }
}

// Bookings Panel
class BookingsPanel extends JPanel {
    private JTable bookingsTable;
    private DefaultTableModel tableModel;
    
    public BookingsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadBookings());
        topPanel.add(refreshButton);
        add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"Booking ID", "Customer", "Car", "Start Date", "End Date", "Total Cost", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingsTable = new JTable(tableModel);
        bookingsTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        add(scrollPane, BorderLayout.CENTER);
        
        loadBookings();
    }
    
    private void loadBookings() {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        for (Booking booking : DataManager.getInstance().getAllBookings()) {
            tableModel.addRow(new Object[]{
                booking.getBookingId(),
                booking.getCustomerName(),
                booking.getCar().toString(),
                booking.getStartDate().format(formatter),
                booking.getEndDate().format(formatter),
                String.format("$%.2f", booking.getTotalCost()),
                booking.isActive() ? "Active" : "Completed"
            });
        }
    }
}

// Return Car Panel
class ReturnCarPanel extends JPanel {
    private JTextField bookingIdField;
    private JTextArea infoArea;
    
    public ReturnCarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Booking ID:"));
        bookingIdField = new JTextField(15);
        inputPanel.add(bookingIdField);
        
        JButton returnButton = new JButton("Return Car");
        returnButton.setBackground(new Color(231, 76, 60));
        returnButton.setForeground(Color.BLACK);
        returnButton.addActionListener(e -> returnCar());
        inputPanel.add(returnButton);
        
        add(inputPanel, BorderLayout.NORTH);
        
        infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        infoArea.setText("Enter booking ID to return a car.");
        
        JScrollPane scrollPane = new JScrollPane(infoArea);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void returnCar() {
        String bookingId = bookingIdField.getText().trim();
        
        if (bookingId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a booking ID");
            return;
        }
        
        if (DataManager.getInstance().returnCar(bookingId)) {
            infoArea.setText("Car returned successfully!\nBooking ID: " + bookingId + 
                           "\nThank you for using our service.");
            JOptionPane.showMessageDialog(this, "Car returned successfully!", 
                                        "Success", JOptionPane.INFORMATION_MESSAGE);
            bookingIdField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Booking ID not found or already completed", 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// Admin Panel
class AdminPanel extends JPanel {
    private JTextField brandField, modelField, priceField;
    private JComboBox<String> typeCombo;
    private JCheckBox availableCheck;
    private JTable carTable;
    private DefaultTableModel tableModel;
    private JButton addButton;

    public AdminPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Admin Panel - Add & Manage Cars");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Brand
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Brand:"), gbc);
        gbc.gridx = 1;
        brandField = new JTextField(15);
        formPanel.add(brandField, gbc);

        // Model
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Model:"), gbc);
        gbc.gridx = 1;
        modelField = new JTextField(15);
        formPanel.add(modelField, gbc);

        // Type
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        typeCombo = new JComboBox<>(new String[]{"Sedan", "SUV", "Luxury", "Electric"});
        formPanel.add(typeCombo, gbc);

        // Price
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Price per Day:"), gbc);
        gbc.gridx = 1;
        priceField = new JTextField(15);
        formPanel.add(priceField, gbc);

        // Availability
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Available:"), gbc);
        gbc.gridx = 1;
        availableCheck = new JCheckBox();
        availableCheck.setSelected(true);
        formPanel.add(availableCheck, gbc);

        // Add Button
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        addButton = new JButton("Add Car");
        addButton.setBackground(new Color(41, 128, 185));
        addButton.setForeground(Color.BLACK);
        addButton.addActionListener(e -> addCar());
        formPanel.add(addButton, gbc);

        add(formPanel, BorderLayout.WEST);

        // --- Table for cars ---
        String[] columns = {"ID", "Brand", "Model", "Type", "Price/Day", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        carTable = new JTable(tableModel);
        carTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(carTable);
        add(scrollPane, BorderLayout.CENTER);

        loadCars();
    }

    private void loadCars() {
        tableModel.setRowCount(0);
        for (Car car : DataManager.getInstance().getAllCars()) {
            tableModel.addRow(new Object[]{
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getType(),
                String.format("$%.2f", car.getPricePerDay()),
                car.isAvailable() ? "Available" : "Rented"
            });
        }
    }

    private void addCar() {
        try {
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            boolean available = availableCheck.isSelected();
            double price = Double.parseDouble(priceField.getText().trim());

            if (brand.isEmpty() || model.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be greater than zero.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Generate Car ID automatically
            String newCarId = "C" + String.format("%03d", DataManager.getInstance().getAllCars().size() + 1);

            // Check for duplicate
            for (Car existing : DataManager.getInstance().getAllCars()) {
                if (existing.getBrand().equalsIgnoreCase(brand) && existing.getModel().equalsIgnoreCase(model)) {
                    JOptionPane.showMessageDialog(this, "A car with the same brand and model already exists.", "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            Car newCar = new Car(newCarId, brand, model, type, price);
            newCar.setAvailable(available);
            DataManager.getInstance().addCar(newCar);

            JOptionPane.showMessageDialog(this, "Car added successfully!\nID: " + newCarId, "Success", JOptionPane.INFORMATION_MESSAGE);

            // Reset fields
            brandField.setText("");
            modelField.setText("");
            priceField.setText("");
            availableCheck.setSelected(true);

            loadCars();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price format. Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
