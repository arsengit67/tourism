import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DestinationManager implements Updatable {
    private List<Destination> destinationList = new ArrayList<>();

    public List<Destination> loadDestinationList(){
        destinationList.clear();
        String query = "SELECT id, name, country, description FROM destinations";
        try (Connection con = DriverManager.getConnection(Main.url);
             Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery(query);
            while (rs.next()) {
                Destination destination = new Destination();
                destination.setId(rs.getInt("id"));
                destination.setName(rs.getString("name"));
                destination.setCountry(rs.getString("country"));
                destination.setDescription(rs.getString("description"));
                destinationList.add(destination);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return destinationList;
    }

    @Override
    public void addItem(Scanner sc, ListType listType) {
        String name = Utility.getRequiredString(sc, "Enter name: ");
        String country = Utility.getRequiredString(sc, "Enter country: ");
        System.out.println("Enter description: ");
        String description = sc.nextLine();

        String insertDestination = "INSERT INTO destinations(name, country, description) VALUES(?,?,?)";
        try (Connection conn = DriverManager.getConnection(Main.url);
             PreparedStatement pst = conn.prepareStatement(insertDestination)) {
            pst.setString(1, name);
            pst.setString(2, country);
            pst.setString(3, description);
            pst.executeUpdate();

            loadDestinationList();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
