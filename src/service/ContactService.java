package service;

import model.Contact;
import utils.CSVUtils;
import utils.ValidateUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ContactService {

    // Danh sách danh bạ lưu trong bộ nhớ
    private final List<Contact> contacts = new ArrayList<>();

    // Display contact list (Menu 1)
    // Trả về toàn bộ danh bạ đang lưu trong bộ nhớ
    public List<Contact> getAllContacts() {
        return contacts;
    }

    // Find index of contact by phone number;
    // If not found, return -1
    public int findIndexByPhone (String phone) {
        int index = 0;

        for (Contact c : contacts) {
            if (c.getPhoneNumber().equals(phone)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    // Find contact by phone number
    public Contact findContactByPhone (String phone) {
        int index = findIndexByPhone(phone);

        if (index == -1) {
            return null;
        }

        return contacts.get(index);
    }

    // Add new contact (Menu 2)
    // Requirement: check required fields, Validate format, Check duplicate
    public void addContact(Contact contact) {

        // Validate input
        String phoneNumber = ValidateUtils.validatePhone(contact.getPhoneNumber());
        String fullName = ValidateUtils.requireNonBlank(contact.getFullName(), "Full name");
        String email = ValidateUtils.validateEmail(contact.getEmail());

        // Check phone number duplicate
        if (findIndexByPhone(phoneNumber) != -1) {
            throw new IllegalArgumentException("Phone number already exists");
        }

        // Normalize data before add contact
        contact.setPhoneNumber(phoneNumber);
        contact.setFullName(fullName);
        contact.setEmail(email);
        contacts.add(contact);
    }
        // Update contact (Menu 3)
        public boolean updateByPhone(String phoneNumber, Contact newInfo) {
            int index = findIndexByPhone(phoneNumber);
            if (index == -1) {
                throw new IllegalArgumentException("Phone number does not exist");
            }

            // Validate input
            String fullName = ValidateUtils.requireNonBlank(newInfo.getFullName(), "Full name");
            String email = ValidateUtils.validateEmail(newInfo.getEmail());

            // Get old contact in list
            Contact old = contacts.get(index);

            //Update input field
            old.setGroup(ValidateUtils.normalize(newInfo.getGroup()));
            old.setFullName(fullName);
            old.setGender(ValidateUtils.normalize(newInfo.getGender()));
            old.setAddress(ValidateUtils.normalize(newInfo.getAddress()));
            old.setDOB(ValidateUtils.normalize(newInfo.getDOB()));
            old.setEmail(email);

            return true;
        }

        // Remove contact (Menu 4)
        public boolean deleteByPhone(String phone) {
            int index = findIndexByPhone(phone);

            if (index == -1) {
                throw new IllegalArgumentException("Phone number does not exist");
            }

            contacts.remove(index);
            return true;
        }

        // Search partially by phoneNumber or fullName (Menu 5)
        public List<Contact> search(String keyword) {
        List<Contact> result = new ArrayList<>();
            if (keyword == null || keyword.isEmpty()) {
                return result;
            }

            keyword = keyword.trim().toLowerCase();

            for (Contact c : contacts) {
                String phoneNumber = "";
                String fullName = "";

                if (c.getPhoneNumber() != null) {
                    phoneNumber = c.getPhoneNumber().toLowerCase();
                }

                if (c.getFullName() != null) {
                    fullName = c.getFullName().toLowerCase();
                }

                if (phoneNumber.contains(keyword) || fullName.contains(keyword)) {
                    result.add(c);
                }
            }
            return result;
        }

        // Read from CSV file (Menu 6)
        public void readFileReplaceMemory(String path) throws IOException {
            List<Contact> loaded = CSVUtils.readContactsFromCSV(CSVUtils.DEFAULT_PATH);

            contacts.clear(); // Remove old memory
            contacts.addAll(loaded); // Load new contacts
        }

        // Write to CSV file (Menu 7)
        public void writeToCsv(String path) throws IOException {
            CSVUtils.writeContactsToCSV(path, contacts);
        }

}
