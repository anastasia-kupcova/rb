package repairshop;
import org.mindrot.jbcrypt.BCrypt;


public class GeneratePasswordHash {
    public static void main(String[] args) {
        String password = "admin123";

        // Генерация хэша
        String hashed = BCrypt.hashpw(password, BCrypt.gensalt());

        System.out.println("=== ХЭШ ДЛЯ ПАРОЛЯ 'admin123' ===");
        System.out.println("Пароль: " + password);
        System.out.println("Хэш: " + hashed);
        System.out.println("Длина хэша: " + hashed.length());

        // SQL команда для обновления
        System.out.println("\n=== SQL КОМАНДА ===");
        System.out.println("UPDATE users SET password_hash = '" + hashed + "' WHERE username = 'admin';");

        // Проверка
        boolean check = BCrypt.checkpw(password, hashed);
        System.out.println("Проверка работает: " + check);
    }
}