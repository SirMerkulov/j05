package teamscore.airport.dao;

import teamscore.airport.model.Flight;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO {
    private final Connection connection;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public FlightDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Получает список вылетов из указанного аэропорта на заданную дату
     */
    public List<Flight> getDepartures(String airportCode, LocalDate date) throws SQLException {
        String query = """
            SELECT 
                f.flight_no,
                f.scheduled_departure,
                f.status,
                arr.airport_code AS dest_airport_code,
                arr.airport_name AS dest_airport_name,
                arr.city AS dest_city,
                ac.model AS aircraft_model
            FROM bookings.flights f
            JOIN bookings.airports arr ON f.arrival_airport = arr.airport_code
            JOIN bookings.aircrafts ac ON f.aircraft_code = ac.aircraft_code
            WHERE f.departure_airport = ?
              AND f.scheduled_departure::date = ?
            ORDER BY f.scheduled_departure
        """;

        List<Flight> flights = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, airportCode);
            stmt.setDate(2, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Flight flight = new Flight(
                        rs.getString("flight_no"),
                        rs.getTimestamp("scheduled_departure").toLocalDateTime(),
                        "Вылет",
                        rs.getString("dest_airport_code"),
                        rs.getString("dest_airport_name"),
                        rs.getString("dest_city"),
                        rs.getString("aircraft_model"),
                        translateStatus(rs.getString("status"))
                    );
                    flights.add(flight);
                }
            }
        }
        
        return flights;
    }

    /**
     * Получает список прилетов в указанный аэропорт на заданную дату
     */
    public List<Flight> getArrivals(String airportCode, LocalDate date) throws SQLException {
        String query = """
            SELECT 
                f.flight_no,
                f.scheduled_arrival,
                f.status,
                dep.airport_code AS origin_airport_code,
                dep.airport_name AS origin_airport_name,
                dep.city AS origin_city,
                ac.model AS aircraft_model
            FROM bookings.flights f
            JOIN bookings.airports dep ON f.departure_airport = dep.airport_code
            JOIN bookings.aircrafts ac ON f.aircraft_code = ac.aircraft_code
            WHERE f.arrival_airport = ?
              AND f.scheduled_arrival::date = ?
            ORDER BY f.scheduled_arrival
        """;

        List<Flight> flights = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, airportCode);
            stmt.setDate(2, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Flight flight = new Flight(
                        rs.getString("flight_no"),
                        rs.getTimestamp("scheduled_arrival").toLocalDateTime(),
                        "Прилет",
                        rs.getString("origin_airport_code"),
                        rs.getString("origin_airport_name"),
                        rs.getString("origin_city"),
                        rs.getString("aircraft_model"),
                        translateStatus(rs.getString("status"))
                    );
                    flights.add(flight);
                }
            }
        }
        
        return flights;
    }

    /**
     * Форматирует список рейсов в виде таблицы (массив строк)
     */
    public String[] formatFlightsAsTable(List<Flight> flights) {
        if (flights.isEmpty()) {
            return new String[]{"Нет рейсов на указанную дату"};
        }

        List<String> lines = new ArrayList<>();
        
        // Заголовок таблицы
        String header = String.format("%-10s | %-16s | %-7s | %-25s | %-20s | %-25s | %-15s",
            "Рейс", "Время", "Тип", "Аэропорт", "Город", "Самолет", "Статус");
        lines.add(header);
        lines.add("-".repeat(header.length()));

        // Данные рейсов
        for (Flight flight : flights) {
            String line = String.format("%-10s | %-16s | %-7s | %-25s | %-20s | %-25s | %-15s",
                flight.getFlightNo(),
                flight.getScheduledTime().format(TIME_FORMATTER),
                flight.getDirection(),
                truncate(flight.getAirportName(), 25),
                truncate(flight.getCity(), 20),
                truncate(flight.getAircraftModel(), 25),
                flight.getStatus()
            );
            lines.add(line);
        }

        return lines.toArray(new String[0]);
    }

    /**
     * Переводит статус рейса на русский язык
     */
    private String translateStatus(String status) {
        return switch (status) {
            case "Scheduled" -> "По расписанию";
            case "On Time" -> "Вовремя";
            case "Delayed" -> "Задержан";
            case "Departed" -> "Вылетел";
            case "Arrived" -> "Прилетел";
            case "Cancelled" -> "Отменен";
            default -> status;
        };
    }

    /**
     * Обрезает строку до указанной длины
     */
    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }

    /**
     * Проверяет существование аэропорта по коду
     */
    public boolean airportExists(String airportCode) throws SQLException {
        String query = "SELECT 1 FROM bookings.airports WHERE airport_code = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, airportCode);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Получает информацию об аэропорте
     */
    public String getAirportInfo(String airportCode) throws SQLException {
        String query = "SELECT airport_name, city FROM bookings.airports WHERE airport_code = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, airportCode);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return String.format("%s (%s)", rs.getString("airport_name"), rs.getString("city"));
                }
            }
        }
        return "Неизвестный аэропорт";
    }
}
