import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

// ---------- USER AUTH CLASSES ----------

class User implements Serializable {
    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username.trim();
        this.password = password;
    }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}

class UserService {
    private final String USER_FILE = "users.dat";
    private List<User> users = new ArrayList<>();

    public UserService() {
        load();
        if (users.stream().noneMatch(u -> u.getUsername().equalsIgnoreCase("admin"))) {
            users.add(new User("admin", "1234"));
            save();
        }
    }

    public boolean register(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty())
            return false;
        String uname = username.trim();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(uname)) {
                return false;
            }
        }
        users.add(new User(uname, password));
        save();
        return true;
    }

    public boolean validate(String username, String password) {
        if (username == null || password == null) return false;
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim()) && u.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USER_FILE))) {
            Object data = ois.readObject();
            users = (List<User>) data;
        } catch (Exception ignored) {}
    }

    private void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            oos.writeObject(users);
        } catch (Exception e) {
            System.err.println("Error saving users");
        }
    }
}

// ---------- MODEL CLASSES ----------

class Bus implements Serializable {
    private String busId, from, to, time;
    private double fare;
    private int totalSeats;
    private List<Integer> bookedSeats = new ArrayList<>();

    public Bus(String busId, String from, String to, String time, double fare, int totalSeats) {
        this.busId = busId;
        this.from = from;
        this.to = to;
        this.time = time;
        this.fare = fare;
        this.totalSeats = totalSeats;
    }

    public String getBusId() { return busId; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getTime() { return time; }
    public double getFare() { return fare; }

    public List<Integer> getAvailableSeats() {
        List<Integer> available = new ArrayList<>();
        for (int i = 1; i <= totalSeats; i++)
            if (!bookedSeats.contains(i)) available.add(i);
        return available;
    }

    public boolean bookSeat(int seat) {
        if (!bookedSeats.contains(seat) && seat > 0 && seat <= totalSeats) {
            bookedSeats.add(seat);
            return true;
        }
        return false;
    }

    public boolean cancelSeat(int seat) {
        return bookedSeats.remove(Integer.valueOf(seat));
    }
}

class Booking implements Serializable {
    private String bookingId, passenger, busId;
    private int seatNo;
    private Date date;

    public Booking(String passenger, String busId, int seatNo) {
        this.bookingId = UUID.randomUUID().toString().substring(0, 8);
        this.passenger = passenger;
        this.busId = busId;
        this.seatNo = seatNo;
        this.date = new Date();
    }

    public String getBookingId() { return bookingId; }
    public String getPassenger() { return passenger; }
    public String getBusId() { return busId; }
    public int getSeatNo() { return seatNo; }
    public String getDate() {
        return new SimpleDateFormat("dd-MM-yyyy HH:mm").format(date);
    }
}

// ---------- SERVICE CLASS ----------

class BusService {
    private List<Bus> buses = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private final String DATA_FILE = "busdata.dat";

    public BusService() {
        load();
        if (buses.isEmpty()) initSampleBuses();
    }

    public List<Bus> getBuses() { return buses; }
    public List<Booking> getBookings() { return bookings; }

    public Bus getBusById(String id) {
        for (Bus b : buses)
            if (b.getBusId().equals(id)) return b;
        return null;
    }

    public boolean makeBooking(String passenger, String busId, int seatNo) {
        if (passenger == null || passenger.trim().isEmpty()) return false;
        Bus b = getBusById(busId);
        if (b != null && b.bookSeat(seatNo)) {
            bookings.add(new Booking(passenger.trim(), busId, seatNo));
            save();
            return true;
        }
        return false;
    }

    public boolean cancelBooking(String bookingId) {
        Booking toCancel = null;
        for (Booking bk : bookings)
            if (bk.getBookingId().equals(bookingId)) toCancel = bk;
        if (toCancel != null) {
            Bus b = getBusById(toCancel.getBusId());
            if (b != null) b.cancelSeat(toCancel.getSeatNo());
            bookings.remove(toCancel);
            save();
            return true;
        }
        return false;
    }

