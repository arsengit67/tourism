import java.util.Scanner;

public abstract class Hospitality extends Place{
    private double rating;
    private Integer userRating;
    private String location;

//    @Override
//    public void showSelectedItemMenu(CurrentUser currentUser, Scanner sc) {
//        while (true) {
//            //RatingDao.loadRatings(currentUser, this);
//
//            System.out.println(this);
//            if (isFavorite(currentUser, this)) {
//                System.out.println("❤ In favorites");
//                System.out.println("1 - Remove from favorites 🚮");
//            } else {
//                System.out.println("1 - Add to favorites ➕");
//            }
//            System.out.println("0 - Back ◀️");
//
//            String input = sc.nextLine().trim().toUpperCase();
//            System.out.println();
//
//            switch (input) {
//                case "1":
//                    if (currentUser.getRole() != Role.GUEST)
//                        if (isFavorite(currentUser, this)) {
//                            Main.removeFromFavorites(this, currentUser);
//                        } else {
//                            Main.addToFavorites(this, currentUser);
//                        }
//                    else {
//                        System.out.println("Log in to perform this action 👤");
//                        Main.loginRegister(currentUser, sc);
//                    }
//                    break;
//                case "0":
//                    return;
//                default:
//                    System.out.println("Invalid input ❌");
//            }
//        }
//    }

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

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
}
