package org.acme;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.acme.agent.ActivityPlannerService;
import org.acme.agent.Itineraries;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
class ActivityPlannerServiceTest {

    @Inject
    ActivityPlannerService activityPlannerService;

    @Inject
    ObjectMapper objectMapper;

    @Test
    void shouldReturnAListOfActivities() throws JsonProcessingException {

        LocalDate departure = LocalDate.now().plusDays(1);
        LocalDate returnHome = departure.plusDays(3);

        LocalTime arrivalTime = LocalTime.of(8,0);
        LocalTime returnHomeTime = LocalTime.of(23, 0);

        String interest = "music, culture";
        String city = "Rome";

        String itin = activityPlannerService.createItinerary(city, departure,
                returnHome, arrivalTime, returnHomeTime, interest);

        Itineraries itineraries = objectMapper.readValue(itin, Itineraries.class);

        assertThat(itineraries.itineraries()).hasSizeGreaterThan(1);

    }

}
