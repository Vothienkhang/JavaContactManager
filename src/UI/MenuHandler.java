package UI;

import model.Contact;
import service.ContactService;
import utils.CSVUtils;
import utils.ValidateUtils;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class MenuHandler {

    private final Scanner sc;
    private final ContactService service = new ContactService();

    public MenuHandler(Scanner sc) {
        this.sc = sc;
    }

    // =========================================================
    // (1) View contact list: Display 5 contact / times, Enter to continue
    // =========================================================
    public void showContacts() {
        List<Contact> contacts = service.getAllContacts();

        if (contacts.isEmpty()) {
            System.out.println("Contact list is empty.");
            return;
        }

        int pageSize = 5;
        int count = 0;

        System.out.println("\n--- CONTACTS LIST ------");

        for (int i = 0; i < contacts.size(); i++) {
            System.out.println((i + 1) + ". " + contacts.get(i));
            count++;

            if (count == pageSize && (i + 1) < contacts.size()) {
                System.out.print("Enter to continue...");
                sc.nextLine();
                count = 0;
            }
        }

        System.out.println("--- END OF CONTACT LIST ---");
    }

    // =========================================================
    // (2) Add new: required + validate phone/email + check duplicate phone
    // =========================================================
    public void addContact() {
        System.out.println("\n--- ADD NEW CONTACT -------");

        try {
            String phone = inputPhone();
            String group = input("Group: ");
            String name = inputRequired("Full name: ");
            String gender = input("Gender: ");
            String address = input("Address: ");
            String dob = input("Date of birth (dd-mm-yyyy): ");
            String email = inputEmail();

            Contact c = new Contact(phone, group, name, gender, address, dob, email);
            service.addContact(c);

            System.out.println("Add contact successfully.");
        } catch (ValidateUtils.ValidationException ex) {
            System.out.println("Error message: " + ex.getMessage());
            System.out.println(" Please try again !\n");
        }
    }

    // =========================================================
    // (3) UPDATE: Input phone number, not found -> show error + re-enter, Enter empty -> exit
    // =========================================================
    public void updateContact() {
        System.out.println("\n--- UPDATE CONTACT -------");

        while (true) {
            String phone = input("Enter phone number should be updated (Enter to finish): ");
            if (phone.isEmpty()) {
                return;
            }

            Contact existing = service.findContactByPhone(phone);
            if (existing == null) {
                System.out.println("Can not find any contact match with this phone number !");
                continue;
            }

            System.out.println("Found contact: " + existing);

            try {
                String group = inputRequired("New group: ");
                String name = inputRequired("New full name: ");
                String gender = inputRequired("New gender: ");
                String address = inputRequired("New address: ");
                String dob = inputRequired("New DOB (dd-mm-yyyy): ");
                String email = inputEmail();

                // Phone giữ nguyên theo đề
                Contact newInfo = new Contact(existing.getPhoneNumber(), group, name, gender, address, dob, email);

                boolean ok = service.updateByPhone(phone, newInfo);
                if (ok) {
                    System.out.println("Update contact successfully.");
                } else {
                    System.out.println("Update contact failed.");
                }
                return;

            } catch (ValidateUtils.ValidationException ex) {
                System.out.println("Error message: " + ex.getMessage());
            }
        }
    }

    // =========================================================
    // (4) REMOVE: input phone, confirm Y/N, Enter to finish
    // =========================================================
    public void removeContact() {
        System.out.println("\n--- REMOVE CONTACT -------");

        while (true) {
            String phone = input("Enter phone number to remove (Enter to finish): ");
            if (phone.isEmpty()) {
                return;
            }

            Contact existing = service.findContactByPhone(phone);
            if (existing == null) {
                System.out.println("Can not find any contact match with this phone number !");
                continue;
            }

            System.out.println("This contact will be removed : " + existing);

            boolean confirm = confirmY("Are you sure to remove ? (Y/N): ");
            if (confirm) {
                boolean ok = service.deleteByPhone(phone);
                if (ok) System.out.println("REMOVED SUCCESSFULLY. !");
                else System.out.println("REMOVED FAILED !");
            } else {
                System.out.println("Removed completed.");
            }
            return;
        }
    }

    // =========================================================
    // (5) SEARCH PARTIAL: phone || fullName (contains)
    // =========================================================
    public void searchContact() {
        System.out.println("\n--- Search contact partially ---");
        String keyword = input("Enter phone number or full name: ");

        List<Contact> result = service.search(keyword);
        if (result.isEmpty()) {
            System.out.println("Can not found !");
            return;
        }

        System.out.println("Result is:");
        for (int i = 0; i < result.size(); i++) {
            System.out.println((i + 1) + ". " + result.get(i));
        }
    }

    // =========================================================
    // (6) LOAD FROM FILE CSV: confirm Y, replace memory
    // =========================================================
    public void readFromFile() {
        System.out.println("\n---LOAD FROM FILE CSV ---");
        System.out.println("Default path is: " + CSVUtils.DEFAULT_PATH);

        boolean confirm = confirmY("Read file should remove all contacts in memory. Continue? (Y/N): ");
        if (!confirm) {
            System.out.println("Cancelled read file !");
            return;
        }

        try {
            service.readFileReplaceMemory(CSVUtils.DEFAULT_PATH);
            System.out.println("Read file successfully !");
        } catch (IOException e) {
            System.out.println("Error when reading file: " + e.getMessage());
        }
    }

    // =========================================================
    // (7) GHI VÀO FILE CSV: cảnh báo, confirm Y, ghi đè file
    // =========================================================
    public void writeToFile() {
        System.out.println("\n--- SAVE TO FILE CSV ---");
        System.out.println("Default path: " + CSVUtils.DEFAULT_PATH);

        boolean confirm = confirmY("Save file should be overwrite all file content. Continue? (Y/N): ");
        if (!confirm) {
            System.out.println("Canceled save to file.");
            return;
        }

        try {
            service.writeToCsv(CSVUtils.DEFAULT_PATH);
            System.out.println("Save to file successfully.");
        } catch (IOException e) {
            System.out.println(" Error when saving to file: " + e.getMessage());
        }
    }

    // ===================== Helper input=====================

    private String input(String label) {
        System.out.print(label);
        return sc.nextLine().trim();
    }

    private String inputRequired(String label) {
        while (true) {
            String s = input(label);
            try {
                return ValidateUtils.requireNonBlank(s, label.replace(":", "").trim());
            } catch (ValidateUtils.ValidationException ex) {
                System.out.println("Error " + ex.getMessage());
            }
        }
    }

    private String inputPhone() {
        while (true) {
            String s = input("Phone number: ");
            try {
                return ValidateUtils.validatePhone(s);
            } catch (ValidateUtils.ValidationException ex) {
                System.out.println("Error " + ex.getMessage());
            }
        }
    }

    private String inputEmail() {
        while (true) {
            String s = input("Email: ");
            try {
                return ValidateUtils.validateEmail(s);
            } catch (ValidateUtils.ValidationException ex) {
                System.out.println("Error " + ex.getMessage());
            }
        }
    }

    private boolean confirmY(String label) {
        System.out.print(label);
        String ans = sc.nextLine().trim();
        return ans.equalsIgnoreCase("Y");
    }
}
