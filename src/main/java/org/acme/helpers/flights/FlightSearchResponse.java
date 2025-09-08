package org.acme.helpers.flights;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record FlightSearchResponse(@JsonProperty("best_flights")
                                   List<FlightOption> bestFlights) {

    public record FlightOption(List<Flight> flights,
                               int price,
                               @JsonProperty("departure_token") String departureToken) { }

    public record Flight(@JsonProperty("departure_airport") Airport departureAirport,
                         @JsonProperty("arrival_airport") Airport arrivalAirport,
                         int duration, String airplane, String airline,
                         @JsonProperty("airline_logo") String airlineLogo,
                         @JsonProperty("flight_number") String flightNumber) { }

    public record Airport(String name, String id, String time) {}

}
