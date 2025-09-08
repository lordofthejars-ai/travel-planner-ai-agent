package org.acme;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.acme.helpers.flights.FlightFinderTool;
import org.acme.helpers.flights.FlightResults;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
public class FlightFinderToolTest {


    @Inject
    FlightFinderTool flightFinderTool;

    @Inject
    ObjectMapper objectMapper;

    @Test
    public void shouldGetAllFlights() {
        LocalDate now = LocalDate.now();
        LocalDate twoDays = now.plusDays(2);
        FlightResults flights = flightFinderTool.findFlights("BCN", "FCO",
                now, twoDays);

        assertThat(flights.outboundFlights()).hasSize(2);
        assertThat(flights.returnFlights()).hasSize(3);

    }

}
