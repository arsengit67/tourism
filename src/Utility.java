import java.util.Scanner;

public class Utility {

    // Private constructor to prevent instantiation
    private Utility() {
    }

    public static String wrap(String text) {
        if (text == null)
            return "";
        StringBuilder out = new StringBuilder();
        int lineLen = 0;
        int width = 70;
        for (String word : text.split(" ")) {
            if (lineLen + word.length() > width) {
                out.append("\n");
                lineLen = 0;
            }
            out.append(word).append(" ");
            lineLen += word.length() + 1;
        }
        return out.toString().trim();
    }

    public static String getRequiredString(Scanner sc, String prompt) {
        String input = "";
        while (input.trim().isEmpty()) {
            System.out.print(prompt);
            input = sc.nextLine();
            if (input.trim().isEmpty()) {
                System.out.println("This field cannot be empty ❌");
            }
        }
        return input;
    }

    public static int getRequiredInt(Scanner sc, String prompt) {
        int number;
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                number = Integer.parseInt(input);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Integer is required ❌");
            }
        }
        return number;
    }

    public static float getRequiredFloat(Scanner sc, String prompt) {
        float number;
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                number = Integer.parseInt(input);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Integer is required ❌");
            }
        }
        return number;
    }
}