    private void initSampleBuses() {
        buses.add(new Bus("BUS101", "Delhi", "Jaipur", "08:00 AM", 500.0, 40));
        buses.add(new Bus("BUS202", "Delhi", "Agra", "09:30 AM", 400.0, 35));
        buses.add(new Bus("BUS303", "Delhi", "Lucknow", "07:00 AM", 600.0, 45));
        buses.add(new Bus("BUS404", "Jaipur", "Udaipur", "10:00 AM", 550.0, 40));
        buses.add(new Bus("BUS505", "Agra", "Lucknow", "11:30 AM", 700.0, 50));
        buses.add(new Bus("BUS606", "Delhi", "Chandigarh", "06:00 AM", 650.0, 55));
        buses.add(new Bus("BUS707", "Lucknow", "Varanasi", "07:30 AM", 800.0, 60));
        buses.add(new Bus("BUS808", "Delhi", "Mumbai", "05:30 AM", 1200.0, 70));
        save();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            Object[] data = (Object[]) ois.readObject();
            buses = (List<Bus>) data[0];
            bookings = (List<Booking>) data[1];
        } catch (Exception ignored) {}
    }

    private void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(new Object[]{buses, bookings});
        } catch (Exception e) {
            System.err.println("Error saving data");
        }
    }
}

// ---------- MAIN SYSTEM UI ----------

public class BusBookingSystem extends JFrame {
    private final BusService service = new BusService();
    private JTable busTable, bookingTable;
    private JTextField txtPassenger, txtSeat, txtBookingId;

