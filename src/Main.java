import java.util.*;
import java.sql.*;

public class Main {
    // Database connection url
    public static final String url = "JDBC:sqlite:tourism.db";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        initDatabase();
        CurrentUser currentUser = new CurrentUser();
        FavoriteManager favoriteManager = new FavoriteManager();

        // Main menu
        boolean isRunning = true;
        while (isRunning) {

            // Print message to user
            if (currentUser.getUsername() != null) {
                System.out.println("Welcome, " + currentUser.getUsername() + "!");
            }
            System.out.println("TOURIST DESTINATION CATALOG 🌎");
            System.out.println("1 - View Destinations ✈️");
            System.out.println("2 - View Favorites ❤️");
            if (currentUser.getRole() == Role.GUEST)
                System.out.println("3 - Login / Register 👤");
            else
                System.out.println("3 - Logout 👤");
            System.out.println("0 - Exit 👋");

            // Respond based on user input
            String input = sc.nextLine();
            System.out.println();
            switch (input) {
                case "1":
                    DestinationManager destinationManager = new DestinationManager();
                    List<Destination> destinationList = destinationManager.loadDestinationList();
                    showItemListMenu(destinationManager, destinationList, currentUser, sc, ListType.DESTINATION, favoriteManager);
                    break;
                case "2":
                    if (currentUser.getRole() == Role.GUEST) {
                        System.out.println("Log in to perform this action 👤");
                        AuthenticationService.loginRegister(currentUser, sc);
                        showFavoritesMenu(currentUser, sc, favoriteManager);
                    } else {
                        showFavoritesMenu(currentUser, sc, favoriteManager);
                    }
                    break;
                case "3":
                    if (currentUser.getRole() == Role.GUEST)
                        AuthenticationService.loginRegister(currentUser, sc);
                    else
                        AuthenticationService.logout(currentUser);
                    break;
                case "0":
                    isRunning = false;
                    break;
                default:
                    System.out.println("Invalid input ❌");
            }
        }
        //showMainMenu(currentUser, sc);
    }


    // Main menu methods
