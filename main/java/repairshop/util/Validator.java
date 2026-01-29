package repairshop.util;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class Validator {

    // Регулярные выражения
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+7\\d{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PRICE_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[А-Яа-яЁёA-Za-z\\s\\-']+$");
    private static final Pattern SERIAL_PATTERN = Pattern.compile("^[A-Za-z0-9\\-]+$");

    // Методы валидации

    public static boolean validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true; // Email не обязателен
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean validatePrice(String price) {
        if (price == null || price.trim().isEmpty()) {
            return false;
        }
        try {
            double value = Double.parseDouble(price.trim());
            return value >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return NAME_PATTERN.matcher(name.trim()).matches() && name.trim().length() >= 2;
    }

    public static boolean validateSerialNumber(String serial) {
        if (serial == null || serial.trim().isEmpty()) {
            return true; // Не обязателен
        }
        return SERIAL_PATTERN.matcher(serial.trim()).matches();
    }

    public static boolean validateQuantity(String quantity) {
        if (quantity == null || quantity.trim().isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(quantity.trim());
            return value >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean validateDateNotPast(LocalDate date) {
        if (date == null) {
            return true;
        }
        return !date.isBefore(LocalDate.now());
    }

    public static boolean validateDateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            return true;
        }
        return !start.isAfter(end);
    }

    public static boolean validateNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean validateLength(String value, int min, int max) {
        if (value == null) return false;
        int length = value.trim().length();
        return length >= min && length <= max;
    }

    public static boolean validateHourlyRate(String rate) {
        if (rate == null || rate.trim().isEmpty()) {
            return false;
        }
        try {
            double value = Double.parseDouble(rate.trim());
            return value >= 0 && value <= 10000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean validatePercentage(String percentage) {
        if (percentage == null || percentage.trim().isEmpty()) {
            return true;
        }
        try {
            double value = Double.parseDouble(percentage.trim());
            return value >= 0 && value <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Методы для показа ошибок
    public static String getPhoneError() {
        return "Телефон должен быть в формате +7XXXXXXXXXX";
    }

    public static String getEmailError() {
        return "Некорректный email адрес";
    }

    public static String getPriceError() {
        return "Цена должна быть положительным числом";
    }

    public static String getNameError() {
        return "Имя должно содержать только буквы и быть не короче 2 символов";
    }

    public static String getNotEmptyError(String fieldName) {
        return fieldName + " не может быть пустым";
    }

    public static String getLengthError(String fieldName, int min, int max) {
        return fieldName + " должно быть от " + min + " до " + max + " символов";
    }
}