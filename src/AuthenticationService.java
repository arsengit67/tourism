import java.sql.*;
import java.util.Scanner;

public class AuthenticationService {
    public static void loginRegister(CurrentUser currentUser, Scanner sc) {
        System.out.println("1 - Login");
        System.out.println("2 - Register");
        String input = sc.nextLine();
        System.out.println();
        switch (input) {
            case "1":
                login(currentUser, sc);
                break;
            case "2":
                register(currentUser, sc);
                break;
            default:
                System.out.println("Invalid input ❌");
                break;
        }
    }

    public static void login(CurrentUser currentUser, Scanner sc) {
        while (true) {
            System.out.println("Enter username: ");
            String username = sc.nextLine().trim();
            System.out.println("Enter password: ");
            String password = sc.nextLine().trim();
            System.out.println();
            String url = "JDBC:sqlite:tourism.db";
            String query = "SELECT id, username, role " +
                    "FROM credentials " +
                    "WHERE username = ? AND password = ?";
            try (Connection con = DriverManager.getConnection(url)) {
                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, username);
                pst.setString(2, password);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    int id = rs.getInt("id");
                    username = rs.getString("username");
                    Role role = Role.valueOf(rs.getString("role").toUpperCase());
                    currentUser.setUsername(username);
                    currentUser.setUserId(id);
                    currentUser.setRole(role);
                    System.out.println("Logged in successfully ✅");
                    System.out.println();
                    break;
                } else {
                    System.out.println("Invalid username or password ❌");
                    System.out.println();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public static void register(CurrentUser currentUser, Scanner sc) {
        while (true) {
            System.out.println("Enter username: ");
            String username = sc.nextLine().trim();
            System.out.println("Enter password: ");
            String password = sc.nextLine().trim();
            Role role = Role.USER;
            int id = 0;
            System.out.println();
            if (username.isEmpty() || password.isEmpty()) {
                System.out.println("Username and password cannot be empty ❌");
                System.out.println();
                continue;
            }
            String query = "INSERT INTO credentials(username, password, role) VALUES(?, ?, ?)";
            try (Connection con = DriverManager.getConnection(Main.url)) {
                // Insert values
                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, username);
                pst.setString(2, password);
                pst.setString(3, role.name());
                pst.executeUpdate();
                // Get id
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT last_insert_rowid()");
                if (rs.next()) {
                    id = rs.getInt(1);
                }
                // Log in
                currentUser.setUserId(id);
                currentUser.setUsername(username);
                currentUser.setRole(role);
                System.out.println("Registered and logged in successfully ✅");
                System.out.println();
                break;
            } catch (SQLException e) {
                if (e.getMessage().contains("UNIQUE")) {
                    System.out.println("Username already exists ❌");
                    System.out.println();
                } else
                    System.out.println(e.getMessage());
            }
        }
    }

    public static void logout(CurrentUser currentUser) {
        currentUser.setUserId(-1);
        currentUser.setUsername(null);
        currentUser.setRole(Role.GUEST);
        System.out.println("Logged out ◀️");
        System.out.println();
    }
}