//    public static void showMainMenu(CurrentUser currentUser, Scanner sc){
//
//    }

    public static <T extends Item> void showItemListMenu(Updatable manager, List<T> itemList, CurrentUser currentUser, Scanner sc, ListType listType, FavoriteManager favoriteManager) {
        while (true) {
            for (int i = 0; i < itemList.size(); i++) {
                itemList.get(i).displayInList(i + 1);
            }
            if (currentUser.getRole() == Role.ADMIN) {
                System.out.println("A - Add new item");
                System.out.println("D - Delete item");
            }
            System.out.println("0 - Back ◀️");
            String input = sc.nextLine().trim();
            System.out.println();

            if (currentUser.getRole() == Role.ADMIN) {
                if (input.equalsIgnoreCase("A")) {
                    manager.addItem(sc, listType);
                    continue;
                } else if (input.equalsIgnoreCase("D")) {
                    manager.deleteItem(sc, itemList);
                    continue;
                }
            }

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input ❌");
                continue;
            }
            if (choice == 0) {
                System.out.println();
                break;
            } else if (choice < 1 || choice > itemList.size()) {
                System.out.println("Invalid option ❌");
                continue;
            }
            T selectedItem = itemList.get(choice - 1);
            showSelectedItemMenu(selectedItem, currentUser, sc, favoriteManager);
        }
    }

    public static void showSelectedItemMenu(Item selectedItem, CurrentUser currentUser, Scanner sc, FavoriteManager favoriteManager) {
        boolean isRunning = true;
        while (isRunning) {
            System.out.println(selectedItem);
            if (Item.isFavorite(currentUser, selectedItem))
                System.out.println("❤ In favorites");
            if (selectedItem instanceof Destination){
                System.out.println("1 - Attractions 💎");
                System.out.println("2 - Accommodations 🏨");
                System.out.println("3 - Restaurants 🍽️");
                if (Item.isFavorite(currentUser, selectedItem)) {
                    System.out.println("4 - Remove from favorites 🚮");
                } else {
                    System.out.println("4 - Add to favorites ➕");
                }
            } else {
                if (Item.isFavorite(currentUser, selectedItem)) {
                    System.out.println("1 - Remove from favorites 🚮");
                } else {
                    System.out.println("1 - Add to favorites ➕");
                }
            }
            System.out.println("0 - Back ◀️");

            String input = sc.nextLine();
            System.out.println();
            List<? extends Place> placeList;
            ListType listType;

            if (selectedItem instanceof Destination destination){
                switch (input) {
                    case "1":
                        placeList = destination.loadAttractionList();
                        listType = ListType.ATTRACTION;
                        break;
                    case "2":
                        placeList = destination.loadAccommodationList();
                        listType = ListType.ACCOMMODATION;
                        break;
                    case "3":
                        placeList = destination.loadRestaurantList();
                        listType = ListType.RESTAURANT;
                        break;
                    case "4":
                        if (currentUser.getRole() != Role.GUEST) {
                            if (Item.isFavorite(currentUser, selectedItem)) {
                                favoriteManager.removeFromFavorites(selectedItem, currentUser);
                            } else {
                                favoriteManager.addToFavorites(selectedItem, currentUser);
                            }
                        } else {
                            System.out.println("Log in to perform this action 👤");
                            AuthenticationService.loginRegister(currentUser, sc);
                        }
                        continue;
                    case "0":
                        isRunning = false;
                        continue;
                    default:
                        System.out.println("Invalid input ❌");
                        continue;
                }
            } else {
                switch (input) {
                    case "1":
                        if (currentUser.getRole() != Role.GUEST) {
                            if (Item.isFavorite(currentUser, selectedItem)) {
                                favoriteManager.removeFromFavorites(selectedItem, currentUser);
                            } else {
                                favoriteManager.addToFavorites(selectedItem, currentUser);
                            }
                        } else {
                            System.out.println("Log in to perform this action 👤");
                            AuthenticationService.loginRegister(currentUser, sc);
                        }
                        continue;
                    case "0":
                        isRunning = false;
                        continue;
                    default:
                        System.out.println("Invalid input ❌");
                        continue;
                }
            }
            showItemListMenu(destination, placeList, currentUser, sc, listType, favoriteManager);
        }
    }

    public static void showFavoritesMenu(CurrentUser currentUser, Scanner sc, FavoriteManager favoriteManager) {
        while (true) {
            List<Item> itemList = favoriteManager.showFavorites(currentUser);


            for (int i = 0; i < itemList.size(); i++) {
                itemList.get(i).displayInList(i + 1);
            }

            System.out.println("0 - Back ◀️");
            String input = sc.nextLine().trim();
            System.out.println();

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input ❌");
                continue;
            }

            if (choice == 0) {
                break;
            } else if (choice < 1 || choice > itemList.size()) {
                System.out.println("Invalid option ❌");
                continue;
            }

            Item selectedItem = itemList.get(choice - 1);
            showSelectedItemMenu(selectedItem, currentUser, sc, favoriteManager);
        }
    }


     // Other methods
