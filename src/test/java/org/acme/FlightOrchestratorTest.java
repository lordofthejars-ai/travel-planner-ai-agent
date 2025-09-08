package org.acme;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.acme.helpers.flights.FlightResults;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
public class FlightOrchestratorTest {

    @Inject
    FlightOrchestrator flightOrchestrator;

    @Test
    public void shouldFindFlights() throws JsonProcessingException {

        LocalDate now = LocalDate.now();
        LocalDate twoDays = now.plusDays(2);

        TripRequest tripRequest = new TripRequest("Barcelona", "Rome", now, twoDays, List.of());
        FlightResults flightResults = flightOrchestrator.planFlights(tripRequest);

        assertThat(flightResults.outboundFlights()).hasSize(2);
        assertThat(flightResults.returnFlights()).hasSize(2);

    }

}
