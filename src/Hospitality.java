import java.util.Scanner;

public abstract class Hospitality extends Place{
    private double rating;
    private Integer userRating;
    private String location;

    @Override
    public void displayInList(int index) {
        System.out.printf("%-4d | %-25s | %-10s | %-8s%n",
                index, super.getName(), getPriceDisplay(), getRatingDisplay(rating));
    }

    private String getRatingDisplay(double rating) {
        if (rating == 0) {
            return "No ratings";
        }
        int stars = (int) Math.round(rating);
        return "⭐".repeat(stars);
    }


    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getUserRating() {
        return userRating;
    }

    public void setUserRating(Integer userRating) {
        this.userRating = userRating;
    }

    public abstract String getPriceDisplay();

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
}
