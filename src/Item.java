import java.sql.*;
import java.util.Scanner;

public abstract class Item implements DisplayableInList{
    private int id;
    private String name;
    private String description;

    public static boolean isFavorite(CurrentUser currentUser, Item item) {
        String sql = "SELECT 1 FROM favorites WHERE user_id = ? AND item_id = ? AND item_table = ?";

        try (Connection con = DriverManager.getConnection(Main.url);
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, currentUser.getUserId());
            pst.setInt(2, item.getId());
            pst.setString(3, item.getTableName());

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }


    // Methods that have their own implementation in child concrete classes
//    public abstract void showSelectedItemMenu(CurrentUser currentUser, Scanner sc);
    public abstract void display();

    public void displayInList(int index){
        System.out.println(index + " - " + this.getName());
    }

    public abstract String getTableName();


    // Setters and getters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
