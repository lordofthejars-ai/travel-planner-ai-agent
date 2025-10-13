package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.acme.agent.ItineraryAgent;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
public class ItineraryAgentTest {

    @Inject
    ItineraryAgent itineraryAgent;

    @Test
    public void shouldGenerateItinerary() {

        LocalDate departure = LocalDate.now().plusDays(1);
        LocalDate returnHome = departure.plusDays(3);

        LocalTime arrivalTime = LocalTime.of(8,0);
        LocalTime returnHomeTime = LocalTime.of(23, 0);

        String interest = "music, culture";
        String city = "Rome";

        String itin = itineraryAgent.createItinerary(city, departure,
                returnHome, arrivalTime, returnHomeTime, interest);

        assertThat(itin).isNotEmpty();

    }

}