    public BusBookingSystem() {
        setTitle("🚌 Bus Booking System");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top panel with logout button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLogout = new JButton("Logout");
        topPanel.add(btnLogout);
        add(topPanel, BorderLayout.NORTH);

        btnLogout.addActionListener(e -> {
            dispose();  // close current window
            new LoginFrame().setVisible(true);  // reopen login window
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Available Buses", createBusPanel());
        tabs.add("Bookings", createBookingPanel());
        add(tabs);
    }

    private JPanel createBusPanel() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = {"Bus ID", "From", "To", "Time", "Fare", "Seats"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        busTable = new JTable(model);
        refreshBusTable();

        JPanel form = new JPanel(new FlowLayout());
        txtPassenger = new JTextField(10);
        txtSeat = new JTextField(3);
        JButton btnBook = new JButton("Book Seat");

        btnBook.addActionListener(e -> {
            int row = busTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a bus first!");
                return;
            }
            String busId = (String) busTable.getValueAt(row, 0);
            String passenger = txtPassenger.getText().trim();
            int seat;
            try {
                seat = Integer.parseInt(txtSeat.getText());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid seat number!");
                return;
            }
            if (service.makeBooking(passenger, busId, seat)) {
                JOptionPane.showMessageDialog(this, "Seat booked successfully!");
                refreshBusTable();
                refreshBookingTable();
            } else {
                JOptionPane.showMessageDialog(this, "Seat not available / invalid details!");
            }
        });

        form.add(new JLabel("Passenger:"));
        form.add(txtPassenger);
        form.add(new JLabel("Seat No:"));
        form.add(txtSeat);
        form.add(btnBook);

        p.add(new JScrollPane(busTable), BorderLayout.CENTER);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createBookingPanel() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = {"Booking ID", "Passenger", "Bus ID", "Seat", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = new JTable(model);
        refreshBookingTable();

        JPanel cancelPanel = new JPanel(new FlowLayout());
        txtBookingId = new JTextField(12);
        JButton btnCancel = new JButton("Cancel Booking");
        btnCancel.addActionListener(e -> {
            String id = txtBookingId.getText().trim();
            if (service.cancelBooking(id)) {
                JOptionPane.showMessageDialog(this, "Booking cancelled!");
                refreshBookingTable();
                refreshBusTable();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Booking ID!");
            }
        });

        cancelPanel.add(new JLabel("Booking ID:"));
        cancelPanel.add(txtBookingId);
        cancelPanel.add(btnCancel);

        p.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        p.add(cancelPanel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshBusTable() {
        DefaultTableModel model = (DefaultTableModel) busTable.getModel();
        model.setRowCount(0);
        for (Bus b : service.getBuses()) {
            model.addRow(new Object[]{
                    b.getBusId(), b.getFrom(), b.getTo(), b.getTime(),
                    b.getFare(), b.getAvailableSeats()
            });
        }
    }

    private void refreshBookingTable() {
        DefaultTableModel model = (DefaultTableModel) bookingTable.getModel();
        model.setRowCount(0);
        for (Booking bk : service.getBookings()) {
            model.addRow(new Object[]{
                    bk.getBookingId(), bk.getPassenger(),
                    bk.getBusId(), bk.getSeatNo(), bk.getDate()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}

// ---------- LOGIN + REGISTER ----------

class LoginFrame extends JFrame {
    private final UserService userService = new UserService();
    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginFrame() {
        setTitle("Login / Register - Bus Booking System");
        setSize(420, 280);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("🚌 Welcome to Bus Booking System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblTitle, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));

        txtUser = new JTextField();
        txtPass = new JPasswordField();
        panel.add(new JLabel("Username:"));
        panel.add(txtUser);
        panel.add(new JLabel("Password:"));
        panel.add(txtPass);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRegister = new JButton("Register");
        JButton btnLogin = new JButton("Login");
        btnRow.add(btnRegister);
        btnRow.add(btnLogin);

        add(panel, BorderLayout.CENTER);
        add(btnRow, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> loginAction());
        btnRegister.addActionListener(e -> openRegisterDialog());

        setVisible(true);
    }

    private void loginAction() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());

        if (userService.validate(user, pass)) {
            JOptionPane.showMessageDialog(this, "Login Successful!");
            dispose();
            new BusBookingSystem().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password!");
        }
    }

    private void openRegisterDialog() {
        RegisterDialog dialog = new RegisterDialog(this, userService);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            JOptionPane.showMessageDialog(this, "Registered & Logged in!");
            dispose();
            new BusBookingSystem().setVisible(true);
        }
    }
}

class RegisterDialog extends JDialog {
    private final UserService userService;
    private JTextField txtUser;
    private JPasswordField txtPass, txtConfirm;
    private boolean success = false;

    public RegisterDialog(JFrame parent, UserService userService) {
        super(parent, "Register", true);
        this.userService = userService;

        setSize(420, 280);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("Create a new account", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        add(lblTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        txtUser = new JTextField();
        txtPass = new JPasswordField();
        txtConfirm = new JPasswordField();

        form.add(new JLabel("Username:"));
        form.add(txtUser);
        form.add(new JLabel("Password:"));
        form.add(txtPass);
        form.add(new JLabel("Confirm Password:"));
        form.add(txtConfirm);

        JButton btnCancel = new JButton("Cancel");
        JButton btnRegister = new JButton("Register");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(btnCancel);
        actions.add(btnRegister);

        add(form, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dispose());
        btnRegister.addActionListener(e -> doRegister());
    }

    private void doRegister() {
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());
        String c = new String(txtConfirm.getPassword());

        if (u.isEmpty() || p.isEmpty() || c.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }
        if (!p.equals(c)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }
        if (u.length() < 3) {
            JOptionPane.showMessageDialog(this, "Username must be at least 3 characters.");
            return;
        }
        if (p.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.");
            return;
        }
        boolean ok = userService.register(u, p);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Username already exists. Try another.");
            return;
        }
        success = true;
        dispose();
    }

    public boolean isSuccess() { return success; }
}