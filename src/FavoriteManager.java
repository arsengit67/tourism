import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FavoriteManager {
    public <T extends Item> void addToFavorites(T selectedItem, CurrentUser currentUser) {
        int userId = currentUser.getUserId();
        int itemId = selectedItem.getId();
        String itemTableName = selectedItem.getTableName();
        String addToFavorites = "INSERT OR IGNORE INTO favorites(user_id, item_id, item_table) " +
                "VALUES(?, ?, ?)";
        try (Connection con = DriverManager.getConnection(Main.url)) {
            PreparedStatement pst = con.prepareStatement(addToFavorites);
            pst.setInt(1, userId);
            pst.setInt(2, itemId);
            pst.setString(3, itemTableName);
            pst.executeUpdate();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        System.out.println("Added to favorites\n");
    }

    public List<Item> showFavorites(CurrentUser currentUser) {
        List<Item> favorites = new ArrayList<>();

        String sql = "SELECT item_id, item_table FROM favorites WHERE user_id = ?";

        try (Connection con = DriverManager.getConnection(Main.url);
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, currentUser.getUserId());

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int itemId = rs.getInt("item_id");
                    String itemTable = rs.getString("item_table");

                    Item item = loadItemByTable(con, itemTable, itemId);
                    if (item != null) {
                        favorites.add(item);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return favorites;
    }

    private Item loadItemByTable(Connection con, String tableName, int itemId) {
        switch (tableName.toLowerCase()) {
            case "destinations":
                return getDestinationById(con, itemId);
            case "attractions":
                return getAttractionById(con, itemId);
            case "accommodations":
                return getAccommodationById(con, itemId);
            case "restaurants":
                return getRestaurantById(con, itemId);
            default:
                return null;
        }
    }

    private Destination getDestinationById(Connection con, int id) {
        String sql = "SELECT * FROM destinations WHERE id = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Destination d = new Destination();
                    d.setId(rs.getInt("id"));
                    d.setName(rs.getString("name"));
                    d.setDescription(rs.getString("description"));
                    d.setCountry(rs.getString("country"));
                    return d;
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    private Attraction getAttractionById(Connection con, int id) {
        String sql = "SELECT * FROM attractions WHERE id = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Attraction a = new Attraction();
                    a.setId(rs.getInt("id"));
                    a.setName(rs.getString("name"));
                    a.setDescription(rs.getString("description"));
                    a.setTicketPrice((int) rs.getDouble("ticket_price"));
                    a.setDestinationId(rs.getInt("destination_id"));
                    return a;
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    private Accommodation getAccommodationById(Connection con, int id) {
        String sql = "SELECT * FROM accommodations WHERE id = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Accommodation a = new Accommodation();
                    a.setId(rs.getInt("id"));
                    a.setName(rs.getString("name"));
                    a.setDescription(rs.getString("description"));
                    a.setPrice((int) rs.getDouble("price"));
                    a.setLocation(rs.getString("location"));
                    a.setDestinationId(rs.getInt("destination_id"));
                    return a;
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    private Restaurant getRestaurantById(Connection con, int id) {
        String sql = "SELECT * FROM restaurants WHERE id = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Restaurant r = new Restaurant();
                    r.setId(rs.getInt("id"));
                    r.setName(rs.getString("name"));
                    r.setDescription(rs.getString("description"));
                    r.setLocation(rs.getString("location"));
                    r.setDestinationId(rs.getInt("destination_id"));
                    r.setPriceLevel(PriceLevel.valueOf(rs.getString("price_level").toUpperCase()));
                    return r;
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    public <T extends Item> void removeFromFavorites(T selectedItem, CurrentUser currentUser) {
        String sql = "DELETE FROM favorites WHERE user_id = ? AND item_id = ? AND item_table = ?";

        try (Connection con = DriverManager.getConnection(Main.url);
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, currentUser.getUserId());
            pst.setInt(2, selectedItem.getId());
            pst.setString(3, selectedItem.getTableName());
            pst.executeUpdate();
            System.out.println("Removed from favorites 🚮");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
