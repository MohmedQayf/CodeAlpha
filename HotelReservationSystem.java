import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class HotelReservationSystem {
    static class Room {
        String id;
        String type; // Standard, Deluxe, Suite
        double pricePerNight;

        Room(String id, String type, double price) {
            this.id = id; this.type = type; this.pricePerNight = price;
        }
    }

    static class Booking {
        String bookingId;
        String roomId;
        String guestName;
        LocalDate checkIn;
        LocalDate checkOut;

        Booking(String bookingId, String roomId, String guestName, LocalDate checkIn, LocalDate checkOut) {
            this.bookingId = bookingId; this.roomId = roomId; this.guestName = guestName;
            this.checkIn = checkIn; this.checkOut = checkOut;
        }
    }

    static List<Room> rooms = new ArrayList<>();
    static List<Booking> bookings = new ArrayList<>();
    static final String BFILE = "bookings.csv";
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        initSampleRooms();
        loadBookings();
        while (true) {
            showMenu();
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": searchRooms(); break;
                case "2": bookRoom(); break;
                case "3": cancelBooking(); break;
                case "4": viewBookings(); break;
                case "5": saveBookings(); break;
                case "6": loadBookings(); break;
                case "7": System.out.println("Exiting..."); return;
                default: System.out.println("Invalid choice."); break;
            }
        }
    }

    static void showMenu() {
        System.out.println("\n--- Hotel Reservation System ---");
        System.out.println("1. Search rooms by type & availability");
        System.out.println("2. Book a room");
        System.out.println("3. Cancel a booking (bookingId)");
        System.out.println("4. View all bookings");
        System.out.println("5. Save bookings to file (" + BFILE + ")");
        System.out.println("6. Load bookings from file (" + BFILE + ")");
        System.out.println("7. Exit");
        System.out.print("Choose: ");
    }

    static void initSampleRooms() {
        if (!rooms.isEmpty()) return;
        rooms.add(new Room("R101", "Standard", 2000));
        rooms.add(new Room("R102", "Standard", 2000));
        rooms.add(new Room("R201", "Deluxe", 3500));
        rooms.add(new Room("R202", "Deluxe", 3500));
        rooms.add(new Room("R301", "Suite", 6000));
    }

    static void searchRooms() {
        System.out.print("Enter room type (Standard/Deluxe/Suite) or leave empty for any: ");
        String type = sc.nextLine().trim();
        System.out.print("Enter check-in date (yyyy-MM-dd) or leave empty: ");
        String in = sc.nextLine().trim();
        System.out.print("Enter check-out date (yyyy-MM-dd) or leave empty: ");
        String out = sc.nextLine().trim();

        LocalDate ci = null, co = null;
        try {
            if (!in.isEmpty()) ci = LocalDate.parse(in);
            if (!out.isEmpty()) co = LocalDate.parse(out);
            if (ci != null && co != null && !co.isAfter(ci)) { System.out.println("Check-out must be after check-in."); return; }
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format."); return;
        }

        System.out.println("\nAvailable rooms:");
        for (Room r : rooms) {
            if (!type.isEmpty() && !r.type.equalsIgnoreCase(type)) continue;
            boolean available = isRoomAvailable(r.id, ci, co);
            System.out.printf("%s | %s | %.2f | %s\n", r.id, r.type, r.pricePerNight, available ? "Available" : "Booked");
        }
    }

    static boolean isRoomAvailable(String roomId, LocalDate ci, LocalDate co) {
        if (ci == null || co == null) return true; // if no dates given, show all
        for (Booking b : bookings) {
            if (!b.roomId.equals(roomId)) continue;
            // overlap if ci < b.checkOut && co > b.checkIn
            if ( (ci.isBefore(b.checkOut)) && (co.isAfter(b.checkIn)) ) return false;
        }
        return true;
    }

    static void bookRoom() {
        System.out.print("Enter desired room id (e.g., R101) or type 'search' to find: ");
        String rid = sc.nextLine().trim();
        if (rid.equalsIgnoreCase("search")) { searchRooms(); System.out.print("Enter room id to book: "); rid = sc.nextLine().trim(); }
        Room selected = null;
        for (Room r : rooms) if (r.id.equalsIgnoreCase(rid)) { selected = r; break; }
        if (selected == null) { System.out.println("Room not found."); return; }

        System.out.print("Guest name: ");
        String guest = sc.nextLine().trim();
        System.out.print("Check-in (yyyy-MM-dd): ");
        String in = sc.nextLine().trim();
        System.out.print("Check-out (yyyy-MM-dd): ");
        String out = sc.nextLine().trim();

        LocalDate ci, co;
        try {
            ci = LocalDate.parse(in); co = LocalDate.parse(out);
            if (!co.isAfter(ci)) { System.out.println("Check-out must be after check-in."); return; }
        } catch (DateTimeParseException e) { System.out.println("Invalid date."); return; }

        if (!isRoomAvailable(selected.id, ci, co)) { System.out.println("Room not available for those dates."); return; }

        String bookingId = "B" + (System.currentTimeMillis() % 100000); // simple unique-ish id
        Booking b = new Booking(bookingId, selected.id, guest, ci, co);
        bookings.add(b);
        System.out.println("Booked! Booking ID: " + bookingId + ". Total nights: " + (co.toEpochDay() - ci.toEpochDay()) );
    }

    static void cancelBooking() {
        System.out.print("Enter booking ID to cancel: ");
        String id = sc.nextLine().trim();
        Booking found = null;
        for (Booking b : bookings) if (b.bookingId.equals(id)) { found = b; break; }
        if (found == null) { System.out.println("Booking not found."); return; }
        bookings.remove(found);
        System.out.println("Booking " + id + " cancelled.");
    }

    static void viewBookings() {
        if (bookings.isEmpty()) { System.out.println("No bookings."); return; }
        System.out.println("\n--- Current Bookings ---");
        for (Booking b : bookings) {
            System.out.printf("%s | Room %s | %s | %s -> %s\n", b.bookingId, b.roomId, b.guestName, b.checkIn, b.checkOut);
        }
    }

    static void saveBookings() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BFILE))) {
            for (Booking b : bookings) {
                // bookingId,roomId,guestName,checkIn,checkOut
                pw.println(escape(b.bookingId) + "," + escape(b.roomId) + "," + escape(b.guestName) + "," + b.checkIn + "," + b.checkOut);
            }
            System.out.println("Bookings saved to " + BFILE);
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    static void loadBookings() {
        bookings.clear();
        File f = new File(BFILE);
        if (!f.exists()) { System.out.println("No bookings file found (" + BFILE + ")."); return; }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", 5);
                if (parts.length < 5) continue;
                String bid = unescape(parts[0]);
                String rid = unescape(parts[1]);
                String guest = unescape(parts[2]);
                LocalDate ci = LocalDate.parse(parts[3]);
                LocalDate co = LocalDate.parse(parts[4]);
                bookings.add(new Booking(bid, rid, guest, ci, co));
            }
            System.out.println("Loaded " + bookings.size() + " bookings from " + BFILE);
        } catch (IOException e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }

    static String escape(String s) {
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
    static String unescape(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) s = s.substring(1, s.length()-1).replace("\"\"", "\"");
        return s;
    }
}
