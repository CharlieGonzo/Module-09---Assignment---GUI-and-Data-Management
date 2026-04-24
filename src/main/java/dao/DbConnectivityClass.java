package dao;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Person;
import service.MyLogger;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data-access object for the H2 in-memory student database.
 *
 * @author Charles Gonzalez Jr
 */
public class DbConnectivityClass {
    private static final String DB_NAME = "CSC311_BD_TEMP";
    private static final String CONNECTION_URL =
            "jdbc:h2:mem:" + DB_NAME + ";MODE=MySQL;DATABASE_TO_UPPER=FALSE;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private final MyLogger lg = new MyLogger();
    private final ObservableList<Person> data = FXCollections.observableArrayList();

    public DbConnectivityClass() {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("H2 JDBC driver not found.", e);
        }
        connectToDatabase();
    }

    public ObservableList<Person> getData() {
        connectToDatabase();
        data.clear();
        String sql = "SELECT id, first_name, last_name, department, major, email, imageURL FROM users";
        try (Connection conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.isBeforeFirst()) lg.makeLog("No data");
            while (rs.next()) {
                data.add(new Person(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("department"),
                        rs.getString("major"),
                        rs.getString("email"),
                        rs.getString("imageURL")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    public boolean connectToDatabase() {
        boolean hasRegisteredUsers = false;
        String createTableSql = """
                CREATE TABLE IF NOT EXISTS users (
                    id         INT PRIMARY KEY AUTO_INCREMENT,
                    first_name VARCHAR(200) NOT NULL,
                    last_name  VARCHAR(200) NOT NULL,
                    department VARCHAR(200),
                    major      VARCHAR(200),
                    email      VARCHAR(200) NOT NULL UNIQUE,
                    imageURL   VARCHAR(200)
                )
                """;
        try (Connection conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createTableSql);
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next()) hasRegisteredUsers = rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasRegisteredUsers;
    }

    public void insertUser(Person person) {
        connectToDatabase();
        String sql = "INSERT INTO users (first_name, last_name, department, major, email, imageURL) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, person.getFirstName());
            ps.setString(2, person.getLastName());
            ps.setString(3, person.getDepartment());
            ps.setString(4, person.getMajor());
            ps.setString(5, person.getEmail());
            ps.setString(6, person.getImageURL());
            int row = ps.executeUpdate();
            if (row > 0) lg.makeLog("New user inserted successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void editUser(int id, Person p) {
        connectToDatabase();
        String sql = "UPDATE users SET first_name=?, last_name=?, department=?, major=?, email=?, imageURL=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getFirstName());
            ps.setString(2, p.getLastName());
            ps.setString(3, p.getDepartment());
            ps.setString(4, p.getMajor());
            ps.setString(5, p.getEmail());
            ps.setString(6, p.getImageURL());
            ps.setInt(7, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteRecord(Person person) {
        connectToDatabase();
        String sql = "DELETE FROM users WHERE id=?";
        try (Connection conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, person.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int retrieveId(Person p) {
        connectToDatabase();
        String sql = "SELECT id FROM users WHERE email=?";
        try (Connection conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getEmail());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    lg.makeLog(String.valueOf(id));
                    return id;
                }
            }
            throw new IllegalStateException("No user found with email: " + p.getEmail());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void queryUserByLastName(String name) {
        connectToDatabase();
        String sql = "SELECT * FROM users WHERE last_name = ?";
        try (Connection conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lg.makeLog("ID: " + rs.getInt("id")
                            + ", Name: " + rs.getString("first_name") + " " + rs.getString("last_name")
                            + ", Major: " + rs.getString("major")
                            + ", Department: " + rs.getString("department"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void listAllUsers() {
        connectToDatabase();
        String sql = "SELECT * FROM users";
        try (Connection conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lg.makeLog("ID: " + rs.getInt("id")
                        + ", Name: " + rs.getString("first_name") + " " + rs.getString("last_name")
                        + ", Department: " + rs.getString("department")
                        + ", Major: " + rs.getString("major")
                        + ", Email: " + rs.getString("email"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // CSV Import / Export
    // -------------------------------------------------------------------------

    /**
     * Exports all records to a CSV file.
     * Header row: id,first_name,last_name,department,major,email,imageURL
     *
     * @param file destination file
     * @return number of rows written
     */
    public int exportToCSV(File file) throws IOException {
        ObservableList<Person> records = getData();
        int count = 0;
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(file)))) {
            pw.println("id,first_name,last_name,department,major,email,imageURL");
            for (Person p : records) {
                pw.printf("%d,%s,%s,%s,%s,%s,%s%n",
                        p.getId(),
                        csvEscape(p.getFirstName()),
                        csvEscape(p.getLastName()),
                        csvEscape(p.getDepartment()),
                        csvEscape(p.getMajor()),
                        csvEscape(p.getEmail()),
                        csvEscape(p.getImageURL()));
                count++;
            }
        }
        return count;
    }

    /**
     * Imports records from a CSV file (skips the header row).
     * Duplicate emails are silently ignored.
     *
     * @param file source file
     * @return number of rows successfully imported
     */
    public int importFromCSV(File file) throws IOException {
        int count = 0;
        List<Person> toInsert = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length < 6) continue;
                // parts[0] is id from file — ignored; DB auto-increments
                String fn   = parts[1].trim();
                String ln   = parts[2].trim();
                String dept = parts[3].trim();
                String maj  = parts[4].trim();
                String em   = parts[5].trim();
                String url  = parts.length > 6 ? parts[6].trim() : "";
                toInsert.add(new Person(fn, ln, dept, maj, em, url));
            }
        }
        for (Person p : toInsert) {
            try {
                insertUser(p);
                count++;
            } catch (Exception ignored) {
                // duplicate email or other constraint — skip
            }
        }
        return count;
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
