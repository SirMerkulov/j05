package teamscore.airport;
import teamscore.airport.dao.FlightDAO;
import teamscore.airport.dao.BookingDAO;
import teamscore.airport.db.DatabaseConnection;
import teamscore.airport.service.FlightBoardService;
import teamscore.airport.service.TicketPriceService;
import teamscore.airport.ui.ConsoleUI;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI();
        ui.printHeader();

        // Проверка подключения к БД
        try {
            DatabaseConnection.testConnection();
        } catch (SQLException e) {
            ui.printError("Ошибка подключения к базе данных:");
            ui.printInfo("  " + e.getMessage());
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            FlightDAO flightDAO = new FlightDAO(connection);
            BookingDAO bookingDAO = new BookingDAO(connection);
            
            // Создаем сервисы
            FlightBoardService flightBoardService = new FlightBoardService(flightDAO, ui);
            TicketPriceService ticketPriceService = new TicketPriceService(bookingDAO, ui);

            label:
            while (true) {
                String choice = ui.showMainMenu();

                switch (choice) {
                    case "0":
                        break label;
                    case "1":
                        flightBoardService.showFlightBoard();
                        break;
                    case "2":
                        ticketPriceService.updateTicketPrices();
                        break;
                    default:
                        ui.printError("Неверный выбор. Попробуйте снова.");
                        break;
                }
            }

        } catch (SQLException e) {
            ui.printError("Ошибка подключения к базе данных: " + e.getMessage());
        }

        ui.printGoodbye();
        ui.close();
    }
}
