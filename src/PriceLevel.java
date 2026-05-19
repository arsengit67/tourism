public enum PriceLevel {
    BUDGET("💲"),
    MID_RANGE("💲💲"),
    FINE_DINING("💲💲💲");

    private final String priceLevel;

    PriceLevel(String priceLevel) {
        this.priceLevel = priceLevel;
    }

    public String getPriceLevel() {
        return priceLevel;
    }
}
