package UI;

import java.util.Scanner;

public class Menu {

    private final Scanner sc = new Scanner(System.in);
    private final MenuHandler handler = new MenuHandler(sc);

    public void run() {
        while (true) {
            try {
            printMenu();
            int choice = readInt("Please choose an option: ");

            switch (choice) {
                case 1:
                    handler.showContacts();
                    break;
                case 2:
                    handler.addContact();
                    break;
                case 3:
                    handler.updateContact();
                    break;
                case 4:
                    handler.removeContact();
                    break;
                case 5:
                    handler.searchContact();
                    break;
                case 6:
                    handler.readFromFile();
                    break;
                case 7:
                    handler.writeToFile();
                    break;
                case 8:
                    System.out.println("Bye!");
                    return;
                default:
                    System.out.println("Wrong option. Please choose again from 1 to 8.");
            }
            } catch (Exception e) {
                System.out.println("Error message: " + e.getMessage());
                System.out.println(" Back to menu...");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n----- CONTACT MANAGEMENT -----");
        System.out.println("1. View contact list");
        System.out.println("2. Add contact");
        System.out.println("3. Update contact");
        System.out.println("4. Remove contact");
        System.out.println("5. Search contact");
        System.out.println("6. Load from file");
        System.out.println("7. Save to file");
        System.out.println("8. Exit");
    }

    private int readInt(String label) {
        while (true) {
            System.out.print(label);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a numeric value.");
            }
        }
    }
}
