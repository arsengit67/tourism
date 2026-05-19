public class Attraction extends Place {
    private int ticketPrice;
    private final String tableName = TableName.ATTRACTION.getTableName();

    @Override
    public String toString() {
        return "💎 " + getName() +
                "\n" + Utility.wrap(getDescription()) +
                "\n💲 Admission Ticket Price: $" + ticketPrice;
    }

    @Override
    public void display(){
        System.out.println("💎 " + getName());
        System.out.println(Utility.wrap(getDescription()));
        System.out.println("💲 Admission Ticket Price: $" + ticketPrice);
    }

    @Override
    public String getTableName() {
        return tableName;
    }

    public int getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(int ticketPrice) {
        this.ticketPrice = ticketPrice;
    }
}
