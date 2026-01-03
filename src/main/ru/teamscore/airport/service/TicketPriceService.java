package teamscore.airport.service;

import teamscore.airport.dao.BookingDAO;
import teamscore.airport.ui.ConsoleUI;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Сервис для работы с обновлением стоимости билетов
 */
public class TicketPriceService {
    private final BookingDAO bookingDAO;
    private final ConsoleUI ui;

    public TicketPriceService(BookingDAO bookingDAO, ConsoleUI ui) {
        this.bookingDAO = bookingDAO;
        this.ui = ui;
    }

    /**
     * Обновляет стоимость билетов
     */
    public void updateTicketPrices() {
        try {
            ui.printInfo("=== ОБНОВЛЕНИЕ СТОИМОСТИ БИЛЕТОВ ===\n");

            // Ввод номера рейса
            String flightNo = ui.getFlightNumber();

            // Ввод даты
            LocalDate date = ui.getDate();

            // Проверка существования рейса
            if (!bookingDAO.flightExists(flightNo, date)) {
                ui.printError("Рейс '" + flightNo + "' на дату " + ui.formatDate(date) + " не найден.");
                return;
            }

            // Вывод информации о рейсе
            String flightInfo = bookingDAO.getFlightInfo(flightNo, date);
            ui.printInfo("\n" + flightInfo + "\n");

            // Ввод класса обслуживания
            String fareCondition = ui.getFareCondition();

            // Ввод новой стоимости
            BigDecimal newPrice = ui.getPrice();

            // Подтверждение операции
            String confirmMessage = String.format(
                "Вы собираетесь обновить стоимость всех билетов класса '%s' для рейса '%s' на %.2f руб.",
                fareCondition, flightNo, newPrice
            );
            
            if (!ui.confirmAction(confirmMessage)) {
                ui.printInfo("Операция отменена.\n");
                return;
            }

            // Выполнение обновления
            ui.printInfo("\nВыполняется обновление...");
            int updatedCount = bookingDAO.updateTicketPrices(flightNo, fareCondition, date, newPrice);
            
            ui.printSuccess("Обновление выполнено успешно!");
            ui.printInfo("  Обновлено билетов: " + updatedCount);
            ui.printInfo("  Пересчитана стоимость соответствующих бронирований.\n");

        } catch (SQLException e) {
            ui.printError("Ошибка при обновлении цен: " + e.getMessage());
        }
    }
}