//    public static <T extends Item> void addToFavorites(T selectedItem, CurrentUser currentUser) {
//        int userId = currentUser.getUserId();
//        int itemId = selectedItem.getId();
//        String itemTableName = selectedItem.getTableName();
//        String addToFavorites = "INSERT OR IGNORE INTO favorites(user_id, item_id, item_table) " +
//                "VALUES(?, ?, ?)";
//        try (Connection con = DriverManager.getConnection(url)) {
//            PreparedStatement pst = con.prepareStatement(addToFavorites);
//            pst.setInt(1, userId);
//            pst.setInt(2, itemId);
//            pst.setString(3, itemTableName);
//            pst.executeUpdate();
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//        System.out.println("Added to favorites\n");
//    }
//
//    public static List<Item> showFavorites(CurrentUser currentUser) {
//        List<Item> favorites = new ArrayList<>();
//
//        String sql = "SELECT item_id, item_table FROM favorites WHERE user_id = ?";
//
//        try (Connection con = DriverManager.getConnection(url);
//             PreparedStatement pst = con.prepareStatement(sql)) {
//
//            pst.setInt(1, currentUser.getUserId());
//
//            try (ResultSet rs = pst.executeQuery()) {
//                while (rs.next()) {
//                    int itemId = rs.getInt("item_id");
//                    String itemTable = rs.getString("item_table");
//
//                    Item item = loadItemByTable(con, itemTable, itemId);
//                    if (item != null) {
//                        favorites.add(item);
//                    }
//                }
//            }
//
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//
//        return favorites;
//    }
//
//    private static Item loadItemByTable(Connection con, String tableName, int itemId) {
//        switch (tableName.toLowerCase()) {
//            case "destinations":
//                return getDestinationById(con, itemId);
//            case "attractions":
//                return getAttractionById(con, itemId);
//            case "accommodations":
//                return getAccommodationById(con, itemId);
//            case "restaurants":
//                return getRestaurantById(con, itemId);
//            default:
//                return null;
//        }
//    }
//
//    private static Destination getDestinationById(Connection con, int id) {
//        String sql = "SELECT * FROM destinations WHERE id = ?";
//
//        try (PreparedStatement pst = con.prepareStatement(sql)) {
//            pst.setInt(1, id);
//
//            try (ResultSet rs = pst.executeQuery()) {
//                if (rs.next()) {
//                    Destination d = new Destination();
//                    d.setId(rs.getInt("id"));
//                    d.setName(rs.getString("name"));
//                    d.setDescription(rs.getString("description"));
//                    d.setCountry(rs.getString("country"));
//                    return d;
//                }
//            }
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//
//        return null;
//    }
//
//    private static Attraction getAttractionById(Connection con, int id) {
//        String sql = "SELECT * FROM attractions WHERE id = ?";
//
//        try (PreparedStatement pst = con.prepareStatement(sql)) {
//            pst.setInt(1, id);
//
//            try (ResultSet rs = pst.executeQuery()) {
//                if (rs.next()) {
//                    Attraction a = new Attraction();
//                    a.setId(rs.getInt("id"));
//                    a.setName(rs.getString("name"));
//                    a.setDescription(rs.getString("description"));
//                    a.setTicketPrice((int) rs.getDouble("ticket_price"));
//                    a.setDestinationId(rs.getInt("destination_id"));
//                    return a;
//                }
//            }
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//
//        return null;
//    }
//
//    private static Accommodation getAccommodationById(Connection con, int id) {
//        String sql = "SELECT * FROM accommodations WHERE id = ?";
//
//        try (PreparedStatement pst = con.prepareStatement(sql)) {
//            pst.setInt(1, id);
//
//            try (ResultSet rs = pst.executeQuery()) {
//                if (rs.next()) {
//                    Accommodation a = new Accommodation();
//                    a.setId(rs.getInt("id"));
//                    a.setName(rs.getString("name"));
//                    a.setDescription(rs.getString("description"));
//                    a.setPrice((int) rs.getDouble("price"));
//                    a.setLocation(rs.getString("location"));
//                    a.setDestinationId(rs.getInt("destination_id"));
//                    return a;
//                }
//            }
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//
//        return null;
//    }
//
//    private static Restaurant getRestaurantById(Connection con, int id) {
//        String sql = "SELECT * FROM restaurants WHERE id = ?";
//
//        try (PreparedStatement pst = con.prepareStatement(sql)) {
//            pst.setInt(1, id);
//
//            try (ResultSet rs = pst.executeQuery()) {
//                if (rs.next()) {
//                    Restaurant r = new Restaurant();
//                    r.setId(rs.getInt("id"));
//                    r.setName(rs.getString("name"));
//                    r.setDescription(rs.getString("description"));
//                    r.setLocation(rs.getString("location"));
//                    r.setDestinationId(rs.getInt("destination_id"));
//                    r.setPriceLevel(PriceLevel.valueOf(rs.getString("price_level").toUpperCase()));
//                    return r;
//                }
//            }
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//
//        return null;
//    }
//
//    public static <T extends Item> void removeFromFavorites(T selectedItem, CurrentUser currentUser) {
//        String sql = "DELETE FROM favorites WHERE user_id = ? AND item_id = ? AND item_table = ?";
//
//        try (Connection con = DriverManager.getConnection(url);
//             PreparedStatement pst = con.prepareStatement(sql)) {
//            pst.setInt(1, currentUser.getUserId());
//            pst.setInt(2, selectedItem.getId());
//            pst.setString(3, selectedItem.getTableName());
//            pst.executeUpdate();
//            System.out.println("Removed from favorites 🚮");
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//    }


    // Credentials handling
