package utils;

import java.util.regex.Pattern;

public class ValidateUtils {

    // Phone format theo đề bài: 0971234567 (10 số, bắt đầu 0)
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9}$");

    // Email
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidateUtils() {}

    // Required Field (can not be empty)
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    // Validate phone number
    public static String validatePhone(String phone) {
        phone = requireNonBlank(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new ValidationException("Invalid phone format. Example: 0xxxxxxxxx (10 digits).");
        }
        return phone;
    }

    // Validate email
    public static String validateEmail(String email) {
        email = requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Invalid email format. Example: abc@gmail.com");
        }
        return email;
    }

    // Trim null-safe cho các field không bắt buộc
    public static String normalize(String s) {
        if (s == null) return "";
        return s.trim();
    }

    // Exception tự tạo để báo lỗi validate (dễ dùng trong MenuHandler)
    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }
}
