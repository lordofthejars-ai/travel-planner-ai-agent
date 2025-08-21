package org.acme;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import org.acme.tools.FlightSearchResponse;
import org.acme.tools.GoogleFlightsSearchService;
import org.assertj.core.api.Assertions;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
public class GoogleFlightsSearchServiceTest {

    @RestClient
    GoogleFlightsSearchService googleFlightsSearchService;

    @Test
    public void shouldSearchFlights() throws JsonProcessingException {
        LocalDate now = LocalDate.now();
        LocalDate twoDays = now.plusDays(2);
        FlightSearchResponse flights = googleFlightsSearchService.findFlight("BCN", "FCO", now, twoDays, "11111");

        assertThat(flights.bestFlights()).hasSize(4);

        FlightSearchResponse.FlightOption flightOption = flights.bestFlights().getFirst();
        assertThat(flightOption.flights()).hasSize(1);

        FlightSearchResponse.Flight flight = flightOption.flights().getFirst();
        assertThat(flight.departureAirport().id()).isEqualTo("BCN");
        assertThat(flight.arrivalAirport().id()).isEqualTo("FCO");

    }

    @Test
    public void shouldFindReturnFlights() {

        LocalDate now = LocalDate.now();
        LocalDate twoDays = now.plusDays(2);
        String departureToken = "WyJDalJJT1c5WlFUYzRaMUZzTlVsQlFYUTNNVkZDUnkwdExTMHRMUzB0YjNsamFtc3lOa0ZCUVVGQlIybHRVREZ6VHpONFNtRkJFZ1pXV1RZeE1EQWFDd2lta1FFUUFob0RSVlZTT0J4d3Fxa0IiLFtbIkJDTiIsIjIwMjUtMDgtMjEiLCJGQ08iLG51bGwsIlZZIiwiNjEwMCJdXV0=";
        FlightSearchResponse flights = googleFlightsSearchService.findReturnFlight("BCN", "FCO", now, twoDays, "11111", departureToken);

        assertThat(flights.bestFlights()).hasSize(3);

        FlightSearchResponse.FlightOption flightOption = flights.bestFlights().getFirst();
        assertThat(flightOption.flights()).hasSize(1);

        FlightSearchResponse.Flight flight = flightOption.flights().getFirst();
        assertThat(flight.departureAirport().id()).isEqualTo("FCO");
        assertThat(flight.arrivalAirport().id()).isEqualTo("BCN");

    }

}
