import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Destination extends Item implements Updatable{
    private String country;
    private List<Attraction> attractionList = new ArrayList<>();
    private List<Restaurant> restaurantList = new ArrayList<>();
    private List<Accommodation> accommodationList = new ArrayList<>();
    private final String tableName = TableName.DESTINATION.getTableName();

//    @Override
//    public void showSelectedItemMenu(CurrentUser currentUser, Scanner sc) {
//        boolean isRunning = true;
//        while (isRunning) {
//            System.out.println(this);
//            if (isFavorite(currentUser, this))
//                System.out.println("❤ In favorites");
//            System.out.println("1 - Attractions 💎");
//            System.out.println("2 - Accommodations 🏨");
//            System.out.println("3 - Restaurants 🍽️");
//            if (isFavorite(currentUser, this)) {
//                System.out.println("4 - Remove from favorites 🚮");
//            } else {
//                System.out.println("4 - Add to favorites ➕");
//            }
//            System.out.println("0 - Back ◀️");
//
//            String input = sc.nextLine();
//            System.out.println();
//            List<? extends Place> placeList = null;
//            switch (input) {
//                case "1":
//                    placeList = ItemListGetter.loadAttractionList(this);
//                    break;
//                case "2":
//                    placeList = ItemListGetter.getAccommodationList(this);
//                    break;
//                case "3":
//                    placeList = ItemListGetter.getRestaurantList(this);
//                    break;
//                case "4":
//                    if (currentUser.getRole() != Role.GUEST) {
//                        if (isFavorite(currentUser, this)) {
//                            Main.removeFromFavorites(this, currentUser);
//                        } else {
//                            Main.addToFavorites(this, currentUser);
//                        }
//                    } else {
//                        System.out.println("Log in to perform this action 👤");
//                        Main.loginRegister(currentUser, sc);
//                    }
//                    continue;
//                case "0":
//                    isRunning = false;
//                    continue;
//                default:
//                    System.out.println("Invalid input ❌");
//                    continue;
//            }
//            Main.showItemListMenu(placeList, currentUser, sc);
//        }
//    }

    // Methods that load lists of items
    public List<Attraction> loadAttractionList(){
        attractionList.clear();

        String getAttraction = "SELECT id, name, description, ticket_price, destination_id " +
                "FROM attractions WHERE destination_id = ?";
        try (Connection con = DriverManager.getConnection(Main.url);
             PreparedStatement pst = con.prepareStatement(getAttraction)) {
            pst.setInt(1, getId());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Attraction attraction = new Attraction();
                attraction.setId(rs.getInt("id"));
                attraction.setName(rs.getString("name"));
                attraction.setTicketPrice(rs.getInt("ticket_price"));
                attraction.setDescription(rs.getString("description"));
                attraction.setDestinationId(rs.getInt("destination_id"));
                attractionList.add(attraction);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return attractionList;
    }

    public List<Accommodation> loadAccommodationList(){
        accommodationList.clear();

        String getAccommodation = "SELECT id, name, description, price, destination_id, rating " +
                "FROM accommodations WHERE destination_id = ?";
//        String getAccommodation = "SELECT a.id, a.name, a.description, a.price, a.destination_id," +
//                "   COALESCE(AVG(rt.value), 0) AS avg_rating " +
//                "FROM accommodations a " +
//                "LEFT JOIN ratings rt " +
//                "   ON rt.item_id = a.id " +
//                "   AND rt.item_table = 'accommodations' " +
//                "WHERE a.destination_id = ? " +
//                "GROUP BY a.id, a.name, a.description, a.price, a.destination_id";
        try (Connection con = DriverManager.getConnection(Main.url)) {
            PreparedStatement pst = con.prepareStatement(getAccommodation);
            pst.setInt(1, getId());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Accommodation accommodation = new Accommodation();
                accommodation.setId(rs.getInt("id"));
                accommodation.setName(rs.getString("name"));
                accommodation.setPrice(rs.getInt("price"));
                accommodation.setDescription(rs.getString("description"));
                accommodation.setDestinationId(rs.getInt("destination_id"));
                accommodation.setRating(rs.getDouble("rating"));
                accommodationList.add(accommodation);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return accommodationList;
    }

    public List<Restaurant> loadRestaurantList(){
        restaurantList.clear();

        String getRestaurant = "SELECT id, name, description, price_level, destination_id, rating " +
                "FROM restaurants WHERE destination_id = ?";
//        String getRestaurant = "SELECT r.id, r.name, r.price_level, r.description, r.destination_id," +
//                "COALESCE(AVG(rt.value), 0) AS avg_rating " +
//                "FROM restaurants r " +
//                "LEFT JOIN ratings rt " +
//                "   ON rt.item_id = r.id " +
//                "   AND rt.item_table = 'restaurants' " +
//                "WHERE r.destination_id = ? " +
//                "GROUP BY r.id, r.name, r.price_level, r.description, r.destination_id";
        try (Connection con = DriverManager.getConnection(Main.url)) {
            PreparedStatement pst = con.prepareStatement(getRestaurant);
            pst.setInt(1, getId());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Restaurant restaurant = new Restaurant();
                restaurant.setId(rs.getInt("id"));
                restaurant.setName(rs.getString("name"));
                restaurant.setDescription(rs.getString("description"));
                restaurant.setDestinationId(rs.getInt("destination_id"));
                restaurant.setPriceLevel(PriceLevel.valueOf(rs.getString("price_level").toUpperCase()));
                restaurant.setRating(rs.getDouble("rating"));
                restaurantList.add(restaurant);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return restaurantList;
    }


    // Methods that create and add new items
    @Override
    public void addItem(Scanner sc, ListType kind) {
        if (kind == ListType.ATTRACTION) {
            addAttraction(sc);
        } else if (kind == ListType.RESTAURANT) {
            addRestaurant(sc);
        } else if (kind == ListType.ACCOMMODATION) {
            addAccommodation(sc);
        }
    }

    public void addAttraction(Scanner sc) {
        String name = Utility.getRequiredString(sc, "Enter name: ");
        System.out.println("Enter description: ");
        String description = sc.nextLine();
        System.out.println("Enter ticket price in USD: ");
        String ticketPrice = sc.nextLine();

        String insertAttraction = "INSERT INTO attractions(name, description, ticket_price, destination_id) VALUES(?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(Main.url);
             PreparedStatement pst = conn.prepareStatement(insertAttraction)) {
            pst.setString(1, name);
            pst.setString(2, description);
            pst.setString(3, ticketPrice);
            pst.setInt(4, getId());
            pst.executeUpdate();

            loadAttractionList();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void addAccommodation(Scanner sc) {
        String name = Utility.getRequiredString(sc, "Enter name: ");
        System.out.println("Enter description: ");
        String description = sc.nextLine();
        int price = Utility.getRequiredInt(sc, "Enter price in USD: ");
        String location = Utility.getRequiredString(sc, "Enter location: ");
        float rating = Utility.getRequiredFloat(sc, "Enter rating (1-5): ");

        String insertAccommodation = "INSERT INTO accommodations(name, description, price, destination_id, location, rating) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(Main.url);
             PreparedStatement pst = conn.prepareStatement(insertAccommodation)) {
            pst.setString(1, name);
            pst.setString(2, description);
            pst.setInt(3, price);
            pst.setInt(4, getId());
            pst.setString(5, location);
            pst.setFloat(6, rating);
            pst.executeUpdate();

            loadAccommodationList();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void addRestaurant(Scanner sc) {
        String name = Utility.getRequiredString(sc, "Enter name: ");
        System.out.println("Enter description: ");
        String description = sc.nextLine();
        String priceLevel;
        while (true) {
            System.out.println("Enter price level (Budget, Mid_range, Fine_dining): ");
            priceLevel = sc.nextLine().trim();
            if (priceLevel.matches("Budget|Mid_range|Fine_dining")) {
                break;
            }
            System.out.println("Please enter one of the options in brackets precisely 🎯");
        }
        String location = Utility.getRequiredString(sc, "Enter location: ");
        float rating = Utility.getRequiredFloat(sc, "Enter rating (1-5): ");

        String insertRestaurant = "INSERT INTO restaurants(name, description, price_level, destination_id, location, rating) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(Main.url);
             PreparedStatement pst = conn.prepareStatement(insertRestaurant)) {
            pst.setString(1, name);
            pst.setString(2, description);
            pst.setString(3, priceLevel);
            pst.setInt(4, getId());
            pst.setString(5, location);
            pst.setFloat(6, rating);
            pst.executeUpdate();

            loadRestaurantList();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }


    // Methods that delete items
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


    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public List<Attraction> getAttractionList() {
        return attractionList;
    }

    public void setAttractionList(List<Attraction> attractionList) {
        this.attractionList = attractionList;
    }

    public List<Restaurant> getRestaurantList() {
        return restaurantList;
    }

    public void setRestaurantList(List<Restaurant> restaurantList) {
        this.restaurantList = restaurantList;
    }

    public List<Accommodation> getAccommodationList() {
        return accommodationList;
    }

    public void setAccommodationList(List<Accommodation> accommodationList) {
        this.accommodationList = accommodationList;
    }

    @Override
    public String toString() {
        return "📍 " + getName() + "\n🌏 " + country + "\n" + Utility.wrap(getDescription());
    }

    @Override
    public void display(){
        System.out.println("📍 " + getName());
        System.out.println("🌏 " + country);
        System.out.println(Utility.wrap(getDescription()));
    }

    @Override
    public String getTableName() {
        return tableName;
    }
}
