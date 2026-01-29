package repairshop;

public class Launcher {
    public static void main(String[] args) {
        // Проверяем, запускаем ли мы из IDE или из JAR
        try {
            // Пытаемся запустить как модульное приложение
            String javaVersion = System.getProperty("java.version");
            System.out.println("Java версия: " + javaVersion);

            if (javaVersion.startsWith("1.8")) {
                // Java 8 - просто запускаем
                Main.main(args);
            } else {
                // Java 11+ - используем модули
                System.setProperty("javafx.version", "17.0.12");
                Main.main(args);
            }
        } catch (Exception e) {
            System.err.println("Ошибка при запуске: " + e.getMessage());
            e.printStackTrace();

            // Попробуем альтернативный метод
            System.out.println("Попытка альтернативного запуска...");
            try {
                // Создаем отдельный класс для запуска
                javafx.application.Application.launch(Main.class, args);
            } catch (Exception ex) {
                System.err.println("И альтернативный метод не сработал: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }
}