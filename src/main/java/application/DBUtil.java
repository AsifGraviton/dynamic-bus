package application;

import java.sql.*;

public class DBUtil {
    private static final String DB_URL = "jdbc:sqlite:bus_schedule.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void init() {
        try (Connection conn = connect();
             Statement st = conn.createStatement()) {

            st.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "role TEXT NOT NULL)");

            // MODIFIED: Removed driver_number column
            st.executeUpdate("CREATE TABLE IF NOT EXISTS buses (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "bus_number TEXT NOT NULL, " +
                    "departure_time TEXT NOT NULL, " +
                    "from_place TEXT NOT NULL, " +
                    "to_place TEXT NOT NULL, " +
                    "day_type TEXT NOT NULL, " +
                    "trip_for TEXT NOT NULL, " +
                    "driver_name TEXT NOT NULL)");

            // MODIFIED: Removed bus_assigned column
            st.executeUpdate("CREATE TABLE IF NOT EXISTS drivers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "driver_name TEXT NOT NULL, " +
                    "phone_number TEXT NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            // NEW: Notifications table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS notifications (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "message TEXT NOT NULL, " +
                    "notification_type TEXT NOT NULL, " +
                    "bus_number TEXT, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "is_active INTEGER DEFAULT 1)");

            // seed users
            PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement ins = conn.prepareStatement("INSERT INTO users(username,password,role) VALUES (?,?,?)");
                ins.setString(1, "admin"); ins.setString(2, "admin123"); ins.setString(3, "admin"); ins.executeUpdate();
                ins.setString(1, "student"); ins.setString(2, "student123"); ins.setString(3, "student"); ins.executeUpdate();
                ins.setString(1, "driver"); ins.setString(2, "driver123"); ins.setString(3, "driver"); ins.executeUpdate();
                ins.close();
            }
            rs.close();
            ps.close();

            // Seed drivers if empty
            ps = conn.prepareStatement("SELECT COUNT(*) FROM drivers");
            rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement insD = conn.prepareStatement(
                        "INSERT INTO drivers (driver_name, phone_number) VALUES (?,?)");
                String[][] drivers = {
                        {"Md Azizul Hoq", "01719204164"},
                        {"Md.jahangir", "01842991317"},
                        {"Md. Zulfiqar", "01736674333"},
                        {"Md Imran", "01714625255"},
                        {"Md. Reajul", "01735562782"},
                        {"Md. Rashidul", "01719749687"},
                        {"Md delowar", "01717314553"},
                        {"Md.Nur Islam", "01796055061"},
                        {"Md. Alam Mia", "01924145062"},
                        {"Md. Abdur Razzak", "01725741711"},
                        {"Md.Robiul", "01737802257"},
                        {"Md Sarowar", "01710718724"},
                        {"Md Aminul", "01784972841"},
                        {"Md. Johurul Islam", "0174555567"},
                        {"Md. Azizur Rahman", "017144229605"}
                };
                for (String[] driver : drivers) {
                    insD.setString(1, driver[0]);
                    insD.setString(2, driver[1]);
                    insD.executeUpdate();
                }
                insD.close();
            }
            rs.close();
            ps.close();

            // seed buses (only if empty) - MODIFIED: Removed driver_number column
            ps = conn.prepareStatement("SELECT COUNT(*) FROM buses");
            rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement insB = conn.prepareStatement(
                        "INSERT INTO buses (bus_number, departure_time, from_place, to_place, day_type, trip_for, driver_name) VALUES (?,?,?,?,?,?,?)");
                String[][] data = {
                        {"Bus 17", "6:40 AM", "Campus", "BoroMath", "Weekday", "Student", "Md Azizul Hoq"},
                        {"Bus 17", "7:50 AM", "Balubari", "Campus", "Weekday", "Student", "Md Azizul Hoq"},
                        {"Bus 4,20", "8:00 AM", "Campus", "BoroMath", "Weekday", "Student", "Md.jahangir,Md Azizul"},
                        {"Bus 4,20", "8:20 AM", "Balubari", "Campus", "Weekday", "Stuff", "Md.jahangir,Md Azizul"},
                        {"Bus 8,13", "8:00 AM", "Campus", "BoroMath", "Weekday", "Student", "Md. Zulfiqar,Md Imran"},
                        {"Bus 8", "8:15 AM", "Campus", "BoroMath", "Weekday", "Stuff", "Md. Zulfiqar"},
                        {"Micro-Bus 1,2,3,5", "8:00 AM", "Campus", "BoroMath", "Weekday", "Teacher", "Md. Reajul,Md. Rashidul,Md delowar,Md.Nur Islam"},
                        {"Micro-Bus 1,2,3,5", "8:30 AM", "Own Root", "Campus", "Weekday", "Teacher", "Md. Reajul,Md. Rashidul,Md delowar,Md.Nur Islam"},
                        {"Bus 11", "8:15 AM", "Campus", "10-Miles", "Weekday", "Student", "Md. Alam Mia"},
                        {"Bus 11", "8:45 AM", "10-miles", "Campus", "Weekday", "Student", "Md. Alam Mia"},
                        {"Bus 17,18", "8:30 AM", "Campus", "BoroMath", "Weekday", "Student", "Md.jahangir,Md. Abdur Razzak"},
                        {"Bus 17,18", "9:00 AM", "BoroMath", "Campus", "Weekday", "Student", "Md.jahangir,Md. Abdur Razzak"},
                        {"Bus 5,8,19", "9:00 AM", "Campus", "BoroMath", "Weekday", "Student", "Md. Nur Islam,Md. Zulfiqar,Md.Robiul"},
                        {"Bus 5,8,19,Ditol-1", "9:30 AM", "BoroMath", "Campus", "Weekday", "Student", "Md. Nur Islam,Md. Zulfiqar,Md.Robiul,Md Aminul"},
                        {"Bus 5,21", "9:30 AM", "Campus", "BoroMath", "Weekday", "Student", "Md Sarowar,Md Imran"},
                        {"Bus 5,21", "10:00 AM", "BoroMath", "Campus", "Weekday", "Student", "Md Sarowar,Md Imran"},
                        {"Bus 8,19,Ditol-2", "10:00 AM", "Campus", "BoroMath", "Weekday", "Student", "Md. Zulfiqar,Md.Robiul,Md. Johurul"},
                        {"Bus 8,19,Ditol-2", "10:30 AM", "BoroMath", "Campus", "Weekday", "Student", "Md. Zulfiqar,Md.Robiul,Md. Johurul"},
                        {"Bus 13,20", "10:30 AM", "Campus", "BoroMath", "Weekday", "Student", "Md Imran,Md Azizul"},
                        {"Bus 13,20", "11:00 AM", "BoroMath", "Campus", "Weekday", "Student", "Md Imran,Md Azizul"},
                        {"Bus 17,Ditol-1", "11:00 AM", "Campus", "BoroMath", "Weekday", "Student", "Md.jahangir,Md Aminul"},
                        {"Ditol-1", "11:15 AM", "Terminal", "Campus", "Weekday", "Student", "Md Aminul"},
                        {"Bus 17", "11:30 AM", "BoroMath", "Campus", "Weekday", "Student", "Md.jahangir"},
                        {"Bus 18,21", "11:30 AM", "Campus", "BoroMath", "Weekday", "Student", "Md. Abdur,Md Imran"},
                        {"Bus 18,21", "12:00 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Abdur,Md Imran"},
                        {"Bus 19,20", "12:00 PM", "Campus", "BoroMath", "Weekday", "Student", "Md.Robiul,Md Azizul"},
                        {"Bus 19,20", "12:30 PM", "BoroMath", "Campus", "Weekday", "Student", "Md.Robiul,Md Azizul"},
                        {"Bus 15,17", "12:30 PM", "Campus", "BoroMath", "Weekday", "Student", "Md Sarowar,Md.jahangir"},
                        {"Bus 15,17", "1:00 PM", "BoroMath", "Campus", "Weekday", "Student", "Md Sarowar,Md.jahangir"},
                        {"Bus 18", "1:00 PM", "Campus", "BoroMath", "Weekday", "Student", "Md. Abdur Razzak"},
                        {"Bus 21,Ditol-2", "1:30 PM", "BoroMath", "Campus", "Weekday", "Student", "Md Imran,Md. Johurul"},
                        {"Bus 18", "2:00 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Abdur Razzak"},
                        {"Bus 11", "1:15 PM", "Campus", "10-miles", "Weekday", "Student", "Md. Alam Mia"},
                        {"Bus 11", "2:15 PM", "10-miles", "Campus", "Weekday", "Student", "Md. Alam Mia"},
                        {"Bus 8,13,19", "2:00 PM", "Campus", "BoroMath", "Weekday", "Student", "Md. Zulfiqar,Md Imran ,Md.Robiul"},
                        {"Bus 13", "2:15 PM", "Terminal", "Campus", "Weekday", "Student", "Md Imran "},
                        {"Bus 8,19", "2:30 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Zulfiqar,Md.Robiul"},
                        {"Bus 15,Ditol-1", "2:30 PM", "Campus", "BoroMath", "Weekday", "Student", "Md Sarowar,Md Aminul"},
                        {"Ditol-1", "3:00 PM", "BoroMath", "Campus", "Weekday", "Student", "Md Aminul"},
                        {"Bus 15", "3:00 PM", "Terminal", "Campus", "Weekday", "Student", "Md Sarowar"},
                        {"Bus 17,20", "3:00 PM", "Campus", "BoroMath", "Weekday", "Student", "Md.jahangir,Md Azizul Hoq"},
                        {"Bus 17,20", "3:30 PM", "BoroMath", "Campus", "Weekday", "Student", "Md.jahangir,Md Azizul Hoq"},
                        {"Bus 18,21", "3:30 PM", "Campus", "BoroMath", "Weekday", "Student", "Md. Abdur Razzak,Md Imran"},
                        {"Bus 18,21", "4:00 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Abdur Razzak,Md Imran"},
                        {"Bus 11,13,15", "4:00 PM", "Campus", "BoroMath", "Weekday", "Student", "Md. Alam Mia,Md Imran,Md Sarowar"},
                        {"Bus 11,13,15", "4:30 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Alam Mia,Md Imran,Md Sarowar"},
                        {"Bus 18,Ditol-2", "4:30 PM", "Campus", "BoroMath", "Weekday", "Student", "Md. Abdur Razzak,Md. Johurul Islam"},
                        {"Bus 20", "4:30 PM", "Campus", "Terminal", "Weekday", "Student", "Md Azizul Hoq"},
                        {"Ditol-2", "5:00 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Johurul Islam"},
                        {"Bus 12", "5:05 PM", "Campus", "10-miles", "Weekday", "Student", "Md. Azizur Rahman"},
                        {"Bus 12", "6:00 PM", "10-miles", "Campus", "Weekday", "Student", "Md. Azizur Rahman"},
                        {"Bus 17,21,Ditol-1", "5:05 PM", "Campus", "BoroMath", "Weekday", "Student", "Md.jahangir,Md Imran,Md Aminul"},
                        {"Bus 17,21,Ditol-1", "5:30 PM", "BoroMath", "Campus", "Weekday", "Student", "Md.jahangir,Md Imran,Md Aminul"},
                        {"Micro-Bus 1,2,3,5", "5:05 PM", "Campus", "BoroMath", "Weekday", "Teacher", "Md. Reajul,Md. Rashidul,Md delowar,Md. Nur Islam"},
                        {"Bus5", "6:00 PM", "BoroMath", "Campus", "Weekday", "Teacher", "Md. Nur Islam"},
                        {"Bus 4,19", "5:10 PM", "Campus", "BoroMath", "Weekday", "Stuff", "Md.jahangir,Md.Robiul"},
                        {"Bus 8", "5:15 PM", "Campus", "BoroMath", "Weekday", "Student", "Md. Zulfiqar Ali (Vuttu)"},
                        {"Bus 8,15", "6:00 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Zulfiqar Ali,Md Sarowar"},
                        {"Bus 11,19,21", "6:30 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Zulfiqar Ali,Md Sarowar,Md Imran"},
                        {"Bi-2,Sh.vi-1,4", "6:10 PM", "Campus", "BoroMath", "Weekday", "Teacher", "Md. Rashidul,Md. Reajul,Md.jahangir"},
                        {"Bi-2,Sh.vi-1,4", "6:40 PM", "BoroMath", "Campus", "Weekday", "Teacher", "Md. Rashidul,Md. Reajul,Md.jahangir"},
                        {"Ditol-2", "6:30 PM", "Campus", "BoroMath", "Weekday", "Student", "Md. Johurul"},
                        {"Bus 8,15", "7:00 PM", "Campus", "BoroMath", "Weekday", "Student", "Md. Zulfiqar Ali,Md Sarowar"},
                        {"Bus 20,Dito-1", "7:00 PM", "Campus", "BoroMath", "Weekday", "Student", "Md Azizul Hoq,Md Aminul"},
                        {"Bus 19,21", "7:30 PM", "Campus", "BoroMath", "Weekday", "Student", "Md Sarowar,Md Imran"},
                        {"Ditol-1", "8:00 PM", "Campus", "BoroMath", "Weekday", "Student", "Md Aminul"},
                        {"Bus 2,19", "8:00 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Rashidul,Md.Robiul"},
                        {"Bus 21,Ditol-2", "8:30 PM", "BoroMath", "Campus", "Weekday", "Student", "Md. Rashidul,Md.Robiul"},
                        {"Ditol-2", "8:30 PM", "Campus", "BRTC-Dipo", "Weekday", "Student", "Md. Johurul Islam"},
                        {"Ditol-1", "9:00 PM", "Campus", "BRTC-Dipo", "Weekday", "Student", "Md Aminul"},
                        {"Bus 5", "9:00 AM", "Campus", "BoroMath", "Friday", "Teacher", "Md. Nur Islam "},
                        {"Bus 5", "11:00 AM", "BoroMath", "Campus", "Friday", "Teacher", "Md. Nur Islam "},
                        {"Bus 5,8", "9:00 AM", "Campus", "BoroMath", "Friday", "Stuff", "Md. Nur Islam,Md. Zulfiqar "},
                        {"Bus 5,8", "11:00 AM", "BoroMath", "Campus", "Friday", "Stuff", "Md. Nur Islam,Md. Zulfiqar "},
                        {"Bus 15", "9:00 AM", "Campus", "BoroMath", "Friday", "Student", "Md Sarowar"},
                        {"Bus 15", "11:00 AM", "BoroMath", "Campus", "Friday", "Student", "Md Sarowar"},
                        {"Bus 15", "4:00 PM", "Campus", "BoroMath", "Saturday", "Stuff", "Md Sarowar"},
                        {"Bus 5", "6:00 PM", "BoroMath", "Campus", "Saturday", "Teacher", "Md. Nur Islam "},
                        {"Bus 17,18,21", "4:00 PM", "Campus", "BoroMath", "Saturday", "Student", "Md.jahangir,Md. Abdur Razzak,Md Imran"},
                        {"Bus 17,18,21", "7:00 PM", "BoroMath", "Campus", "Saturday", "Student", "Md.jahangir,Md. Abdur Razzak,Md Imran"},
                        {"Bus 19,20", "6:00 PM", "Campus", "BoroMath", "Saturday", "Student", "Md.Robiul ,Md Azizul Hoq"},
                        {"Bus 19,20", "8:00 PM", "BoroMath", "Campus", "Saturday", "Student", "Md.Robiul ,Md Azizul Hoq"},
                        {"Bus 5", "4:00 PM", "Campus", "BoroMath", "Tuesday", "Teacher", "Md. Nur Islam "},
                        {"Bus 5", "4:00 PM", "Campus", "BoroMath", "Tuesday", "Stuff", "Md. Nur Islam "},
                        {"Bus 5", "6:00 PM", "BoroMath", "Campus", "Tuesday", "Teacher", "Md. Nur Islam "},
                        {"Bus 5", "6:00 PM", "BoroMath", "Campus", "Tuesday", "Stuff", "Md. Nur Islam "},
                };
                for (String[] row : data) {
                    for (int i = 0; i < 7; i++) insB.setString(i + 1, row[i]);
                    insB.executeUpdate();
                }
                insB.close();
            }
            rs.close();
            ps.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Helper method to add notification automatically
    public static void addNotification(String message, String notificationType, String busNumber) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO notifications (message, notification_type, bus_number, is_active) VALUES (?,?,?,1)")) {
            ps.setString(1, message);
            ps.setString(2, notificationType);
            ps.setString(3, busNumber);
            ps.executeUpdate();
            System.out.println("Notification added: " + message);
        } catch (SQLException e) {
            System.err.println("Failed to add notification: " + e.getMessage());
            e.printStackTrace();
        }
    }
}