package teamscore.airport.model;

import java.time.LocalDateTime;

public class Flight {
    private String flightNo;
    private LocalDateTime scheduledTime;
    private String direction; // "Вылет" или "Прилет"
    private String airportCode;
    private String airportName;
    private String city;
    private String aircraftModel;
    private String status;

    public Flight(String flightNo, LocalDateTime scheduledTime, String direction,
                  String airportCode, String airportName, String city,
                  String aircraftModel, String status) {
        this.flightNo = flightNo;
        this.scheduledTime = scheduledTime;
        this.direction = direction;
        this.airportCode = airportCode;
        this.airportName = airportName;
        this.city = city;
        this.aircraftModel = aircraftModel;
        this.status = status;
    }

    public String getFlightNo() {
        return flightNo;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public String getDirection() {
        return direction;
    }

    public String getAirportCode() {
        return airportCode;
    }

    public String getAirportName() {
        return airportName;
    }

    public String getCity() {
        return city;
    }

    public String getAircraftModel() {
        return aircraftModel;
    }

    public String getStatus() {
        return status;
    }
}
