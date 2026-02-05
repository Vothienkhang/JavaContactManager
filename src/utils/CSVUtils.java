package utils;

import model.Contact;

import java.io.BufferedReader;
import java.io.BufferedWriter;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVUtils {
    // Default path
    public static final String DEFAULT_PATH = "data/contacts.csv";

    // Đọc danh bạ từ file CSV theo đường dẫn truyền vào.
    // Return List<Contact>

    public static List<Contact> readContactsFromCSV(String path) throws IOException {
        List<Contact> list = new ArrayList<>();

        BufferedReader br = new BufferedReader(new FileReader(path));
        String line;

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            // Split 7 column, do not get first column
            String[] fields = line.split(",", -1);

            String phoneNumber = fields[0].trim();
            String group = fields[1].trim();
            String name = fields[2].trim();
            String gender = fields[3].trim();
            String address = fields[4].trim();
            String DOB = fields[5].trim();
            String email = fields[6].trim();

            Contact contact = new Contact(phoneNumber, group, name, gender, address, DOB, email);
            list.add(contact);
        }

        br.close();
        return list;
    }

    public static void writeContactsToCSV(String path, List<Contact> contacts) throws IOException {

        BufferedWriter bw = new BufferedWriter(new FileWriter(path));

        // Header
        bw.write("Số điện thoại,Nhóm,Họ tên,Giới tính,Địa chỉ,Ngày sinh,Email");
        bw.newLine();

        for (int i = 0; i < contacts.size(); i++) {
            Contact c = contacts.get(i);

            String line =
                    safe(c.getPhoneNumber()) + "," +
                            safe(c.getGroup()) + "," +
                            safe(c.getFullName()) + "," +
                            safe(c.getGender()) + "," +
                            safe(c.getAddress()) + "," +
                            safe(c.getDOB()) + "," +
                            safe(c.getEmail());

            bw.write(line);
            bw.newLine();
        }

        bw.close();
    }

    private static String safe(String s) {
        if (s == null) return "";
        return s.trim().replace(",", " "); // tránh bể CSV nếu user nhập dấu phẩy
    }
}
