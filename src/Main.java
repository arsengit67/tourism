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
    }

    // Menu methods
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
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}