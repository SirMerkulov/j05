package teamscore.airport.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Класс для работы с консольным интерфейсом
 */
public class ConsoleUI {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private final Scanner scanner;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Выводит заголовок приложения
     */
    public void printHeader() {
        System.out.println("     СИСТЕМА УПРАВЛЕНИЯ АЭРОПОРТОМ                    ");
        System.out.println();
    }

    /**
     * Выводит главное меню и возвращает выбор пользователя
     */
    public String showMainMenu() {
        System.out.println("Выберите действие:");
        System.out.println("  1 - Посмотреть табло аэропорта");
        System.out.println("  2 - Обновить стоимость билетов");
        System.out.println("  0 - Выход");
        String choice = scanner.nextLine().trim();
        System.out.println();
        return choice;
    }

    /**
     * Запрашивает код аэропорта у пользователя
     */
    public String getAirportCode() {
        System.out.print("Введите код аэропорта (например, SVO, LED, DME) или 'exit' для возврата: ");
        return scanner.nextLine().trim().toUpperCase();
    }

    /**
     * Запрашивает дату у пользователя
     */
    public LocalDate getDate() {
        while (true) {
            System.out.print("Введите дату (формат ДД.ММ.ГГГГ, например 15.09.2017): ");
            String input = scanner.nextLine().trim();

            try {
                return LocalDate.parse(input, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("✗ Неверный формат даты. Используйте формат ДД.ММ.ГГГГ (например, 15.09.2017)\n");
            }
        }
    }

    /**
     * Запрашивает номер рейса у пользователя
     */
    public String getFlightNumber() {
        System.out.print("Введите номер рейса (например, PG0405): ");
        return scanner.nextLine().trim().toUpperCase();
    }

    /**
     * Запрашивает класс обслуживания у пользователя
     */
    public String getFareCondition() {
        while (true) {
            System.out.println("Выберите класс обслуживания:");
            System.out.println("  1 - Economy (Эконом)");
            System.out.println("  2 - Comfort (Комфорт)");
            System.out.println("  3 - Business (Бизнес)");
            System.out.print("\nВаш выбор: ");
            
            String choice = scanner.nextLine().trim();
            
            String fareCondition = switch (choice) {
                case "1" -> "Economy";
                case "2" -> "Comfort";
                case "3" -> "Business";
                default -> null;
            };
            
            if (fareCondition != null) {
                return fareCondition;
            }
            
            System.out.println("✗ Неверный выбор. Попробуйте снова.\n");
        }
    }

    /**
     * Запрашивает новую стоимость у пользователя
     */
    public BigDecimal getPrice() {
        while (true) {
            System.out.print("Введите новую стоимость билета (руб.): ");
            String input = scanner.nextLine().trim();
            
            try {
                BigDecimal price = new BigDecimal(input);
                if (price.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("✗ Стоимость должна быть больше нуля.\n");
                    continue;
                }
                return price;
            } catch (NumberFormatException e) {
                System.out.println("✗ Неверный формат числа. Попробуйте снова.\n");
            }
        }
    }

    /**
     * Запрашивает подтверждение у пользователя
     */
    public boolean confirmAction(String message) {
        System.out.println("\n" + message);
        System.out.print("Продолжить? (да/нет): ");
        String confirmation = scanner.nextLine().trim().toLowerCase();
        return confirmation.equals("да") || confirmation.equals("д") || 
               confirmation.equals("yes") || confirmation.equals("y");
    }

    /**
     * Форматирует и возвращает дату в строковом формате
     */
    public String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }


    public void printError(String message) {
        System.err.println("✗ " + message);
        System.out.println();
    }


    public void printSuccess(String message) {
        System.out.println("✓ " + message);
    }

    public void printInfo(String message) {
        System.out.println(message);
    }

    public void printSeparator(int length) {
        System.out.println("=".repeat(length));
    }

    public void close() {
        scanner.close();
    }
}
