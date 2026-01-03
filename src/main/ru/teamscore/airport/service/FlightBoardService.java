package teamscore.airport.service;

import teamscore.airport.dao.FlightDAO;
import teamscore.airport.model.Flight;
import teamscore.airport.ui.ConsoleUI;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Сервис для работы с табло аэропорта
 */
public class FlightBoardService {
    private final FlightDAO flightDAO;
    private final ConsoleUI ui;

    public FlightBoardService(FlightDAO flightDAO, ConsoleUI ui) {
        this.flightDAO = flightDAO;
        this.ui = ui;
    }

    /**
     * Показывает табло аэропорта
     */
    public void showFlightBoard() {
        try {
            // Ввод кода аэропорта
            String airportCode = getValidAirportCode();
            if (airportCode == null) {
                return; // Пользователь отменил операцию
            }

            // Ввод даты
            LocalDate date = ui.getDate();

            // Вывод информации об аэропорте
            String airportInfo = flightDAO.getAirportInfo(airportCode);
            ui.printInfo("");
            ui.printSeparator(130);
            ui.printInfo("Аэропорт: " + airportInfo + " [" + airportCode + "]");
            ui.printInfo("Дата: " + ui.formatDate(date));
            ui.printSeparator(130);

            // Получение и вывод вылетов
            ui.printInfo("\n>>> ВЫЛЕТЫ <<<\n");
            List<Flight> departures = flightDAO.getDepartures(airportCode, date);
            String[] departureTable = flightDAO.formatFlightsAsTable(departures);
            for (String line : departureTable) {
                ui.printInfo(line);
            }

            // Получение и вывод прилетов
            ui.printInfo("\n>>> ПРИЛЕТЫ <<<\n");
            List<Flight> arrivals = flightDAO.getArrivals(airportCode, date);
            String[] arrivalTable = flightDAO.formatFlightsAsTable(arrivals);
            for (String line : arrivalTable) {
                ui.printInfo(line);
            }

            ui.printSeparator(130);
            ui.printInfo("");

        } catch (SQLException e) {
            ui.printError("Ошибка при работе с базой данных: " + e.getMessage());
        }
    }

    /**
     * Запрашивает и валидирует код аэропорта
     */
    private String getValidAirportCode() throws SQLException {
        while (true) {
            String airportCode = ui.getAirportCode();

            if (airportCode.equals("EXIT") || airportCode.equals("ВЫХОД")) {
                return null;
            }

            if (airportCode.length() != 3) {
                ui.printError("Код аэропорта должен состоять из 3 символов. Попробуйте снова.");
                continue;
            }

            if (!flightDAO.airportExists(airportCode)) {
                ui.printError("Аэропорт с кодом '" + airportCode + "' не найден. Попробуйте снова.");
                ui.printInfo("  Примеры кодов: DME (Домодедово), SVO (Шереметьево), LED (Пулково)\n");
                continue;
            }

            return airportCode;
        }
    }
}
