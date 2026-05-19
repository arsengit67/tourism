import java.util.ArrayList;
import java.util.List;

public class Restaurant extends Hospitality{
    private PriceLevel priceLevel;
    private List<MenuItem> menu = new ArrayList<>();
    private final String tableName = TableName.RESTAURANT.getTableName();

    public void getMenuList() {

    }

    @Override
    public String getPriceDisplay() {
        return priceLevel.getPriceLevel();
    }

    public PriceLevel getPriceLevel() {
        return priceLevel;
    }

    public void setPriceLevel(PriceLevel priceLevel) {
        this.priceLevel = priceLevel;
    }

    public List<MenuItem> getMenu() {
        return menu;
    }

    public void setMenu(List<MenuItem> menu) {
        this.menu = menu;
    }

    @Override
    public String getTableName() {
        return tableName;
    }

    @Override
    public String toString() {
        return "🍽️ " + getName() +
                "\n" + Utility.wrap(getDescription()) +
                "\n⭐ Rating: " + getRating();
    }

    @Override
    public void display() {
        System.out.println("🍽️ " + getName());
        System.out.println(Utility.wrap(getDescription()));
        System.out.println("⭐ Rating: " + getRating());
    }
}
