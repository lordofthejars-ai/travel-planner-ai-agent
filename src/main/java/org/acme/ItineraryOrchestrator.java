package org.acme;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.agent.ActivityPlannerService;
import org.acme.agent.ActivityRendererService;
import org.acme.agent.Itineraries;
import org.jboss.logging.Logger;

import java.time.LocalDate;
import java.time.LocalTime;

@ApplicationScoped
public class ItineraryOrchestrator {

    @Inject
    ActivityPlannerService activityPlannerService;

    @Inject
    ActivityRendererService activityRendererService;

    @Inject
    ObjectMapper mapper;

    @Inject
    Logger logger;

    public String planItinerary(TripRequest tripRequest,
                                LocalTime arrivalTime,
                                LocalTime departureTime) {

        Itineraries itineraries = this.activityPlannerService
                .createItinerary(tripRequest.arrival(), tripRequest.dateStart(), tripRequest.dateEnd(),
                        arrivalTime, departureTime,
                        String.join(",", tripRequest.styles())
                );

        logger.infof("Planned %s", itineraries);

        try {
            return this.activityRendererService.renderToMarkdown(
                    mapper.writeValueAsString(itineraries));
        } catch (JsonProcessingException e) {
            logger.error("Error transforming itineraries to JSON", e);
            return "";
        }

    }
}
