import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public interface Updatable {
    void addItem(Scanner sc, ListType listType);

    default <T extends Item> void deleteItem(Scanner sc, List<T> itemList) {
        int choice;
        String input;
        while (true) {
            System.out.println("What item would you like to delete? ");
            input = sc.nextLine();
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input ❌");
                continue;
            }
            if (choice < 1 || choice > itemList.size()) {
                System.out.println("Invalid option ❌");
                continue;
            }
            break;
        }
        Item selectedItem = itemList.get(choice - 1);

        String delete = "DELETE FROM " + selectedItem.getTableName() + " WHERE id = ?";
        try (Connection con = DriverManager.getConnection(Main.url);
             PreparedStatement pst = con.prepareStatement(delete)) {
            pst.setInt(1, selectedItem.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        String deleteFromFavorites = "DELETE FROM favorites WHERE item_id = ? AND item_table = ?";
        try (Connection con = DriverManager.getConnection(Main.url);
             PreparedStatement pst = con.prepareStatement(deleteFromFavorites)) {
            pst.setInt(1, selectedItem.getId());
            pst.setString(2, selectedItem.getTableName());
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        itemList.remove(choice - 1);

        System.out.println("Deleted successfully 🚮\n");
    }
}