//    public static void loginRegister(CurrentUser currentUser, Scanner sc) {
//        System.out.println("1 - Login");
//        System.out.println("2 - Register");
//        String input = sc.nextLine();
//        System.out.println();
//        switch (input) {
//            case "1":
//                login(currentUser, sc);
//                break;
//            case "2":
//                register(currentUser, sc);
//                break;
//            default:
//                System.out.println("Invalid input ❌");
//                break;
//        }
//    }
//
//    public static void login(CurrentUser currentUser, Scanner sc) {
//        while (true) {
//            System.out.println("Enter username: ");
//            String username = sc.nextLine().trim();
//            System.out.println("Enter password: ");
//            String password = sc.nextLine().trim();
//            System.out.println();
//            String url = "JDBC:sqlite:tourism.db";
//            String query = "SELECT id, username, role " +
//                    "FROM credentials " +
//                    "WHERE username = ? AND password = ?";
//            try (Connection con = DriverManager.getConnection(url)) {
//                PreparedStatement pst = con.prepareStatement(query);
//                pst.setString(1, username);
//                pst.setString(2, password);
//                ResultSet rs = pst.executeQuery();
//                if (rs.next()) {
//                    int id = rs.getInt("id");
//                    username = rs.getString("username");
//                    Role role = Role.valueOf(rs.getString("role").toUpperCase());
//                    currentUser.setUsername(username);
//                    currentUser.setUserId(id);
//                    currentUser.setRole(role);
//                    System.out.println("Logged in successfully ✅");
//                    System.out.println();
//                    break;
//                } else {
//                    System.out.println("Invalid username or password ❌");
//                    System.out.println();
//                }
//            } catch (SQLException e) {
//                System.out.println(e.getMessage());
//            }
//        }
//    }
//
//    public static void register(CurrentUser currentUser, Scanner sc) {
//        while (true) {
//            System.out.println("Enter username: ");
//            String username = sc.nextLine().trim();
//            System.out.println("Enter password: ");
//            String password = sc.nextLine().trim();
//            Role role = Role.USER;
//            int id = 0;
//            System.out.println();
//            if (username.isEmpty() || password.isEmpty()) {
//                System.out.println("Username and password cannot be empty ❌");
//                System.out.println();
//                continue;
//            }
//            String query = "INSERT INTO credentials(username, password, role) VALUES(?, ?, ?)";
//            try (Connection con = DriverManager.getConnection(url)) {
//                // Insert values
//                PreparedStatement pst = con.prepareStatement(query);
//                pst.setString(1, username);
//                pst.setString(2, password);
//                pst.setString(3, role.name());
//                pst.executeUpdate();
//                // Get id
//                Statement st = con.createStatement();
//                ResultSet rs = st.executeQuery("SELECT last_insert_rowid()");
//                if (rs.next()) {
//                    id = rs.getInt(1);
//                }
//                // Log in
//                currentUser.setUserId(id);
//                currentUser.setUsername(username);
//                currentUser.setRole(role);
//                System.out.println("Registered and logged in successfully ✅");
//                System.out.println();
//                break;
//            } catch (SQLException e) {
//                if (e.getMessage().contains("UNIQUE")) {
//                    System.out.println("Username already exists ❌");
//                    System.out.println();
//                } else
//                    System.out.println(e.getMessage());
//            }
//        }
//    }
//
//    public static void logout(CurrentUser currentUser) {
//        currentUser.setUserId(-1);
//        currentUser.setUsername(null);
//        currentUser.setRole(Role.GUEST);
//        System.out.println("Logged out ◀️");
//        System.out.println();
//    }


    // Database initialization
    public static void initDatabase() {
        String createCredentials = "CREATE TABLE IF NOT EXISTS credentials (" +
                "id INTEGER PRIMARY KEY," +
                "username text NOT NULL UNIQUE," +
                "password text NOT NULL," +
                "role text NOT NULL DEFAULT 'USER')";
        String createDestinations = "CREATE TABLE IF NOT EXISTS destinations (" +
                "id INTEGER PRIMARY KEY," +
                "name text NOT NULL UNIQUE," +
                "country text NOT NULL," +
                "description text)";
        String createAttractions = "CREATE TABLE IF NOT EXISTS attractions (" +
                "id INTEGER PRIMARY KEY," +
                "name text NOT NULL UNIQUE," +
                "description text," +
                "ticket_price REAL," +
                "destination_id INTEGER," +
                "FOREIGN KEY (destination_id) REFERENCES destinations(id)" +
                "ON DELETE CASCADE" +
                ")";
        String createAccommodations = "CREATE TABLE IF NOT EXISTS accommodations (" +
                "id INTEGER PRIMARY KEY," +
                "name text NOT NULL UNIQUE," +
                "description text," +
                "price REAL NOT NULL," +
                "location text NOT NULL," +
                "rating REAL CHECK(rating >= 1 AND rating <= 5)," +
                "destination_id INTEGER," +
                "FOREIGN KEY (destination_id) REFERENCES destinations(id)" +
                "ON DELETE CASCADE" +
                ")";
        String createRestaurants = "CREATE TABLE IF NOT EXISTS restaurants (" +
                "id INTEGER PRIMARY KEY," +
                "name text NOT NULL UNIQUE," +
                "price_level text NOT NULL," +
                "description text," +
                "location text NOT NULL," +
                "rating REAL CHECK(rating >= 1 AND rating <= 5)," +
                "destination_id INTEGER," +
                "FOREIGN KEY (destination_id) REFERENCES destinations(id)" +
                "ON DELETE CASCADE" +
                ")";
        String createMenu = "CREATE TABLE IF NOT EXISTS menu (" +
                "id INTEGER PRIMARY KEY," +
                "name TEXT NOT NULL UNIQUE," +
                "size TEXT," +
                "price REAL NOT NULL," +
                "restaurant_id INTEGER," +
                "FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)" +
                "ON DELETE CASCADE" +
                ")";
        String createFavorites = "CREATE TABLE IF NOT EXISTS favorites (" +
                "id INTEGER PRIMARY KEY," +
                "user_id INTEGER NOT NULL," +
                "item_id INTEGER NOT NULL," +
                "item_table TEXT NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES credentials(id)" +
                "ON DELETE CASCADE," +
                "UNIQUE (user_id, item_id, item_table)" +
                ")";
//        String createRatings = "CREATE TABLE IF NOT EXISTS ratings (" +
//                "id INTEGER PRIMARY KEY," +
//                "user_id INTEGER NOT NULL," +
//                "item_id INTEGER NOT NULL," +
//                "item_table TEXT NOT NULL," +
//                "value INTEGER NOT NULL CHECK(value >= 1 AND value <= 5)," +
//                "FOREIGN KEY (user_id) REFERENCES credentials(id)," +
//                "UNIQUE(user_id, item_id, item_table)" +
//                ")";
        try (Connection con = DriverManager.getConnection(url);
             Statement st = con.createStatement()) {
            con.createStatement().execute("PRAGMA foreign_keys = ON");
            st.execute(createCredentials);
            st.execute(createDestinations);
            st.execute(createAttractions);
            st.execute(createAccommodations);
            st.execute(createRestaurants);
            st.execute(createMenu);
            st.execute(createFavorites);
//            st.execute(createRatings);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}


//    // Rating methods
//    public static void rateItem(CurrentUser currentUser, Item item, int value) {
//        String SQL =
//                "INSERT INTO ratings(user_id, item_id, item_table, value) " +
//                        "VALUES(?, ?, ?, ?) " +
//                        "ON CONFLICT(user_id, item_id, item_table) " +
//                        "DO UPDATE SET value = excluded.value";
//
//        try (Connection con = DriverManager.getConnection(Main.url);
//             PreparedStatement pst = con.prepareStatement(sql)) {
//
//            pst.setInt(1, currentUser.getUserId());
//            pst.setInt(2, item.getId());
//            pst.setString(3, item.getTableName());
//            pst.setInt(4, value);
//
//            pst.executeUpdate();
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//    }
//
//    public static void deleteRating(CurrentUser currentUser, Item item) {
//        String sql =
//                "DELETE FROM ratings " +
//                        "WHERE user_id = ? AND item_id = ? AND item_table = ?";
//
//        try (Connection con = DriverManager.getConnection(Main.url);
//             PreparedStatement pst = con.prepareStatement(sql)) {
//
//            pst.setInt(1, currentUser.getUserId());
//            pst.setInt(2, item.getId());
//            pst.setString(3, item.getTableName());
//
//            pst.executeUpdate();
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//    }
//
//    public static Integer getUserRating(CurrentUser currentUser, Item item) {
//        String sql =
//                "SELECT value " +
//                        "FROM ratings " +
//                        "WHERE user_id = ? AND item_id = ? AND item_table = ?";
//
//        try (Connection con = DriverManager.getConnection(Main.url);
//             PreparedStatement pst = con.prepareStatement(sql)) {
//
//            pst.setInt(1, currentUser.getUserId());
//            pst.setInt(2, item.getId());
//            pst.setString(3, item.getTableName());
//
//            ResultSet rs = pst.executeQuery();
//            if (rs.next()) {
//                return rs.getInt("value");
//            }
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//
//        return null;
//    }
//}






//    COMMENTED OUT METHODS THAT MIGHT BE NEEDED FOR FUTURE REFERENCE
//    String sql = "INSERT OR REPLACE INTO ratings(user_id, item_id, item_table, value) VALUES(?, ?, ?, ?)";
//    try (Connection con = DriverManager.getConnection(Main.url);
//    PreparedStatement pst = con.prepareStatement(sql)) {
//
//            pst.setInt(1, currentUser.getUserId());
//            pst.setInt(2, selectedItem.getId());
//            pst.setString(3, selectedItem.getTableName());
//            pst.setInt(4, ratingValue);
//
//        pst.executeUpdate();
//    }

//    public static void showSelectedDestinationMenu(Destination selectedDestination, int choice, CurrentUser currentUser, Scanner sc){
//        boolean isRunning = true;
//        while (isRunning) {
//            System.out.println(selectedDestination);
//            System.out.println("1 - Attractions");
//            System.out.println("2 - Accommodations");
//            System.out.println("3 - Restaurants");
//            System.out.println("4 - Add To Favorites");
//            System.out.println("0 - Back");
//
//            String input = sc.nextLine();
//            System.out.println();
//            switch (input) {
//                case "1":
//                    List<Attraction> attractionList = selectedDestination.loadAttractionList(selectedDestination);
//                    showAttractionsMenu(attractionList, currentUser, sc);
//                    break;
//                case "2":
//                    List<Accommodation> accommodationList = selectedDestination.getAccommodationList(selectedDestination);
//                    showAccommodationsMenu(accommodationList, currentUser, sc);
//                    break;
//                case "3":
//                    List<Restaurant> restaurantList = selectedDestination.getRestaurantList(selectedDestination);
//                    showRestaurantsMenu(restaurantList, currentUser, sc);
//                    break;
//                case "0":
//                    isRunning = false;
//                    break;
//                default:
//                    System.out.println("Invalid input");
//            }
//        }
//    }

//    public static <T extends Item> void showSelectedItemMenu(T selectedPlace, int choice, CurrentUser currentUser, Scanner sc) {
//        boolean isRunning = true;
//        while (isRunning) {
//            System.out.println(selectedPlace);
//            System.out.println("1 - Add to favorites");
//            System.out.println("0 - Back");
//
//            String input = sc.nextLine();
//            System.out.println();
//            switch (input) {
//                case "1":
//                    if (currentUser.getRole() != Role.GUEST)
//                        addToFavorites(selectedPlace, currentUser);
//                    else {
//                        System.out.println("Log in to perform this action");
//                        loginRegister(currentUser, sc);
//                    }
//                    break;
//                case "0":
//                    isRunning = false;
//                    break;
//                default:
//                    System.out.println("Invalid input");
//            }
//        }
//    }

