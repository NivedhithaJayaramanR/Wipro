import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

public class SmartStayHotelApp {

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;

        do {
            System.out.println("\n===== SMARTSTAY HOTEL MANAGEMENT =====");
            System.out.println("1. Add Room");
            System.out.println("2. View All Rooms");
            System.out.println("3. View Available Rooms");
            System.out.println("4. Book Room");
            System.out.println("5. Check Out");
            System.out.println("6. View All Bookings");
            System.out.println("7. View Total Revenue");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    addRoom();
                    break;
                case 2:
                    viewAllRooms();
                    break;
                case 3:
                    viewAvailableRooms();
                    break;
                case 4:
                    bookRoom();
                    break;
                case 5:
                    checkOut();
                    break;
                case 6:
                    viewAllBookings();
                    break;
                case 7:
                    viewTotalRevenue();
                    break;
                case 8:
                    System.out.println("Exiting... Thank you for using SmartStay!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter between 1-8.");
            }

        } while (choice != 8);
    }

    // ---------- Utility input methods ----------

    private static int readInt() {
        while (true) {
            try {
                String s = sc.nextLine();
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            try {
                String s = sc.nextLine();
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid amount: ");
            }
        }
    }

    private static LocalDate readDate() {
        while (true) {
            try {
                String s = sc.nextLine(); // format: yyyy-mm-dd
                return LocalDate.parse(s);
            } catch (Exception e) {
                System.out.print("Enter date in format YYYY-MM-DD: ");
            }
        }
    }

    // ---------- 1. Add Room ----------

    private static void addRoom() {
        System.out.println("\n--- Add New Room ---");

        System.out.print("Enter Room Number: ");
        int roomNo = readInt();

        System.out.print("Enter Room Type (Single/Double/Deluxe/Suite): ");
        String type = sc.nextLine();

        System.out.print("Enter Price per Night: ");
        double price = readDouble();

        String sql = "INSERT INTO rooms (room_no, type, price, status) VALUES (?, ?, ?, 'Available')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, roomNo);
            ps.setString(2, type);
            ps.setDouble(3, price);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Room added successfully!");
            } else {
                System.out.println("Failed to add room.");
            }

        } catch (SQLException e) {
            System.out.println("Error adding room: " + e.getMessage());
        }
    }

    // ---------- 2. View All Rooms ----------

    private static void viewAllRooms() {
        System.out.println("\n--- All Rooms ---");

        String sql = "SELECT * FROM rooms ORDER BY room_no";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-8s %-10s %-10s %-10s%n",
                    "RoomNo", "Type", "Price", "Status");
            System.out.println("----------------------------------------");

            boolean found = false;
            while (rs.next()) {
                found = true;
                int roomNo = rs.getInt("room_no");
                String type = rs.getString("type");
                double price = rs.getDouble("price");
                String status = rs.getString("status");

                System.out.printf("%-8d %-10s %-10.2f %-10s%n",
                        roomNo, type, price, status);
            }

            if (!found) {
                System.out.println("No rooms found.");
            }

        } catch (SQLException e) {
            System.out.println("Error fetching rooms: " + e.getMessage());
        }
    }

    // ---------- 3. View Available Rooms ----------

    private static void viewAvailableRooms() {
        System.out.println("\n--- Available Rooms ---");

        String sql = "SELECT * FROM rooms WHERE status = 'Available' ORDER BY room_no";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-8s %-10s %-10s %-10s%n",
                    "RoomNo", "Type", "Price", "Status");
            System.out.println("----------------------------------------");

            boolean found = false;
            while (rs.next()) {
                found = true;
                int roomNo = rs.getInt("room_no");
                String type = rs.getString("type");
                double price = rs.getDouble("price");
                String status = rs.getString("status");

                System.out.printf("%-8d %-10s %-10.2f %-10s%n",
                        roomNo, type, price, status);
            }

            if (!found) {
                System.out.println("No available rooms right now.");
            }

        } catch (SQLException e) {
            System.out.println("Error fetching available rooms: " + e.getMessage());
        }
    }

    // ---------- 4. Book Room ----------

    private static void bookRoom() {
        System.out.println("\n--- Book Room ---");

        System.out.print("Enter Guest Name: ");
        String guestName = sc.nextLine();

        System.out.print("Enter Room Number to Book: ");
        int roomNo = readInt();

        // Check if room is available
        String checkSql = "SELECT price, status FROM rooms WHERE room_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement checkPs = con.prepareStatement(checkSql)) {

            checkPs.setInt(1, roomNo);
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Room not found!");
                return;
            }

            double pricePerNight = rs.getDouble("price");
            String status = rs.getString("status");

            if (!"Available".equalsIgnoreCase(status)) {
                System.out.println("Room is not available for booking.");
                return;
            }

            System.out.print("Enter Check-in Date (YYYY-MM-DD): ");
            LocalDate checkIn = readDate();

            System.out.print("Enter Check-out Date (YYYY-MM-DD): ");
            LocalDate checkOut = readDate();

            if (!checkOut.isAfter(checkIn)) {
                System.out.println("Check-out date must be after check-in date.");
                return;
            }

            long days = ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalAmount = days * pricePerNight;

            // Insert booking
            String bookingSql = "INSERT INTO bookings (guest_name, room_no, check_in, check_out, total_amount) VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement bookPs = con.prepareStatement(bookingSql)) {
                bookPs.setString(1, guestName);
                bookPs.setInt(2, roomNo);
                bookPs.setDate(3, Date.valueOf(checkIn));
                bookPs.setDate(4, Date.valueOf(checkOut));
                bookPs.setDouble(5, totalAmount);

                int rows = bookPs.executeUpdate();

                if (rows > 0) {
                    // Update room status to Booked
                    String updateRoomSql = "UPDATE rooms SET status = 'Booked' WHERE room_no = ?";
                    try (PreparedStatement updatePs = con.prepareStatement(updateRoomSql)) {
                        updatePs.setInt(1, roomNo);
                        updatePs.executeUpdate();
                    }

                    System.out.println("Room booked successfully!");
                    System.out.println("Total nights: " + days);
                    System.out.println("Total amount: " + totalAmount);
                } else {
                    System.out.println("Failed to book room.");
                }

            }

        } catch (SQLException e) {
            System.out.println("Error while booking room: " + e.getMessage());
        }
    }

    // ---------- 5. Check Out (Free the Room) ----------

    private static void checkOut() {
        System.out.println("\n--- Check Out ---");
        System.out.print("Enter Room Number to Check Out: ");
        int roomNo = readInt();

        String sqlCheck = "SELECT status FROM rooms WHERE room_no = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement checkPs = con.prepareStatement(sqlCheck)) {

            checkPs.setInt(1, roomNo);
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Room not found!");
                return;
            }

            String status = rs.getString("status");
            if ("Available".equalsIgnoreCase(status)) {
                System.out.println("Room is already available. No need to check out.");
                return;
            }

            String sqlUpdate = "UPDATE rooms SET status = 'Available' WHERE room_no = ?";
            try (PreparedStatement updatePs = con.prepareStatement(sqlUpdate)) {
                updatePs.setInt(1, roomNo);
                int rows = updatePs.executeUpdate();
                if (rows > 0) {
                    System.out.println("Check-out successful. Room is now available.");
                } else {
                    System.out.println("Failed to update room status.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error during check-out: " + e.getMessage());
        }
    }

    // ---------- 6. View All Bookings ----------

    private static void viewAllBookings() {
        System.out.println("\n--- All Bookings ---");

        String sql = "SELECT * FROM bookings ORDER BY booking_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-10s %-15s %-8s %-12s %-12s %-12s%n",
                    "BookingID", "Guest", "RoomNo", "CheckIn", "CheckOut", "Amount");
            System.out.println("------------------------------------------------------------------");

            boolean found = false;
            while (rs.next()) {
                found = true;
                int id = rs.getInt("booking_id");
                String guestName = rs.getString("guest_name");
                int roomNo = rs.getInt("room_no");
                Date checkIn = rs.getDate("check_in");
                Date checkOut = rs.getDate("check_out");
                double amount = rs.getDouble("total_amount");

                System.out.printf("%-10d %-15s %-8d %-12s %-12s %-12.2f%n",
                        id, guestName, roomNo, checkIn.toString(), checkOut.toString(), amount);
            }

            if (!found) {
                System.out.println("No bookings found.");
            }

        } catch (SQLException e) {
            System.out.println("Error fetching bookings: " + e.getMessage());
        }
    }

    // ---------- 7. View Total Revenue ----------

    private static void viewTotalRevenue() {
        System.out.println("\n--- Total Revenue ---");

        String sql = "SELECT IFNULL(SUM(total_amount), 0) AS revenue FROM bookings";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                double revenue = rs.getDouble("revenue");
                System.out.printf("Total Revenue from all bookings: %.2f%n", revenue);
            }

        } catch (SQLException e) {
            System.out.println("Error calculating revenue: " + e.getMessage());
        }
    }
}
