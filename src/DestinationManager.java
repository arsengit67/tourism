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

//    @Override
//    public void deleteItem(Scanner sc, List<Item> itemList) {
//        int choice;
//        String input;
//        while (true) {
//            System.out.println("What item would you like to delete? ");
//            input = sc.nextLine();
//            try {
//                choice = Integer.parseInt(input);
//            } catch (NumberFormatException e) {
//                System.out.println("Invalid input ❌");
//                continue;
//            }
//            if (choice < 1 || choice > itemList.size()) {
//                System.out.println("Invalid option ❌");
//                continue;
//            }
//            break;
//        }
//        Item selectedItem = itemList.get(choice - 1);
//
//        String delete = "DELETE FROM " + selectedItem.getTableName() + " WHERE id = ?";
//        try (Connection con = DriverManager.getConnection(Main.url);
//             PreparedStatement pst = con.prepareStatement(delete)) {
//            pst.setInt(1, selectedItem.getId());
//            pst.executeUpdate();
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//
//        String deleteFromFavorites = "DELETE FROM favorites WHERE item_id = ? AND table_name = ?";
//        try (Connection con = DriverManager.getConnection(Main.url);
//             PreparedStatement pst = con.prepareStatement(deleteFromFavorites)) {
//            pst.setInt(1, selectedItem.getId());
//            pst.setString(2, selectedItem.getTableName());
//            pst.executeUpdate();
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//
//        itemList.remove(choice - 1);
//    }


//    public static List<Attraction> loadAttractionList(Destination selectedDestination){
//        List<Attraction> attractionList = new ArrayList<>();
//        int selectedDestinationId = selectedDestination.getId();
//        String getAttraction = "SELECT id, name, description, ticket_price, destination_id " +
//                "FROM attractions WHERE destination_id = ?";
//        try (Connection con = DriverManager.getConnection(Main.url)) {
//            PreparedStatement pst = con.prepareStatement(getAttraction);
//            pst.setInt(1, selectedDestinationId);
//            ResultSet rs = pst.executeQuery();
//            while (rs.next()) {
//                Attraction attraction = new Attraction();
//                attraction.setId(rs.getInt("id"));
//                attraction.setName(rs.getString("name"));
//                attraction.setTicketPrice(rs.getInt("ticket_price"));
//                attraction.setDescription(rs.getString("description"));
//                attraction.setDestinationId(rs.getInt("destination_id"));
//                attractionList.add(attraction);
//            }
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//        return attractionList;
//    }
//
//    public static List<Accommodation> getAccommodationList(Destination selectedDestination){
//        List<Accommodation> accommodationList = new ArrayList<>();
//        int selectedDestinationId = selectedDestination.getId();
//        String getAccommodation = "SELECT a.id, a.name, a.description, a.price, a.destination_id," +
//                "   COALESCE(AVG(rt.value), 0) AS avg_rating " +
//                "FROM accommodations a " +
//                "LEFT JOIN ratings rt " +
//                "   ON rt.item_id = a.id " +
//                "   AND rt.item_table = 'accommodations' " +
//                "WHERE a.destination_id = ? " +
//                "GROUP BY a.id, a.name, a.description, a.price, a.destination_id";
//        try (Connection con = DriverManager.getConnection(Main.url)) {
//            PreparedStatement pst = con.prepareStatement(getAccommodation);
//            pst.setInt(1, selectedDestinationId);
//            ResultSet rs = pst.executeQuery();
//            while (rs.next()) {
//                Accommodation accommodation = new Accommodation();
//                accommodation.setId(rs.getInt("id"));
//                accommodation.setName(rs.getString("name"));
//                accommodation.setPrice(rs.getInt("price"));
//                accommodation.setDescription(rs.getString("description"));
//                accommodation.setDestinationId(rs.getInt("destination_id"));
//                accommodation.setRating(rs.getDouble("avg_rating"));
//                accommodationList.add(accommodation);
//            }
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//        return accommodationList;
//    }
//
//    public static List<Restaurant> getRestaurantList(Destination selectedDestination){
//        List<Restaurant> restaurantList = new ArrayList<>();
//        int selectedDestinationId = selectedDestination.getId();
//        String getRestaurant = "SELECT r.id, r.name, r.price_level, r.description, r.destination_id," +
//                "COALESCE(AVG(rt.value), 0) AS avg_rating " +
//                "FROM restaurants r " +
//                "LEFT JOIN ratings rt " +
//                "   ON rt.item_id = r.id " +
//                "   AND rt.item_table = 'restaurants' " +
//                "WHERE r.destination_id = ? " +
//                "GROUP BY r.id, r.name, r.price_level, r.description, r.destination_id";
//        try (Connection con = DriverManager.getConnection(Main.url)) {
//            PreparedStatement pst = con.prepareStatement(getRestaurant);
//            pst.setInt(1, selectedDestinationId);
//            ResultSet rs = pst.executeQuery();
//            while (rs.next()) {
//                Restaurant restaurant = new Restaurant();
//                restaurant.setId(rs.getInt("id"));
//                restaurant.setName(rs.getString("name"));
//                restaurant.setDescription(rs.getString("description"));
//                restaurant.setDestinationId(rs.getInt("destination_id"));
//                restaurant.setPriceLevel(PriceLevel.valueOf(rs.getString("price_level").toUpperCase()));
//                restaurant.setRating(rs.getDouble("avg_rating"));
//                restaurantList.add(restaurant);
//            }
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//        return restaurantList;
//    }
}
