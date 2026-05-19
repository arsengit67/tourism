import java.util.Scanner;

public abstract class Place extends Item{
    private int destinationId;

//    @Override
//    public void showSelectedItemMenu(CurrentUser currentUser, Scanner sc) {
//        boolean isRunning = true;
//        while (isRunning) {
//            System.out.println(this);
//            if (isFavorite(currentUser, this)) {
//                System.out.println("❤ In favorites");
//                System.out.println("1 - Remove from favorites 🚮");
//            } else {
//                System.out.println("1 - Add to favorites ➕");
//            }
//            System.out.println("0 - Back ◀️");
//
//            String input = sc.nextLine();
//            System.out.println();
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
//                    isRunning = false;
//                    break;
//                default:
//                    System.out.println("Invalid input ❌");
//            }
//        }
//    }

    public int getDestinationId() {
        return destinationId;
    }

    public void setDestinationId(int destinationId) {
        this.destinationId = destinationId;
    }
}
