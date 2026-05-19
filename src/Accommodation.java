public class Accommodation extends Hospitality {
    private int price;
    private final String tableName = TableName.ACCOMMODATION.getTableName();

    @Override
    public String getTableName() {
        return tableName;
    }

    @Override
    public String toString() {
        return  "🏨 " + getName() +
                "\n" + Utility.wrap(getDescription()) +
                "\n\uD83D\uDCB2 Price: From $" + price + " per night" +
                "\n⭐ Rating: " + getRating();
    }

    @Override
    public void display() {
        System.out.println("🏨 " + getName());
        System.out.println(Utility.wrap(getDescription()));
        System.out.println("Price: From $" + price + " per night");
        System.out.println("⭐ Rating: " + getRating());
    }

    @Override
    public String getPriceDisplay() {
        return "From $" + price;
    }


    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }
}
