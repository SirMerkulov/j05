package teamscore.airport.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class BookingDAO {
    private final Connection connection;

    public BookingDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Обновляет стоимость билетов для указанного рейса и класса обслуживания
     * за определенную дату бронирования. Выполняется в рамках транзакции.
     * 
     * @param flightNo - номер рейса
     * @param fareConditions - класс обслуживания (Economy, Comfort, Business)
     * @param bookDate - дата бронирования
     * @param newPrice - новая стоимость билета
     * @return количество обновленных билетов
     */
    public int updateTicketPrices(String flightNo, String fareConditions, 
                                  LocalDate bookDate, BigDecimal newPrice) throws SQLException {
        // Отключаем автокоммит для транзакции
        boolean originalAutoCommit = connection.getAutoCommit();
        
        try {
            connection.setAutoCommit(false);
            
            // Запрос на обновление стоимости билетов
            String updateTicketsQuery = """
                UPDATE bookings.ticket_flights tf
                SET amount = ?
                WHERE tf.flight_id IN (
                    SELECT f.flight_id 
                    FROM bookings.flights f
                    WHERE f.flight_no = ?
                      AND f.scheduled_departure::date = ?
                )
                AND tf.fare_conditions = ?
            """;
            
            int updatedTickets;
            try (PreparedStatement stmt = connection.prepareStatement(updateTicketsQuery)) {
                stmt.setBigDecimal(1, newPrice);
                stmt.setString(2, flightNo);
                stmt.setDate(3, Date.valueOf(bookDate));
                stmt.setString(4, fareConditions);
                updatedTickets = stmt.executeUpdate();
            }
            
            // Запрос на обновление total_amount в бронированиях
            String updateBookingsQuery = """
                UPDATE bookings.bookings b
                SET total_amount = (
                    SELECT COALESCE(SUM(tf.amount), 0)
                    FROM bookings.tickets t
                    JOIN bookings.ticket_flights tf ON t.ticket_no = tf.ticket_no
                    WHERE t.book_ref = b.book_ref
                )
                WHERE b.book_ref IN (
                    SELECT DISTINCT t.book_ref
                    FROM bookings.tickets t
                    JOIN bookings.ticket_flights tf ON t.ticket_no = tf.ticket_no
                    JOIN bookings.flights f ON tf.flight_id = f.flight_id
                    WHERE f.flight_no = ?
                      AND f.scheduled_departure::date = ?
                      AND tf.fare_conditions = ?
                )
            """;
            
            try (PreparedStatement stmt = connection.prepareStatement(updateBookingsQuery)) {
                stmt.setString(1, flightNo);
                stmt.setDate(2, Date.valueOf(bookDate));
                stmt.setString(3, fareConditions);
                stmt.executeUpdate();
            }
            
            // Коммитим транзакцию
            connection.commit();
            return updatedTickets;
            
        } catch (SQLException e) {
            // В случае ошибки откатываем транзакцию
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                throw new SQLException("Ошибка при откате транзакции: " + rollbackEx.getMessage(), rollbackEx);
            }
            throw new SQLException("Ошибка при обновлении цен: " + e.getMessage(), e);
        } finally {
            // Восстанавливаем исходное значение autocommit
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    /**
     * Проверяет существование рейса
     */
    public boolean flightExists(String flightNo, LocalDate date) throws SQLException {
        String query = """
            SELECT 1 
            FROM bookings.flights 
            WHERE flight_no = ? 
              AND scheduled_departure::date = ?
            LIMIT 1
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, flightNo);
            stmt.setDate(2, Date.valueOf(date));
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Получает информацию о рейсе
     */
    public String getFlightInfo(String flightNo, LocalDate date) throws SQLException {
        String query = """
            SELECT 
                f.flight_no,
                f.scheduled_departure,
                dep.city AS departure_city,
                arr.city AS arrival_city,
                ac.model AS aircraft_model
            FROM bookings.flights f
            JOIN bookings.airports dep ON f.departure_airport = dep.airport_code
            JOIN bookings.airports arr ON f.arrival_airport = arr.airport_code
            JOIN bookings.aircrafts ac ON f.aircraft_code = ac.aircraft_code
            WHERE f.flight_no = ? 
              AND f.scheduled_departure::date = ?
            LIMIT 1
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, flightNo);
            stmt.setDate(2, Date.valueOf(date));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return String.format("Рейс %s: %s → %s (%s)",
                        rs.getString("flight_no"),
                        rs.getString("departure_city"),
                        rs.getString("arrival_city"),
                        rs.getString("aircraft_model")
                    );
                }
            }
        }
        return "Рейс не найден";
    }

    /**
     * Проверяет валидность класса обслуживания
     */
    public boolean isValidFareCondition(String fareCondition) {
        return fareCondition.equals("Economy") || 
               fareCondition.equals("Comfort") || 
               fareCondition.equals("Business");
    }
}
