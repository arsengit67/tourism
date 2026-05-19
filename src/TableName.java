public enum TableName {
    DESTINATION("destinations"),
    ATTRACTION("attractions"),
    ACCOMMODATION("accommodations"),
    RESTAURANT("restaurants");

    private final String tableName;

    TableName(String tableName) {
        this.tableName = tableName;
    }

    public String getTableName() {
        return tableName;
    }
}
