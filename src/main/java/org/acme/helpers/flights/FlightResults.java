package org.acme.helpers.flights;


import java.time.LocalDateTime;
import java.util.Set;

public record FlightResults(Set<Flight> outboundFlights, Set<Flight> returnFlights) {

    public record Flight(String departureAirport,
                        String arrivalAirport,
                         String departureAirportCode,
                         String arrivalAirportCode,
                         LocalDateTime departureTime,
                         LocalDateTime arrivalTime,
                         int duration, String airplane, String airline, int price,
                         String airlineLogo,
                        String flightNumber) {

    }

}
