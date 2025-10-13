package org.acme.agent;

import dev.langchain4j.agentic.declarative.SequenceAgent;
import dev.langchain4j.agentic.declarative.SubAgent;

import java.time.LocalDate;
import java.time.LocalTime;

public interface ItineraryAgent {

    @SequenceAgent(outputName = "itinerary", subAgents = {
            @SubAgent(type = ActivityPlannerService.class, outputName = "itineraries"),
            @SubAgent(type = ActivityRendererService.class, outputName = "itinerary")
    })
    String createItinerary(String destination,
                           LocalDate departure,
                           LocalDate arrival,
                           LocalTime arrivalTime,
                           LocalTime departureTime,
                           String interests);

}
